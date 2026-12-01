package com.example.data

import androidx.compose.ui.graphics.Color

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
    REDSTONE_WIRE_ON(56, "Powered Redstone Wire", 0.1f, false, false, true, ToolType.NONE, 0, "REDSTONE", 0xFFFF2222.toInt(), 0xFFFF6600.toInt(), 0xFFFFAAAA.toInt()),
    REDSTONE_TORCH(57, "Redstone Torch", 0.15f, false, true, true, ToolType.NONE, 0, "REDSTONE_TORCH", 0xFF7A562E.toInt(), 0xFFFF2A2A.toInt(), 0xFFFF9966.toInt()),
    LEVER_OFF(58, "Lever", 0.35f, false, true, false, ToolType.NONE, 0, "LEVER_OFF", 0xFF7D7D7D.toInt(), 0xFF8C6239.toInt(), 0xFF4A4A4A.toInt()),
    LEVER_ON(59, "Lever (On)", 0.35f, false, true, true, ToolType.NONE, 0, "LEVER_OFF", 0xFF7D7D7D.toInt(), 0xFFFF2A2A.toInt(), 0xFF8C6239.toInt()),
    REDSTONE_LAMP(60, "Redstone Lamp", 0.6f, true, false, false, ToolType.NONE, 0, "REDSTONE_LAMP", 0xFF5E4326.toInt(), 0xFF3A2816.toInt(), 0xFF946B3C.toInt()),
    REDSTONE_LAMP_ON(61, "Redstone Lamp (Lit)", 0.6f, true, false, true, ToolType.NONE, 0, "REDSTONE_LAMP", 0xFFFFEA70.toInt(), 0xFFFFB703.toInt(), 0xFFFFFFFF.toInt()),
    PISTON(62, "Piston", 1.5f, true, false, false, ToolType.PICKAXE, 0, "PISTON", 0xFF8A8A8A.toInt(), 0xFFA2824E.toInt(), 0xFFE61919.toInt()),
    PISTON_EXTENDED(63, "Piston (Extended)", 1.5f, true, false, false, ToolType.PICKAXE, 0, "PISTON", 0xFF8A8A8A.toInt(), 0xFFA2824E.toInt(), 0xFFFF4444.toInt()),
    PISTON_HEAD(64, "Piston Arm", 1.5f, true, false, false, ToolType.PICKAXE, 0, null, 0xFFA2824E.toInt(), 0xFFB0BEC5.toInt(), 0xFF7A562E.toInt()),
    DISPENSER(65, "Redstone Turret", 2.0f, true, false, true, ToolType.PICKAXE, 0, "DISPENSER", 0xFF6B6E78.toInt(), 0xFF282A30.toInt(), 0xFFFF2A2A.toInt()),
    UPGRADE_FORGE(66, "Upgrade Forge", 2.4f, true, false, true, ToolType.PICKAXE, 1, "UPGRADE_FORGE", 0xFF2B2240.toInt(), 0xFF00E5FF.toInt(), 0xFFFFD60A.toInt());

    fun isNonOccluding(): Boolean =
        this == AIR || this == TORCH || this == REDSTONE_WIRE || this == REDSTONE_WIRE_ON ||
            this == REDSTONE_TORCH || this == LEVER_OFF || this == LEVER_ON

    companion object {
        private val byId = entries.associateBy { it.id }
        fun fromId(id: Int): BlockType = byId[id] ?: AIR
        fun fromNameOrNull(name: String): BlockType? = when (name) {
            "WOOD" -> OAK_LOG
            "LEAVES" -> OAK_LEAVES
            "ENERGY_GLASS" -> GLASS
            "ENERGY_LAMP" -> GLOWSTONE
            "CRYO_ICE" -> ICE
            else -> entries.firstOrNull { it.name == name }
        }
    }
}

data class GameItem(
    val id: String,
    val name: String,
    val category: ItemCategory,
    val description: String,
    val blockType: BlockType? = null,
    val toolType: ToolType = ToolType.NONE,
    val toolTier: Int = 0,
    val miningPower: Float = 1.0f,
    val attackDamage: Int = 2,
    val color: Color = Color(0xFF8BC34A),
    val armorSlot: ArmorSlot? = null,
    val armorDefense: Int = 0,
    val foodRestore: Int = 0,
    val healRestore: Int = 0,
    val maxStack: Int = 64,
    val suitTier: Int = 0,
    val suitMaxHpBonus: Int = 0,
    val fuelTicks: Int = 0
)

data class CraftingRecipe(
    val id: String,
    val resultItemId: String,
    val resultCount: Int = 1,
    val ingredients: Map<String, Int>,
    val category: ItemCategory,
    val requiresTable: Boolean = false,
    val gridSize: Int = 2,
    val pattern: List<String> = emptyList(),
    val patternKey: Map<Char, String> = emptyMap(),
    val unlockPlanetUnlockId: String? = null
)

data class SmeltingRecipe(
    val inputId: String,
    val outputId: String,
    val outputCount: Int = 1,
    val xpReward: Long = 10L
)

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
    val order: Int,
    val name: String,
    val subtitle: String,
    val gravity: Float,
    val skyTopColor: Int,
    val skyHorizonColor: Int,
    val fogColor: Int,
    val fogDensity: Float,
    val floatingIslands: Boolean,
    val hasDayNight: Boolean,
    val hazardLabel: String,
    val requiredSuitTier: Int,
    val unlockKeyItemId: String?,
    val primarySurfaceBlock: BlockType,
    val subSurfaceBlock: BlockType,
    val deepBlock: BlockType,
    val rareOres: List<BlockType>,
    val enemyName: String,
    val enemyColor: Int,
    val enemyHp: Int,
    val enemyDamage: Int,
    val boss: BossDef,
    val themeAccent: Color
)

data class MissionDef(
    val id: String,
    val title: String,
    val description: String,
    val rewardXp: Long,
    val checkCompleted: (CommanderProfile) -> Boolean
)

object GameCatalog {

