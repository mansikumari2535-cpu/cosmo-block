package com.example

import com.example.data.AuthRepository
import com.example.data.CosmoRepository
import com.example.data.SessionTokenStore
import com.example.data.decodeCsv
import com.example.data.decodeLongMap
import com.example.data.encodeLongMap
import com.example.data.local.AccountEntity
import com.example.data.local.CommanderProgressEntity
import com.example.data.local.CosmoDao
import com.example.data.local.PlanetDeltaEntity
import com.example.data.local.SavedWorldEntity
import com.example.data.local.SessionEntity
import com.example.data.security.PasswordHasher
import com.example.data.toDomain
import com.example.data.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthAndSecurityUnitTest {

    private class InMemoryTokenStore : SessionTokenStore {
        private val state = MutableStateFlow<String?>(null)
        override val tokenFlow: Flow<String?> = state
        override suspend fun saveToken(token: String) {
            state.value = token
        }
        override suspend fun clearToken() {
            state.value = null
        }
    }

    private class InMemoryCosmoDao : CosmoDao {
        private val accounts = mutableMapOf<Long, AccountEntity>()
        private val sessions = mutableMapOf<String, SessionEntity>()
        private val progressFlow = MutableStateFlow<Map<Long, CommanderProgressEntity>>(emptyMap())
        private val deltas = mutableMapOf<String, PlanetDeltaEntity>()
        private val worlds = mutableMapOf<String, SavedWorldEntity>()
        private var nextId = 1L

        override suspend fun insertAccount(account: AccountEntity): Long {
            val id = nextId++
            accounts[id] = account.copy(id = id)
            return id
        }

        override suspend fun findAccountByUsernameLower(usernameLower: String): AccountEntity? {
            return accounts.values.firstOrNull { it.usernameLower == usernameLower }
        }

        override suspend fun findAccountById(accountId: Long): AccountEntity? = accounts[accountId]

        override suspend fun insertSession(session: SessionEntity) {
            sessions[session.tokenHash] = session
        }

        override suspend fun findValidSession(tokenHash: String, nowMs: Long): SessionEntity? {
            return sessions[tokenHash]?.takeIf { it.expiresAtMs > nowMs }
        }

        override suspend fun deleteSession(tokenHash: String) {
            sessions.remove(tokenHash)
        }

        override suspend fun purgeExpiredSessions(nowMs: Long) {
            sessions.entries.removeAll { it.value.expiresAtMs <= nowMs }
        }

        override fun observeProgress(accountId: Long): Flow<CommanderProgressEntity?> {
            return progressFlow.map { it[accountId] }
        }

        override suspend fun getProgress(accountId: Long): CommanderProgressEntity? {
            return progressFlow.value[accountId]
        }

        override suspend fun upsertProgress(progress: CommanderProgressEntity) {
            progressFlow.value = progressFlow.value + (progress.accountId to progress)
        }

        override suspend fun getPlanetDelta(accountId: Long, planetId: String): PlanetDeltaEntity? {
            return deltas["${accountId}_${planetId}"]
        }

        override suspend fun upsertPlanetDelta(delta: PlanetDeltaEntity) {
            deltas[delta.compositeKey] = delta
        }

        override suspend fun deletePlanetDeltasByPrefix(accountId: Long, prefix: String) {
            val cleanPrefix = prefix.removeSuffix("%")
            deltas.entries.removeAll { it.value.accountId == accountId && it.value.planetId.startsWith(cleanPrefix) }
        }

        override suspend fun getSavedWorlds(accountId: Long): List<SavedWorldEntity> {
            return worlds.values.filter { it.accountId == accountId }.sortedByDescending { it.lastPlayedAtMs }
        }

        override suspend fun getSavedWorld(accountId: Long, worldId: String): SavedWorldEntity? {
            return worlds["${accountId}_${worldId}"]
        }

        override suspend fun upsertSavedWorld(world: SavedWorldEntity) {
            worlds[world.compositeWorldId] = world
        }

        override suspend fun deleteSavedWorld(accountId: Long, worldId: String) {
            worlds.remove("${accountId}_${worldId}")
        }
    }

    @Test
    fun `password hasher generates salted hashes and never stores plaintext`() {
        val secret = "NebulaPass!42"
        val hash1 = PasswordHasher.hashPassword(secret.toCharArray())
        val hash2 = PasswordHasher.hashPassword(secret.toCharArray())

        assertNotEquals(hash1, hash2)
        assertFalse(hash1.contains(secret))
        assertTrue(PasswordHasher.verifyPassword(secret.toCharArray(), hash1))
        assertTrue(PasswordHasher.verifyPassword(secret.toCharArray(), hash2))
        assertFalse(PasswordHasher.verifyPassword("WrongPass!42".toCharArray(), hash1))

        val token = PasswordHasher.generateSessionToken()
        assertEquals(64, token.length)
        assertNotEquals(token, PasswordHasher.sha256Hex(token))
    }

    @Test
    fun `register login logout validation and per-account isolation`() = runBlocking {
        val dao = InMemoryCosmoDao()
        val tokenStore = InMemoryTokenStore()
        val authRepo = AuthRepository(dao, tokenStore)
        val cosmoRepo = CosmoRepository(dao)

        // Input validation
        assertTrue(authRepo.register("NovaOne", "StarPass1", "StarPass2").isFailure)
        assertTrue(authRepo.register("NovaOne", "123", "123").isFailure)
        assertTrue(authRepo.register("ab", "StarPass1", "StarPass1").isFailure)

        // Register Account A
        val accountA = authRepo.register("NovaOne", "StarPass1", "StarPass1").getOrThrow()
        assertEquals("NovaOne", accountA.username)
        assertEquals(accountA, authRepo.currentSessionFlow.first())

        // Stored account hash must not contain plaintext password and session token must be hashed
        val storedA = dao.findAccountByUsernameLower("novaone")
        assertNotNull(storedA)
        assertFalse(storedA!!.passwordHash.contains("StarPass1"))

        // Duplicate username (case-insensitive) must be rejected
        assertTrue(authRepo.register("novaone", "OtherPass9", "OtherPass9").isFailure)

        // Save progress & planet deltas for Account A
        val profileA = cosmoRepo.ensureProfileExists(accountA.accountId, accountA.username).getOrThrow()
        val updatedA = profileA
            .addItem("DIAMOND", 15)
            .copy(
                level = 8L,
                hunger = 16L,
                helmetId = "armor_iron_helmet",
                unlockedPlanets = listOf("earth", "nether", "moon", "mars"),
                unlockedAchievements = listOf("Monster Hunter"),
                pickaxeUpgradeLevel = 3,
                weaponUpgradeLevel = 4,
                armorUpgradeLevel = 2,
                suitUpgradeLevel = 5,
                furnaceUpgradeLevel = 1
            )
        assertTrue(cosmoRepo.updateProfile(accountA.accountId, updatedA).isSuccess)
        assertTrue(cosmoRepo.savePlanetDelta(accountA.accountId, "earth", 9001L, mapOf("-10,34,30" to 5L)).isSuccess)

        // Logout invalidates session
        authRepo.logout()
        assertNull(authRepo.currentSessionFlow.first())

        // Register Account B and confirm isolated starting state
        val accountB = authRepo.register("AstroTwo", "MoonPass9", "MoonPass9").getOrThrow()
        assertNotEquals(accountA.accountId, accountB.accountId)
        val profileB = cosmoRepo.ensureProfileExists(accountB.accountId, accountB.username).getOrThrow()
        assertEquals(1L, profileB.level)
        assertEquals(listOf("earth"), profileB.unlockedPlanets)
        assertEquals(0L, profileB.countItem("DIAMOND"))
        assertTrue(profileB.unlockedAchievements.isEmpty())
        assertTrue(cosmoRepo.loadPlanetDelta(accountB.accountId, "earth").getOrThrow().deltas.isEmpty())

        authRepo.logout()
        assertNull(authRepo.currentSessionFlow.first())

        // Invalid credentials rejected; valid login restores Account A's progress
        assertTrue(authRepo.login("NovaOne", "WrongPassword").isFailure)
        assertTrue(authRepo.login("UnknownUser", "StarPass1").isFailure)
        assertNull(authRepo.currentSessionFlow.first())

        val reloginA = authRepo.login("NovaOne", "StarPass1").getOrThrow()
        assertEquals(accountA.accountId, reloginA.accountId)
        assertEquals(reloginA, authRepo.currentSessionFlow.first())

        val restoredA = cosmoRepo.ensureProfileExists(reloginA.accountId, reloginA.username).getOrThrow()
        assertEquals(8L, restoredA.level)
        assertEquals(16L, restoredA.hunger)
        assertEquals("armor_iron_helmet", restoredA.helmetId)
        assertEquals(listOf("earth", "nether", "moon", "mars"), restoredA.unlockedPlanets)
        assertEquals(15L, restoredA.countItem("DIAMOND"))
        assertEquals(3, restoredA.pickaxeUpgradeLevel)
        assertEquals(4, restoredA.weaponUpgradeLevel)
        assertEquals(2, restoredA.armorUpgradeLevel)
        assertEquals(5, restoredA.suitUpgradeLevel)
        assertEquals(1, restoredA.furnaceUpgradeLevel)
        assertEquals(5L, cosmoRepo.loadPlanetDelta(reloginA.accountId, "earth").getOrThrow().deltas["-10,34,30"])

        // Domain-entity round-trip check
        val roundTripped = updatedA.toEntity(1234L).toDomain()
        assertEquals(updatedA.level, roundTripped.level)
        assertEquals(updatedA.hunger, roundTripped.hunger)
        assertEquals(updatedA.helmetId, roundTripped.helmetId)
        assertEquals(updatedA.unlockedPlanets, roundTripped.unlockedPlanets)
        assertEquals(updatedA.countItem("DIAMOND"), roundTripped.countItem("DIAMOND"))
        assertEquals(3, roundTripped.pickaxeUpgradeLevel)
        assertEquals(4, roundTripped.weaponUpgradeLevel)
        assertEquals(2, roundTripped.armorUpgradeLevel)
        assertEquals(5, roundTripped.suitUpgradeLevel)
        assertEquals(1, roundTripped.furnaceUpgradeLevel)
        assertEquals(mapOf("a" to 3L), decodeLongMap(encodeLongMap(mapOf("a" to 3L))))
        assertEquals(listOf("earth", "moon"), decodeCsv("earth,moon"))

        // Multi-world creation without requiring a seed preserves independent worlds
        val initialWorlds = cosmoRepo.listSavedWorlds(reloginA.accountId).getOrThrow()
        assertEquals(1, initialWorlds.size)
        val created = cosmoRepo.createSavedWorld(
            accountId = reloginA.accountId,
            name = "Frontier Two",
            gameMode = "SURVIVAL",
            optionalSeedText = null,
            planetId = "earth"
        ).getOrThrow()
        assertTrue(created.seed > 0L)
        val updatedWorlds = cosmoRepo.listSavedWorlds(reloginA.accountId).getOrThrow()
        assertEquals(2, updatedWorlds.size)
        assertTrue(cosmoRepo.loadPlanetDelta(reloginA.accountId, "earth", created.worldId).getOrThrow().deltas.isEmpty())
        assertEquals(5L, cosmoRepo.loadPlanetDelta(reloginA.accountId, "earth", "default").getOrThrow().deltas["-10,34,30"])
    }
}
