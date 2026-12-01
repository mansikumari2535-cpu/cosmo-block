package com.example.data

enum class ToolType {
    NONE,
    PICKAXE,
    AXE,
    SHOVEL,
    SWORD
}

enum class ArmorSlot {
    HELMET,
    CHESTPLATE,
    LEGGINGS,
    BOOTS
}

enum class ItemCategory {
    BLOCK,
    TOOL,
    WEAPON,
    ARMOR,
    SUIT,
    FOOD,
    MATERIAL,
    TECH
}

enum class BlockType(
    val id: Int,
    val displayName: String,
    val hardness: Float,
    val solid: Boolean,
    val transparent: Boolean,
    val emissive: Boolean = false,
    val preferredTool: ToolType = ToolType.NONE,
    val minToolTier: Int = 0,
    val dropItemId: String? = null,
    val primaryColor: Int,
    val secondaryColor: Int,
    val accentColor: Int
) {
    AIR(0, "Air", 0f, false, true, false, ToolType.NONE, 0, null, 0x00000000, 0x00000000, 0x00000000),
    GRASS(1, "Grass Block", 0.6f, true, false, false, ToolType.SHOVEL, 0, "DIRT", 0xFF5D9E3F.toInt(), 0xFF47802D.toInt(), 0xFF866043.toInt()),
    DIRT(2, "Dirt", 0.5f, true, false, false, ToolType.SHOVEL, 0, "DIRT", 0xFF866043.toInt(), 0xFF6E4B32.toInt(), 0xFF9C7252.toInt()),
    STONE(3, "Stone", 1.5f, true, false, false, ToolType.PICKAXE, 0, "COBBLESTONE", 0xFF7D7D7D.toInt(), 0xFF686868.toInt(), 0xFF939393.toInt()),
    COBBLESTONE(4, "Cobblestone", 2.0f, true, false, false, ToolType.PICKAXE, 0, "COBBLESTONE", 0xFF767676.toInt(), 0xFF555555.toInt(), 0xFF969696.toInt()),
    DEEPSLATE(5, "Deepslate", 2.8f, true, false, false, ToolType.PICKAXE, 1, "DEEPSLATE", 0xFF4D4D54.toInt(), 0xFF38383F.toInt(), 0xFF63636C.toInt()),
    BEDROCK(6, "Bedrock", 999f, true, false, false, ToolType.PICKAXE, 99, null, 0xFF343434.toInt(), 0xFF1A1A1A.toInt(), 0xFF5A5A5A.toInt()),
    SAND(7, "Sand", 0.5f, true, false, false, ToolType.SHOVEL, 0, "SAND", 0xFFDFD29A.toInt(), 0xFFCDBB7E.toInt(), 0xFFEDE3B6.toInt()),
    SANDSTONE(8, "Sandstone", 0.9f, true, false, false, ToolType.PICKAXE, 0, "SANDSTONE", 0xFFD9C789.toInt(), 0xFFC4AF6E.toInt(), 0xFFE8DBA4.toInt()),
    GRAVEL(9, "Gravel", 0.6f, true, false, false, ToolType.SHOVEL, 0, "GRAVEL", 0xFF847E7E.toInt(), 0xFF6B6565.toInt(), 0xFF9E9696.toInt()),
    OAK_LOG(10, "Oak Log", 1.2f, true, false, false, ToolType.AXE, 0, "OAK_LOG", 0xFF6B5130.toInt(), 0xFF4B371E.toInt(), 0xFFB8945F.toInt()),
    OAK_PLANKS(11, "Oak Planks", 1.1f, true, false, false, ToolType.AXE, 0, "OAK_PLANKS", 0xFFA2824E.toInt(), 0xFF896B3E.toInt(), 0xFFBA9862.toInt()),
    OAK_LEAVES(12, "Oak Leaves", 0.25f, true, false, false, ToolType.NONE, 0, "OAK_LEAVES", 0xFF3A7E28.toInt(), 0xFF285D1A.toInt(), 0xFF51A33B.toInt()),
    BIRCH_LOG(13, "Birch Log", 1.2f, true, false, false, ToolType.AXE, 0, "BIRCH_LOG", 0xFFD9D6CE.toInt(), 0xFF474540.toInt(), 0xFFC8B27A.toInt()),
    BIRCH_LEAVES(14, "Birch Leaves", 0.25f, true, false, false, ToolType.NONE, 0, "BIRCH_LEAVES", 0xFF5D8E40.toInt(), 0xFF446D2D.toInt(), 0xFF79AD58.toInt()),
    SPRUCE_LOG(15, "Spruce Log", 1.2f, true, false, false, ToolType.AXE, 0, "SPRUCE_LOG", 0xFF3E2916.toInt(), 0xFF291A0D.toInt(), 0xFF7D5C3B.toInt()),
    SPRUCE_LEAVES(16, "Spruce Leaves", 0.25f, true, false, false, ToolType.NONE, 0, "SPRUCE_LEAVES", 0xFF2E5434.toInt(), 0xFF1F3C24.toInt(), 0xFF42734A.toInt()),
    WATER(17, "Water", 999f, false, true, false, ToolType.NONE, 99, null, 0xAA2B5FE8.toInt(), 0xAA1F4AC4.toInt(), 0xAA5687FA.toInt()),
    LAVA(18, "Lava", 999f, false, false, true, ToolType.NONE, 99, null, 0xFFFF5E00.toInt(), 0xFFD93600.toInt(), 0xFFFFD000.toInt()),
    COAL_ORE(19, "Coal Ore", 2.0f, true, false, false, ToolType.PICKAXE, 0, "COAL", 0xFF7A7A7A.toInt(), 0xFF1E1E1E.toInt(), 0xFF3A3A3A.toInt()),
    COPPER_ORE(20, "Copper Ore", 2.2f, true, false, false, ToolType.PICKAXE, 1, "COPPER_ORE", 0xFF7A7A7A.toInt(), 0xFFDA7148.toInt(), 0xFF47A688.toInt()),
    IRON_ORE(21, "Iron Ore", 2.4f, true, false, false, ToolType.PICKAXE, 1, "RAW_IRON", 0xFF7A7A7A.toInt(), 0xFFD8AF93.toInt(), 0xFFF2D4BE.toInt()),
    GOLD_ORE(22, "Gold Ore", 2.6f, true, false, false, ToolType.PICKAXE, 2, "RAW_GOLD", 0xFF7A7A7A.toInt(), 0xFFFCEE4B.toInt(), 0xFFFFB703.toInt()),
    REDSTONE_ORE(23, "Redstone Ore", 2.6f, true, false, true, ToolType.PICKAXE, 2, "REDSTONE", 0xFF7A7A7A.toInt(), 0xFFE61919.toInt(), 0xFFFF6666.toInt()),
    LAPIS_ORE(24, "Lapis Ore", 2.5f, true, false, false, ToolType.PICKAXE, 1, "LAPIS", 0xFF7A7A7A.toInt(), 0xFF1D47B8.toInt(), 0xFF4E82FA.toInt()),
    DIAMOND_ORE(25, "Diamond Ore", 3.2f, true, false, true, ToolType.PICKAXE, 2, "DIAMOND", 0xFF7A7A7A.toInt(), 0xFF3DE8E0.toInt(), 0xFFA6FFF9.toInt()),
    EMERALD_ORE(26, "Emerald Ore", 3.2f, true, false, true, ToolType.PICKAXE, 2, "EMERALD", 0xFF7A7A7A.toInt(), 0xFF17DD62.toInt(), 0xFF8CFFAE.toInt()),
    CRAFTING_TABLE(27, "Crafting Table", 1.2f, true, false, false, ToolType.AXE, 0, "CRAFTING_TABLE", 0xFF9F7143.toInt(), 0xFF6B4727.toInt(), 0xFFC79B68.toInt()),
    FURNACE(28, "Furnace", 2.0f, true, false, true, ToolType.PICKAXE, 0, "FURNACE", 0xFF7E7E7E.toInt(), 0xFF474747.toInt(), 0xFFFF6A00.toInt()),
    STORAGE_CHEST(29, "Chest", 1.3f, true, false, false, ToolType.AXE, 0, "STORAGE_CHEST", 0xFF9E7037.toInt(), 0xFF5A3D19.toInt(), 0xFFD9DCE0.toInt()),
    TORCH(30, "Torch", 0.15f, false, true, true, ToolType.NONE, 0, "TORCH", 0xFF7A562E.toInt(), 0xFFFFA800.toInt(), 0xFFFFFF99.toInt()),
    GLASS(31, "Glass", 0.45f, true, true, false, ToolType.NONE, 0, "GLASS", 0x44A8E0FF.toInt(), 0x99CBEFFF.toInt(), 0xDDFFFFFF.toInt()),
    BRICKS(32, "Bricks", 2.0f, true, false, false, ToolType.PICKAXE, 0, "BRICKS", 0xFF9B4B3B.toInt(), 0xFFB8B3AA.toInt(), 0xFF7A382B.toInt()),
    BOOKSHELF(33, "Bookshelf", 1.1f, true, false, false, ToolType.AXE, 0, "BOOKSHELF", 0xFFA2824E.toInt(), 0xFF3E2916.toInt(), 0xFFD14B3E.toInt()),
    TNT(34, "TNT", 0.35f, true, false, false, ToolType.NONE, 0, "TNT", 0xFFDB3527.toInt(), 0xFFECECEC.toInt(), 0xFF212121.toInt()),
    OBSIDIAN(35, "Obsidian", 6.5f, true, false, false, ToolType.PICKAXE, 3, "OBSIDIAN", 0xFF1F1630.toInt(), 0xFF100B1A.toInt(), 0xFF5B3B8C.toInt()),
    WOOL_WHITE(36, "White Wool", 0.5f, true, false, false, ToolType.NONE, 0, "WOOL_WHITE", 0xFFEAEAEA.toInt(), 0xFFD0D0D0.toInt(), 0xFFFFFFFF.toInt()),
    SNOW_GRASS(37, "Snowy Grass", 0.6f, true, false, false, ToolType.SHOVEL, 0, "DIRT", 0xFFF2F7FA.toInt(), 0xFFD6E6EE.toInt(), 0xFF866043.toInt()),
    SNOW_BLOCK(38, "Snow Block", 0.4f, true, false, false, ToolType.SHOVEL, 0, "SNOW_BLOCK", 0xFFF0F8FC.toInt(), 0xFFD9EAF2.toInt(), 0xFFFFFFFF.toInt()),
    ICE(39, "Packed Ice", 0.7f, true, true, false, ToolType.PICKAXE, 0, "ICE", 0xBB84C3FF.toInt(), 0xBB62A8F5.toInt(), 0xDDBBE4FF.toInt()),
    CACTUS(40, "Cactus", 0.4f, true, false, false, ToolType.NONE, 0, "CACTUS", 0xFF2D7D28.toInt(), 0xFF1E591A.toInt(), 0xFF6BC456.toInt()),
    PUMPKIN(41, "Jack o'Lantern", 0.6f, true, false, true, ToolType.AXE, 0, "PUMPKIN", 0xFFD47B19.toInt(), 0xFF9E530B.toInt(), 0xFFFFE566.toInt()),
    NETHERRACK(42, "Netherrack", 0.9f, true, false, false, ToolType.PICKAXE, 0, "NETHERRACK", 0xFF6E2929.toInt(), 0xFF521B1B.toInt(), 0xFF8C3B3B.toInt()),
    GLOWSTONE(43, "Glowstone", 0.5f, true, false, true, ToolType.NONE, 0, "GLOWSTONE", 0xFFF6C35A.toInt(), 0xFFB87F24.toInt(), 0xFFFFF2A6.toInt()),
    END_STONE(44, "End Stone", 2.0f, true, false, false, ToolType.PICKAXE, 0, "END_STONE", 0xFFDEE09C.toInt(), 0xFFC2C482.toInt(), 0xFFF0F2BE.toInt()),
    STEEL_PLATING(45, "Iron Block", 2.6f, true, false, false, ToolType.PICKAXE, 1, "STEEL_PLATING", 0xFFDADADA.toInt(), 0xFFB2B2B2.toInt(), 0xFFFFFFFF.toInt()),
    LAUNCHPAD(46, "Portal Warp Pad", 99f, true, false, true, ToolType.PICKAXE, 0, null, 0xFF1F1630.toInt(), 0xFF00E5FF.toInt(), 0xFF9D4EDD.toInt()),
    LUNAR_REGOLITH(47, "Lunar Regolith", 1.0f, true, false, false, ToolType.SHOVEL, 0, "LUNAR_REGOLITH", 0xFF8C929E.toInt(), 0xFF747A86.toInt(), 0xFFA7AEB8.toInt()),
    TITANIUM_ORE(48, "Titanium Ore", 2.8f, true, false, false, ToolType.PICKAXE, 2, "TITANIUM_ORE", 0xFF7A818E.toInt(), 0xFFCBD5E1.toInt(), 0xFF38BDF8.toInt()),
    HELIUM_CRYSTAL(49, "Helium Crystal", 2.5f, true, false, true, ToolType.PICKAXE, 2, "HELIUM_CRYSTAL", 0xFF6D28D9.toInt(), 0xFF00E5FF.toInt(), 0xFFC4B5FD.toInt()),
    RED_SAND(50, "Red Sand", 0.6f, true, false, false, ToolType.SHOVEL, 0, "RED_SAND", 0xFFB54A33.toInt(), 0xFF9C3B26.toInt(), 0xFFD46348.toInt()),
    MARTIAN_ROCK(51, "Terracotta", 1.5f, true, false, false, ToolType.PICKAXE, 0, "MARTIAN_ROCK", 0xFF9E4B35.toInt(), 0xFF7D3624.toInt(), 0xFFBA624B.toInt()),
    SOLAR_STONE(52, "Magma Block", 2.2f, true, false, true, ToolType.PICKAXE, 1, "SOLAR_STONE", 0xFFFF6D00.toInt(), 0xFF4A180D.toInt(), 0xFFFFD600.toInt()),
    SOLAR_CORE(53, "Starheart Ore", 3.6f, true, false, true, ToolType.PICKAXE, 3, "SOLAR_CORE", 0xFFFF9100.toInt(), 0xFFFFEA00.toInt(), 0xFFFFFFFF.toInt()),
    TROPHY_BLOCK(54, "Dragon Trophy", 2.0f, true, false, true, ToolType.PICKAXE, 0, "TROPHY_BLOCK", 0xFF9D4EDD.toInt(), 0xFF00E5FF.toInt(), 0xFFFFB703.toInt()),
    REDSTONE_WIRE(55, "Redstone Wire", 0.1f, false, false, false, ToolType.NONE, 0, "REDSTONE", 0xFF8C1414.toInt(), 0xFF590A0A.toInt(), 0xFFB82525.toInt()),
    REDSTONE_LAMP(56, "Redstone Lamp", 0.3f, true, false, true, ToolType.PICKAXE, 0, "REDSTONE_LAMP", 0xFF593E2B.toInt(), 0xFFFFAA00.toInt(), 0xFFD18800.toInt()),
    REDSTONE_TORCH(57, "Redstone Torch", 0.1f, false, true, true, ToolType.NONE, 0, "REDSTONE_TORCH", 0xFF7A2E2E.toInt(), 0xFFFF3333.toInt(), 0xFFFF6666.toInt()),
    LEVER_OFF(58, "Lever", 0.5f, false, true, false, ToolType.NONE, 0, "LEVER_OFF", 0xFF707070.toInt(), 0xFF404040.toInt(), 0xFFB0B0B0.toInt()),
    LEVER_ON(59, "Powered Lever", 0.5f, false, true, true, ToolType.NONE, 0, "LEVER_OFF", 0xFF707070.toInt(), 0xFF00E5FF.toInt(), 0xFFFFFFFF.toInt()),
    PISTON(60, "Piston", 1.5f, true, false, false, ToolType.PICKAXE, 0, "PISTON", 0xFF8F8F8F.toInt(), 0xFF6B5A42.toInt(), 0xFFB8B8B8.toInt()),
    STICKY_PISTON(61, "Sticky Piston", 1.5f, true, false, false, ToolType.PICKAXE, 0, "STICKY_PISTON", 0xFF388E3C.toInt(), 0xFF6B5A42.toInt(), 0xFF81C784.toInt()),
    DISPENSER(62, "Dispenser", 3.5f, true, false, false, ToolType.PICKAXE, 1, "DISPENSER", 0xFF5E5E5E.toInt(), 0xFF383838.toInt(), 0xFF9E9E9E.toInt());

    companion object {
        fun fromId(id: Int): BlockType = entries.firstOrNull { it.id == id } ?: AIR
    }
}

