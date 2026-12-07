package com.example.data

import com.example.data.local.CosmoDao
import com.example.data.local.PlanetDeltaEntity
import com.example.data.local.SavedWorldEntity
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
                    health = profile.health.coerceIn(0L, 48L),
                    maxHealth = profile.maxHealth.coerceIn(20L, 48L),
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
                    furnaceUpgradeLevel = profile.furnaceUpgradeLevel.coerceIn(0, CommanderProfile.MAX_UPGRADE_LEVEL),
                    selectedCharacterId = CharacterCatalog.normalizeSelectedCharacter(
                        profile.selectedCharacterId,
                        profile.unlockedCharacters
                    ),
                    unlockedCharacters = (CharacterCatalog.STARTER_IDS + profile.unlockedCharacters).distinct().take(24),
                    customCharacterEncoded = profile.customCharacterEncoded.take(512),
                    graphicsQuality = profile.graphicsQuality.ifBlank { "MEDIUM" },
                    musicVolume = profile.musicVolume.coerceIn(0f, 1f),
                    sfxVolume = profile.sfxVolume.coerceIn(0f, 1f),
                    lookSensitivity = profile.lookSensitivity.coerceIn(0.25f, 3.0f)
                )
                dao.upsertProgress(clean.toEntity(System.currentTimeMillis()))
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun listSavedWorlds(accountId: Long): Result<List<SavedWorldSummary>> =
        withContext(Dispatchers.IO) {
            try {
                var rows = dao.getSavedWorlds(accountId)
                if (rows.isEmpty()) {
                    val now = System.currentTimeMillis()
                    val existingEarth = dao.getPlanetDelta(accountId, "earth")
                    val prog = dao.getProgress(accountId)
                    val seed = existingEarth?.seed ?: (((accountId * 7919L) + 133742L) and 0x7FFFFFFFL)
                    val defaultEntity = SavedWorldEntity(
                        compositeWorldId = "${accountId}_default",
                        worldId = "default",
                        accountId = accountId,
                        name = "Cosmo Earth",
                        seed = seed,
                        gameMode = prog?.gameMode ?: GameMode.SURVIVAL.name,
                        activePlanetId = prog?.activePlanetId ?: "earth",
                        createdAtMs = now,
                        lastPlayedAtMs = now
                    )
                    dao.upsertSavedWorld(defaultEntity)
                    rows = dao.getSavedWorlds(accountId)
                }
                Result.success(
                    rows.map {
                        SavedWorldSummary(
                            worldId = it.worldId,
                            name = it.name,
                            seed = it.seed,
                            gameMode = it.gameMode,
                            activePlanetId = it.activePlanetId,
                            createdAtMs = it.createdAtMs,
                            lastPlayedAtMs = it.lastPlayedAtMs
                        )
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun createSavedWorld(
        accountId: Long,
        name: String,
        gameMode: String,
        optionalSeedText: String?,
        planetId: String = "earth"
    ): Result<SavedWorldSummary> = withContext(Dispatchers.IO) {
        try {
            val existing = dao.getSavedWorlds(accountId)
            val now = System.currentTimeMillis()
            val worldId = "w_${now.toString(36)}_${(existing.size + 1)}"
            val cleanName = name.trim().take(40).ifBlank { "Cosmo World ${existing.size + 1}" }
            val resolvedSeed = WorldSeedHelper.resolveOptionalSeed(
                optionalSeedText,
                now xor (accountId * 7919L) xor existing.size.toLong()
            )
            val cleanMode = if (gameMode == GameMode.CREATIVE.name) GameMode.CREATIVE.name else GameMode.SURVIVAL.name
            val cleanPlanet = planetId.ifBlank { "earth" }
            val entity = SavedWorldEntity(
                compositeWorldId = "${accountId}_${worldId}",
                worldId = worldId,
                accountId = accountId,
                name = cleanName,
                seed = resolvedSeed,
                gameMode = cleanMode,
                activePlanetId = cleanPlanet,
                createdAtMs = now,
                lastPlayedAtMs = now
            )
            dao.upsertSavedWorld(entity)
            val scopedKey = WorldSeedHelper.scopedPlanetKey(worldId, cleanPlanet)
            val planetSeed = WorldSeedHelper.planetSeedForWorld(resolvedSeed, cleanPlanet)
            dao.upsertPlanetDelta(
                PlanetDeltaEntity(
                    compositeKey = "${accountId}_${scopedKey}",
                    accountId = accountId,
                    planetId = scopedKey,
                    seed = planetSeed,
                    deltasEncoded = "",
                    updatedAtMs = now
                )
            )
            Result.success(
                SavedWorldSummary(
                    worldId = worldId,
                    name = cleanName,
                    seed = resolvedSeed,
                    gameMode = cleanMode,
                    activePlanetId = cleanPlanet,
                    createdAtMs = now,
                    lastPlayedAtMs = now
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateSavedWorldState(
        accountId: Long,
        worldId: String,
        activePlanetId: String,
        gameMode: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val cleanId = worldId.trim().ifBlank { "default" }
            val existing = dao.getSavedWorld(accountId, cleanId)
            if (existing != null) {
                dao.upsertSavedWorld(
                    existing.copy(
                        activePlanetId = activePlanetId,
                        gameMode = gameMode,
                        lastPlayedAtMs = System.currentTimeMillis()
                    )
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteSavedWorld(accountId: Long, worldId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                dao.deleteSavedWorld(accountId, worldId)
                if (worldId != "default") {
                    dao.deletePlanetDeltasByPrefix(accountId, "$worldId:%")
                }
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun loadPlanetDelta(
        accountId: Long,
        planetId: String,
        worldId: String = "default"
    ): Result<PlanetDelta> =
        withContext(Dispatchers.IO) {
            try {
                val cleanWorldId = worldId.trim().ifBlank { "default" }
                val scopedKey = WorldSeedHelper.scopedPlanetKey(cleanWorldId, planetId)
                val existing = dao.getPlanetDelta(accountId, scopedKey)
                if (existing != null) {
                    Result.success(
                        PlanetDelta(
                            accountId = accountId,
                            worldId = cleanWorldId,
                            planetId = planetId,
                            seed = existing.seed,
                            deltas = decodeLongMap(existing.deltasEncoded)
                        )
                    )
                } else {
                    val savedWorld = dao.getSavedWorld(accountId, cleanWorldId)
                    val seed = if (savedWorld != null) {
                        WorldSeedHelper.planetSeedForWorld(savedWorld.seed, planetId)
                    } else {
                        ((planetId.hashCode().toLong() xor (accountId * 31L)) and 0x7FFFFFFFL) + 1337L
                    }
                    val entity = PlanetDeltaEntity(
                        compositeKey = "${accountId}_${scopedKey}",
                        accountId = accountId,
                        planetId = scopedKey,
                        seed = seed,
                        deltasEncoded = "",
                        updatedAtMs = System.currentTimeMillis()
                    )
                    dao.upsertPlanetDelta(entity)
                    Result.success(
                        PlanetDelta(
                            accountId = accountId,
                            worldId = cleanWorldId,
                            planetId = planetId,
                            seed = seed
                        )
                    )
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
        deltas: Map<String, Long>,
        worldId: String = "default"
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val cleanWorldId = worldId.trim().ifBlank { "default" }
            val scopedKey = WorldSeedHelper.scopedPlanetKey(cleanWorldId, planetId)
            val entity = PlanetDeltaEntity(
                compositeKey = "${accountId}_${scopedKey}",
                accountId = accountId,
                planetId = scopedKey,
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
