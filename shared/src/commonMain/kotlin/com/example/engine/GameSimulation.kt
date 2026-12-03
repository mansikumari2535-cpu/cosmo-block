package com.example.engine

import com.example.PlatformSyncLock
import com.example.audio.CosmoAudioSink
import com.example.data.BlockType
import com.example.data.CommanderProfile
import com.example.data.EnderPokemonPokedex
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
    BLAZE_SENTINEL("Blaze Sentinel", true, 32, 7, 13, 13, 0xFFFF9100.toInt(), 0xFFFFEA00.toInt()),
    MAGMA_BRUTE("Magma Brute", true, 40, 8, 14, 14, 0xFF5A160C.toInt(), 0xFFFF5E00.toInt()),

    // End Villains & Pokemon
    ENDER_POKEMON("Ender Pokémon", true, 120, 8, 7, 7, 0xFF9D4EDD.toInt(), 0xFF00F5D4.toInt()),
    SHULK_STALKER("Shulk Stalker", true, 34, 7, 7, 5, 0xFF7B2CBF.toInt(), 0xFFE0AAFF.toInt()),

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
    val pokemonDexNumber: Int = 0,
    val primaryColor: Int = kind.defaultPrimaryColor,
    val accentColor: Int = kind.defaultAccentColor,
    val scale: Float = 1.0f,
    var hitFlashTimer: Float = 0f,
    val hostile: Boolean = kind.hostile,
    var attackCooldown: Float = 0f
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
    val fromPlayer: Boolean = false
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
    val playerZ: Int = 0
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
    fun onPokemonDefeated(dexNumber: Int) {}
}

