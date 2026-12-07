package com.example.data

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.local.AccountEntity
import com.example.data.local.CommanderProgressEntity
import com.example.data.local.CosmoDao
import com.example.data.local.SessionEntity
import com.example.data.security.PasswordHasher
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(name = "cosmo_auth_session")

interface SessionTokenStore {
    val tokenFlow: Flow<String?>
    suspend fun saveToken(token: String)
    suspend fun clearToken()
}

private class DataStoreSessionTokenStore(
    private val context: Context
) : SessionTokenStore {
    private val sessionTokenKey = stringPreferencesKey("session_token")

    override val tokenFlow: Flow<String?> = context.applicationContext.authDataStore.data
        .map { prefs -> prefs[sessionTokenKey] }

    override suspend fun saveToken(token: String) {
        context.applicationContext.authDataStore.edit { prefs ->
            prefs[sessionTokenKey] = token
        }
    }

    override suspend fun clearToken() {
        context.applicationContext.authDataStore.edit { prefs ->
            prefs.remove(sessionTokenKey)
        }
    }
}

class AuthRepository(
    private val dao: CosmoDao,
    private val tokenStore: SessionTokenStore
) {
    constructor(context: Context, dao: CosmoDao) : this(dao, DataStoreSessionTokenStore(context))

    val currentSessionFlow: Flow<AccountSession?> = tokenStore.tokenFlow
        .map { rawToken ->
            if (rawToken == null) return@map null
            val tokenHash = PasswordHasher.sha256Hex(rawToken)
            val now = System.currentTimeMillis()
            val session = dao.findValidSession(tokenHash, now) ?: return@map null
            val account = dao.findAccountById(session.accountId) ?: return@map null
            AccountSession(accountId = account.id, username = account.username)
        }
        .flowOn(Dispatchers.IO)

    suspend fun register(
        username: String,
        password: String,
        confirmPassword: String
    ): Result<AccountSession> = withContext(Dispatchers.IO) {
        try {
            val cleanUser = username.trim()
            if (cleanUser.length < 3 || cleanUser.length > 24) {
                return@withContext Result.failure(
                    IllegalArgumentException("Username must be between 3 and 24 characters.")
                )
            }
            if (!USERNAME_REGEX.matches(cleanUser)) {
                return@withContext Result.failure(
                    IllegalArgumentException("Username may only contain letters, numbers, '_' and '-'.")
                )
            }
            if (password.length < 6 || password.length > 128) {
                return@withContext Result.failure(
                    IllegalArgumentException("Password must be at least 6 characters long.")
                )
            }
            if (password != confirmPassword) {
                return@withContext Result.failure(
                    IllegalArgumentException("Passwords do not match.")
                )
            }

            val lower = cleanUser.lowercase()
            if (dao.findAccountByUsernameLower(lower) != null) {
                return@withContext Result.failure(
                    IllegalArgumentException("Username '$cleanUser' is already taken.")
                )
            }

            val now = System.currentTimeMillis()
            val passwordChars = password.toCharArray()
            val passwordHash = PasswordHasher.hashPassword(passwordChars)
            passwordChars.fill('\u0000')

            val accountId = dao.insertAccount(
                AccountEntity(
                    username = cleanUser,
                    usernameLower = lower,
                    passwordHash = passwordHash,
                    createdAtMs = now
                )
            )

            val initial = CommanderProfile(accountId = accountId, commanderName = cleanUser)
            dao.upsertProgress(initial.toEntity(now))

            val session = createAndPersistSession(accountId, cleanUser, now)
            Result.success(session)
        } catch (e: CancellationException) {
            throw e
        } catch (_: SQLiteConstraintException) {
            Result.failure(IllegalArgumentException("That username is already taken."))
        } catch (e: Exception) {
            Result.failure(IllegalStateException(e.localizedMessage ?: "Account creation failed."))
        }
    }

    suspend fun login(
        username: String,
        password: String
    ): Result<AccountSession> = withContext(Dispatchers.IO) {
        try {
            val cleanUser = username.trim()
            if (cleanUser.isEmpty() || password.isEmpty()) {
                return@withContext Result.failure(
                    IllegalArgumentException("Please enter both username and password.")
                )
            }

            val account = dao.findAccountByUsernameLower(cleanUser.lowercase())
                ?: return@withContext Result.failure(
                    IllegalArgumentException("Invalid username or password.")
                )

            val passwordChars = password.toCharArray()
            val valid = PasswordHasher.verifyPassword(passwordChars, account.passwordHash)
            passwordChars.fill('\u0000')

            if (!valid) {
                return@withContext Result.failure(
                    IllegalArgumentException("Invalid username or password.")
                )
            }

            val now = System.currentTimeMillis()
            dao.purgeExpiredSessions(now)
            val session = createAndPersistSession(account.id, account.username, now)
            Result.success(session)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(e.localizedMessage ?: "Login failed."))
        }
    }

    suspend fun logout() = withContext(Dispatchers.IO) {
        val rawToken = tokenStore.tokenFlow.first()
        if (rawToken != null) {
            dao.deleteSession(PasswordHasher.sha256Hex(rawToken))
        }
        tokenStore.clearToken()
    }

    private suspend fun createAndPersistSession(
        accountId: Long,
        username: String,
        nowMs: Long
    ): AccountSession {
        val rawToken = PasswordHasher.generateSessionToken()
        val tokenHash = PasswordHasher.sha256Hex(rawToken)
        dao.insertSession(
            SessionEntity(
                tokenHash = tokenHash,
                accountId = accountId,
                createdAtMs = nowMs,
                expiresAtMs = nowMs + SESSION_DURATION_MS
            )
        )
        tokenStore.saveToken(rawToken)
        return AccountSession(accountId = accountId, username = username)
    }

    companion object {
        private val USERNAME_REGEX = Regex("^[A-Za-z0-9_\\-]+$")
        private const val SESSION_DURATION_MS = 30L * 24L * 60L * 60L * 1000L
    }
}

