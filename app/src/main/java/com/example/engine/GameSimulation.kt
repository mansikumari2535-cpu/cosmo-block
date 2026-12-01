package com.example.engine

import androidx.compose.ui.graphics.Color
import com.example.audio.CosmoAudioEngine
import com.example.data.BossDef
import com.example.data.BlockType
import com.example.data.CommanderProfile
import com.example.data.GameCatalog
import com.example.data.GameItem
import com.example.data.ItemCategory
import com.example.data.PlanetDef
import com.example.data.ToolType
import com.example.engine.pipeline.Camera3D
import kotlin.math.abs

data class HudSnapshot(
    val health: Long,
    val maxHealth: Long,
    val hunger: Long,
    val oxygen: Int,
    val maxOxygen: Int,
    val armorPoints: Int,
    val xp: Long = 0L,
    val level: Long = 1L,
    val activePlanetName: String = "Earth",
    val isSubmerged: Boolean = false,
    val oxygenDraining: Boolean = false,
    val activeBossName: String? = null,
    val activeBossTitle: String? = null,
    val activeBossHp: Int = 0,
    val activeBossMaxHp: Int = 1,
    val bossAbilityBanner: String? = null,
    val targetBlockName: String? = null,
    val miningProgress: Float = 0f,
    val nearLaunchpad: Boolean = false,
    val nearChest: Boolean = false,
    val hazardActive: Boolean = false,
    val dayTimeNormalized: Float = 0.25f,
    val biomeName: String = "Plains",
    val playerX: Int = 0,
    val playerY: Int = 40,
    val playerZ: Int = 0,
    val dayPhaseLabel: String = "Day",
    val isNight: Boolean = false
)

interface SimulationCallbacks {
    fun onBlockMined(block: BlockType, dropItemId: String?)
    fun onBlockPlaced(block: BlockType)
    fun onEnemyDefeated(enemyName: String)
    fun onPlayerDamaged(amount: Int)
    fun onHungerChanged(newHunger: Long)
    fun onEatHeldItem(item: GameItem)
    fun onOpenCraftingTable()
    fun onOpenFurnace()
    fun onOpenChest()
    fun onOpenSpaceMap()
    fun onOpenUpgradeForge()
    fun onVerityWardenDefeated()
    fun onPokemonDefeated(species: Any)
}