class GameSimulation(
    @Volatile var world: PlanetWorld,
    val audio: CosmoAudioSink,
    val callbacks: SimulationCallbacks,
    initialProfile: CommanderProfile? = null
) {
    private val simLock = PlatformSyncLock()

    companion object {
        fun enemiesForPlanet(planetId: String): List<MobKind> = when (planetId) {
            "nether" -> listOf(MobKind.WITHER_IMP, MobKind.BLAZE_SENTINEL, MobKind.MAGMA_BRUTE)
            "end" -> listOf(MobKind.ENDER_POKEMON, MobKind.SHULK_STALKER)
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
                MobKind.PIG, MobKind.COW, MobKind.SHEEP, MobKind.CHICKEN, MobKind.VERITY_WARDEN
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
    var thirdPersonCamera: Boolean = false

    var isMiningHeld: Boolean = false
    var miningProgress: Float = 0f
    var swingAnim: Float = 0f
    var walkAnim: Float = 0f

    var dayTime: Float = 0.25f
    val dayTimeNormalized: Float get() = dayTime

    var gameMode: GameMode = if (profile.gameMode == GameMode.CREATIVE.name) GameMode.CREATIVE else GameMode.SURVIVAL
    var maxHealth: Int = profile.effectiveMaxHealth().toInt().coerceIn(20, 40)
    var health: Int = profile.health.toInt().coerceIn(1, maxHealth)
    var hunger: Int = profile.hunger.toInt().coerceIn(0, 20)
    var maxOxygen: Int = profile.effectiveMaxOxygen()
    var oxygen: Int = maxOxygen
    var armorPoints: Int = profile.totalArmorPoints()
    var suitTier: Int = GameCatalog.getItem(profile.equippedSuitId)?.suitTier ?: 1
    var suitColor: Int = GameCatalog.getItem(profile.equippedSuitId)?.colorArgb ?: 0xFF38BDF8.toInt()
    var moveSpeedBonusMultiplier: Float = 1.0f + profile.upgradeLevelOf(UpgradeTrack.SUIT) * 0.08f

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
    val particles = mutableListOf<ParticleEntity>()

    fun snapshotEnemies(): List<EnemyEntity> = withPlatformLock(simLock) { enemies.map { it.copy() } }
    fun snapshotTnts(): List<PrimedTntEntity> = withPlatformLock(simLock) { primedTnts.map { it.copy() } }
    fun snapshotProjectiles(): List<ProjectileEntity> = withPlatformLock(simLock) { projectiles.map { it.copy() } }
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
        val roster = enemiesForPlanet(world.planet.id).filter { it != MobKind.VERITY_WARDEN }
        if (roster.isEmpty()) return

        for (i in 0 until 6) {
            val kind = roster[i % roster.size]
            val angle = i * (PI.toFloat() * 2f / 6f) + 0.35f
            val dist = 12f + (i % 3) * 4f
            val mx = cos(angle) * dist
            val mz = sin(angle) * dist
            val my = world.findSurfaceHeight(floor(mx).toInt(), floor(mz).toInt()) + 1f
            if (kind == MobKind.ENDER_POKEMON) {
                val dex = 1 + ((world.seed.toInt().let { abs(it) } + i * 137) % EnderPokemonPokedex.allPokemon.size)
                val sp = EnderPokemonPokedex.getByDex(dex)
                enemies.add(
                    EnemyEntity(
                        x = mx, y = my, z = mz,
                        kind = MobKind.ENDER_POKEMON,
                        name = "${sp.name} #${sp.dexNumber}",
                        hp = 90, maxHp = 90,
                        damage = world.planet.enemyDamage,
                        pokemonDexNumber = sp.dexNumber,
                        primaryColor = sp.primaryColor,
                        accentColor = sp.accentColor,
                        scale = 1.25f
                    )
                )
            } else {
                val hp = max(kind.defaultHp, world.planet.enemyHp)
                enemies.add(
                    EnemyEntity(
                        x = mx, y = my, z = mz,
                        kind = kind,
                        name = kind.displayName,
                        hp = hp, maxHp = hp,
                        damage = if (kind.hostile) world.planet.enemyDamage else 0
                    )
                )
            }
        }
    }

    fun switchWorld(newWorld: PlanetWorld) = withPlatformLock(simLock) {
        world = newWorld
        primedTnts.clear()
        projectiles.clear()
        particles.clear()
        bossAbilityBanner = null
        currentHit = null
        lastMinedCoord = null
        miningProgress = 0f
        respawnOnStarterPad()
        spawnInitialMobs()
        audio.setEnvironment(world.planet.orderIndex, false)
    }

    fun addLookDelta(dx: Float, dy: Float) {
        yaw += dx * 0.0045f
        pitch = (pitch + dy * 0.0045f).coerceIn(-1.45f, 1.45f)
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
                val captain = EnderPokemonPokedex.getByDex(384) // Rayquaza / Ender Pokemon Team leader
                enemies.add(
                    EnemyEntity(
                        x = fx, y = fy, z = fz,
                        kind = MobKind.ENDER_POKEMON,
                        name = "${boss.name} (${captain.name})",
                        hp = boss.maxHp, maxHp = boss.maxHp,
                        damage = boss.attackDamage,
                        isBoss = true,
                        bossTitle = boss.title,
                        abilityName = boss.abilityName,
                        pokemonDexNumber = captain.dexNumber,
                        primaryColor = boss.primaryColor,
                        accentColor = boss.accentColor,
                        scale = boss.scale
                    )
                )
                // Deploy 2 Ender Pokemon teammates automatically
                val teammateDexes = listOf(150, 493) // Mewtwo, Arceus
                teammateDexes.forEachIndexed { idx, dex ->
                    val sp = EnderPokemonPokedex.getByDex(dex)
                    enemies.add(
                        EnemyEntity(
                            x = fx + (if (idx == 0) -3.5f else 3.5f),
                            y = fy,
                            z = fz - 1.5f,
                            kind = MobKind.ENDER_POKEMON,
                            name = "${sp.name} #${sp.dexNumber}",
                            hp = 120, maxHp = 120,
                            damage = boss.attackDamage - 2,
                            pokemonDexNumber = dex,
                            primaryColor = sp.primaryColor,
                            accentColor = sp.accentColor,
                            scale = 1.5f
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
        val fy = world.findSurfaceHeight(floor(fx).toInt(), floor(fz).toInt()) + 1f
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

    fun summonEnderPokemonMember(dexNumber: Int) = withPlatformLock(simLock) {
        val sp = EnderPokemonPokedex.getByDex(dexNumber)
        val fx = playerX + sin(yaw) * 5.5f
        val fz = playerZ - cos(yaw) * 5.5f
        val fy = world.findSurfaceHeight(floor(fx).toInt(), floor(fz).toInt()) + 1f
        enemies.add(
            EnemyEntity(
                x = fx, y = fy, z = fz,
                kind = MobKind.ENDER_POKEMON,
                name = "${sp.name} #${sp.dexNumber}",
                hp = 140, maxHp = 140,
                damage = 8,
                pokemonDexNumber = sp.dexNumber,
                primaryColor = sp.primaryColor,
                accentColor = sp.accentColor,
                scale = 1.6f
            )
        )
        audio.playBossRoar()
        bossAbilityBanner = "Summoned #${sp.dexNumber} ${sp.name}!"
        bossBannerTimer = 3.0f
    }

    fun triggerViewportTap() = withPlatformLock(simLock) {
        val hitEnemy = findTargetedEnemy(4.5f)
        if (hitEnemy != null) {
            triggerPrimaryAction()
            return@withPlatformLock
        }
        val hit = currentHit ?: raycastBlock(5.5f)
        if (hit != null) {
            val block = world.getBlock(hit.x, hit.y, hit.z)
            if (tryInteractBlock(hit.x, hit.y, hit.z, block)) return@withPlatformLock
        }
        triggerPrimaryAction()
    }

    fun triggerPrimaryAction() = withPlatformLock(simLock) {
        swingAnim = 1.0f
        if (attackCooldownTimer <= 0f) {
            val targetEnemy = findTargetedEnemy(4.5f)
            if (targetEnemy != null) {
                damageEnemy(targetEnemy, attackDamage)
                attackCooldownTimer = 0.35f * attackCooldownMultiplier.coerceAtLeast(0.4f)
                audio.playAttack()
                return@withPlatformLock
            }
        }
        val hit = raycastBlock(5.5f)
        if (hit != null) {
            val block = world.getBlock(hit.x, hit.y, hit.z)
            if (gameMode == GameMode.CREATIVE || block.hardness <= 0.4f) {
                breakBlockAt(hit.x, hit.y, hit.z, block)
            } else {
                miningProgress = (miningProgress + 0.35f * miningPower).coerceAtMost(1f)
                audio.playMineHit()
                if (miningProgress >= 1f) {
                    breakBlockAt(hit.x, hit.y, hit.z, block)
                }
            }
        }
    }

    fun triggerPlaceOrInteract() = withPlatformLock(simLock) {
        swingAnim = 0.7f
        if (heldItemCategory == ItemCategory.FOOD && gameMode != GameMode.CREATIVE && hunger < 20) {
            callbacks.onEatHeldItem()
            return@withPlatformLock
        }
        val hit = currentHit ?: raycastBlock(5.5f) ?: return@withPlatformLock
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
        var dropId = block.dropItemId
        callbacks.onBlockMined(block, dropId)
        if (dropId != null && fortuneBonusChance > 0f && rng.nextFloat() < fortuneBonusChance) {
            callbacks.onBlockMined(block, dropId)
        }
        if (isRedstoneRelated(block)) evaluateRedstoneNow()
    }

    private fun damageEnemy(enemy: EnemyEntity, dmg: Int) {
        enemy.hp -= dmg
        enemy.hitFlashTimer = 0.25f
        spawnBlockParticles(enemy.x, enemy.y + 1f, enemy.z, enemy.accentColor, 6)
        if (enemy.hp <= 0) {
            enemies.remove(enemy)
            val xp = when {
                enemy.isBoss -> world.planet.boss.rewardXp
                enemy.kind == MobKind.VERITY_WARDEN -> 350L
                enemy.kind == MobKind.ENDER_POKEMON -> 120L
                else -> 25L
            }
            val loot = when {
                enemy.isBoss -> world.planet.boss.rewardItems
                enemy.kind == MobKind.CREEPER -> mapOf("GUNPOWDER" to 2)
                enemy.kind == MobKind.COW || enemy.kind == MobKind.PIG -> mapOf("LEATHER" to 1, "COOKED_BEEF" to 1)
                enemy.kind == MobKind.SPIDER -> mapOf("STRING" to 2)
                enemy.kind == MobKind.BLAZE_SENTINEL || enemy.kind == MobKind.WITHER_IMP -> mapOf("BLAZE_POWDER" to 1)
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
                enemy.kind == MobKind.ENDER_POKEMON -> mapOf("ENDER_PEARL" to 2, "DIAMOND" to 2)
                else -> mapOf("IRON_INGOT" to 1)
            }
            callbacks.onEnemyDefeated(enemy.isBoss, xp, loot)
            if (enemy.kind == MobKind.VERITY_WARDEN) {
                callbacks.onVerityWardenDefeated()
            }
            if (enemy.kind == MobKind.ENDER_POKEMON && enemy.pokemonDexNumber > 0) {
                callbacks.onPokemonDefeated(enemy.pokemonDexNumber)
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
        if (bossBannerTimer > 0f) {
            bossBannerTimer -= dt
            if (bossBannerTimer <= 0f) bossAbilityBanner = null
        }
        if (swingAnim > 0f) swingAnim = (swingAnim - dt * 4.5f).coerceAtLeast(0f)

        dayTime = (dayTime + dt * 0.003f) % 1.0f

        updatePlayerMovement(dt)
        world.ensureChunksAround(playerX, playerZ, 2)

        // Raycast & sustained mining
        val hit = raycastBlock(5.5f)
        currentHit = hit
        val targetBlock = if (hit != null) world.getBlock(hit.x, hit.y, hit.z) else BlockType.AIR
        if (isMiningHeld && hit != null && targetBlock != BlockType.AIR && targetBlock != BlockType.WATER) {
            val coord = Triple(hit.x, hit.y, hit.z)
            if (lastMinedCoord != coord) {
                miningProgress = 0f
                lastMinedCoord = coord
            }
            val speed = miningPower / targetBlock.hardness.coerceAtLeast(0.25f)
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
                oxygenAccum += dt
                if (oxygenAccum >= 0.45f) {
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
                hazardAccum += dt
                if (hazardAccum >= 3.0f) {
                    hazardAccum = 0f
                    applyPlayerDamage(1)
                }
            }
        } else {
            oxygen = maxOxygen
        }

        updateEntities(dt)

        val activeBoss = enemies.firstOrNull { it.isBoss }
        val biome = world.getBiomeAt(floor(playerX).toInt(), floor(playerZ).toInt())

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
            playerZ = floor(playerZ).toInt()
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
        val baseSpeed = if (sprintMode) 6.8f else if (sneakMode) 2.5f else 4.8f
        val speed = baseSpeed * moveSpeedBonusMultiplier * (if (flyMode) 1.55f else 1f)
        val fwdX = sin(yaw)
        val fwdZ = -cos(yaw)
        val rightX = cos(yaw)
        val rightZ = sin(yaw)

        playerVx = (rightX * moveInputX + fwdX * moveInputY) * speed
        playerVz = (rightZ * moveInputX + fwdZ * moveInputY) * speed

        if (abs(playerVx) > 0.05f || abs(playerVz) > 0.05f) {
            walkAnim = (walkAnim + dt * 9f) % (2f * PI.toFloat())
        }

        if (flyMode) {
            playerVy = when {
                jumpPressed -> 6.5f
                flyDownPressed -> -6.5f
                else -> 0f
            }
            playerX += playerVx * dt
            playerY = (playerY + playerVy * dt).coerceIn(2f, 120f)
            playerZ += playerVz * dt
            return
        }

        val gravity = 20f * world.planet.gravity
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
                playerVy = 8.4f
            } else {
                playerVy = 0f
            }
        }
        if (jumpPressed && isOnGround()) {
            playerVy = 8.4f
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
        val reduction = (armorPoints / 40f).coerceIn(0f, 0.72f)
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

        // Enemies & Special Abilities
        for (e in enemies.toList()) {
            if (e.hitFlashTimer > 0f) e.hitFlashTimer = (e.hitFlashTimer - dt).coerceAtLeast(0f)
            if (e.attackCooldown > 0f) e.attackCooldown = (e.attackCooldown - dt).coerceAtLeast(0f)

            val dx = playerX - e.x
            val dz = playerZ - e.z
            val dist = sqrt(dx * dx + dz * dz)

            if (e.hostile && dist in 0.5f..28f) {
                e.yaw = atan2(dx, -dz)
                if (dist > 1.8f) {
                    val spd = if (e.isBoss) 2.5f else 2.0f
                    e.x += (dx / dist) * spd * dt
                    e.z += (dz / dist) * spd * dt
                    e.walkCycle = (e.walkCycle + dt * 6f) % (2f * PI.toFloat())
                }
                val gy = world.findSurfaceHeight(floor(e.x).toInt(), floor(e.z).toInt()) + 1f
                e.y += (gy - e.y) * (dt * 6f).coerceIn(0f, 1f)

                if (dist < 2.1f && e.attackCooldown <= 0f) {
                    e.attackCooldown = 1.25f
                    applyPlayerDamage(e.damage)
                }

                // Special Ranged Abilities (Verity Warden Sonic Boom / Boss blasts)
                e.abilityTimer -= dt
                if (e.abilityTimer <= 0f && dist <= 20f) {
                    if (e.kind == MobKind.VERITY_WARDEN) {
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
                    } else if (
                        e.isBoss ||
                        e.kind == MobKind.BLAZE_SENTINEL ||
                        e.kind == MobKind.SOLAR_SERAPH ||
                        e.kind == MobKind.ENDER_POKEMON ||
                        e.kind == MobKind.SULFUR_WRAITH ||
                        e.kind == MobKind.GALE_SPARK ||
                        e.kind == MobKind.CRYO_WRAITH ||
                        e.kind == MobKind.FROST_SHADE ||
                        e.kind == MobKind.TRIDENT_GUARD
                    ) {
                        e.abilityTimer = 4.2f
                        val len = sqrt(dx * dx + dz * dz).coerceAtLeast(0.1f)
                        projectiles.add(
                            ProjectileEntity(
                                x = e.x, y = e.y + 1.2f * e.scale, z = e.z,
                                vx = (dx / len) * 12f, vy = 0f, vz = (dz / len) * 12f,
                                life = 2.5f, damage = max(4, e.damage - 2), color = e.accentColor, fromPlayer = false
                            )
                        )
                    }
                }
            }
        }

        // Projectiles
        val pIter = projectiles.iterator()
        while (pIter.hasNext()) {
            val p = pIter.next()
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.z += p.vz * dt
            p.life -= dt
            if (!p.fromPlayer) {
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
}