data class GameItem(
    val id: String,
    val name: String,
    val category: ItemCategory,
    val maxStack: Int = 64,
    val blockType: BlockType? = null,
    val toolType: ToolType = ToolType.NONE,
    val toolTier: Int = 0,
    val attackDamageBonus: Float = 0f,
    val miningSpeedMultiplier: Float = 1f,
    val armorDefense: Int = 0,
    val armorSlot: ArmorSlot? = null,
    val foodRestoresHunger: Int = 0,
    val fuelBurnTimeTicks: Int = 0,
    val suitTier: Int = 0,
    val suitMaxHpBonus: Int = 0,
    val colorArgb: Int
) {
    val description: String get() = name
    val fuelTicks: Int get() = fuelBurnTimeTicks
    val foodRestore: Int get() = foodRestoresHunger
    val healRestore: Int get() = 0
    val miningPower: Float get() = miningSpeedMultiplier
    val attackDamage: Float get() = attackDamageBonus
}

data class CraftingRecipe(
    val resultItemId: String,
    val resultCount: Int,
    val isShaped: Boolean = true,
    val grid2x2: List<String>? = null,
    val ingredients: Map<String, Int> = emptyMap(),
    val requiresCraftingTable: Boolean = false,
    val pattern: List<String> = grid2x2 ?: emptyList(),
    val explicitPatternKey: Map<Char, String> = emptyMap(),
    val unlockPlanetUnlockId: String? = null,
    val id: String = resultItemId
) {
    val patternKey: Map<Char, String> get() {
        if (explicitPatternKey.isNotEmpty()) return explicitPatternKey
        val map = mutableMapOf<Char, String>()
        for ((k, _) in ingredients) {
            when (k) {
                "OAK_LOG" -> map['O'] = k
                "BIRCH_LOG" -> map['B'] = k
                "SPRUCE_LOG" -> map['S'] = k
                "OAK_PLANKS" -> map['P'] = k
                "COBBLESTONE" -> map['C'] = k
                "STICK" -> map['S'] = k
                "SAND" -> if (!map.containsKey('S')) map['S'] = k else map['A'] = k
                "GUNPOWDER" -> map['G'] = k
                "GLOWSTONE" -> map['D'] = k
                "REDSTONE" -> map['R'] = k
                "IRON_INGOT" -> map['I'] = k
                "DIAMOND" -> map['D'] = k
                "COAL" -> map['C'] = k
                "BLAZE_POWDER" -> map['D'] = k
                "ENDER_PEARL" -> map['E'] = k
                "ENERGY_CORE" -> map['C'] = k
                "SOLAR_CORE" -> map['S'] = k
                "OBSIDIAN" -> map['C'] = k
                else -> map[k.first()] = k
            }
        }
        return map
    }
    val gridSize: Int get() = if (pattern.isNotEmpty()) (if ((pattern.maxOfOrNull { it.length } ?: 1) <= 2 && pattern.size <= 2) 2 else 3) else 1
    val category: ItemCategory get() = GameCatalog.getItem(resultItemId)?.category ?: ItemCategory.MATERIAL
    val outputId: String get() = resultItemId
    val outputCount: Int get() = resultCount
    val xpReward: Float get() = 0.5f
    val requiresTable: Boolean get() = requiresCraftingTable
}

