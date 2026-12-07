package com.example.data

import com.example.currentTimeMillis

enum class GameMode {
    SURVIVAL,
    CREATIVE
}

data class AccountSession(
    val accountId: Long,
    val username: String
)

data class InventorySlot(
    val itemId: String = "",
    val count: Int = 0
) {
    val isEmpty: Boolean get() = itemId.isBlank() || count <= 0
}

enum class VitalWarningType {
    NONE,
    LOW_HEALTH,
    LOW_HUNGER,
    LOW_OXYGEN
}

data class VitalWarningState(
    val warningType: VitalWarningType,
    val message: String,
    val pulseAlpha: Float
)

fun computeVitalWarningState(
    health: Long,
    maxHealth: Long,
    hunger: Long,
    oxygen: Int,
    maxOxygen: Int,
    hasOxygenAtmosphere: Boolean,
    gameMode: GameMode
): VitalWarningState {
    if (gameMode == GameMode.CREATIVE) {
        return VitalWarningState(VitalWarningType.NONE, "", 0f)
    }
    val timeSec = (currentTimeMillis() / 1000.0)
    val pulse = ((kotlin.math.sin(timeSec * 6.0) + 1.0) * 0.5).toFloat()

    if (health <= 5L) {
        return VitalWarningState(VitalWarningType.LOW_HEALTH, "CRITICAL HEALTH: $health / $maxHealth", 0.3f + pulse * 0.7f)
    }
    if (hunger <= 4L) {
        return VitalWarningState(VitalWarningType.LOW_HUNGER, "STARVING: Hunger $hunger / 20", 0.2f + pulse * 0.6f)
    }
    if (!hasOxygenAtmosphere && oxygen <= 6) {
        return VitalWarningState(VitalWarningType.LOW_OXYGEN, "OXYGEN DEPLETING: ${oxygen}s", 0.4f + pulse * 0.6f)
    }
    return VitalWarningState(VitalWarningType.NONE, "", 0f)
}

object ProfileCodec {
    fun encodeSlots(slots: List<InventorySlot>): String {
        return slots.joinToString(";") { s ->
            if (s.isEmpty) "" else "${s.itemId}:${s.count}"
        }
    }

    fun decodeSlots(raw: String, expectedSize: Int = 36): List<InventorySlot> {
        if (raw.isBlank()) return List(expectedSize) { InventorySlot() }
        val parts = raw.split(";")
        return List(expectedSize) { idx ->
            val token = parts.getOrNull(idx) ?: ""
            if (token.isBlank()) {
                InventorySlot()
            } else {
                val sub = token.split(":")
                val id = sub.getOrNull(0) ?: ""
                val cnt = sub.getOrNull(1)?.toIntOrNull() ?: 1
                if (id.isBlank() || cnt <= 0) InventorySlot() else InventorySlot(id, cnt)
            }
        }
    }

    fun encodeLongMap(map: Map<String, Long>): String {
        return map.entries.joinToString(",") { "${it.key}:${it.value}" }
    }

    fun decodeLongMap(raw: String): Map<String, Long> {
        val map = LinkedHashMap<String, Long>()
        if (raw.isBlank()) return map
        for (item in raw.split(",")) {
            val parts = item.split(":")
            if (parts.size == 2) {
                val k = parts[0]
                val v = parts[1].toLongOrNull() ?: 0L
                map[k] = v
            }
        }
        return map
    }

    fun decodeCsv(raw: String): List<String> {
        if (raw.isBlank()) return emptyList()
        return raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }

    fun encodeCsv(list: List<String>): String = list.joinToString(",")
}

