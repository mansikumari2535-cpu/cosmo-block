package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CosmoDao {
    // --- Accounts ---
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAccount(account: AccountEntity): Long

    @Query("SELECT * FROM accounts WHERE usernameLower = :usernameLower LIMIT 1")
    suspend fun findAccountByUsernameLower(usernameLower: String): AccountEntity?

    @Query("SELECT * FROM accounts WHERE id = :accountId LIMIT 1")
    suspend fun findAccountById(accountId: Long): AccountEntity?

    // --- Sessions ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: SessionEntity)

    @Query("SELECT * FROM sessions WHERE tokenHash = :tokenHash AND expiresAtMs > :nowMs LIMIT 1")
    suspend fun findValidSession(tokenHash: String, nowMs: Long): SessionEntity?

    @Query("DELETE FROM sessions WHERE tokenHash = :tokenHash")
    suspend fun deleteSession(tokenHash: String)

    @Query("DELETE FROM sessions WHERE expiresAtMs <= :nowMs")
    suspend fun purgeExpiredSessions(nowMs: Long)

    // --- Commander Progress (strictly scoped by accountId) ---
    @Query("SELECT * FROM commander_progress WHERE accountId = :accountId LIMIT 1")
    fun observeProgress(accountId: Long): Flow<CommanderProgressEntity?>

    @Query("SELECT * FROM commander_progress WHERE accountId = :accountId LIMIT 1")
    suspend fun getProgress(accountId: Long): CommanderProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: CommanderProgressEntity)

    // --- Planet Deltas (strictly scoped by accountId) ---
    @Query("SELECT * FROM planet_deltas WHERE accountId = :accountId AND planetId = :planetId LIMIT 1")
    suspend fun getPlanetDelta(accountId: Long, planetId: String): PlanetDeltaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlanetDelta(delta: PlanetDeltaEntity)

    @Query("DELETE FROM planet_deltas WHERE accountId = :accountId AND planetId LIKE :prefix")
    suspend fun deletePlanetDeltasByPrefix(accountId: Long, prefix: String)

    // --- Saved Worlds (strictly scoped by accountId) ---
    @Query("SELECT * FROM saved_worlds WHERE accountId = :accountId ORDER BY lastPlayedAtMs DESC")
    suspend fun getSavedWorlds(accountId: Long): List<SavedWorldEntity>

    @Query("SELECT * FROM saved_worlds WHERE accountId = :accountId AND worldId = :worldId LIMIT 1")
    suspend fun getSavedWorld(accountId: Long, worldId: String): SavedWorldEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavedWorld(world: SavedWorldEntity)

    @Query("DELETE FROM saved_worlds WHERE accountId = :accountId AND worldId = :worldId")
    suspend fun deleteSavedWorld(accountId: Long, worldId: String)
}