data class BossDef(
    val id: String,
    val name: String,
    val title: String,
    val maxHp: Int,
    val attackDamage: Int,
    val primaryColor: Int,
    val accentColor: Int,
    val scale: Float,
    val abilityName: String,
    val rewardXp: Long,
    val rewardItems: Map<String, Int>
)

data class PlanetDef(
    val id: String,
    val name: String,
    val subtitle: String,
    val description: String,
    val orderIndex: Int,
    val skyTopColor: Int,
    val skyHorizonColor: Int,
    val fogColor: Int,
    val baseBlock: BlockType,
    val fillBlock: BlockType,
    val surfaceBlock: BlockType,
    val hasOxygen: Boolean,
    val gravity: Float,
    val hasDayNight: Boolean,
    val enemyHp: Int,
    val enemyDamage: Int,
    val boss: BossDef?,
    val themeAccentArgb: Int
) {
    val fogDensity: Float = 0.05f
    val requiredSuitTier: Int = 0
    val order: Int get() = orderIndex
    val hazardLabel: String get() = if (hasOxygen) "Breathable Atmosphere" else "Hazardous Vacuum / No Oxygen"
    val unlockKeyItemId: String? = null
}

data class SmeltingRecipe(
    val inputId: String,
    val outputId: String,
    val outputCount: Int = 1,
    val xpReward: Float = 0.5f
)

