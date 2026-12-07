@file:OptIn(kotlin.js.ExperimentalJsExport::class)

package com.example.web

import com.example.argbColor
import com.example.audio.CosmoAudioSink
import com.example.colorAlpha
import com.example.colorBlue
import com.example.colorGreen
import com.example.colorRed
import com.example.data.ArmorSlot
import com.example.data.BlockType
import com.example.data.CUSTOM_CHARACTER_ID
import com.example.data.CharacterAccessoryKind
import com.example.data.CharacterCatalog
import com.example.data.CommanderProfile
import com.example.data.CraftingRecipe
import com.example.data.CustomCharacterConfig
import com.example.data.CustomFaceStyle
import com.example.data.CustomHairStyle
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
import kotlin.math.cos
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
            sb.append("\"magazineSize\":${item.magazineSize},")
            sb.append("\"ammoItemId\":\"${escapeJson(item.ammoItemId ?: "")}\",")
            sb.append("\"isThrowable\":${item.isThrowable},")
            sb.append("\"fireRateSeconds\":${item.fireRateSeconds},")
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

    fun getCustomCharacterPresetsJson(): String {
        val sb = StringBuilder(2048)
        fun appendPresets(key: String, list: List<Pair<String, Int>>) {
            sb.append("\"$key\":[")
            list.forEachIndexed { idx, (label, argb) ->
                if (idx > 0) sb.append(',')
                sb.append("{\"label\":\"${escapeJson(label)}\",\"hex\":\"${argbToCssHex(argb)}\",\"argb\":$argb}")
            }
            sb.append("]")
        }
        sb.append("{")
        appendPresets("skinPresets", CustomCharacterConfig.skinPresets); sb.append(',')
        appendPresets("hairPresets", CustomCharacterConfig.hairPresets); sb.append(',')
        appendPresets("eyePresets", CustomCharacterConfig.eyePresets); sb.append(',')
        appendPresets("outfitPresets", CustomCharacterConfig.outfitPresets); sb.append(',')
        sb.append("\"hairStyles\":[")
        CustomHairStyle.entries.forEachIndexed { idx, s ->
            if (idx > 0) sb.append(',')
            sb.append("{\"id\":\"${s.id}\",\"label\":\"${escapeJson(s.label)}\"}")
        }
        sb.append("],\"faceStyles\":[")
        CustomFaceStyle.entries.forEachIndexed { idx, f ->
            if (idx > 0) sb.append(',')
            sb.append("{\"id\":\"${f.id}\",\"label\":\"${escapeJson(f.label)}\"}")
        }
        sb.append("],\"accessories\":[")
        CustomCharacterConfig.selectableAccessories.forEachIndexed { idx, (acc, label) ->
            if (idx > 0) sb.append(',')
            sb.append("{\"id\":\"${acc.name}\",\"label\":\"${escapeJson(label)}\"}")
        }
        sb.append("]}")
        return sb.toString()
    }

    fun getBlockAtlasWidth(): Int = VoxelTextureAtlas.ATLAS_WIDTH
    fun getBlockAtlasHeight(): Int = VoxelTextureAtlas.ATLAS_HEIGHT
    fun getBlockAtlasRgba(): ByteArray = VoxelTextureAtlas.buildAtlasRgbaBytes()

    fun getItemAtlasWidth(): Int = ItemIconPixels.ATLAS_WIDTH
    fun getItemAtlasHeight(): Int = ItemIconPixels.ATLAS_HEIGHT
    fun getItemAtlasRgba(): ByteArray = ItemIconPixels.buildItemAtlasRgbaBytes()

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

    fun getCharactersCatalogJson(): String {
        val sb = StringBuilder(12288)
        sb.append("[")
        val emptyProfile = CommanderProfile()
        CharacterCatalog.characters.forEachIndexed { idx, ch ->
            if (idx > 0) sb.append(',')
            val m = ch.model
            val req = ch.progressProvider(emptyProfile).requirementLabel
            val cooldownSec = when (ch.id) {
                "phantom" -> 16
                "zenith" -> 14
                else -> 0
            }
            sb.append("{")
            sb.append("\"id\":\"${escapeJson(ch.id)}\",")
            sb.append("\"number\":${ch.order},")
            sb.append("\"name\":\"${escapeJson(ch.name)}\",")
            sb.append("\"title\":\"${escapeJson(ch.title)}\",")
            sb.append("\"description\":\"${escapeJson(ch.bio)}\",")
            sb.append("\"category\":\"${ch.category.name}\",")
            sb.append("\"categoryLabel\":\"${escapeJson(ch.category.label)}\",")
            sb.append("\"rarity\":\"${ch.rarity.name}\",")
            sb.append("\"rarityLabel\":\"${escapeJson(ch.rarity.label)}\",")
            sb.append("\"unlockedByDefault\":${ch.starterUnlocked},")
            sb.append("\"unlockSummary\":\"${escapeJson(req)}\",")
            sb.append("\"passivePerkTitle\":\"${escapeJson(ch.abilityName)}\",")
            sb.append("\"passivePerkSummary\":\"${escapeJson(ch.abilityDescription)}\",")
            sb.append("\"activeAbilityTitle\":\"${escapeJson(ch.abilityName)}\",")
            sb.append("\"activeAbilitySummary\":\"${escapeJson(ch.abilityDescription)}\",")
            sb.append("\"abilityCooldownSec\":$cooldownSec,")
            sb.append("\"hasActiveAbility\":${ch.hasActiveAbility},")
            sb.append("\"primaryHex\":\"${argbToCssHex(m.primaryArgb)}\",")
            sb.append("\"secondaryHex\":\"${argbToCssHex(m.secondaryArgb)}\",")
            sb.append("\"accentHex\":\"${argbToCssHex(m.accentArgb)}\",")
            sb.append("\"visorHex\":\"${argbToCssHex(m.accentArgb)}\",")
            sb.append("\"skinHex\":\"${argbToCssHex(m.skinArgb)}\",")
            sb.append("\"hairHex\":\"${argbToCssHex(m.secondaryArgb)}\",")
            sb.append("\"accessory\":\"${m.accessory.name}\"")
            sb.append("}")
        }
        sb.append("]")
        return sb.toString()
    }

    fun getCharacterPreviewParts(
        characterId: String,
        animTimeSec: Float,
        animMode: String,
        yawRad: Float,
        customEncoded: String = ""
    ): FloatArray {
        val mode = when (animMode.uppercase()) {
            "WALK", "RUN", "JUMP", "INTERACT", "IDLE" -> animMode.uppercase()
            else -> "IDLE"
        }
        val customConfig = if (customEncoded.isNotBlank()) CustomCharacterConfig.decode(customEncoded) else null
        val parts = MobModelRenderer.buildCharacterPreviewParts(characterId, animTimeSec, mode, yawRad, customConfig)
        val out = FloatArray(parts.size * 20)
        parts.forEachIndexed { idx, p ->
            val off = idx * 20
            val textured = if (p.bodyTileId >= 0) 1f else 0f
            out[off + 0] = textured
            out[off + 1] = p.x
            out[off + 2] = p.y
            out[off + 3] = p.z
            out[off + 4] = p.sx
            out[off + 5] = p.sy
            out[off + 6] = p.sz
            out[off + 7] = p.yawRad
            out[off + 8] = p.r
            out[off + 9] = p.g
            out[off + 10] = p.b
            out[off + 11] = if (p.unlit) 1f else 0f
            if (p.bodyTileId >= 0) {
                val br = MobTextureAtlas.tileRect(p.bodyTileId)
                val fr = MobTextureAtlas.tileRect(if (p.frontTileId >= 0) p.frontTileId else p.bodyTileId)
                out[off + 12] = br.u0; out[off + 13] = br.v0; out[off + 14] = br.u1; out[off + 15] = br.v1
                out[off + 16] = fr.u0; out[off + 17] = fr.v0; out[off + 18] = fr.u1; out[off + 19] = fr.v1
            }
        }
        return out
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
        override fun playBlaster() = audioCallback("blaster", 0, false)
        override fun playReload() = audioCallback("reload", 0, false)
        override fun playThrow() = audioCallback("throw", 0, false)
        override fun playBottleBreak() = audioCallback("bottleBreak", 0, false)
        override fun playCartoonBonk() = audioCallback("cartoonBonk", 0, false)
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
                if ("NETHER_STAR" in loot) {
                    bosses.add("boss_wither")
                } else {
                    bosses.add(world.planet.boss.id)
                }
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

        override fun onWitherBossDefeated() {
            var p = profile
            val achievements = p.unlockedAchievements.toMutableSet()
            achievements.add("Withering Heights")
            p = awardXpAndCheckMissions(p.copy(unlockedAchievements = achievements.toList()), 0L)
            profile = p
            profileDirty = true
            uiEventCallback("toast", "The Wither defeated! Claimed the Nether Star!")
            uiEventCallback("profileChanged", getProfileJson())
        }

        override fun onActivateEndPortal() {
            if (!GameSimulation.isEndPortalPlanetAllowed(world.planet.id)) {
                uiEventCallback("toast", "End Portal only activates on The Sun!")
                return
            }
            var p = profile
            val unlocked = p.unlockedPlanets.toMutableSet()
            unlocked.add("end")
            p = p.copy(unlockedPlanets = unlocked.toList())
            profile = p
            profileDirty = true
            uiEventCallback("toast", "Sun End Portal ignited! Entering The End...")
            uiEventCallback("profileChanged", getProfileJson())
            uiEventCallback("activateEndPortal", "end")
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

        override fun onConsumeItem(itemId: String, qty: Int): Boolean {
            if (profile.gameMode == GameMode.CREATIVE.name) return true
            if (profile.countItem(itemId) < qty.toLong()) return false
            profile = profile.consumeItem(itemId, qty)
            syncHeldItemToSimulation()
            profileDirty = true
            uiEventCallback("profileChanged", getProfileJson())
            return true
        }

        override fun onConsumeSelectedSlot(qty: Int) {
            if (profile.gameMode == GameMode.CREATIVE.name) return
            profile = profile.consumeFromSlot(selectedHotbarIndex, qty)
            syncHeldItemToSimulation()
            profileDirty = true
            uiEventCallback("profileChanged", getProfileJson())
        }

        override fun onWeaponToast(message: String) {
            uiEventCallback("toast", message)
        }

        override fun onUseSpecialHeldItem() {
            useSpecialHeldItem()
        }
    }

    private var world: PlanetWorld = PlanetWorld(GameCatalog.getPlanet(profile.activePlanetId), 133742L)
    private var simulation: GameSimulation = GameSimulation(world, audioSink, simCallbacks, profile)
    private val camera = Camera3D()
    private val builtChunkVersions = HashMap<Long, Boolean>()
    private var lastHud: HudSnapshot = simulation.step(0.016f)

    // Pre-allocated flat arrays for high-speed WebGL frame transfer
    // RenderEntity tuple: [kind(0=cube,1=texCube), x, y, z, sx, sy, sz, yaw, r, g, b, unlit, bodyU0, bodyV0, bodyU1, bodyV1, frontU0, frontV0, frontU1, frontV1] (20 floats)
    private val entityCubeList = ArrayList<Float>(1024)
    private val throwableCubeList = ArrayList<Float>(256)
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
        deltaValues: Array<Int>,
        selectedCharacterId: String = CharacterCatalog.DEFAULT_CHARACTER_ID,
        unlockedCharactersCsv: String = "",
        graphicsQuality: String = "MEDIUM",
        musicVolume: Float = 0.70f,
        sfxVolume: Float = 0.85f,
        lookSensitivity: Float = 1.0f,
        touchControlsEnabled: Boolean = true,
        customCharacterEncoded: String = ""
    ) {
        val slots = com.example.data.ProfileCodec.decodeSlots(slotsEncoded, CommanderProfile.TOTAL_SLOTS)
        val chest = com.example.data.ProfileCodec.decodeSlots(chestEncoded, CommanderProfile.CHEST_SLOTS)
        val fIn = com.example.data.ProfileCodec.decodeSlots(furnaceInEncoded, 1).firstOrNull() ?: InventorySlot()
        val fFuel = com.example.data.ProfileCodec.decodeSlots(furnaceFuelEncoded, 1).firstOrNull() ?: InventorySlot()
        val fOut = com.example.data.ProfileCodec.decodeSlots(furnaceOutEncoded, 1).firstOrNull() ?: InventorySlot()
        val decodedUnlockedChars = com.example.data.ProfileCodec.decodeCsv(unlockedCharactersCsv)
            .ifEmpty { CharacterCatalog.STARTER_IDS }
        val normalizedCharId = CharacterCatalog.normalizeSelectedCharacter(selectedCharacterId, decodedUnlockedChars)

        val baseProfile = CommanderProfile(
            commanderName = commanderName.ifBlank { "Steve" },
            gameMode = if (gameMode == GameMode.CREATIVE.name) GameMode.CREATIVE.name else GameMode.SURVIVAL.name,
            activePlanetId = activePlanetId.ifBlank { "earth" },
            equippedSuitId = equippedSuitId.ifBlank { "suit_basic" },
            equippedToolId = equippedToolId.ifBlank { "tool_wood_pick" },
            xp = xp.toLong(),
            level = level.toLong().coerceAtLeast(1L),
            health = health.toLong().coerceIn(1L, 48L),
            maxHealth = maxHealth.toLong().coerceIn(20L, 48L),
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
            furnaceUpgradeLevel = furnaceUpgrade.coerceIn(0, 5),
            selectedCharacterId = normalizedCharId,
            unlockedCharacters = decodedUnlockedChars,
            customCharacterEncoded = customCharacterEncoded,
            graphicsQuality = graphicsQuality.ifBlank { "MEDIUM" },
            musicVolume = musicVolume.coerceIn(0f, 1f),
            sfxVolume = sfxVolume.coerceIn(0f, 1f),
            lookSensitivity = lookSensitivity.coerceIn(0.25f, 3.0f),
            touchControlsEnabled = touchControlsEnabled
        )
        profile = baseProfile.withEvaluatedCharacterUnlocks()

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
    fun getThrowablePartsBuffer(): FloatArray = throwableCubeList.toFloatArray()

    // First-person held item batch: same 20 floats per cube, drawn with projMatrix only (view=identity) + custom tilt rot
    fun getFirstPersonPartsBuffer(): FloatArray = firstPersonList.toFloatArray()

    fun getTargetBlockCoords(): IntArray {
        val h = simulation.currentHit ?: return IntArray(0)
        return intArrayOf(h.x, h.y, h.z)
    }

    private fun pushThrowablePart(
        wx: Float, wy: Float, wz: Float,
        rxDeg: Float, ryDeg: Float, rzDeg: Float,
        lx: Float, ly: Float, lz: Float,
        sx: Float, sy: Float, sz: Float,
        r: Float, g: Float, b: Float,
        unlit: Boolean
    ) {
        throwableCubeList.add(wx); throwableCubeList.add(wy); throwableCubeList.add(wz)
        throwableCubeList.add(rxDeg); throwableCubeList.add(ryDeg); throwableCubeList.add(rzDeg)
        throwableCubeList.add(lx); throwableCubeList.add(ly); throwableCubeList.add(lz)
        throwableCubeList.add(sx); throwableCubeList.add(sy); throwableCubeList.add(sz)
        throwableCubeList.add(r); throwableCubeList.add(g); throwableCubeList.add(b)
        throwableCubeList.add(if (unlit) 1f else 0f)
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
        throwableCubeList.clear()
        val drawer = MobCubeDrawer { x, y, z, sx, sy, sz, yawRad, bodyTileId, frontTileId, r, g, b, unlit ->
            pushEntityCube(x, y, z, sx, sy, sz, yawRad, bodyTileId, frontTileId, r, g, b, unlit)
        }

        if (simulation.thirdPersonCamera) {
            MobModelRenderer.drawPlayerCharacter(simulation, drawer)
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
                p.x, p.y, p.z, p.size, p.size * 0.72f, p.size * 1.45f, 0f, -1, -1,
                colorRed(p.color) / 255f, colorGreen(p.color) / 255f, colorBlue(p.color) / 255f,
                unlit = true
            )
        }
        for (t in simulation.snapshotThrowables()) {
            val rxDeg = t.rotX * 180f / PI.toFloat()
            val ryDeg = t.rotY * 180f / PI.toFloat()
            val rzDeg = t.rotZ * 180f / PI.toFloat()
            val pr = colorRed(t.primaryColor) / 255f
            val pg = colorGreen(t.primaryColor) / 255f
            val pb = colorBlue(t.primaryColor) / 255f
            val ar = colorRed(t.accentColor) / 255f
            val ag = colorGreen(t.accentColor) / 255f
            val ab = colorBlue(t.accentColor) / 255f
            if (t.isBottle) {
                pushThrowablePart(t.x, t.y, t.z, rxDeg, ryDeg, rzDeg, 0f, 0f, 0f, 0.21f, 0.34f, 0.21f, pr, pg, pb, false)
                pushThrowablePart(t.x, t.y, t.z, rxDeg, ryDeg, rzDeg, 0f, 0.22f, 0f, 0.11f, 0.13f, 0.11f, 0.85f, 0.94f, 1.0f, false)
                pushThrowablePart(t.x, t.y, t.z, rxDeg, ryDeg, rzDeg, 0f, 0.30f, 0f, 0.13f, 0.06f, 0.13f, ar, ag, ab, false)
            } else if (t.isOrb) {
                pushThrowablePart(t.x, t.y, t.z, rxDeg, ryDeg, rzDeg, 0f, 0f, 0f, 0.28f, 0.28f, 0.28f, pr, pg, pb, true)
                pushThrowablePart(t.x, t.y, t.z, rxDeg, ryDeg, rzDeg, 0f, 0f, 0f, 0.15f, 0.15f, 0.15f, ar, ag, ab, true)
            } else {
                pushThrowablePart(t.x, t.y, t.z, rxDeg, ryDeg, rzDeg, 0f, 0f, 0f, 0.26f, 0.18f, 0.24f, pr, pg, pb, false)
            }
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

    // First-person held item batch: 20 floats per part:
    // [texMode(0=solid,1=blockAtlas,2=itemAtlas), x,y,z, sx,sy,sz, rxDeg,ryDeg, r,g,b, topU0,topV0,topU1,topV1, sideU0,sideV0,sideU1,sideV1]
    private fun pushFirstPersonPart(
        texMode: Float,
        x: Float, y: Float, z: Float,
        sx: Float, sy: Float, sz: Float,
        rxDeg: Float, ryDeg: Float,
        r: Float, g: Float, b: Float,
        tu0: Float = 0f, tv0: Float = 0f, tu1: Float = 1f, tv1: Float = 1f,
        su0: Float = tu0, sv0: Float = tv0, su1: Float = tu1, sv1: Float = tv1
    ) {
        firstPersonList.add(texMode)
        firstPersonList.add(x); firstPersonList.add(y); firstPersonList.add(z)
        firstPersonList.add(sx); firstPersonList.add(sy); firstPersonList.add(sz)
        firstPersonList.add(rxDeg); firstPersonList.add(ryDeg)
        firstPersonList.add(r); firstPersonList.add(g); firstPersonList.add(b)
        firstPersonList.add(tu0); firstPersonList.add(tv0); firstPersonList.add(tu1); firstPersonList.add(tv1)
        firstPersonList.add(su0); firstPersonList.add(sv0); firstPersonList.add(su1); firstPersonList.add(sv1)
    }

    private fun pushLocalFirstPersonPart(
        texMode: Float,
        ax: Float, ay: Float, az: Float,
        rxDeg: Float, ryDeg: Float,
        lx: Float, ly: Float, lz: Float,
        sx: Float, sy: Float, sz: Float,
        r: Float, g: Float, b: Float,
        tu0: Float = 0f, tv0: Float = 0f, tu1: Float = 1f, tv1: Float = 1f,
        su0: Float = tu0, sv0: Float = tv0, su1: Float = tu1, sv1: Float = tv1
    ) {
        val rx = rxDeg * PI.toFloat() / 180f
        val ry = ryDeg * PI.toFloat() / 180f
        val y1 = ly * cos(rx) - lz * sin(rx)
        val z1 = ly * sin(rx) + lz * cos(rx)
        val wx = lx * cos(ry) + z1 * sin(ry)
        val wz = -lx * sin(ry) + z1 * cos(ry)
        pushFirstPersonPart(
            texMode, ax + wx, ay + y1, az + wz,
            sx, sy, sz, rxDeg, ryDeg, r, g, b,
            tu0, tv0, tu1, tv1, su0, sv0, su1, sv1
        )
    }

    private fun buildFirstPersonList() {
        firstPersonList.clear()
        val swing = sin(simulation.swingAnim * PI.toFloat())
        val bobX = cos(simulation.walkAnim * 0.5f) * 0.015f
        val bobY = sin(simulation.walkAnim) * 0.024f
        val itemId = simulation.heldItemId

        val customCfg = profile.customCharacterConfig()
        val armStyle = MobModelRenderer.firstPersonArmStyle(simulation.selectedCharacterId, simulation.suitColor, customCfg)
        val charSkin = CharacterCatalog.getById(simulation.selectedCharacterId, customCfg).model.skinArgb
        val cloakMix = if (simulation.phantomCloakTimer > 0f) 0.45f else 0f
        fun tintCloak(base: Float, glow: Float): Float = base * (1f - cloakMix) + glow * cloakMix

        val sr = tintCloak(armStyle.sleeveR, 0.35f).coerceIn(0.14f, 1.0f)
        val sg = tintCloak(armStyle.sleeveG, 0.88f).coerceIn(0.14f, 1.0f)
        val sb = tintCloak(armStyle.sleeveB, 0.98f).coerceIn(0.18f, 1.0f)
        val skinR = tintCloak(colorRed(charSkin) / 255f, 0.40f)
        val skinG = tintCloak(colorGreen(charSkin) / 255f, 0.90f)
        val skinB = tintCloak(colorBlue(charSkin) / 255f, 0.98f)
        val glR = tintCloak(armStyle.handR, 0.45f)
        val glG = tintCloak(armStyle.handG, 0.94f)
        val glB = tintCloak(armStyle.handB, 1.0f)
        val armScale = armStyle.thicknessScale

        if (itemId.isBlank()) {
            // Character-specific first-person forearm + glove/hand + suit sleeve cuff
            val ax = 0.44f + bobX - swing * 0.16f
            val ay = -0.34f + bobY - swing * 0.10f
            val az = -0.60f - swing * 0.14f
            val rx = -58f - swing * 38f
            val ry = 22f + swing * 16f
            pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, 0.13f, 0f, 0.135f * armScale, 0.13f, 0.135f * armScale, glR, glG, glB)
            pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, 0.01f, 0f, 0.135f * armScale, 0.16f, 0.135f * armScale, skinR, skinG, skinB)
            pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, -0.14f, 0f, 0.155f * armScale, 0.18f, 0.155f * armScale, sr, sg, sb)
            return
        }

        val heldBlock = simulation.selectedBlock
        val isFlatFixture = heldBlock == BlockType.TORCH ||
            heldBlock == BlockType.REDSTONE_TORCH ||
            heldBlock == BlockType.LEVER_OFF ||
            heldBlock == BlockType.LEVER_ON ||
            heldBlock == BlockType.REDSTONE_WIRE ||
            heldBlock == BlockType.REDSTONE_WIRE_ON

        val hc = simulation.heldItemColor
        val hr = colorRed(hc) / 255f
        val hg = colorGreen(hc) / 255f
        val hb = colorBlue(hc) / 255f

        when {
            heldBlock != null && !isFlatFixture -> {
                // Player hand peeking behind a real textured 3D voxel block
                val ax = 0.45f + bobX - swing * 0.15f
                val ay = -0.34f + bobY - swing * 0.16f
                val az = -0.72f - swing * 0.08f
                val topUv = VoxelTextureAtlas.getUVBounds(VoxelTextureAtlas.getTileId(heldBlock, VoxelTextureAtlas.BlockFace.TOP))
                val sideUv = VoxelTextureAtlas.getUVBounds(VoxelTextureAtlas.getTileId(heldBlock, VoxelTextureAtlas.BlockFace.SOUTH))
                pushFirstPersonPart(
                    1f, ax, ay, az, 0.25f, 0.25f, 0.25f, -12f - swing * 24f, 26f - swing * 32f,
                    1f, 1f, 1f,
                    topUv.u0, topUv.v0, topUv.u1, topUv.v1,
                    sideUv.u0, sideUv.v0, sideUv.u1, sideUv.v1
                )
                // Forearm holding block
                pushLocalFirstPersonPart(0f, 0.56f + bobX - swing * 0.14f, -0.50f + bobY - swing * 0.12f, -0.52f, -54f - swing * 24f, 20f, 0f, 0f, 0f, 0.13f, 0.24f, 0.13f, skinR, skinG, skinB)
            }
            itemId == "STICK" || itemId == "BLAZE_ROD" -> {
                val ax = 0.43f + bobX - swing * 0.14f
                val ay = -0.32f + bobY - swing * 0.15f
                val az = -0.66f - swing * 0.08f
                val rx = -28f - swing * 52f
                val ry = 18f + swing * 12f
                val rr = if (itemId == "BLAZE_ROD") 1.0f else 0.55f
                val rg = if (itemId == "BLAZE_ROD") 0.72f else 0.37f
                val rb = if (itemId == "BLAZE_ROD") 0.10f else 0.20f
                // Hand grip + slim single rod
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0.02f, -0.15f, 0.03f, 0.11f, 0.14f, 0.11f, skinR, skinG, skinB)
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, 0.04f, 0f, 0.055f, 0.42f, 0.055f, rr, rg, rb)
            }
            simulation.equippedToolType == ToolType.PICKAXE -> {
                val ax = 0.43f + bobX - swing * 0.14f
                val ay = -0.33f + bobY - swing * 0.15f
                val az = -0.66f - swing * 0.08f
                val rx = -24f - swing * 56f
                val ry = 18f + swing * 14f
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0.02f, -0.15f, 0.02f, 0.11f, 0.13f, 0.11f, skinR, skinG, skinB)
                // Wooden handle
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, -0.02f, 0f, 0.055f, 0.36f, 0.055f, 0.52f, 0.35f, 0.19f)
                // Curved 3-part pickaxe head
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, 0.17f, 0f, 0.14f, 0.075f, 0.07f, hr, hg, hb)
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, 0.135f, -0.10f, 0.06f, 0.06f, 0.10f, hr * 0.92f, hg * 0.92f, hb * 0.92f)
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, 0.135f, 0.10f, 0.06f, 0.06f, 0.10f, hr * 0.92f, hg * 0.92f, hb * 0.92f)
            }
            simulation.equippedToolType == ToolType.AXE -> {
                val ax = 0.43f + bobX - swing * 0.14f
                val ay = -0.33f + bobY - swing * 0.15f
                val az = -0.66f - swing * 0.08f
                val rx = -24f - swing * 56f
                val ry = 18f + swing * 14f
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0.02f, -0.15f, 0.02f, 0.11f, 0.13f, 0.11f, skinR, skinG, skinB)
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, -0.02f, 0f, 0.055f, 0.36f, 0.055f, 0.52f, 0.35f, 0.19f)
                // Axe collar & forward crescent blade
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, 0.14f, -0.02f, 0.075f, 0.11f, 0.10f, hr * 0.85f, hg * 0.85f, hb * 0.85f)
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, 0.11f, -0.10f, 0.045f, 0.17f, 0.10f, hr, hg, hb)
            }
            simulation.equippedToolType == ToolType.SHOVEL -> {
                val ax = 0.43f + bobX - swing * 0.14f
                val ay = -0.34f + bobY - swing * 0.15f
                val az = -0.66f - swing * 0.08f
                val rx = -26f - swing * 52f
                val ry = 18f + swing * 12f
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0.02f, -0.15f, 0.02f, 0.11f, 0.13f, 0.11f, skinR, skinG, skinB)
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, -0.01f, 0f, 0.05f, 0.36f, 0.05f, 0.52f, 0.35f, 0.19f)
                // Spade scoop head
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, 0.21f, 0f, 0.12f, 0.15f, 0.045f, hr, hg, hb)
            }
            itemId == "weapon_foam_mallet" -> {
                val ax = 0.43f + bobX - swing * 0.14f
                val ay = -0.34f + bobY - swing * 0.16f
                val az = -0.66f - swing * 0.08f
                val rx = -22f - swing * 62f
                val ry = 18f + swing * 12f
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0.02f, -0.15f, 0.02f, 0.11f, 0.13f, 0.11f, skinR, skinG, skinB)
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, -0.02f, 0f, 0.055f, 0.36f, 0.055f, 0.55f, 0.37f, 0.20f)
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, 0.21f, 0f, 0.18f, 0.17f, 0.28f, 0.92f, 0.22f, 0.22f)
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, 0.21f, -0.14f, 0.19f, 0.18f, 0.04f, 0.98f, 0.80f, 0.08f)
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, 0.21f, 0.14f, 0.19f, 0.18f, 0.04f, 0.98f, 0.80f, 0.08f)
            }
            simulation.equippedToolType == ToolType.BATON -> {
                val ax = 0.43f + bobX - swing * 0.14f
                val ay = -0.34f + bobY - swing * 0.15f
                val az = -0.66f - swing * 0.08f
                val rx = -24f - swing * 58f
                val ry = 16f + swing * 14f
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0.02f, -0.14f, 0.02f, 0.11f, 0.12f, 0.11f, skinR, skinG, skinB)
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, -0.09f, 0f, 0.06f, 0.16f, 0.06f, 0.15f, 0.18f, 0.24f)
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, 0.14f, 0f, 0.055f, 0.36f, 0.055f, 0.75f, 0.82f, 0.90f)
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, 0.32f, 0f, 0.085f, 0.08f, 0.085f, hr, hg, hb)
            }
            simulation.equippedToolType == ToolType.BLASTER -> {
                val recoilZ = swing * 0.07f
                val recoilRx = swing * 16f
                val ax = 0.40f + bobX
                val ay = -0.30f + bobY + swing * 0.04f
                val az = -0.64f + recoilZ
                val rx = -6f + recoilRx
                val ry = 10f
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0.01f, -0.11f, 0.06f, 0.10f, 0.13f, 0.10f, skinR, skinG, skinB)
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, -0.09f, 0.07f, 0.065f, 0.15f, 0.08f, 0.16f, 0.20f, 0.28f)
                val bodyW = if (itemId == "weapon_gravity_launcher") 0.13f else 0.095f
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, 0.02f, -0.03f, bodyW, 0.11f, 0.34f, 0.26f, 0.32f, 0.42f)
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, 0.04f, -0.18f, bodyW * 0.72f, 0.07f, 0.18f, 0.14f, 0.18f, 0.26f)
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, 0.055f, -0.02f, bodyW * 0.65f, 0.045f, 0.18f, hr, hg, hb)
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, 0.04f, -0.27f, bodyW * 0.6f, 0.06f, 0.04f, hr, hg, hb)
            }
            itemId == "throw_fizz_bottle" || itemId == "throw_potion_bottle" -> {
                val ax = 0.42f + bobX - swing * 0.12f
                val ay = -0.32f + bobY - swing * 0.14f
                val az = -0.64f - swing * 0.06f
                val rx = -14f - swing * 32f
                val ry = 18f - swing * 12f
                val capR = if (itemId == "throw_fizz_bottle") 0.88f else 0.68f
                val capG = if (itemId == "throw_fizz_bottle") 0.16f else 0.95f
                val capB = if (itemId == "throw_fizz_bottle") 0.16f else 0.80f
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0.03f, -0.08f, 0.03f, 0.11f, 0.12f, 0.11f, skinR, skinG, skinB)
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, -0.02f, 0f, 0.13f, 0.20f, 0.13f, hr, hg, hb)
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, 0.11f, 0f, 0.07f, 0.08f, 0.07f, 0.85f, 0.94f, 1.0f)
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, 0.16f, 0f, 0.085f, 0.04f, 0.085f, capR, capG, capB)
            }
            itemId == "throw_smooth_stone" -> {
                val ax = 0.42f + bobX - swing * 0.12f
                val ay = -0.33f + bobY - swing * 0.14f
                val az = -0.64f - swing * 0.06f
                val rx = -12f - swing * 30f
                val ry = 22f
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0.03f, -0.09f, 0.04f, 0.12f, 0.12f, 0.12f, skinR, skinG, skinB)
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, 0.01f, 0f, 0.16f, 0.11f, 0.15f, hr, hg, hb)
            }
            itemId == "throw_plasma_orb" -> {
                val ax = 0.42f + bobX - swing * 0.12f
                val ay = -0.32f + bobY - swing * 0.14f
                val az = -0.64f - swing * 0.06f
                val rx = -12f - swing * 28f
                val ry = 24f
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0.03f, -0.09f, 0.04f, 0.11f, 0.12f, 0.11f, skinR, skinG, skinB)
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, 0.02f, 0f, 0.16f, 0.16f, 0.16f, hr, hg, hb)
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, 0.02f, 0f, 0.09f, 0.09f, 0.09f, 1f, 1f, 1f)
            }
            simulation.equippedToolType == ToolType.SWORD || simulation.heldItemCategory == ItemCategory.WEAPON -> {
                val ax = 0.42f + bobX - swing * 0.14f
                val ay = -0.34f + bobY - swing * 0.16f
                val az = -0.66f - swing * 0.08f
                val rx = -24f - swing * 58f
                val ry = 16f + swing * 12f
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0.02f, -0.14f, 0.02f, 0.11f, 0.12f, 0.11f, skinR, skinG, skinB)
                // Hilt
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, -0.09f, 0f, 0.055f, 0.15f, 0.055f, 0.46f, 0.30f, 0.16f)
                // Crossguard
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, -0.01f, 0f, 0.19f, 0.045f, 0.075f, hr * 0.72f, hg * 0.72f, hb * 0.72f)
                // Blade
                pushLocalFirstPersonPart(0f, ax, ay, az, rx, ry, 0f, 0.21f, 0f, 0.075f, 0.40f, 0.032f, hr, hg, hb)
            }
            else -> {
                // Any non-block item (Apple, Coal, Ingots, Diamond, Redstone, Flint & Steel, Armor, Suit) or flat fixture (Torch, Lever):
                // Render textured 3D item sprite from ItemIconPixels atlas + holding hand
                val ax = 0.43f + bobX - swing * 0.13f
                val ay = -0.30f + bobY - swing * 0.14f
                val az = -0.66f - swing * 0.07f
                val rx = -14f - swing * 36f
                val ry = 22f - swing * 18f
                val uv = ItemIconPixels.getItemTileRect(itemId)
                pushFirstPersonPart(
                    2f, ax, ay, az, 0.22f, 0.22f, 0.035f, rx, ry,
                    1f, 1f, 1f,
                    uv.u0, uv.v0, uv.u1, uv.v1
                )
                pushLocalFirstPersonPart(0f, 0.54f + bobX - swing * 0.12f, -0.46f + bobY - swing * 0.12f, -0.54f, -54f - swing * 24f, 20f, 0f, 0f, 0f, 0.12f, 0.22f, 0.12f, skinR, skinG, skinB)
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
    fun addLookDelta(dx: Float, dy: Float) {
        val sens = profile.lookSensitivity.coerceIn(0.25f, 3.0f)
        simulation.addLookDelta(dx * sens, dy * sens)
    }
    fun triggerPrimaryAction() { simulation.triggerPrimaryAction() }
    fun triggerSecondaryAction() { simulation.triggerPlaceOrInteract() }
    fun triggerThrow(): Boolean = simulation.triggerThrowHeldItem()
    fun reloadWeapon(): Boolean = simulation.reloadWeapon()
    fun triggerCharacterAbility(): Boolean {
        val ok = simulation.triggerCharacterAbility()
        if (ok) {
            val ch = profile.activeCharacter()
            uiEventCallback("toast", "${ch.abilityName} activated!")
        } else {
            val ch = profile.activeCharacter()
            if (ch.hasActiveAbility) {
                val rem = kotlin.math.ceil(simulation.characterAbilityCooldown.toDouble()).toInt()
                uiEventCallback("toast", "${ch.abilityName} recharging (${rem}s)")
            } else {
                uiEventCallback("toast", "${ch.name}: ${ch.abilityName} is always active")
            }
        }
        return ok
    }

    fun selectCharacter(characterId: String): Boolean {
        val customCfg = profile.customCharacterConfig()
        val def = CharacterCatalog.getById(characterId, customCfg)
        val isCreative = profile.gameMode == GameMode.CREATIVE.name
        val unlocked = isCreative || def.id == CUSTOM_CHARACTER_ID || def.starterUnlocked || def.id in profile.unlockedCharacters
        if (!unlocked) {
            uiEventCallback("toast", "Locked: ${def.progressProvider(profile).requirementLabel}")
            return false
        }
        val nextUnlocked = if (def.id in profile.unlockedCharacters) {
            profile.unlockedCharacters
        } else {
            profile.unlockedCharacters + def.id
        }
        val nextMaxHp = profile.copy(selectedCharacterId = def.id, unlockedCharacters = nextUnlocked).effectiveMaxHealth()
        profile = profile.copy(
            selectedCharacterId = def.id,
            unlockedCharacters = nextUnlocked,
            maxHealth = nextMaxHp,
            health = profile.health.coerceIn(1L, nextMaxHp)
        )
        applyProfileToSimulation()
        audioSink.playLevelUp()
        profileDirty = true
        uiEventCallback("toast", "Selected ${def.name} - ${def.title}")
        uiEventCallback("profileChanged", getProfileJson())
        return true
    }

    fun saveCustomCharacter(encoded: String, selectNow: Boolean) {
        val canonical = CustomCharacterConfig.decode(encoded).encode()
        val nextUnlocked = (profile.unlockedCharacters + CUSTOM_CHARACTER_ID).distinct()
        val nextSel = if (selectNow) CUSTOM_CHARACTER_ID else profile.selectedCharacterId
        val nextMaxHp = profile.copy(
            selectedCharacterId = nextSel,
            unlockedCharacters = nextUnlocked,
            customCharacterEncoded = canonical
        ).effectiveMaxHealth()
        profile = profile.copy(
            selectedCharacterId = nextSel,
            unlockedCharacters = nextUnlocked,
            customCharacterEncoded = canonical,
            maxHealth = nextMaxHp,
            health = profile.health.coerceIn(1L, nextMaxHp)
        )
        applyProfileToSimulation()
        audioSink.playLevelUp()
        profileDirty = true
        val customName = CustomCharacterConfig.decode(canonical).name
        uiEventCallback("toast", if (selectNow) "Saved & Equipped $customName!" else "Saved Custom Character: $customName")
        uiEventCallback("profileChanged", getProfileJson())
    }

    fun updateSettings(
        graphicsQuality: String,
        musicVolume: Float,
        sfxVolume: Float,
        lookSensitivity: Float,
        touchControlsEnabled: Boolean,
        thirdPersonCamera: Boolean
    ) {
        val q = when (graphicsQuality.uppercase()) {
            "LOW", "MEDIUM", "HIGH" -> graphicsQuality.uppercase()
            else -> "MEDIUM"
        }
        val mVol = musicVolume.coerceIn(0f, 1f)
        val sVol = sfxVolume.coerceIn(0f, 1f)
        val next = profile.copy(
            graphicsQuality = q,
            musicVolume = mVol,
            sfxVolume = sVol,
            musicEnabled = mVol > 0.01f,
            sfxEnabled = sVol > 0.01f,
            lookSensitivity = lookSensitivity.coerceIn(0.25f, 3.0f),
            touchControlsEnabled = touchControlsEnabled,
            thirdPersonCamera = thirdPersonCamera
        )
        profile = next
        simulation.thirdPersonCamera = thirdPersonCamera
        audioSink.setSettings(next.musicEnabled, next.sfxEnabled)
        profileDirty = true
        uiEventCallback("profileChanged", getProfileJson())
    }

    fun resetNewGame(modeName: String) {
        val m = if (modeName == GameMode.CREATIVE.name) GameMode.CREATIVE else GameMode.SURVIVAL
        val preservedChars = profile.unlockedCharacters.ifEmpty { CharacterCatalog.STARTER_IDS }
        val freshUnlockedPlanets = if (m == GameMode.CREATIVE) GameCatalog.planets.map { it.id } else listOf("earth")
        val fresh = CommanderProfile(
            commanderName = profile.commanderName,
            gameMode = m.name,
            activePlanetId = "earth",
            unlockedPlanets = freshUnlockedPlanets,
            selectedCharacterId = profile.selectedCharacterId,
            unlockedCharacters = preservedChars,
            customCharacterEncoded = profile.customCharacterEncoded,
            graphicsQuality = profile.graphicsQuality,
            musicEnabled = profile.musicEnabled,
            sfxEnabled = profile.sfxEnabled,
            musicVolume = profile.musicVolume,
            sfxVolume = profile.sfxVolume,
            lookSensitivity = profile.lookSensitivity,
            touchControlsEnabled = profile.touchControlsEnabled,
            thirdPersonCamera = profile.thirdPersonCamera
        ).withEvaluatedCharacterUnlocks()
        val adjustedMaxHp = fresh.effectiveMaxHealth()
        profile = fresh.copy(health = adjustedMaxHp, maxHealth = adjustedMaxHp)
        selectedHotbarIndex = 0
        val newSeed = (kotlin.math.abs(profile.commanderName.hashCode().toLong()) + 9001L + (lastHud.worldSeed and 0xFFFL))
        world = PlanetWorld(GameCatalog.getPlanet("earth"), newSeed, emptyMap())
        simulation = GameSimulation(world, audioSink, simCallbacks, profile)
        builtChunkVersions.clear()
        applyProfileToSimulation()
        simulation.flyMode = (m == GameMode.CREATIVE)
        audioSink.setSettings(profile.musicEnabled, profile.sfxEnabled)
        audioSink.setEnvironment(world.planet.orderIndex, false)
        profileDirty = true
        worldDirty = true
        uiEventCallback("hotbarChanged", "0")
        uiEventCallback("toast", "Started New ${m.name.lowercase().replaceFirstChar { it.uppercase() }} World!")
        uiEventCallback("profileChanged", getProfileJson())
        uiEventCallback("worldReset", "earth")
    }

    fun useSpecialHeldItem() {
        val p = profile
        val slot = p.hotbarSlot(selectedHotbarIndex)
        if (slot.isEmpty || slot.itemId != "MED_SPRAY") return
        val maxHp = p.effectiveMaxHealth()
        val newHealth = (p.health + 10L).coerceIn(1L, maxHp)
        val newHunger = (p.hunger + 4L).coerceIn(0L, 20L)
        var next = if (p.gameMode == GameMode.CREATIVE.name) p else p.consumeFromSlot(selectedHotbarIndex, 1)
        next = next.copy(health = newHealth, maxHealth = maxHp, hunger = newHunger)
        profile = next
        simulation.health = newHealth.toInt()
        simulation.maxHealth = maxHp.toInt().coerceIn(20, 48)
        simulation.hunger = newHunger.toInt()
        syncHeldItemToSimulation()
        audioSink.playCraft()
        profileDirty = true
        uiEventCallback("toast", "Insta-Heal Spray: +10 HP & +4 Hunger!")
        uiEventCallback("profileChanged", getProfileJson())
    }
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

    fun toggleFlyMode(): Boolean {
        val next = !simulation.flyMode
        simulation.flyMode = next
        uiEventCallback("toast", if (next) "Flight ON" else "Flight OFF")
        return next
    }

    fun toggleFastMode(): Boolean {
        val next = simulation.toggleFastMode()
        uiEventCallback("toast", if (next) "Fast move ON" else "Fast move OFF")
        return next
    }

    fun toggleNoclipMode(): Boolean {
        val next = simulation.toggleNoclipMode()
        uiEventCallback("toast", if (next) "Noclip ON" else "Noclip OFF")
        return next
    }

    fun cycleRange(): Float {
        val r = simulation.cycleInteractRange()
        uiEventCallback("toast", "Interact range: ${r.toInt()}m")
        return r
    }

    fun getRangeMeters(): Float = simulation.interactRange

    fun setTimeOfDay(normalized: Float) {
        simulation.dayTime = normalized.coerceIn(0f, 0.999f)
    }

    fun dropSelectedHotbar(wholeStack: Boolean): String {
        return discardSlot(selectedHotbarIndex, wholeStack)
    }

    fun discardSlot(slotIndex: Int, wholeStack: Boolean): String {
        val slot = profile.slots.getOrNull(slotIndex) ?: return ""
        if (slot.isEmpty) return ""
        val qty = if (wholeStack) slot.count else 1
        val itemName = GameCatalog.getItem(slot.itemId)?.name ?: slot.itemId
        profile = profile.consumeFromSlot(slotIndex, qty)
        syncHeldItemToSimulation()
        audioSink.playBlockPlace()
        profileDirty = true
        uiEventCallback("toast", "Dropped $itemName x$qty")
        uiEventCallback("profileChanged", getProfileJson())
        return itemName
    }

    fun getMinimapRgba(gridSize: Int): ByteArray {
        val argb = simulation.sampleMinimapColors(gridSize)
        val bytes = ByteArray(argb.size * 4)
        for (i in argb.indices) {
            val c = argb[i]
            val off = i * 4
            bytes[off + 0] = colorRed(c).toByte()
            bytes[off + 1] = colorGreen(c).toByte()
            bytes[off + 2] = colorBlue(c).toByte()
            bytes[off + 3] = 0xFF.toByte()
        }
        return bytes
    }

    fun getMinimapMarkersJson(): String {
        val list = simulation.snapshotEnemies()
        val sb = StringBuilder(512)
        sb.append("[")
        list.forEachIndexed { idx, e ->
            if (idx > 0) sb.append(',')
            val dx = e.x - simulation.playerX
            val dz = e.z - simulation.playerZ
            sb.append("{\"dx\":$dx,\"dz\":$dz,\"hostile\":${e.hostile},\"boss\":${e.isBoss}}")
        }
        sb.append("]")
        return sb.toString()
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
            "end_outer" -> unlocked.addAll(listOf("jupiter", "saturn", "uranus", "neptune"))
            "sun" -> unlocked.add("sun")
        }
        p = p.copy(unlockedPlanets = unlocked.toList())
        p = if (resultItem?.category == ItemCategory.SUIT) {
            p.copy(equippedSuitId = resultItem.id)
        } else {
            p.addItem(recipe.resultItemId, recipe.resultCount)
        }
        val isAtom = p.activeCharacter().id == "dr_atom"
        var refundLabel = ""
        if (isAtom && !isCreative && recipe.ingredients.isNotEmpty() && (p.xp % 3L == 0L)) {
            val refundEntry = recipe.ingredients.entries.first()
            p = p.addItem(refundEntry.key, 1)
            refundLabel = " (Atom Refund +1 ${GameCatalog.getItem(refundEntry.key)?.name ?: refundEntry.key})"
        }
        p = awardXpAndCheckMissions(p, if (isAtom) 30L else 20L)
        profile = p
        applyProfileToSimulation()
        audioSink.playCraft()
        profileDirty = true
        uiEventCallback("toast", "Crafted ${resultItem?.name ?: recipe.resultItemId} x${recipe.resultCount}!$refundLabel")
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
        val isTerra = p.activeCharacter().id == "terra"
        val foodGain = item.foodRestore + if (isTerra) 2 else 0
        val healGain = item.healRestore + if (isTerra) 2 else 0
        val newHunger = (p.hunger + foodGain).coerceIn(0L, 20L)
        val newHealth = (p.health + healGain).coerceIn(1L, maxHp)
        var next = if (p.gameMode == GameMode.CREATIVE.name) p else p.consumeFromSlot(selectedHotbarIndex, 1)
        next = next.copy(hunger = newHunger, maxHealth = maxHp, health = newHealth)
        profile = next
        simulation.hunger = newHunger.toInt()
        simulation.maxHealth = maxHp.toInt().coerceIn(20, 48)
        simulation.health = newHealth.toInt()
        syncHeldItemToSimulation()
        audioSink.playCraft()
        profileDirty = true
        uiEventCallback("toast", "Ate ${item.name} (+$foodGain Hunger${if (isTerra) ", Terra Harvest" else ""})")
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
        if (planetId == "end" && world.planet.id != "sun" && world.planet.id != "end") {
            uiEventCallback("toast", "End Portal only activates on The Sun! Warp to The Sun first.")
            return false
        }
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
    fun summonCosmicBeast(kindName: String) {
        val kind = MobKind.entries.firstOrNull { it.name.equals(kindName, ignoreCase = true) } ?: MobKind.LUMIFOX
        simulation.summonCosmicBeast(kind)
    }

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
        sb.append("\"selectedCharacterId\":\"${escapeJson(p.activeCharacter().id)}\",")
        sb.append("\"unlockedCharactersCsv\":\"${escapeJson(com.example.data.ProfileCodec.encodeCsv(p.unlockedCharacters))}\",")
        sb.append("\"customCharacterEncoded\":\"${escapeJson(p.customCharacterEncoded)}\",")
        sb.append("\"graphicsQuality\":\"${escapeJson(p.graphicsQuality)}\",")
        sb.append("\"musicVolume\":${p.musicVolume},")
        sb.append("\"sfxVolume\":${p.sfxVolume},")
        sb.append("\"lookSensitivity\":${p.lookSensitivity},")
        sb.append("\"touchControlsEnabled\":${p.touchControlsEnabled},")
        sb.append("\"selectedHotbarIndex\":$selectedHotbarIndex")
        sb.append("}")
        return sb.toString()
    }

    private fun applyProfileToSimulation() {
        val p = profile
        val suit = GameCatalog.getItem(p.equippedSuitId)
        val maxHp = p.effectiveMaxHealth().toInt().coerceIn(20, 48)
        simulation.profile = p
        simulation.selectedCharacterId = p.selectedCharacterId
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
        simulation.profile = p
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
        if (item.category == ItemCategory.TOOL || item.category == ItemCategory.WEAPON || item.category == ItemCategory.THROWABLE) {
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

        val beforeChars = base.unlockedCharacters.toSet()
        val withRewards = base.copy(
            xp = finalXp,
            level = finalLevel,
            completedMissions = completed.toList(),
            unlockedAchievements = achievements.toList()
        ).withEvaluatedCharacterUnlocks()

        for (cid in withRewards.unlockedCharacters) {
            if (cid !in beforeChars) {
                val c = CharacterCatalog.getById(cid)
                uiEventCallback("toast", "Character Unlocked: ${c.name} - ${c.title}!")
            }
        }
        return withRewards
    }

    private fun buildHudAndAtmosJson(h: HudSnapshot, a: com.example.engine.AtmosphereState): String {
        val sb = StringBuilder(1024)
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
        sb.append("\"flyMode\":${simulation.flyMode},\"fastMode\":${h.fastMode},\"noclipMode\":${h.noclipMode},")
        sb.append("\"interactRange\":${h.interactRange},\"entityCount\":${h.entityCount},\"targetBlockLight\":${h.targetBlockLight},")
        sb.append("\"worldSeed\":${h.worldSeed},\"yawDeg\":${h.yawDeg},\"pitchDeg\":${h.pitchDeg},")
        sb.append("\"sprintMode\":${simulation.sprintMode},\"sneakMode\":${simulation.sneakMode},\"thirdPerson\":${simulation.thirdPersonCamera},")
        sb.append("\"heldItemId\":\"${escapeJson(h.heldItemId)}\",\"heldItemName\":\"${escapeJson(h.heldItemName)}\",")
        sb.append("\"isHeldBlaster\":${h.isHeldBlaster},\"isHeldThrowable\":${h.isHeldThrowable},\"isHeldSpecialUsable\":${h.isHeldSpecialUsable},")
        sb.append("\"heldClipAmmo\":${h.heldClipAmmo},\"heldClipMax\":${h.heldClipMax},\"reserveAmmoCount\":${h.reserveAmmoCount},")
        sb.append("\"isReloading\":${h.isReloading},\"reloadProgress\":${h.reloadProgress},")
        sb.append("\"selectedCharacterId\":\"${escapeJson(h.selectedCharacterId)}\",")
        sb.append("\"characterName\":\"${escapeJson(h.characterName)}\",")
        sb.append("\"abilityName\":\"${escapeJson(h.abilityName)}\",")
        sb.append("\"hasActiveAbility\":${h.hasActiveAbility},")
        sb.append("\"abilityCooldownRemaining\":${h.abilityCooldownRemaining},")
        sb.append("\"cloakActive\":${h.cloakActive},")
        sb.append("\"scannedTargetInfo\":${h.scannedTargetInfo?.let { "\"${escapeJson(it)}\"" } ?: "null"},")
        sb.append("\"ambientVisionBoost\":${h.ambientVisionBoost},")
        sb.append("\"graphicsQuality\":\"${escapeJson(profile.graphicsQuality)}\"")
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
