package com.example.engine

import com.example.PlatformSyncLock
import com.example.audio.CosmoAudioSink
import com.example.data.BlockType
import com.example.data.CharacterAbilityType
import com.example.data.CharacterCatalog
import com.example.data.CommanderProfile
import com.example.data.GameCatalog
import com.example.data.GameMode
import com.example.data.ItemCategory
import com.example.data.ToolType
import com.example.data.UpgradeTrack
import com.example.floorDivInt
import com.example.withPlatformLock
import kotlin.concurrent.Volatile
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

enum class MobKind(
    val displayName: String,
    val hostile: Boolean,
    val defaultHp: Int,
    val defaultDamage: Int,
    val bodyTileId: Int,
    val frontTileId: Int,
    val defaultPrimaryColor: Int,
    val defaultAccentColor: Int
) {
    ZOMBIE("Zombie", true, 20, 3, 3, 3, 0xFF3E7A48.toInt(), 0xFF2B6CB0.toInt()),
    SKELETON("Skeleton", true, 20, 4, 8, 8, 0xFFD6D6D6.toInt(), 0xFF8A8A8A.toInt()),
    CREEPER("Creeper", true, 20, 6, 4, 4, 0xFF2FA842.toInt(), 0xFF1A4721.toInt()),
    SPIDER("Spider", true, 16, 3, 2, 2, 0xFF332929.toInt(), 0xFFD91E1E.toInt()),
    PIG("Pig", false, 10, 0, 9, 9, 0xFFF29EA3.toInt(), 0xFFD67178.toInt()),
    COW("Cow", false, 10, 0, 10, 10, 0xFF4A3728.toInt(), 0xFFDADADA.toInt()),
    SHEEP("Sheep", false, 8, 0, 11, 11, 0xFFEFEFEF.toInt(), 0xFFD6B59C.toInt()),
    CHICKEN("Chicken", false, 4, 0, 12, 12, 0xFFFFFFFF.toInt(), 0xFFF59E0B.toInt()),
    VERITY_WARDEN("Verity Warden", true, 260, 9, 6, 6, 0xFF0A2E36.toInt(), 0xFF00F5D4.toInt()),

    // Nether Villains
    WITHER_IMP("Wither Imp", true, 28, 6, 5, 5, 0xFF1F1624.toInt(), 0xFFFF3333.toInt()),
    WITHER_BOSS("The Wither", true, 300, 11, 33, 34, 0xFF1F1D24.toInt(), 0xFF9D4EDD.toInt()),
    BLAZE_SENTINEL("Blaze Sentinel", true, 32, 7, 13, 13, 0xFFFF9100.toInt(), 0xFFFFEA00.toInt()),
    MAGMA_BRUTE("Magma Brute", true, 40, 8, 14, 14, 0xFF5A160C.toInt(), 0xFFFF5E00.toInt()),

    // End Cosmic Beasts & Final Boss
    LUMIFOX("Lumifox", true, 48, 8, 7, 7, 0xFFF59E0B.toInt(), 0xFF38BDF8.toInt()),
    VOIDLING("Voidling", true, 54, 9, 35, 35, 0xFF1E132F.toInt(), 0xFFE879F9.toInt()),
    MAGMOX("Magmox", true, 78, 11, 36, 36, 0xFF3A1A14.toInt(), 0xFFFF5E00.toInt()),
    CRYSTHORN("Crysthorn", true, 68, 10, 37, 37, 0xFF06B6D4.toInt(), 0xFFC084FC.toInt()),
    FLORABEAST("Florabeast", true, 60, 9, 38, 38, 0xFF15803D.toInt(), 0xFFF472B6.toInt()),
    VOID_TITAN("Void Titan", true, 480, 13, 39, 39, 0xFF1B1035.toInt(), 0xFF00F5D4.toInt()),
    SHULK_STALKER("Shulk Stalker", true, 34, 7, 35, 35, 0xFF7B2CBF.toInt(), 0xFFE0AAFF.toInt()),

    // Moon Villains
    LUNAR_DRONE("Lunar Drone", true, 24, 5, 15, 15, 0xFF94A3B8.toInt(), 0xFF38BDF8.toInt()),
    CRATER_GOLEM("Crater Golem", true, 44, 7, 16, 16, 0xFF64748B.toInt(), 0xFFCBD5E1.toInt()),

    // Mars Villains
    MARTIAN_SCORPION("Martian Scorpion", true, 32, 7, 17, 17, 0xFF9A3412.toInt(), 0xFFEF4444.toInt()),
    DUST_RAIDER("Dust Raider", true, 36, 8, 18, 18, 0xFFC2410C.toInt(), 0xFFFDBA74.toInt()),

    // Sun Villains
    SOLAR_SERAPH("Solar Seraph", true, 48, 9, 19, 19, 0xFFD97706.toInt(), 0xFFFEF08A.toInt()),
    PLASMA_WRAITH("Plasma Wraith", true, 52, 10, 20, 20, 0xFFDC2626.toInt(), 0xFFFFEA00.toInt()),

    // Mercury Villains
    SOLAR_SCARAB("Solar Scarab", true, 30, 6, 21, 21, 0xFF78350F.toInt(), 0xFFFF9E00.toInt()),
    SCORCH_GOLEM("Scorch Golem", true, 42, 8, 22, 22, 0xFF4A3728.toInt(), 0xFFFF9E00.toInt()),

    // Venus Villains
    SULFUR_WRAITH("Sulfur Wraith", true, 34, 7, 23, 23, 0xFFCA8A04.toInt(), 0xFFFEF08A.toInt()),
    ACID_CRAWLER("Acid Crawler", true, 32, 7, 24, 24, 0xFF713F12.toInt(), 0xFFEAB308.toInt()),

    // Jupiter Villains
    STORM_LEVIATHAN("Storm Leviathan", true, 46, 9, 25, 25, 0xFF9A3412.toInt(), 0xFFFDBA74.toInt()),
    GALE_SPARK("Gale Spark", true, 36, 8, 26, 26, 0xFFEA580C.toInt(), 0xFF38BDF8.toInt()),

    // Saturn Villains
    RING_SENTINEL("Ring Sentinel", true, 44, 8, 27, 27, 0xFFD4A359.toInt(), 0xFFBAE6FD.toInt()),
    CRYO_WRAITH("Cryo Wraith", true, 38, 8, 28, 28, 0xFF0284C7.toInt(), 0xFFE0F2FE.toInt()),

    // Uranus Villains
    FROST_SHADE("Frost Shade", true, 42, 9, 29, 29, 0xFF0891B2.toInt(), 0xFFCFFAFE.toInt()),
    GLACIER_STALKER("Glacier Stalker", true, 46, 9, 30, 30, 0xFF155E75.toInt(), 0xFF67E8F9.toInt()),

    // Neptune Villains
    ABYSSAL_DRIFTER("Abyssal Drifter", true, 44, 9, 31, 31, 0xFF1E3A8A.toInt(), 0xFF00F5D4.toInt()),
    TRIDENT_GUARD("Trident Guard", true, 50, 10, 32, 32, 0xFF1D4ED8.toInt(), 0xFF00F5D4.toInt())
}

enum class NpcReactionState {
    NORMAL,
    SURPRISED,
    STUNNED,
    FLEEING
}

data class EnemyEntity(
    var x: Float,
    var y: Float,
    var z: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var vz: Float = 0f,
    var yaw: Float = 0f,
    var walkCycle: Float = 0f,
    val kind: MobKind,
    val name: String = kind.displayName,
    var hp: Int = kind.defaultHp,
    val maxHp: Int = kind.defaultHp,
    val damage: Int = kind.defaultDamage,
    val isBoss: Boolean = false,
    val bossTitle: String? = null,
    val abilityName: String? = null,
    var abilityTimer: Float = 4.0f,
    val primaryColor: Int = kind.defaultPrimaryColor,
    val accentColor: Int = kind.defaultAccentColor,
    val scale: Float = 1.0f,
    var hitFlashTimer: Float = 0f,
    val hostile: Boolean = kind.hostile,
    var attackCooldown: Float = 0f,
    var reactionState: NpcReactionState = NpcReactionState.NORMAL,
    var reactionTimer: Float = 0f
)

data class PrimedTntEntity(
    val x: Int,
    val y: Int,
    val z: Int,
    var fuse: Float = 2.8f
)

data class ProjectileEntity(
    var x: Float,
    var y: Float,
    var z: Float,
    var vx: Float,
    var vy: Float,
    var vz: Float,
    var life: Float = 3.0f,
    val damage: Int = 5,
    val color: Int = 0xFFFF6D00.toInt(),
    val fromPlayer: Boolean = false,
    val size: Float = 0.28f,
    val isGravityPulse: Boolean = false
)

data class ThrowableEntity(
    val itemId: String,
    var x: Float,
    var y: Float,
    var z: Float,
    var vx: Float,
    var vy: Float,
    var vz: Float,
    var rotX: Float = 0f,
    var rotY: Float = 0f,
    var rotZ: Float = 0f,
    val spinX: Float = 0f,
    val spinY: Float = 0f,
    val spinZ: Float = 0f,
    var bouncesLeft: Int = 2,
    val breaksOnSettle: Boolean = true,
    var settled: Boolean = false,
    var settleTimer: Float = 0.42f,
    val radius: Float = 4.5f,
    val damage: Int = 6,
    val primaryColor: Int = 0xFFFF9F1C.toInt(),
    val accentColor: Int = 0xFFF8FAFC.toInt(),
    val isBottle: Boolean = true,
    val isOrb: Boolean = false,
    var life: Float = 6.5f
)

data class ParticleEntity(
    var x: Float,
    var y: Float,
    var z: Float,
    var vx: Float,
    var vy: Float,
    var vz: Float,
    var life: Float,
    val maxLife: Float,
    val color: Int,
    val size: Float = 0.14f
)

data class RaycastHit(
    val x: Int,
    val y: Int,
    val z: Int,
    val placeX: Int,
    val placeY: Int,
    val placeZ: Int,
    val dist: Float
)

data class RedstonePos(val x: Int, val y: Int, val z: Int)

data class RedstoneEvalResult(
    val poweredCount: Int,
    val activeDispensers: List<RedstonePos>
)

data class HudSnapshot(
    val health: Int,
    val maxHealth: Int,
    val hunger: Int,
    val oxygen: Int,
    val maxOxygen: Int,
    val armorPoints: Int,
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
    val fastMode: Boolean = false,
    val flyMode: Boolean = false,
    val noclipMode: Boolean = false,
    val interactRange: Float = 5.5f,
    val entityCount: Int = 0,
    val targetBlockLight: Int = 15,
    val worldSeed: Long = 133742L,
    val yawDeg: Float = 0f,
    val pitchDeg: Float = 0f,
    val heldItemId: String = "",
    val heldItemName: String = "",
    val isHeldBlaster: Boolean = false,
    val isHeldThrowable: Boolean = false,
    val isHeldSpecialUsable: Boolean = false,
    val heldClipAmmo: Int = 0,
    val heldClipMax: Int = 0,
    val reserveAmmoCount: Int = 0,
    val isReloading: Boolean = false,
    val reloadProgress: Float = 0f,
    val selectedCharacterId: String = CharacterCatalog.DEFAULT_CHARACTER_ID,
    val characterName: String = "Alex Nova",
    val abilityName: String = "Trailblazer Stride",
    val hasActiveAbility: Boolean = false,
    val abilityCooldownRemaining: Float = 0f,
    val cloakActive: Boolean = false,
    val scannedTargetInfo: String? = null,
    val ambientVisionBoost: Float = 0f
) {
    val dayPhaseLabel: String get() = DayNightAtmosphere.computePhase(dayTimeNormalized).label
    val isNight: Boolean get() = DayNightAtmosphere.computePhase(dayTimeNormalized).isNight
}

interface SimulationCallbacks {
    fun onBlockMined(block: BlockType, dropItemId: String?)
    fun onBlockPlaced(block: BlockType)
    fun onEnemyDefeated(isBoss: Boolean, xpReward: Long, loot: Map<String, Int>)
    fun onPlayerDamaged(newHealth: Int, died: Boolean)
    fun onHungerChanged(newHunger: Int, newHealth: Int)
    fun onEatHeldItem()
    fun onOpenCraftingTable()
    fun onOpenFurnace()
    fun onOpenChest()
    fun onOpenSpaceMap()
    fun onOpenUpgradeForge()
    fun onVerityWardenDefeated() {}
    fun onWitherBossDefeated() {}
    fun onActivateEndPortal() {}
    fun onConsumeItem(itemId: String, qty: Int): Boolean = true
    fun onConsumeSelectedSlot(qty: Int) {}
    fun onWeaponToast(message: String) {}
    fun onUseSpecialHeldItem() {}
}

