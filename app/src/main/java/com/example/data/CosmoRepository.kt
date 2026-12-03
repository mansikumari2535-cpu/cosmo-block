package com.example.data

import com.example.data.local.CosmoDao
import com.example.data.local.PlanetDeltaEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class CosmoRepository(
    private val dao: CosmoDao
) {
    fun observeProfile(accountId: Long): Flow<CommanderProfile> {
        return dao.observeProgress(accountId)
            .map { entity ->
                entity?.toDomain() ?: CommanderProfile(accountId = accountId)
            }
    }

    suspend fun ensureProfileExists(accountId: Long, username: String): Result<CommanderProfile> =
        withContext(Dispatchers.IO) {
            try {
                val existing = dao.getProgress(accountId)
                if (existing != null) {
                    Result.success(existing.toDomain())
                } else {
                    val initial = CommanderProfile(
                        accountId = accountId,
                        commanderName = username.trim().ifBlank { "Steve" }.take(40)
                    )
                    dao.upsertProgress(initial.toEntity(System.currentTimeMillis()))
                    Result.success(initial)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun updateProfile(accountId: Long, profile: CommanderProfile): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val clean = profile.copy(
                    accountId = accountId,
                    commanderName = profile.commanderName.trim().ifBlank { "Steve" }.take(40),
                    xp = profile.xp.coerceAtLeast(0L),
                    level = profile.level.coerceIn(1L, 999L),
                    health = profile.health.coerceIn(0L, 40L),
                    maxHealth = profile.maxHealth.coerceIn(20L, 40L),
                    hunger = profile.hunger.coerceIn(0L, 20L),
                    unlockedPlanets = profile.unlockedPlanets.distinct().take(24),
                    defeatedBosses = profile.defeatedBosses.distinct().take(24),
                    completedMissions = profile.completedMissions.distinct().take(60),
                    unlockedAchievements = profile.unlockedAchievements.distinct().take(60),
                    slots = CommanderProfile.normalizeSlots(profile.slots, CommanderProfile.TOTAL_SLOTS),
                    chestSlots = CommanderProfile.normalizeSlots(profile.chestSlots, CommanderProfile.CHEST_SLOTS),
                    pickaxeUpgradeLevel = profile.pickaxeUpgradeLevel.coerceIn(0, CommanderProfile.MAX_UPGRADE_LEVEL),
                    weaponUpgradeLevel = profile.weaponUpgradeLevel.coerceIn(0, CommanderProfile.MAX_UPGRADE_LEVEL),
                    armorUpgradeLevel = profile.armorUpgradeLevel.coerceIn(0, CommanderProfile.MAX_UPGRADE_LEVEL),
                    suitUpgradeLevel = profile.suitUpgradeLevel.coerceIn(0, CommanderProfile.MAX_UPGRADE_LEVEL),
                    furnaceUpgradeLevel = profile.furnaceUpgradeLevel.coerceIn(0, CommanderProfile.MAX_UPGRADE_LEVEL)
                )
                dao.upsertProgress(clean.toEntity(System.currentTimeMillis()))
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun loadPlanetDelta(accountId: Long, planetId: String): Result<PlanetDelta> =
        withContext(Dispatchers.IO) {
            try {
                val existing = dao.getPlanetDelta(accountId, planetId)
                if (existing != null) {
                    Result.success(
                        PlanetDelta(
                            accountId = accountId,
                            planetId = existing.planetId,
                            seed = existing.seed,
                            deltas = decodeLongMap(existing.deltasEncoded)
                        )
                    )
                } else {
                    val seed = ((planetId.hashCode().toLong() xor (accountId * 31L)) and 0x7FFFFFFFL) + 1337L
                    val entity = PlanetDeltaEntity(
                        compositeKey = "${accountId}_${planetId}",
                        accountId = accountId,
                        planetId = planetId,
                        seed = seed,
                        deltasEncoded = "",
                        updatedAtMs = System.currentTimeMillis()
                    )
                    dao.upsertPlanetDelta(entity)
                    Result.success(PlanetDelta(accountId = accountId, planetId = planetId, seed = seed))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun savePlanetDelta(
        accountId: Long,
        planetId: String,
        seed: Long,
        deltas: Map<String, Long>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val entity = PlanetDeltaEntity(
                compositeKey = "${accountId}_${planetId}",
                accountId = accountId,
                planetId = planetId,
                seed = seed,
                deltasEncoded = encodeLongMap(deltas),
                updatedAtMs = System.currentTimeMillis()
            )
            dao.upsertPlanetDelta(entity)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