    val toolsAndWeapons: List<GameItem> = listOf(
        GameItem("tool_wood_pick", "Wooden Pickaxe", ItemCategory.TOOL, "Mines Stone & Coal Ore.", toolType = ToolType.PICKAXE, toolTier = 0, miningPower = 2.0f, attackDamage = 3, color = Color(0xFFA2824E), maxStack = 1),
        GameItem("tool_stone_pick", "Stone Pickaxe", ItemCategory.TOOL, "Mines Iron & Copper Ore.", toolType = ToolType.PICKAXE, toolTier = 1, miningPower = 3.6f, attackDamage = 4, color = Color(0xFF8C8C8C), maxStack = 1),
        GameItem("tool_iron_pick", "Iron Pickaxe", ItemCategory.TOOL, "Mines Diamond, Gold & Redstone.", toolType = ToolType.PICKAXE, toolTier = 2, miningPower = 5.4f, attackDamage = 5, color = Color(0xFFD8D8D8), maxStack = 1),
        GameItem("tool_diamond_pick", "Diamond Pickaxe", ItemCategory.TOOL, "Mines Obsidian rapidly.", toolType = ToolType.PICKAXE, toolTier = 3, miningPower = 8.0f, attackDamage = 6, color = Color(0xFF3DE8E0), maxStack = 1),
        GameItem("tool_wood_axe", "Wooden Axe", ItemCategory.TOOL, "Chops logs and planks.", toolType = ToolType.AXE, toolTier = 0, miningPower = 2.2f, attackDamage = 4, color = Color(0xFFA2824E), maxStack = 1),
        GameItem("tool_stone_axe", "Stone Axe", ItemCategory.TOOL, "Durable timber chopper.", toolType = ToolType.AXE, toolTier = 1, miningPower = 3.6f, attackDamage = 6, color = Color(0xFF8C8C8C), maxStack = 1),
        GameItem("tool_iron_axe", "Iron Axe", ItemCategory.TOOL, "Fast timber harvesting.", toolType = ToolType.AXE, toolTier = 2, miningPower = 5.5f, attackDamage = 7, color = Color(0xFFD8D8D8), maxStack = 1),
        GameItem("tool_diamond_axe", "Diamond Axe", ItemCategory.TOOL, "Master logging & heavy chop.", toolType = ToolType.AXE, toolTier = 3, miningPower = 8.0f, attackDamage = 9, color = Color(0xFF3DE8E0), maxStack = 1),
        GameItem("tool_wood_shovel", "Wooden Shovel", ItemCategory.TOOL, "Digs dirt, sand & gravel.", toolType = ToolType.SHOVEL, toolTier = 0, miningPower = 2.2f, attackDamage = 2, color = Color(0xFFA2824E), maxStack = 1),
        GameItem("tool_stone_shovel", "Stone Shovel", ItemCategory.TOOL, "Digs dirt, sand, gravel & snow.", toolType = ToolType.SHOVEL, toolTier = 1, miningPower = 3.8f, attackDamage = 3, color = Color(0xFF949494), maxStack = 1),
        GameItem("tool_iron_shovel", "Iron Shovel", ItemCategory.TOOL, "Fast earth & sand digging.", toolType = ToolType.SHOVEL, toolTier = 2, miningPower = 5.5f, attackDamage = 4, color = Color(0xFFD8D8D8), maxStack = 1),
        GameItem("tool_diamond_shovel", "Diamond Shovel", ItemCategory.TOOL, "Instant earth excavation.", toolType = ToolType.SHOVEL, toolTier = 3, miningPower = 7.5f, attackDamage = 5, color = Color(0xFF3DE8E0), maxStack = 1),
        GameItem("weapon_wood_sword", "Wooden Sword", ItemCategory.WEAPON, "Deals 5 melee damage.", toolType = ToolType.SWORD, toolTier = 0, miningPower = 1.5f, attackDamage = 5, color = Color(0xFFA2824E), maxStack = 1),
        GameItem("weapon_stone_sword", "Stone Sword", ItemCategory.WEAPON, "Deals 7 melee damage.", toolType = ToolType.SWORD, toolTier = 1, miningPower = 1.5f, attackDamage = 7, color = Color(0xFF8C8C8C), maxStack = 1),
        GameItem("weapon_iron_sword", "Iron Sword", ItemCategory.WEAPON, "Deals 10 melee damage.", toolType = ToolType.SWORD, toolTier = 2, miningPower = 1.5f, attackDamage = 10, color = Color(0xFFDADADA), maxStack = 1),
        GameItem("weapon_diamond_sword", "Diamond Sword", ItemCategory.WEAPON, "Deals 14 melee damage.", toolType = ToolType.SWORD, toolTier = 3, miningPower = 2.0f, attackDamage = 14, color = Color(0xFF3DE8E0), maxStack = 1),

        // Tier 4: Titanium Cosmic Gear
        GameItem("tool_titanium_pick", "Titanium Pickaxe", ItemCategory.TOOL, "Ultra-fast lunar alloy pickaxe.", toolType = ToolType.PICKAXE, toolTier = 4, miningPower = 11.5f, attackDamage = 8, color = Color(0xFFCBD5E1), maxStack = 1),
        GameItem("tool_titanium_axe", "Titanium Axe", ItemCategory.TOOL, "Heavy cosmic alloy chopper.", toolType = ToolType.AXE, toolTier = 4, miningPower = 11.5f, attackDamage = 11, color = Color(0xFFCBD5E1), maxStack = 1),
        GameItem("tool_titanium_shovel", "Titanium Shovel", ItemCategory.TOOL, "High-speed planetary excavator.", toolType = ToolType.SHOVEL, toolTier = 4, miningPower = 10.5f, attackDamage = 6, color = Color(0xFFCBD5E1), maxStack = 1),
        GameItem("weapon_titanium_sword", "Titanium Blade", ItemCategory.WEAPON, "Deals 18 melee damage.", toolType = ToolType.SWORD, toolTier = 4, miningPower = 2.5f, attackDamage = 18, color = Color(0xFFCBD5E1), maxStack = 1),

        // Tier 5: Starforged Solar Endgame Gear
        GameItem("tool_solar_pick", "Starforged Pickaxe", ItemCategory.TOOL, "Maximum solar mining velocity.", toolType = ToolType.PICKAXE, toolTier = 5, miningPower = 16.0f, attackDamage = 11, color = Color(0xFFFFD60A), maxStack = 1),
        GameItem("tool_solar_axe", "Starforged Axe", ItemCategory.TOOL, "Apex solar timber & bastion axe.", toolType = ToolType.AXE, toolTier = 5, miningPower = 16.0f, attackDamage = 15, color = Color(0xFFFFD60A), maxStack = 1),
        GameItem("tool_solar_shovel", "Starforged Shovel", ItemCategory.TOOL, "Vaporizes sand & regolith instantly.", toolType = ToolType.SHOVEL, toolTier = 5, miningPower = 15.0f, attackDamage = 8, color = Color(0xFFFFD60A), maxStack = 1),
        GameItem("weapon_solar_sword", "Solarflare Blade", ItemCategory.WEAPON, "Deals 24 Starforged damage.", toolType = ToolType.SWORD, toolTier = 5, miningPower = 3.0f, attackDamage = 24, color = Color(0xFFFFD60A), maxStack = 1)
    )

    val armorPieces: List<GameItem> = listOf(
        GameItem("armor_leather_helmet", "Leather Cap", ItemCategory.ARMOR, "+1 Armor", color = Color(0xFF8D5524), armorSlot = ArmorSlot.HELMET, armorDefense = 1, maxStack = 1),
        GameItem("armor_leather_chest", "Leather Tunic", ItemCategory.ARMOR, "+3 Armor", color = Color(0xFF8D5524), armorSlot = ArmorSlot.CHESTPLATE, armorDefense = 3, maxStack = 1),
        GameItem("armor_leather_legs", "Leather Pants", ItemCategory.ARMOR, "+2 Armor", color = Color(0xFF8D5524), armorSlot = ArmorSlot.LEGGINGS, armorDefense = 2, maxStack = 1),
        GameItem("armor_leather_boots", "Leather Boots", ItemCategory.ARMOR, "+1 Armor", color = Color(0xFF8D5524), armorSlot = ArmorSlot.BOOTS, armorDefense = 1, maxStack = 1),

        GameItem("armor_iron_helmet", "Iron Helmet", ItemCategory.ARMOR, "+2 Armor", color = Color(0xFFDADADA), armorSlot = ArmorSlot.HELMET, armorDefense = 2, maxStack = 1),
        GameItem("armor_iron_chest", "Iron Chestplate", ItemCategory.ARMOR, "+6 Armor", color = Color(0xFFDADADA), armorSlot = ArmorSlot.CHESTPLATE, armorDefense = 6, maxStack = 1),
        GameItem("armor_iron_legs", "Iron Leggings", ItemCategory.ARMOR, "+5 Armor", color = Color(0xFFDADADA), armorSlot = ArmorSlot.LEGGINGS, armorDefense = 5, maxStack = 1),
        GameItem("armor_iron_boots", "Iron Boots", ItemCategory.ARMOR, "+2 Armor", color = Color(0xFFDADADA), armorSlot = ArmorSlot.BOOTS, armorDefense = 2, maxStack = 1),

        GameItem("armor_diamond_helmet", "Diamond Helmet", ItemCategory.ARMOR, "+3 Armor", color = Color(0xFF3DE8E0), armorSlot = ArmorSlot.HELMET, armorDefense = 3, maxStack = 1),
        GameItem("armor_diamond_chest", "Diamond Chestplate", ItemCategory.ARMOR, "+8 Armor", color = Color(0xFF3DE8E0), armorSlot = ArmorSlot.CHESTPLATE, armorDefense = 8, maxStack = 1),
        GameItem("armor_diamond_legs", "Diamond Leggings", ItemCategory.ARMOR, "+6 Armor", color = Color(0xFF3DE8E0), armorSlot = ArmorSlot.LEGGINGS, armorDefense = 6, maxStack = 1),
        GameItem("armor_diamond_boots", "Diamond Boots", ItemCategory.ARMOR, "+3 Armor", color = Color(0xFF3DE8E0), armorSlot = ArmorSlot.BOOTS, armorDefense = 3, maxStack = 1),

        GameItem("armor_titanium_helmet", "Titanium Helmet", ItemCategory.ARMOR, "+4 Armor", color = Color(0xFFCBD5E1), armorSlot = ArmorSlot.HELMET, armorDefense = 4, maxStack = 1),
        GameItem("armor_titanium_chest", "Titanium Chestplate", ItemCategory.ARMOR, "+9 Armor", color = Color(0xFFCBD5E1), armorSlot = ArmorSlot.CHESTPLATE, armorDefense = 9, maxStack = 1),
        GameItem("armor_titanium_legs", "Titanium Leggings", ItemCategory.ARMOR, "+7 Armor", color = Color(0xFFCBD5E1), armorSlot = ArmorSlot.LEGGINGS, armorDefense = 7, maxStack = 1),
        GameItem("armor_titanium_boots", "Titanium Boots", ItemCategory.ARMOR, "+4 Armor", color = Color(0xFFCBD5E1), armorSlot = ArmorSlot.BOOTS, armorDefense = 4, maxStack = 1),

        GameItem("armor_solar_helmet", "Starforged Crown", ItemCategory.ARMOR, "+5 Armor", color = Color(0xFFFFD60A), armorSlot = ArmorSlot.HELMET, armorDefense = 5, maxStack = 1),
        GameItem("armor_solar_chest", "Starforged Plate", ItemCategory.ARMOR, "+10 Armor", color = Color(0xFFFFD60A), armorSlot = ArmorSlot.CHESTPLATE, armorDefense = 10, maxStack = 1),
        GameItem("armor_solar_legs", "Starforged Greaves", ItemCategory.ARMOR, "+8 Armor", color = Color(0xFFFFD60A), armorSlot = ArmorSlot.LEGGINGS, armorDefense = 8, maxStack = 1),
        GameItem("armor_solar_boots", "Starforged Thrusters", ItemCategory.ARMOR, "+5 Armor", color = Color(0xFFFFD60A), armorSlot = ArmorSlot.BOOTS, armorDefense = 5, maxStack = 1)
    )

