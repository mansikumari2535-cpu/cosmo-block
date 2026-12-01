package com.example.engine

import com.example.audio.CosmoAudioEngine
import com.example.data.BlockType
import com.example.data.EnderPokemonPokedex
import com.example.data.GameCatalog
import com.example.data.GameMode
import com.example.data.ItemCategory
import com.example.data.ToolType
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

enum class MobKind {
    // Overworld classic Minecraft mobs
    PIG,
    COW,
    SHEEP,
    CHICKEN,
    ZOMBIE,
    SKELETON,
    CREEPER,
    SPIDER,
    ENDERMAN,
    VERITY_WARDEN,

    // The Nether villains
    BLAZE_SENTINEL,
    NETHER_BRUTE,

    // The End villains
    ENDER_POKEMON,
    VOID_SHULKER,
    ENDER_REAVER,

    // Moon villains
    LUNAR_DRONE,
    SELENITE_GOLEM,

    // Mars villains
    MARTIAN_RAIDER,
    DUST_SCORCHER,

    // The Sun villains
    SOLAR_SERAPH,
    FLARE_TITAN,

    BOSS
}

data class EnemyEntity(
    val id: Int,
    val kind: MobKind,
    val isHostile: Boolean,
    var x: Float,
    var y: Float,
    var z: Float,
    var yaw: Float,
    var hp: Int,
    val maxHp: Int,
    val damage: Int,
    var color: Int,
    val isBoss: Boolean = false,
    var name: String,
    var hitFlash: Float = 0f,
    var attackCooldown: Float = 0f,
    var abilityTimer: Float = 4f,
    var fuseTimer: Float = 0f,
    var fleeTimer: Float = 0f,
    var wanderTimer: Float = 0f,
    var wanderYaw: Float = 0f,
    var walkPhase: Float = 0f,
    var pokemonDexNumber: Int = 0,
    var bossPhase: Int = 0
)

data class ProjectileEntity(
    var x: Float,
    var y: Float,
    var z: Float,
    val vx: Float,
    val vy: Float,
    val vz: Float,
    val damage: Int,
    val color: Int,
    var life: Float = 3.5f,
    val isFriendly: Boolean = false
)

data class PrimedTntEntity(
    val x: Int,
    val y: Int,
    val z: Int,
    var fuse: Float = 1.8f
)

data class ParticleEntity(
    var x: Float,
    var y: Float,
    var z: Float,
    var vx: Float,
    var vy: Float,
    var vz: Float,
    val color: Int,
    val size: Float,
    var life: Float,
    val maxLife: Float,
    val gravityScale: Float = 1f
)

