package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "accounts",
    indices = [Index(value = ["usernameLower"], unique = true)]
)
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val username: String,
    val usernameLower: String,
    val passwordHash: String,
    val createdAtMs: Long
)

@Entity(
    tableName = "sessions",
    foreignKeys = [
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["accountId"])]
)
data class SessionEntity(
    @PrimaryKey val tokenHash: String,
    val accountId: Long,
    val createdAtMs: Long,
    val expiresAtMs: Long
)

@Entity(
    tableName = "commander_progress",
    foreignKeys = [
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class CommanderProgressEntity(
    @PrimaryKey val accountId: Long,
    val commanderName: String,
    val gameMode: String,
    val activePlanetId: String,
    val equippedSuitId: String,
    val equippedToolId: String,
    val xp: Long,
    val level: Long,
    val health: Long,
    val maxHealth: Long,
    val hunger: Long,
    val armorEncoded: String,
    val unlockedPlanetsCsv: String,
    val defeatedBossesCsv: String,
    val completedMissionsCsv: String,
    val unlockedAchievementsCsv: String,
    val slotsEncoded: String,
    val chestSlotsEncoded: String,
    val furnaceEncoded: String,
    val musicEnabled: Boolean,
    val sfxEnabled: Boolean,
    val thirdPersonCamera: Boolean,
    val selectedCharacterId: String = "alex_nova",
    val unlockedCharactersCsv: String = "alex_nova,luna_star",
    val customCharacterEncoded: String = "",
    val graphicsQuality: String = "MEDIUM",
    val musicVolume: Float = 0.70f,
    val sfxVolume: Float = 0.85f,
    val lookSensitivity: Float = 1.0f,
    val touchControlsEnabled: Boolean = true,
    val updatedAtMs: Long
)

@Entity(
    tableName = "planet_deltas",
    foreignKeys = [
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["accountId", "planetId"], unique = true)]
)
data class PlanetDeltaEntity(
    @PrimaryKey val compositeKey: String,
    val accountId: Long,
    val planetId: String,
    val seed: Long,
    val deltasEncoded: String,
    val updatedAtMs: Long
)

@Entity(
    tableName = "saved_worlds",
    foreignKeys = [
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["accountId", "lastPlayedAtMs"])]
)
data class SavedWorldEntity(
    @PrimaryKey val compositeWorldId: String,
    val worldId: String,
    val accountId: Long,
    val name: String,
    val seed: Long,
    val gameMode: String,
    val activePlanetId: String,
    val createdAtMs: Long,
    val lastPlayedAtMs: Long
)