    val suits: List<GameItem> = listOf(
        GameItem("suit_basic", "Explorer Outfit", ItemCategory.SUIT, "Classic Overworld tunic.", color = Color(0xFF38BDF8), armorDefense = 0, suitTier = 0, maxStack = 1),
        GameItem("suit_nether", "Nether Exo-Suit", ItemCategory.SUIT, "Protects against Nether & Moon hazards.", color = Color(0xFFFF6B4A), armorDefense = 4, suitTier = 2, suitMaxHpBonus = 4, maxStack = 1),
        GameItem("suit_ultimate", "Starforged Ender Suit", ItemCategory.SUIT, "Cosmic & solar armor (+8 Armor, +8 HP).", color = Color(0xFFFFD60A), armorDefense = 8, suitTier = 5, suitMaxHpBonus = 8, maxStack = 1),
        GameItem("suit_overlord", "Cosmic Overlord Suit", ItemCategory.SUIT, "Apex upgraded Exo-Suit (+12 Armor, +12 HP).", color = Color(0xFFD946EF), armorDefense = 12, suitTier = 6, suitMaxHpBonus = 12, maxStack = 1)
    )

    val materials: List<GameItem> = listOf(
        GameItem("STICK", "Stick", ItemCategory.MATERIAL, "Crafting handle for tools & torches.", color = Color(0xFF9C7244), fuelTicks = 1),
        GameItem("COAL", "Coal", ItemCategory.MATERIAL, "Smelts 8 items in a Furnace.", color = Color(0xFF282828), fuelTicks = 8),
        GameItem("RAW_IRON", "Raw Iron", ItemCategory.MATERIAL, "Smelt in a Furnace into Iron Ingot.", color = Color(0xFFD8AF93)),
        GameItem("IRON_INGOT", "Iron Ingot", ItemCategory.MATERIAL, "Forged metal for tools, armor & buckets.", color = Color(0xFFE4E4E4)),
        GameItem("RAW_GOLD", "Raw Gold", ItemCategory.MATERIAL, "Smelt in a Furnace into Gold Ingot.", color = Color(0xFFFCEE4B)),
        GameItem("GOLD_INGOT", "Gold Ingot", ItemCategory.MATERIAL, "Precious ingot for Golden Apples.", color = Color(0xFFFFD700)),
        GameItem("DIAMOND", "Diamond", ItemCategory.MATERIAL, "Rare gem for Diamond gear.", color = Color(0xFF3DE8E0)),
        GameItem("EMERALD", "Emerald", ItemCategory.MATERIAL, "Rare mountain jewel.", color = Color(0xFF17DD62)),
        GameItem("REDSTONE", "Redstone Dust", ItemCategory.MATERIAL, "Place as glowing Redstone Wire or power circuits.", blockType = BlockType.REDSTONE_WIRE, color = Color(0xFFE61919)),
        GameItem("LAPIS", "Lapis Lazuli", ItemCategory.MATERIAL, "Deep-blue arcane mineral.", color = Color(0xFF1D47B8)),
        GameItem("GUNPOWDER", "Gunpowder", ItemCategory.MATERIAL, "Dropped by Creepers. Crafts TNT.", color = Color(0xFF5A5A5A)),
        GameItem("BONE", "Bone", ItemCategory.MATERIAL, "Dropped by Skeletons.", color = Color(0xFFEAE5D5)),
        GameItem("STRING", "String", ItemCategory.MATERIAL, "Dropped by Spiders. Crafts Wool & Dispensers.", color = Color(0xFFEEEEEE)),
        GameItem("LEATHER", "Leather", ItemCategory.MATERIAL, "Dropped by Cows. Crafts armor & books.", color = Color(0xFF965D31)),
        GameItem("FEATHER", "Feather", ItemCategory.MATERIAL, "Dropped by Chickens.", color = Color(0xFFF5F5F5)),
        GameItem("ENDER_PEARL", "Ender Pearl", ItemCategory.MATERIAL, "Dropped by Endermen. Unlocks The End.", color = Color(0xFF10B981)),
        GameItem("FLINT_STEEL", "Flint & Steel", ItemCategory.TOOL, "Ignites TNT blocks on Use.", color = Color(0xFFFF7B00), maxStack = 1)
    )

    val foods: List<GameItem> = listOf(
        GameItem("APPLE", "Apple", ItemCategory.FOOD, "Restores 4 Hunger & 2 Hearts.", color = Color(0xFFE53935), foodRestore = 4, healRestore = 2),
        GameItem("BREAD", "Bread", ItemCategory.FOOD, "Restores 5 Hunger & 2 Hearts.", color = Color(0xFFD49A4E), foodRestore = 5, healRestore = 2),
        GameItem("RAW_PORKCHOP", "Raw Porkchop", ItemCategory.FOOD, "Cook in Furnace or eat (+3 Hunger).", color = Color(0xFFF48FB1), foodRestore = 3, healRestore = 1),
        GameItem("COOKED_PORKCHOP", "Cooked Porkchop", ItemCategory.FOOD, "Restores 8 Hunger & 4 Hearts.", color = Color(0xFFBF6B45), foodRestore = 8, healRestore = 4),
        GameItem("RAW_BEEF", "Raw Beef", ItemCategory.FOOD, "Cook in Furnace or eat (+3 Hunger).", color = Color(0xFFC62828), foodRestore = 3, healRestore = 1),
        GameItem("COOKED_BEEF", "Steak", ItemCategory.FOOD, "Restores 8 Hunger & 4 Hearts.", color = Color(0xFF7B3F28), foodRestore = 8, healRestore = 4),
        GameItem("RAW_CHICKEN", "Raw Chicken", ItemCategory.FOOD, "Cook in Furnace or eat (+2 Hunger).", color = Color(0xFFF5CBA7), foodRestore = 2, healRestore = 1),
        GameItem("COOKED_CHICKEN", "Cooked Chicken", ItemCategory.FOOD, "Restores 6 Hunger & 3 Hearts.", color = Color(0xFFD98841), foodRestore = 6, healRestore = 3),
        GameItem("ROTTEN_FLESH", "Rotten Flesh", ItemCategory.FOOD, "Emergency food (+3 Hunger).", color = Color(0xFF7B8D42), foodRestore = 3, healRestore = 0),
        GameItem("GOLDEN_APPLE", "Golden Apple", ItemCategory.FOOD, "Restores 10 Hunger & 10 Hearts!", color = Color(0xFFFFD700), foodRestore = 10, healRestore = 10)
    )

    val techItems: List<GameItem> = listOf(
        GameItem("tech_nether_key", "Nether Portal Frame", ItemCategory.TECH, "Unlocks The Nether & Moon.", color = Color(0xFF9D4EDD)),
        GameItem("tech_end_key", "Eye of Ender", ItemCategory.TECH, "Unlocks The End & Outer Solar Worlds.", color = Color(0xFF10B981)),
        GameItem("tech_solar_beacon", "Starheart Beacon", ItemCategory.TECH, "Unlocks The Sun Citadel.", color = Color(0xFFFFD60A))
    )

    private val hiddenRuntimeBlocks = setOf(
        BlockType.AIR,
        BlockType.WATER,
        BlockType.LAVA,
        BlockType.BEDROCK,
        BlockType.LAUNCHPAD,
        BlockType.REDSTONE_WIRE,
        BlockType.REDSTONE_WIRE_ON,
        BlockType.LEVER_ON,
        BlockType.REDSTONE_LAMP_ON,
        BlockType.PISTON_EXTENDED,
        BlockType.PISTON_HEAD
    )