data class HudSnapshot(
    val health: Int,
    val maxHealth: Int,
    val hunger: Int,
    val oxygen: Int = 20,
    val maxOxygen: Int = 20,
    val armorPoints: Int,
    val isSubmerged: Boolean = false,
    val oxygenDraining: Boolean = false,
    val activeBossName: String?,
    val activeBossTitle: String?,
    val activeBossHp: Int,
    val activeBossMaxHp: Int,
    val bossAbilityBanner: String?,
    val targetBlockName: String?,
    val miningProgress: Float,
    val nearLaunchpad: Boolean,
    val nearChest: Boolean,
    val hazardActive: Boolean,
    val dayTimeNormalized: Float,
    val dayPhaseLabel: String = "Day",
    val isNight: Boolean = false,
    val biomeName: String,
    val playerX: Int,
    val playerY: Int,
    val playerZ: Int
)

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
    var world: PlanetWorld,
    private val audio: CosmoAudioEngine,
    private val callbacks: SimulationCallbacks
) {
    @Volatile var playerX: Float = world.spawnX
    @Volatile var playerY: Float = world.spawnY
    @Volatile var playerZ: Float = world.spawnZ
    @Volatile var velX: Float = 0f
    @Volatile var velY: Float = 0f
    @Volatile var velZ: Float = 0f
    @Volatile var yaw: Float = 0f
    @Volatile var pitch: Float = -0.18f
    @Volatile var onGround: Boolean = false
    @Volatile var walkAnim: Float = 0f
    @Volatile var swingAnim: Float = 0f

    // Input controls from Compose HUD
    @Volatile var moveInputX: Float = 0f
    @Volatile var moveInputY: Float = 0f
    @Volatile var jumpPressed: Boolean = false
    @Volatile var flyDownPressed: Boolean = false
    @Volatile var sprintMode: Boolean = false
    @Volatile var sneakMode: Boolean = false
    @Volatile var flyMode: Boolean = false
    @Volatile var isMiningHeld: Boolean = false
    @Volatile var thirdPersonCamera: Boolean = false

    // Progression & stats
    @Volatile var gameMode: GameMode = GameMode.SURVIVAL
    @Volatile var health: Int = 20
    @Volatile var maxHealth: Int = 20
    @Volatile var hunger: Int = 20
    @Volatile var oxygen: Int = 20
    @Volatile var maxOxygen: Int = 20
    @Volatile var armorPoints: Int = 0
    @Volatile var suitTier: Int = 0
    @Volatile var suitColor: Int = 0xFF38BDF8.toInt()
    @Volatile var equippedToolType: ToolType = ToolType.PICKAXE
    @Volatile var equippedToolTier: Int = 0
    @Volatile var miningPower: Float = 2.0f
    @Volatile var attackDamage: Int = 4
    @Volatile var attackCooldownMultiplier: Float = 1.0f
    @Volatile var moveSpeedBonusMultiplier: Float = 1.0f
    @Volatile var fortuneBonusChance: Float = 0.0f
    @Volatile var heldItemId: String = "tool_wood_pick"
    @Volatile var heldItemCategory: ItemCategory = ItemCategory.TOOL
    @Volatile var heldItemColor: Int = 0xFFA2824E.toInt()
    @Volatile var selectedBlock: BlockType? = null

    @Volatile var currentHit: RaycastHit? = null
    private var miningTargetKey: String = ""
    @Volatile var miningProgress: Float = 0f
    private var mineSoundTimer: Float = 0f
    private var hazardTimer: Float = 0f
    private var attackCooldown: Float = 0f
    private var ambientParticleTimer: Float = 0f
    private var mobSpawnTimer: Float = 0f
    private var dispenserFireTimer: Float = 0f
    private var hungerDrainAccum: Float = 0f
    private var oxygenDrainAccum: Float = 0f
    private var oxygenRegenAccum: Float = 0f
    private var drowningTimer: Float = 0f
    private var regenTimer: Float = 0f
    private var fallHighestY: Float = world.spawnY
    private var wasAirborne: Boolean = false
    private var lastChunkX: Int = Int.MIN_VALUE
    private var lastChunkZ: Int = Int.MIN_VALUE
    @Volatile var dayTime: Float = 0.22f // 0..0.5 day, 0.5..1.0 night
    @Volatile var bossBanner: String? = null
    private var bossBannerTimer: Float = 0f

    val enemies = mutableListOf<EnemyEntity>()
    val projectiles = mutableListOf<ProjectileEntity>()
    val primedTnts = mutableListOf<PrimedTntEntity>()
    val particles = mutableListOf<ParticleEntity>()
    private var nextEntityId = 1

    private val lock = Any()

    init {
        spawnInitialMobs()
    }

    fun switchWorld(newWorld: PlanetWorld) {
        synchronized(lock) {
            world = newWorld
            playerX = newWorld.spawnX
            playerY = newWorld.spawnY
            playerZ = newWorld.spawnZ
            velX = 0f
            velY = 0f
            velZ = 0f
            fallHighestY = newWorld.spawnY
            wasAirborne = false
            lastChunkX = Int.MIN_VALUE
            lastChunkZ = Int.MIN_VALUE
            enemies.clear()
            projectiles.clear()
            primedTnts.clear()
            particles.clear()
            bossBanner = null
            miningProgress = 0f
            oxygen = maxOxygen
            oxygenDrainAccum = 0f
            oxygenRegenAccum = 0f
            drowningTimer = 0f
            dayTime = if (newWorld.planet.hasDayNight) 0.18f else 0.25f
            spawnInitialMobs()
            audio.setEnvironment(newWorld.planet.order, false)
        }
    }

    fun addLookDelta(dx: Float, dy: Float) {
        yaw += dx * 0.0045f
        pitch = (pitch - dy * 0.0040f).coerceIn(-1.44f, 1.44f)
    }

    companion object {
        fun enemiesForPlanet(planetId: String): List<MobKind> = when (planetId) {
            "earth" -> listOf(MobKind.ZOMBIE, MobKind.SKELETON, MobKind.CREEPER, MobKind.SPIDER, MobKind.ENDERMAN, MobKind.VERITY_WARDEN)
            "nether" -> listOf(MobKind.BLAZE_SENTINEL, MobKind.NETHER_BRUTE)
            "end" -> listOf(MobKind.ENDER_POKEMON, MobKind.VOID_SHULKER, MobKind.ENDER_REAVER)
            "moon" -> listOf(MobKind.LUNAR_DRONE, MobKind.SELENITE_GOLEM)
            "mars" -> listOf(MobKind.MARTIAN_RAIDER, MobKind.DUST_SCORCHER)
            "sun" -> listOf(MobKind.SOLAR_SERAPH, MobKind.FLARE_TITAN)
            else -> listOf(MobKind.LUNAR_DRONE, MobKind.SELENITE_GOLEM)
        }
    }

    private fun spawnInitialMobs() {
        val pid = world.planet.id
        if (pid == "earth") {
            val passives = listOf(MobKind.PIG, MobKind.COW, MobKind.SHEEP, MobKind.CHICKEN)
            val offsets = listOf(9f to 7f, -11f to 8f, 10f to -12f, -9f to -10f)
            passives.forEachIndexed { idx, kind ->
                val (ox, oz) = offsets[idx]
                spawnMob(kind, playerX + ox, playerZ + oz)
            }
            spawnMob(MobKind.ZOMBIE, playerX + 18f, playerZ + 16f)
            spawnMob(MobKind.CREEPER, playerX - 18f, playerZ + 14f)
            spawnMob(MobKind.VERITY_WARDEN, playerX - 20f, playerZ - 20f)
        } else if (pid == "end") {
            spawnMob(MobKind.ENDER_POKEMON, playerX + 12f, playerZ + 10f, pokemonDexOverride = 384)
            spawnMob(MobKind.ENDER_POKEMON, playerX - 12f, playerZ + 11f, pokemonDexOverride = 25)
            spawnMob(MobKind.VOID_SHULKER, playerX + 13f, playerZ - 14f)
            spawnMob(MobKind.ENDER_REAVER, playerX - 14f, playerZ - 13f)
        } else {
            val planetVillains = enemiesForPlanet(pid)
            val offsets = listOf(13f to 11f, -14f to 12f, 12f to -15f, -13f to -14f)
            offsets.forEachIndexed { idx, (ox, oz) ->
                val kind = planetVillains[idx % planetVillains.size]
                spawnMob(kind, playerX + ox, playerZ + oz)
            }
        }
    }

    private fun spawnMob(kind: MobKind, wx: Float, wz: Float, pokemonDexOverride: Int = 0): EnemyEntity {
        val wy = (world.findColumnTop(floor(wx).toInt(), floor(wz).toInt()) + 1).toFloat()
        val planet = world.planet
        var dexNum = 0
        val (name, hp, dmg, color, hostile) = when (kind) {
            MobKind.PIG -> MobSpec("Pig", 10, 0, 0xFFF49BB0.toInt(), false)
            MobKind.COW -> MobSpec("Cow", 12, 0, 0xFF5D3A24.toInt(), false)
            MobKind.SHEEP -> MobSpec("Sheep", 8, 0, 0xFFF2F2F2.toInt(), false)
            MobKind.CHICKEN -> MobSpec("Chicken", 4, 0, 0xFFFFFFFF.toInt(), false)
            MobKind.ZOMBIE -> MobSpec("Zombie", 20, 3, 0xFF4F8A3A.toInt(), true)
            MobKind.SKELETON -> MobSpec("Skeleton", 20, 4, 0xFFE5E5E5.toInt(), true)
            MobKind.CREEPER -> MobSpec("Creeper", 20, 8, 0xFF3FB834.toInt(), true)
            MobKind.SPIDER -> MobSpec("Spider", 16, 3, 0xFF2D2528.toInt(), true)
            MobKind.ENDERMAN -> MobSpec("Enderman", 40, 6, 0xFF141418.toInt(), true)
            MobKind.VERITY_WARDEN -> MobSpec("Verity Warden", 110, 9, 0xFF0E3A46.toInt(), true)
            MobKind.BLAZE_SENTINEL -> MobSpec("Blaze Sentinel", 26, 5, 0xFFFFB703.toInt(), true)
            MobKind.NETHER_BRUTE -> MobSpec("Piglin Brute", 34, 7, 0xFF9E4B40.toInt(), true)
            MobKind.ENDER_POKEMON -> {
                val sp = if (pokemonDexOverride in 1..1025) EnderPokemonPokedex.getByDex(pokemonDexOverride)
                else EnderPokemonPokedex.randomEnderMember()
                dexNum = sp.dexNumber
                MobSpec("${sp.enderTitle} ${sp.formattedDex}", 42, 7, sp.primaryColor, true)
            }
            MobKind.VOID_SHULKER -> MobSpec("Void Shulker", 32, 5, 0xFF8C4994.toInt(), true)
            MobKind.ENDER_REAVER -> MobSpec("Void Phantom", 36, 7, 0xFF281940.toInt(), true)
            MobKind.LUNAR_DRONE -> MobSpec("Lunar Sentinel", 24, 5, 0xFFCBD5E1.toInt(), true)
            MobKind.SELENITE_GOLEM -> MobSpec("Crater Titan", 38, 7, 0xFF7C8492.toInt(), true)
            MobKind.MARTIAN_RAIDER -> MobSpec("Martian Stalker", 28, 6, 0xFFB91C1C.toInt(), true)
            MobKind.DUST_SCORCHER -> MobSpec("Sandstorm Fiend", 26, 6, 0xFFC2410C.toInt(), true)
            MobKind.SOLAR_SERAPH -> MobSpec("Corona Seraph", 44, 8, 0xFFFFEA00.toInt(), true)
            MobKind.FLARE_TITAN -> MobSpec("Inferno Colossus", 54, 10, 0xFFFF5722.toInt(), true)
            MobKind.BOSS -> MobSpec(planet.boss.name, planet.boss.maxHp, planet.boss.attackDamage, planet.boss.primaryColor, true)
        }
        val entity = EnemyEntity(
            id = nextEntityId++,
            kind = kind,
            isHostile = hostile,
            x = wx,
            y = wy,
            z = wz,
            yaw = Random.nextFloat() * 6.28f,
            hp = hp,
            maxHp = hp,
            damage = dmg,
            color = color,
            isBoss = kind == MobKind.BOSS,
            name = name,
            wanderYaw = Random.nextFloat() * 6.28f,
            pokemonDexNumber = dexNum
        )
        enemies.add(entity)
        return entity
    }

    private data class MobSpec(
        val name: String,
        val hp: Int,
        val dmg: Int,
        val color: Int,
        val hostile: Boolean
    )

    fun summonVerityWarden() {
        synchronized(lock) {
            val angle = yaw
            val wx = playerX + sin(angle) * 9.5f
            val wz = playerZ - cos(angle) * 9.5f
            val warden = spawnMob(MobKind.VERITY_WARDEN, wx, wz)
            bossBanner = "Verity Warden Emerges from the Deep Dark!"
            bossBannerTimer = 3.2f
            audio.playBossRoar()
            spawnBurst(warden.x, warden.y + 1.4f, warden.z, 0xFF00F5D4.toInt(), 28)
        }
    }

    fun summonEnderPokemonMember(dexNumber: Int) {
        synchronized(lock) {
            val sp = EnderPokemonPokedex.getByDex(dexNumber)
            val angle = yaw
            val px = playerX + sin(angle) * 8.5f
            val pz = playerZ - cos(angle) * 8.5f
            val mon = spawnMob(MobKind.ENDER_POKEMON, px, pz, pokemonDexOverride = sp.dexNumber)
            bossBanner = "Ender Team Deployed: ${sp.enderTitle} (${sp.formattedDex})!"
            bossBannerTimer = 3.0f
            audio.playBossRoar()
            spawnBurst(mon.x, mon.y + 1.2f, mon.z, sp.primaryColor, 22)
        }
    }

    fun summonPlanetaryBoss() {
        synchronized(lock) {
            if (enemies.any { it.isBoss }) return
            val bossDef = world.planet.boss
            val angle = yaw
            val bx = playerX + sin(angle) * 11f
            val bz = playerZ - cos(angle) * 11f
            val by = (world.findColumnTop(floor(bx).toInt(), floor(bz).toInt()) + 2).toFloat()

            val isEndTeam = world.planet.id == "end"
            val leadPokemon = if (isEndTeam) EnderPokemonPokedex.captainForPhase(0) else null
            val initialName = if (leadPokemon != null) {
                "${bossDef.name}: ${leadPokemon.enderTitle} ${leadPokemon.formattedDex}"
            } else {
                bossDef.name
            }
            val initialColor = leadPokemon?.primaryColor ?: bossDef.primaryColor

            enemies.add(
                EnemyEntity(
                    id = nextEntityId++,
                    kind = MobKind.BOSS,
                    isHostile = true,
                    x = bx,
                    y = by,
                    z = bz,
                    yaw = 0f,
                    hp = bossDef.maxHp,
                    maxHp = bossDef.maxHp,
                    damage = bossDef.attackDamage,
                    color = initialColor,
                    isBoss = true,
                    name = initialName,
                    abilityTimer = 3.5f,
                    pokemonDexNumber = leadPokemon?.dexNumber ?: 0,
                    bossPhase = 0
                )
            )
            if (isEndTeam) {
                // Deploy two teammate Ender Pokemon right beside the Boss Team Captain
                val mateA = EnderPokemonPokedex.randomEnderMember()
                val mateB = EnderPokemonPokedex.randomEnderMember()
                spawnMob(MobKind.ENDER_POKEMON, bx - 4.2f, bz + 2.5f, pokemonDexOverride = mateA.dexNumber)
                spawnMob(MobKind.ENDER_POKEMON, bx + 4.2f, bz - 2.5f, pokemonDexOverride = mateB.dexNumber)
                bossBanner = "Ender Pokémon Team! Go ${leadPokemon!!.enderTitle}, ${mateA.name} & ${mateB.name}!"
            } else {
                bossBanner = "${bossDef.name} Awakens!"
            }
            bossBannerTimer = 3.2f
            audio.playBossRoar()
            audio.setEnvironment(world.planet.order, true)
            spawnBurst(bx, by + 1.5f, bz, bossDef.accentColor, 26)
        }
    }

    fun triggerPrimaryAction() {
        synchronized(lock) {
            swingAnim = 1.0f
            val targetEnemy = findEnemyInCrosshair(4.8f)
            if (targetEnemy != null && attackCooldown <= 0f) {
                attackCooldown = (0.28f * attackCooldownMultiplier).coerceAtLeast(0.12f)
                targetEnemy.hp -= attackDamage
                targetEnemy.hitFlash = 0.25f
                if (!targetEnemy.isHostile) {
                    targetEnemy.fleeTimer = 3.5f
                }
                // Knockback
                val kdx = targetEnemy.x - playerX
                val kdz = targetEnemy.z - playerZ
                val kd = sqrt(kdx * kdx + kdz * kdz).coerceAtLeast(0.1f)
                targetEnemy.x += (kdx / kd) * 0.65f
                targetEnemy.z += (kdz / kd) * 0.65f

                // Enderman / Void Phantom teleport reaction
                if ((targetEnemy.kind == MobKind.ENDERMAN || targetEnemy.kind == MobKind.ENDER_REAVER) &&
                    targetEnemy.hp > 0 && Random.nextFloat() < 0.65f
                ) {
                    val ang = Random.nextFloat() * 6.28f
                    targetEnemy.x += cos(ang) * 6.5f
                    targetEnemy.z += sin(ang) * 6.5f
                    targetEnemy.y = (world.findColumnTop(floor(targetEnemy.x).toInt(), floor(targetEnemy.z).toInt()) + 1).toFloat()
                    spawnBurst(targetEnemy.x, targetEnemy.y + 1.5f, targetEnemy.z, 0xFFC026D3.toInt(), 12)
                }

                audio.playAttack()
                val hitSparkColor = when (targetEnemy.kind) {
                    MobKind.LUNAR_DRONE -> 0xFF00E5FF.toInt()
                    MobKind.SOLAR_SERAPH, MobKind.FLARE_TITAN, MobKind.BLAZE_SENTINEL -> 0xFFFFD600.toInt()
                    else -> 0xFFFF3B5C.toInt()
                }
                spawnBurst(targetEnemy.x, targetEnemy.y + 1f, targetEnemy.z, hitSparkColor, 9)
                if (targetEnemy.hp <= 0) {
                    enemies.remove(targetEnemy)
                    handleMobDeath(targetEnemy)
                }
            }
        }
    }

    fun triggerViewportTap() {
        val hasEnemy = synchronized(lock) { findEnemyInCrosshair(4.8f) != null }
        if (hasEnemy) {
            triggerPrimaryAction()
        } else {
            triggerPlaceOrInteract()
        }
    }

    private fun handleMobDeath(mob: EnemyEntity) {
        if (mob.isBoss) {
            val bossDef = world.planet.boss
            bossBanner = "${bossDef.name} Defeated!"
            bossBannerTimer = 3.5f
            audio.setEnvironment(world.planet.order, false)
            audio.playLevelUp()
            spawnBurst(mob.x, mob.y + 1.5f, mob.z, bossDef.accentColor, 40)
            if (mob.pokemonDexNumber > 0) {
                callbacks.onPokemonDefeated(mob.pokemonDexNumber)
            }
            callbacks.onEnemyDefeated(true, bossDef.rewardXp, bossDef.rewardItems)
            return
        }
        if (mob.kind == MobKind.VERITY_WARDEN) {
            bossBanner = "Verity Warden Silenced!"
            bossBannerTimer = 3.2f
            audio.playLevelUp()
            spawnBurst(mob.x, mob.y + 1.5f, mob.z, 0xFF00F5D4.toInt(), 30)
            callbacks.onVerityWardenDefeated()
        } else if (mob.kind == MobKind.ENDER_POKEMON && mob.pokemonDexNumber > 0) {
            callbacks.onPokemonDefeated(mob.pokemonDexNumber)
        }
        val loot = when (mob.kind) {
            MobKind.PIG -> mapOf("RAW_PORKCHOP" to Random.nextInt(1, 3))
            MobKind.COW -> mapOf("RAW_BEEF" to Random.nextInt(1, 3), "LEATHER" to 1)
            MobKind.SHEEP -> mapOf("WOOL_WHITE" to 1, "RAW_PORKCHOP" to 1)
            MobKind.CHICKEN -> mapOf("RAW_CHICKEN" to 1, "FEATHER" to Random.nextInt(1, 3))
            MobKind.ZOMBIE -> mapOf("ROTTEN_FLESH" to 1, "IRON_INGOT" to if (Random.nextFloat() < 0.25f) 1 else 0).filterValues { it > 0 }
            MobKind.SKELETON -> mapOf("BONE" to Random.nextInt(1, 3))
            MobKind.CREEPER -> mapOf("GUNPOWDER" to Random.nextInt(1, 3))
            MobKind.SPIDER -> mapOf("STRING" to Random.nextInt(1, 3))
            MobKind.ENDERMAN -> mapOf("ENDER_PEARL" to 1)
            MobKind.VERITY_WARDEN -> mapOf("DIAMOND" to 2, "HELIUM_CRYSTAL" to 2, "REDSTONE" to 3)
            MobKind.BLAZE_SENTINEL -> mapOf("GLOWSTONE" to Random.nextInt(1, 3), "COAL" to 1)
            MobKind.NETHER_BRUTE -> mapOf("RAW_GOLD" to Random.nextInt(1, 3), "SOLAR_STONE" to 1)
            MobKind.ENDER_POKEMON -> mapOf("ENDER_PEARL" to 1, "DIAMOND" to if (Random.nextFloat() < 0.35f) 1 else 0).filterValues { it > 0 }
            MobKind.VOID_SHULKER -> mapOf("ENDER_PEARL" to 1, "END_STONE" to Random.nextInt(1, 3))
            MobKind.ENDER_REAVER -> mapOf("ENDER_PEARL" to Random.nextInt(1, 3), "OBSIDIAN" to 1)
            MobKind.LUNAR_DRONE -> mapOf("TITANIUM_ORE" to 1, "REDSTONE" to Random.nextInt(1, 3))
            MobKind.SELENITE_GOLEM -> mapOf("HELIUM_CRYSTAL" to 1, "TITANIUM_ORE" to Random.nextInt(1, 3))
            MobKind.MARTIAN_RAIDER -> mapOf("RAW_IRON" to Random.nextInt(1, 3), "RED_SAND" to 1)
            MobKind.DUST_SCORCHER -> mapOf("REDSTONE" to Random.nextInt(1, 3), "MARTIAN_ROCK" to 1)
            MobKind.SOLAR_SERAPH -> mapOf("GLOWSTONE" to 2, "SOLAR_CORE" to 1)
            MobKind.FLARE_TITAN -> mapOf("SOLAR_CORE" to Random.nextInt(1, 3), "GOLD_INGOT" to 1)
            MobKind.BOSS -> emptyMap()
        }
        val xp = when {
            mob.kind == MobKind.VERITY_WARDEN -> 120L
            mob.kind == MobKind.ENDER_POKEMON -> 34L
            mob.isHostile -> 24L
            else -> 8L
        }
        callbacks.onEnemyDefeated(false, xp, loot)
    }

    fun triggerPlaceOrInteract() {
        synchronized(lock) {
            val hit = currentHit
            if (hit != null) {
                when (hit.block) {
                    BlockType.LAUNCHPAD -> {
                        callbacks.onOpenSpaceMap()
                        return
                    }
                    BlockType.CRAFTING_TABLE -> {
                        callbacks.onOpenCraftingTable()
                        return
                    }
                    BlockType.FURNACE -> {
                        callbacks.onOpenFurnace()
                        return
                    }
                    BlockType.STORAGE_CHEST -> {
                        callbacks.onOpenChest()
                        return
                    }
                    BlockType.UPGRADE_FORGE -> {
                        callbacks.onOpenUpgradeForge()
                        return
                    }
                    BlockType.LEVER_OFF, BlockType.LEVER_ON -> {
                        val nextState = if (hit.block == BlockType.LEVER_OFF) BlockType.LEVER_ON else BlockType.LEVER_OFF
                        world.setBlockAndRecord(hit.x, hit.y, hit.z, nextState)
                        swingAnim = 0.7f
                        audio.playBlockPlace()
                        spawnBurst(hit.x + 0.5f, hit.y + 0.6f, hit.z + 0.5f, 0xFFFF2A2A.toInt(), 8)
                        evaluateRedstoneInternal()
                        return
                    }
                    BlockType.DISPENSER -> {
                        swingAnim = 0.6f
                        fireDispenserAt(hit.x, hit.y, hit.z)
                        return
                    }
                    BlockType.TNT -> {
                        // Ignite TNT directly on tap!
                        world.setBlockAndRecord(hit.x, hit.y, hit.z, BlockType.AIR)
                        primedTnts.add(PrimedTntEntity(hit.x, hit.y, hit.z))
                        audio.playMineHit()
                        spawnBurst(hit.x + 0.5f, hit.y + 1.0f, hit.z + 0.5f, 0xFFFFD600.toInt(), 12)
                        return
                    }
                    else -> {}
                }
            }

            // Eat held food if holding food
            if (heldItemCategory == ItemCategory.FOOD) {
                if (gameMode == GameMode.CREATIVE || hunger < 20 || health < maxHealth) {
                    swingAnim = 0.8f
                    callbacks.onEatHeldItem()
                }
                return
            }

            if (hit == null) return
            val blockToPlace = selectedBlock ?: return
            if (blockToPlace == BlockType.AIR || blockToPlace == BlockType.WATER || blockToPlace == BlockType.LAVA) return

            val px = hit.x + hit.nx
            val py = hit.y + hit.ny
            val pz = hit.z + hit.nz
            if (!world.inVerticalBounds(py)) return

            val old = world.getBlock(px, py, pz)
            if (old.solid) return
            if (blockToPlace.solid) {
                world.setBlockInternal(px, py, pz, blockToPlace)
                val overlapsPlayer = world.collidesPlayer(playerX, playerY, playerZ)
                world.setBlockInternal(px, py, pz, old)
                if (overlapsPlayer) return
            }

            world.setBlockAndRecord(px, py, pz, blockToPlace)
            swingAnim = 0.8f
            audio.playBlockPlace()
            evaluateRedstoneInternal()
            callbacks.onBlockPlaced(blockToPlace)
        }
    }

    fun evaluateRedstoneNow(): PlanetWorld.RedstoneEvalResult {
        synchronized(lock) {
            return evaluateRedstoneInternal()
        }
    }

    private fun evaluateRedstoneInternal(): PlanetWorld.RedstoneEvalResult {
        val result = world.evaluateRedstoneAround(playerX, playerZ)
        for (tnt in result.ignitedTnts) {
            world.setBlockAndRecord(tnt.x, tnt.y, tnt.z, BlockType.AIR)
            primedTnts.add(PrimedTntEntity(tnt.x, tnt.y, tnt.z))
            spawnBurst(tnt.x + 0.5f, tnt.y + 0.9f, tnt.z + 0.5f, 0xFFFF4400.toInt(), 10)
        }
        return result
    }

    private fun fireDispenserAt(dx: Int, dy: Int, dz: Int) {
        val sx = dx + 0.5f
        val sy = dy + 0.65f
        val sz = dz + 0.5f
        val nearestHostile = enemies
            .filter { it.isHostile }
            .minByOrNull { (it.x - sx) * (it.x - sx) + (it.z - sz) * (it.z - sz) }
        val (vx, vy, vz) = if (nearestHostile != null &&
            ((nearestHostile.x - sx) * (nearestHostile.x - sx) + (nearestHostile.z - sz) * (nearestHostile.z - sz)) <= 20f * 20f
        ) {
            val tx = nearestHostile.x - sx
            val ty = (nearestHostile.y + 0.9f) - sy
            val tz = nearestHostile.z - sz
            val len = sqrt(tx * tx + ty * ty + tz * tz).coerceAtLeast(0.1f)
            Triple((tx / len) * 16f, (ty / len) * 16f, (tz / len) * 16f)
        } else {
            Triple(sin(yaw) * 14f, 0.25f, -cos(yaw) * 14f)
        }
        projectiles.add(
            ProjectileEntity(
                x = sx,
                y = sy,
                z = sz,
                vx = vx,
                vy = vy,
                vz = vz,
                damage = 9,
                color = 0xFFFF2A2A.toInt(),
                life = 2.4f,
                isFriendly = true
            )
        )
        audio.playAttack()
        spawnBurst(sx, sy, sz, 0xFFFF5522.toInt(), 6)
    }

    fun step(dt: Float): HudSnapshot {
        val clampedDt = dt.coerceIn(0.001f, 0.05f)
        synchronized(lock) {
            if (attackCooldown > 0f) attackCooldown -= clampedDt
            if (swingAnim > 0f) swingAnim = (swingAnim - clampedDt * 4.5f).coerceAtLeast(0f)
            if (bossBannerTimer > 0f) {
                bossBannerTimer -= clampedDt
                if (bossBannerTimer <= 0f) bossBanner = null
            }

            if (world.planet.hasDayNight) {
                dayTime = (dayTime + clampedDt * 0.0055f) % 1.0f
            } else {
                dayTime = 0.25f
            }

            // Stream infinite chunks around player whenever crossing chunk boundary
            val pcx = Math.floorDiv(floor(playerX).toInt(), PlanetWorld.CHUNK_SIZE)
            val pcz = Math.floorDiv(floor(playerZ).toInt(), PlanetWorld.CHUNK_SIZE)
            if (pcx != lastChunkX || pcz != lastChunkZ) {
                lastChunkX = pcx
                lastChunkZ = pcz
                world.ensureChunksAround(playerX, playerZ, PlanetWorld.ACTIVE_CHUNK_RADIUS)
            }

            dispenserFireTimer += clampedDt
            if (dispenserFireTimer >= 1.15f) {
                dispenserFireTimer = 0f
                val eval = evaluateRedstoneInternal()
                if (eval.activeDispensers.isNotEmpty() && enemies.any { it.isHostile }) {
                    for (disp in eval.activeDispensers) {
                        fireDispenserAt(disp.x, disp.y, disp.z)
                    }
                }
            }

            updatePlayerMovement(clampedDt)
            updateRaycastAndMining(clampedDt)
            updatePrimedTnts(clampedDt)
            updateEnemiesAndBoss(clampedDt)
            updateProjectiles(clampedDt)
            updateParticles(clampedDt)
            updateHazardsAndHunger(clampedDt)

            val hit = currentHit
            val boss = enemies.firstOrNull { it.isBoss }
            val nearPad = isNearBlock(BlockType.LAUNCHPAD, 3.8f)
            val nearChest = hit?.block == BlockType.STORAGE_CHEST
            val hazard = gameMode == GameMode.SURVIVAL && suitTier < world.planet.requiredSuitTier
            val ix = floor(playerX).toInt()
            val iy = floor(playerY).toInt()
            val iz = floor(playerZ).toInt()
            val headSubmerged = world.isFluidAt(ix, floor(playerY + 1.45f).toInt(), iz) == BlockType.WATER
            val oxygenDrainingNow = gameMode == GameMode.SURVIVAL && (headSubmerged || hazard)
            val dayPhase = if (world.planet.hasDayNight) DayNightAtmosphere.computePhase(dayTime) else DayPhase.DAY

            val bossTitle = if (boss != null && boss.pokemonDexNumber > 0) {
                val sp = EnderPokemonPokedex.getByDex(boss.pokemonDexNumber)
                "Ender Pokémon Team • ${sp.typeBadge} • ${sp.signatureMove}"
            } else if (boss != null) {
                world.planet.boss.title
            } else {
                null
            }

            return HudSnapshot(
                health = health,
                maxHealth = maxHealth,
                hunger = hunger,
                oxygen = oxygen,
                maxOxygen = maxOxygen,
                armorPoints = armorPoints,
                isSubmerged = headSubmerged,
                oxygenDraining = oxygenDrainingNow,
                activeBossName = boss?.name,
                activeBossTitle = bossTitle,
                activeBossHp = boss?.hp ?: 0,
                activeBossMaxHp = boss?.maxHp ?: 1,
                bossAbilityBanner = bossBanner,
                targetBlockName = hit?.block?.displayName,
                miningProgress = miningProgress,
                nearLaunchpad = nearPad,
                nearChest = nearChest,
                hazardActive = hazard,
                dayTimeNormalized = dayTime,
                dayPhaseLabel = dayPhase.label,
                isNight = dayPhase.isNight,
                biomeName = world.getBiomeAt(ix, iz).displayName,
                playerX = ix,
                playerY = iy,
                playerZ = iz
            )
        }
    }

    private fun updatePlayerMovement(dt: Float) {
        val baseSpeed = when {
            flyMode -> if (sprintMode) 14f else 10f
            sneakMode -> 2.8f
            sprintMode && hunger > 6 -> 7.6f
            else -> 5.2f
        } * moveSpeedBonusMultiplier
        val forwardX = sin(yaw)
        val forwardZ = -cos(yaw)
        val rightX = cos(yaw)
        val rightZ = sin(yaw)

        val wishX = rightX * moveInputX + forwardX * moveInputY
        val wishZ = rightZ * moveInputX + forwardZ * moveInputY
        val len = sqrt(wishX * wishX + wishZ * wishZ)
        if (len > 0.05f) {
            velX = (wishX / len) * baseSpeed * len.coerceAtMost(1f)
            velZ = (wishZ / len) * baseSpeed * len.coerceAtMost(1f)
            walkAnim += dt * (if (sprintMode) 12f else 9f)
            if (gameMode == GameMode.SURVIVAL && !flyMode) {
                hungerDrainAccum += dt * (if (sprintMode) 0.22f else 0.05f)
            }
        } else {
            velX *= 0.72f
            velZ *= 0.72f
        }

        val fluid = world.isFluidAt(floor(playerX).toInt(), floor(playerY + 0.4f).toInt(), floor(playerZ).toInt())
        val inWater = fluid == BlockType.WATER
        val gravity = when {
            inWater -> -5.5f
            else -> -21f * world.planet.gravity
        }

        if (flyMode) {
            velY = when {
                jumpPressed -> 7.2f
                sneakMode || flyDownPressed -> -7.2f
                else -> velY * 0.78f
            }
        } else if (inWater) {
            velY += gravity * dt
            if (jumpPressed) velY = 4.6f
            velY = velY.coerceIn(-4f, 5f)
        } else {
            velY += gravity * dt
            if (jumpPressed && onGround) {
                velY = 8.4f * (0.65f + 0.35f / world.planet.gravity.coerceAtLeast(0.42f))
                onGround = false
            }
        }
        velY = velY.coerceIn(-26f, 18f)

        // Move X (infinite world, no horizontal bounds!)
        val nextX = playerX + velX * dt
        val canStepX = !world.collidesPlayer(nextX, playerY, playerZ)
        val sneakDropX = sneakMode && onGround && !flyMode &&
            !world.collidesPlayer(nextX, playerY - 0.6f, playerZ)
        if (canStepX && !sneakDropX) {
            playerX = nextX
        } else if (canStepX && sneakDropX) {
            velX = 0f
        } else if (onGround && !world.collidesPlayer(nextX, playerY + 1.05f, playerZ)) {
            playerX = nextX
            playerY += 1.02f
        } else {
            velX = 0f
        }

        // Move Z (infinite world, no horizontal bounds!)
        val nextZ = playerZ + velZ * dt
        val canStepZ = !world.collidesPlayer(playerX, playerY, nextZ)
        val sneakDropZ = sneakMode && onGround && !flyMode &&
            !world.collidesPlayer(playerX, playerY - 0.6f, nextZ)
        if (canStepZ && !sneakDropZ) {
            playerZ = nextZ
        } else if (canStepZ && sneakDropZ) {
            velZ = 0f
        } else if (onGround && !world.collidesPlayer(playerX, playerY + 1.05f, nextZ)) {
            playerZ = nextZ
            playerY += 1.02f
        } else {
            velZ = 0f
        }

        // Move Y + Fall Damage
        val nextY = playerY + velY * dt
        if (!world.collidesPlayer(playerX, nextY, playerZ)) {
            playerY = nextY
            onGround = false
            if (!flyMode && !inWater) {
                if (!wasAirborne) {
                    wasAirborne = true
                    fallHighestY = playerY
                } else if (playerY > fallHighestY) {
                    fallHighestY = playerY
                }
            } else {
                wasAirborne = false
            }
        } else {
            if (velY < 0f) {
                if (wasAirborne && !flyMode && !inWater && gameMode == GameMode.SURVIVAL) {
                    val fallDist = fallHighestY - playerY
                    if (fallDist > 3.6f) {
                        val fallDmg = (fallDist - 3.2f).toInt().coerceAtLeast(1)
                        damagePlayer(fallDmg, ignoreArmor = true)
                    }
                }
                onGround = true
                wasAirborne = false
            }
            velY = 0f
        }

        if (playerY < -8f) {
            playerX = world.spawnX
            playerY = world.spawnY + 1f
            playerZ = world.spawnZ
            velY = 0f
            wasAirborne = false
        }
    }

    private fun updateRaycastAndMining(dt: Float) {
        val eyeX = playerX
        val eyeY = playerY + 1.52f
        val eyeZ = playerZ
        val dirX = sin(yaw) * cos(pitch)
        val dirY = sin(pitch)
        val dirZ = -cos(yaw) * cos(pitch)

        val hit = world.raycast(eyeX, eyeY, eyeZ, dirX, dirY, dirZ, 6.2f)
        currentHit = hit

        if (!isMiningHeld || hit == null || hit.block == BlockType.BEDROCK || hit.block == BlockType.LAUNCHPAD) {
            miningProgress = 0f
            miningTargetKey = ""
            return
        }

        swingAnim = 0.65f
        val key = "${hit.x}_${hit.y}_${hit.z}"
        if (key != miningTargetKey) {
            miningTargetKey = key
            miningProgress = 0f
        }

        val toolMatches = hit.block.preferredTool != ToolType.NONE && hit.block.preferredTool == equippedToolType
        val effectivePower = when {
            gameMode == GameMode.CREATIVE -> 18f
            toolMatches -> miningPower * 1.45f
            hit.block.preferredTool == ToolType.NONE -> 1.6f
            else -> 0.85f
        }
        val speed = effectivePower / hit.block.hardness.coerceAtLeast(0.2f)
        miningProgress += speed * dt
        mineSoundTimer -= dt
        if (mineSoundTimer <= 0f) {
            mineSoundTimer = 0.22f
            audio.playMineHit()
        }

        if (miningProgress >= 1.0f) {
            val mined = hit.block
            world.setBlockAndRecord(hit.x, hit.y, hit.z, BlockType.AIR)
            miningProgress = 0f
            miningTargetKey = ""
            audio.playBlockBreak()
            spawnBurst(hit.x + 0.5f, hit.y + 0.5f, hit.z + 0.5f, mined.primaryColor, 14)
            evaluateRedstoneInternal()

            val dropId = when {
                mined == BlockType.OAK_LEAVES && Random.nextFloat() < 0.22f -> "APPLE"
                mined.minToolTier > 0 && (equippedToolType != mined.preferredTool || equippedToolTier < mined.minToolTier) && gameMode == GameMode.SURVIVAL -> null
                else -> mined.dropItemId ?: mined.name
            }
            callbacks.onBlockMined(mined, dropId)
            val isFortuneEligible = mined.name.contains("ORE") || mined == BlockType.HELIUM_CRYSTAL || mined == BlockType.SOLAR_CORE
            if (dropId != null && isFortuneEligible && fortuneBonusChance > 0f && Random.nextFloat() < fortuneBonusChance) {
                callbacks.onBlockMined(mined, dropId)
            }
        }
    }

    private fun updatePrimedTnts(dt: Float) {
        val iter = primedTnts.iterator()
        while (iter.hasNext()) {
            val tnt = iter.next()
            tnt.fuse -= dt
            if (Random.nextFloat() < 0.4f) {
                spawnBurst(tnt.x + 0.5f, tnt.y + 0.8f, tnt.z + 0.5f, 0xFFECECEC.toInt(), 1)
            }
            if (tnt.fuse <= 0f) {
                iter.remove()
                triggerExplosion(tnt.x + 0.5f, tnt.y + 0.5f, tnt.z + 0.5f, radius = 3, maxDamage = 12)
            }
        }
    }

    private fun triggerExplosion(ex: Float, ey: Float, ez: Float, radius: Int, maxDamage: Int) {
        world.explodeAt(floor(ex).toInt(), floor(ey).toInt(), floor(ez).toInt(), radius)
        audio.playBossRoar()
        spawnBurst(ex, ey, ez, 0xFFFF7A00.toInt(), 36)
        spawnBurst(ex, ey + 0.5f, ez, 0xFFEAEAEA.toInt(), 20)

        val dx = playerX - ex
        val dy = playerY - ey
        val dz = playerZ - ez
        val dist = sqrt(dx * dx + dy * dy + dz * dz)
        if (dist < radius + 2.2f) {
            val dmg = ((1f - dist / (radius + 2.5f)) * maxDamage).toInt().coerceAtLeast(2)
            damagePlayer(dmg)
        }
    }

    private fun updateEnemiesAndBoss(dt: Float) {
        mobSpawnTimer += dt
        val isNight = world.planet.hasDayNight && DayNightAtmosphere.computePhase(dayTime).isNight
        val maxPassives = if (world.planet.id == "earth") 5 else 0
        val maxHostiles = if (world.planet.id == "earth" && !isNight) 2 else 6

        if (mobSpawnTimer > 7.5f) {
            mobSpawnTimer = 0f
            val curPassives = enemies.count { !it.isHostile }
            val curHostiles = enemies.count { it.isHostile && !it.isBoss }

            if (curPassives < maxPassives) {
                val ang = Random.nextFloat() * 6.28f
                val dist = 14f + Random.nextFloat() * 14f
                val kind = listOf(MobKind.PIG, MobKind.COW, MobKind.SHEEP, MobKind.CHICKEN).random()
                spawnMob(kind, playerX + cos(ang) * dist, playerZ + sin(ang) * dist)
            } else if (curHostiles < maxHostiles) {
                val ang = Random.nextFloat() * 6.28f
                val dist = 16f + Random.nextFloat() * 14f
                val kind = enemiesForPlanet(world.planet.id).random()
                spawnMob(kind, playerX + cos(ang) * dist, playerZ + sin(ang) * dist)
            }
        }

        // Despawn far non-boss mobs in infinite world so active mobs stay near player
        enemies.removeAll { e ->
            !e.isBoss && ((e.x - playerX) * (e.x - playerX) + (e.z - playerZ) * (e.z - playerZ)) > 48f * 48f
        }

        val snapshotList = enemies.toList()
        for (e in snapshotList) {
            if (e.hitFlash > 0f) e.hitFlash = (e.hitFlash - dt).coerceAtLeast(0f)
            if (e.attackCooldown > 0f) e.attackCooldown -= dt
            e.walkPhase += dt * when {
                e.isBoss -> 3.5f
                e.kind == MobKind.SPIDER || e.kind == MobKind.MARTIAN_RAIDER -> 8.5f
                e.kind == MobKind.BLAZE_SENTINEL || e.kind == MobKind.SOLAR_SERAPH -> 6.8f
                else -> 5.5f
            }

            val dx = playerX - e.x
            val dz = playerZ - e.z
            val dist = sqrt(dx * dx + dz * dz).coerceAtLeast(0.01f)

            if (!e.isHostile) {
                // Passive Mob AI: wander & flee if hit
                if (e.fleeTimer > 0f) {
                    e.fleeTimer -= dt
                    val fleeYaw = atan2(-dx, dz)
                    e.yaw = fleeYaw
                    e.x += sin(fleeYaw) * 3.8f * dt
                    e.z -= cos(fleeYaw) * 3.8f * dt
                } else {
                    e.wanderTimer -= dt
                    if (e.wanderTimer <= 0f) {
                        e.wanderTimer = 2.0f + Random.nextFloat() * 3.5f
                        e.wanderYaw = Random.nextFloat() * 6.28f
                    }
                    e.yaw = e.wanderYaw
                    e.x += sin(e.wanderYaw) * 1.1f * dt
                    e.z -= cos(e.wanderYaw) * 1.1f * dt
                }
                val targetY = (world.findColumnTop(floor(e.x).toInt(), floor(e.z).toInt()) + 1).toFloat()
                e.y += (targetY - e.y) * (dt * 6f).coerceAtMost(1f)
                continue
            }

            // Hostile Mob AI
            val aggroRange = when {
                e.isBoss -> 42f
                e.kind == MobKind.VERITY_WARDEN -> 26f
                e.kind == MobKind.ENDERMAN || e.kind == MobKind.ENDER_REAVER || e.kind == MobKind.SOLAR_SERAPH || e.kind == MobKind.ENDER_POKEMON -> 22f
                else -> 17f
            }

            if (dist < aggroRange) {
                e.yaw = atan2(dx, -dz)
                val moveSpeed = when {
                    e.isBoss -> 2.8f
                    e.kind == MobKind.VERITY_WARDEN -> 3.05f
                    e.kind == MobKind.ENDER_POKEMON -> 3.4f
                    e.kind == MobKind.SPIDER -> 3.8f
                    e.kind == MobKind.MARTIAN_RAIDER -> 4.1f
                    e.kind == MobKind.ENDERMAN || e.kind == MobKind.ENDER_REAVER -> 3.6f
                    e.kind == MobKind.NETHER_BRUTE -> 3.1f
                    e.kind == MobKind.SOLAR_SERAPH -> 3.2f
                    e.kind == MobKind.SELENITE_GOLEM || e.kind == MobKind.FLARE_TITAN -> 2.5f
                    e.kind == MobKind.VOID_SHULKER -> 0.4f
                    else -> 2.6f
                }

                when (e.kind) {
                    MobKind.CREEPER -> {
                        if (dist < 3.0f) {
                            e.fuseTimer += dt
                            if (e.fuseTimer >= 1.45f) {
                                enemies.remove(e)
                                triggerExplosion(e.x, e.y + 0.8f, e.z, radius = 3, maxDamage = 10)
                                continue
                            }
                        } else {
                            e.fuseTimer = (e.fuseTimer - dt * 1.5f).coerceAtLeast(0f)
                            e.x += (dx / dist) * moveSpeed * dt
                            e.z += (dz / dist) * moveSpeed * dt
                        }
                    }
                    MobKind.SKELETON,
                    MobKind.BLAZE_SENTINEL,
                    MobKind.LUNAR_DRONE,
                    MobKind.VOID_SHULKER,
                    MobKind.DUST_SCORCHER,
                    MobKind.SOLAR_SERAPH -> {
                        val minDist = if (e.kind == MobKind.VOID_SHULKER) 0f else 5.2f
                        val maxDist = if (e.kind == MobKind.VOID_SHULKER) 14f else 10.2f
                        if (dist > maxDist) {
                            e.x += (dx / dist) * moveSpeed * dt
                            e.z += (dz / dist) * moveSpeed * dt
                        } else if (dist < minDist) {
                            e.x -= (dx / dist) * 2.0f * dt
                            e.z -= (dz / dist) * 2.0f * dt
                        } else if (e.kind == MobKind.LUNAR_DRONE || e.kind == MobKind.DUST_SCORCHER || e.kind == MobKind.SOLAR_SERAPH) {
                            // Lateral strafing orbit while firing
                            val strafeDir = if (e.id % 2 == 0) 1f else -1f
                            e.x += (-dz / dist) * strafeDir * 1.9f * dt
                            e.z += (dx / dist) * strafeDir * 1.9f * dt
                        }

                        if (e.kind == MobKind.VOID_SHULKER) {
                            e.fuseTimer = if (e.attackCooldown < 0.7f) (1f - e.attackCooldown / 0.7f).coerceIn(0f, 1f) else 0f
                        }

                        if (e.attackCooldown <= 0f) {
                            e.attackCooldown = when (e.kind) {
                                MobKind.SOLAR_SERAPH -> 2.3f
                                MobKind.BLAZE_SENTINEL -> 1.85f
                                MobKind.LUNAR_DRONE -> 1.75f
                                MobKind.VOID_SHULKER -> 2.4f
                                MobKind.DUST_SCORCHER -> 2.0f
                                else -> 2.1f
                            }
                            val projColor = when (e.kind) {
                                MobKind.BLAZE_SENTINEL -> 0xFFFF7A00.toInt()
                                MobKind.LUNAR_DRONE -> 0xFF00E5FF.toInt()
                                MobKind.VOID_SHULKER -> 0xFFE879F9.toInt()
                                MobKind.DUST_SCORCHER -> 0xFFFF5722.toInt()
                                MobKind.SOLAR_SERAPH -> 0xFFFFEA00.toInt()
                                else -> 0xFFEAE5D5.toInt()
                            }
                            val projSpeed = when (e.kind) {
                                MobKind.LUNAR_DRONE -> 14f
                                MobKind.VOID_SHULKER -> 9.5f
                                MobKind.SOLAR_SERAPH -> 13f
                                else -> 12f
                            }
                            val dy = (playerY + 1.0f) - (e.y + 1.3f)
                            val totalD = sqrt(dx * dx + dy * dy + dz * dz).coerceAtLeast(0.1f)
                            val baseVx = (dx / totalD)
                            val baseVy = (dy / totalD)
                            val baseVz = (dz / totalD)
                            val spreadOffsets = if (e.kind == MobKind.SOLAR_SERAPH) floatArrayOf(-0.22f, 0f, 0.22f) else floatArrayOf(0f)
                            for (angOff in spreadOffsets) {
                                val c = cos(angOff)
                                val s = sin(angOff)
                                val svx = baseVx * c - baseVz * s
                                val svz = baseVx * s + baseVz * c
                                projectiles.add(
                                    ProjectileEntity(
                                        x = e.x,
                                        y = e.y + 1.3f,
                                        z = e.z,
                                        vx = svx * projSpeed,
                                        vy = baseVy * projSpeed,
                                        vz = svz * projSpeed,
                                        damage = e.damage,
                                        color = projColor
                                    )
                                )
                            }
                            audio.playAttack()
                        }
                    }
                    else -> {
                        // Melee / Special Leap & Blink Villains + Verity Warden + Ender Pokemon
                        e.abilityTimer -= dt
                        if (e.abilityTimer <= 0f) {
                            when (e.kind) {
                                MobKind.VERITY_WARDEN -> {
                                    e.abilityTimer = 3.6f
                                    if (dist in 3.5f..18f) {
                                        val dy = (playerY + 1.0f) - (e.y + 1.6f)
                                        val totalD = sqrt(dx * dx + dy * dy + dz * dz).coerceAtLeast(0.1f)
                                        projectiles.add(
                                            ProjectileEntity(
                                                x = e.x,
                                                y = e.y + 1.6f,
                                                z = e.z,
                                                vx = (dx / totalD) * 16.5f,
                                                vy = (dy / totalD) * 16.5f,
                                                vz = (dz / totalD) * 16.5f,
                                                damage = 11,
                                                color = 0xFF00F5D4.toInt(),
                                                life = 2.0f
                                            )
                                        )
                                        spawnBurst(e.x, e.y + 1.6f, e.z, 0xFF00F5D4.toInt(), 16)
                                        audio.playBossRoar()
                                    }
                                }
                                MobKind.ENDER_POKEMON -> {
                                    e.abilityTimer = 2.7f
                                    if (dist in 4.0f..15f && e.pokemonDexNumber > 0) {
                                        val sp = EnderPokemonPokedex.getByDex(e.pokemonDexNumber)
                                        val dy = (playerY + 1.0f) - (e.y + 1.2f)
                                        val totalD = sqrt(dx * dx + dy * dy + dz * dz).coerceAtLeast(0.1f)
                                        projectiles.add(
                                            ProjectileEntity(
                                                x = e.x,
                                                y = e.y + 1.2f,
                                                z = e.z,
                                                vx = (dx / totalD) * 13f,
                                                vy = (dy / totalD) * 13f,
                                                vz = (dz / totalD) * 13f,
                                                damage = e.damage,
                                                color = sp.primaryColor
                                            )
                                        )
                                        spawnBurst(e.x, e.y + 1.1f, e.z, sp.accentColor, 8)
                                        audio.playAttack()
                                    }
                                }
                                MobKind.MARTIAN_RAIDER -> {
                                    e.abilityTimer = 2.6f
                                    if (dist in 3.2f..9.5f) {
                                        e.x += (dx / dist) * 2.2f
                                        e.z += (dz / dist) * 2.2f
                                        spawnBurst(e.x, e.y + 0.8f, e.z, 0xFF4ADE80.toInt(), 6)
                                    }
                                }
                                MobKind.ENDER_REAVER -> {
                                    e.abilityTimer = 3.4f
                                    if (dist in 5f..15f) {
                                        e.x += (dx / dist) * 4.2f
                                        e.z += (dz / dist) * 4.2f
                                        spawnBurst(e.x, e.y + 1.2f, e.z, 0xFFE879F9.toInt(), 10)
                                    }
                                }
                                MobKind.FLARE_TITAN -> {
                                    e.abilityTimer = 3.2f
                                    if (dist < 6.5f) {
                                        spawnBurst(e.x, e.y + 1.1f, e.z, 0xFFFF6D00.toInt(), 12)
                                    }
                                }
                                else -> e.abilityTimer = 3.5f
                            }
                        }

                        if (dist > (if (e.isBoss) 2.5f else 1.45f)) {
                            e.x += (dx / dist) * moveSpeed * dt
                            e.z += (dz / dist) * moveSpeed * dt
                        }
                        val hitDist = if (e.isBoss || e.kind == MobKind.VERITY_WARDEN) 2.8f else 1.85f
                        if (dist <= hitDist && e.attackCooldown <= 0f) {
                            e.attackCooldown = if (e.isBoss) 1.4f else 1.2f
                            damagePlayer(e.damage)
                        }
                    }
                }

                val hoverOffset = when (e.kind) {
                    MobKind.BLAZE_SENTINEL -> 0.85f + sin(e.walkPhase * 0.6f) * 0.28f
                    MobKind.LUNAR_DRONE -> 1.15f + sin(e.walkPhase * 0.7f) * 0.22f
                    MobKind.DUST_SCORCHER -> 0.75f + sin(e.walkPhase * 0.8f) * 0.25f
                    MobKind.ENDER_REAVER -> 1.10f + sin(e.walkPhase * 0.65f) * 0.30f
                    MobKind.SOLAR_SERAPH -> 1.45f + sin(e.walkPhase * 0.6f) * 0.32f
                    else -> 0f
                }
                val targetY = (world.findColumnTop(floor(e.x).toInt(), floor(e.z).toInt()) + 1).toFloat() + hoverOffset
                e.y += (targetY - e.y) * (dt * 6f).coerceAtMost(1f)

                if (e.isBoss) {
                    e.abilityTimer -= dt
                    if (e.abilityTimer <= 0f) {
                        e.abilityTimer = 4.2f
                        val bossDef = world.planet.boss
                        if (bossDef.id == "boss_end") {
                            e.bossPhase += 1
                            val nextPokemon = if (e.bossPhase % 2 == 0) {
                                EnderPokemonPokedex.captainForPhase(e.bossPhase / 2)
                            } else {
                                EnderPokemonPokedex.randomEnderMember()
                            }
                            e.pokemonDexNumber = nextPokemon.dexNumber
                            e.color = nextPokemon.primaryColor
                            e.name = "${bossDef.name}: ${nextPokemon.enderTitle} ${nextPokemon.formattedDex}"
                            bossBanner = "Ender Team Switch! ${nextPokemon.enderTitle} used ${nextPokemon.signatureMove}!"
                            bossBannerTimer = 2.6f
                            audio.playBossRoar()
                            spawnBurst(e.x, e.y + 1.6f, e.z, nextPokemon.accentColor, 20)

                            if (enemies.count { it.kind == MobKind.ENDER_POKEMON } < 3) {
                                val summonMon = EnderPokemonPokedex.randomEnderMember()
                                spawnMob(
                                    MobKind.ENDER_POKEMON,
                                    e.x + (Random.nextFloat() - 0.5f) * 6f,
                                    e.z + (Random.nextFloat() - 0.5f) * 6f,
                                    pokemonDexOverride = summonMon.dexNumber
                                )
                            }

                            for (i in 0 until 8) {
                                val ang = (i * PI * 2.0 / 8.0).toFloat()
                                projectiles.add(
                                    ProjectileEntity(
                                        x = e.x,
                                        y = e.y + 1.4f,
                                        z = e.z,
                                        vx = sin(ang) * 8.8f,
                                        vy = 0.15f,
                                        vz = -cos(ang) * 8.8f,
                                        damage = (e.damage * 0.85f).toInt().coerceAtLeast(2),
                                        color = nextPokemon.primaryColor
                                    )
                                )
                            }
                        } else {
                            bossBanner = "${bossDef.name}: ${bossDef.abilityName}!"
                            bossBannerTimer = 2.0f
                            audio.playBossRoar()
                            val volleyCount = if (bossDef.id == "boss_sun") 10 else 8
                            for (i in 0 until volleyCount) {
                                val ang = (i * PI * 2.0 / volleyCount.toDouble()).toFloat()
                                projectiles.add(
                                    ProjectileEntity(
                                        x = e.x,
                                        y = e.y + 1.4f,
                                        z = e.z,
                                        vx = sin(ang) * 8.4f,
                                        vy = 0.2f,
                                        vz = -cos(ang) * 8.4f,
                                        damage = (e.damage * 0.85f).toInt().coerceAtLeast(2),
                                        color = bossDef.accentColor
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun updateProjectiles(dt: Float) {
        val iter = projectiles.iterator()
        while (iter.hasNext()) {
            val p = iter.next()
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.z += p.vz * dt
            p.life -= dt

            if (p.isFriendly) {
                val hitEnemy = enemies.firstOrNull { e ->
                    if (!e.isHostile) return@firstOrNull false
                    val dx = p.x - e.x
                    val dy = p.y - (e.y + 1.0f)
                    val dz = p.z - e.z
                    val r = if (e.isBoss) 2.2f else 1.25f
                    (dx * dx + dy * dy + dz * dz) <= r * r
                }
                if (hitEnemy != null) {
                    hitEnemy.hp -= p.damage
                    hitEnemy.hitFlash = 0.25f
                    spawnBurst(p.x, p.y, p.z, p.color, 9)
                    if (hitEnemy.hp <= 0) {
                        enemies.remove(hitEnemy)
                        handleMobDeath(hitEnemy)
                    }
                    iter.remove()
                    continue
                }
            } else {
                val distSq = (p.x - playerX) * (p.x - playerX) +
                    (p.y - (playerY + 1f)) * (p.y - (playerY + 1f)) +
                    (p.z - playerZ) * (p.z - playerZ)
                if (distSq < 1.1f) {
                    damagePlayer(p.damage)
                    spawnBurst(p.x, p.y, p.z, p.color, 8)
                    iter.remove()
                    continue
                }
            }
            if (p.life <= 0f || world.isSolidAt(floor(p.x).toInt(), floor(p.y).toInt(), floor(p.z).toInt())) {
                iter.remove()
            }
        }
    }

    private fun updateParticles(dt: Float) {
        ambientParticleTimer += dt
        if (ambientParticleTimer > 0.16f && particles.size < 85) {
            ambientParticleTimer = 0f
            val pid = world.planet.id
            val biome = world.getBiomeAt(floor(playerX).toInt(), floor(playerZ).toInt())
            val isNightOverworld = pid == "earth" && DayNightAtmosphere.computePhase(dayTime).isNight
            val pColor = when {
                biome == BiomeType.SNOWY_TAIGA -> 0xFFF2F8FC.toInt()
                isNightOverworld && biome != BiomeType.DESERT -> 0xFFD6FF66.toInt()
                pid == "nether" || pid == "sun" -> 0xFFFF8C00.toInt()
                pid == "end" -> 0xFFD946EF.toInt()
                pid == "mars" -> 0xFFD46348.toInt()
                else -> 0
            }
            if (pColor != 0) {
                particles.add(
                    ParticleEntity(
                        x = playerX + (Random.nextFloat() - 0.5f) * 16f,
                        y = if (isNightOverworld) playerY + 1.2f + Random.nextFloat() * 2.5f else playerY + 4f + Random.nextFloat() * 4f,
                        z = playerZ + (Random.nextFloat() - 0.5f) * 16f,
                        vx = (Random.nextFloat() - 0.5f) * 1.1f,
                        vy = when {
                            pid in listOf("nether", "sun") -> 1.3f
                            isNightOverworld -> 0.25f
                            else -> -1.2f
                        },
                        vz = (Random.nextFloat() - 0.5f) * 1.1f,
                        color = pColor,
                        size = 0.14f,
                        life = 2.0f,
                        maxLife = 2.0f,
                        gravityScale = 0f
                    )
                )
            }
        }

        val iter = particles.iterator()
        while (iter.hasNext()) {
            val pt = iter.next()
            pt.vy -= 14f * pt.gravityScale * dt
            pt.x += pt.vx * dt
            pt.y += pt.vy * dt
            pt.z += pt.vz * dt
            pt.life -= dt
            if (pt.life <= 0f) iter.remove()
        }
    }

    private fun updateHazardsAndHunger(dt: Float) {
        if (gameMode == GameMode.CREATIVE) {
            health = maxHealth
            hunger = 20
            oxygen = maxOxygen
            oxygenDrainAccum = 0f
            oxygenRegenAccum = 0f
            drowningTimer = 0f
            return
        }

        val px = floor(playerX).toInt()
        val pz = floor(playerZ).toInt()
        val inLava = world.isFluidAt(px, floor(playerY + 0.3f).toInt(), pz) == BlockType.LAVA
        val headInWater = world.isFluidAt(px, floor(playerY + 1.45f).toInt(), pz) == BlockType.WATER
        val missingSuit = suitTier < world.planet.requiredSuitTier

        // Oxygen drain underwater or in unsuited thin/toxic planetary atmospheres
        if (headInWater || missingSuit) {
            oxygenRegenAccum = 0f
            val drainRate = when {
                headInWater && suitTier >= 2 -> 0.75f
                headInWater -> 1.5f
                else -> 1.7f
            }
            oxygenDrainAccum += dt * drainRate
            while (oxygenDrainAccum >= 1.0f) {
                oxygenDrainAccum -= 1.0f
                if (oxygen > 0) oxygen -= 1
            }
            if (oxygen <= 0) {
                drowningTimer += dt
                if (drowningTimer >= 1.0f) {
                    drowningTimer = 0f
                    damagePlayer(2, ignoreArmor = true)
                }
            }
        } else {
            oxygenDrainAccum = 0f
            drowningTimer = 0f
            if (oxygen < maxOxygen) {
                oxygenRegenAccum += dt * 4.5f
                while (oxygenRegenAccum >= 1.0f) {
                    oxygenRegenAccum -= 1.0f
                    if (oxygen < maxOxygen) oxygen += 1
                }
            }
        }

        if (inLava || missingSuit) {
            hazardTimer += dt
            if (hazardTimer >= 1.2f) {
                hazardTimer = 0f
                damagePlayer(if (inLava) 4 else 2)
            }
        } else {
            hazardTimer = 0f
        }

        // Hunger drain & natural heart regeneration
        if (hungerDrainAccum >= 4.0f) {
            hungerDrainAccum = 0f
            if (hunger > 0) {
                hunger -= 1
                callbacks.onHungerChanged(hunger, health)
            }
        }

        regenTimer += dt
        if (regenTimer >= 3.8f) {
            regenTimer = 0f
            if (hunger >= 18 && health < maxHealth) {
                health = (health + 1).coerceAtMost(maxHealth)
                callbacks.onHungerChanged(hunger, health)
            } else if (hunger == 0 && health > 1) {
                damagePlayer(1, ignoreArmor = true)
            }
        }
    }

    private fun damagePlayer(rawDamage: Int, ignoreArmor: Boolean = false) {
        if (gameMode == GameMode.CREATIVE) return
        val reductionFactor = if (ignoreArmor) 1.0f else (1.0f - (armorPoints.coerceIn(0, 30) * 0.026f)).coerceAtLeast(0.20f)
        val finalDmg = (rawDamage * reductionFactor).toInt().coerceAtLeast(1)
        health = (health - finalDmg).coerceAtLeast(0)
        audio.playDamage()
        if (health <= 0) {
            health = maxHealth
            hunger = 20
            oxygen = maxOxygen
            oxygenDrainAccum = 0f
            oxygenRegenAccum = 0f
            drowningTimer = 0f
            playerX = world.spawnX
            playerY = world.spawnY + 1f
            playerZ = world.spawnZ
            velY = 0f
            wasAirborne = false
            callbacks.onPlayerDamaged(health, true)
        } else {
            callbacks.onPlayerDamaged(health, false)
        }
    }

    private fun findEnemyInCrosshair(maxDist: Float): EnemyEntity? {
        val eyeX = playerX
        val eyeY = playerY + 1.52f
        val eyeZ = playerZ
        val dirX = sin(yaw) * cos(pitch)
        val dirY = sin(pitch)
        val dirZ = -cos(yaw) * cos(pitch)

        var best: EnemyEntity? = null
        var bestDist = maxDist
        for (e in enemies.toList()) {
            val tx = e.x - eyeX
            val ty = (e.y + 1.0f) - eyeY
            val tz = e.z - eyeZ
            val proj = tx * dirX + ty * dirY + tz * dirZ
            if (proj <= 0f || proj > bestDist) continue
            val perpSq = (tx * tx + ty * ty + tz * tz) - proj * proj
            val radius = if (e.isBoss) 2.2f else 1.25f
            if (perpSq <= radius * radius) {
                bestDist = proj
                best = e
            }
        }
        return best
    }

    private fun isNearBlock(type: BlockType, radius: Float): Boolean {
        val px = floor(playerX).toInt()
        val py = floor(playerY).toInt()
        val pz = floor(playerZ).toInt()
        val r = radius.toInt()
        for (x in (px - r)..(px + r)) {
            for (y in (py - 2)..(py + 2)) {
                for (z in (pz - r)..(pz + r)) {
                    if (world.getBlock(x, y, z) == type) return true
                }
            }
        }
        return false
    }

    private fun spawnBurst(x: Float, y: Float, z: Float, color: Int, count: Int) {
        for (i in 0 until count) {
            particles.add(
                ParticleEntity(
                    x = x,
                    y = y,
                    z = z,
                    vx = (Random.nextFloat() - 0.5f) * 6f,
                    vy = Random.nextFloat() * 5f + 1.5f,
                    vz = (Random.nextFloat() - 0.5f) * 6f,
                    color = color,
                    size = 0.18f,
                    life = 0.65f,
                    maxLife = 0.65f,
                    gravityScale = 1f
                )
            )
        }
    }
}