data class CommanderProfile(
    val accountId: Long = 0L,
    val commanderName: String = "Steve",
    val gameMode: String = GameMode.SURVIVAL.name,
    val activePlanetId: String = "earth",
    val equippedSuitId: String = "suit_basic",
    val equippedToolId: String = "tool_wood_pick",
    val xp: Long = 0L,
    val level: Long = 1L,
    val health: Long = 20L,
    val maxHealth: Long = 20L,
    val hunger: Long = 20L,
    val helmetId: String = "",
    val chestplateId: String = "",
    val leggingsId: String = "",
    val bootsId: String = "",
    val unlockedPlanets: List<String> = listOf("earth"),
    val defeatedBosses: List<String> = emptyList(),
    val completedMissions: List<String> = emptyList(),
    val unlockedAchievements: List<String> = emptyList(),
    val slots: List<InventorySlot> = defaultStartingSlots(),
    val chestSlots: List<InventorySlot> = List(27) { InventorySlot() },
    val furnaceInput: InventorySlot = InventorySlot(),
    val furnaceFuel: InventorySlot = InventorySlot(),
    val furnaceOutput: InventorySlot = InventorySlot(),
    val musicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val thirdPersonCamera: Boolean = false,
    val pickaxeUpgradeLevel: Int = 0,
    val weaponUpgradeLevel: Int = 0,
    val armorUpgradeLevel: Int = 0,
    val suitUpgradeLevel: Int = 0,
    val furnaceUpgradeLevel: Int = 0,
    val selectedCharacterId: String = CharacterCatalog.DEFAULT_CHARACTER_ID,
    val unlockedCharacters: List<String> = CharacterCatalog.STARTER_IDS,
    val graphicsQuality: String = "HIGH",
    val musicVolume: Float = 0.8f,
    val sfxVolume: Float = 0.9f,
    val lookSensitivity: Float = 1.0f,
    val touchControlsEnabled: Boolean = true,
    val customCharacterEncoded: String = ""
) {
    fun hotbarSlot(index: Int): InventorySlot =
        slots.getOrElse(index.coerceIn(0, 8)) { InventorySlot() }

    fun customCharacterConfig(): CustomCharacterConfig =
        CustomCharacterConfig.decode(customCharacterEncoded)

    fun activeCharacter(): CharacterDef =
        CharacterCatalog.getById(selectedCharacterId, customCharacterConfig())

    fun withEvaluatedCharacterUnlocks(): CommanderProfile {
        val nextUnlocked = CharacterCatalog.evaluateUnlockedCharacters(this)
        val nextSelected = CharacterCatalog.normalizeSelectedCharacter(selectedCharacterId, nextUnlocked)
        return if (nextUnlocked == unlockedCharacters && nextSelected == selectedCharacterId) {
            this
        } else {
            copy(unlockedCharacters = nextUnlocked, selectedCharacterId = nextSelected)
        }
    }

    fun countItem(itemId: String): Long {
        var total = 0L
        for (s in slots) {
            if (!s.isEmpty && s.itemId == itemId) {
                total += s.count
            }
        }
        return total
    }

    fun allItemCounts(): Map<String, Long> {
        val map = LinkedHashMap<String, Long>()
        for (s in slots) {
            if (!s.isEmpty) {
                map[s.itemId] = (map[s.itemId] ?: 0L) + s.count
            }
        }
        return map
    }

    fun totalArmorPoints(): Int {
        val gear = listOf(helmetId, chestplateId, leggingsId, bootsId, equippedSuitId)
        val base = gear.sumOf { id -> GameCatalog.getItem(id)?.armorDefense ?: 0 }
        val upgradeBonus = armorUpgradeLevel.coerceIn(0, MAX_UPGRADE_LEVEL) * 2
        val charBonus = when (activeCharacter().abilityType) {
            CharacterAbilityType.DEFENSE_ARMOR -> 4
            CharacterAbilityType.HEAVY_CARRY, CharacterAbilityType.ZENITH_SUPREME -> 2
            else -> 0
        }
        return (base + upgradeBonus + charBonus).coerceIn(0, 30)
    }

    fun effectiveMaxHealth(): Long {
        val suitHp = GameCatalog.getItem(equippedSuitId)?.suitMaxHpBonus ?: 0
        val upgradeHp = armorUpgradeLevel.coerceIn(0, MAX_UPGRADE_LEVEL) * 2
        val charHp = when (activeCharacter().abilityType) {
            CharacterAbilityType.DEFENSE_ARMOR -> 4
            CharacterAbilityType.HEAVY_CARRY -> 6
            CharacterAbilityType.ZENITH_SUPREME -> 8
            else -> 0
        }
        return (20L + suitHp + upgradeHp + charHp).coerceIn(20L, 48L)
    }

    fun effectiveMaxOxygen(): Int {
        val suitBonus = (GameCatalog.getItem(equippedSuitId)?.suitTier ?: 0) * 2
        val upgradeBonus = suitUpgradeLevel.coerceIn(0, MAX_UPGRADE_LEVEL) * 4
        val charO2 = when (activeCharacter().abilityType) {
            CharacterAbilityType.OXYGEN_EFFICIENCY -> 12
            CharacterAbilityType.ZENITH_SUPREME -> 10
            else -> 0
        }
        return (20 + suitBonus + upgradeBonus + charO2).coerceIn(20, 60)
    }

    fun upgradeLevelOf(track: UpgradeTrack): Int = when (track) {
        UpgradeTrack.MINING -> pickaxeUpgradeLevel
        UpgradeTrack.COMBAT -> weaponUpgradeLevel
        UpgradeTrack.ARMOR -> armorUpgradeLevel
        UpgradeTrack.SUIT -> suitUpgradeLevel
        UpgradeTrack.FURNACE -> furnaceUpgradeLevel
    }.coerceIn(0, MAX_UPGRADE_LEVEL)

    fun withUpgradeLevel(track: UpgradeTrack, nextLevel: Int): CommanderProfile {
        val clamped = nextLevel.coerceIn(0, MAX_UPGRADE_LEVEL)
        return when (track) {
            UpgradeTrack.MINING -> copy(pickaxeUpgradeLevel = clamped)
            UpgradeTrack.COMBAT -> copy(weaponUpgradeLevel = clamped)
            UpgradeTrack.ARMOR -> copy(armorUpgradeLevel = clamped)
            UpgradeTrack.SUIT -> copy(suitUpgradeLevel = clamped)
            UpgradeTrack.FURNACE -> copy(furnaceUpgradeLevel = clamped)
        }
    }

    fun totalUpgradeCount(): Int =
        pickaxeUpgradeLevel + weaponUpgradeLevel + armorUpgradeLevel + suitUpgradeLevel + furnaceUpgradeLevel

    fun addItem(itemId: String, amount: Int): CommanderProfile {
        if (amount <= 0 || itemId.isBlank()) return this
        val maxStack = (GameCatalog.getItem(itemId)?.maxStack ?: 64).coerceIn(1, 64)
        val mutable = normalizeSlots(slots).toMutableList()
        var remaining = amount

        if (maxStack > 1) {
            for (i in mutable.indices) {
                if (remaining <= 0) break
                val s = mutable[i]
                if (!s.isEmpty && s.itemId == itemId && s.count < maxStack) {
                    val add = minOf(remaining, maxStack - s.count)
                    mutable[i] = s.copy(count = s.count + add)
                    remaining -= add
                }
            }
        }
        for (i in mutable.indices) {
            if (remaining <= 0) break
            if (mutable[i].isEmpty) {
                val add = minOf(remaining, maxStack)
                mutable[i] = InventorySlot(itemId, add)
                remaining -= add
            }
        }
        return copy(slots = mutable)
    }

    fun consumeItem(itemId: String, amount: Int): CommanderProfile {
        if (amount <= 0) return this
        val mutable = normalizeSlots(slots).toMutableList()
        var remaining = amount
        for (i in mutable.indices) {
            if (remaining <= 0) break
            val s = mutable[i]
            if (!s.isEmpty && s.itemId == itemId) {
                val take = minOf(remaining, s.count)
                val left = s.count - take
                mutable[i] = if (left <= 0) InventorySlot() else s.copy(count = left)
                remaining -= take
            }
        }
        return copy(slots = mutable)
    }

    fun consumeFromSlot(slotIndex: Int, amount: Int = 1): CommanderProfile {
        val mutable = normalizeSlots(slots).toMutableList()
        if (slotIndex !in mutable.indices) return this
        val s = mutable[slotIndex]
        if (s.isEmpty) return this
        val left = s.count - amount
        mutable[slotIndex] = if (left <= 0) InventorySlot() else s.copy(count = left)
        return copy(slots = mutable)
    }

    fun swapOrMergeSlots(fromIdx: Int, toIdx: Int): CommanderProfile {
        if (fromIdx == toIdx) return this
        val mutable = normalizeSlots(slots).toMutableList()
        if (fromIdx !in mutable.indices || toIdx !in mutable.indices) return this
        val src = mutable[fromIdx]
        val dst = mutable[toIdx]
        if (src.isEmpty) return this

        if (!dst.isEmpty && dst.itemId == src.itemId) {
            val maxStack = (GameCatalog.getItem(src.itemId)?.maxStack ?: 64).coerceIn(1, 64)
            if (dst.count < maxStack) {
                val move = minOf(src.count, maxStack - dst.count)
                mutable[toIdx] = dst.copy(count = dst.count + move)
                val rem = src.count - move
                mutable[fromIdx] = if (rem <= 0) InventorySlot() else src.copy(count = rem)
                return copy(slots = mutable)
            }
        }
        mutable[toIdx] = src
        mutable[fromIdx] = dst
        return copy(slots = mutable)
    }

    fun setSlot(slotIndex: Int, slot: InventorySlot): CommanderProfile {
        val mutable = normalizeSlots(slots).toMutableList()
        if (slotIndex !in mutable.indices) return this
        mutable[slotIndex] = if (slot.isEmpty) InventorySlot() else slot
        return copy(slots = mutable)
    }

    fun usedSlotCount(): Int = normalizeSlots(slots).count { !it.isEmpty }
    fun usedChestSlotCount(): Int = normalizeSlots(chestSlots, CHEST_SLOTS).count { !it.isEmpty }
    fun totalStoredItemCount(): Long = slots.sumOf { if (it.isEmpty) 0L else it.count.toLong() }

    fun consolidateInventory(): CommanderProfile {
        val mutable = normalizeSlots(slots).toMutableList()
        for (h in 0 until HOTBAR_SLOTS) {
            val hs = mutable[h]
            if (hs.isEmpty) continue
            val maxStack = (GameCatalog.getItem(hs.itemId)?.maxStack ?: 64).coerceIn(1, 64)
            if (hs.count >= maxStack) continue
            var curCount = hs.count
            for (b in HOTBAR_SLOTS until TOTAL_SLOTS) {
                if (curCount >= maxStack) break
                val bs = mutable[b]
                if (!bs.isEmpty && bs.itemId == hs.itemId) {
                    val move = minOf(maxStack - curCount, bs.count)
                    curCount += move
                    val left = bs.count - move
                    mutable[b] = if (left <= 0) InventorySlot() else bs.copy(count = left)
                }
            }
            mutable[h] = hs.copy(count = curCount)
        }

        val backpackTotals = LinkedHashMap<String, Int>()
        val unstackables = ArrayList<InventorySlot>()
        for (b in HOTBAR_SLOTS until TOTAL_SLOTS) {
            val bs = mutable[b]
            if (bs.isEmpty) continue
            val maxStack = (GameCatalog.getItem(bs.itemId)?.maxStack ?: 64).coerceIn(1, 64)
            if (maxStack <= 1) {
                unstackables.add(bs)
            } else {
                backpackTotals[bs.itemId] = (backpackTotals[bs.itemId] ?: 0) + bs.count
            }
        }

        val consolidatedBackpack = ArrayList<InventorySlot>(TOTAL_SLOTS - HOTBAR_SLOTS)
        consolidatedBackpack.addAll(unstackables)
        for ((itemId, totalQty) in backpackTotals) {
            val maxStack = (GameCatalog.getItem(itemId)?.maxStack ?: 64).coerceIn(1, 64)
            var rem = totalQty
            while (rem > 0) {
                val qty = minOf(rem, maxStack)
                consolidatedBackpack.add(InventorySlot(itemId, qty))
                rem -= qty
            }
        }

        consolidatedBackpack.sortWith(
            compareBy<InventorySlot>(
                { slot ->
                    when (GameCatalog.getItem(slot.itemId)?.category) {
                        ItemCategory.TOOL -> 0
                        ItemCategory.WEAPON -> 1
                        ItemCategory.THROWABLE -> 2
                        ItemCategory.ARMOR -> 3
                        ItemCategory.SUIT -> 4
                        ItemCategory.FOOD -> 5
                        ItemCategory.SPECIAL -> 6
                        ItemCategory.TECH -> 7
                        ItemCategory.MATERIAL -> 8
                        ItemCategory.BLOCK -> 9
                        null -> 10
                    }
                },
                { slot -> GameCatalog.getItem(slot.itemId)?.name ?: slot.itemId },
                { slot -> -slot.count }
            )
        )

        val capacity = TOTAL_SLOTS - HOTBAR_SLOTS
        for (i in 0 until capacity) {
            mutable[HOTBAR_SLOTS + i] = consolidatedBackpack.getOrElse(i) { InventorySlot() }
        }
        return copy(slots = mutable)
    }

    fun moveSlotToHotbar(fromIdx: Int): CommanderProfile {
        if (fromIdx !in HOTBAR_SLOTS until TOTAL_SLOTS) return this
        val mutable = normalizeSlots(slots).toMutableList()
        val src = mutable[fromIdx]
        if (src.isEmpty) return this
        val maxStack = (GameCatalog.getItem(src.itemId)?.maxStack ?: 64).coerceIn(1, 64)

        var rem = src.count
        if (maxStack > 1) {
            for (h in 0 until HOTBAR_SLOTS) {
                if (rem <= 0) break
                val dst = mutable[h]
                if (!dst.isEmpty && dst.itemId == src.itemId && dst.count < maxStack) {
                    val add = minOf(rem, maxStack - dst.count)
                    mutable[h] = dst.copy(count = dst.count + add)
                    rem -= add
                }
            }
        }
        if (rem <= 0) {
            mutable[fromIdx] = InventorySlot()
            return copy(slots = mutable)
        }
        for (h in 0 until HOTBAR_SLOTS) {
            if (mutable[h].isEmpty) {
                mutable[h] = src.copy(count = rem)
                mutable[fromIdx] = InventorySlot()
                return copy(slots = mutable)
            }
        }
        val old0 = mutable[0]
        mutable[0] = src.copy(count = rem)
        mutable[fromIdx] = old0
        return copy(slots = mutable)
    }

    fun splitStackHalf(slotIndex: Int): CommanderProfile {
        val mutable = normalizeSlots(slots).toMutableList()
        val src = mutable.getOrNull(slotIndex) ?: return this
        if (src.isEmpty || src.count < 2) return this
        val half = src.count / 2
        val stay = src.count - half
        val emptyIdx = (HOTBAR_SLOTS until TOTAL_SLOTS).firstOrNull { mutable[it].isEmpty }
            ?: (0 until HOTBAR_SLOTS).firstOrNull { mutable[it].isEmpty }
            ?: return this
        mutable[slotIndex] = src.copy(count = stay)
        mutable[emptyIdx] = src.copy(count = half)
        return copy(slots = mutable)
    }

    companion object {
        const val TOTAL_SLOTS = 36
        const val HOTBAR_SLOTS = 9
        const val CHEST_SLOTS = 27
        const val MAX_UPGRADE_LEVEL = 5

        fun normalizeSlots(input: List<InventorySlot>, size: Int = TOTAL_SLOTS): List<InventorySlot> {
            return List(size) { idx ->
                val s = input.getOrNull(idx)
                if (s == null || s.isEmpty) InventorySlot() else s
            }
        }

        fun defaultStartingSlots(): List<InventorySlot> {
            val list = MutableList(TOTAL_SLOTS) { InventorySlot() }
            list[0] = InventorySlot("tool_wood_pick", 1)
            list[1] = InventorySlot("weapon_wood_sword", 1)
            list[2] = InventorySlot("OAK_PLANKS", 16)
            list[3] = InventorySlot("TORCH", 8)
            list[4] = InventorySlot("CRAFTING_TABLE", 1)
            list[5] = InventorySlot("APPLE", 4)
            list[6] = InventorySlot("weapon_plasma_blaster", 1)
            list[7] = InventorySlot("throw_fizz_bottle", 6)
            list[8] = InventorySlot("throw_smooth_stone", 8)
            list[9] = InventorySlot("PLASMA_CELL", 24)
            list[10] = InventorySlot("weapon_foam_mallet", 1)
            list[11] = InventorySlot("throw_potion_bottle", 4)
            list[12] = InventorySlot("throw_plasma_orb", 4)
            list[13] = InventorySlot("MED_SPRAY", 2)
            return list
        }
    }
}