    val blockItems: List<GameItem> = BlockType.entries
        .filter { it !in hiddenRuntimeBlocks }
        .map { block ->
            GameItem(
                id = block.name,
                name = block.displayName,
                category = ItemCategory.BLOCK,
                description = when (block) {
                    BlockType.REDSTONE_TORCH -> "Continuous Redstone power source (range 15)."
                    BlockType.LEVER_OFF -> "Tap placed Lever to toggle Redstone circuits ON/OFF."
                    BlockType.REDSTONE_LAMP -> "Glows brightly when powered by Redstone."
                    BlockType.PISTON -> "Pushes adjacent block upward when powered by Redstone."
                    BlockType.DISPENSER -> "Fires energy bolts at hostile mobs when powered."
                    BlockType.UPGRADE_FORGE -> "Tap to upgrade Pickaxe, Sword, Armor, Exo-Suit & Furnace!"
                    else -> "Placeable voxel block."
                },
                blockType = block,
                color = Color(block.primaryColor),
                fuelTicks = if (block == BlockType.OAK_PLANKS || block == BlockType.OAK_LOG || block == BlockType.BIRCH_LOG || block == BlockType.SPRUCE_LOG) 2 else 0
            )
        }

    val allItems: Map<String, GameItem> =
        (toolsAndWeapons + armorPieces + suits + materials + foods + techItems + blockItems).associateBy { it.id }

    fun getItem(id: String): GameItem? {
        allItems[id]?.let { return it }
        return when (id) {
            "tool_hand" -> getItem("tool_wood_pick")
            "WOOD" -> getItem("OAK_LOG")
            "LEAVES" -> getItem("OAK_LEAVES")
            "ENERGY_LAMP" -> getItem("GLOWSTONE")
            "ENERGY_GLASS" -> getItem("GLASS")
            "REDSTONE_WIRE", "REDSTONE_WIRE_ON" -> getItem("REDSTONE")
            "LEVER_ON" -> getItem("LEVER_OFF")
            "REDSTONE_LAMP_ON" -> getItem("REDSTONE_LAMP")
            "PISTON_EXTENDED" -> getItem("PISTON")
            else -> null
        }
    }

    val smeltingRecipes: List<SmeltingRecipe> = listOf(
        SmeltingRecipe("RAW_IRON", "IRON_INGOT", 1, 12L),
        SmeltingRecipe("IRON_ORE", "IRON_INGOT", 1, 12L),
        SmeltingRecipe("TITANIUM_ORE", "IRON_INGOT", 2, 18L),
        SmeltingRecipe("RAW_GOLD", "GOLD_INGOT", 1, 16L),
        SmeltingRecipe("GOLD_ORE", "GOLD_INGOT", 1, 16L),
        SmeltingRecipe("SOLAR_CORE", "GOLD_INGOT", 2, 24L),
        SmeltingRecipe("SAND", "GLASS", 1, 8L),
        SmeltingRecipe("RED_SAND", "GLASS", 1, 8L),
        SmeltingRecipe("COBBLESTONE", "STONE", 1, 8L),
        SmeltingRecipe("RAW_PORKCHOP", "COOKED_PORKCHOP", 1, 10L),
        SmeltingRecipe("RAW_BEEF", "COOKED_BEEF", 1, 10L),
        SmeltingRecipe("RAW_CHICKEN", "COOKED_CHICKEN", 1, 10L),
        SmeltingRecipe("OAK_LOG", "COAL", 1, 8L),
        SmeltingRecipe("BIRCH_LOG", "COAL", 1, 8L),
        SmeltingRecipe("SPRUCE_LOG", "COAL", 1, 8L)
    )

    fun findSmeltingOutput(inputId: String): SmeltingRecipe? =
        smeltingRecipes.firstOrNull { it.inputId == inputId }