data class MissionDef(
    val id: String,
    val title: String,
    val description: String,
    val rewardXp: Long,
    val isCompleted: (CommanderProfile) -> Boolean
) {
    val checkCompleted: (CommanderProfile) -> Boolean get() = isCompleted
}

object CraftingMatcher {
    fun matchGridRecipe(grid: List<String>, gridSize: Int): CraftingRecipe? {
        val nonEmpties = grid.filter { it.isNotBlank() }
        if (nonEmpties.isEmpty()) return null

        // Normalize grid (strip leading/trailing empty rows/cols)
        val rows = gridSize
        val cols = gridSize
        var minR = rows
        var maxR = -1
        var minC = cols
        var maxC = -1

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (grid[r * cols + c].isNotBlank()) {
                    if (r < minR) minR = r
                    if (r > maxR) maxR = r
                    if (c < minC) minC = c
                    if (c > maxC) maxC = c
                }
            }
        }
        if (minR > maxR || minC > maxC) return null

        val subH = maxR - minR + 1
        val subW = maxC - minC + 1
        val subGrid = ArrayList<String>(subH * subW)
        for (r in minR..maxR) {
            for (c in minC..maxC) {
                subGrid.add(grid[r * cols + c])
            }
        }

        for (recipe in GameCatalog.recipes) {
            if (recipe.isShaped && recipe.grid2x2 != null) {
                val rGrid = recipe.grid2x2
                val rH = if (rGrid.size <= 2) 2 else 3
                val rW = if (rGrid.size <= 2) 2 else (rGrid.firstOrNull()?.length ?: 2)
                if (subH == rH && subW == rW) {
                    var match = true
                    for (r in 0 until rH) {
                        for (c in 0 until rW) {
                            val expected = rGrid.getOrNull(r)?.getOrNull(c)?.toString() ?: ""
                            val actual = subGrid[r * subW + c]
                            if (expected != actual) {
                                match = false
                                break
                            }
                        }
                        if (!match) break
                    }
                    if (match) return recipe
                }
            } else if (!recipe.isShaped && recipe.ingredients != null) {
                val actualCounts = HashMap<String, Int>()
                for (item in nonEmpties) {
                    actualCounts[item] = (actualCounts[item] ?: 0) + 1
                }
                if (actualCounts == recipe.ingredients) {
                    return recipe
                }
            }
        }
        return null
    }
}