enum class UpgradeTrack(
    val id: String,
    val title: String,
    val bonusPerLevelLabel: String
) {
    MINING("mining", "Efficiency & Fortune", "+25% Mining Speed & +12% Bonus Ore Drop / lvl"),
    COMBAT("combat", "Sharpness & Crit", "+3 Melee Damage & Faster Swing / lvl"),
    ARMOR("armor", "Protection & Vitality", "+2 Armor & +2 Max Health / lvl"),
    SUIT("suit", "Exo-Suit & Oxygen", "+4 Max Oxygen & +8% Move Speed / lvl"),
    FURNACE("furnace", "Redstone Overclock", "+1 Bonus Smelt Output & +25% Smelt XP / lvl");

    fun xpCostForNextLevel(currentLevel: Int): Long = 40L + currentLevel * 35L

    fun materialCostsForNextLevel(currentLevel: Int): Map<String, Int> {
        val step = currentLevel + 1
        return when (this) {
            MINING -> when {
                step <= 2 -> mapOf("IRON_INGOT" to step * 2, "REDSTONE" to step)
                step <= 4 -> mapOf("DIAMOND" to step - 1, "REDSTONE" to step)
                else -> mapOf("TITANIUM_ORE" to 3, "SOLAR_CORE" to 1)
            }
            COMBAT -> when {
                step <= 2 -> mapOf("IRON_INGOT" to step * 2, "REDSTONE" to step)
                step <= 4 -> mapOf("DIAMOND" to step - 1, "LAPIS" to step)
                else -> mapOf("SOLAR_CORE" to 2, "DIAMOND" to 2)
            }
            ARMOR -> when {
                step <= 2 -> mapOf("IRON_INGOT" to step * 3)
                step <= 4 -> mapOf("DIAMOND" to step, "LAPIS" to 2)
                else -> mapOf("TITANIUM_ORE" to 3, "SOLAR_CORE" to 2)
            }
            SUIT -> when {
                step <= 2 -> mapOf("REDSTONE" to step * 2, "GOLD_INGOT" to step)
                step <= 4 -> mapOf("HELIUM_CRYSTAL" to step - 1, "REDSTONE" to 3)
                else -> mapOf("HELIUM_CRYSTAL" to 3, "SOLAR_CORE" to 2)
            }
            FURNACE -> when {
                step <= 2 -> mapOf("COAL" to step * 3, "REDSTONE" to step * 2)
                step <= 4 -> mapOf("GOLD_INGOT" to step, "REDSTONE" to 3)
                else -> mapOf("SOLAR_STONE" to 3, "REDSTONE" to 4)
            }
        }
    }
}