    val recipes: List<CraftingRecipe> = listOf(
        CraftingRecipe(
            id = "recipe_oak_planks",
            resultItemId = "OAK_PLANKS",
            resultCount = 4,
            ingredients = mapOf("OAK_LOG" to 1),
            category = ItemCategory.BLOCK,
            gridSize = 2,
            pattern = listOf("W"),
            patternKey = mapOf('W' to "OAK_LOG")
        ),
        CraftingRecipe(
            id = "recipe_birch_planks",
            resultItemId = "OAK_PLANKS",
            resultCount = 4,
            ingredients = mapOf("BIRCH_LOG" to 1),
            category = ItemCategory.BLOCK,
            gridSize = 2,
            pattern = listOf("W"),
            patternKey = mapOf('W' to "BIRCH_LOG")
        ),
        CraftingRecipe(
            id = "recipe_spruce_planks",
            resultItemId = "OAK_PLANKS",
            resultCount = 4,
            ingredients = mapOf("SPRUCE_LOG" to 1),
            category = ItemCategory.BLOCK,
            gridSize = 2,
            pattern = listOf("W"),
            patternKey = mapOf('W' to "SPRUCE_LOG")
        ),
        CraftingRecipe(
            id = "recipe_sticks",
            resultItemId = "STICK",
            resultCount = 4,
            ingredients = mapOf("OAK_PLANKS" to 2),
            category = ItemCategory.MATERIAL,
            gridSize = 2,
            pattern = listOf("P", "P"),
            patternKey = mapOf('P' to "OAK_PLANKS")
        ),
        CraftingRecipe(
            id = "recipe_crafting_table",
            resultItemId = "CRAFTING_TABLE",
            resultCount = 1,
            ingredients = mapOf("OAK_PLANKS" to 4),
            category = ItemCategory.BLOCK,
            gridSize = 2,
            pattern = listOf("PP", "PP"),
            patternKey = mapOf('P' to "OAK_PLANKS")
        ),
        CraftingRecipe(
            id = "recipe_torches",
            resultItemId = "TORCH",
            resultCount = 4,
            ingredients = mapOf("COAL" to 1, "STICK" to 1),
            category = ItemCategory.BLOCK,
            gridSize = 2,
            pattern = listOf("C", "S"),
            patternKey = mapOf('C' to "COAL", 'S' to "STICK")
        ),
        CraftingRecipe(
            id = "recipe_furnace",
            resultItemId = "FURNACE",
            resultCount = 1,
            ingredients = mapOf("COBBLESTONE" to 8),
            category = ItemCategory.BLOCK,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("CCC", "C C", "CCC"),
            patternKey = mapOf('C' to "COBBLESTONE")
        ),
        CraftingRecipe(
            id = "recipe_chest",
            resultItemId = "STORAGE_CHEST",
            resultCount = 1,
            ingredients = mapOf("OAK_PLANKS" to 8),
            category = ItemCategory.BLOCK,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("PPP", "P P", "PPP"),
            patternKey = mapOf('P' to "OAK_PLANKS")
        ),
        CraftingRecipe(
            id = "recipe_wood_pick",
            resultItemId = "tool_wood_pick",
            ingredients = mapOf("OAK_PLANKS" to 3, "STICK" to 2),
            category = ItemCategory.TOOL,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("PPP", " S ", " S "),
            patternKey = mapOf('P' to "OAK_PLANKS", 'S' to "STICK")
        ),
        CraftingRecipe(
            id = "recipe_wood_axe",
            resultItemId = "tool_wood_axe",
            ingredients = mapOf("OAK_PLANKS" to 3, "STICK" to 2),
            category = ItemCategory.TOOL,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("PP ", "PS ", " S "),
            patternKey = mapOf('P' to "OAK_PLANKS", 'S' to "STICK")
        ),
        CraftingRecipe(
            id = "recipe_wood_shovel",
            resultItemId = "tool_wood_shovel",
            ingredients = mapOf("OAK_PLANKS" to 1, "STICK" to 2),
            category = ItemCategory.TOOL,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("P", "S", "S"),
            patternKey = mapOf('P' to "OAK_PLANKS", 'S' to "STICK")
        ),
        CraftingRecipe(
            id = "recipe_wood_sword",
            resultItemId = "weapon_wood_sword",
            ingredients = mapOf("OAK_PLANKS" to 2, "STICK" to 1),
            category = ItemCategory.WEAPON,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("P", "P", "S"),
            patternKey = mapOf('P' to "OAK_PLANKS", 'S' to "STICK")
        ),
        CraftingRecipe(
            id = "recipe_stone_pick",
            resultItemId = "tool_stone_pick",
            ingredients = mapOf("COBBLESTONE" to 3, "STICK" to 2),
            category = ItemCategory.TOOL,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("CCC", " S ", " S "),
            patternKey = mapOf('C' to "COBBLESTONE", 'S' to "STICK")
        ),
        CraftingRecipe(
            id = "recipe_stone_axe",
            resultItemId = "tool_stone_axe",
            ingredients = mapOf("COBBLESTONE" to 3, "STICK" to 2),
            category = ItemCategory.TOOL,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("CC ", "CS ", " S "),
            patternKey = mapOf('C' to "COBBLESTONE", 'S' to "STICK")
        ),
        CraftingRecipe(
            id = "recipe_stone_shovel",
            resultItemId = "tool_stone_shovel",
            ingredients = mapOf("COBBLESTONE" to 1, "STICK" to 2),
            category = ItemCategory.TOOL,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("C", "S", "S"),
            patternKey = mapOf('C' to "COBBLESTONE", 'S' to "STICK")
        ),
        CraftingRecipe(
            id = "recipe_stone_sword",
            resultItemId = "weapon_stone_sword",
            ingredients = mapOf("COBBLESTONE" to 2, "STICK" to 1),
            category = ItemCategory.WEAPON,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("C", "C", "S"),
            patternKey = mapOf('C' to "COBBLESTONE", 'S' to "STICK")
        ),
        CraftingRecipe(
            id = "recipe_iron_pick",
            resultItemId = "tool_iron_pick",
            ingredients = mapOf("IRON_INGOT" to 3, "STICK" to 2),
            category = ItemCategory.TOOL,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("III", " S ", " S "),
            patternKey = mapOf('I' to "IRON_INGOT", 'S' to "STICK")
        ),
        CraftingRecipe(
            id = "recipe_iron_axe",
            resultItemId = "tool_iron_axe",
            ingredients = mapOf("IRON_INGOT" to 3, "STICK" to 2),
            category = ItemCategory.TOOL,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("II ", "IS ", " S "),
            patternKey = mapOf('I' to "IRON_INGOT", 'S' to "STICK")
        ),
        CraftingRecipe(
            id = "recipe_iron_shovel",
            resultItemId = "tool_iron_shovel",
            ingredients = mapOf("IRON_INGOT" to 1, "STICK" to 2),
            category = ItemCategory.TOOL,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("I", "S", "S"),
            patternKey = mapOf('I' to "IRON_INGOT", 'S' to "STICK")
        ),
        CraftingRecipe(
            id = "recipe_iron_sword",
            resultItemId = "weapon_iron_sword",
            ingredients = mapOf("IRON_INGOT" to 2, "STICK" to 1),
            category = ItemCategory.WEAPON,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("I", "I", "S"),
            patternKey = mapOf('I' to "IRON_INGOT", 'S' to "STICK")
        ),
        CraftingRecipe(
            id = "recipe_diamond_pick",
            resultItemId = "tool_diamond_pick",
            ingredients = mapOf("DIAMOND" to 3, "STICK" to 2),
            category = ItemCategory.TOOL,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("DDD", " S ", " S "),
            patternKey = mapOf('D' to "DIAMOND", 'S' to "STICK")
        ),
        CraftingRecipe(
            id = "recipe_diamond_axe",
            resultItemId = "tool_diamond_axe",
            ingredients = mapOf("DIAMOND" to 3, "STICK" to 2),
            category = ItemCategory.TOOL,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("DD ", "DS ", " S "),
            patternKey = mapOf('D' to "DIAMOND", 'S' to "STICK")
        ),
        CraftingRecipe(
            id = "recipe_diamond_shovel",
            resultItemId = "tool_diamond_shovel",
            ingredients = mapOf("DIAMOND" to 1, "STICK" to 2),
            category = ItemCategory.TOOL,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("D", "S", "S"),
            patternKey = mapOf('D' to "DIAMOND", 'S' to "STICK")
        ),
        CraftingRecipe(
            id = "recipe_diamond_sword",
            resultItemId = "weapon_diamond_sword",
            ingredients = mapOf("DIAMOND" to 2, "STICK" to 1),
            category = ItemCategory.WEAPON,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("D", "D", "S"),
            patternKey = mapOf('D' to "DIAMOND", 'S' to "STICK")
        ),
        CraftingRecipe(
            id = "recipe_iron_helmet",
            resultItemId = "armor_iron_helmet",
            ingredients = mapOf("IRON_INGOT" to 5),
            category = ItemCategory.ARMOR,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("III", "I I"),
            patternKey = mapOf('I' to "IRON_INGOT")
        ),
        CraftingRecipe(
            id = "recipe_iron_chest",
            resultItemId = "armor_iron_chest",
            ingredients = mapOf("IRON_INGOT" to 8),
            category = ItemCategory.ARMOR,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("I I", "III", "III"),
            patternKey = mapOf('I' to "IRON_INGOT")
        ),
        CraftingRecipe(
            id = "recipe_iron_legs",
            resultItemId = "armor_iron_legs",
            ingredients = mapOf("IRON_INGOT" to 7),
            category = ItemCategory.ARMOR,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("III", "I I", "I I"),
            patternKey = mapOf('I' to "IRON_INGOT")
        ),
        CraftingRecipe(
            id = "recipe_iron_boots",
            resultItemId = "armor_iron_boots",
            ingredients = mapOf("IRON_INGOT" to 4),
            category = ItemCategory.ARMOR,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("I I", "I I"),
            patternKey = mapOf('I' to "IRON_INGOT")
        ),
        CraftingRecipe(
            id = "recipe_diamond_helmet",
            resultItemId = "armor_diamond_helmet",
            ingredients = mapOf("DIAMOND" to 5),
            category = ItemCategory.ARMOR,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("DDD", "D D"),
            patternKey = mapOf('D' to "DIAMOND")
        ),
        CraftingRecipe(
            id = "recipe_diamond_chest",
            resultItemId = "armor_diamond_chest",
            ingredients = mapOf("DIAMOND" to 8),
            category = ItemCategory.ARMOR,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("D D", "DDD", "DDD"),
            patternKey = mapOf('D' to "DIAMOND")
        ),
        CraftingRecipe(
            id = "recipe_diamond_legs",
            resultItemId = "armor_diamond_legs",
            ingredients = mapOf("DIAMOND" to 7),
            category = ItemCategory.ARMOR,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("DDD", "D D", "D D"),
            patternKey = mapOf('D' to "DIAMOND")
        ),
        CraftingRecipe(
            id = "recipe_diamond_boots",
            resultItemId = "armor_diamond_boots",
            ingredients = mapOf("DIAMOND" to 4),
            category = ItemCategory.ARMOR,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("D D", "D D"),
            patternKey = mapOf('D' to "DIAMOND")
        ),
        CraftingRecipe(
            id = "recipe_leather_helmet",
            resultItemId = "armor_leather_helmet",
            ingredients = mapOf("LEATHER" to 5),
            category = ItemCategory.ARMOR,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("LLL", "L L"),
            patternKey = mapOf('L' to "LEATHER")
        ),
        CraftingRecipe(
            id = "recipe_leather_chest",
            resultItemId = "armor_leather_chest",
            ingredients = mapOf("LEATHER" to 8),
            category = ItemCategory.ARMOR,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("L L", "LLL", "LLL"),
            patternKey = mapOf('L' to "LEATHER")
        ),
        CraftingRecipe(
            id = "recipe_leather_legs",
            resultItemId = "armor_leather_legs",
            ingredients = mapOf("LEATHER" to 7),
            category = ItemCategory.ARMOR,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("LLL", "L L", "L L"),
            patternKey = mapOf('L' to "LEATHER")
        ),
        CraftingRecipe(
            id = "recipe_leather_boots",
            resultItemId = "armor_leather_boots",
            ingredients = mapOf("LEATHER" to 4),
            category = ItemCategory.ARMOR,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("L L", "L L"),
            patternKey = mapOf('L' to "LEATHER")
        ),
        CraftingRecipe(
            id = "recipe_iron_block",
            resultItemId = "STEEL_PLATING",
            ingredients = mapOf("IRON_INGOT" to 9),
            category = ItemCategory.BLOCK,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("III", "III", "III"),
            patternKey = mapOf('I' to "IRON_INGOT")
        ),
        CraftingRecipe(
            id = "recipe_wool",
            resultItemId = "WOOL_WHITE",
            resultCount = 1,
            ingredients = mapOf("STRING" to 4),
            category = ItemCategory.BLOCK,
            gridSize = 2,
            pattern = listOf("SS", "SS"),
            patternKey = mapOf('S' to "STRING")
        ),
        CraftingRecipe(
            id = "recipe_tnt",
            resultItemId = "TNT",
            resultCount = 1,
            ingredients = mapOf("GUNPOWDER" to 5, "SAND" to 4),
            category = ItemCategory.BLOCK,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("GSG", "SGS", "GSG"),
            patternKey = mapOf('G' to "GUNPOWDER", 'S' to "SAND")
        ),
        CraftingRecipe(
            id = "recipe_flint_steel",
            resultItemId = "FLINT_STEEL",
            ingredients = mapOf("IRON_INGOT" to 1, "GRAVEL" to 1),
            category = ItemCategory.TOOL,
            gridSize = 2
        ),
        CraftingRecipe(
            id = "recipe_golden_apple",
            resultItemId = "GOLDEN_APPLE",
            ingredients = mapOf("APPLE" to 1, "GOLD_INGOT" to 8),
            category = ItemCategory.FOOD,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("GGG", "GAG", "GGG"),
            patternKey = mapOf('G' to "GOLD_INGOT", 'A' to "APPLE")
        ),
        CraftingRecipe(
            id = "recipe_bricks",
            resultItemId = "BRICKS",
            resultCount = 4,
            ingredients = mapOf("STONE" to 4, "REDSTONE" to 1),
            category = ItemCategory.BLOCK,
            requiresTable = true,
            gridSize = 3
        ),
        CraftingRecipe(
            id = "recipe_bookshelf",
            resultItemId = "BOOKSHELF",
            resultCount = 1,
            ingredients = mapOf("OAK_PLANKS" to 6, "LEATHER" to 3),
            category = ItemCategory.BLOCK,
            requiresTable = true,
            gridSize = 3
        ),
        CraftingRecipe(
            id = "recipe_suit_nether",
            resultItemId = "suit_nether",
            ingredients = mapOf("IRON_INGOT" to 4, "REDSTONE" to 2, "DIAMOND" to 1),
            category = ItemCategory.SUIT,
            requiresTable = true,
            gridSize = 3
        ),
        CraftingRecipe(
            id = "recipe_nether_portal",
            resultItemId = "tech_nether_key",
            ingredients = mapOf("OBSIDIAN" to 4, "IRON_INGOT" to 2, "REDSTONE" to 2),
            category = ItemCategory.TECH,
            requiresTable = true,
            gridSize = 3,
            unlockPlanetUnlockId = "nether_moon"
        ),
        CraftingRecipe(
            id = "recipe_eye_of_ender",
            resultItemId = "tech_end_key",
            ingredients = mapOf("ENDER_PEARL" to 2, "GLOWSTONE" to 2, "DIAMOND" to 2),
            category = ItemCategory.TECH,
            requiresTable = true,
            gridSize = 3,
            unlockPlanetUnlockId = "end_outer"
        ),
        CraftingRecipe(
            id = "recipe_suit_ultimate",
            resultItemId = "suit_ultimate",
            ingredients = mapOf("DIAMOND" to 4, "END_STONE" to 4, "TROPHY_BLOCK" to 1),
            category = ItemCategory.SUIT,
            requiresTable = true,
            gridSize = 3
        ),
        CraftingRecipe(
            id = "recipe_solar_beacon",
            resultItemId = "tech_solar_beacon",
            ingredients = mapOf("EMERALD" to 3, "DIAMOND" to 3, "TROPHY_BLOCK" to 2),
            category = ItemCategory.TECH,
            requiresTable = true,
            gridSize = 3,
            unlockPlanetUnlockId = "sun"
        ),
        CraftingRecipe(
            id = "recipe_helium_glow",
            resultItemId = "GLOWSTONE",
            resultCount = 4,
            ingredients = mapOf("HELIUM_CRYSTAL" to 1, "STICK" to 1),
            category = ItemCategory.BLOCK,
            gridSize = 2
        ),
        CraftingRecipe(
            id = "recipe_titanium_plating",
            resultItemId = "STEEL_PLATING",
            resultCount = 2,
            ingredients = mapOf("TITANIUM_ORE" to 4, "COAL" to 1),
            category = ItemCategory.BLOCK,
            requiresTable = true,
            gridSize = 3
        ),
        CraftingRecipe(
            id = "recipe_solar_apple",
            resultItemId = "GOLDEN_APPLE",
            resultCount = 2,
            ingredients = mapOf("APPLE" to 1, "SOLAR_CORE" to 2),
            category = ItemCategory.FOOD,
            requiresTable = true,
            gridSize = 3
        ),
        // Redstone Engineering Recipes
        CraftingRecipe(
            id = "recipe_redstone_torch",
            resultItemId = "REDSTONE_TORCH",
            resultCount = 2,
            ingredients = mapOf("REDSTONE" to 1, "STICK" to 1),
            category = ItemCategory.BLOCK,
            gridSize = 2,
            pattern = listOf("R", "S"),
            patternKey = mapOf('R' to "REDSTONE", 'S' to "STICK")
        ),
        CraftingRecipe(
            id = "recipe_lever",
            resultItemId = "LEVER_OFF",
            resultCount = 1,
            ingredients = mapOf("COBBLESTONE" to 1, "STICK" to 1),
            category = ItemCategory.BLOCK,
            gridSize = 2,
            pattern = listOf("S", "C"),
            patternKey = mapOf('S' to "STICK", 'C' to "COBBLESTONE")
        ),
        CraftingRecipe(
            id = "recipe_redstone_lamp",
            resultItemId = "REDSTONE_LAMP",
            resultCount = 1,
            ingredients = mapOf("REDSTONE" to 4, "GLOWSTONE" to 1),
            category = ItemCategory.BLOCK,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf(" R ", "RGR", " R "),
            patternKey = mapOf('R' to "REDSTONE", 'G' to "GLOWSTONE")
        ),
        CraftingRecipe(
            id = "recipe_piston",
            resultItemId = "PISTON",
            resultCount = 1,
            ingredients = mapOf("OAK_PLANKS" to 3, "COBBLESTONE" to 4, "IRON_INGOT" to 1, "REDSTONE" to 1),
            category = ItemCategory.BLOCK,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("PPP", "CIC", "CRC"),
            patternKey = mapOf('P' to "OAK_PLANKS", 'C' to "COBBLESTONE", 'I' to "IRON_INGOT", 'R' to "REDSTONE")
        ),
        CraftingRecipe(
            id = "recipe_dispenser",
            resultItemId = "DISPENSER",
            resultCount = 1,
            ingredients = mapOf("COBBLESTONE" to 7, "STRING" to 1, "REDSTONE" to 1),
            category = ItemCategory.BLOCK,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("CCC", "CSC", "CRC"),
            patternKey = mapOf('C' to "COBBLESTONE", 'S' to "STRING", 'R' to "REDSTONE")
        ),
        CraftingRecipe(
            id = "recipe_upgrade_forge",
            resultItemId = "UPGRADE_FORGE",
            resultCount = 1,
            ingredients = mapOf("IRON_INGOT" to 4, "REDSTONE" to 2, "DIAMOND" to 1),
            category = ItemCategory.BLOCK,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("III", " R ", "DRI"),
            patternKey = mapOf('I' to "IRON_INGOT", 'R' to "REDSTONE", 'D' to "DIAMOND")
        ),
        // Titanium Cosmic Tier Recipes
        CraftingRecipe(
            id = "recipe_titanium_pick",
            resultItemId = "tool_titanium_pick",
            ingredients = mapOf("TITANIUM_ORE" to 3, "STICK" to 2),
            category = ItemCategory.TOOL,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("TTT", " S ", " S "),
            patternKey = mapOf('T' to "TITANIUM_ORE", 'S' to "STICK")
        ),
        CraftingRecipe(
            id = "recipe_titanium_axe",
            resultItemId = "tool_titanium_axe",
            ingredients = mapOf("TITANIUM_ORE" to 3, "STICK" to 2),
            category = ItemCategory.TOOL,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("TT ", "TS ", " S "),
            patternKey = mapOf('T' to "TITANIUM_ORE", 'S' to "STICK")
        ),
        CraftingRecipe(
            id = "recipe_titanium_shovel",
            resultItemId = "tool_titanium_shovel",
            ingredients = mapOf("TITANIUM_ORE" to 1, "STICK" to 2),
            category = ItemCategory.TOOL,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("T", "S", "S"),
            patternKey = mapOf('T' to "TITANIUM_ORE", 'S' to "STICK")
        ),
        CraftingRecipe(
            id = "recipe_titanium_sword",
            resultItemId = "weapon_titanium_sword",
            ingredients = mapOf("TITANIUM_ORE" to 2, "STICK" to 1),
            category = ItemCategory.WEAPON,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("T", "T", "S"),
            patternKey = mapOf('T' to "TITANIUM_ORE", 'S' to "STICK")
        ),
        CraftingRecipe(
            id = "recipe_titanium_helmet",
            resultItemId = "armor_titanium_helmet",
            ingredients = mapOf("TITANIUM_ORE" to 5),
            category = ItemCategory.ARMOR,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("TTT", "T T"),
            patternKey = mapOf('T' to "TITANIUM_ORE")
        ),
        CraftingRecipe(
            id = "recipe_titanium_chest",
            resultItemId = "armor_titanium_chest",
            ingredients = mapOf("TITANIUM_ORE" to 8),
            category = ItemCategory.ARMOR,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("T T", "TTT", "TTT"),
            patternKey = mapOf('T' to "TITANIUM_ORE")
        ),
        CraftingRecipe(
            id = "recipe_titanium_legs",
            resultItemId = "armor_titanium_legs",
            ingredients = mapOf("TITANIUM_ORE" to 7),
            category = ItemCategory.ARMOR,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("TTT", "T T", "T T"),
            patternKey = mapOf('T' to "TITANIUM_ORE")
        ),
        CraftingRecipe(
            id = "recipe_titanium_boots",
            resultItemId = "armor_titanium_boots",
            ingredients = mapOf("TITANIUM_ORE" to 4),
            category = ItemCategory.ARMOR,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("T T", "T T"),
            patternKey = mapOf('T' to "TITANIUM_ORE")
        ),
        // Starforged Solar Tier Recipes
        CraftingRecipe(
            id = "recipe_solar_pick",
            resultItemId = "tool_solar_pick",
            ingredients = mapOf("SOLAR_CORE" to 3, "STICK" to 2),
            category = ItemCategory.TOOL,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("CCC", " S ", " S "),
            patternKey = mapOf('C' to "SOLAR_CORE", 'S' to "STICK")
        ),
        CraftingRecipe(
            id = "recipe_solar_axe",
            resultItemId = "tool_solar_axe",
            ingredients = mapOf("SOLAR_CORE" to 3, "STICK" to 2),
            category = ItemCategory.TOOL,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("CC ", "CS ", " S "),
            patternKey = mapOf('C' to "SOLAR_CORE", 'S' to "STICK")
        ),
        CraftingRecipe(
            id = "recipe_solar_shovel",
            resultItemId = "tool_solar_shovel",
            ingredients = mapOf("SOLAR_CORE" to 1, "STICK" to 2),
            category = ItemCategory.TOOL,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("C", "S", "S"),
            patternKey = mapOf('C' to "SOLAR_CORE", 'S' to "STICK")
        ),
        CraftingRecipe(
            id = "recipe_solar_sword",
            resultItemId = "weapon_solar_sword",
            ingredients = mapOf("SOLAR_CORE" to 2, "STICK" to 1),
            category = ItemCategory.WEAPON,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("C", "C", "S"),
            patternKey = mapOf('C' to "SOLAR_CORE", 'S' to "STICK")
        ),
        CraftingRecipe(
            id = "recipe_solar_helmet",
            resultItemId = "armor_solar_helmet",
            ingredients = mapOf("SOLAR_CORE" to 5),
            category = ItemCategory.ARMOR,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("CCC", "C C"),
            patternKey = mapOf('C' to "SOLAR_CORE")
        ),
        CraftingRecipe(
            id = "recipe_solar_chest",
            resultItemId = "armor_solar_chest",
            ingredients = mapOf("SOLAR_CORE" to 8),
            category = ItemCategory.ARMOR,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("C C", "CCC", "CCC"),
            patternKey = mapOf('C' to "SOLAR_CORE")
        ),
        CraftingRecipe(
            id = "recipe_solar_legs",
            resultItemId = "armor_solar_legs",
            ingredients = mapOf("SOLAR_CORE" to 7),
            category = ItemCategory.ARMOR,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("CCC", "C C", "C C"),
            patternKey = mapOf('C' to "SOLAR_CORE")
        ),
        CraftingRecipe(
            id = "recipe_solar_boots",
            resultItemId = "armor_solar_boots",
            ingredients = mapOf("SOLAR_CORE" to 4),
            category = ItemCategory.ARMOR,
            requiresTable = true,
            gridSize = 3,
            pattern = listOf("C C", "C C"),
            patternKey = mapOf('C' to "SOLAR_CORE")
        ),
        CraftingRecipe(
            id = "recipe_suit_overlord",
            resultItemId = "suit_overlord",
            ingredients = mapOf("SOLAR_CORE" to 4, "HELIUM_CRYSTAL" to 2, "TROPHY_BLOCK" to 1, "REDSTONE" to 2),
            category = ItemCategory.SUIT,
            requiresTable = true,
            gridSize = 3
        )
    )