object GameCatalog {
    val items: List<GameItem> = listOf(
        GameItem("DIRT", "Dirt", ItemCategory.BLOCK, 64, BlockType.DIRT, colorArgb = 0xFF866043.toInt()),
        GameItem("COBBLESTONE", "Cobblestone", ItemCategory.BLOCK, 64, BlockType.COBBLESTONE, colorArgb = 0xFF767676.toInt()),
        GameItem("DEEPSLATE", "Deepslate", ItemCategory.BLOCK, 64, BlockType.DEEPSLATE, colorArgb = 0xFF4D4D54.toInt()),
        GameItem("SAND", "Sand", ItemCategory.BLOCK, 64, BlockType.SAND, colorArgb = 0xFFDFD29A.toInt()),
        GameItem("SANDSTONE", "Sandstone", ItemCategory.BLOCK, 64, BlockType.SANDSTONE, colorArgb = 0xFFD9C789.toInt()),
        GameItem("GRAVEL", "Gravel", ItemCategory.BLOCK, 64, BlockType.GRAVEL, colorArgb = 0xFF847E7E.toInt()),
        GameItem("OAK_LOG", "Oak Log", ItemCategory.BLOCK, 64, BlockType.OAK_LOG, fuelBurnTimeTicks = 300, colorArgb = 0xFF6B5130.toInt()),
        GameItem("OAK_PLANKS", "Oak Planks", ItemCategory.BLOCK, 64, BlockType.OAK_PLANKS, fuelBurnTimeTicks = 300, colorArgb = 0xFFA2824E.toInt()),
        GameItem("OAK_LEAVES", "Oak Leaves", ItemCategory.BLOCK, 64, BlockType.OAK_LEAVES, colorArgb = 0xFF3A7E28.toInt()),
        GameItem("BIRCH_LOG", "Birch Log", ItemCategory.BLOCK, 64, BlockType.BIRCH_LOG, fuelBurnTimeTicks = 300, colorArgb = 0xFFD9D6CE.toInt()),
        GameItem("SPRUCE_LOG", "Spruce Log", ItemCategory.BLOCK, 64, BlockType.SPRUCE_LOG, fuelBurnTimeTicks = 300, colorArgb = 0xFF3E2916.toInt()),
        GameItem("COAL", "Coal", ItemCategory.MATERIAL, 64, fuelBurnTimeTicks = 1600, colorArgb = 0xFF2B2B2B.toInt()),
        GameItem("COPPER_ORE", "Copper Ore", ItemCategory.MATERIAL, 64, BlockType.COPPER_ORE, colorArgb = 0xFFDA7148.toInt()),
        GameItem("RAW_IRON", "Raw Iron", ItemCategory.MATERIAL, 64, colorArgb = 0xFFD8AF93.toInt()),
        GameItem("IRON_INGOT", "Iron Ingot", ItemCategory.MATERIAL, 64, colorArgb = 0xFFE2E8F0.toInt()),
        GameItem("RAW_GOLD", "Raw Gold", ItemCategory.MATERIAL, 64, colorArgb = 0xFFFCEE4B.toInt()),
        GameItem("GOLD_INGOT", "Gold Ingot", ItemCategory.MATERIAL, 64, colorArgb = 0xFFFFB703.toInt()),
        GameItem("REDSTONE", "Redstone Dust", ItemCategory.MATERIAL, 64, colorArgb = 0xFFE61919.toInt()),
        GameItem("LAPIS", "Lapis Lazuli", ItemCategory.MATERIAL, 64, colorArgb = 0xFF1D47B8.toInt()),
        GameItem("DIAMOND", "Diamond", ItemCategory.MATERIAL, 64, colorArgb = 0xFF3DE8E0.toInt()),
        GameItem("EMERALD", "Emerald", ItemCategory.MATERIAL, 64, colorArgb = 0xFF17DD62.toInt()),
        GameItem("CRAFTING_TABLE", "Crafting Table", ItemCategory.BLOCK, 64, BlockType.CRAFTING_TABLE, fuelBurnTimeTicks = 300, colorArgb = 0xFF9F7143.toInt()),
        GameItem("FURNACE", "Furnace", ItemCategory.BLOCK, 64, BlockType.FURNACE, colorArgb = 0xFF7E7E7E.toInt()),
        GameItem("STORAGE_CHEST", "Chest", ItemCategory.BLOCK, 64, BlockType.STORAGE_CHEST, fuelBurnTimeTicks = 300, colorArgb = 0xFF9E7037.toInt()),
        GameItem("TORCH", "Torch", ItemCategory.BLOCK, 64, BlockType.TORCH, colorArgb = 0xFFFFA800.toInt()),
        GameItem("GLASS", "Glass", ItemCategory.BLOCK, 64, BlockType.GLASS, colorArgb = 0xFFCBEFFF.toInt()),
        GameItem("BRICKS", "Bricks", ItemCategory.BLOCK, 64, BlockType.BRICKS, colorArgb = 0xFF9B4B3B.toInt()),
        GameItem("BOOKSHELF", "Bookshelf", ItemCategory.BLOCK, 64, BlockType.BOOKSHELF, fuelBurnTimeTicks = 300, colorArgb = 0xFFA2824E.toInt()),
        GameItem("TNT", "TNT", ItemCategory.BLOCK, 64, BlockType.TNT, colorArgb = 0xFFDB3527.toInt()),
        GameItem("OBSIDIAN", "Obsidian", ItemCategory.BLOCK, 64, BlockType.OBSIDIAN, colorArgb = 0xFF1F1630.toInt()),
        GameItem("WOOL_WHITE", "White Wool", ItemCategory.BLOCK, 64, BlockType.WOOL_WHITE, colorArgb = 0xFFEAEAEA.toInt()),
        GameItem("SNOW_BLOCK", "Snow Block", ItemCategory.BLOCK, 64, BlockType.SNOW_BLOCK, colorArgb = 0xFFF0F8FC.toInt()),
        GameItem("ICE", "Packed Ice", ItemCategory.BLOCK, 64, BlockType.ICE, colorArgb = 0xFF84C3FF.toInt()),
        GameItem("CACTUS", "Cactus", ItemCategory.BLOCK, 64, BlockType.CACTUS, colorArgb = 0xFF2D7D28.toInt()),
        GameItem("PUMPKIN", "Jack o'Lantern", ItemCategory.BLOCK, 64, BlockType.PUMPKIN, colorArgb = 0xFFD47B19.toInt()),
        GameItem("NETHERRACK", "Netherrack", ItemCategory.BLOCK, 64, BlockType.NETHERRACK, colorArgb = 0xFF6E2929.toInt()),
        GameItem("GLOWSTONE", "Glowstone", ItemCategory.BLOCK, 64, BlockType.GLOWSTONE, colorArgb = 0xFFF6C35A.toInt()),
        GameItem("END_STONE", "End Stone", ItemCategory.BLOCK, 64, BlockType.END_STONE, colorArgb = 0xFFDEE09C.toInt()),
        GameItem("STEEL_PLATING", "Iron Block", ItemCategory.BLOCK, 64, BlockType.STEEL_PLATING, colorArgb = 0xFFDADADA.toInt()),
        GameItem("LUNAR_REGOLITH", "Lunar Regolith", ItemCategory.BLOCK, 64, BlockType.LUNAR_REGOLITH, colorArgb = 0xFF8C929E.toInt()),
        GameItem("TITANIUM_ORE", "Titanium Ore", ItemCategory.BLOCK, 64, BlockType.TITANIUM_ORE, colorArgb = 0xFF38BDF8.toInt()),
        GameItem("HELIUM_CRYSTAL", "Helium Crystal", ItemCategory.BLOCK, 64, BlockType.HELIUM_CRYSTAL, colorArgb = 0xFF00E5FF.toInt()),
        GameItem("RED_SAND", "Red Sand", ItemCategory.BLOCK, 64, BlockType.RED_SAND, colorArgb = 0xFFB54A33.toInt()),
        GameItem("MARTIAN_ROCK", "Terracotta", ItemCategory.BLOCK, 64, BlockType.MARTIAN_ROCK, colorArgb = 0xFF9E4B35.toInt()),
        GameItem("SOLAR_STONE", "Magma Block", ItemCategory.BLOCK, 64, BlockType.SOLAR_STONE, colorArgb = 0xFFFF6D00.toInt()),
        GameItem("SOLAR_CORE", "Starheart Ore", ItemCategory.BLOCK, 64, BlockType.SOLAR_CORE, colorArgb = 0xFFFFEA00.toInt()),
        GameItem("TROPHY_BLOCK", "Dragon Trophy", ItemCategory.BLOCK, 64, BlockType.TROPHY_BLOCK, colorArgb = 0xFF9D4EDD.toInt()),
        GameItem("REDSTONE_LAMP", "Redstone Lamp", ItemCategory.BLOCK, 64, BlockType.REDSTONE_LAMP, colorArgb = 0xFFFFAA00.toInt()),
        GameItem("REDSTONE_TORCH", "Redstone Torch", ItemCategory.BLOCK, 64, BlockType.REDSTONE_TORCH, colorArgb = 0xFFFF3333.toInt()),
        GameItem("LEVER_OFF", "Lever", ItemCategory.BLOCK, 64, BlockType.LEVER_OFF, colorArgb = 0xFF707070.toInt()),
        GameItem("PISTON", "Piston", ItemCategory.BLOCK, 64, BlockType.PISTON, colorArgb = 0xFF8F8F8F.toInt()),
        GameItem("STICKY_PISTON", "Sticky Piston", ItemCategory.BLOCK, 64, BlockType.STICKY_PISTON, colorArgb = 0xFF388E3C.toInt()),
        GameItem("DISPENSER", "Dispenser", ItemCategory.BLOCK, 64, BlockType.DISPENSER, colorArgb = 0xFF5E5E5E.toInt()),

        // Tools & Weapons
        GameItem("tool_wood_pick", "Wooden Pickaxe", ItemCategory.TOOL, 1, toolType = ToolType.PICKAXE, toolTier = 1, attackDamageBonus = 2f, miningSpeedMultiplier = 1.5f, fuelBurnTimeTicks = 200, colorArgb = 0xFFA2824E.toInt()),
        GameItem("tool_stone_pick", "Stone Pickaxe", ItemCategory.TOOL, 1, toolType = ToolType.PICKAXE, toolTier = 2, attackDamageBonus = 3f, miningSpeedMultiplier = 2.5f, colorArgb = 0xFF767676.toInt()),
        GameItem("tool_iron_pick", "Iron Pickaxe", ItemCategory.TOOL, 1, toolType = ToolType.PICKAXE, toolTier = 3, attackDamageBonus = 4f, miningSpeedMultiplier = 4.0f, colorArgb = 0xFFE2E8F0.toInt()),
        GameItem("tool_diamond_pick", "Diamond Pickaxe", ItemCategory.TOOL, 1, toolType = ToolType.PICKAXE, toolTier = 4, attackDamageBonus = 5f, miningSpeedMultiplier = 7.0f, colorArgb = 0xFF3DE8E0.toInt()),
        GameItem("tool_netherite_pick", "Starforged Pickaxe", ItemCategory.TOOL, 1, toolType = ToolType.PICKAXE, toolTier = 5, attackDamageBonus = 7f, miningSpeedMultiplier = 11.0f, colorArgb = 0xFF9D4EDD.toInt()),

        GameItem("weapon_wood_sword", "Wooden Sword", ItemCategory.WEAPON, 1, toolType = ToolType.SWORD, attackDamageBonus = 4f, fuelBurnTimeTicks = 200, colorArgb = 0xFFA2824E.toInt()),
        GameItem("weapon_stone_sword", "Stone Sword", ItemCategory.WEAPON, 1, toolType = ToolType.SWORD, attackDamageBonus = 5f, colorArgb = 0xFF767676.toInt()),
        GameItem("weapon_iron_sword", "Iron Sword", ItemCategory.WEAPON, 1, toolType = ToolType.SWORD, attackDamageBonus = 6f, colorArgb = 0xFFE2E8F0.toInt()),
        GameItem("weapon_diamond_sword", "Diamond Sword", ItemCategory.WEAPON, 1, toolType = ToolType.SWORD, attackDamageBonus = 7f, colorArgb = 0xFF3DE8E0.toInt()),
        GameItem("weapon_netherite_sword", "Starforged Broadsword", ItemCategory.WEAPON, 1, toolType = ToolType.SWORD, attackDamageBonus = 10f, colorArgb = 0xFF9D4EDD.toInt()),

        // Armor & Suits
        GameItem("armor_iron_helmet", "Iron Helmet", ItemCategory.ARMOR, 1, armorDefense = 2, armorSlot = ArmorSlot.HELMET, colorArgb = 0xFFE2E8F0.toInt()),
        GameItem("armor_iron_chest", "Iron Chestplate", ItemCategory.ARMOR, 1, armorDefense = 6, armorSlot = ArmorSlot.CHESTPLATE, colorArgb = 0xFFE2E8F0.toInt()),
        GameItem("armor_iron_legs", "Iron Leggings", ItemCategory.ARMOR, 1, armorDefense = 5, armorSlot = ArmorSlot.LEGGINGS, colorArgb = 0xFFE2E8F0.toInt()),
        GameItem("armor_iron_boots", "Iron Boots", ItemCategory.ARMOR, 1, armorDefense = 2, armorSlot = ArmorSlot.BOOTS, colorArgb = 0xFFE2E8F0.toInt()),

        GameItem("armor_diamond_helmet", "Diamond Helmet", ItemCategory.ARMOR, 1, armorDefense = 3, armorSlot = ArmorSlot.HELMET, colorArgb = 0xFF3DE8E0.toInt()),
        GameItem("armor_diamond_chest", "Diamond Chestplate", ItemCategory.ARMOR, 1, armorDefense = 8, armorSlot = ArmorSlot.CHESTPLATE, colorArgb = 0xFF3DE8E0.toInt()),
        GameItem("armor_diamond_legs", "Diamond Leggings", ItemCategory.ARMOR, 1, armorDefense = 6, armorSlot = ArmorSlot.LEGGINGS, colorArgb = 0xFF3DE8E0.toInt()),
        GameItem("armor_diamond_boots", "Diamond Boots", ItemCategory.ARMOR, 1, armorDefense = 3, armorSlot = ArmorSlot.BOOTS, colorArgb = 0xFF3DE8E0.toInt()),

        GameItem("suit_basic", "Basic Commander Suit", ItemCategory.SUIT, 1, suitTier = 1, suitMaxHpBonus = 0, colorArgb = 0xFF4A5568.toInt()),
        GameItem("suit_advanced", "Advanced Exosuit", ItemCategory.SUIT, 1, suitTier = 2, suitMaxHpBonus = 4, colorArgb = 0xFF00E5FF.toInt()),
        GameItem("suit_netherite", "Starforged Void Suit", ItemCategory.SUIT, 1, suitTier = 3, suitMaxHpBonus = 10, colorArgb = 0xFF9D4EDD.toInt()),

        // Food & Tech
        GameItem("APPLE", "Apple", ItemCategory.FOOD, 64, foodRestoresHunger = 4, colorArgb = 0xFFE63946.toInt()),
        GameItem("COOKED_BEEF", "Steak", ItemCategory.FOOD, 64, foodRestoresHunger = 8, colorArgb = 0xFF8D5524.toInt()),
        GameItem("GOLDEN_APPLE", "Golden Apple", ItemCategory.FOOD, 64, foodRestoresHunger = 10, colorArgb = 0xFFFFD700.toInt()),
        GameItem("EYE_OF_ENDER", "Eye of Ender", ItemCategory.TECH, 64, colorArgb = 0xFF10B981.toInt()),
        GameItem("ENERGY_CORE", "Energy Core", ItemCategory.TECH, 64, colorArgb = 0xFF00E5FF.toInt())
    )

