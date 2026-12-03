@file:OptIn(kotlin.js.ExperimentalJsExport::class)

package com.example.web

import com.example.argbColor
import com.example.audio.CosmoAudioSink
import com.example.colorBlue
import com.example.colorGreen
import com.example.colorRed
import com.example.data.ArmorSlot
import com.example.data.BlockType
import com.example.data.CommanderProfile
import com.example.data.CraftingRecipe
import com.example.data.EnderPokemonPokedex
import com.example.data.GameCatalog
import com.example.data.GameMode
import com.example.data.InventorySlot
import com.example.data.ItemCategory
import com.example.data.ToolType
import com.example.data.UpgradeTrack
import com.example.engine.ChunkMeshArrays
import com.example.engine.ChunkMesher
import com.example.engine.DayNightAtmosphere
import com.example.engine.GameSimulation
import com.example.engine.HudSnapshot
import com.example.engine.MobKind
import com.example.engine.MobTextureAtlas
import com.example.engine.PlanetWorld
import com.example.engine.SimulationCallbacks
import com.example.engine.VoxelTextureAtlas
import com.example.engine.pipeline.Camera3D
import com.example.engine.pipeline.MobCubeDrawer
import com.example.engine.pipeline.MobModelRenderer
import com.example.floorDivInt
import com.example.ui.ItemIconPixels
import kotlin.js.JsExport
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

private fun escapeJson(s: String): String {
    val sb = StringBuilder(s.length + 8)
    for (ch in s) {
        when (ch) {
            '\\' -> sb.append("\\\\")
            '"' -> sb.append("\\\"")
            '\n' -> sb.append("\\n")
            '\r' -> sb.append("\\r")
            '\t' -> sb.append("\\t")
            else -> sb.append(ch)
        }
    }
    return sb.toString()
}

private fun argbToCssHex(argb: Int): String {
    val r = colorRed(argb).toString(16).padStart(2, '0')
    val g = colorGreen(argb).toString(16).padStart(2, '0')
    val b = colorBlue(argb).toString(16).padStart(2, '0')
    return "#$r$g$b"
}

@JsExport
class WebChunkMeshData(
    val chunkX: Int,
    val chunkZ: Int,
    val opaqueVerts: FloatArray,
    val opaqueIndices: ShortArray,
    val opaqueIndexCount: Int,
    val transVerts: FloatArray,
    val transIndices: ShortArray,
    val transIndexCount: Int
)

@JsExport
object CosmoWebBridge {
    fun getCatalogJson(): String {
        val sb = StringBuilder(16384)
        sb.append("{\"items\":[")
        GameCatalog.items.forEachIndexed { idx, item ->
            if (idx > 0) sb.append(',')
            sb.append("{")
            sb.append("\"id\":\"${escapeJson(item.id)}\",")
            sb.append("\"name\":\"${escapeJson(item.name)}\",")
            sb.append("\"category\":\"${item.category.name}\",")
            sb.append("\"maxStack\":${item.maxStack},")
            sb.append("\"blockId\":${item.blockType?.id ?: -1},")
            sb.append("\"toolType\":\"${item.toolType.name}\",")
            sb.append("\"toolTier\":${item.toolTier},")
            sb.append("\"attackDamage\":${item.attackDamage},")
            sb.append("\"miningPower\":${item.miningPower},")
            sb.append("\"armorDefense\":${item.armorDefense},")
            sb.append("\"armorSlot\":\"${item.armorSlot?.name ?: ""}\",")
            sb.append("\"suitTier\":${item.suitTier},")
            sb.append("\"suitMaxHpBonus\":${item.suitMaxHpBonus},")
            sb.append("\"foodRestore\":${item.foodRestore},")
            sb.append("\"healRestore\":${item.healRestore},")
            sb.append("\"fuelTicks\":${item.fuelTicks},")
            sb.append("\"colorHex\":\"${argbToCssHex(item.colorArgb)}\"")
            sb.append("}")
        }
        sb.append("],\"planets\":[")
        GameCatalog.planets.forEachIndexed { idx, p ->
            if (idx > 0) sb.append(',')
            sb.append("{")
            sb.append("\"id\":\"${escapeJson(p.id)}\",")
            sb.append("\"name\":\"${escapeJson(p.name)}\",")
            sb.append("\"subtitle\":\"${escapeJson(p.subtitle)}\",")
            sb.append("\"description\":\"${escapeJson(p.description)}\",")
            sb.append("\"order\":${p.order},")
            sb.append("\"hasOxygen\":${p.hasOxygen},")
            sb.append("\"gravity\":${p.gravity},")
            sb.append("\"hasDayNight\":${p.hasDayNight},")
            sb.append("\"requiredSuitTier\":${p.requiredSuitTier},")
            sb.append("\"hazardLabel\":\"${escapeJson(p.hazardLabel)}\",")
            sb.append("\"unlockKeyItemId\":\"${escapeJson(p.unlockKeyItemId ?: "")}\",")
            sb.append("\"themeHex\":\"${argbToCssHex(p.themeAccentArgb)}\",")
            sb.append("\"fogDensity\":${p.fogDensity},")
            sb.append("\"boss\":{")
            sb.append("\"id\":\"${escapeJson(p.boss.id)}\",")
            sb.append("\"name\":\"${escapeJson(p.boss.name)}\",")
            sb.append("\"title\":\"${escapeJson(p.boss.title)}\",")
            sb.append("\"maxHp\":${p.boss.maxHp},")
            sb.append("\"abilityName\":\"${escapeJson(p.boss.abilityName)}\"")
            sb.append("}}")
        }
        sb.append("],\"recipes\":[")
        GameCatalog.recipes.forEachIndexed { idx, r ->
            if (idx > 0) sb.append(',')
            sb.append("{")
            sb.append("\"id\":\"${escapeJson(r.id)}\",")
            sb.append("\"resultItemId\":\"${escapeJson(r.resultItemId)}\",")
            sb.append("\"resultCount\":${r.resultCount},")
            sb.append("\"category\":\"${r.category.name}\",")
            sb.append("\"requiresTable\":${r.requiresTable},")
            sb.append("\"gridSize\":${r.gridSize},")
            sb.append("\"ingredients\":{")
            r.ingredients.entries.forEachIndexed { iIdx, (k, v) ->
                if (iIdx > 0) sb.append(',')
                sb.append("\"${escapeJson(k)}\":$v")
            }
            sb.append("},\"pattern\":[")
            r.pattern.forEachIndexed { pIdx, line ->
                if (pIdx > 0) sb.append(',')
                sb.append("\"${escapeJson(line)}\"")
            }
            sb.append("],\"patternKey\":{")
            r.patternKey.entries.forEachIndexed { kIdx, (ch, itemId) ->
                if (kIdx > 0) sb.append(',')
                sb.append("\"$ch\":\"${escapeJson(itemId)}\"")
            }
            sb.append("}}")
        }
        sb.append("],\"smelting\":[")
        GameCatalog.smeltingRecipes.forEachIndexed { idx, s ->
            if (idx > 0) sb.append(',')
            sb.append("{\"inputId\":\"${escapeJson(s.inputId)}\",\"outputId\":\"${escapeJson(s.outputId)}\",\"outputCount\":${s.outputCount},\"xpReward\":${s.xpReward}}")
        }
        sb.append("],\"missions\":[")
        GameCatalog.missions.forEachIndexed { idx, m ->
            if (idx > 0) sb.append(',')
            sb.append("{\"id\":\"${escapeJson(m.id)}\",\"title\":\"${escapeJson(m.title)}\",\"description\":\"${escapeJson(m.description)}\",\"rewardXp\":${m.rewardXp}}")
        }
        sb.append("],\"upgradeTracks\":[")
        UpgradeTrack.entries.forEachIndexed { idx, t ->
            if (idx > 0) sb.append(',')
            sb.append("{\"id\":\"${t.id}\",\"title\":\"${escapeJson(t.title)}\",\"bonus\":\"${escapeJson(t.bonusPerLevelLabel)}\"")
            sb.append(",\"levels\":[")
            for (lvl in 0 until CommanderProfile.MAX_UPGRADE_LEVEL) {
                if (lvl > 0) sb.append(',')
                val mats = t.materialCostsForNextLevel(lvl)
                sb.append("{\"xp\":${t.xpCostForNextLevel(lvl)},\"mats\":{")
                mats.entries.forEachIndexed { mIdx, (k, v) ->
                    if (mIdx > 0) sb.append(',')
                    sb.append("\"${escapeJson(k)}\":$v")
                }
                sb.append("}}")
            }
            sb.append("]}")
        }
        sb.append("]}")
        return sb.toString()
    }