    val planets: List<PlanetDef> = listOf(
        PlanetDef(
            id = "earth",
            order = 1,
            name = "Overworld",
            subtitle = "Infinite Biomes & Caves",
            gravity = 1.0f,
            skyTopColor = 0xFF3E78E0.toInt(),
            skyHorizonColor = 0xFF8CC8FF.toInt(),
            fogColor = 0xFFA2D2FF.toInt(),
            fogDensity = 0.011f,
            floatingIslands = false,
            hasDayNight = true,
            hazardLabel = "Classic Biomes • Day/Night Cycle",
            requiredSuitTier = 0,
            unlockKeyItemId = null,
            primarySurfaceBlock = BlockType.GRASS,
            subSurfaceBlock = BlockType.DIRT,
            deepBlock = BlockType.STONE,
            rareOres = listOf(BlockType.COAL_ORE, BlockType.COPPER_ORE, BlockType.IRON_ORE, BlockType.GOLD_ORE, BlockType.REDSTONE_ORE, BlockType.LAPIS_ORE, BlockType.DIAMOND_ORE, BlockType.EMERALD_ORE),
            enemyName = "Zombie",
            enemyColor = 0xFF4F8A3A.toInt(),
            enemyHp = 20,
            enemyDamage = 3,
            boss = BossDef(
                id = "boss_earth",
                name = "Warden Colossus",
                title = "Deep Dark Guardian",
                maxHp = 180,
                attackDamage = 7,
                primaryColor = 0xFF143542.toInt(),
                accentColor = 0xFF00E5FF.toInt(),
                scale = 2.1f,
                abilityName = "Sonic Boom",
                rewardXp = 150L,
                rewardItems = mapOf("DIAMOND" to 3, "GOLD_INGOT" to 4, "TROPHY_BLOCK" to 1)
            ),
            themeAccent = Color(0xFF4CAF50)
        ),
        PlanetDef(
            id = "nether",
            order = 2,
            name = "The Nether",
            subtitle = "Magma Caverns & Obsidian Pillars",
            gravity = 0.95f,
            skyTopColor = 0xFF280505.toInt(),
            skyHorizonColor = 0xFF6B1510.toInt(),
            fogColor = 0xFF4E0E0A.toInt(),
            fogDensity = 0.016f,
            floatingIslands = false,
            hasDayNight = false,
            hazardLabel = "Infernal Heat • Blazes & Piglin Brutes",
            requiredSuitTier = 0,
            unlockKeyItemId = "tech_nether_key",
            primarySurfaceBlock = BlockType.NETHERRACK,
            subSurfaceBlock = BlockType.NETHERRACK,
            deepBlock = BlockType.NETHERRACK,
            rareOres = listOf(BlockType.GOLD_ORE, BlockType.GLOWSTONE, BlockType.SOLAR_STONE),
            enemyName = "Blaze Sentinel & Piglin Brute",
            enemyColor = 0xFFFFB703.toInt(),
            enemyHp = 30,
            enemyDamage = 6,
            boss = BossDef(
                id = "boss_nether",
                name = "The Wither",
                title = "Three-Headed Terror",
                maxHp = 260,
                attackDamage = 9,
                primaryColor = 0xFF1D1D1D.toInt(),
                accentColor = 0xFFFF5E00.toInt(),
                scale = 2.4f,
                abilityName = "Wither Skulls",
                rewardXp = 320L,
                rewardItems = mapOf("DIAMOND" to 5, "GLOWSTONE" to 8, "TROPHY_BLOCK" to 1)
            ),
            themeAccent = Color(0xFFFF5722)
        ),
        PlanetDef(
            id = "end",
            order = 3,
            name = "The End",
            subtitle = "Void Islands & Crystal Spires",
            gravity = 0.72f,
            skyTopColor = 0xFF0A0514.toInt(),
            skyHorizonColor = 0xFF1A0D33.toInt(),
            fogColor = 0xFF120824.toInt(),
            fogDensity = 0.014f,
            floatingIslands = true,
            hasDayNight = false,
            hazardLabel = "Ender Pokémon Team • Void Shulkers & Phantoms",
            requiredSuitTier = 0,
            unlockKeyItemId = "tech_end_key",
            primarySurfaceBlock = BlockType.END_STONE,
            subSurfaceBlock = BlockType.END_STONE,
            deepBlock = BlockType.OBSIDIAN,
            rareOres = listOf(BlockType.OBSIDIAN, BlockType.DIAMOND_ORE, BlockType.HELIUM_CRYSTAL),
            enemyName = "Ender Pokémon Team & Shulkers",
            enemyColor = 0xFF8C4994.toInt(),
            enemyHp = 34,
            enemyDamage = 6,
            boss = BossDef(
                id = "boss_end",
                name = "Ender Pokémon Team",
                title = "All-1025 Void Champions",
                maxHp = 440,
                attackDamage = 11,
                primaryColor = 0xFF28123D.toInt(),
                accentColor = 0xFFE879F9.toInt(),
                scale = 2.8f,
                abilityName = "Ender Poké-Team Blitz",
                rewardXp = 750L,
                rewardItems = mapOf("DIAMOND" to 8, "ENDER_PEARL" to 8, "TROPHY_BLOCK" to 2)
            ),
            themeAccent = Color(0xFFC084FC)
        ),
        PlanetDef(
            id = "moon",
            order = 4,
            name = "Moon",
            subtitle = "Impact Craters & Helium Spires",
            gravity = 0.42f,
            skyTopColor = 0xFF02040A.toInt(),
            skyHorizonColor = 0xFF0A1128.toInt(),
            fogColor = 0xFF0C1224.toInt(),
            fogDensity = 0.011f,
            floatingIslands = false,
            hasDayNight = false,
            hazardLabel = "Low-G Vacuum • Lunar Sentinels (Suit T2)",
            requiredSuitTier = 2,
            unlockKeyItemId = "tech_nether_key",
            primarySurfaceBlock = BlockType.LUNAR_REGOLITH,
            subSurfaceBlock = BlockType.LUNAR_REGOLITH,
            deepBlock = BlockType.STONE,
            rareOres = listOf(BlockType.TITANIUM_ORE, BlockType.HELIUM_CRYSTAL),
            enemyName = "Lunar Sentinel & Crater Titan",
            enemyColor = 0xFF38BDF8.toInt(),
            enemyHp = 31,
            enemyDamage = 6,
            boss = BossDef(
                id = "boss_moon",
                name = "Lunar Destroyer",
                title = "Orbital Siege Mech",
                maxHp = 280,
                attackDamage = 8,
                primaryColor = 0xFFCBD5E1.toInt(),
                accentColor = 0xFF9D4EDD.toInt(),
                scale = 2.4f,
                abilityName = "Gravity Pulse",
                rewardXp = 250L,
                rewardItems = mapOf("TITANIUM_ORE" to 6, "HELIUM_CRYSTAL" to 4, "TROPHY_BLOCK" to 1)
            ),
            themeAccent = Color(0xFFCBD5E1)
        ),
        PlanetDef(
            id = "mars",
            order = 5,
            name = "Mars",
            subtitle = "Red Dunes, Mesas & Ruins",
            gravity = 0.65f,
            skyTopColor = 0xFF2A0E0A.toInt(),
            skyHorizonColor = 0xFFA34128.toInt(),
            fogColor = 0xFF8C3620.toInt(),
            fogDensity = 0.014f,
            floatingIslands = false,
            hasDayNight = true,
            hazardLabel = "Dust Storms • Martian Stalkers (Suit T2)",
            requiredSuitTier = 2,
            unlockKeyItemId = "tech_nether_key",
            primarySurfaceBlock = BlockType.RED_SAND,
            subSurfaceBlock = BlockType.MARTIAN_ROCK,
            deepBlock = BlockType.MARTIAN_ROCK,
            rareOres = listOf(BlockType.IRON_ORE, BlockType.GOLD_ORE, BlockType.REDSTONE_ORE, BlockType.DIAMOND_ORE),
            enemyName = "Martian Stalker & Sandstorm Fiend",
            enemyColor = 0xFFB91C1C.toInt(),
            enemyHp = 28,
            enemyDamage = 6,
            boss = BossDef(
                id = "boss_mars",
                name = "Crimson King",
                title = "Martian Warlord",
                maxHp = 320,
                attackDamage = 9,
                primaryColor = 0xFF7F1D1D.toInt(),
                accentColor = 0xFFFF4081.toInt(),
                scale = 2.5f,
                abilityName = "Crimson Barrage",
                rewardXp = 340L,
                rewardItems = mapOf("IRON_INGOT" to 8, "REDSTONE" to 6, "TROPHY_BLOCK" to 1)
            ),
            themeAccent = Color(0xFFFF4D4D)
        ),
        PlanetDef(
            id = "sun",
            order = 6,
            name = "The Sun",
            subtitle = "Solar Corona Forge & Arches",
            gravity = 0.92f,
            skyTopColor = 0xFF3B0800.toInt(),
            skyHorizonColor = 0xFFFF6D00.toInt(),
            fogColor = 0xFFBF360C.toInt(),
            fogDensity = 0.014f,
            floatingIslands = true,
            hasDayNight = false,
            hazardLabel = "Solar Corona • Seraphs & Colossus (Suit T5)",
            requiredSuitTier = 5,
            unlockKeyItemId = "tech_solar_beacon",
            primarySurfaceBlock = BlockType.SOLAR_STONE,
            subSurfaceBlock = BlockType.SOLAR_STONE,
            deepBlock = BlockType.OBSIDIAN,
            rareOres = listOf(BlockType.SOLAR_CORE, BlockType.GLOWSTONE),
            enemyName = "Corona Seraph & Inferno Colossus",
            enemyColor = 0xFFFFD600.toInt(),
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
            themeAccent = Color(0xFFFFD60A)
        )
    )