    fun getItem(id: String): GameItem? = items.firstOrNull { it.id == id }

    val recipes: List<CraftingRecipe> = listOf(
        CraftingRecipe("OAK_PLANKS", 4, true, listOf("O"), mapOf("OAK_LOG" to 1)),
        CraftingRecipe("OAK_PLANKS", 4, true, listOf("B"), mapOf("BIRCH_LOG" to 1)),
        CraftingRecipe("OAK_PLANKS", 4, true, listOf("S"), mapOf("SPRUCE_LOG" to 1)),
        CraftingRecipe("CRAFTING_TABLE", 1, true, listOf("PP", "PP"), mapOf("OAK_PLANKS" to 4)),
        CraftingRecipe("STICK", 4, true, listOf("P", "P"), mapOf("OAK_PLANKS" to 2)),
        CraftingRecipe("FURNACE", 1, true, listOf("CCC", "C C", "CCC"), mapOf("COBBLESTONE" to 8)),
        CraftingRecipe("STORAGE_CHEST", 1, true, listOf("PPP", "P P", "PPP"), mapOf("OAK_PLANKS" to 8)),
        CraftingRecipe("TORCH", 4, true, listOf("C", "S"), mapOf("COAL" to 1, "STICK" to 1)),
        CraftingRecipe("TNT", 1, true, listOf("GSG", "SGS", "GSG"), mapOf("GUNPOWDER" to 5, "SAND" to 4)),
        CraftingRecipe("REDSTONE_LAMP", 1, true, listOf(" R ", "RDR", " R "), mapOf("REDSTONE" to 4, "GLOWSTONE" to 1)),
        CraftingRecipe("REDSTONE_TORCH", 1, true, listOf("R", "S"), mapOf("REDSTONE" to 1, "STICK" to 1)),
        CraftingRecipe("LEVER_OFF", 1, true, listOf("S", "C"), mapOf("STICK" to 1, "COBBLESTONE" to 1)),
        CraftingRecipe("PISTON", 1, true, listOf("PPP", "CIC", "CRC"), mapOf("OAK_PLANKS" to 3, "IRON_INGOT" to 1, "COBBLESTONE" to 4, "REDSTONE" to 1)),

        CraftingRecipe("tool_wood_pick", 1, true, listOf("PPP", " S ", " S "), mapOf("OAK_PLANKS" to 3, "STICK" to 2)),
        CraftingRecipe("tool_stone_pick", 1, true, listOf("CCC", " S ", " S "), mapOf("COBBLESTONE" to 3, "STICK" to 2)),
        CraftingRecipe("tool_iron_pick", 1, true, listOf("III", " S ", " S "), mapOf("IRON_INGOT" to 3, "STICK" to 2)),
        CraftingRecipe("tool_diamond_pick", 1, true, listOf("DDD", " S ", " S "), mapOf("DIAMOND" to 3, "STICK" to 2)),

        CraftingRecipe("weapon_wood_sword", 1, true, listOf("P", "P", "S"), mapOf("OAK_PLANKS" to 2, "STICK" to 1)),
        CraftingRecipe("weapon_stone_sword", 1, true, listOf("C", "C", "S"), mapOf("COBBLESTONE" to 2, "STICK" to 1)),
        CraftingRecipe("weapon_iron_sword", 1, true, listOf("I", "I", "S"), mapOf("IRON_INGOT" to 2, "STICK" to 1)),
        CraftingRecipe("weapon_diamond_sword", 1, true, listOf("D", "D", "S"), mapOf("DIAMOND" to 2, "STICK" to 1)),

        CraftingRecipe("armor_iron_helmet", 1, true, listOf("III", "I I"), mapOf("IRON_INGOT" to 5)),
        CraftingRecipe("armor_iron_chest", 1, true, listOf("I I", "III", "III"), mapOf("IRON_INGOT" to 8)),
        CraftingRecipe("armor_iron_legs", 1, true, listOf("III", "I I", "I I"), mapOf("IRON_INGOT" to 7)),
        CraftingRecipe("armor_iron_boots", 1, true, listOf("I I", "I I"), mapOf("IRON_INGOT" to 4)),

        CraftingRecipe("armor_diamond_helmet", 1, true, listOf("DDD", "D D"), mapOf("DIAMOND" to 5)),
        CraftingRecipe("armor_diamond_chest", 1, true, listOf("D D", "DDD", "DDD"), mapOf("DIAMOND" to 8)),
        CraftingRecipe("armor_diamond_legs", 1, true, listOf("DDD", "D D", "D D"), mapOf("DIAMOND" to 7)),
        CraftingRecipe("armor_diamond_boots", 1, true, listOf("D D", "D D"), mapOf("DIAMOND" to 4)),

        CraftingRecipe("suit_advanced", 1, true, listOf("III", "ICI", "III"), mapOf("IRON_INGOT" to 6, "ENERGY_CORE" to 2, "REDSTONE" to 4)),
        CraftingRecipe("suit_netherite", 1, true, listOf("DDD", "CSC", "DDD"), mapOf("DIAMOND" to 6, "SOLAR_CORE" to 2, "OBSIDIAN" to 4)),
        CraftingRecipe("EYE_OF_ENDER", 1, true, listOf("E", "D"), mapOf("ENDER_PEARL" to 1, "BLAZE_POWDER" to 1))
    )