    fun searchPokemonJson(query: String, limit: Int): String {
        val list = EnderPokemonPokedex.search(query).take(limit.coerceIn(1, 200))
        val sb = StringBuilder(4096)
        sb.append("[")
        list.forEachIndexed { idx, sp ->
            if (idx > 0) sb.append(',')
            sb.append("{")
            sb.append("\"dex\":${sp.dexNumber},")
            sb.append("\"formatted\":\"${sp.formattedDex}\",")
            sb.append("\"name\":\"${escapeJson(sp.name)}\",")
            sb.append("\"typeBadge\":\"${escapeJson(sp.typeBadge)}\",")
            sb.append("\"primaryHex\":\"${argbToCssHex(sp.primaryColor)}\",")
            sb.append("\"accentHex\":\"${argbToCssHex(sp.accentColor)}\",")
            sb.append("\"move\":\"${escapeJson(sp.signatureMove)}\"")
            sb.append("}")
        }
        sb.append("]")
        return sb.toString()
    }

    fun getBlockAtlasWidth(): Int = VoxelTextureAtlas.ATLAS_WIDTH
    fun getBlockAtlasHeight(): Int = VoxelTextureAtlas.ATLAS_HEIGHT
    fun getBlockAtlasRgba(): ByteArray = VoxelTextureAtlas.buildAtlasRgbaBytes()

    fun getMobAtlasSize(): Int = MobTextureAtlas.ATLAS_SIZE
    fun getMobAtlasRgba(): ByteArray = MobTextureAtlas.buildMobAtlasRgbaBytes()

    fun getItemIconRgba(itemId: String): ByteArray {
        val item = GameCatalog.getItem(itemId)
        val bt = item?.blockType
        if (bt != null) {
            val argb = VoxelTextureAtlas.createBlockPreviewArgbPixels(bt)
            val bytes = ByteArray(argb.size * 4)
            for (i in argb.indices) {
                val c = argb[i]
                val off = i * 4
                bytes[off + 0] = colorRed(c).toByte()
                bytes[off + 1] = colorGreen(c).toByte()
                bytes[off + 2] = colorBlue(c).toByte()
                bytes[off + 3] = ((c ushr 24) and 0xFF).toByte()
            }
            return bytes
        }
        return ItemIconPixels.paintItemIconRgbaBytes(itemId)
    }

    fun encodeSlotsString(slotsArrayJson: Array<String>): String {
        val slots = slotsArrayJson.map { token ->
            val parts = token.split(":")
            val id = parts.getOrNull(0) ?: ""
            val cnt = parts.getOrNull(1)?.toIntOrNull() ?: 0
            InventorySlot(id, cnt)
        }
        return com.example.data.ProfileCodec.encodeSlots(slots)
    }
}