    fun getPlanet(id: String): PlanetDef = planets.firstOrNull { it.id == id } ?: planets.first()

    val missions: List<MissionDef> = listOf(
        MissionDef(
            id = "m_wood_tools",
            title = "Getting Wood",
            description = "Chop Oak/Birch/Spruce Logs, craft Planks, and build a Crafting Table.",
            rewardXp = 60L
        ) { p -> p.countItem("CRAFTING_TABLE") > 0L || p.countItem("OAK_PLANKS") >= 4L },
        MissionDef(
            id = "m_stone_age",
            title = "Stone Age & Furnace",
            description = "Mine Cobblestone and craft a Stone Pickaxe or Furnace.",
            rewardXp = 100L
        ) { p -> p.countItem("tool_stone_pick") > 0L || p.countItem("FURNACE") > 0L },
        MissionDef(
            id = "m_acquire_iron",
            title = "Acquire Hardware",
            description = "Smelt Raw Iron in a Furnace and craft an Iron Pickaxe or Sword.",
            rewardXp = 150L
        ) { p -> p.countItem("IRON_INGOT") > 0L || p.countItem("tool_iron_pick") > 0L || p.countItem("weapon_iron_sword") > 0L },
        MissionDef(
            id = "m_diamonds",
            title = "Diamonds!",
            description = "Mine deep underground (Y < 18) to collect Diamonds.",
            rewardXp = 250L
        ) { p -> p.countItem("DIAMOND") > 0L || p.countItem("tool_diamond_pick") > 0L },
        MissionDef(
            id = "m_nether",
            title = "We Need to Go Deeper",
            description = "Craft the Nether Portal Frame and visit The Nether.",
            rewardXp = 320L
        ) { p -> "nether" in p.unlockedPlanets },
        MissionDef(
            id = "m_end",
            title = "The End?",
            description = "Craft Eye of Ender and defeat the Ender Pokémon Team!",
            rewardXp = 600L
        ) { p -> "boss_end" in p.defeatedBosses },
        MissionDef(
            id = "m_verity_warden",
            title = "Deep Dark Verity",
            description = "Summon or hunt and defeat the terrifying Verity Warden!",
            rewardXp = 350L
        ) { p -> "Verity Silenced" in p.unlockedAchievements },
        MissionDef(
            id = "m_redstone_engineer",
            title = "Redstone Engineer",
            description = "Craft or obtain a Lever, Redstone Lamp, Piston, or Turret.",
            rewardXp = 220L
        ) { p -> p.countItem("REDSTONE_LAMP") > 0L || p.countItem("PISTON") > 0L || p.countItem("DISPENSER") > 0L || p.countItem("LEVER_OFF") > 0L },
        MissionDef(
            id = "m_upgrade_master",
            title = "Starforged Upgrades",
            description = "Upgrade any Pickaxe, Sword, Armor, Suit, or Furnace in the Upgrade Forge.",
            rewardXp = 260L
        ) { p -> p.totalUpgradeCount() > 0 },
        MissionDef(
            id = "m_inferno_king",
            title = "Crown of the Sun",
            description = "Forge the Starforged Ender Suit and defeat the Inferno King!",
            rewardXp = 1500L
        ) { p -> "boss_sun" in p.defeatedBosses }
    )
}