    val planets: List<PlanetDef> = listOf(
        PlanetDef(
            id = "earth",
            name = "Planet Earth",
            subtitle = "Overworld Cradle",
            description = "Lush green valleys, tall oak forests, deep cave systems, and thriving life.",
            orderIndex = 0,
            skyTopColor = 0xFF3A86FF.toInt(),
            skyHorizonColor = 0xFF83C5BE.toInt(),
            fogColor = 0xFFCED4DA.toInt(),
            baseBlock = BlockType.STONE,
            fillBlock = BlockType.DIRT,
            surfaceBlock = BlockType.GRASS,
            hasOxygen = true,
            gravity = 1.0f,
            hasDayNight = true,
            enemyHp = 20,
            enemyDamage = 4,
            boss = null,
            themeAccentArgb = 0xFF3A86FF.toInt()
        ),
        PlanetDef(
            id = "nether",
            name = "The Nether",
            subtitle = "Infernal Dimension",
            description = "Fiery oceans of lava, towering basalt pillars, and hostile flame entities.",
            orderIndex = 1,
            skyTopColor = 0xFF3A0CA3.toInt(),
            skyHorizonColor = 0xFF7209B7.toInt(),
            fogColor = 0xFF4A154B.toInt(),
            baseBlock = BlockType.NETHERRACK,
            fillBlock = BlockType.NETHERRACK,
            surfaceBlock = BlockType.NETHERRACK,
            hasOxygen = false,
            gravity = 1.0f,
            hasDayNight = false,
            enemyHp = 30,
            enemyDamage = 6,
            boss = BossDef(
                id = "boss_nether",
                name = "Nether Wither Lord",
                title = "Sovereign of the Flames",
                maxHp = 250,
                attackDamage = 9,
                primaryColor = 0xFF7209B7.toInt(),
                accentColor = 0xFFFF5722.toInt(),
                scale = 2.4f,
                abilityName = "Hellfire Barrage",
                rewardXp = 600L,
                rewardItems = mapOf("BLAZE_ROD" to 5, "DIAMOND" to 4, "OBSIDIAN" to 8)
            ),
            themeAccentArgb = 0xFF7209B7.toInt()
        ),
        PlanetDef(
            id = "end",
            name = "The End",
            subtitle = "Void Dimension",
            description = "Floating obsidian monoliths, starry void abyss, and the Ender Pokémon Team.",
            orderIndex = 2,
            skyTopColor = 0xFF10002B.toInt(),
            skyHorizonColor = 0xFF240046.toInt(),
            fogColor = 0xFF181028.toInt(),
            baseBlock = BlockType.END_STONE,
            fillBlock = BlockType.END_STONE,
            surfaceBlock = BlockType.END_STONE,
            hasOxygen = false,
            gravity = 0.8f,
            hasDayNight = false,
            enemyHp = 40,
            enemyDamage = 8,
            boss = BossDef(
                id = "boss_end",
                name = "Ender Apex Rayquaza",
                title = "Dragon Emperor of the Void",
                maxHp = 400,
                attackDamage = 12,
                primaryColor = 0xFF10B981.toInt(),
                accentColor = 0xFF9D4EDD.toInt(),
                scale = 3.0f,
                abilityName = "Draco Meteor Storm",
                rewardXp = 1000L,
                rewardItems = mapOf("TROPHY_BLOCK" to 1, "DIAMOND" to 8, "SOLAR_CORE" to 2)
            ),
            themeAccentArgb = 0xFF10B981.toInt()
        ),
        PlanetDef(
            id = "moon",
            name = "Earth's Moon",
            subtitle = "Lunar Outpost",
            description = "Low gravity craters, silent regolith plains, and relay communication towers.",
            orderIndex = 3,
            skyTopColor = 0xFF0B090A.toInt(),
            skyHorizonColor = 0xFF161A1D.toInt(),
            fogColor = 0xFF1F2429.toInt(),
            baseBlock = BlockType.LUNAR_REGOLITH,
            fillBlock = BlockType.LUNAR_REGOLITH,
            surfaceBlock = BlockType.LUNAR_REGOLITH,
            hasOxygen = false,
            gravity = 0.38f,
            hasDayNight = true,
            enemyHp = 24,
            enemyDamage = 5,
            boss = BossDef(
                id = "boss_moon",
                name = "Lunar Titan Golem",
                title = "Guardian of the Relays",
                maxHp = 220,
                attackDamage = 7,
                primaryColor = 0xFF94A3B8.toInt(),
                accentColor = 0xFF38BDF8.toInt(),
                scale = 2.2f,
                abilityName = "Regolith Impact",
                rewardXp = 500L,
                rewardItems = mapOf("TITANIUM_ORE" to 6, "HELIUM_CRYSTAL" to 4)
            ),
            themeAccentArgb = 0xFF94A3B8.toInt()
        ),
        PlanetDef(
            id = "mars",
            name = "Planet Mars",
            subtitle = "The Red Planet",
            description = "Rust-red canyons, towering dust storms, and ancient Martian ruins.",
            orderIndex = 4,
            skyTopColor = 0xFF8C1D04.toInt(),
            skyHorizonColor = 0xFFBD3109.toInt(),
            fogColor = 0xFF6E1402.toInt(),
            baseBlock = BlockType.MARTIAN_ROCK,
            fillBlock = BlockType.RED_SAND,
            surfaceBlock = BlockType.RED_SAND,
            hasOxygen = false,
            gravity = 0.78f,
            hasDayNight = true,
            enemyHp = 34,
            enemyDamage = 7,
            boss = BossDef(
                id = "boss_mars",
                name = "Martian Colossus",
                title = "Sovereign of the Red Canyons",
                maxHp = 320,
                attackDamage = 10,
                primaryColor = 0xFFEA580C.toInt(),
                accentColor = 0xFFEF4444.toInt(),
                scale = 2.6f,
                abilityName = "Duststorm Cataclysm",
                rewardXp = 800L,
                rewardItems = mapOf("TITANIUM_ORE" to 8, "DIAMOND" to 6, "SOLAR_CORE" to 1)
            ),
            themeAccentArgb = 0xFFEA580C.toInt()
        ),
        PlanetDef(
            id = "sun",
            name = "The Sun",
            subtitle = "Solar Star Core",
            description = "Blazing plasma storms, magma seas, and the ultimate Starforged Crucible.",
            orderIndex = 5,
            skyTopColor = 0xFFD50000.toInt(),
            skyHorizonColor = 0xFFFF6D00.toInt(),
            fogColor = 0xFFFF9100.toInt(),
            baseBlock = BlockType.SOLAR_STONE,
            fillBlock = BlockType.SOLAR_CORE,
            surfaceBlock = BlockType.SOLAR_STONE,
            hasOxygen = false,
            gravity = 1.2f,
            hasDayNight = false,
            enemyHp = 48,
            enemyDamage = 9,
            boss = BossDef(
                id = "boss_sun",
                name = "Inferno King",
                title = "Ultimate Solar Sovereign",
                maxHp = 520,
                attackDamage = 14,
                primaryColor = 0xFFD50000.toInt(),
                accentColor = 0xFFFFEA00.toInt(),
                scale = 3.4f,
                abilityName = "Supernova Cataclysm",
                rewardXp = 1500L,
                rewardItems = mapOf("SOLAR_CORE" to 8, "DIAMOND" to 10, "TROPHY_BLOCK" to 3)
            ),
            themeAccentArgb = 0xFFFFD60A.toInt()
        )
    )