class GameSimulation(
    @Volatile var world: PlanetWorld,
    val audio: CosmoAudioSink,
    val callbacks: SimulationCallbacks,
    initialProfile: CommanderProfile? = null
) {
    private val simLock = PlatformSyncLock()

    companion object {
        fun isEndPortalPlanetAllowed(planetId: String): Boolean = planetId == "sun"

        fun enemiesForPlanet(planetId: String): List<MobKind> = when (planetId) {
            "nether" -> listOf(MobKind.WITHER_IMP, MobKind.BLAZE_SENTINEL, MobKind.MAGMA_BRUTE)
            "end" -> listOf(
                MobKind.LUMIFOX,
                MobKind.VOIDLING,
                MobKind.MAGMOX,
                MobKind.CRYSTHORN,
                MobKind.FLORABEAST
            )
            "moon" -> listOf(MobKind.LUNAR_DRONE, MobKind.CRATER_GOLEM)
            "mercury" -> listOf(MobKind.SOLAR_SCARAB, MobKind.SCORCH_GOLEM)
            "venus" -> listOf(MobKind.SULFUR_WRAITH, MobKind.ACID_CRAWLER)
            "mars" -> listOf(MobKind.MARTIAN_SCORPION, MobKind.DUST_RAIDER)
            "jupiter" -> listOf(MobKind.STORM_LEVIATHAN, MobKind.GALE_SPARK)
            "saturn" -> listOf(MobKind.RING_SENTINEL, MobKind.CRYO_WRAITH)
            "uranus" -> listOf(MobKind.FROST_SHADE, MobKind.GLACIER_STALKER)
            "neptune" -> listOf(MobKind.ABYSSAL_DRIFTER, MobKind.TRIDENT_GUARD)
            "sun" -> listOf(MobKind.SOLAR_SERAPH, MobKind.PLASMA_WRAITH)
            else -> listOf(
                MobKind.ZOMBIE, MobKind.SKELETON, MobKind.CREEPER, MobKind.SPIDER,
                MobKind.PIG, MobKind.COW, MobKind.SHEEP, MobKind.CHICKEN
            )
        }
    }

    var profile: CommanderProfile = initialProfile ?: CommanderProfile()

    var playerX: Float = 0.5f
    var playerY: Float = 39.0f
    var playerZ: Float = 0.5f
    var playerVx: Float = 0f
    var playerVy: Float = 0f
    var playerVz: Float = 0f

    var yaw: Float = 0f
    var pitch: Float = 0.12f

    var moveInputX: Float = 0f
    var moveInputY: Float = 0f
    var jumpPressed: Boolean = false
    var flyDownPressed: Boolean = false
    var sprintMode: Boolean = false
    var sneakMode: Boolean = false
    var flyMode: Boolean = false
    var fastMode: Boolean = false
    var noclipMode: Boolean = false
    var interactRange: Float = 5.5f
    var thirdPersonCamera: Boolean = false

    var isMiningHeld: Boolean = false
    var miningProgress: Float = 0f
    var swingAnim: Float = 0f
    var walkAnim: Float = 0f

    var dayTime: Float = 0.25f
    val dayTimeNormalized: Float get() = dayTime

    var selectedCharacterId: String = profile.selectedCharacterId
    var gameMode: GameMode = if (profile.gameMode == GameMode.CREATIVE.name) GameMode.CREATIVE else GameMode.SURVIVAL
    var maxHealth: Int = profile.effectiveMaxHealth().toInt().coerceIn(20, 48)
    var health: Int = profile.health.toInt().coerceIn(1, maxHealth)
    var hunger: Int = profile.hunger.toInt().coerceIn(0, 20)
    var maxOxygen: Int = profile.effectiveMaxOxygen()
    var oxygen: Int = maxOxygen
    var armorPoints: Int = profile.totalArmorPoints()
    var suitTier: Int = GameCatalog.getItem(profile.equippedSuitId)?.suitTier ?: 1
    var suitColor: Int = GameCatalog.getItem(profile.equippedSuitId)?.colorArgb ?: 0xFF38BDF8.toInt()
    var moveSpeedBonusMultiplier: Float = 1.0f + profile.upgradeLevelOf(UpgradeTrack.SUIT) * 0.08f
    var phantomCloakTimer: Float = 0f
    var characterAbilityCooldown: Float = 0f

    var heldItemId: String = profile.hotbarSlot(0).itemId
    var heldItemCategory: ItemCategory = GameCatalog.getItem(heldItemId)?.category ?: ItemCategory.MATERIAL
    var heldItemColor: Int = GameCatalog.getItem(heldItemId)?.colorArgb ?: 0xFFD8A878.toInt()
    var selectedBlock: BlockType? = GameCatalog.getItem(heldItemId)?.blockType
    var equippedToolType: ToolType = GameCatalog.getItem(heldItemId)?.toolType ?: ToolType.NONE
    var equippedToolTier: Int = GameCatalog.getItem(heldItemId)?.toolTier ?: 0
    var miningPower: Float = GameCatalog.getItem(heldItemId)?.miningPower ?: 1.15f
    var attackDamage: Int = GameCatalog.getItem(heldItemId)?.attackDamage ?: 2
    var fortuneBonusChance: Float = profile.upgradeLevelOf(UpgradeTrack.MINING) * 0.12f
    var attackCooldownMultiplier: Float = 1.0f - profile.upgradeLevelOf(UpgradeTrack.COMBAT) * 0.05f

    val enemies = mutableListOf<EnemyEntity>()
    val primedTnts = mutableListOf<PrimedTntEntity>()
    val projectiles = mutableListOf<ProjectileEntity>()
    val throwables = mutableListOf<ThrowableEntity>()
    val particles = mutableListOf<ParticleEntity>()

    fun snapshotEnemies(): List<EnemyEntity> = withPlatformLock(simLock) { enemies.map { it.copy() } }
    fun snapshotTnts(): List<PrimedTntEntity> = withPlatformLock(simLock) { primedTnts.map { it.copy() } }
    fun snapshotProjectiles(): List<ProjectileEntity> = withPlatformLock(simLock) { projectiles.map { it.copy() } }
    fun snapshotThrowables(): List<ThrowableEntity> = withPlatformLock(simLock) { throwables.map { it.copy() } }
    fun snapshotParticles(): List<ParticleEntity> = withPlatformLock(simLock) { particles.map { it.copy() } }

    var currentHit: RaycastHit? = null
    private var lastMinedCoord: Triple<Int, Int, Int>? = null
    private var oxygenAccum = 0f
    private var hungerAccum = 0f
    private var hazardAccum = 0f
    private var dispenserCooldown = 0f
    private var bossAbilityBanner: String? = null
    private var bossBannerTimer = 0f
    private var attackCooldownTimer = 0f
    private var ancientCityWardenCooldown = 0f
    private var ancientCitySculkAccum = 0f

    private val weaponClips = HashMap<String, Int>()
    private var reloadTimer = 0f
    private var reloadTotalDuration = 1.0f
    private var reloadingWeaponId: String? = null

    private val rng = Random(world.seed)

    init {
        respawnOnStarterPad()
        spawnInitialMobs()
    }

    private fun respawnOnStarterPad() {
        val baseY = if (world.planet.id == "end" || world.planet.id == "sun") 36 else 37
        playerX = 0.5f
        playerY = (baseY + 1).toFloat()
        playerZ = 0.5f
        playerVx = 0f
        playerVy = 0f
        playerVz = 0f
    }

    private fun spawnInitialMobs() {
        enemies.clear()
        val roster = enemiesForPlanet(world.planet.id).filter {
            it != MobKind.VERITY_WARDEN && it != MobKind.WITHER_BOSS && it != MobKind.VOID_TITAN
        }
        if (roster.isEmpty()) return

        val spawnCount = if (world.planet.id == "end") 8 else 6
        for (i in 0 until spawnCount) {
            val kind = roster[i % roster.size]
            val angle = i * (PI.toFloat() * 2f / spawnCount.toFloat()) + 0.35f
            val dist = 12f + (i % 3) * 4f
            val mx = cos(angle) * dist
            val mz = sin(angle) * dist
            val my = world.findSurfaceHeight(floor(mx).toInt(), floor(mz).toInt()) + 1f
            val hp = max(kind.defaultHp, world.planet.enemyHp)
            val dmg = if (kind.hostile) max(kind.defaultDamage, world.planet.enemyDamage) else 0
            val scale = when (kind) {
                MobKind.LUMIFOX -> 0.96f
                MobKind.VOIDLING -> 1.08f
                MobKind.MAGMOX -> 1.32f
                MobKind.CRYSTHORN -> 1.24f
                MobKind.FLORABEAST -> 1.16f
                else -> 1.0f
            }
            enemies.add(
                EnemyEntity(
                    x = mx, y = my, z = mz,
                    kind = kind,
                    name = kind.displayName,
                    hp = hp, maxHp = hp,
                    damage = dmg,
                    abilityTimer = 2.2f + (i % 4) * 0.7f,
                    scale = scale
                )
            )
        }
    }

    fun switchWorld(newWorld: PlanetWorld) = withPlatformLock(simLock) {
        world = newWorld
        primedTnts.clear()
        projectiles.clear()
        throwables.clear()
        particles.clear()
        bossAbilityBanner = null
        currentHit = null
        lastMinedCoord = null
        miningProgress = 0f
        reloadingWeaponId = null
        reloadTimer = 0f
        ancientCityWardenCooldown = 0f
        ancientCitySculkAccum = 0f
        respawnOnStarterPad()
        spawnInitialMobs()
        audio.setEnvironment(world.planet.orderIndex, false)
    }

    fun addLookDelta(dx: Float, dy: Float) {
        yaw += dx * 0.0045f
        pitch = (pitch + dy * 0.0045f).coerceIn(-1.45f, 1.45f)
    }

    fun toggleFastMode(): Boolean {
        fastMode = !fastMode
        return fastMode
    }

    fun toggleNoclipMode(): Boolean {
        noclipMode = !noclipMode
        return noclipMode
    }

    fun cycleInteractRange(): Float {
        interactRange = when {
            interactRange < 8f -> 10.0f
            interactRange < 13f -> 16.0f
            else -> 5.5f
        }
        return interactRange
    }

    fun sampleMinimapColors(gridSize: Int = 33): IntArray {
        val size = gridSize.coerceIn(9, 65)
        val half = size / 2
        val px = floor(playerX).toInt()
        val pz = floor(playerZ).toInt()
        val out = IntArray(size * size)
        for (row in 0 until size) {
            val wz = pz + (row - half)
            for (col in 0 until size) {
                val wx = px + (col - half)
                val hint = world.findSurfaceHeight(wx, wz).coerceIn(1, PlanetWorld.CHUNK_HEIGHT - 2)
                var surfaceBlock = BlockType.AIR
                var surfaceY = hint
                val topSearch = (hint + 12).coerceAtMost(PlanetWorld.CHUNK_HEIGHT - 2)
                for (y in topSearch downTo 1) {
                    val b = world.getBlock(wx, y, wz)
                    if (b != BlockType.AIR) {
                        surfaceBlock = b
                        surfaceY = y
                        break
                    }
                }
                val baseColor = if (surfaceBlock == BlockType.AIR) world.planet.skyHorizonColor else surfaceBlock.primaryColor
                val shade = (0.78f + (surfaceY - 34) * 0.025f).coerceIn(0.62f, 1.24f)
                val r = (com.example.colorRed(baseColor) * shade).toInt().coerceIn(0, 255)
                val g = (com.example.colorGreen(baseColor) * shade).toInt().coerceIn(0, 255)
                val b = (com.example.colorBlue(baseColor) * shade).toInt().coerceIn(0, 255)
                out[row * size + col] = com.example.argbColor(255, r, g, b)
            }
        }
        return out
    }

    fun summonPlanetaryBoss() {
        withPlatformLock(simLock) {
            val boss = world.planet.boss
            // Clear existing bosses
            enemies.removeAll { it.isBoss }
            val fx = playerX + sin(yaw) * 7f
            val fz = playerZ - cos(yaw) * 7f
            val fy = world.findSurfaceHeight(floor(fx).toInt(), floor(fz).toInt()) + 1.5f

            if (world.planet.id == "end") {
                enemies.add(
                    EnemyEntity(
                        x = fx, y = fy, z = fz,
                        kind = MobKind.VOID_TITAN,
                        name = boss.name,
                        hp = boss.maxHp, maxHp = boss.maxHp,
                        damage = boss.attackDamage,
                        isBoss = true,
                        bossTitle = boss.title,
                        abilityName = boss.abilityName,
                        abilityTimer = 2.4f,
                        primaryColor = boss.primaryColor,
                        accentColor = boss.accentColor,
                        scale = boss.scale
                    )
                )
                // Deploy Voidling & Crysthorn vanguard guards for a challenging Final Boss encounter
                val guardKinds = listOf(MobKind.VOIDLING, MobKind.CRYSTHORN)
                guardKinds.forEachIndexed { idx, gKind ->
                    enemies.add(
                        EnemyEntity(
                            x = fx + (if (idx == 0) -3.8f else 3.8f),
                            y = fy,
                            z = fz - 1.5f,
                            kind = gKind,
                            name = gKind.displayName,
                            hp = gKind.defaultHp,
                            maxHp = gKind.defaultHp,
                            damage = gKind.defaultDamage,
                            abilityTimer = 2.8f + idx * 0.9f,
                            scale = 1.25f
                        )
                    )
                }
            } else if (world.planet.id == "earth") {
                summonVerityWarden(asBoss = true)
                return@withPlatformLock
            } else {
                val bossKind = enemiesForPlanet(world.planet.id).firstOrNull() ?: MobKind.BLAZE_SENTINEL
                enemies.add(
                    EnemyEntity(
                        x = fx, y = fy, z = fz,
                        kind = bossKind,
                        name = boss.name,
                        hp = boss.maxHp, maxHp = boss.maxHp,
                        damage = boss.attackDamage,
                        isBoss = true,
                        bossTitle = boss.title,
                        abilityName = boss.abilityName,
                        primaryColor = boss.primaryColor,
                        accentColor = boss.accentColor,
                        scale = boss.scale
                    )
                )
            }
            audio.playBossRoar()
            audio.setEnvironment(world.planet.orderIndex, true)
            bossAbilityBanner = "${boss.name} Awakens!"
            bossBannerTimer = 3.5f
        }
    }

    fun summonVerityWarden(asBoss: Boolean = true) = withPlatformLock(simLock) {
        val fx = playerX + sin(yaw) * 6f
        val fz = playerZ - cos(yaw) * 6f
        val fy = world.findGroundHeightBelow(floor(fx).toInt(), floor(playerY + 4f).toInt(), floor(fz).toInt()) + 1f
        enemies.add(
            EnemyEntity(
                x = fx, y = fy, z = fz,
                kind = MobKind.VERITY_WARDEN,
                name = "Verity Warden",
                hp = 260, maxHp = 260,
                damage = 9,
                isBoss = asBoss,
                bossTitle = "Terror of the Deep Dark",
                abilityName = "Sonic Boom",
                abilityTimer = 2.5f,
                primaryColor = 0xFF0A2E36.toInt(),
                accentColor = 0xFF00F5D4.toInt(),
                scale = 2.4f
            )
        )
        audio.playBossRoar()
        bossAbilityBanner = "Verity Warden emerges from Deep Dark!"
        bossBannerTimer = 3.5f
    }

    private fun isSoulBlock(block: BlockType): Boolean =
        block == BlockType.SOUL_SAND || block == BlockType.SOUL_SOIL

    fun tryTriggerWitherRitualNear(wx: Int, wy: Int, wz: Int): Boolean = withPlatformLock(simLock) {
        val orientations = arrayOf(intArrayOf(1, 0), intArrayOf(0, 1))
        for (bx in (wx - 1)..(wx + 1)) {
            for (by in (wy - 2)..wy) {
                for (bz in (wz - 1)..(wz + 1)) {
                    if (by < 1 || by + 2 >= PlanetWorld.CHUNK_HEIGHT - 1) continue
                    if (!isSoulBlock(world.getBlock(bx, by, bz))) continue
                    if (!isSoulBlock(world.getBlock(bx, by + 1, bz))) continue
                    for (dir in orientations) {
                        val dx = dir[0]
                        val dz = dir[1]
                        val leftArm = isSoulBlock(world.getBlock(bx - dx, by + 1, bz - dz))
                        val rightArm = isSoulBlock(world.getBlock(bx + dx, by + 1, bz + dz))
                        val headL = world.getBlock(bx - dx, by + 2, bz - dz) == BlockType.WITHER_SKELETON_SKULL
                        val headC = world.getBlock(bx, by + 2, bz) == BlockType.WITHER_SKELETON_SKULL
                        val headR = world.getBlock(bx + dx, by + 2, bz + dz) == BlockType.WITHER_SKELETON_SKULL
                        if (leftArm && rightArm && headL && headC && headR) {
                            world.setBlockAndRecord(bx, by, bz, BlockType.AIR)
                            world.setBlockAndRecord(bx, by + 1, bz, BlockType.AIR)
                            world.setBlockAndRecord(bx - dx, by + 1, bz - dz, BlockType.AIR)
                            world.setBlockAndRecord(bx + dx, by + 1, bz + dz, BlockType.AIR)
                            world.setBlockAndRecord(bx - dx, by + 2, bz - dz, BlockType.AIR)
                            world.setBlockAndRecord(bx, by + 2, bz, BlockType.AIR)
                            world.setBlockAndRecord(bx + dx, by + 2, bz + dz, BlockType.AIR)

                            enemies.removeAll { it.kind == MobKind.WITHER_BOSS }
                            enemies.add(
                                EnemyEntity(
                                    x = bx + 0.5f,
                                    y = by + 2.4f,
                                    z = bz + 0.5f,
                                    kind = MobKind.WITHER_BOSS,
                                    name = "The Wither",
                                    hp = 300,
                                    maxHp = 300,
                                    damage = 11,
                                    isBoss = true,
                                    bossTitle = "Harbinger of Decay",
                                    abilityName = "Wither Skull Volley",
                                    abilityTimer = 2.0f,
                                    primaryColor = 0xFF1F1D24.toInt(),
                                    accentColor = 0xFF9D4EDD.toInt(),
                                    scale = 2.5f
                                )
                            )
                            spawnBlockParticles(bx + 0.5f, by + 2.0f, bz + 0.5f, 0xFF9D4EDD.toInt(), 18)
                            spawnBlockParticles(bx + 0.5f, by + 1.5f, bz + 0.5f, 0xFF00F5D4.toInt(), 10)
                            audio.playBossRoar()
                            audio.setEnvironment(world.planet.orderIndex, true)
                            bossAbilityBanner = "The Wither awakens!"
                            bossBannerTimer = 4.0f
                            return@withPlatformLock true
                        }
                    }
                }
            }
        }
        return@withPlatformLock false
    }

    fun summonCosmicBeast(kind: MobKind) = withPlatformLock(simLock) {
        val fx = playerX + sin(yaw) * 6f
        val fz = playerZ - cos(yaw) * 6f
        val fy = world.findSurfaceHeight(floor(fx).toInt(), floor(fz).toInt()) + 1f
        val isFinalBoss = kind == MobKind.VOID_TITAN
        enemies.add(
            EnemyEntity(
                x = fx, y = fy, z = fz,
                kind = kind,
                name = kind.displayName,
                hp = kind.defaultHp, maxHp = kind.defaultHp,
                damage = kind.defaultDamage,
                isBoss = isFinalBoss,
                bossTitle = if (isFinalBoss) "Final Boss of the Obsidian Void" else null,
                abilityName = if (isFinalBoss) "Abyssal Cataclysm" else null,
                abilityTimer = 2.4f,
                scale = if (isFinalBoss) 3.2f else 1.25f
            )
        )
        audio.playBossRoar()
        bossAbilityBanner = "${kind.displayName} Appears!"
        bossBannerTimer = 3.0f
    }

    fun triggerViewportTap() = withPlatformLock(simLock) {
        val enemyRange = (interactRange - 0.5f).coerceAtLeast(4.5f)
        val hitEnemy = findTargetedEnemy(enemyRange)
        if (hitEnemy != null) {
            triggerPrimaryAction()
            return@withPlatformLock
        }
        val hit = currentHit ?: raycastBlock(interactRange)
        if (hit != null) {
            val block = world.getBlock(hit.x, hit.y, hit.z)
            if (tryInteractBlock(hit.x, hit.y, hit.z, block)) return@withPlatformLock
        }
        triggerPrimaryAction()
    }

    fun getClipAmmo(itemId: String): Int {
        val item = GameCatalog.getItem(itemId) ?: return 0
        if (item.magazineSize <= 0) return 0
        return weaponClips.getOrPut(itemId) { item.magazineSize }
    }

    fun getReserveAmmoForItem(itemId: String): Int {
        val item = GameCatalog.getItem(itemId) ?: return 0
        val ammoId = item.ammoItemId ?: return 0
        if (gameMode == GameMode.CREATIVE) return 999
        return profile.countItem(ammoId).toInt().coerceAtLeast(0)
    }

    private fun activeAbility(): CharacterAbilityType =
        CharacterCatalog.getById(selectedCharacterId).abilityType

    fun effectiveInteractRange(): Float {
        val reachBonus = when (activeAbility()) {
            CharacterAbilityType.ENGINEERING_MINING, CharacterAbilityType.TECH_MASTERY -> 1.5f
            CharacterAbilityType.ZENITH_SUPREME -> 1.0f
            else -> 0f
        }
        return interactRange + reachBonus
    }

    fun triggerCharacterAbility(): Boolean = withPlatformLock(simLock) {
        val ch = CharacterCatalog.getById(selectedCharacterId)
        if (!ch.hasActiveAbility) {
            callbacks.onWeaponToast("${ch.name}: ${ch.abilityName} (${ch.abilityDescription})")
            return@withPlatformLock false
        }
        if (characterAbilityCooldown > 0f) {
            val sec = characterAbilityCooldown.toInt() + 1
            callbacks.onWeaponToast("${ch.abilityName} recharging (${sec}s)")
            return@withPlatformLock false
        }
        when (ch.abilityType) {
            CharacterAbilityType.PHANTOM_CLOAK -> {
                phantomCloakTimer = 7.0f
                characterAbilityCooldown = 16.0f
                spawnBlockParticles(playerX, playerY + 1.0f, playerZ, 0xFFC084FC.toInt(), 12)
                audio.playReload()
                callbacks.onWeaponToast("Phase Cloak Active! (7s Stealth)")
                true
            }
            CharacterAbilityType.ZENITH_SUPREME -> {
                characterAbilityCooldown = 14.0f
                swingAnim = 0.9f
                spawnBlockParticles(playerX, playerY + 1.1f, playerZ, 0xFF00F5D4.toInt(), 16)
                spawnBlockParticles(playerX, playerY + 1.3f, playerZ, 0xFFFACC15.toInt(), 10)
                alertNearbyNpcs(playerX, playerY, playerZ, 8.5f, 10, 11.0f, NpcReactionState.STUNNED, 2.5f)
                health = min(maxHealth, health + 4)
                audio.playLevelUp()
                callbacks.onWeaponToast("Celestial Apex Surge! +4 HP & Nova Shockwave")
                true
            }
            else -> false
        }
    }

    fun reloadWeapon(): Boolean = withPlatformLock(simLock) {
        val item = GameCatalog.getItem(heldItemId) ?: return@withPlatformLock false
        if (!item.usesAmmo) return@withPlatformLock false
        return@withPlatformLock startReloadInternal(item)
    }

    private fun startReloadInternal(item: com.example.data.GameItem): Boolean {
        val maxClip = item.magazineSize
        if (maxClip <= 0) return false
        val curClip = getClipAmmo(item.id)
        if (curClip >= maxClip) return false
        if (reloadingWeaponId == item.id) return false

        val ammoId = item.ammoItemId
        val reserve = if (gameMode == GameMode.CREATIVE || ammoId == null) {
            maxClip
        } else {
            profile.countItem(ammoId).toInt()
        }
        if (reserve <= 0) {
            val ammoName = GameCatalog.getItem(ammoId ?: "")?.name ?: "Power Cells"
            callbacks.onWeaponToast("Out of $ammoName! Craft more or grab from Creative.")
            return false
        }
        val reloadScale = when (activeAbility()) {
            CharacterAbilityType.TECH_MASTERY -> 0.60f
            CharacterAbilityType.ZENITH_SUPREME -> 0.78f
            else -> 1.0f
        }
        reloadingWeaponId = item.id
        reloadTotalDuration = (item.reloadSeconds * reloadScale).coerceAtLeast(0.28f)
        reloadTimer = reloadTotalDuration
        audio.playReload()
        return true
    }

    private fun fireBlasterInternal(item: com.example.data.GameItem) {
        if (reloadingWeaponId == item.id) return
        if (attackCooldownTimer > 0f) return
        val curClip = getClipAmmo(item.id)
        if (curClip <= 0) {
            startReloadInternal(item)
            return
        }
        weaponClips[item.id] = curClip - 1
        swingAnim = 0.85f
        val rateAbilityScale = when (activeAbility()) {
            CharacterAbilityType.COSMIC_ENERGY -> 0.75f
            CharacterAbilityType.ZENITH_SUPREME -> 0.85f
            else -> 1.0f
        }
        attackCooldownTimer = (item.fireRateSeconds * attackCooldownMultiplier * rateAbilityScale).coerceAtLeast(0.14f)

        val dirX = sin(yaw) * cos(pitch)
        val dirY = -sin(pitch)
        val dirZ = -cos(yaw) * cos(pitch)
        val rightX = cos(yaw)
        val rightZ = sin(yaw)

        val muzzleX = playerX + rightX * 0.28f + dirX * 0.72f
        val muzzleY = playerY + 1.46f + dirY * 0.45f
        val muzzleZ = playerZ + rightZ * 0.28f + dirZ * 0.72f

        val boltColor = item.projectileColorArgb
        val upgradeBonus = profile.upgradeLevelOf(UpgradeTrack.COMBAT) * 2
        val charDmgBonus = when (activeAbility()) {
            CharacterAbilityType.COSMIC_ENERGY, CharacterAbilityType.ZENITH_SUPREME -> 3
            CharacterAbilityType.TECH_MASTERY, CharacterAbilityType.HEAT_RESISTANCE -> 2
            else -> 0
        }
        val dmg = (item.attackDamage + upgradeBonus + charDmgBonus).coerceAtLeast(4)

        if (item.id == "weapon_nova_cannon") {
            val offsets = floatArrayOf(-0.075f, 0.075f)
            for (off in offsets) {
                val sx = dirX + rightX * off
                val sz = dirZ + rightZ * off
                val len = sqrt(sx * sx + dirY * dirY + sz * sz).coerceAtLeast(0.01f)
                projectiles.add(
                    ProjectileEntity(
                        x = muzzleX, y = muzzleY, z = muzzleZ,
                        vx = (sx / len) * 24f, vy = (dirY / len) * 24f, vz = (sz / len) * 24f,
                        life = 1.6f, damage = max(5, dmg - 1), color = boltColor, fromPlayer = true, size = 0.30f
                    )
                )
            }
        } else if (item.id == "weapon_gravity_launcher") {
            projectiles.add(
                ProjectileEntity(
                    x = muzzleX, y = muzzleY, z = muzzleZ,
                    vx = dirX * 20f, vy = dirY * 20f + 1.2f, vz = dirZ * 20f,
                    life = 2.2f, damage = dmg, color = boltColor, fromPlayer = true, size = 0.44f,
                    isGravityPulse = true
                )
            )
        } else {
            projectiles.add(
                ProjectileEntity(
                    x = muzzleX, y = muzzleY, z = muzzleZ,
                    vx = dirX * 28f, vy = dirY * 28f, vz = dirZ * 28f,
                    life = 1.9f, damage = dmg, color = boltColor, fromPlayer = true, size = 0.28f
                )
            )
        }

        spawnBlockParticles(muzzleX, muzzleY, muzzleZ, boltColor, 4)
        audio.playBlaster()

        if (curClip - 1 <= 0 && getReserveAmmoForItem(item.id) > 0) {
            startReloadInternal(item)
        }
    }

    fun triggerThrowHeldItem(): Boolean = withPlatformLock(simLock) {
        val held = GameCatalog.getItem(heldItemId) ?: return@withPlatformLock false
        if (!held.isThrowable) return@withPlatformLock false

        swingAnim = 0.92f
        callbacks.onConsumeSelectedSlot(1)

        val dirX = sin(yaw) * cos(pitch)
        val dirY = -sin(pitch)
        val dirZ = -cos(yaw) * cos(pitch)
        val rightX = cos(yaw)
        val rightZ = sin(yaw)

        val startX = playerX + rightX * 0.26f + dirX * 0.62f
        val startY = playerY + 1.46f + dirY * 0.35f
        val startZ = playerZ + rightZ * 0.26f + dirZ * 0.62f

        val speed = if (held.id == "throw_smooth_stone") 15.5f else 13.5f
        val upLift = if (held.id == "throw_smooth_stone") 2.8f else 3.8f
        val isOrb = held.id == "throw_plasma_orb"
        val isBottle = held.throwRotates && !isOrb
        val accent = when (held.id) {
            "throw_fizz_bottle" -> 0xFFDC2626.toInt()
            "throw_potion_bottle" -> 0xFFA7F3D0.toInt()
            "throw_plasma_orb" -> 0xFFFFFFFF.toInt()
            else -> 0xFFCBD5E1.toInt()
        }

        throwables.add(
            ThrowableEntity(
                itemId = held.id,
                x = startX,
                y = startY,
                z = startZ,
                vx = dirX * speed,
                vy = dirY * speed + upLift,
                vz = dirZ * speed,
                rotX = 0f,
                rotY = yaw,
                rotZ = 0f,
                spinX = if (held.throwRotates) 9.8f else 0f,
                spinY = if (held.throwRotates) 3.8f else 0f,
                spinZ = if (held.throwRotates) 7.2f else 0f,
                bouncesLeft = held.throwBounceCount,
                breaksOnSettle = held.throwBreaksOnSettle,
                radius = held.throwRadius,
                damage = held.attackDamage,
                primaryColor = held.colorArgb,
                accentColor = accent,
                isBottle = isBottle,
                isOrb = isOrb
            )
        )
        audio.playThrow()
        return@withPlatformLock true
    }

    fun triggerPrimaryAction() = withPlatformLock(simLock) {
        val heldItem = GameCatalog.getItem(heldItemId)
        if (heldItem != null && heldItem.toolType == ToolType.BLASTER) {
            fireBlasterInternal(heldItem)
            return@withPlatformLock
        }

        swingAnim = 1.0f
        val enemyRange = (effectiveInteractRange() - 0.5f).coerceAtLeast(4.5f)
        if (attackCooldownTimer <= 0f) {
            val targetEnemy = findTargetedEnemy(enemyRange)
            if (targetEnemy != null) {
                val isBatonOrMallet = heldItem?.toolType == ToolType.BATON
                val isMallet = heldItem?.id == "weapon_foam_mallet"
                val heavyMult = if (activeAbility() == CharacterAbilityType.HEAVY_CARRY) 1.45f else 1.0f
                val kbSpeed = when {
                    isMallet -> 12.5f
                    isBatonOrMallet -> 9.5f
                    else -> 5.8f
                } * heavyMult
                val kbUp = if (isBatonOrMallet) 4.4f else 2.4f
                val dirX = sin(yaw)
                val dirZ = -cos(yaw)
                val meleeBonus = when (activeAbility()) {
                    CharacterAbilityType.FIRE_RESISTANCE, CharacterAbilityType.HEAT_RESISTANCE -> 2
                    CharacterAbilityType.ZENITH_SUPREME -> 3
                    else -> 0
                }
                damageEnemy(
                    enemy = targetEnemy,
                    dmg = attackDamage + meleeBonus,
                    knockVx = dirX * kbSpeed,
                    knockVy = kbUp,
                    knockVz = dirZ * kbSpeed,
                    reaction = if (isBatonOrMallet) NpcReactionState.STUNNED else NpcReactionState.SURPRISED,
                    reactionDur = if (isBatonOrMallet) 2.5f else 0.9f,
                    cartoonStars = isBatonOrMallet
                )
                val baseCd = heldItem?.fireRateSeconds?.takeIf { it > 0.1f } ?: 0.35f
                attackCooldownTimer = baseCd * attackCooldownMultiplier.coerceAtLeast(0.4f)
                if (isBatonOrMallet) audio.playCartoonBonk() else audio.playAttack()
                return@withPlatformLock
            }
        }
        val hit = raycastBlock(effectiveInteractRange())
        if (hit != null) {
            val block = world.getBlock(hit.x, hit.y, hit.z)
            if (gameMode == GameMode.CREATIVE || block.hardness <= 0.4f) {
                breakBlockAt(hit.x, hit.y, hit.z, block)
            } else {
                val engBonus = if (activeAbility() == CharacterAbilityType.ENGINEERING_MINING) 1.35f else 1.0f
                miningProgress = (miningProgress + 0.35f * miningPower * engBonus).coerceAtMost(1f)
                audio.playMineHit()
                if (miningProgress >= 1f) {
                    breakBlockAt(hit.x, hit.y, hit.z, block)
                }
            }
        }
    }

    fun triggerPlaceOrInteract() = withPlatformLock(simLock) {
        swingAnim = 0.7f
        val heldItem = GameCatalog.getItem(heldItemId)
        if (heldItem != null && heldItem.isThrowable) {
            val hit = currentHit ?: raycastBlock(interactRange)
            if (hit != null) {
                val targetBlock = world.getBlock(hit.x, hit.y, hit.z)
                if (tryInteractBlock(hit.x, hit.y, hit.z, targetBlock)) return@withPlatformLock
            }
            triggerThrowHeldItem()
            return@withPlatformLock
        }
        if (heldItemId == "MED_SPRAY") {
            callbacks.onUseSpecialHeldItem()
            return@withPlatformLock
        }
        if (heldItemCategory == ItemCategory.FOOD && gameMode != GameMode.CREATIVE && hunger < 20) {
            callbacks.onEatHeldItem()
            return@withPlatformLock
        }
        val hit = currentHit ?: raycastBlock(interactRange) ?: return@withPlatformLock
        val targetBlock = world.getBlock(hit.x, hit.y, hit.z)
        if (tryInteractBlock(hit.x, hit.y, hit.z, targetBlock)) return@withPlatformLock

        val toPlace = selectedBlock ?: return@withPlatformLock
        if (toPlace != BlockType.AIR) {
            // Avoid placing inside player body
            val px = floor(playerX).toInt()
            val py = floor(playerY).toInt()
            val pz = floor(playerZ).toInt()
            val insidePlayer = (hit.placeX == px && hit.placeZ == pz && (hit.placeY == py || hit.placeY == py + 1))
            if (!insidePlayer && hit.placeY in 1 until PlanetWorld.CHUNK_HEIGHT - 1) {
                world.setBlockAndRecord(hit.placeX, hit.placeY, hit.placeZ, toPlace)
                audio.playBlockPlace()
                callbacks.onBlockPlaced(toPlace)
                if (isRedstoneRelated(toPlace)) {
                    evaluateRedstoneNow()
                }
                if (toPlace == BlockType.WITHER_SKELETON_SKULL || toPlace == BlockType.SOUL_SAND || toPlace == BlockType.SOUL_SOIL) {
                    tryTriggerWitherRitualNear(hit.placeX, hit.placeY, hit.placeZ)
                }
                if (toPlace == BlockType.END_PORTAL) {
                    if (isEndPortalPlanetAllowed(world.planet.id)) {
                        spawnBlockParticles(hit.placeX + 0.5f, hit.placeY + 1.0f, hit.placeZ + 0.5f, 0xFF00F5D4.toInt(), 16)
                        spawnBlockParticles(hit.placeX + 0.5f, hit.placeY + 1.0f, hit.placeZ + 0.5f, 0xFF9D4EDD.toInt(), 12)
                        audio.playLevelUp()
                        callbacks.onActivateEndPortal()
                    } else {
                        spawnBlockParticles(hit.placeX + 0.5f, hit.placeY + 1.0f, hit.placeZ + 0.5f, 0xFFEF4444.toInt(), 8)
                        callbacks.onWeaponToast("End Portal cannot activate on ${world.planet.name}! Use it on The Sun.")
                    }
                }
            }
        }
    }

    private fun tryInteractBlock(wx: Int, wy: Int, wz: Int, block: BlockType): Boolean {
        return when (block) {
            BlockType.CRAFTING_TABLE -> { callbacks.onOpenCraftingTable(); true }
            BlockType.FURNACE -> { callbacks.onOpenFurnace(); true }
            BlockType.STORAGE_CHEST -> { callbacks.onOpenChest(); true }
            BlockType.LAUNCHPAD -> { callbacks.onOpenSpaceMap(); true }
            BlockType.UPGRADE_FORGE -> { callbacks.onOpenUpgradeForge(); true }
            BlockType.END_PORTAL -> {
                if (isEndPortalPlanetAllowed(world.planet.id)) {
                    spawnBlockParticles(wx + 0.5f, wy + 1.0f, wz + 0.5f, 0xFF00F5D4.toInt(), 16)
                    spawnBlockParticles(wx + 0.5f, wy + 1.0f, wz + 0.5f, 0xFF9D4EDD.toInt(), 12)
                    audio.playLevelUp()
                    callbacks.onActivateEndPortal()
                } else {
                    spawnBlockParticles(wx + 0.5f, wy + 1.0f, wz + 0.5f, 0xFFEF4444.toInt(), 8)
                    callbacks.onWeaponToast("End Portal only activates on The Sun! (Blocked on ${world.planet.name})")
                }
                true
            }
            BlockType.LEVER_OFF -> {
                world.setBlockAndRecord(wx, wy, wz, BlockType.LEVER_ON)
                audio.playBlockPlace()
                evaluateRedstoneNow()
                true
            }
            BlockType.LEVER_ON -> {
                world.setBlockAndRecord(wx, wy, wz, BlockType.LEVER_OFF)
                audio.playBlockPlace()
                evaluateRedstoneNow()
                true
            }
            BlockType.TNT -> {
                if (heldItemId == "FLINT_STEEL") {
                    igniteTntAt(wx, wy, wz)
                    true
                } else false
            }
            else -> false
        }
    }

    private fun isRedstoneRelated(b: BlockType): Boolean = b in setOf(
        BlockType.REDSTONE_WIRE, BlockType.REDSTONE_WIRE_ON, BlockType.REDSTONE_LAMP,
        BlockType.REDSTONE_LAMP_ON, BlockType.REDSTONE_TORCH, BlockType.LEVER_OFF,
        BlockType.LEVER_ON, BlockType.PISTON, BlockType.STICKY_PISTON, BlockType.DISPENSER, BlockType.TNT
    )

    private fun igniteTntAt(wx: Int, wy: Int, wz: Int) {
        world.setBlockAndRecord(wx, wy, wz, BlockType.AIR)
        if (primedTnts.none { it.x == wx && it.y == wy && it.z == wz }) {
            primedTnts.add(PrimedTntEntity(wx, wy, wz, fuse = 2.8f))
            audio.playMineHit()
        }
    }

    fun evaluateRedstoneNow(): RedstoneEvalResult = withPlatformLock(simLock) {
        val cx = floor(playerX).toInt()
        val cz = floor(playerZ).toInt()
        val minX = min(-12, cx - 18)
        val maxX = max(16, cx + 18)
        val minZ = min(-12, cz - 18)
        val maxZ = max(16, cz + 18)
        val minY = 20
        val maxY = 80

        fun pack(x: Int, y: Int, z: Int): Long =
            ((x.toLong() and 0xFFFFFL) shl 40) or ((y.toLong() and 0xFFL) shl 32) or (z.toLong() and 0xFFFFFFFFL)

        val queue = ArrayDeque<RedstonePos>()
        val poweredSet = HashSet<Long>()
        val sourceSet = HashSet<Long>()

        for (y in minY..maxY) {
            for (z in minZ..maxZ) {
                for (x in minX..maxX) {
                    val b = world.getBlock(x, y, z)
                    if (b == BlockType.LEVER_ON || b == BlockType.REDSTONE_TORCH) {
                        val k = pack(x, y, z)
                        sourceSet.add(k)
                        poweredSet.add(k)
                        queue.addLast(RedstonePos(x, y, z))
                    }
                }
            }
        }

        val dirs = arrayOf(
            intArrayOf(1, 0, 0), intArrayOf(-1, 0, 0),
            intArrayOf(0, 1, 0), intArrayOf(0, -1, 0),
            intArrayOf(0, 0, 1), intArrayOf(0, 0, -1)
        )

        val poweredWires = HashSet<Long>()
        while (queue.isNotEmpty()) {
            val cur = queue.removeFirst()
            for (d in dirs) {
                val nx = cur.x + d[0]
                val ny = cur.y + d[1]
                val nz = cur.z + d[2]
                val nk = pack(nx, ny, nz)
                if (nk in poweredSet) continue
                val nb = world.getBlock(nx, ny, nz)
                if (nb == BlockType.REDSTONE_WIRE || nb == BlockType.REDSTONE_WIRE_ON) {
                    poweredSet.add(nk)
                    poweredWires.add(nk)
                    queue.addLast(RedstonePos(nx, ny, nz))
                }
            }
        }

        // Update wire states
        for (y in minY..maxY) {
            for (z in minZ..maxZ) {
                for (x in minX..maxX) {
                    val b = world.getBlock(x, y, z)
                    val k = pack(x, y, z)
                    if (b == BlockType.REDSTONE_WIRE && k in poweredWires) {
                        world.setBlockAndRecord(x, y, z, BlockType.REDSTONE_WIRE_ON)
                    } else if (b == BlockType.REDSTONE_WIRE_ON && k !in poweredWires) {
                        world.setBlockAndRecord(x, y, z, BlockType.REDSTONE_WIRE)
                    }
                }
            }
        }

        fun hasPoweredNeighbor(x: Int, y: Int, z: Int): Boolean {
            for (d in dirs) {
                if (pack(x + d[0], y + d[1], z + d[2]) in poweredSet) return true
            }
            return false
        }

        val activeDispensers = mutableListOf<RedstonePos>()
        var poweredCount = poweredWires.size

        for (y in minY..maxY) {
            for (z in minZ..maxZ) {
                for (x in minX..maxX) {
                    val b = world.getBlock(x, y, z)
                    val lit = hasPoweredNeighbor(x, y, z)
                    when (b) {
                        BlockType.REDSTONE_LAMP -> if (lit) {
                            world.setBlockAndRecord(x, y, z, BlockType.REDSTONE_LAMP_ON)
                            poweredCount++
                        }
                        BlockType.REDSTONE_LAMP_ON -> if (!lit) {
                            world.setBlockAndRecord(x, y, z, BlockType.REDSTONE_LAMP)
                        } else {
                            poweredCount++
                        }
                        BlockType.PISTON -> if (lit) {
                            val above = world.getBlock(x, y + 1, z)
                            val above2 = world.getBlock(x, y + 2, z)
                            if (above == BlockType.AIR) {
                                world.setBlockAndRecord(x, y, z, BlockType.PISTON_EXTENDED)
                                world.setBlockAndRecord(x, y + 1, z, BlockType.PISTON_HEAD)
                                poweredCount++
                            } else if (above != BlockType.BEDROCK && above2 == BlockType.AIR) {
                                world.setBlockAndRecord(x, y + 2, z, above)
                                world.setBlockAndRecord(x, y + 1, z, BlockType.PISTON_HEAD)
                                world.setBlockAndRecord(x, y, z, BlockType.PISTON_EXTENDED)
                                poweredCount++
                            }
                        }
                        BlockType.TNT -> if (lit) {
                            igniteTntAt(x, y, z)
                            poweredCount++
                        }
                        BlockType.DISPENSER -> if (lit) {
                            val pos = RedstonePos(x, y, z)
                            activeDispensers.add(pos)
                            poweredCount++
                            if (dispenserCooldown <= 0f) {
                                projectiles.add(
                                    ProjectileEntity(
                                        x = x + 0.5f,
                                        y = y + 0.5f,
                                        z = z + 1.1f,
                                        vx = 0f, vy = 0.05f, vz = 14f,
                                        life = 2.0f, damage = 6, color = 0xFFFF5555.toInt(), fromPlayer = true
                                    )
                                )
                            }
                        }
                        else -> {}
                    }
                }
            }
        }
        if (activeDispensers.isNotEmpty() && dispenserCooldown <= 0f) {
            dispenserCooldown = 1.0f
        }
        return RedstoneEvalResult(poweredCount, activeDispensers)
    }

    private fun breakBlockAt(wx: Int, wy: Int, wz: Int, block: BlockType) {
        if (block == BlockType.BEDROCK || block == BlockType.AIR || block == BlockType.WATER) return
        world.setBlockAndRecord(wx, wy, wz, BlockType.AIR)
        miningProgress = 0f
        audio.playBlockBreak()
        spawnBlockParticles(wx + 0.5f, wy + 0.5f, wz + 0.5f, block.primaryColor, 8)
        val dropId = block.dropItemId
        callbacks.onBlockMined(block, dropId)
        val ability = activeAbility()
        val natureOrganic = ability == CharacterAbilityType.NATURE_HARVEST && block in setOf(
            BlockType.GRASS, BlockType.DIRT, BlockType.OAK_LOG, BlockType.BIRCH_LOG, BlockType.SPRUCE_LOG,
            BlockType.OAK_LEAVES, BlockType.BIRCH_LEAVES, BlockType.SPRUCE_LEAVES, BlockType.SAND, BlockType.CACTUS
        ) && rng.nextFloat() < 0.35f
        val heavyOreBonus = ability == CharacterAbilityType.HEAVY_CARRY && block in setOf(
            BlockType.COAL_ORE, BlockType.COPPER_ORE, BlockType.IRON_ORE, BlockType.GOLD_ORE, BlockType.DIAMOND_ORE,
            BlockType.REDSTONE_ORE, BlockType.LAPIS_ORE, BlockType.EMERALD_ORE, BlockType.TITANIUM_ORE,
            BlockType.SOLAR_CORE, BlockType.HELIUM_CRYSTAL, BlockType.SUNFIRE_QUARTZ, BlockType.SULFUR_ORE,
            BlockType.METALLIC_HYDROGEN, BlockType.METHANE_CRYSTAL, BlockType.TRIDENTITE_ORE
        ) && rng.nextFloat() < 0.40f
        if (dropId != null && (natureOrganic || heavyOreBonus || (fortuneBonusChance > 0f && rng.nextFloat() < fortuneBonusChance))) {
            callbacks.onBlockMined(block, dropId)
        }
        if (isRedstoneRelated(block)) evaluateRedstoneNow()
        if (world.planet.id == "earth" &&
            block in setOf(BlockType.SCULK, BlockType.SCULK_SENSOR, BlockType.SCULK_SHRIEKER, BlockType.SCULK_CATALYST, BlockType.SCULK_VEIN) &&
            world.isInsideAncientCity(wx, wy, wz)
        ) {
            triggerAncientCityWardenSpawn(brokeSculk = true)
        }
    }

    private fun applyReactionAndKnockback(
        enemy: EnemyEntity,
        knockVx: Float,
        knockVy: Float,
        knockVz: Float,
        reaction: NpcReactionState,
        reactionDur: Float,
        cartoonStars: Boolean
    ) {
        enemy.vx = (enemy.vx + knockVx).coerceIn(-16f, 16f)
        enemy.vy = max(enemy.vy, knockVy.coerceIn(0f, 9f))
        enemy.vz = (enemy.vz + knockVz).coerceIn(-16f, 16f)
        if (reaction != NpcReactionState.NORMAL && reactionDur > 0f) {
            enemy.reactionState = reaction
            enemy.reactionTimer = max(enemy.reactionTimer, reactionDur)
        }
        if (cartoonStars) {
            spawnBlockParticles(enemy.x, enemy.y + 1.7f * enemy.scale, enemy.z, 0xFFFACC15.toInt(), 8)
            spawnBlockParticles(enemy.x, enemy.y + 1.4f * enemy.scale, enemy.z, 0xFF38BDF8.toInt(), 5)
        }
    }

    private fun damageEnemy(
        enemy: EnemyEntity,
        dmg: Int,
        knockVx: Float = 0f,
        knockVy: Float = 0f,
        knockVz: Float = 0f,
        reaction: NpcReactionState = NpcReactionState.NORMAL,
        reactionDur: Float = 0f,
        cartoonStars: Boolean = false
    ) {
        enemy.hp -= dmg
        enemy.hitFlashTimer = 0.25f
        applyReactionAndKnockback(enemy, knockVx, knockVy, knockVz, reaction, reactionDur, cartoonStars)
        spawnBlockParticles(enemy.x, enemy.y + 1f, enemy.z, enemy.accentColor, 6)
        if (enemy.hp <= 0) {
            enemies.remove(enemy)
            val xp = when {
                enemy.kind == MobKind.WITHER_BOSS -> 750L
                enemy.kind == MobKind.VOID_TITAN || enemy.isBoss -> world.planet.boss.rewardXp
                enemy.kind == MobKind.VERITY_WARDEN -> 350L
                enemy.kind == MobKind.MAGMOX -> 70L
                enemy.kind == MobKind.CRYSTHORN -> 65L
                enemy.kind == MobKind.FLORABEAST -> 60L
                enemy.kind == MobKind.VOIDLING -> 55L
                enemy.kind == MobKind.LUMIFOX -> 45L
                else -> 25L
            }
            val loot = when {
                enemy.kind == MobKind.WITHER_BOSS -> mapOf("NETHER_STAR" to 1, "SOUL_SAND" to 4, "OBSIDIAN" to 4, "DIAMOND" to 5)
                enemy.kind == MobKind.VOID_TITAN || enemy.isBoss -> world.planet.boss.rewardItems
                enemy.kind == MobKind.CREEPER -> mapOf("GUNPOWDER" to 2)
                enemy.kind == MobKind.COW || enemy.kind == MobKind.PIG -> mapOf("LEATHER" to 1, "COOKED_BEEF" to 1)
                enemy.kind == MobKind.SPIDER -> mapOf("STRING" to 2)
                enemy.kind == MobKind.WITHER_IMP -> mapOf("BLAZE_POWDER" to 1, "WITHER_SKELETON_SKULL" to 1)
                enemy.kind == MobKind.BLAZE_SENTINEL -> mapOf("BLAZE_POWDER" to 1)
                enemy.kind == MobKind.LUMIFOX -> mapOf("GLOWSTONE" to 2, "GOLD_INGOT" to 1, "ENDER_PEARL" to 1)
                enemy.kind == MobKind.VOIDLING -> mapOf("ENDER_PEARL" to 2, "OBSIDIAN" to 1)
                enemy.kind == MobKind.MAGMOX -> mapOf("BLAZE_POWDER" to 2, "SOLAR_CORE" to 1, "DIAMOND" to 1)
                enemy.kind == MobKind.CRYSTHORN -> mapOf("VOID_CRYSTAL" to 2, "DIAMOND" to 1, "ENERGY_CORE" to 1)
                enemy.kind == MobKind.FLORABEAST -> mapOf("LUMINOUS_FLORA" to 2, "GOLDEN_APPLE" to 1, "EMERALD" to 1)
                enemy.kind == MobKind.SHULK_STALKER -> mapOf("ENDER_PEARL" to 1)
                enemy.kind == MobKind.LUNAR_DRONE || enemy.kind == MobKind.CRATER_GOLEM -> mapOf("TITANIUM_ORE" to 1)
                enemy.kind == MobKind.MARTIAN_SCORPION || enemy.kind == MobKind.DUST_RAIDER -> mapOf("REDSTONE" to 2)
                enemy.kind == MobKind.SOLAR_SCARAB || enemy.kind == MobKind.SCORCH_GOLEM -> mapOf("SUNFIRE_QUARTZ" to 1)
                enemy.kind == MobKind.SULFUR_WRAITH || enemy.kind == MobKind.ACID_CRAWLER -> mapOf("SULFUR_ORE" to 1)
                enemy.kind == MobKind.STORM_LEVIATHAN || enemy.kind == MobKind.GALE_SPARK -> mapOf("METALLIC_HYDROGEN" to 1)
                enemy.kind == MobKind.RING_SENTINEL || enemy.kind == MobKind.CRYO_WRAITH -> mapOf("RING_ICE" to 1)
                enemy.kind == MobKind.FROST_SHADE || enemy.kind == MobKind.GLACIER_STALKER -> mapOf("METHANE_CRYSTAL" to 1)
                enemy.kind == MobKind.ABYSSAL_DRIFTER || enemy.kind == MobKind.TRIDENT_GUARD -> mapOf("TRIDENTITE_ORE" to 1)
                enemy.kind == MobKind.SOLAR_SERAPH || enemy.kind == MobKind.PLASMA_WRAITH -> mapOf("SOLAR_CORE" to 1)
                enemy.kind == MobKind.VERITY_WARDEN -> mapOf("DIAMOND" to 3, "REDSTONE" to 5)
                else -> mapOf("IRON_INGOT" to 1)
            }
            callbacks.onEnemyDefeated(enemy.isBoss, xp, loot)
            if (enemy.kind == MobKind.VERITY_WARDEN) {
                callbacks.onVerityWardenDefeated()
            }
            if (enemy.kind == MobKind.WITHER_BOSS) {
                callbacks.onWitherBossDefeated()
            }
            if (enemies.none { it.isBoss }) {
                audio.setEnvironment(world.planet.orderIndex, false)
            }
        }
    }

    private fun findTargetedEnemy(maxDist: Float): EnemyEntity? {
        val dirX = sin(yaw) * cos(pitch)
        val dirY = -sin(pitch)
        val dirZ = -cos(yaw) * cos(pitch)
        var best: EnemyEntity? = null
        var bestD = maxDist
        for (e in enemies) {
            val dx = e.x - playerX
            val dy = (e.y + 0.9f * e.scale) - (playerY + 1.55f)
            val dz = e.z - playerZ
            val d = sqrt(dx * dx + dy * dy + dz * dz)
            if (d > bestD || d < 0.01f) continue
            val dot = (dx * dirX + dy * dirY + dz * dirZ) / d
            if (dot > 0.72f) {
                best = e
                bestD = d
            }
        }
        return best
    }

    fun raycastBlock(maxDist: Float): RaycastHit? {
        val eyeX = playerX
        val eyeY = playerY + 1.62f
        val eyeZ = playerZ
        val dirX = sin(yaw) * cos(pitch)
        val dirY = -sin(pitch)
        val dirZ = -cos(yaw) * cos(pitch)

        var prevBx = floor(eyeX).toInt()
        var prevBy = floor(eyeY).toInt()
        var prevBz = floor(eyeZ).toInt()
        var t = 0.1f
        val stepSize = 0.08f
        while (t <= maxDist) {
            val sx = eyeX + dirX * t
            val sy = eyeY + dirY * t
            val sz = eyeZ + dirZ * t
            val bx = floor(sx).toInt()
            val by = floor(sy).toInt()
            val bz = floor(sz).toInt()
            if (by in 0 until PlanetWorld.CHUNK_HEIGHT) {
                val block = world.getBlock(bx, by, bz)
                if (block != BlockType.AIR && block != BlockType.WATER) {
                    return RaycastHit(bx, by, bz, prevBx, prevBy, prevBz, t)
                }
            }
            prevBx = bx; prevBy = by; prevBz = bz
            t += stepSize
        }
        return null
    }

    private fun spawnBlockParticles(x: Float, y: Float, z: Float, color: Int, count: Int) {
        for (i in 0 until count) {
            particles.add(
                ParticleEntity(
                    x = x + (rng.nextFloat() - 0.5f) * 0.4f,
                    y = y + (rng.nextFloat() - 0.5f) * 0.4f,
                    z = z + (rng.nextFloat() - 0.5f) * 0.4f,
                    vx = (rng.nextFloat() - 0.5f) * 3.5f,
                    vy = 1.5f + rng.nextFloat() * 2.5f,
                    vz = (rng.nextFloat() - 0.5f) * 3.5f,
                    life = 0.5f, maxLife = 0.5f, color = color
                )
            )
        }
    }

    fun step(rawDt: Float): HudSnapshot = withPlatformLock(simLock) {
        val dt = rawDt.coerceIn(0.001f, 0.05f)
        if (attackCooldownTimer > 0f) attackCooldownTimer = (attackCooldownTimer - dt).coerceAtLeast(0f)
        if (dispenserCooldown > 0f) dispenserCooldown = (dispenserCooldown - dt).coerceAtLeast(0f)
        if (phantomCloakTimer > 0f) phantomCloakTimer = (phantomCloakTimer - dt).coerceAtLeast(0f)
        if (characterAbilityCooldown > 0f) characterAbilityCooldown = (characterAbilityCooldown - dt).coerceAtLeast(0f)
        if (ancientCityWardenCooldown > 0f) ancientCityWardenCooldown = (ancientCityWardenCooldown - dt).coerceAtLeast(0f)
        if (bossBannerTimer > 0f) {
            bossBannerTimer -= dt
            if (bossBannerTimer <= 0f) bossAbilityBanner = null
        }
        if (swingAnim > 0f) swingAnim = (swingAnim - dt * 4.5f).coerceAtLeast(0f)

        // Active blaster reload timer
        val reloadingId = reloadingWeaponId
        if (reloadingId != null) {
            if (heldItemId != reloadingId) {
                reloadingWeaponId = null
                reloadTimer = 0f
            } else {
                reloadTimer -= dt
                if (reloadTimer <= 0f) {
                    val reloadItem = GameCatalog.getItem(reloadingId)
                    if (reloadItem != null && reloadItem.magazineSize > 0) {
                        val cur = getClipAmmo(reloadItem.id)
                        val need = (reloadItem.magazineSize - cur).coerceAtLeast(0)
                        val ammoId = reloadItem.ammoItemId
                        val loaded = if (gameMode == GameMode.CREATIVE || ammoId == null) {
                            need
                        } else {
                            val avail = profile.countItem(ammoId).toInt().coerceAtLeast(0)
                            val take = min(need, avail)
                            if (take > 0 && callbacks.onConsumeItem(ammoId, take)) take else 0
                        }
                        weaponClips[reloadItem.id] = (cur + loaded).coerceAtMost(reloadItem.magazineSize)
                        audio.playCraft()
                    }
                    reloadingWeaponId = null
                    reloadTimer = 0f
                }
            }
        }

        dayTime = (dayTime + dt * 0.003f) % 1.0f

        updatePlayerMovement(dt)
        world.ensureChunksAround(playerX, playerZ, 2)

        val ability = activeAbility()
        val reach = effectiveInteractRange()

        // Raycast & sustained mining
        val hit = raycastBlock(reach)
        currentHit = hit
        val targetBlock = if (hit != null) world.getBlock(hit.x, hit.y, hit.z) else BlockType.AIR
        if (isMiningHeld && hit != null && targetBlock != BlockType.AIR && targetBlock != BlockType.WATER) {
            val coord = Triple(hit.x, hit.y, hit.z)
            if (lastMinedCoord != coord) {
                miningProgress = 0f
                lastMinedCoord = coord
            }
            val engMult = if (ability == CharacterAbilityType.ENGINEERING_MINING) 1.35f else 1.0f
            val speed = (miningPower * engMult) / targetBlock.hardness.coerceAtLeast(0.25f)
            miningProgress += dt * speed * 1.4f
            swingAnim = 0.8f
            if (miningProgress >= 1f) {
                breakBlockAt(hit.x, hit.y, hit.z, targetBlock)
            }
        } else {
            miningProgress = 0f
        }

        // Submersion & Oxygen
        val headBlock = world.getBlock(floor(playerX).toInt(), floor(playerY + 1.5f).toInt(), floor(playerZ).toInt())
        val isSubmerged = headBlock == BlockType.WATER
        val needsSuitO2 = !world.planet.hasOxygen && suitTier < world.planet.requiredSuitTier
        val oxygenDraining = isSubmerged || needsSuitO2

        if (gameMode != GameMode.CREATIVE) {
            if (oxygenDraining) {
                val o2Interval = when (ability) {
                    CharacterAbilityType.OXYGEN_EFFICIENCY -> 1.12f
                    CharacterAbilityType.ZENITH_SUPREME -> 0.90f
                    else -> 0.45f
                }
                oxygenAccum += dt
                if (oxygenAccum >= o2Interval) {
                    oxygenAccum = 0f
                    if (oxygen > 0) {
                        oxygen = (oxygen - 2).coerceAtLeast(0)
                    } else {
                        applyPlayerDamage(2)
                    }
                }
            } else {
                oxygenAccum += dt
                if (oxygenAccum >= 0.25f && oxygen < maxOxygen) {
                    oxygenAccum = 0f
                    oxygen = (oxygen + 2).coerceAtMost(maxOxygen)
                }
            }

            // Hunger & Health regen
            hungerAccum += dt
            if (hungerAccum >= 18f) {
                hungerAccum = 0f
                if (abs(moveInputX) > 0.1f || abs(moveInputY) > 0.1f) {
                    hunger = (hunger - 1).coerceAtLeast(0)
                    callbacks.onHungerChanged(hunger, health)
                }
            }
            if (needsSuitO2 && world.planet.orderIndex >= 3) {
                val isHotWorld = world.planet.id in setOf("nether", "mercury", "venus", "sun")
                val isColdWorld = world.planet.id in setOf("saturn", "uranus", "neptune")
                val hazardInterval = when {
                    ability == CharacterAbilityType.HEAT_RESISTANCE && isHotWorld -> 8.2f
                    ability == CharacterAbilityType.FIRE_RESISTANCE && isHotWorld -> 6.0f
                    ability == CharacterAbilityType.COLD_RESISTANCE && isColdWorld -> 7.5f
                    ability == CharacterAbilityType.ZENITH_SUPREME -> 6.0f
                    else -> 3.0f
                }
                hazardAccum += dt
                if (hazardAccum >= hazardInterval) {
                    hazardAccum = 0f
                    applyPlayerDamage(1)
                }
            }
        } else {
            oxygen = maxOxygen
        }

        checkAncientCityExploration(dt)
        updateEntities(dt)

        val activeBoss = enemies.firstOrNull { it.isBoss }
        val biome = world.getBiomeAt(floor(playerX).toInt(), floor(playerY).toInt(), floor(playerZ).toInt())
        val targetLight = if (hit != null) world.getBlockLight(hit.placeX, hit.placeY, hit.placeZ) else 15
        val yawDeg = (((yaw * 180f / PI.toFloat()) % 360f) + 360f) % 360f
        val pitchDeg = (pitch * 180f / PI.toFloat())
        val heldItemDef = GameCatalog.getItem(heldItemId)
        val isBlaster = heldItemDef?.toolType == ToolType.BLASTER
        val isReloadingNow = isBlaster && reloadingWeaponId == heldItemId && reloadTotalDuration > 0f
        val relProg = if (isReloadingNow) (1f - reloadTimer / reloadTotalDuration).coerceIn(0f, 1f) else 0f

        val ch = CharacterCatalog.getById(selectedCharacterId)
        val aimedEnemy = findTargetedEnemy(reach + 4f)
        val scanInfo = if (ability == CharacterAbilityType.TARGET_SCANNER) {
            when {
                aimedEnemy != null -> "SCAN: ${aimedEnemy.name} (${aimedEnemy.hp}/${aimedEnemy.maxHp} HP • ${aimedEnemy.reactionState.name})"
                hit != null && targetBlock != BlockType.AIR -> "SCAN: ${targetBlock.displayName} (Hardness ${targetBlock.hardness})"
                else -> "SCAN: Ready — Aim at block or NPC"
            }
        } else null
        val visionBoost = when (ability) {
            CharacterAbilityType.ENERGY_VISION -> 0.42f
            CharacterAbilityType.ZENITH_SUPREME -> 0.20f
            else -> 0f
        }

        return HudSnapshot(
            health = health,
            maxHealth = maxHealth,
            hunger = hunger,
            oxygen = oxygen,
            maxOxygen = maxOxygen,
            armorPoints = armorPoints,
            isSubmerged = isSubmerged,
            oxygenDraining = oxygenDraining,
            activeBossName = activeBoss?.name,
            activeBossTitle = activeBoss?.bossTitle,
            activeBossHp = activeBoss?.hp ?: 0,
            activeBossMaxHp = activeBoss?.maxHp ?: 1,
            bossAbilityBanner = bossAbilityBanner,
            targetBlockName = if (targetBlock != BlockType.AIR) targetBlock.displayName else null,
            miningProgress = miningProgress,
            nearLaunchpad = isNearBlock(BlockType.LAUNCHPAD, 2),
            nearChest = isNearBlock(BlockType.STORAGE_CHEST, 2),
            hazardActive = !world.planet.hasOxygen && suitTier < world.planet.requiredSuitTier,
            dayTimeNormalized = dayTime,
            biomeName = biome.displayName,
            playerX = floor(playerX).toInt(),
            playerY = floor(playerY).toInt(),
            playerZ = floor(playerZ).toInt(),
            fastMode = fastMode,
            flyMode = flyMode,
            noclipMode = noclipMode,
            interactRange = reach,
            entityCount = enemies.size + projectiles.size + throwables.size + primedTnts.size,
            targetBlockLight = targetLight,
            worldSeed = world.seed,
            yawDeg = yawDeg,
            pitchDeg = pitchDeg,
            heldItemId = heldItemId,
            heldItemName = heldItemDef?.name ?: "",
            isHeldBlaster = isBlaster,
            isHeldThrowable = heldItemDef?.isThrowable == true,
            isHeldSpecialUsable = heldItemId == "MED_SPRAY",
            heldClipAmmo = if (isBlaster && heldItemDef != null) getClipAmmo(heldItemDef.id) else 0,
            heldClipMax = if (isBlaster) (heldItemDef?.magazineSize ?: 0) else 0,
            reserveAmmoCount = if (isBlaster && heldItemDef != null) getReserveAmmoForItem(heldItemDef.id) else 0,
            isReloading = isReloadingNow,
            reloadProgress = relProg,
            selectedCharacterId = ch.id,
            characterName = ch.name,
            abilityName = ch.abilityName,
            hasActiveAbility = ch.hasActiveAbility,
            abilityCooldownRemaining = characterAbilityCooldown,
            cloakActive = phantomCloakTimer > 0f,
            scannedTargetInfo = scanInfo,
            ambientVisionBoost = visionBoost
        )
    }

    private fun isNearBlock(target: BlockType, r: Int): Boolean {
        val px = floor(playerX).toInt()
        val py = floor(playerY).toInt()
        val pz = floor(playerZ).toInt()
        for (dx in -r..r) for (dy in -1..2) for (dz in -r..r) {
            if (world.getBlock(px + dx, py + dy, pz + dz) == target) return true
        }
        return false
    }

    private fun updatePlayerMovement(dt: Float) {
        val ability = activeAbility()
        val charMoveMult = when (ability) {
            CharacterAbilityType.EXPLORATION_SPEED -> 1.15f
            CharacterAbilityType.ALIEN_MOBILITY -> 1.12f
            CharacterAbilityType.STEALTH_AGGRO -> if (sprintMode) 1.10f else 1.0f
            CharacterAbilityType.ZENITH_SUPREME -> 1.20f
            else -> 1.0f
        }
        val charFlyMult = when (ability) {
            CharacterAbilityType.FLIGHT_MASTERY -> 1.35f
            CharacterAbilityType.ZENITH_SUPREME -> 1.20f
            else -> 1.0f
        }
        val baseSpeed = if (sprintMode) 6.8f else if (sneakMode) 2.5f else 4.8f
        val fastMult = if (fastMode) 1.9f else 1f
        val speed = baseSpeed * moveSpeedBonusMultiplier * charMoveMult * (if (flyMode) 1.55f * charFlyMult else 1f) * fastMult
        val fwdX = sin(yaw)
        val fwdZ = -cos(yaw)
        val rightX = cos(yaw)
        val rightZ = sin(yaw)

        playerVx = (rightX * moveInputX + fwdX * moveInputY) * speed
        playerVz = (rightZ * moveInputX + fwdZ * moveInputY) * speed

        if (abs(playerVx) > 0.05f || abs(playerVz) > 0.05f) {
            walkAnim = (walkAnim + dt * 9f * (if (fastMode) 1.35f else 1f)) % (2f * PI.toFloat())
        }

        if (noclipMode) {
            playerVy = when {
                jumpPressed -> 7.0f * fastMult
                flyDownPressed -> -7.0f * fastMult
                else -> 0f
            }
            playerX += playerVx * dt
            playerY = (playerY + playerVy * dt).coerceIn(2f, 120f)
            playerZ += playerVz * dt
            return
        }

        if (flyMode) {
            playerVy = when {
                jumpPressed -> 6.5f * fastMult * charFlyMult
                flyDownPressed -> -6.5f * fastMult * charFlyMult
                else -> 0f
            }
            playerX += playerVx * dt
            playerY = (playerY + playerVy * dt).coerceIn(2f, 120f)
            playerZ += playerVz * dt
            return
        }

        val charGravityScale = when (ability) {
            CharacterAbilityType.ALIEN_MOBILITY -> 0.78f
            CharacterAbilityType.SUPER_JUMP -> 0.88f
            CharacterAbilityType.FLIGHT_MASTERY -> if (playerVy < 0f && jumpPressed) 0.45f else 0.92f
            CharacterAbilityType.ZENITH_SUPREME -> 0.85f
            else -> 1.0f
        }
        val jumpSpeed = when (ability) {
            CharacterAbilityType.SUPER_JUMP -> 10.4f
            CharacterAbilityType.ZENITH_SUPREME -> 9.9f
            CharacterAbilityType.ALIEN_MOBILITY -> 9.2f
            else -> 8.4f
        }

        val gravity = 20f * world.planet.gravity * charGravityScale
        playerVy -= gravity * dt

        val nx = playerX + playerVx * dt
        if (!isColliding(nx, playerY, playerZ)) playerX = nx
        val nz = playerZ + playerVz * dt
        if (!isColliding(playerX, playerY, nz)) playerZ = nz

        val ny = playerY + playerVy * dt
        if (!isColliding(playerX, ny, playerZ)) {
            playerY = ny
        } else {
            if (playerVy < 0f && jumpPressed) {
                playerVy = jumpSpeed
            } else {
                playerVy = 0f
            }
        }
        if (jumpPressed && isOnGround()) {
            playerVy = jumpSpeed
        }
    }

    private fun isOnGround(): Boolean = isColliding(playerX, playerY - 0.08f, playerZ)

    private fun isColliding(cx: Float, fy: Float, cz: Float): Boolean {
        val hw = 0.28f
        val xs = intArrayOf(floor(cx - hw).toInt(), floor(cx + hw).toInt())
        val zs = intArrayOf(floor(cz - hw).toInt(), floor(cz + hw).toInt())
        val ys = intArrayOf(floor(fy).toInt(), floor(fy + 1.0f).toInt(), floor(fy + 1.72f).toInt())
        for (x in xs) for (y in ys) for (z in zs) {
            if (y < 0) return true
            if (world.getBlock(x, y, z).solid) return true
        }
        return false
    }

    private fun applyPlayerDamage(rawDmg: Int) {
        if (gameMode == GameMode.CREATIVE) return
        val ability = activeAbility()
        val elementMitigation = when {
            ability == CharacterAbilityType.HEAT_RESISTANCE && world.planet.id in setOf("nether", "mercury", "venus", "sun") -> 0.50f
            ability == CharacterAbilityType.FIRE_RESISTANCE && world.planet.id in setOf("nether", "sun", "mercury") -> 0.45f
            ability == CharacterAbilityType.COLD_RESISTANCE && world.planet.id in setOf("saturn", "uranus", "neptune") -> 0.50f
            ability == CharacterAbilityType.ZENITH_SUPREME -> 0.35f
            else -> 0f
        }
        val reduction = ((armorPoints / 40f) + elementMitigation).coerceIn(0f, 0.85f)
        val dmg = max(1, (rawDmg * (1f - reduction)).toInt())
        health = (health - dmg).coerceAtLeast(0)
        audio.playDamage()
        if (health <= 0) {
            health = maxHealth
            hunger = 20
            oxygen = maxOxygen
            respawnOnStarterPad()
            callbacks.onPlayerDamaged(health, true)
        } else {
            callbacks.onPlayerDamaged(health, false)
        }
    }

    private fun updateEntities(dt: Float) {
        // Primed TNT
        val tntIter = primedTnts.iterator()
        while (tntIter.hasNext()) {
            val tnt = tntIter.next()
            tnt.fuse -= dt
            if (tnt.fuse <= 0f) {
                tntIter.remove()
                for (dx in -2..2) for (dy in -2..2) for (dz in -2..2) {
                    if (dx * dx + dy * dy + dz * dz <= 6) {
                        val b = world.getBlock(tnt.x + dx, tnt.y + dy, tnt.z + dz)
                        if (b != BlockType.BEDROCK && b != BlockType.LAUNCHPAD && b != BlockType.AIR) {
                            world.setBlockAndRecord(tnt.x + dx, tnt.y + dy, tnt.z + dz, BlockType.AIR)
                        }
                    }
                }
                spawnBlockParticles(tnt.x + 0.5f, tnt.y + 0.5f, tnt.z + 0.5f, 0xFFFF6D00.toInt(), 18)
                audio.playBossRoar()
            }
        }

        // Enemies, Knockback, Arcade Reactions & Special Abilities
        for (e in enemies.toList()) {
            if (e.hitFlashTimer > 0f) e.hitFlashTimer = (e.hitFlashTimer - dt).coerceAtLeast(0f)
            if (e.attackCooldown > 0f) e.attackCooldown = (e.attackCooldown - dt).coerceAtLeast(0f)

            if (e.reactionTimer > 0f) {
                e.reactionTimer = (e.reactionTimer - dt).coerceAtLeast(0f)
                if (e.reactionTimer <= 0f) {
                    e.reactionState = NpcReactionState.NORMAL
                }
            }

            // Knockback velocity integration & friction
            if (abs(e.vx) > 0.02f || abs(e.vz) > 0.02f || abs(e.vy) > 0.02f) {
                val nkx = e.x + e.vx * dt
                val nkz = e.z + e.vz * dt
                if (!world.getBlock(floor(nkx).toInt(), floor(e.y + 0.4f).toInt(), floor(e.z).toInt()).solid) e.x = nkx
                if (!world.getBlock(floor(e.x).toInt(), floor(e.y + 0.4f).toInt(), floor(nkz).toInt()).solid) e.z = nkz
                e.y += e.vy * dt
                e.vy -= 18f * world.planet.gravity * dt
                val damp = max(0f, 1f - 6.2f * dt)
                e.vx *= damp
                e.vz *= damp
            }

            val dx = playerX - e.x
            val dz = playerZ - e.z
            val dist = sqrt(dx * dx + dz * dz).coerceAtLeast(0.01f)

            when (e.reactionState) {
                NpcReactionState.STUNNED -> {
                    e.yaw += sin(dayTime * 180f) * 3.5f * dt
                    if (rng.nextFloat() < dt * 4.5f) {
                        particles.add(
                            ParticleEntity(
                                x = e.x + (rng.nextFloat() - 0.5f) * 0.5f,
                                y = e.y + 1.85f * e.scale,
                                z = e.z + (rng.nextFloat() - 0.5f) * 0.5f,
                                vx = (rng.nextFloat() - 0.5f) * 1.1f,
                                vy = 1.4f,
                                vz = (rng.nextFloat() - 0.5f) * 1.1f,
                                life = 0.45f, maxLife = 0.45f, color = 0xFFFACC15.toInt(), size = 0.14f
                            )
                        )
                    }
                }
                NpcReactionState.FLEEING -> {
                    e.yaw = atan2(-dx, dz)
                    val fleeSpd = if (e.isBoss) 2.2f else 3.4f
                    val fx = e.x - (dx / dist) * fleeSpd * dt
                    val fz = e.z - (dz / dist) * fleeSpd * dt
                    if (!world.getBlock(floor(fx).toInt(), floor(e.y + 0.5f).toInt(), floor(fz).toInt()).solid) {
                        e.x = fx
                        e.z = fz
                        e.walkCycle = (e.walkCycle + dt * 10f) % (2f * PI.toFloat())
                    }
                }
                NpcReactionState.SURPRISED -> {
                    e.yaw = atan2(dx, -dz)
                }
                NpcReactionState.NORMAL -> {
                    val stealthDetectMax = when {
                        phantomCloakTimer > 0f -> 0f
                        activeAbility() == CharacterAbilityType.STEALTH_AGGRO -> 13.5f
                        else -> 28f
                    }
                    if (e.hostile && stealthDetectMax > 0.5f && dist in 0.5f..stealthDetectMax) {
                        e.yaw = atan2(dx, -dz)
                        if (dist > 1.8f) {
                            val spd = when {
                                e.kind == MobKind.LUMIFOX -> 3.4f
                                e.kind == MobKind.VOIDLING -> 2.8f
                                e.kind == MobKind.VOID_TITAN || e.isBoss -> 2.7f
                                else -> 2.0f
                            }
                            e.x += (dx / dist) * spd * dt
                            e.z += (dz / dist) * spd * dt
                            e.walkCycle = (e.walkCycle + dt * (if (e.kind == MobKind.LUMIFOX) 9f else 6f)) % (2f * PI.toFloat())
                        }

                        if (dist < 2.2f && e.attackCooldown <= 0f) {
                            e.attackCooldown = if (e.kind == MobKind.LUMIFOX) 0.95f else 1.25f
                            applyPlayerDamage(e.damage)
                        }

                        // Special Ranged Abilities (Verity Warden / Wither / 6 Cosmic Beasts / Void Titan Final Boss)
                        e.abilityTimer -= dt
                        if (e.abilityTimer <= 0f && dist <= 26f) {
                            if (e.kind == MobKind.WITHER_BOSS) {
                                val enraged = e.hp * 2 <= e.maxHp
                                e.abilityTimer = if (enraged) 2.2f else 3.0f
                                val dyAim = (playerY + 1.0f) - (e.y + 1.45f * e.scale)
                                val totalLen = sqrt(dx * dx + dyAim * dyAim + dz * dz).coerceAtLeast(0.1f)
                                val baseVx = dx / totalLen
                                val baseVy = dyAim / totalLen
                                val baseVz = dz / totalLen
                                val perpX = -baseVz
                                val perpZ = baseVx
                                val spreads = floatArrayOf(-0.14f, 0f, 0.14f)
                                for (idx in spreads.indices) {
                                    val sp = spreads[idx]
                                    val sx = baseVx + perpX * sp
                                    val sz = baseVz + perpZ * sp
                                    val nLen = sqrt(sx * sx + baseVy * baseVy + sz * sz).coerceAtLeast(0.1f)
                                    val boltColor = if (idx == 1) 0xFF9D4EDD.toInt() else 0xFF2B2D42.toInt()
                                    projectiles.add(
                                        ProjectileEntity(
                                            x = e.x + perpX * sp * 1.4f,
                                            y = e.y + 1.45f * e.scale,
                                            z = e.z + perpZ * sp * 1.4f,
                                            vx = (sx / nLen) * 15f,
                                            vy = (baseVy / nLen) * 15f,
                                            vz = (sz / nLen) * 15f,
                                            life = 2.6f,
                                            damage = max(6, e.damage - (if (enraged) 1 else 3)),
                                            color = boltColor,
                                            fromPlayer = false,
                                            size = 0.36f
                                        )
                                    )
                                }
                                spawnBlockParticles(e.x, e.y + 1.4f * e.scale, e.z, 0xFF9D4EDD.toInt(), 8)
                                audio.playBossRoar()
                            } else if (e.kind == MobKind.VOID_TITAN) {
                                val enraged = e.hp * 2 <= e.maxHp
                                e.abilityTimer = if (enraged) 2.1f else 2.9f
                                val dyAim = (playerY + 1.0f) - (e.y + 1.55f * e.scale)
                                val totalLen = sqrt(dx * dx + dyAim * dyAim + dz * dz).coerceAtLeast(0.1f)
                                val baseVx = dx / totalLen
                                val baseVy = dyAim / totalLen
                                val baseVz = dz / totalLen
                                val perpX = -baseVz
                                val perpZ = baseVx
                                val spreads = if (enraged) floatArrayOf(-0.20f, -0.08f, 0f, 0.08f, 0.20f) else floatArrayOf(-0.16f, 0f, 0.16f)
                                for (idx in spreads.indices) {
                                    val sp = spreads[idx]
                                    val sx = baseVx + perpX * sp
                                    val sz = baseVz + perpZ * sp
                                    val nLen = sqrt(sx * sx + baseVy * baseVy + sz * sz).coerceAtLeast(0.1f)
                                    val boltColor = if (idx % 2 == 0) 0xFF00F5D4.toInt() else 0xFF9D4EDD.toInt()
                                    projectiles.add(
                                        ProjectileEntity(
                                            x = e.x + perpX * sp * 1.6f,
                                            y = e.y + 1.55f * e.scale,
                                            z = e.z + perpZ * sp * 1.6f,
                                            vx = (sx / nLen) * 16.5f,
                                            vy = (baseVy / nLen) * 16.5f,
                                            vz = (sz / nLen) * 16.5f,
                                            life = 2.8f,
                                            damage = max(7, e.damage - (if (enraged) 2 else 4)),
                                            color = boltColor,
                                            fromPlayer = false,
                                            size = 0.40f
                                        )
                                    )
                                }
                                if (dist <= 4.8f) {
                                    // Gravity Shockwave slam pushback
                                    val pushLen = dist.coerceAtLeast(0.4f)
                                    playerVx += (dx / pushLen) * 7.5f
                                    playerVy = max(playerVy, 6.2f)
                                    playerVz += (dz / pushLen) * 7.5f
                                }
                                if (enraged && enemies.count { it.kind == MobKind.VOIDLING } < 2 && enemies.size < 16) {
                                    enemies.add(
                                        EnemyEntity(
                                            x = e.x + perpX * 2.5f,
                                            y = e.y,
                                            z = e.z + perpZ * 2.5f,
                                            kind = MobKind.VOIDLING,
                                            name = "Voidling",
                                            hp = 46, maxHp = 46,
                                            damage = 8,
                                            abilityTimer = 2.5f,
                                            scale = 1.05f
                                        )
                                    )
                                }
                                spawnBlockParticles(e.x, e.y + 1.5f * e.scale, e.z, 0xFF00F5D4.toInt(), 10)
                                audio.playBossRoar()
                            } else if (e.kind == MobKind.VERITY_WARDEN && dist <= 20f) {
                                e.abilityTimer = 3.5f
                                val len = sqrt(dx * dx + dz * dz).coerceAtLeast(0.1f)
                                projectiles.add(
                                    ProjectileEntity(
                                        x = e.x, y = e.y + 1.5f * e.scale, z = e.z,
                                        vx = (dx / len) * 16f, vy = 0f, vz = (dz / len) * 16f,
                                        life = 2.0f, damage = 7, color = 0xFF00F5D4.toInt(), fromPlayer = false
                                    )
                                )
                                audio.playBossRoar()
                            } else if (e.kind == MobKind.VOIDLING && dist <= 18f) {
                                // Phase blink + Void Pulse orb
                                e.abilityTimer = 3.4f
                                if (dist > 6f) {
                                    val len = sqrt(dx * dx + dz * dz).coerceAtLeast(0.1f)
                                    e.x += (dx / len) * 2.2f
                                    e.z += (dz / len) * 2.2f
                                }
                                val len = sqrt(dx * dx + dz * dz).coerceAtLeast(0.1f)
                                projectiles.add(
                                    ProjectileEntity(
                                        x = e.x, y = e.y + 1.1f * e.scale, z = e.z,
                                        vx = (dx / len) * 14f, vy = 0.05f, vz = (dz / len) * 14f,
                                        life = 2.2f, damage = max(5, e.damage - 1), color = 0xFFE879F9.toInt(), fromPlayer = false
                                    )
                                )
                                spawnBlockParticles(e.x, e.y + 1.0f, e.z, 0xFF9D4EDD.toInt(), 5)
                            } else if (e.kind == MobKind.CRYSTHORN && dist <= 20f) {
                                // Twin Resonant Crystal Shard volley
                                e.abilityTimer = 3.6f
                                val len = sqrt(dx * dx + dz * dz).coerceAtLeast(0.1f)
                                val bx = dx / len
                                val bz = dz / len
                                val px = -bz
                                val pz = bx
                                for (sOff in floatArrayOf(-0.12f, 0.12f)) {
                                    projectiles.add(
                                        ProjectileEntity(
                                            x = e.x, y = e.y + 1.25f * e.scale, z = e.z,
                                            vx = (bx + px * sOff) * 13.5f, vy = 0f, vz = (bz + pz * sOff) * 13.5f,
                                            life = 2.3f, damage = max(5, e.damage - 2), color = 0xFFC084FC.toInt(), fromPlayer = false
                                        )
                                    )
                                }
                            } else if (
                                dist <= 20f && (
                                    e.isBoss ||
                                    e.kind == MobKind.LUMIFOX ||
                                    e.kind == MobKind.MAGMOX ||
                                    e.kind == MobKind.FLORABEAST ||
                                    e.kind == MobKind.BLAZE_SENTINEL ||
                                    e.kind == MobKind.SOLAR_SERAPH ||
                                    e.kind == MobKind.SULFUR_WRAITH ||
                                    e.kind == MobKind.GALE_SPARK ||
                                    e.kind == MobKind.CRYO_WRAITH ||
                                    e.kind == MobKind.FROST_SHADE ||
                                    e.kind == MobKind.TRIDENT_GUARD
                                )
                            ) {
                                e.abilityTimer = if (e.kind == MobKind.LUMIFOX) 3.1f else 4.0f
                                val len = sqrt(dx * dx + dz * dz).coerceAtLeast(0.1f)
                                projectiles.add(
                                    ProjectileEntity(
                                        x = e.x, y = e.y + 1.15f * e.scale, z = e.z,
                                        vx = (dx / len) * 12.5f,
                                        vy = if (e.kind == MobKind.MAGMOX) 0.8f else 0f,
                                        vz = (dz / len) * 12.5f,
                                        life = 2.5f, damage = max(4, e.damage - 2), color = e.accentColor, fromPlayer = false
                                    )
                                )
                            }
                        }
                    }
                }
            }

            if (e.kind == MobKind.WITHER_BOSS) {
                val groundBelow = world.findGroundHeightBelow(floor(e.x).toInt(), floor(e.y + 3f).toInt(), floor(e.z).toInt()) + 1f
                val hoverTarget = groundBelow + 2.4f + sin(dayTime * 140f + e.x) * 0.35f
                e.y += (hoverTarget - e.y) * (dt * 4.5f).coerceIn(0f, 1f)
                e.vy = 0f
            } else {
                val gy = world.findGroundHeightBelow(floor(e.x).toInt(), floor(e.y + 2.2f).toInt(), floor(e.z).toInt()) + 1f
                if (e.y <= gy) {
                    e.y += (gy - e.y) * (dt * 9f).coerceIn(0f, 1f)
                    if (e.vy < 0f) e.vy = 0f
                } else if (abs(e.vy) < 0.05f) {
                    e.y += (gy - e.y) * (dt * 6f).coerceIn(0f, 1f)
                }
            }
        }

        // Throwable Objects (Curved flight, rotation, bounce, settle & cartoon shatter + NPC reactions)
        val tIter = throwables.iterator()
        while (tIter.hasNext()) {
            val t = tIter.next()
            t.life -= dt
            if (t.life <= 0f) {
                tIter.remove()
                continue
            }
            if (!t.settled) {
                t.vy -= (16f * world.planet.gravity).coerceAtLeast(5.5f) * dt
                t.rotX += t.spinX * dt
                t.rotY += t.spinY * dt
                t.rotZ += t.spinZ * dt

                val nx = t.x + t.vx * dt
                if (isSolidBlockAt(nx, t.y, t.z)) {
                    t.vx = -t.vx * 0.52f
                    t.bouncesLeft--
                    audio.playMineHit()
                } else {
                    t.x = nx
                }

                val nz = t.z + t.vz * dt
                if (isSolidBlockAt(t.x, t.y, nz)) {
                    t.vz = -t.vz * 0.52f
                    t.bouncesLeft--
                    audio.playMineHit()
                } else {
                    t.z = nz
                }

                val ny = t.y + t.vy * dt
                if (isSolidBlockAt(t.x, ny, t.z)) {
                    if (t.vy < 0f) {
                        if (t.bouncesLeft > 0 && abs(t.vy) > 2.2f) {
                            t.bouncesLeft--
                            t.vy = abs(t.vy) * 0.46f
                            t.vx *= 0.68f
                            t.vz *= 0.68f
                            audio.playMineHit()
                            spawnBlockParticles(t.x, t.y + 0.08f, t.z, t.primaryColor, 3)
                            alertNearbyNpcs(
                                t.x, t.y, t.z,
                                radius = t.radius * 0.65f,
                                damage = 0,
                                knockScale = 2.5f,
                                reaction = NpcReactionState.SURPRISED,
                                duration = 1.4f
                            )
                        } else {
                            t.settled = true
                            t.vx = 0f; t.vy = 0f; t.vz = 0f
                            if (t.isBottle) {
                                t.rotX = 1.45f
                                t.rotZ = 0.3f
                            }
                            t.settleTimer = if (t.breaksOnSettle) 0.36f else 2.0f
                        }
                    } else {
                        t.vy = -t.vy * 0.4f
                    }
                } else {
                    t.y = ny
                }

                // Check direct hit with NPC in flight
                val hitNpc = enemies.firstOrNull { e ->
                    val dx = e.x - t.x
                    val dy = (e.y + 0.9f * e.scale) - t.y
                    val dz = e.z - t.z
                    dx * dx + dy * dy + dz * dz < (0.75f * e.scale + 0.38f) * (0.75f * e.scale + 0.38f)
                }
                if (hitNpc != null) {
                    val hLen = sqrt(t.vx * t.vx + t.vz * t.vz).coerceAtLeast(0.1f)
                    val kScale = if (t.itemId == "throw_smooth_stone") 9.5f else 7.2f
                    damageEnemy(
                        enemy = hitNpc,
                        dmg = t.damage,
                        knockVx = (t.vx / hLen) * kScale,
                        knockVy = 3.8f,
                        knockVz = (t.vz / hLen) * kScale,
                        reaction = NpcReactionState.STUNNED,
                        reactionDur = 2.4f,
                        cartoonStars = true
                    )
                    if (t.breaksOnSettle) {
                        shatterThrowable(t)
                        tIter.remove()
                    } else {
                        t.vx = -t.vx * 0.35f
                        t.vz = -t.vz * 0.35f
                        t.vy = 2.6f
                        t.bouncesLeft = min(t.bouncesLeft, 1)
                        audio.playCartoonBonk()
                    }
                }
            } else {
                t.settleTimer -= dt
                if (t.settleTimer <= 0f) {
                    if (t.breaksOnSettle) {
                        shatterThrowable(t)
                    } else {
                        spawnBlockParticles(t.x, t.y + 0.1f, t.z, t.primaryColor, 4)
                    }
                    tIter.remove()
                }
            }
        }

        // Projectiles (Blasters & Boss Bolts)
        val pIter = projectiles.iterator()
        while (pIter.hasNext()) {
            val p = pIter.next()
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.z += p.vz * dt
            p.life -= dt

            if (isSolidBlockAt(p.x, p.y, p.z)) {
                spawnBlockParticles(p.x, p.y, p.z, p.color, 6)
                pIter.remove()
                continue
            }

            if (p.fromPlayer) {
                val hitNpc = enemies.firstOrNull { e ->
                    val dx = e.x - p.x
                    val dy = (e.y + 0.9f * e.scale) - p.y
                    val dz = e.z - p.z
                    dx * dx + dy * dy + dz * dz < (0.85f * e.scale + p.size) * (0.85f * e.scale + p.size)
                }
                if (hitNpc != null) {
                    val spd = sqrt(p.vx * p.vx + p.vz * p.vz).coerceAtLeast(0.1f)
                    val kbForce = if (p.isGravityPulse) 11.5f else 6.8f
                    val kbUp = if (p.isGravityPulse) 6.2f else 2.5f
                    damageEnemy(
                        enemy = hitNpc,
                        dmg = p.damage,
                        knockVx = (p.vx / spd) * kbForce,
                        knockVy = kbUp,
                        knockVz = (p.vz / spd) * kbForce,
                        reaction = if (p.isGravityPulse) NpcReactionState.STUNNED else NpcReactionState.SURPRISED,
                        reactionDur = if (p.isGravityPulse) 2.5f else 1.2f,
                        cartoonStars = true
                    )
                    spawnBlockParticles(p.x, p.y, p.z, p.color, 8)
                    pIter.remove()
                    continue
                }
            } else {
                val dx = p.x - playerX
                val dz = p.z - playerZ
                val dy = p.y - (playerY + 1f)
                if (dx * dx + dy * dy + dz * dz < 1.2f) {
                    applyPlayerDamage(p.damage)
                    pIter.remove()
                    continue
                }
            }
            if (p.life <= 0f) pIter.remove()
        }

        // Particles
        val ptIter = particles.iterator()
        while (ptIter.hasNext()) {
            val pt = ptIter.next()
            pt.x += pt.vx * dt
            pt.y += pt.vy * dt
            pt.z += pt.vz * dt
            pt.vy -= 9f * dt
            pt.life -= dt
            if (pt.life <= 0f) ptIter.remove()
        }
    }

    private fun isSolidBlockAt(x: Float, y: Float, z: Float): Boolean {
        val by = floor(y).toInt()
        if (by <= 0) return true
        if (by >= PlanetWorld.CHUNK_HEIGHT) return false
        return world.getBlock(floor(x).toInt(), by, floor(z).toInt()).solid
    }

    private fun shatterThrowable(t: ThrowableEntity) {
        audio.playBottleBreak()
        spawnBlockParticles(t.x, t.y + 0.15f, t.z, t.primaryColor, 10)
        spawnBlockParticles(t.x, t.y + 0.25f, t.z, 0xFFF8FAFC.toInt(), 6)
        if (t.isOrb) {
            spawnBlockParticles(t.x, t.y + 0.35f, t.z, 0xFFFACC15.toInt(), 8)
        }
        val areaDmg = if (t.isOrb) max(6, t.damage - 2) else 3
        val areaReaction = if (t.isOrb) NpcReactionState.STUNNED else NpcReactionState.FLEEING
        val areaKnock = if (t.isOrb) 9.5f else 5.5f
        alertNearbyNpcs(t.x, t.y, t.z, t.radius, areaDmg, areaKnock, areaReaction, duration = 2.8f)
    }

    private fun alertNearbyNpcs(
        cx: Float,
        cy: Float,
        cz: Float,
        radius: Float,
        damage: Int,
        knockScale: Float,
        reaction: NpcReactionState,
        duration: Float
    ) {
        val r2 = radius * radius
        for (e in enemies.toList()) {
            val dx = e.x - cx
            val dz = e.z - cz
            val dy = e.y - cy
            val d2 = dx * dx + dy * dy * 0.4f + dz * dz
            if (d2 <= r2) {
                val len = sqrt(dx * dx + dz * dz).coerceAtLeast(0.15f)
                val kvx = (dx / len) * knockScale
                val kvz = (dz / len) * knockScale
                if (damage > 0) {
                    damageEnemy(e, damage, kvx, 3.0f, kvz, reaction, duration, cartoonStars = true)
                } else {
                    applyReactionAndKnockback(e, kvx, 2.0f, kvz, reaction, duration, cartoonStars = false)
                }
            }
        }
    }

    private fun checkAncientCityExploration(dt: Float) {
        if (world.planet.id != "earth") {
            ancientCitySculkAccum = 0f
            return
        }
        val px = floor(playerX).toInt()
        val py = floor(playerY).toInt()
        val pz = floor(playerZ).toInt()
        if (!world.isInsideAncientCity(px, py, pz)) {
            ancientCitySculkAccum = 0f
            return
        }
        if (ancientCityWardenCooldown > 0f || enemies.any { it.kind == MobKind.VERITY_WARDEN }) return

        val nearShriekerOrSensor = isNearBlock(BlockType.SCULK_SHRIEKER, 6) || isNearBlock(BlockType.SCULK_SENSOR, 5)
        if (!nearShriekerOrSensor) return
        val moving = abs(moveInputX) > 0.1f || abs(moveInputY) > 0.1f || jumpPressed || sprintMode
        val rate = when {
            sprintMode -> 1.8f
            sneakMode -> 0.2f
            moving -> 1.0f
            else -> 0.35f
        }
        ancientCitySculkAccum += dt * rate
        if (ancientCitySculkAccum >= 1.5f) {
            ancientCitySculkAccum = 0f
            triggerAncientCityWardenSpawn(brokeSculk = false)
        }
    }

    private fun triggerAncientCityWardenSpawn(brokeSculk: Boolean): Boolean {
        if (world.planet.id != "earth") return false
        val px = floor(playerX).toInt()
        val py = floor(playerY).toInt()
        val pz = floor(playerZ).toInt()
        if (!world.isInsideAncientCity(px, py, pz)) return false
        if (ancientCityWardenCooldown > 0f && !brokeSculk) return false
        if (enemies.any { it.kind == MobKind.VERITY_WARDEN }) return false

        val spawnOffsetX = if (px > world.ancientCityCenterX) -5 else 5
        val spawnX = (px + spawnOffsetX).coerceIn(
            world.ancientCityCenterX - PlanetWorld.ANCIENT_CITY_RADIUS + 2,
            world.ancientCityCenterX + PlanetWorld.ANCIENT_CITY_RADIUS - 2
        )
        val spawnZ = pz.coerceIn(
            world.ancientCityCenterZ - PlanetWorld.ANCIENT_CITY_RADIUS + 2,
            world.ancientCityCenterZ + PlanetWorld.ANCIENT_CITY_RADIUS - 2
        )
        val groundY = world.findGroundHeightBelow(spawnX, PlanetWorld.ANCIENT_CITY_FLOOR_Y + 4, spawnZ)
        val sy = (groundY + 1).coerceIn(PlanetWorld.ANCIENT_CITY_FLOOR_Y + 1, PlanetWorld.ANCIENT_CITY_ROOF_Y - 3).toFloat()

        enemies.add(
            EnemyEntity(
                x = spawnX + 0.5f,
                y = sy,
                z = spawnZ + 0.5f,
                kind = MobKind.VERITY_WARDEN,
                name = "Verity Warden",
                hp = 260,
                maxHp = 260,
                damage = 9,
                isBoss = true,
                bossTitle = "Terror of the Deep Dark",
                abilityName = "Sonic Boom",
                abilityTimer = 2.5f,
                primaryColor = 0xFF0A2E36.toInt(),
                accentColor = 0xFF00F5D4.toInt(),
                scale = 2.4f
            )
        )
        spawnBlockParticles(spawnX + 0.5f, sy + 0.5f, spawnZ + 0.5f, 0xFF00F5D4.toInt(), 14)
        audio.playBossRoar()
        audio.setEnvironment(world.planet.orderIndex, true)
        bossAbilityBanner = "Sculk Shrieker echoes — Verity Warden awakens!"
        bossBannerTimer = 3.5f
        ancientCityWardenCooldown = 25f
        return true
    }
}