internal fun CommanderProfile.toEntity(nowMs: Long): CommanderProgressEntity {
    val upgradesPacked = listOf(
        pickaxeUpgradeLevel,
        weaponUpgradeLevel,
        armorUpgradeLevel,
        suitUpgradeLevel,
        furnaceUpgradeLevel
    ).joinToString(",")
    val armorPacked = listOf(helmetId, chestplateId, leggingsId, bootsId, upgradesPacked).joinToString("|")
    val furnacePacked = encodeSlots(listOf(furnaceInput, furnaceFuel, furnaceOutput), 3)
    return CommanderProgressEntity(
        accountId = accountId,
        commanderName = commanderName,
        gameMode = gameMode,
        activePlanetId = activePlanetId,
        equippedSuitId = equippedSuitId,
        equippedToolId = equippedToolId,
        xp = xp,
        level = level,
        health = health,
        maxHealth = maxHealth,
        hunger = hunger,
        armorEncoded = armorPacked,
        unlockedPlanetsCsv = unlockedPlanets.joinToString(","),
        defeatedBossesCsv = defeatedBosses.joinToString(","),
        completedMissionsCsv = completedMissions.joinToString(","),
        unlockedAchievementsCsv = unlockedAchievements.joinToString(","),
        slotsEncoded = encodeSlots(slots, CommanderProfile.TOTAL_SLOTS),
        chestSlotsEncoded = encodeSlots(chestSlots, CommanderProfile.CHEST_SLOTS),
        furnaceEncoded = furnacePacked,
        musicEnabled = musicEnabled,
        sfxEnabled = sfxEnabled,
        thirdPersonCamera = thirdPersonCamera,
        selectedCharacterId = activeCharacter().id,
        unlockedCharactersCsv = unlockedCharacters.joinToString(","),
        customCharacterEncoded = customCharacterEncoded,
        graphicsQuality = graphicsQuality,
        musicVolume = musicVolume,
        sfxVolume = sfxVolume,
        lookSensitivity = lookSensitivity,
        touchControlsEnabled = touchControlsEnabled,
        updatedAtMs = nowMs
    )
}