    fun getPlanet(id: String): PlanetDef = planets.firstOrNull { it.id == id } ?: planets.first()

    val missions: List<MissionDef> = listOf(
        MissionDef("m_wood_tools", "Getting Wood", "Chop Oak/Birch/Spruce Logs, craft Planks, and build a Crafting Table.", 60L) { p -> p.countItem("CRAFTING_TABLE") > 0L || p.countItem("OAK_PLANKS") >= 4L },
        MissionDef("m_stone_age", "Stone Age & Furnace", "Mine Cobblestone and craft a Stone Pickaxe or Furnace.", 100L) { p -> p.countItem("tool_stone_pick") > 0L || p.countItem("FURNACE") > 0L },
        MissionDef("m_acquire_iron", "Acquire Hardware", "Smelt Raw Iron in a Furnace and craft an Iron Pickaxe or Sword.", 150L) { p -> p.countItem("IRON_INGOT") > 0L || p.countItem("tool_iron_pick") > 0L || p.countItem("weapon_iron_sword") > 0L },
        MissionDef("m_diamonds", "Diamonds!", "Mine deep underground (Y < 18) to collect Diamonds.", 250L) { p -> p.countItem("DIAMOND") > 0L || p.countItem("tool_diamond_pick") > 0L },
        MissionDef("m_nether", "We Need to Go Deeper", "Craft the Nether Portal Frame and visit The Nether.", 320L) { p -> "nether" in p.unlockedPlanets },
        MissionDef("m_end", "The End?", "Craft Eye of Ender and defeat the Ender Pokémon Team!", 600L) { p -> "boss_end" in p.defeatedBosses },
        MissionDef("m_verity_warden", "Deep Dark Verity", "Summon or hunt and defeat the terrifying Verity Warden!", 350L) { p -> "Verity Silenced" in p.unlockedAchievements },
        MissionDef("m_redstone_engineer", "Redstone Engineer", "Craft or obtain a Lever, Redstone Lamp, Piston, or Turret.", 220L) { p -> p.countItem("REDSTONE_LAMP") > 0L || p.countItem("PISTON") > 0L || p.countItem("DISPENSER") > 0L || p.countItem("LEVER_OFF") > 0L },
        MissionDef("m_upgrade_master", "Starforged Upgrades", "Upgrade any Pickaxe, Sword, Armor, Suit, or Furnace in the Upgrade Forge.", 260L) { p -> p.totalUpgradeCount() > 0 },
        MissionDef("m_inferno_king", "Crown of the Sun", "Forge the Starforged Ender Suit and defeat the Inferno King!", 1500L) { p -> "boss_sun" in p.defeatedBosses }
    )

    val smeltingRecipes: List<SmeltingRecipe> = listOf(
        SmeltingRecipe("COBBLESTONE", "STONE", 1, 0.1f),
        SmeltingRecipe("SAND", "GLASS", 1, 0.1f),
        SmeltingRecipe("RAW_IRON", "IRON_INGOT", 1, 0.7f),
        SmeltingRecipe("IRON_ORE", "IRON_INGOT", 1, 0.7f),
        SmeltingRecipe("RAW_GOLD", "GOLD_INGOT", 1, 1.0f),
        SmeltingRecipe("GOLD_ORE", "GOLD_INGOT", 1, 1.0f),
        SmeltingRecipe("COPPER_ORE", "COPPER_INGOT", 1, 0.5f)
    )

    fun findSmeltingOutput(inputId: String): SmeltingRecipe? = smeltingRecipes.firstOrNull { it.inputId == inputId }

    val blockItems: List<GameItem> get() = items.filter { it.category == ItemCategory.BLOCK }
    val toolsAndWeapons: List<GameItem> get() = items.filter { it.category == ItemCategory.TOOL || it.category == ItemCategory.WEAPON }
    val armorPieces: List<GameItem> get() = items.filter { it.category == ItemCategory.ARMOR }
    val suits: List<GameItem> get() = items.filter { it.category == ItemCategory.SUIT }
    val techItems: List<GameItem> get() = items.filter { it.category == ItemCategory.TECH }
    val foods: List<GameItem> get() = items.filter { it.category == ItemCategory.FOOD }
    val materials: List<GameItem> get() = items.filter { it.category == ItemCategory.MATERIAL }
}