data class PlanetDelta(
    val accountId: Long = 0L,
    val worldId: String = "default",
    val planetId: String = "",
    val seed: Long = 133742L,
    val deltas: Map<String, Long> = emptyMap()
)

data class SavedWorldSummary(
    val worldId: String,
    val name: String,
    val seed: Long,
    val gameMode: String = "SURVIVAL",
    val activePlanetId: String = "earth",
    val createdAtMs: Long = 0L,
    val lastPlayedAtMs: Long = 0L
)

object WorldSeedHelper {
    fun resolveOptionalSeed(seedText: String?, fallbackSalt: Long): Long {
        val trimmed = seedText?.trim().orEmpty()
        if (trimmed.isEmpty()) {
            return (kotlin.math.abs(fallbackSalt) % 8999999L) + 100000L
        }
        val parsed = trimmed.toLongOrNull()
        if (parsed != null) {
            return kotlin.math.abs(parsed).coerceAtLeast(1L)
        }
        var h = 2166136261L
        for (ch in trimmed) {
            h = h xor ch.code.toLong()
            h *= 16777619L
        }
        return (kotlin.math.abs(h) % 99999999L).coerceAtLeast(1L)
    }

    fun planetSeedForWorld(baseWorldSeed: Long, planetId: String): Long {
        if (planetId == "earth") return baseWorldSeed.coerceAtLeast(1L)
        var h = baseWorldSeed xor 0x9E3779B9L
        for (ch in planetId) {
            h = ((h * 31L) + ch.code.toLong()) and 0x7FFFFFFFL
        }
        return (h + 1337L) and 0x7FFFFFFFL
    }

    fun scopedPlanetKey(worldId: String, planetId: String): String {
        val cleanWorld = worldId.trim().ifBlank { "default" }
        return if (cleanWorld == "default") planetId else "$cleanWorld:$planetId"
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