@JsExport
class WebGameSession(
    initialUsername: String = "Commander",
    private val audioCallback: (String, Int, Boolean) -> Unit = { _, _, _ -> },
    private val uiEventCallback: (String, String) -> Unit = { _, _ -> }
) {
    private var profile = CommanderProfile(commanderName = initialUsername)
    private var selectedHotbarIndex = 0
    private var worldDirty = false
    private var profileDirty = false

    private val audioSink = object : CosmoAudioSink {
        override fun setSettings(music: Boolean, sfx: Boolean) {
            audioCallback("settings", if (music) 1 else 0, sfx)
        }
        override fun setEnvironment(planetOrder: Int, isBossActive: Boolean) {
            audioCallback("env", planetOrder, isBossActive)
        }
        override fun startAmbientMusic() = audioCallback("startMusic", 0, false)
        override fun stopAmbientMusic() = audioCallback("stopMusic", 0, false)
        override fun playMineHit() = audioCallback("mineHit", 0, false)
        override fun playBlockBreak() = audioCallback("blockBreak", 0, false)
        override fun playBlockPlace() = audioCallback("blockPlace", 0, false)
        override fun playAttack() = audioCallback("attack", 0, false)
        override fun playCraft() = audioCallback("craft", 0, false)
        override fun playDamage() = audioCallback("damage", 0, false)
        override fun playBossRoar() = audioCallback("bossRoar", 0, false)
        override fun playRocketLaunch() = audioCallback("rocketLaunch", 0, false)
        override fun playLevelUp() = audioCallback("levelUp", 0, false)
    }

    private val simCallbacks = object : SimulationCallbacks {
        override fun onBlockMined(block: BlockType, dropItemId: String?) {
            worldDirty = true
            var p = profile
            if (!dropItemId.isNullOrBlank()) {
                p = p.addItem(dropItemId, 1)
            }
            p = awardXpAndCheckMissions(p, 4L)
            profile = p
            syncHeldItemToSimulation()
            profileDirty = true
            uiEventCallback("profileChanged", getProfileJson())
        }

        override fun onBlockPlaced(block: BlockType) {
            worldDirty = true
            val p = profile
            if (p.gameMode == GameMode.CREATIVE.name) return
            profile = p.consumeFromSlot(selectedHotbarIndex, 1)
            syncHeldItemToSimulation()
            profileDirty = true
            uiEventCallback("profileChanged", getProfileJson())
        }

        override fun onEnemyDefeated(isBoss: Boolean, xpReward: Long, loot: Map<String, Int>) {
            var p = profile
            for ((k, v) in loot) {
                if (v > 0) p = p.addItem(k, v)
            }
            val bosses = p.defeatedBosses.toMutableSet()
            if (isBoss) {
                bosses.add(world.planet.boss.id)
            }
            p = awardXpAndCheckMissions(p.copy(defeatedBosses = bosses.toList()), xpReward)
            profile = p
            syncHeldItemToSimulation()
            profileDirty = true
            if (isBoss) {
                uiEventCallback("toast", "Boss Defeated! +$xpReward XP & Rare Loot!")
            }
            uiEventCallback("profileChanged", getProfileJson())
        }

        override fun onVerityWardenDefeated() {
            var p = profile
            val achievements = p.unlockedAchievements.toMutableSet()
            achievements.add("Verity Silenced")
            p = awardXpAndCheckMissions(p.copy(unlockedAchievements = achievements.toList()), 450L)
            profile = p
            profileDirty = true
            uiEventCallback("toast", "Verity Warden Silenced! +450 XP")
            uiEventCallback("profileChanged", getProfileJson())
        }

        override fun onPokemonDefeated(dexNumber: Int) {
            val sp = EnderPokemonPokedex.getByDex(dexNumber)
            val updated = awardXpAndCheckMissions(profile, 85L)
            profile = updated
            profileDirty = true
            uiEventCallback("toast", "Defeated ${sp.formattedDex} Ender ${sp.name}!")
            uiEventCallback("profileChanged", getProfileJson())
        }

        override fun onPlayerDamaged(newHealth: Int, died: Boolean) {
            val maxHp = profile.effectiveMaxHealth()
            profile = profile.copy(
                health = newHealth.toLong().coerceIn(1L, maxHp),
                maxHealth = maxHp
            )
            profileDirty = true
            if (died) {
                uiEventCallback("toast", "Respawned at Planet Starter Pad")
            }
            uiEventCallback("profileChanged", getProfileJson())
        }

        override fun onHungerChanged(newHunger: Int, newHealth: Int) {
            val maxHp = profile.effectiveMaxHealth()
            profile = profile.copy(
                hunger = newHunger.toLong().coerceIn(0L, 20L),
                health = newHealth.toLong().coerceIn(1L, maxHp)
            )
            profileDirty = true
        }

        override fun onEatHeldItem() {
            eatHeldItem()
        }

        override fun onOpenCraftingTable() = uiEventCallback("modal", "CRAFTING_TABLE")
        override fun onOpenFurnace() = uiEventCallback("modal", "FURNACE")
        override fun onOpenChest() = uiEventCallback("modal", "CHEST")
        override fun onOpenSpaceMap() = uiEventCallback("modal", "PLANETS")
        override fun onOpenUpgradeForge() = uiEventCallback("modal", "UPGRADE_FORGE")
    }

    private var world: PlanetWorld = PlanetWorld(GameCatalog.getPlanet(profile.activePlanetId), 133742L)
    private var simulation: GameSimulation = GameSimulation(world, audioSink, simCallbacks, profile)
    private val camera = Camera3D()
    private val builtChunkVersions = HashMap<Long, Boolean>()
    private var lastHud: HudSnapshot = simulation.step(0.016f)

    // Pre-allocated flat arrays for high-speed WebGL frame transfer
    // RenderEntity tuple: [kind(0=cube,1=texCube), x, y, z, sx, sy, sz, yaw, r, g, b, unlit, bodyU0, bodyV0, bodyU1, bodyV1, frontU0, frontV0, frontU1, frontV1] (20 floats)
    private val entityCubeList = ArrayList<Float>(1024)
    private val firstPersonList = ArrayList<Float>(128)

    fun loadState(
        commanderName: String,
        gameMode: String,
        activePlanetId: String,
        equippedSuitId: String,
        equippedToolId: String,
        xp: Int,
        level: Int,
        health: Int,
        maxHealth: Int,
        hunger: Int,
        helmetId: String,
        chestplateId: String,
        leggingsId: String,
        bootsId: String,
        unlockedPlanetsCsv: String,
        defeatedBossesCsv: String,
        completedMissionsCsv: String,
        unlockedAchievementsCsv: String,
        slotsEncoded: String,
        chestEncoded: String,
        furnaceInEncoded: String,
        furnaceFuelEncoded: String,
        furnaceOutEncoded: String,
        musicEnabled: Boolean,
        sfxEnabled: Boolean,
        thirdPersonCamera: Boolean,
        pickaxeUpgrade: Int,
        weaponUpgrade: Int,
        armorUpgrade: Int,
        suitUpgrade: Int,
        furnaceUpgrade: Int,
        planetSeed: Double,
        deltaKeys: Array<String>,
        deltaValues: Array<Int>
    ) {
        val slots = com.example.data.ProfileCodec.decodeSlots(slotsEncoded, CommanderProfile.TOTAL_SLOTS)
        val chest = com.example.data.ProfileCodec.decodeSlots(chestEncoded, CommanderProfile.CHEST_SLOTS)
        val fIn = com.example.data.ProfileCodec.decodeSlots(furnaceInEncoded, 1).firstOrNull() ?: InventorySlot()
        val fFuel = com.example.data.ProfileCodec.decodeSlots(furnaceFuelEncoded, 1).firstOrNull() ?: InventorySlot()
        val fOut = com.example.data.ProfileCodec.decodeSlots(furnaceOutEncoded, 1).firstOrNull() ?: InventorySlot()

        profile = CommanderProfile(
            commanderName = commanderName.ifBlank { "Steve" },
            gameMode = if (gameMode == GameMode.CREATIVE.name) GameMode.CREATIVE.name else GameMode.SURVIVAL.name,
            activePlanetId = activePlanetId.ifBlank { "earth" },
            equippedSuitId = equippedSuitId.ifBlank { "suit_basic" },
            equippedToolId = equippedToolId.ifBlank { "tool_wood_pick" },
            xp = xp.toLong(),
            level = level.toLong().coerceAtLeast(1L),
            health = health.toLong().coerceIn(1L, 40L),
            maxHealth = maxHealth.toLong().coerceIn(20L, 40L),
            hunger = hunger.toLong().coerceIn(0L, 20L),
            helmetId = helmetId,
            chestplateId = chestplateId,
            leggingsId = leggingsId,
            bootsId = bootsId,
            unlockedPlanets = com.example.data.ProfileCodec.decodeCsv(unlockedPlanetsCsv).ifEmpty { listOf("earth") },
            defeatedBosses = com.example.data.ProfileCodec.decodeCsv(defeatedBossesCsv),
            completedMissions = com.example.data.ProfileCodec.decodeCsv(completedMissionsCsv),
            unlockedAchievements = com.example.data.ProfileCodec.decodeCsv(unlockedAchievementsCsv),
            slots = slots,
            chestSlots = chest,
            furnaceInput = fIn,
            furnaceFuel = fFuel,
            furnaceOutput = fOut,
            musicEnabled = musicEnabled,
            sfxEnabled = sfxEnabled,
            thirdPersonCamera = thirdPersonCamera,
            pickaxeUpgradeLevel = pickaxeUpgrade.coerceIn(0, 5),
            weaponUpgradeLevel = weaponUpgrade.coerceIn(0, 5),
            armorUpgradeLevel = armorUpgrade.coerceIn(0, 5),
            suitUpgradeLevel = suitUpgrade.coerceIn(0, 5),
            furnaceUpgradeLevel = furnaceUpgrade.coerceIn(0, 5)
        )

        val deltaMap = LinkedHashMap<String, Long>(deltaKeys.size)
        for (i in deltaKeys.indices) {
            if (i < deltaValues.size) {
                deltaMap[deltaKeys[i]] = deltaValues[i].toLong()
            }
        }
        val planet = GameCatalog.getPlanet(profile.activePlanetId)
        val seedLong = planetSeed.toLong()
        world = PlanetWorld(planet, if (seedLong == 0L) 133742L else seedLong, deltaMap)
        simulation = GameSimulation(world, audioSink, simCallbacks, profile)
        builtChunkVersions.clear()
        applyProfileToSimulation()
        audioSink.setSettings(profile.musicEnabled, profile.sfxEnabled)
        audioSink.setEnvironment(planet.orderIndex, false)
        worldDirty = false
        profileDirty = false
    }

    fun switchWorldWithDeltas(planetId: String, planetSeed: Double, deltaKeys: Array<String>, deltaValues: Array<Int>) {
        val deltaMap = LinkedHashMap<String, Long>(deltaKeys.size)
        for (i in deltaKeys.indices) {
            if (i < deltaValues.size) {
                deltaMap[deltaKeys[i]] = deltaValues[i].toLong()
            }
        }
        val planet = GameCatalog.getPlanet(planetId)
        val seedLong = planetSeed.toLong()
        world = PlanetWorld(planet, if (seedLong == 0L) 133742L else seedLong, deltaMap)
        builtChunkVersions.clear()
        simulation.switchWorld(world)
        audioSink.setEnvironment(planet.orderIndex, false)
        worldDirty = false
    }

    fun stepAndRenderData(dt: Float, width: Int, height: Int): String {
        val snap = simulation.step(dt)
        lastHud = snap
        camera.updatePerspective(width, height)
        camera.updateLook(simulation, world)

        val atmos = DayNightAtmosphere.compute(world.planet, snap.dayTimeNormalized)
        buildEntityRenderList()
        buildFirstPersonList()

        return buildHudAndAtmosJson(snap, atmos)
    }

    fun getViewportChunksToUpload(maxChunksPerFrame: Int): Array<WebChunkMeshData> {
        val pcx = floorDivInt(floor(simulation.playerX).toInt(), PlanetWorld.CHUNK_SIZE)
        val pcz = floorDivInt(floor(simulation.playerZ).toInt(), PlanetWorld.CHUNK_SIZE)
        val r = PlanetWorld.ACTIVE_CHUNK_RADIUS

        val candidates = ArrayList<Triple<Int, Int, Int>>()
        for (cz in (pcz - r)..(pcz + r)) {
            for (cx in (pcx - r)..(pcx + r)) {
                val key = PlanetWorld.chunkKey(cx, cz)
                val dirty = world.isChunkDirty(cx, cz) || builtChunkVersions[key] != true
                if (dirty) {
                    val dist2 = (cx - pcx) * (cx - pcx) + (cz - pcz) * (cz - pcz)
                    candidates.add(Triple(dist2, cx, cz))
                }
            }
        }
        candidates.sortBy { it.first }
        val limit = maxChunksPerFrame.coerceIn(1, 16)
        val out = ArrayList<WebChunkMeshData>(limit)
        for (i in 0 until minOf(limit, candidates.size)) {
            val (_, cx, cz) = candidates[i]
            val mesh: ChunkMeshArrays = world.buildChunkMesh(cx, cz)
            world.clearChunkDirty(cx, cz)
            builtChunkVersions[PlanetWorld.chunkKey(cx, cz)] = true
            out.add(
                WebChunkMeshData(
                    chunkX = cx,
                    chunkZ = cz,
                    opaqueVerts = mesh.opaqueVerts,
                    opaqueIndices = mesh.opaqueIndices,
                    opaqueIndexCount = mesh.opaqueIndexCount,
                    transVerts = mesh.transVerts,
                    transIndices = mesh.transIndices,
                    transIndexCount = mesh.transIndexCount
                )
            )
        }
        return out.toTypedArray()
    }

    fun getActiveChunkKeys(): Array<String> {
        val pcx = floorDivInt(floor(simulation.playerX).toInt(), PlanetWorld.CHUNK_SIZE)
        val pcz = floorDivInt(floor(simulation.playerZ).toInt(), PlanetWorld.CHUNK_SIZE)
        val r = PlanetWorld.ACTIVE_CHUNK_RADIUS
        val list = ArrayList<String>((r * 2 + 1) * (r * 2 + 1))
        for (cz in (pcz - r)..(pcz + r)) {
            for (cx in (pcx - r)..(pcx + r)) {
                list.add("${cx}_${cz}")
            }
        }
        return list.toTypedArray()
    }

    fun getVpMatrix(): FloatArray = camera.vpMatrix
    fun getProjMatrix(): FloatArray = camera.projMatrix
    fun getCameraPos(): FloatArray = floatArrayOf(camera.eyeX, camera.eyeY, camera.eyeZ)

    // Entity batch format: 20 floats per cube:
    // [textured(0/1), x, y, z, sx, sy, sz, yawRad, r, g, b, unlit(0/1), bu0, bv0, bu1, bv1, fu0, fv0, fu1, fv1]
    fun getEntityCubesBuffer(): FloatArray = entityCubeList.toFloatArray()

    // First-person held item batch: same 20 floats per cube, drawn with projMatrix only (view=identity) + custom tilt rot
    // Actually we return 21 floats with pitchDeg at end or compute vertices; even cleaner: return [x,y,z, sx,sy,sz, rotXdeg, rotYdeg, r,g,b] (11 floats per part)
    fun getFirstPersonPartsBuffer(): FloatArray = firstPersonList.toFloatArray()

    fun getTargetBlockCoords(): IntArray {
        val h = simulation.currentHit ?: return IntArray(0)
        return intArrayOf(h.x, h.y, h.z)
    }

    private fun pushEntityCube(
        x: Float, y: Float, z: Float,
        sx: Float, sy: Float, sz: Float,
        yawRad: Float,
        bodyTileId: Int, frontTileId: Int,
        r: Float, g: Float, b: Float,
        unlit: Boolean
    ) {
        val textured = if (bodyTileId >= 0) 1f else 0f
        entityCubeList.add(textured)
        entityCubeList.add(x); entityCubeList.add(y); entityCubeList.add(z)
        entityCubeList.add(sx); entityCubeList.add(sy); entityCubeList.add(sz)
        entityCubeList.add(yawRad)
        entityCubeList.add(r); entityCubeList.add(g); entityCubeList.add(b)
        entityCubeList.add(if (unlit) 1f else 0f)
        if (bodyTileId >= 0) {
            val br = MobTextureAtlas.tileRect(bodyTileId)
            val fr = MobTextureAtlas.tileRect(if (frontTileId >= 0) frontTileId else bodyTileId)
            entityCubeList.add(br.u0); entityCubeList.add(br.v0); entityCubeList.add(br.u1); entityCubeList.add(br.v1)
            entityCubeList.add(fr.u0); entityCubeList.add(fr.v0); entityCubeList.add(fr.u1); entityCubeList.add(fr.v1)
        } else {
            repeat(8) { entityCubeList.add(0f) }
        }
    }

    private fun buildEntityRenderList() {
        entityCubeList.clear()
        val drawer = MobCubeDrawer { x, y, z, sx, sy, sz, yawRad, bodyTileId, frontTileId, r, g, b, unlit ->
            pushEntityCube(x, y, z, sx, sy, sz, yawRad, bodyTileId, frontTileId, r, g, b, unlit)
        }

        if (simulation.thirdPersonCamera) {
            MobModelRenderer.drawPlayerSteve(simulation, drawer)
        }
        for (tnt in simulation.snapshotTnts()) {
            val flash = ((tnt.fuse * 10f).toInt() % 2 == 0)
            val swell = 1.0f + sin(tnt.fuse * 14f) * 0.08f
            pushEntityCube(
                tnt.x + 0.5f, tnt.y + 0.5f, tnt.z + 0.5f,
                swell, swell, swell, 0f, -1, -1,
                if (flash) 1f else 0.86f, if (flash) 1f else 0.21f, if (flash) 1f else 0.15f,
                unlit = flash
            )
        }
        for (e in simulation.snapshotEnemies()) {
            MobModelRenderer.drawMob(e, simulation, drawer)
        }
        for (p in simulation.snapshotProjectiles()) {
            pushEntityCube(
                p.x, p.y, p.z, 0.30f, 0.16f, 0.45f, 0f, -1, -1,
                colorRed(p.color) / 255f, colorGreen(p.color) / 255f, colorBlue(p.color) / 255f,
                unlit = true
            )
        }
        for (pt in simulation.snapshotParticles()) {
            val s = pt.size * (pt.life / pt.maxLife).coerceIn(0.2f, 1f)
            pushEntityCube(
                pt.x, pt.y, pt.z, s, s, s, 0f, -1, -1,
                colorRed(pt.color) / 255f, colorGreen(pt.color) / 255f, colorBlue(pt.color) / 255f,
                unlit = true
            )
        }
    }

    private fun pushFirstPersonPart(
        x: Float, y: Float, z: Float,
        sx: Float, sy: Float, sz: Float,
        rxDeg: Float, ryDeg: Float,
        r: Float, g: Float, b: Float
    ) {
        firstPersonList.add(x); firstPersonList.add(y); firstPersonList.add(z)
        firstPersonList.add(sx); firstPersonList.add(sy); firstPersonList.add(sz)
        firstPersonList.add(rxDeg); firstPersonList.add(ryDeg)
        firstPersonList.add(r); firstPersonList.add(g); firstPersonList.add(b)
    }

    private fun buildFirstPersonList() {
        firstPersonList.clear()
        val swing = sin(simulation.swingAnim * PI.toFloat())
        val bob = sin(simulation.walkAnim) * 0.024f
        val hc = simulation.heldItemColor
        val hr = colorRed(hc) / 255f
        val hg = colorGreen(hc) / 255f
        val hb = colorBlue(hc) / 255f

        when (simulation.heldItemCategory) {
            ItemCategory.BLOCK -> {
                pushFirstPersonPart(0.44f - swing * 0.14f, -0.34f + bob - swing * 0.16f, -0.72f, 0.26f, 0.26f, 0.26f, -14f, 24f - swing * 35f, hr, hg, hb)
            }
            ItemCategory.WEAPON -> {
                pushFirstPersonPart(0.42f - swing * 0.14f, -0.36f + bob - swing * 0.16f, -0.68f, 0.07f, 0.18f, 0.07f, -24f - swing * 56f, 16f, 0.46f, 0.30f, 0.16f)
                pushFirstPersonPart(0.42f - swing * 0.14f, -0.14f + bob - swing * 0.16f, -0.74f, 0.10f, 0.38f, 0.04f, -24f - swing * 56f, 16f, hr, hg, hb)
            }
            else -> {
                pushFirstPersonPart(0.42f - swing * 0.12f, -0.34f + bob - swing * 0.15f, -0.68f, 0.06f, 0.32f, 0.06f, -24f - swing * 52f, 18f, 0.48f, 0.32f, 0.18f)
                pushFirstPersonPart(0.42f - swing * 0.12f, -0.18f + bob - swing * 0.15f, -0.72f, 0.19f, 0.12f, 0.07f, -24f - swing * 52f, 18f, hr, hg, hb)
            }
        }
    }

    // Input setters
    fun setMoveInput(x: Float, y: Float) {
        simulation.moveInputX = x.coerceIn(-1f, 1f)
        simulation.moveInputY = y.coerceIn(-1f, 1f)
    }
    fun setJumpPressed(pressed: Boolean) { simulation.jumpPressed = pressed }
    fun setFlyDownPressed(pressed: Boolean) { simulation.flyDownPressed = pressed }
    fun setMiningHeld(held: Boolean) { simulation.isMiningHeld = held }
    fun addLookDelta(dx: Float, dy: Float) { simulation.addLookDelta(dx, dy) }
    fun triggerPrimaryAction() { simulation.triggerPrimaryAction() }
    fun triggerSecondaryAction() { simulation.triggerPlaceOrInteract() }
    fun triggerViewportTap() { simulation.triggerViewportTap() }

    fun selectHotbar(index: Int) {
        selectedHotbarIndex = index.coerceIn(0, 8)
        syncHeldItemToSimulation()
        uiEventCallback("hotbarChanged", selectedHotbarIndex.toString())
    }

    fun getSelectedHotbarIndex(): Int = selectedHotbarIndex

    fun setGameMode(modeName: String) {
        val m = if (modeName == GameMode.CREATIVE.name) GameMode.CREATIVE else GameMode.SURVIVAL
        profile = profile.copy(gameMode = m.name)
        applyProfileToSimulation()
        profileDirty = true
        uiEventCallback("profileChanged", getProfileJson())
    }

    fun toggleCameraMode() {
        val next = !simulation.thirdPersonCamera
        simulation.thirdPersonCamera = next
        profile = profile.copy(thirdPersonCamera = next)
        profileDirty = true
        uiEventCallback("profileChanged", getProfileJson())
    }

    fun toggleFlyMode() {
        val suitTier = GameCatalog.getItem(profile.equippedSuitId)?.suitTier ?: 0
        if (profile.gameMode != GameMode.CREATIVE.name && suitTier < 2) {
            uiEventCallback("toast", "Flight unlocks with Advanced/Nether Suit (Tier 2+) or Creative Mode!")
            return
        }
        simulation.flyMode = !simulation.flyMode
        uiEventCallback("toast", if (simulation.flyMode) "Flight ON" else "Flight OFF")
    }

    fun toggleSprint() {
        val next = !simulation.sprintMode
        simulation.sprintMode = next
        if (next) simulation.sneakMode = false
    }

    fun toggleSneak() {
        val next = !simulation.sneakMode
        simulation.sneakMode = next
        if (next) simulation.sprintMode = false
    }

    fun toggleMusic() {
        val next = !profile.musicEnabled
        profile = profile.copy(musicEnabled = next)
        audioSink.setSettings(next, profile.sfxEnabled)
        profileDirty = true
        uiEventCallback("profileChanged", getProfileJson())
    }

    fun toggleSfx() {
        val next = !profile.sfxEnabled
        profile = profile.copy(sfxEnabled = next)
        audioSink.setSettings(profile.musicEnabled, next)
        profileDirty = true
        uiEventCallback("profileChanged", getProfileJson())
    }

    fun swapOrMergeSlots(fromIdx: Int, toIdx: Int) {
        profile = profile.swapOrMergeSlots(fromIdx, toIdx)
        syncHeldItemToSimulation()
        profileDirty = true
        uiEventCallback("profileChanged", getProfileJson())
    }

    fun moveSlotToHotbar(fromIdx: Int) {
        profile = profile.moveSlotToHotbar(fromIdx)
        syncHeldItemToSimulation()
        profileDirty = true
        uiEventCallback("profileChanged", getProfileJson())
    }

    fun splitStackHalf(slotIdx: Int) {
        profile = profile.splitStackHalf(slotIdx)
        syncHeldItemToSimulation()
        profileDirty = true
        uiEventCallback("profileChanged", getProfileJson())
    }

    fun consolidateInventory() {
        profile = profile.consolidateInventory()
        syncHeldItemToSimulation()
        audioSink.playCraft()
        profileDirty = true
        uiEventCallback("toast", "Sorted & stacked backpack")
        uiEventCallback("profileChanged", getProfileJson())
    }

    fun giveCreativeItem(itemId: String, qty: Int) {
        if (profile.gameMode != GameMode.CREATIVE.name) return
        val maxStack = (GameCatalog.getItem(itemId)?.maxStack ?: 64).coerceIn(1, 64)
        var next = profile
        val cur = next.hotbarSlot(selectedHotbarIndex)
        next = if (cur.isEmpty) next.setSlot(selectedHotbarIndex, InventorySlot(itemId, qty.coerceIn(1, maxStack))) else next.addItem(itemId, qty)
        profile = next
        syncHeldItemToSimulation()
        profileDirty = true
        uiEventCallback("profileChanged", getProfileJson())
    }

    fun equipArmorFromSlot(slotIndex: Int) {
        val p = profile
        val slot = p.slots.getOrNull(slotIndex) ?: return
        if (slot.isEmpty) return
        val item = GameCatalog.getItem(slot.itemId) ?: return
        val armorSlot = item.armorSlot ?: return
        val previousId = when (armorSlot) {
            ArmorSlot.HELMET -> p.helmetId
            ArmorSlot.CHESTPLATE -> p.chestplateId
            ArmorSlot.LEGGINGS -> p.leggingsId
            ArmorSlot.BOOTS -> p.bootsId
        }
        var next = p.consumeFromSlot(slotIndex, 1)
        if (previousId.isNotBlank()) next = next.addItem(previousId, 1)
        next = when (armorSlot) {
            ArmorSlot.HELMET -> next.copy(helmetId = item.id)
            ArmorSlot.CHESTPLATE -> next.copy(chestplateId = item.id)
            ArmorSlot.LEGGINGS -> next.copy(leggingsId = item.id)
            ArmorSlot.BOOTS -> next.copy(bootsId = item.id)
        }
        profile = next
        simulation.armorPoints = next.totalArmorPoints()
        syncHeldItemToSimulation()
        audioSink.playCraft()
        profileDirty = true
        uiEventCallback("toast", "Equipped ${item.name}!")
        uiEventCallback("profileChanged", getProfileJson())
    }

    fun unequipArmor(armorSlotName: String) {
        val armorSlot = ArmorSlot.entries.firstOrNull { it.name == armorSlotName } ?: return
        val p = profile
        val equippedId = when (armorSlot) {
            ArmorSlot.HELMET -> p.helmetId
            ArmorSlot.CHESTPLATE -> p.chestplateId
            ArmorSlot.LEGGINGS -> p.leggingsId
            ArmorSlot.BOOTS -> p.bootsId
        }
        if (equippedId.isBlank()) return
        var next = p.addItem(equippedId, 1)
        next = when (armorSlot) {
            ArmorSlot.HELMET -> next.copy(helmetId = "")
            ArmorSlot.CHESTPLATE -> next.copy(chestplateId = "")
            ArmorSlot.LEGGINGS -> next.copy(leggingsId = "")
            ArmorSlot.BOOTS -> next.copy(bootsId = "")
        }
        profile = next
        simulation.armorPoints = next.totalArmorPoints()
        profileDirty = true
        uiEventCallback("profileChanged", getProfileJson())
    }

    fun equipSuit(suitId: String) {
        val suit = GameCatalog.getItem(suitId) ?: return
        profile = profile.copy(equippedSuitId = suitId)
        applyProfileToSimulation()
        audioSink.playCraft()
        profileDirty = true
        uiEventCallback("toast", "Equipped ${suit.name}!")
        uiEventCallback("profileChanged", getProfileJson())
    }

    fun matchGridRecipeId(grid: Array<String>, gridSize: Int): String {
        val nonEmpty = grid.count { it.isNotBlank() }
        if (nonEmpty == 0) return ""
        val trimmedGrid = trimGrid(grid.toList(), gridSize)
        for (recipe in GameCatalog.recipes) {
            if (recipe.gridSize > gridSize) continue
            if (recipe.pattern.isNotEmpty()) {
                val trimmedPattern = trimPattern(recipe.pattern, recipe.patternKey)
                if (trimmedGrid == trimmedPattern) return recipe.id
            }
        }
        val counts = LinkedHashMap<String, Int>()
        for (id in grid) {
            if (id.isNotBlank()) counts[id] = (counts[id] ?: 0) + 1
        }
        return GameCatalog.recipes.firstOrNull { recipe ->
            recipe.gridSize <= gridSize && recipe.pattern.isEmpty() && recipe.ingredients == counts
        }?.id ?: ""
    }

    private fun trimGrid(grid: List<String>, size: Int): List<List<String>> {
        var minR = size; var maxR = -1; var minC = size; var maxC = -1
        for (r in 0 until size) for (c in 0 until size) {
            if (grid.getOrElse(r * size + c) { "" }.isNotBlank()) {
                if (r < minR) minR = r; if (r > maxR) maxR = r
                if (c < minC) minC = c; if (c > maxC) maxC = c
            }
        }
        if (maxR < minR) return emptyList()
        return (minR..maxR).map { r -> (minC..maxC).map { c -> grid.getOrElse(r * size + c) { "" } } }
    }

    private fun trimPattern(pattern: List<String>, key: Map<Char, String>): List<List<String>> {
        val h = pattern.size
        val w = pattern.maxOfOrNull { it.length } ?: 0
        var minR = h; var maxR = -1; var minC = w; var maxC = -1
        for (r in 0 until h) for (c in 0 until w) {
            val ch = pattern[r].getOrElse(c) { ' ' }
            if (ch != ' ' && key.containsKey(ch)) {
                if (r < minR) minR = r; if (r > maxR) maxR = r
                if (c < minC) minC = c; if (c > maxC) maxC = c
            }
        }
        if (maxR < minR) return emptyList()
        return (minR..maxR).map { r ->
            (minC..maxC).map { c ->
                val ch = pattern[r].getOrElse(c) { ' ' }
                if (ch == ' ') "" else (key[ch] ?: "")
            }
        }
    }

    fun craftFromGrid(grid: Array<String>, gridSize: Int): Boolean {
        val id = matchGridRecipeId(grid, gridSize)
        if (id.isBlank()) return false
        craftRecipe(id)
        return true
    }

    fun craftRecipe(recipeId: String) {
        val recipe = GameCatalog.recipes.firstOrNull { it.id == recipeId } ?: return
        var p = profile
        val isCreative = p.gameMode == GameMode.CREATIVE.name
        if (!isCreative) {
            for ((ingId, reqQty) in recipe.ingredients) {
                if (p.countItem(ingId) < reqQty) {
                    uiEventCallback("toast", "Missing resources for crafting!")
                    return
                }
            }
            for ((ingId, reqQty) in recipe.ingredients) {
                p = p.consumeItem(ingId, reqQty)
            }
        }
        val resultItem = GameCatalog.getItem(recipe.resultItemId)
        val unlocked = p.unlockedPlanets.toMutableSet()
        when (recipe.unlockPlanetUnlockId) {
            "nether_moon" -> unlocked.addAll(listOf("nether", "moon", "mercury", "venus", "mars"))
            "end_outer" -> unlocked.addAll(listOf("jupiter", "saturn", "uranus", "neptune", "end"))
            "sun" -> unlocked.add("sun")
        }
        p = p.copy(unlockedPlanets = unlocked.toList())
        p = if (resultItem?.category == ItemCategory.SUIT) {
            p.copy(equippedSuitId = resultItem.id)
        } else {
            p.addItem(recipe.resultItemId, recipe.resultCount)
        }
        p = awardXpAndCheckMissions(p, 20L)
        profile = p
        applyProfileToSimulation()
        audioSink.playCraft()
        profileDirty = true
        uiEventCallback("toast", "Crafted ${resultItem?.name ?: recipe.resultItemId} x${recipe.resultCount}!")
        uiEventCallback("profileChanged", getProfileJson())
    }

    fun loadSlotToFurnaceInput(slotIndex: Int) {
        val p = profile
        val s = p.slots.getOrNull(slotIndex) ?: return
        if (s.isEmpty) return
        if (GameCatalog.findSmeltingOutput(s.itemId) == null) {
            uiEventCallback("toast", "Item cannot be smelted!")
            return
        }
        val curIn = p.furnaceInput
        if (!curIn.isEmpty && curIn.itemId != s.itemId) {
            uiEventCallback("toast", "Clear Furnace input first!")
            return
        }
        val move = minOf(s.count, (64 - curIn.count).coerceAtLeast(0))
        if (move <= 0) return
        profile = p.consumeFromSlot(slotIndex, move).copy(furnaceInput = InventorySlot(s.itemId, curIn.count + move))
        syncHeldItemToSimulation()
        profileDirty = true
        uiEventCallback("profileChanged", getProfileJson())
    }

    fun loadSlotToFurnaceFuel(slotIndex: Int) {
        val p = profile
        val s = p.slots.getOrNull(slotIndex) ?: return
        if (s.isEmpty) return
        val item = GameCatalog.getItem(s.itemId)
        if (item == null || item.fuelTicks <= 0) {
            uiEventCallback("toast", "Use Coal, Logs, Planks, or Sticks as fuel!")
            return
        }
        val curFuel = p.furnaceFuel
        if (!curFuel.isEmpty && curFuel.itemId != s.itemId) {
            uiEventCallback("toast", "Clear Furnace fuel slot first!")
            return
        }
        val move = minOf(s.count, (64 - curFuel.count).coerceAtLeast(0))
        if (move <= 0) return
        profile = p.consumeFromSlot(slotIndex, move).copy(furnaceFuel = InventorySlot(s.itemId, curFuel.count + move))
        syncHeldItemToSimulation()
        profileDirty = true
        uiEventCallback("profileChanged", getProfileJson())
    }

    fun clearFurnaceInput() {
        val p = profile
        if (p.furnaceInput.isEmpty) return
        profile = p.addItem(p.furnaceInput.itemId, p.furnaceInput.count).copy(furnaceInput = InventorySlot())
        syncHeldItemToSimulation()
        profileDirty = true
        uiEventCallback("profileChanged", getProfileJson())
    }

    fun clearFurnaceFuel() {
        val p = profile
        if (p.furnaceFuel.isEmpty) return
        profile = p.addItem(p.furnaceFuel.itemId, p.furnaceFuel.count).copy(furnaceFuel = InventorySlot())
        syncHeldItemToSimulation()
        profileDirty = true
        uiEventCallback("profileChanged", getProfileJson())
    }

    fun collectFurnaceOutput() {
        val p = profile
        if (p.furnaceOutput.isEmpty) return
        profile = p.addItem(p.furnaceOutput.itemId, p.furnaceOutput.count).copy(furnaceOutput = InventorySlot())
        syncHeldItemToSimulation()
        audioSink.playCraft()
        profileDirty = true
        uiEventCallback("profileChanged", getProfileJson())
    }

    fun smeltFurnace(smeltAll: Boolean) {
        var p = profile
        val input = p.furnaceInput
        val fuel = p.furnaceFuel
        if (input.isEmpty) { uiEventCallback("toast", "Add Raw Ore, Sand, Cobble, or Raw Meat first!"); return }
        val recipe = GameCatalog.findSmeltingOutput(input.itemId)
        if (recipe == null) { uiEventCallback("toast", "Cannot smelt that item!"); return }
        if (fuel.isEmpty) { uiEventCallback("toast", "Add Coal or Wood Fuel!"); return }
        val curOut = p.furnaceOutput
        if (!curOut.isEmpty && curOut.itemId != recipe.outputId) { uiEventCallback("toast", "Collect existing Furnace output first!"); return }

        val fuelPower = (GameCatalog.getItem(fuel.itemId)?.fuelTicks ?: 1).coerceAtLeast(1)
        val maxByOutSpace = (64 - curOut.count) / recipe.outputCount
        val maxByFuel = fuel.count * fuelPower
        val targetCount = if (smeltAll) minOf(input.count, maxByOutSpace, maxByFuel) else minOf(1, input.count, maxByOutSpace, maxByFuel)
        if (targetCount <= 0) { uiEventCallback("toast", "Output slot full or out of fuel!"); return }

        val fuelNeeded = (targetCount + fuelPower - 1) / fuelPower
        val remIn = input.count - targetCount
        val remFuel = fuel.count - fuelNeeded
        val baseOutput = targetCount * recipe.outputCount
        val overclockBonus = if (p.furnaceUpgradeLevel > 0) ((targetCount * p.furnaceUpgradeLevel) + 2) / 4 else 0
        val producedCount = (baseOutput + overclockBonus).coerceAtMost((64 - curOut.count).coerceAtLeast(baseOutput))
        val nextOutCount = (curOut.count + producedCount).coerceAtMost(64)

        p = p.copy(
            furnaceInput = if (remIn <= 0) InventorySlot() else input.copy(count = remIn),
            furnaceFuel = if (remFuel <= 0) InventorySlot() else fuel.copy(count = remFuel),
            furnaceOutput = InventorySlot(recipe.outputId, nextOutCount)
        )
        val gainedXp = (recipe.xpReward * targetCount * (1f + p.furnaceUpgradeLevel * 0.25f)).roundToInt().toLong()
        p = awardXpAndCheckMissions(p, gainedXp)
        profile = p
        audioSink.playCraft()
        profileDirty = true
        uiEventCallback("toast", "Smelted ${GameCatalog.getItem(recipe.outputId)?.name ?: recipe.outputId} x$producedCount!")
        uiEventCallback("profileChanged", getProfileJson())
    }

    fun upgradeTrack(trackId: String) {
        val track = UpgradeTrack.entries.firstOrNull { it.id == trackId } ?: return
        var p = profile
        val cur = p.upgradeLevelOf(track)
        if (cur >= CommanderProfile.MAX_UPGRADE_LEVEL) { uiEventCallback("toast", "${track.title} is MAX Level!"); return }
        val isCreative = p.gameMode == GameMode.CREATIVE.name
        val xpCost = track.xpCostForNextLevel(cur)
        val matCosts = track.materialCostsForNextLevel(cur)
        if (!isCreative) {
            if (p.xp < xpCost) { uiEventCallback("toast", "Need $xpCost XP (you have ${p.xp})!"); return }
            for ((itemId, req) in matCosts) {
                if (p.countItem(itemId) < req) {
                    val name = GameCatalog.getItem(itemId)?.name ?: itemId
                    uiEventCallback("toast", "Need $name x$req!")
                    return
                }
            }
            for ((itemId, req) in matCosts) p = p.consumeItem(itemId, req)
            p = p.copy(xp = (p.xp - xpCost).coerceAtLeast(0L))
        }
        p = p.withUpgradeLevel(track, cur + 1)
        val newMaxHp = p.effectiveMaxHealth()
        val boostedHp = if (track == UpgradeTrack.ARMOR) (p.health + 2L).coerceIn(1L, newMaxHp) else p.health.coerceIn(1L, newMaxHp)
        p = awardXpAndCheckMissions(p.copy(maxHealth = newMaxHp, health = boostedHp), 0L)
        profile = p
        applyProfileToSimulation()
        audioSink.playLevelUp()
        profileDirty = true
        uiEventCallback("toast", "Upgraded ${track.title} to Lv.${cur + 1}!")
        uiEventCallback("profileChanged", getProfileJson())
    }

    fun eatHeldItem() {
        val p = profile
        val slot = p.hotbarSlot(selectedHotbarIndex)
        if (slot.isEmpty) return
        val item = GameCatalog.getItem(slot.itemId) ?: return
        if (item.category != ItemCategory.FOOD) return
        val maxHp = p.effectiveMaxHealth()
        if (p.gameMode == GameMode.SURVIVAL.name && p.hunger >= 20L && p.health >= maxHp) {
            uiEventCallback("toast", "Hunger & Health are already full!")
            return
        }
        val newHunger = (p.hunger + item.foodRestore).coerceIn(0L, 20L)
        val newHealth = (p.health + item.healRestore).coerceIn(1L, maxHp)
        var next = if (p.gameMode == GameMode.CREATIVE.name) p else p.consumeFromSlot(selectedHotbarIndex, 1)
        next = next.copy(hunger = newHunger, maxHealth = maxHp, health = newHealth)
        profile = next
        simulation.hunger = newHunger.toInt()
        simulation.maxHealth = maxHp.toInt().coerceIn(20, 40)
        simulation.health = newHealth.toInt()
        syncHeldItemToSimulation()
        audioSink.playCraft()
        profileDirty = true
        uiEventCallback("toast", "Ate ${item.name} (+${item.foodRestore} Hunger)")
        uiEventCallback("profileChanged", getProfileJson())
    }

    fun depositSlotToChest(invSlotIdx: Int) {
        val p = profile
        val src = p.slots.getOrNull(invSlotIdx) ?: return
        if (src.isEmpty) return
        val maxStack = (GameCatalog.getItem(src.itemId)?.maxStack ?: 64).coerceIn(1, 64)
        val chest = CommanderProfile.normalizeSlots(p.chestSlots, CommanderProfile.CHEST_SLOTS).toMutableList()
        var rem = src.count
        if (maxStack > 1) {
            for (i in chest.indices) {
                if (rem <= 0) break
                val c = chest[i]
                if (!c.isEmpty && c.itemId == src.itemId && c.count < maxStack) {
                    val add = minOf(rem, maxStack - c.count)
                    chest[i] = c.copy(count = c.count + add)
                    rem -= add
                }
            }
        }
        for (i in chest.indices) {
            if (rem <= 0) break
            if (chest[i].isEmpty) {
                val add = minOf(rem, maxStack)
                chest[i] = InventorySlot(src.itemId, add)
                rem -= add
            }
        }
        val moved = src.count - rem
        if (moved <= 0) { uiEventCallback("toast", "Chest is full!"); return }
        profile = p.consumeFromSlot(invSlotIdx, moved).copy(chestSlots = chest)
        syncHeldItemToSimulation()
        profileDirty = true
        uiEventCallback("profileChanged", getProfileJson())
    }

    fun depositAllBackpackToChest() {
        var p = profile
        var movedAny = false
        for (idx in CommanderProfile.HOTBAR_SLOTS until CommanderProfile.TOTAL_SLOTS) {
            val src = p.slots.getOrNull(idx) ?: continue
            if (src.isEmpty) continue
            val maxStack = (GameCatalog.getItem(src.itemId)?.maxStack ?: 64).coerceIn(1, 64)
            val chest = CommanderProfile.normalizeSlots(p.chestSlots, CommanderProfile.CHEST_SLOTS).toMutableList()
            var rem = src.count
            if (maxStack > 1) {
                for (i in chest.indices) {
                    if (rem <= 0) break
                    val c = chest[i]
                    if (!c.isEmpty && c.itemId == src.itemId && c.count < maxStack) {
                        val add = minOf(rem, maxStack - c.count)
                        chest[i] = c.copy(count = c.count + add)
                        rem -= add
                    }
                }
            }
            for (i in chest.indices) {
                if (rem <= 0) break
                if (chest[i].isEmpty) {
                    val add = minOf(rem, maxStack)
                    chest[i] = InventorySlot(src.itemId, add)
                    rem -= add
                }
            }
            val moved = src.count - rem
            if (moved > 0) {
                movedAny = true
                p = p.consumeFromSlot(idx, moved).copy(chestSlots = chest)
            }
        }
        if (!movedAny) { uiEventCallback("toast", "Backpack empty or chest is full!"); return }
        profile = p
        syncHeldItemToSimulation()
        audioSink.playCraft()
        profileDirty = true
        uiEventCallback("toast", "Stored backpack resources in Chest!")
        uiEventCallback("profileChanged", getProfileJson())
    }

    fun withdrawChestSlot(chestSlotIdx: Int) {
        val p = profile
        val chest = CommanderProfile.normalizeSlots(p.chestSlots, CommanderProfile.CHEST_SLOTS).toMutableList()
        val src = chest.getOrNull(chestSlotIdx) ?: return
        if (src.isEmpty) return
        chest[chestSlotIdx] = InventorySlot()
        profile = p.addItem(src.itemId, src.count).copy(chestSlots = chest)
        syncHeldItemToSimulation()
        profileDirty = true
        uiEventCallback("profileChanged", getProfileJson())
    }

    fun canTravelToPlanet(planetId: String): Boolean {
        val p = profile
        val isCreative = p.gameMode == GameMode.CREATIVE.name
        if (!isCreative && planetId !in p.unlockedPlanets) {
            val target = GameCatalog.getPlanet(planetId)
            uiEventCallback("toast", "Locked! Craft ${GameCatalog.getItem(target.unlockKeyItemId ?: "")?.name ?: "Portal Key"} first.")
            return false
        }
        val suitTier = GameCatalog.getItem(p.equippedSuitId)?.suitTier ?: 0
        if (!isCreative && planetId == "sun" && suitTier < 3) {
            uiEventCallback("toast", "Starforged Suit (Tier 3+) recommended to land on The Sun!")
            return false
        }
        return true
    }

    fun setActivePlanet(planetId: String) {
        audioSink.playRocketLaunch()
        profile = profile.copy(activePlanetId = planetId)
        profileDirty = true
        uiEventCallback("profileChanged", getProfileJson())
    }

    fun summonBoss() { simulation.summonPlanetaryBoss() }
    fun summonVerityWarden() { simulation.summonVerityWarden() }
    fun summonEnderPokemon(dexNumber: Int) { simulation.summonEnderPokemonMember(dexNumber) }

    fun isProfileDirty(): Boolean = profileDirty
    fun isWorldDirty(): Boolean = worldDirty
    fun clearDirtyFlags() { profileDirty = false; worldDirty = false }

    fun getWorldSeed(): Double = world.seed.toDouble()
    fun getActivePlanetId(): String = world.planet.id
    fun getWorldDeltaKeys(): Array<String> = world.deltas.keys.toTypedArray()
    fun getWorldDeltaValues(): Array<Int> = world.deltas.values.map { it.toInt() }.toTypedArray()

    fun getProfileJson(): String {
        val p = profile
        val sb = StringBuilder(2048)
        sb.append("{")
        sb.append("\"commanderName\":\"${escapeJson(p.commanderName)}\",")
        sb.append("\"gameMode\":\"${escapeJson(p.gameMode)}\",")
        sb.append("\"activePlanetId\":\"${escapeJson(p.activePlanetId)}\",")
        sb.append("\"equippedSuitId\":\"${escapeJson(p.equippedSuitId)}\",")
        sb.append("\"equippedToolId\":\"${escapeJson(p.equippedToolId)}\",")
        sb.append("\"xp\":${p.xp},")
        sb.append("\"level\":${p.level},")
        sb.append("\"health\":${p.health},")
        sb.append("\"maxHealth\":${p.maxHealth},")
        sb.append("\"effectiveMaxHealth\":${p.effectiveMaxHealth()},")
        sb.append("\"effectiveMaxOxygen\":${p.effectiveMaxOxygen()},")
        sb.append("\"armorPoints\":${p.totalArmorPoints()},")
        sb.append("\"hunger\":${p.hunger},")
        sb.append("\"helmetId\":\"${escapeJson(p.helmetId)}\",")
        sb.append("\"chestplateId\":\"${escapeJson(p.chestplateId)}\",")
        sb.append("\"leggingsId\":\"${escapeJson(p.leggingsId)}\",")
        sb.append("\"bootsId\":\"${escapeJson(p.bootsId)}\",")
        sb.append("\"unlockedPlanetsCsv\":\"${escapeJson(com.example.data.ProfileCodec.encodeCsv(p.unlockedPlanets))}\",")
        sb.append("\"defeatedBossesCsv\":\"${escapeJson(com.example.data.ProfileCodec.encodeCsv(p.defeatedBosses))}\",")
        sb.append("\"completedMissionsCsv\":\"${escapeJson(com.example.data.ProfileCodec.encodeCsv(p.completedMissions))}\",")
        sb.append("\"unlockedAchievementsCsv\":\"${escapeJson(com.example.data.ProfileCodec.encodeCsv(p.unlockedAchievements))}\",")
        sb.append("\"slotsEncoded\":\"${escapeJson(com.example.data.ProfileCodec.encodeSlots(p.slots))}\",")
        sb.append("\"chestEncoded\":\"${escapeJson(com.example.data.ProfileCodec.encodeSlots(p.chestSlots))}\",")
        sb.append("\"furnaceInEncoded\":\"${escapeJson(com.example.data.ProfileCodec.encodeSlots(listOf(p.furnaceInput)))}\",")
        sb.append("\"furnaceFuelEncoded\":\"${escapeJson(com.example.data.ProfileCodec.encodeSlots(listOf(p.furnaceFuel)))}\",")
        sb.append("\"furnaceOutEncoded\":\"${escapeJson(com.example.data.ProfileCodec.encodeSlots(listOf(p.furnaceOutput)))}\",")
        sb.append("\"musicEnabled\":${p.musicEnabled},")
        sb.append("\"sfxEnabled\":${p.sfxEnabled},")
        sb.append("\"thirdPersonCamera\":${p.thirdPersonCamera},")
        sb.append("\"pickaxeUpgrade\":${p.pickaxeUpgradeLevel},")
        sb.append("\"weaponUpgrade\":${p.weaponUpgradeLevel},")
        sb.append("\"armorUpgrade\":${p.armorUpgradeLevel},")
        sb.append("\"suitUpgrade\":${p.suitUpgradeLevel},")
        sb.append("\"furnaceUpgrade\":${p.furnaceUpgradeLevel},")
        sb.append("\"selectedHotbarIndex\":$selectedHotbarIndex")
        sb.append("}")
        return sb.toString()
    }

    private fun applyProfileToSimulation() {
        val p = profile
        val suit = GameCatalog.getItem(p.equippedSuitId)
        val maxHp = p.effectiveMaxHealth().toInt().coerceIn(20, 40)
        simulation.gameMode = if (p.gameMode == GameMode.CREATIVE.name) GameMode.CREATIVE else GameMode.SURVIVAL
        simulation.maxHealth = maxHp
        simulation.health = p.health.toInt().coerceIn(1, maxHp)
        simulation.hunger = p.hunger.toInt().coerceIn(0, 20)
        simulation.maxOxygen = p.effectiveMaxOxygen()
        simulation.armorPoints = p.totalArmorPoints()
        simulation.suitTier = suit?.suitTier ?: 0
        simulation.suitColor = suit?.colorArgb ?: 0xFF38BDF8.toInt()
        simulation.moveSpeedBonusMultiplier = 1f + p.suitUpgradeLevel.coerceIn(0, CommanderProfile.MAX_UPGRADE_LEVEL) * 0.08f
        simulation.thirdPersonCamera = p.thirdPersonCamera
        syncHeldItemToSimulation()
    }

    private fun syncHeldItemToSimulation() {
        val p = profile
        val slot = p.hotbarSlot(selectedHotbarIndex)
        val combatBonus = p.upgradeLevelOf(UpgradeTrack.COMBAT) * 3
        val miningMult = 1f + p.upgradeLevelOf(UpgradeTrack.MINING) * 0.25f
        simulation.fortuneBonusChance = p.upgradeLevelOf(UpgradeTrack.MINING) * 0.12f
        simulation.attackCooldownMultiplier = (1f - p.upgradeLevelOf(UpgradeTrack.COMBAT) * 0.10f).coerceIn(0.45f, 1.0f)

        if (slot.isEmpty) {
            simulation.heldItemId = ""
            simulation.heldItemCategory = ItemCategory.MATERIAL
            simulation.heldItemColor = 0xFFD8A878.toInt()
            simulation.selectedBlock = null
            simulation.equippedToolType = ToolType.NONE
            simulation.equippedToolTier = 0
            simulation.miningPower = 1.15f * miningMult
            simulation.attackDamage = 2 + combatBonus
            return
        }
        val item = GameCatalog.getItem(slot.itemId) ?: return
        simulation.heldItemId = item.id
        simulation.heldItemCategory = item.category
        simulation.heldItemColor = item.colorArgb
        simulation.selectedBlock = item.blockType
        if (item.category == ItemCategory.TOOL || item.category == ItemCategory.WEAPON) {
            simulation.equippedToolType = item.toolType
            simulation.equippedToolTier = item.toolTier
            simulation.miningPower = item.miningPower * miningMult
            simulation.attackDamage = item.attackDamage + combatBonus
        } else {
            simulation.equippedToolType = ToolType.NONE
            simulation.equippedToolTier = 0
            simulation.miningPower = 1.15f * miningMult
            simulation.attackDamage = 2 + combatBonus
        }
    }

    private fun awardXpAndCheckMissions(base: CommanderProfile, gainedXp: Long): CommanderProfile {
        val totalXp = base.xp + gainedXp
        val newLevel = (1L + totalXp / 100L).coerceIn(1L, 999L)
        if (newLevel > base.level) {
            audioSink.playLevelUp()
            uiEventCallback("toast", "Level Up! Level $newLevel")
        }
        val completed = base.completedMissions.toMutableSet()
        var bonusXp = 0L
        for (m in GameCatalog.missions) {
            if (m.id !in completed && m.checkCompleted(base)) {
                completed.add(m.id)
                bonusXp += m.rewardXp
                uiEventCallback("toast", "Advancement: ${m.title} (+${m.rewardXp} XP)")
            }
        }
        val finalXp = totalXp + bonusXp
        val finalLevel = (1L + finalXp / 100L).coerceIn(1L, 999L)
        val achievements = base.unlockedAchievements.toMutableSet()
        if (base.defeatedBosses.isNotEmpty()) achievements.add("Monster Hunter")
        if ("nether" in base.unlockedPlanets) achievements.add("Into Fire")
        if ("boss_end" in base.defeatedBosses) achievements.add("Free the End")
        if ("boss_sun" in base.defeatedBosses) achievements.add("Solar Sovereign")

        return base.copy(
            xp = finalXp,
            level = finalLevel,
            completedMissions = completed.toList(),
            unlockedAchievements = achievements.toList()
        )
    }

    private fun buildHudAndAtmosJson(h: HudSnapshot, a: com.example.engine.AtmosphereState): String {
        val sb = StringBuilder(512)
        sb.append("{\"hud\":{")
        sb.append("\"health\":${h.health},\"maxHealth\":${h.maxHealth},\"hunger\":${h.hunger},")
        sb.append("\"oxygen\":${h.oxygen},\"maxOxygen\":${h.maxOxygen},\"armorPoints\":${h.armorPoints},")
        sb.append("\"isSubmerged\":${h.isSubmerged},\"oxygenDraining\":${h.oxygenDraining},")
        sb.append("\"activeBossName\":${h.activeBossName?.let { "\"${escapeJson(it)}\"" } ?: "null"},")
        sb.append("\"activeBossTitle\":${h.activeBossTitle?.let { "\"${escapeJson(it)}\"" } ?: "null"},")
        sb.append("\"activeBossHp\":${h.activeBossHp},\"activeBossMaxHp\":${h.activeBossMaxHp},")
        sb.append("\"bossAbilityBanner\":${h.bossAbilityBanner?.let { "\"${escapeJson(it)}\"" } ?: "null"},")
        sb.append("\"targetBlockName\":${h.targetBlockName?.let { "\"${escapeJson(it)}\"" } ?: "null"},")
        sb.append("\"miningProgress\":${h.miningProgress},\"nearLaunchpad\":${h.nearLaunchpad},\"nearChest\":${h.nearChest},")
        sb.append("\"hazardActive\":${h.hazardActive},\"dayTimeNormalized\":${h.dayTimeNormalized},")
        sb.append("\"dayPhaseLabel\":\"${escapeJson(h.dayPhaseLabel)}\",\"isNight\":${h.isNight},")
        sb.append("\"biomeName\":\"${escapeJson(h.biomeName)}\",")
        sb.append("\"playerX\":${h.playerX},\"playerY\":${h.playerY},\"playerZ\":${h.playerZ},")
        sb.append("\"flyMode\":${simulation.flyMode},\"sprintMode\":${simulation.sprintMode},\"sneakMode\":${simulation.sneakMode},\"thirdPerson\":${simulation.thirdPersonCamera}")
        sb.append("},\"atmos\":{")
        sb.append("\"skyTop\":[${a.skyTopR},${a.skyTopG},${a.skyTopB}],")
        sb.append("\"skyHorizon\":[${a.skyHorizonR},${a.skyHorizonG},${a.skyHorizonB}],")
        sb.append("\"fog\":[${a.fogR},${a.fogG},${a.fogB}],")
        sb.append("\"ambient\":[${a.ambientR},${a.ambientG},${a.ambientB}],")
        sb.append("\"glow\":[${a.glowR},${a.glowG},${a.glowB}],")
        sb.append("\"glowStrength\":${a.glowStrength},")
        sb.append("\"sunColor\":[${a.sunColorR},${a.sunColorG},${a.sunColorB}],")
        sb.append("\"starAlpha\":${a.starAlpha},")
        sb.append("\"sunDir\":[${a.sunDirX},${a.sunDirY},${a.sunDirZ}],")
        sb.append("\"lightDir\":[${a.lightDirX},${a.lightDirY},${a.lightDirZ}],")
        sb.append("\"fogDensity\":${world.planet.fogDensity}")
        sb.append("}}")
        return sb.toString()
    }
}