internal fun CommanderProgressEntity.toDomain(): CommanderProfile {
    val armorParts = armorEncoded.split('|')
    val upgradeParts = armorParts.getOrElse(4) { "" }.split(',')
    val fSlots = decodeSlots(furnaceEncoded, 3)
    val unlockedChars = decodeCsv(unlockedCharactersCsv).ifEmpty { CharacterCatalog.STARTER_IDS }
    return CommanderProfile(
        accountId = accountId,
        commanderName = commanderName,
        gameMode = gameMode,
        activePlanetId = activePlanetId,
        equippedSuitId = equippedSuitId,
        equippedToolId = equippedToolId,
        xp = xp,
        level = level,
        health = health,
        maxHealth = maxHealth,
        hunger = hunger,
        helmetId = armorParts.getOrElse(0) { "" },
        chestplateId = armorParts.getOrElse(1) { "" },
        leggingsId = armorParts.getOrElse(2) { "" },
        bootsId = armorParts.getOrElse(3) { "" },
        unlockedPlanets = decodeCsv(unlockedPlanetsCsv).ifEmpty { listOf("earth") },
        defeatedBosses = decodeCsv(defeatedBossesCsv),
        completedMissions = decodeCsv(completedMissionsCsv),
        unlockedAchievements = decodeCsv(unlockedAchievementsCsv),
        slots = decodeSlots(slotsEncoded, CommanderProfile.TOTAL_SLOTS),
        chestSlots = decodeSlots(chestSlotsEncoded, CommanderProfile.CHEST_SLOTS),
        furnaceInput = fSlots.getOrElse(0) { InventorySlot() },
        furnaceFuel = fSlots.getOrElse(1) { InventorySlot() },
        furnaceOutput = fSlots.getOrElse(2) { InventorySlot() },
        musicEnabled = musicEnabled,
        sfxEnabled = sfxEnabled,
        thirdPersonCamera = thirdPersonCamera,
        pickaxeUpgradeLevel = upgradeParts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, CommanderProfile.MAX_UPGRADE_LEVEL) ?: 0,
        weaponUpgradeLevel = upgradeParts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, CommanderProfile.MAX_UPGRADE_LEVEL) ?: 0,
        armorUpgradeLevel = upgradeParts.getOrNull(2)?.toIntOrNull()?.coerceIn(0, CommanderProfile.MAX_UPGRADE_LEVEL) ?: 0,
        suitUpgradeLevel = upgradeParts.getOrNull(3)?.toIntOrNull()?.coerceIn(0, CommanderProfile.MAX_UPGRADE_LEVEL) ?: 0,
        furnaceUpgradeLevel = upgradeParts.getOrNull(4)?.toIntOrNull()?.coerceIn(0, CommanderProfile.MAX_UPGRADE_LEVEL) ?: 0,
        selectedCharacterId = CharacterCatalog.normalizeSelectedCharacter(selectedCharacterId, unlockedChars),
        unlockedCharacters = unlockedChars,
        customCharacterEncoded = customCharacterEncoded,
        graphicsQuality = graphicsQuality.ifBlank { "MEDIUM" },
        musicVolume = musicVolume.coerceIn(0f, 1f),
        sfxVolume = sfxVolume.coerceIn(0f, 1f),
        lookSensitivity = lookSensitivity.coerceIn(0.25f, 3.0f),
        touchControlsEnabled = touchControlsEnabled
    ).withEvaluatedCharacterUnlocks()
}

internal fun encodeSlots(slots: List<InventorySlot>, size: Int): String {
    return (0 until size).joinToString(";") { idx ->
        val s = slots.getOrNull(idx)
        if (s == null || s.isEmpty) "" else "${s.itemId}:${s.count}"
    }
}

internal fun decodeSlots(raw: String, size: Int): List<InventorySlot> {
    if (raw.isBlank()) return List(size) { InventorySlot() }
    val parts = raw.split(';')
    return List(size) { idx ->
        val entry = parts.getOrNull(idx).orEmpty()
        val colon = entry.indexOf(':')
        if (colon <= 0) {
            InventorySlot()
        } else {
            val id = entry.substring(0, colon)
            val cnt = entry.substring(colon + 1).toIntOrNull() ?: 0
            if (id.isBlank() || cnt <= 0) InventorySlot() else InventorySlot(id, cnt.coerceAtMost(64))
        }
    }
}

internal fun encodeLongMap(map: Map<String, Long>): String {
    return map.entries
        .filter { it.value != 0L }
        .joinToString(";") { "${it.key}=${it.value}" }
}

internal fun decodeLongMap(raw: String): Map<String, Long> {
    if (raw.isBlank()) return emptyMap()
    val out = LinkedHashMap<String, Long>()
    for (pair in raw.split(';')) {
        val idx = pair.indexOf('=')
        if (idx <= 0) continue
        val k = pair.substring(0, idx)
        val v = pair.substring(idx + 1).toLongOrNull() ?: continue
        out[k] = v
    }
    return out
}

internal fun decodeCsv(raw: String): List<String> {
    if (raw.isBlank()) return emptyList()
    return raw.split(',').filter { it.isNotBlank() }
}