class GameSimulation(
    var world: PlanetWorld,
    val audio: CosmoAudioEngine,
    val callbacks: SimulationCallbacks,
    initialProfile: CommanderProfile? = null
) {
    var profile: CommanderProfile = initialProfile ?: CommanderProfile()
    val camera = Camera3D()

    var playerX: Float = 8f
        get() = camera.x
        set(value) { field = value; camera.x = value }
    var playerY: Float = 68f
        get() = camera.y
        set(value) { field = value; camera.y = value }
    var playerZ: Float = 8f
        get() = camera.z
        set(value) { field = value; camera.z = value }

    var moveInputX: Float = 0f
    var moveInputY: Float = 0f
    var jumpPressed: Boolean = false
    var flyDownPressed: Boolean = false
    var sprintMode: Boolean = false
    var sneakMode: Boolean = false
    var flyMode: Boolean = false
    var thirdPersonCamera: Boolean = false

    var isMiningHeld: Boolean = false
    var miningProgress: Float = 0f
    var swingAnim: Float = 0f
    var walkAnim: Float = 0f

    var dayTimeNormalized: Float = 0.2f
    val dayPhaseLabel: String get() = DayNightAtmosphere.computePhase(dayTimeNormalized).label
    val isNight: Boolean get() = DayNightAtmosphere.computePhase(dayTimeNormalized).isNight

    val CHUNK_SIZE = 16
    val ACTIVE_CHUNK_RADIUS = 4

    val enemies = mutableListOf<Any>()
    val primedTnts = mutableListOf<Any>()
    val projectiles = mutableListOf<Any>()
    val particles = mutableListOf<Any>()

    var currentHit: Any? = null
    var targetBlockName: String = "Air"
    var biomeName: String = "Overworld"
    var hazardActive: Boolean = false

    var activeBossName: String? = null
    var activeBossTitle: String? = null
    var activeBossHp: Int = 0
    var activeBossMaxHp: Int = 0
    var bossAbilityBanner: String? = null

    val nearLaunchpad: Boolean get() = world.getBlockId(playerX.toInt(), (playerY - 1).toInt(), playerZ.toInt()) == BlockType.LAUNCHPAD.id
    val nearChest: Boolean get() = world.getBlockId(playerX.toInt(), playerY.toInt(), playerZ.toInt()) == BlockType.STORAGE_CHEST.id

    val heldItemId: String get() = profile.hotbarSlot(0).itemId
    val heldItemCategory: ItemCategory? get() = GameCatalog.getItem(heldItemId)?.category
    val heldItemColor: Color get() = GameCatalog.getItem(heldItemId)?.let { Color(it.colorArgb) } ?: Color.Gray
    val selectedBlock: BlockType? get() = GameCatalog.getItem(heldItemId)?.blockType
    val equippedToolType: ToolType get() = GameCatalog.getItem(heldItemId)?.toolType ?: ToolType.NONE
    val equippedToolTier: Int get() = GameCatalog.getItem(heldItemId)?.toolTier ?: 0
    val miningPower: Float get() = GameCatalog.getItem(heldItemId)?.miningSpeedMultiplier ?: 1.0f
    val attackDamage: Float get() = (GameCatalog.getItem(heldItemId)?.attackDamageBonus ?: 1f) + profile.upgradeLevelOf(com.example.data.UpgradeTrack.COMBAT) * 3f

    val armorPoints: Int get() = profile.totalArmorPoints()
    val suitTier: Int get() = GameCatalog.getItem(profile.equippedSuitId)?.suitTier ?: 1
    val suitColor: Color get() = GameCatalog.getItem(profile.equippedSuitId)?.let { Color(it.colorArgb) } ?: Color.Gray
    val moveSpeedBonusMultiplier: Float get() = 1.0f + profile.upgradeLevelOf(com.example.data.UpgradeTrack.SUIT) * 0.08f

    val fortuneBonusChance: Float get() = profile.upgradeLevelOf(com.example.data.UpgradeTrack.MINING) * 0.12f
    val attackCooldownMultiplier: Float get() = 1.0f - profile.upgradeLevelOf(com.example.data.UpgradeTrack.COMBAT) * 0.05f

    fun chunkKey(cx: Int, cz: Int): Long = (cx.toLong() shl 32) or (cz.toLong() and 0xFFFFFFFFL)
    fun isChunkDirty(cx: Int, cz: Int): Boolean = false
    fun clearChunkDirty(cx: Int, cz: Int) {}
    fun isChunkVisible(cx: Int, cz: Int): Boolean = abs(cx - (playerX.toInt() shr 4)) <= ACTIVE_CHUNK_RADIUS && abs(cz - (playerZ.toInt() shr 4)) <= ACTIVE_CHUNK_RADIUS

    fun buildChunkMesh(cx: Int, cz: Int): ChunkMesh = ChunkMeshAndroid.buildChunkMesh(world, cx, cz)

    fun addLookDelta(dx: Float, dy: Float) {
        camera.yaw += dx * 0.2f
        camera.pitch = (camera.pitch - dy * 0.2f).coerceIn(-89f, 89f)
    }

    fun triggerPrimaryAction() {
        swingAnim = 1.0f
        audio.playMineHit()
    }

    fun triggerPlaceOrInteract() {
        audio.playBlockPlace()
    }

    fun triggerViewportTap() {
        triggerPrimaryAction()
    }

    fun switchWorld(planet: PlanetDef, seed: Long = 133742L) {
        world = PlanetWorld(planet, seed)
    }

    fun summonPlanetaryBoss() {}
    fun summonVerityWarden() {}
    fun summonEnderPokemonMember(member: Any? = null) {}

    fun findSmeltingOutput(inputId: String): SmeltingResult? {
        return when (inputId) {
            "RAW_IRON" -> SmeltingResult("IRON_INGOT", 1, 10L)
            "RAW_GOLD" -> SmeltingResult("GOLD_INGOT", 1, 15L)
            "COBBLESTONE" -> SmeltingResult("STONE", 1, 5L)
            "SAND" -> SmeltingResult("GLASS", 1, 5L)
            else -> null
        }
    }

    fun step(dt: Float): HudSnapshot {
        dayTimeNormalized = (dayTimeNormalized + dt * 0.015f) % 1.0f
        camera.updateMatrices(1.33f)
        if (swingAnim > 0f) swingAnim = (swingAnim - dt * 4f).coerceAtLeast(0f)
        if (abs(moveInputX) > 0.01f || abs(moveInputY) > 0.01f) {
            walkAnim = (walkAnim + dt * 10f) % (2f * kotlin.math.PI.toFloat())
        }
        return HudSnapshot(
            health = profile.health,
            maxHealth = profile.effectiveMaxHealth(),
            hunger = profile.hunger,
            oxygen = profile.effectiveMaxOxygen(),
            maxOxygen = profile.effectiveMaxOxygen(),
            armorPoints = armorPoints,
            xp = profile.xp,
            level = profile.level,
            activePlanetName = world.planet.name,
            isSubmerged = false,
            oxygenDraining = !world.planet.hasOxygen,
            activeBossName = activeBossName,
            activeBossTitle = activeBossTitle,
            activeBossHp = activeBossHp,
            activeBossMaxHp = activeBossMaxHp,
            bossAbilityBanner = bossAbilityBanner,
            targetBlockName = targetBlockName,
            miningProgress = miningProgress,
            nearLaunchpad = nearLaunchpad,
            nearChest = nearChest,
            hazardActive = !world.planet.hasOxygen,
            dayTimeNormalized = dayTimeNormalized,
            biomeName = world.planet.subtitle,
            playerX = playerX.toInt(),
            playerY = playerY.toInt(),
            playerZ = playerZ.toInt(),
            dayPhaseLabel = dayPhaseLabel,
            isNight = isNight
        )
    }
}

data class SmeltingResult(
    val outputId: String,
    val outputCount: Int,
    val xpReward: Long
)
