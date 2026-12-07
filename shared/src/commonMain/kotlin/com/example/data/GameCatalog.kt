package com.example.data

enum class ToolType {
    NONE,
    PICKAXE,
    AXE,
    SHOVEL,
    SWORD,
    BLASTER,
    BATON,
    THROWABLE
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
    THROWABLE,
    SPECIAL,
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
    OAK_LEAVES(12, "Oak Leaves", 0.25f, true, false, false, ToolType.NONE, 0, "APPLE", 0xFF3A7E28.toInt(), 0xFF285D1A.toInt(), 0xFF51A33B.toInt()),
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
    TROPHY_BLOCK(54, "Ender Trophy", 2.0f, true, false, true, ToolType.PICKAXE, 0, "TROPHY_BLOCK", 0xFF9D4EDD.toInt(), 0xFF00E5FF.toInt(), 0xFFFFB703.toInt()),
    REDSTONE_WIRE(55, "Redstone Wire", 0.1f, false, false, false, ToolType.NONE, 0, "REDSTONE", 0xFF8C1414.toInt(), 0xFF590A0A.toInt(), 0xFFB82525.toInt()),
    REDSTONE_LAMP(56, "Redstone Lamp", 0.3f, true, false, false, ToolType.PICKAXE, 0, "REDSTONE_LAMP", 0xFF593E2B.toInt(), 0xFF3E291A.toInt(), 0xFF7A5A3E.toInt()),
    REDSTONE_TORCH(57, "Redstone Torch", 0.1f, false, true, true, ToolType.NONE, 0, "REDSTONE_TORCH", 0xFF7A2E2E.toInt(), 0xFFFF3333.toInt(), 0xFFFF6666.toInt()),
    LEVER_OFF(58, "Lever", 0.5f, false, true, false, ToolType.NONE, 0, "LEVER_OFF", 0xFF707070.toInt(), 0xFF404040.toInt(), 0xFFB0B0B0.toInt()),
    LEVER_ON(59, "Powered Lever", 0.5f, false, true, true, ToolType.NONE, 0, "LEVER_OFF", 0xFF707070.toInt(), 0xFF00E5FF.toInt(), 0xFFFFFFFF.toInt()),
    PISTON(60, "Piston", 1.5f, true, false, false, ToolType.PICKAXE, 0, "PISTON", 0xFF8F8F8F.toInt(), 0xFF6B5A42.toInt(), 0xFFB8B8B8.toInt()),
    STICKY_PISTON(61, "Sticky Piston", 1.5f, true, false, false, ToolType.PICKAXE, 0, "STICKY_PISTON", 0xFF388E3C.toInt(), 0xFF6B5A42.toInt(), 0xFF81C784.toInt()),
    DISPENSER(62, "Dispenser", 3.5f, true, false, false, ToolType.PICKAXE, 1, "DISPENSER", 0xFF5E5E5E.toInt(), 0xFF383838.toInt(), 0xFF9E9E9E.toInt()),
    UPGRADE_FORGE(63, "Upgrade Forge", 2.5f, true, false, true, ToolType.PICKAXE, 0, "UPGRADE_FORGE", 0xFF3B2E58.toInt(), 0xFF00E5FF.toInt(), 0xFFFFB703.toInt()),
    REDSTONE_WIRE_ON(64, "Powered Redstone Wire", 0.1f, false, false, true, ToolType.NONE, 0, "REDSTONE", 0xFFFF2424.toInt(), 0xFFFF7A7A.toInt(), 0xFFFFFFFF.toInt()),
    REDSTONE_LAMP_ON(65, "Lit Redstone Lamp", 0.3f, true, false, true, ToolType.PICKAXE, 0, "REDSTONE_LAMP", 0xFFFFBB33.toInt(), 0xFFFFE57F.toInt(), 0xFFFFFFFF.toInt()),
    PISTON_EXTENDED(66, "Extended Piston", 1.5f, true, false, false, ToolType.PICKAXE, 0, "PISTON", 0xFF707070.toInt(), 0xFF5E4B35.toInt(), 0xFF00E5FF.toInt()),
    PISTON_HEAD(67, "Piston Head", 1.5f, true, false, false, ToolType.PICKAXE, 0, null, 0xFFA2824E.toInt(), 0xFF6B5130.toInt(), 0xFFCBD5E1.toInt()),
    MERCURY_BASALT(68, "Mercury Basalt", 1.7f, true, false, false, ToolType.PICKAXE, 0, "MERCURY_BASALT", 0xFF5C5258.toInt(), 0xFF3B3538.toInt(), 0xFF8C7A74.toInt()),
    SUNFIRE_QUARTZ(69, "Sunfire Quartz", 2.6f, true, false, true, ToolType.PICKAXE, 2, "SUNFIRE_QUARTZ", 0xFFFF9E00.toInt(), 0xFF5C5258.toInt(), 0xFFFFE57F.toInt()),
    VENUS_BASALT(70, "Venusian Basalt", 1.8f, true, false, false, ToolType.PICKAXE, 0, "VENUS_BASALT", 0xFF9A6628.toInt(), 0xFF7C4D1E.toInt(), 0xFFB88635.toInt()),
    SULFUR_ORE(71, "Sulfur Ore", 2.4f, true, false, true, ToolType.PICKAXE, 1, "SULFUR_ORE", 0xFFFACC15.toInt(), 0xFF7C4D1E.toInt(), 0xFFFEF08A.toInt()),
    ACID_CLOUDSTONE(72, "Sulfur Crust", 1.2f, true, false, false, ToolType.SHOVEL, 0, "ACID_CLOUDSTONE", 0xFFEAB308.toInt(), 0xFFFDE047.toInt(), 0xFFCA8A04.toInt()),
    JUPITER_STORMSTONE(73, "Stormband Stone", 2.1f, true, false, false, ToolType.PICKAXE, 1, "JUPITER_STORMSTONE", 0xFFD97706.toInt(), 0xFFC2410C.toInt(), 0xFFFDBA74.toInt()),
    METALLIC_HYDROGEN(74, "Metallic Hydrogen Ore", 3.1f, true, false, true, ToolType.PICKAXE, 2, "METALLIC_HYDROGEN", 0xFF38BDF8.toInt(), 0xFF9A3412.toInt(), 0xFFE0F2FE.toInt()),
    SATURN_GOLDSTONE(75, "Saturnian Goldstone", 1.9f, true, false, false, ToolType.PICKAXE, 1, "SATURN_GOLDSTONE", 0xFFD4A359.toInt(), 0xFFE6C27A.toInt(), 0xFFFAEDCD.toInt()),
    RING_ICE(76, "Ring Crystal Ice", 1.1f, true, true, true, ToolType.PICKAXE, 1, "RING_ICE", 0xCCE0F2FE.toInt(), 0xCCBAE6FD.toInt(), 0xFFFFFFFF.toInt()),
    URANUS_ICE(77, "Cyan Cryostone", 1.6f, true, false, false, ToolType.PICKAXE, 1, "URANUS_ICE", 0xFF22D3EE.toInt(), 0xFF0891B2.toInt(), 0xFFA5F3FC.toInt()),
    METHANE_CRYSTAL(78, "Methane Crystal", 2.7f, true, false, true, ToolType.PICKAXE, 2, "METHANE_CRYSTAL", 0xFF06B6D4.toInt(), 0xFF0E7490.toInt(), 0xFFCFFAFE.toInt()),
    NEPTUNE_SLATE(79, "Neptunian Slate", 2.2f, true, false, false, ToolType.PICKAXE, 1, "NEPTUNE_SLATE", 0xFF1D4ED8.toInt(), 0xFF1E3A8A.toInt(), 0xFF60A5FA.toInt()),
    TRIDENTITE_ORE(80, "Tridentite Ore", 3.4f, true, false, true, ToolType.PICKAXE, 2, "TRIDENTITE_ORE", 0xFF00F5D4.toInt(), 0xFF1E3A8A.toInt(), 0xFF99F6E4.toInt()),
    SCULK(81, "Sculk", 0.8f, true, false, false, ToolType.SHOVEL, 0, "SCULK", 0xFF0A242E.toInt(), 0xFF06161E.toInt(), 0xFF00C2B8.toInt()),
    SCULK_SENSOR(82, "Sculk Sensor", 1.2f, true, false, true, ToolType.SHOVEL, 0, "SCULK_SENSOR", 0xFF082936.toInt(), 0xFF00E5FF.toInt(), 0xFFBDF8FF.toInt()),
    SCULK_SHRIEKER(83, "Sculk Shrieker", 1.8f, true, false, true, ToolType.SHOVEL, 1, "SCULK_SHRIEKER", 0xFF0B2530.toInt(), 0xFFE6DEC8.toInt(), 0xFF00F5D4.toInt()),
    SCULK_CATALYST(84, "Sculk Catalyst", 1.8f, true, false, true, ToolType.SHOVEL, 1, "SCULK_CATALYST", 0xFF0C222B.toInt(), 0xFFE5DFCE.toInt(), 0xFF00D4C8.toInt()),
    SCULK_VEIN(85, "Sculk Vein", 0.4f, true, false, false, ToolType.SHOVEL, 0, "SCULK_VEIN", 0xFF0E323D.toInt(), 0xFF09222B.toInt(), 0xFF00F5D4.toInt()),
    DEEPSLATE_BRICKS(86, "Deepslate Bricks", 3.0f, true, false, false, ToolType.PICKAXE, 1, "DEEPSLATE_BRICKS", 0xFF3E3F47.toInt(), 0xFF282930.toInt(), 0xFF565863.toInt()),
    REINFORCED_DEEPSLATE(87, "Reinforced Deepslate", 8.5f, true, false, false, ToolType.PICKAXE, 3, "REINFORCED_DEEPSLATE", 0xFF2D333B.toInt(), 0xFF1A2229.toInt(), 0xFF4F6670.toInt()),
    SOUL_LANTERN(88, "Soul Lantern", 1.2f, true, true, true, ToolType.PICKAXE, 0, "SOUL_LANTERN", 0xFF2B3440.toInt(), 0xFF00F5D4.toInt(), 0xFFE0FFFF.toInt()),
    SOUL_SAND(89, "Soul Sand", 0.6f, true, false, false, ToolType.SHOVEL, 0, "SOUL_SAND", 0xFF544033.toInt(), 0xFF3B2B22.toInt(), 0xFF6B5344.toInt()),
    SOUL_SOIL(90, "Soul Soil", 0.6f, true, false, false, ToolType.SHOVEL, 0, "SOUL_SOIL", 0xFF4A392E.toInt(), 0xFF34261E.toInt(), 0xFF614C3E.toInt()),
    WITHER_SKELETON_SKULL(91, "Wither Skeleton Skull", 1.0f, true, false, true, ToolType.PICKAXE, 0, "WITHER_SKELETON_SKULL", 0xFF242126.toInt(), 0xFF141115.toInt(), 0xFF6E7681.toInt()),
    END_PORTAL(92, "End Portal", 3.5f, true, true, true, ToolType.PICKAXE, 2, "END_PORTAL", 0xFF7C3AED.toInt(), 0xFF00F5D4.toInt(), 0xFFFFD60A.toInt()),
    VOID_CRYSTAL(93, "Void Crystal", 2.4f, true, true, true, ToolType.PICKAXE, 2, "VOID_CRYSTAL", 0xFF38BDF8.toInt(), 0xFF9D4EDD.toInt(), 0xFFE0F2FE.toInt()),
    LUMINOUS_FLORA(94, "Luminous Flora", 0.5f, true, true, true, ToolType.NONE, 0, "LUMINOUS_FLORA", 0xFF10B981.toInt(), 0xFF34D399.toInt(), 0xFFA7F3D0.toInt()),
    ABYSSAL_SPIRES(95, "Purpur Basalt", 2.8f, true, false, false, ToolType.PICKAXE, 2, "ABYSSAL_SPIRES", 0xFF4C1D95.toInt(), 0xFF2E1065.toInt(), 0xFFC084FC.toInt());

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
    val healBonus: Int = 0,
    val fuelBurnTimeTicks: Int = 0,
    val suitTier: Int = 0,
    val suitMaxHpBonus: Int = 0,
    val magazineSize: Int = 0,
    val ammoItemId: String = "",
    val reloadSeconds: Float = 1.2f,
    val fireRateSeconds: Float = 0.28f,
    val projectileColorArgb: Int = 0xFF00E5FF.toInt(),
    val isThrowable: Boolean = false,
    val throwBounceCount: Int = 0,
    val throwBreaksOnSettle: Boolean = false,
    val throwRotates: Boolean = false,
    val throwRadius: Float = 0f,
    val colorArgb: Int
) {
    val description: String get() = name
    val fuelTicks: Int get() = fuelBurnTimeTicks
    val foodRestore: Int get() = foodRestoresHunger
    val healRestore: Int get() = if (healBonus > 0) healBonus else (foodRestoresHunger / 2)
    val miningPower: Float get() = miningSpeedMultiplier
    val attackDamage: Int get() = attackDamageBonus.toInt().coerceAtLeast(1)
    val usesAmmo: Boolean get() = magazineSize > 0
}

data class CraftingRecipe(
    val id: String,
    val resultItemId: String,
    val resultCount: Int,
    val ingredients: Map<String, Int>,
    val category: ItemCategory = GameCatalog.getItem(resultItemId)?.category ?: ItemCategory.MATERIAL,
    val requiresTable: Boolean = false,
    val gridSize: Int = 3,
    val pattern: List<String> = emptyList(),
    val patternKey: Map<Char, String> = emptyMap(),
    val unlockPlanetUnlockId: String? = null
) {
    val outputId: String get() = resultItemId
    val outputCount: Int get() = resultCount
    val xpReward: Float get() = 0.5f
    val requiresCraftingTable: Boolean get() = requiresTable
    val isShaped: Boolean get() = pattern.isNotEmpty()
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
    val fogDensity: Float = 0.018f,
    val baseBlock: BlockType,
    val fillBlock: BlockType,
    val surfaceBlock: BlockType,
    val hasOxygen: Boolean,
    val gravity: Float,
    val hasDayNight: Boolean,
    val enemyHp: Int,
    val enemyDamage: Int,
    val requiredSuitTier: Int = 1,
    val hazardLabel: String = if (hasOxygen) "Breathable Oxygen Atmosphere" else "Toxic / Vacuum — Suit Required",
    val unlockKeyItemId: String? = null,
    val boss: BossDef,
    val themeAccentArgb: Int
) {
    val order: Int get() = orderIndex + 1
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
        val nonEmptyCount = grid.count { it.isNotBlank() }
        if (nonEmptyCount == 0) return null

        val trimmedGrid = trimGrid(grid, gridSize)
        for (recipe in GameCatalog.recipes) {
            if (recipe.gridSize > gridSize) continue
            if (recipe.pattern.isNotEmpty()) {
                val trimmedPattern = trimPattern(recipe.pattern, recipe.patternKey)
                if (trimmedGrid == trimmedPattern) return recipe
            }
        }

        val counts = LinkedHashMap<String, Int>()
        for (id in grid) {
            if (id.isNotBlank()) counts[id] = (counts[id] ?: 0) + 1
        }
        return GameCatalog.recipes.firstOrNull { recipe ->
            recipe.gridSize <= gridSize && recipe.pattern.isEmpty() && recipe.ingredients == counts
        }
    }

    private fun trimGrid(grid: List<String>, size: Int): List<List<String>> {
        var minR = size; var maxR = -1; var minC = size; var maxC = -1
        for (r in 0 until size) {
            for (c in 0 until size) {
                val v = grid.getOrElse(r * size + c) { "" }
                if (v.isNotBlank()) {
                    if (r < minR) minR = r; if (r > maxR) maxR = r
                    if (c < minC) minC = c; if (c > maxC) maxC = c
                }
            }
        }
        if (maxR < minR) return emptyList()
        return (minR..maxR).map { r -> (minC..maxC).map { c -> grid.getOrElse(r * size + c) { "" } } }
    }

    private fun trimPattern(pattern: List<String>, key: Map<Char, String>): List<List<String>> {
        val h = pattern.size
        val w = pattern.maxOfOrNull { it.length } ?: 0
        var minR = h; var maxR = -1; var minC = w; var maxC = -1
        for (r in 0 until h) {
            for (c in 0 until w) {
                val ch = pattern[r].getOrElse(c) { ' ' }
                if (ch != ' ' && key.containsKey(ch)) {
                    if (r < minR) minR = r; if (r > maxR) maxR = r
                    if (c < minC) minC = c; if (c > maxC) maxC = c
                }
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
}

object GameCatalog {
    val items: List<GameItem> = listOf(
        // Blocks
        GameItem("DIRT", "Dirt", ItemCategory.BLOCK, 64, BlockType.DIRT, colorArgb = 0xFF866043.toInt()),
        GameItem("STONE", "Stone", ItemCategory.BLOCK, 64, BlockType.STONE, colorArgb = 0xFF7D7D7D.toInt()),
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
        GameItem("BIRCH_LEAVES", "Birch Leaves", ItemCategory.BLOCK, 64, BlockType.BIRCH_LEAVES, colorArgb = 0xFF5D8E40.toInt()),
        GameItem("SPRUCE_LEAVES", "Spruce Leaves", ItemCategory.BLOCK, 64, BlockType.SPRUCE_LEAVES, colorArgb = 0xFF2E5434.toInt()),
        GameItem("CRAFTING_TABLE", "Crafting Table", ItemCategory.BLOCK, 64, BlockType.CRAFTING_TABLE, fuelBurnTimeTicks = 300, colorArgb = 0xFF9F7143.toInt()),
        GameItem("FURNACE", "Furnace", ItemCategory.BLOCK, 64, BlockType.FURNACE, colorArgb = 0xFF7E7E7E.toInt()),
        GameItem("STORAGE_CHEST", "Chest", ItemCategory.BLOCK, 64, BlockType.STORAGE_CHEST, fuelBurnTimeTicks = 300, colorArgb = 0xFF9E7037.toInt()),
        GameItem("UPGRADE_FORGE", "Upgrade Forge", ItemCategory.BLOCK, 64, BlockType.UPGRADE_FORGE, colorArgb = 0xFF3B2E58.toInt()),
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
        GameItem("TROPHY_BLOCK", "Ender Trophy", ItemCategory.BLOCK, 64, BlockType.TROPHY_BLOCK, colorArgb = 0xFF9D4EDD.toInt()),
        GameItem("REDSTONE_LAMP", "Redstone Lamp", ItemCategory.BLOCK, 64, BlockType.REDSTONE_LAMP, colorArgb = 0xFFFFAA00.toInt()),
        GameItem("REDSTONE_TORCH", "Redstone Torch", ItemCategory.BLOCK, 64, BlockType.REDSTONE_TORCH, colorArgb = 0xFFFF3333.toInt()),
        GameItem("LEVER_OFF", "Lever", ItemCategory.BLOCK, 64, BlockType.LEVER_OFF, colorArgb = 0xFF707070.toInt()),
        GameItem("PISTON", "Piston", ItemCategory.BLOCK, 64, BlockType.PISTON, colorArgb = 0xFF8F8F8F.toInt()),
        GameItem("STICKY_PISTON", "Sticky Piston", ItemCategory.BLOCK, 64, BlockType.STICKY_PISTON, colorArgb = 0xFF388E3C.toInt()),
        GameItem("DISPENSER", "Dispenser", ItemCategory.BLOCK, 64, BlockType.DISPENSER, colorArgb = 0xFF5E5E5E.toInt()),
        GameItem("MERCURY_BASALT", "Mercury Basalt", ItemCategory.BLOCK, 64, BlockType.MERCURY_BASALT, colorArgb = 0xFF5C5258.toInt()),
        GameItem("SUNFIRE_QUARTZ", "Sunfire Quartz", ItemCategory.BLOCK, 64, BlockType.SUNFIRE_QUARTZ, colorArgb = 0xFFFF9E00.toInt()),
        GameItem("VENUS_BASALT", "Venusian Basalt", ItemCategory.BLOCK, 64, BlockType.VENUS_BASALT, colorArgb = 0xFF9A6628.toInt()),
        GameItem("SULFUR_ORE", "Sulfur Ore", ItemCategory.BLOCK, 64, BlockType.SULFUR_ORE, colorArgb = 0xFFFACC15.toInt()),
        GameItem("ACID_CLOUDSTONE", "Sulfur Crust", ItemCategory.BLOCK, 64, BlockType.ACID_CLOUDSTONE, colorArgb = 0xFFEAB308.toInt()),
        GameItem("JUPITER_STORMSTONE", "Stormband Stone", ItemCategory.BLOCK, 64, BlockType.JUPITER_STORMSTONE, colorArgb = 0xFFD97706.toInt()),
        GameItem("METALLIC_HYDROGEN", "Metallic Hydrogen", ItemCategory.BLOCK, 64, BlockType.METALLIC_HYDROGEN, colorArgb = 0xFF38BDF8.toInt()),
        GameItem("SATURN_GOLDSTONE", "Saturnian Goldstone", ItemCategory.BLOCK, 64, BlockType.SATURN_GOLDSTONE, colorArgb = 0xFFD4A359.toInt()),
        GameItem("RING_ICE", "Ring Crystal Ice", ItemCategory.BLOCK, 64, BlockType.RING_ICE, colorArgb = 0xFFE0F2FE.toInt()),
        GameItem("URANUS_ICE", "Cyan Cryostone", ItemCategory.BLOCK, 64, BlockType.URANUS_ICE, colorArgb = 0xFF22D3EE.toInt()),
        GameItem("METHANE_CRYSTAL", "Methane Crystal", ItemCategory.BLOCK, 64, BlockType.METHANE_CRYSTAL, colorArgb = 0xFF06B6D4.toInt()),
        GameItem("NEPTUNE_SLATE", "Neptunian Slate", ItemCategory.BLOCK, 64, BlockType.NEPTUNE_SLATE, colorArgb = 0xFF1D4ED8.toInt()),
        GameItem("TRIDENTITE_ORE", "Tridentite Ore", ItemCategory.BLOCK, 64, BlockType.TRIDENTITE_ORE, colorArgb = 0xFF00F5D4.toInt()),
        GameItem("SCULK", "Sculk", ItemCategory.BLOCK, 64, BlockType.SCULK, colorArgb = 0xFF0A242E.toInt()),
        GameItem("SCULK_SENSOR", "Sculk Sensor", ItemCategory.BLOCK, 64, BlockType.SCULK_SENSOR, colorArgb = 0xFF00E5FF.toInt()),
        GameItem("SCULK_SHRIEKER", "Sculk Shrieker", ItemCategory.BLOCK, 64, BlockType.SCULK_SHRIEKER, colorArgb = 0xFF00F5D4.toInt()),
        GameItem("SCULK_CATALYST", "Sculk Catalyst", ItemCategory.BLOCK, 64, BlockType.SCULK_CATALYST, colorArgb = 0xFFE5DFCE.toInt()),
        GameItem("SCULK_VEIN", "Sculk Vein", ItemCategory.BLOCK, 64, BlockType.SCULK_VEIN, colorArgb = 0xFF0E323D.toInt()),
        GameItem("DEEPSLATE_BRICKS", "Deepslate Bricks", ItemCategory.BLOCK, 64, BlockType.DEEPSLATE_BRICKS, colorArgb = 0xFF3E3F47.toInt()),
        GameItem("REINFORCED_DEEPSLATE", "Reinforced Deepslate", ItemCategory.BLOCK, 64, BlockType.REINFORCED_DEEPSLATE, colorArgb = 0xFF2D333B.toInt()),
        GameItem("SOUL_LANTERN", "Soul Lantern", ItemCategory.BLOCK, 64, BlockType.SOUL_LANTERN, colorArgb = 0xFF00F5D4.toInt()),
        GameItem("SOUL_SAND", "Soul Sand", ItemCategory.BLOCK, 64, BlockType.SOUL_SAND, colorArgb = 0xFF544033.toInt()),
        GameItem("SOUL_SOIL", "Soul Soil", ItemCategory.BLOCK, 64, BlockType.SOUL_SOIL, colorArgb = 0xFF4A392E.toInt()),
        GameItem("WITHER_SKELETON_SKULL", "Wither Skeleton Skull", ItemCategory.BLOCK, 64, BlockType.WITHER_SKELETON_SKULL, colorArgb = 0xFF242126.toInt()),
        GameItem("END_PORTAL", "End Portal", ItemCategory.SPECIAL, 8, BlockType.END_PORTAL, colorArgb = 0xFF7C3AED.toInt()),
        GameItem("VOID_CRYSTAL", "Void Crystal", ItemCategory.BLOCK, 64, BlockType.VOID_CRYSTAL, colorArgb = 0xFF38BDF8.toInt()),
        GameItem("LUMINOUS_FLORA", "Luminous Flora", ItemCategory.BLOCK, 64, BlockType.LUMINOUS_FLORA, colorArgb = 0xFF10B981.toInt()),
        GameItem("ABYSSAL_SPIRES", "Purpur Basalt", ItemCategory.BLOCK, 64, BlockType.ABYSSAL_SPIRES, colorArgb = 0xFF4C1D95.toInt()),

        // Materials & Drops
        GameItem("STICK", "Stick", ItemCategory.MATERIAL, 64, fuelBurnTimeTicks = 100, colorArgb = 0xFF7D5832.toInt()),
        GameItem("COAL", "Coal", ItemCategory.MATERIAL, 64, fuelBurnTimeTicks = 1600, colorArgb = 0xFF2B2B2B.toInt()),
        GameItem("COPPER_ORE", "Copper Ore", ItemCategory.MATERIAL, 64, BlockType.COPPER_ORE, colorArgb = 0xFFDA7148.toInt()),
        GameItem("COPPER_INGOT", "Copper Ingot", ItemCategory.MATERIAL, 64, colorArgb = 0xFFDA7148.toInt()),
        GameItem("RAW_IRON", "Raw Iron", ItemCategory.MATERIAL, 64, colorArgb = 0xFFD8AF93.toInt()),
        GameItem("IRON_INGOT", "Iron Ingot", ItemCategory.MATERIAL, 64, colorArgb = 0xFFE2E8F0.toInt()),
        GameItem("RAW_GOLD", "Raw Gold", ItemCategory.MATERIAL, 64, colorArgb = 0xFFFCEE4B.toInt()),
        GameItem("GOLD_INGOT", "Gold Ingot", ItemCategory.MATERIAL, 64, colorArgb = 0xFFFFB703.toInt()),
        GameItem("REDSTONE", "Redstone Dust", ItemCategory.MATERIAL, 64, BlockType.REDSTONE_WIRE, colorArgb = 0xFFE61919.toInt()),
        GameItem("LAPIS", "Lapis Lazuli", ItemCategory.MATERIAL, 64, colorArgb = 0xFF1D47B8.toInt()),
        GameItem("DIAMOND", "Diamond", ItemCategory.MATERIAL, 64, colorArgb = 0xFF3DE8E0.toInt()),
        GameItem("EMERALD", "Emerald", ItemCategory.MATERIAL, 64, colorArgb = 0xFF17DD62.toInt()),
        GameItem("LEATHER", "Leather", ItemCategory.MATERIAL, 64, colorArgb = 0xFFA45A2A.toInt()),
        GameItem("STRING", "String", ItemCategory.MATERIAL, 64, colorArgb = 0xFFF1F5F9.toInt()),
        GameItem("GUNPOWDER", "Gunpowder", ItemCategory.MATERIAL, 64, colorArgb = 0xFF5A5A5A.toInt()),
        GameItem("BLAZE_ROD", "Blaze Rod", ItemCategory.MATERIAL, 64, fuelBurnTimeTicks = 2400, colorArgb = 0xFFFFAE00.toInt()),
        GameItem("BLAZE_POWDER", "Blaze Powder", ItemCategory.MATERIAL, 64, colorArgb = 0xFFFFCC33.toInt()),
        GameItem("ENDER_PEARL", "Ender Pearl", ItemCategory.MATERIAL, 16, colorArgb = 0xFF0F766E.toInt()),

        // Pickaxes
        GameItem("tool_wood_pick", "Wooden Pickaxe", ItemCategory.TOOL, 1, toolType = ToolType.PICKAXE, toolTier = 1, attackDamageBonus = 2f, miningSpeedMultiplier = 1.5f, fuelBurnTimeTicks = 200, colorArgb = 0xFFA2824E.toInt()),
        GameItem("tool_stone_pick", "Stone Pickaxe", ItemCategory.TOOL, 1, toolType = ToolType.PICKAXE, toolTier = 2, attackDamageBonus = 3f, miningSpeedMultiplier = 2.5f, colorArgb = 0xFF767676.toInt()),
        GameItem("tool_iron_pick", "Iron Pickaxe", ItemCategory.TOOL, 1, toolType = ToolType.PICKAXE, toolTier = 3, attackDamageBonus = 4f, miningSpeedMultiplier = 4.0f, colorArgb = 0xFFE2E8F0.toInt()),
        GameItem("tool_diamond_pick", "Diamond Pickaxe", ItemCategory.TOOL, 1, toolType = ToolType.PICKAXE, toolTier = 4, attackDamageBonus = 5f, miningSpeedMultiplier = 7.0f, colorArgb = 0xFF3DE8E0.toInt()),
        GameItem("tool_titanium_pick", "Titanium Pickaxe", ItemCategory.TOOL, 1, toolType = ToolType.PICKAXE, toolTier = 4, attackDamageBonus = 6f, miningSpeedMultiplier = 9.0f, colorArgb = 0xFF38BDF8.toInt()),
        GameItem("tool_solar_pick", "Solar Pickaxe", ItemCategory.TOOL, 1, toolType = ToolType.PICKAXE, toolTier = 5, attackDamageBonus = 7f, miningSpeedMultiplier = 11.5f, colorArgb = 0xFFFFB703.toInt()),
        GameItem("tool_netherite_pick", "Starforged Pickaxe", ItemCategory.TOOL, 1, toolType = ToolType.PICKAXE, toolTier = 5, attackDamageBonus = 8f, miningSpeedMultiplier = 12.0f, colorArgb = 0xFF9D4EDD.toInt()),

        // Axes & Shovels
        GameItem("tool_wood_axe", "Wooden Axe", ItemCategory.TOOL, 1, toolType = ToolType.AXE, toolTier = 1, attackDamageBonus = 3f, miningSpeedMultiplier = 1.6f, fuelBurnTimeTicks = 200, colorArgb = 0xFFA2824E.toInt()),
        GameItem("tool_stone_axe", "Stone Axe", ItemCategory.TOOL, 1, toolType = ToolType.AXE, toolTier = 2, attackDamageBonus = 4f, miningSpeedMultiplier = 2.6f, colorArgb = 0xFF767676.toInt()),
        GameItem("tool_iron_axe", "Iron Axe", ItemCategory.TOOL, 1, toolType = ToolType.AXE, toolTier = 3, attackDamageBonus = 5f, miningSpeedMultiplier = 4.2f, colorArgb = 0xFFE2E8F0.toInt()),
        GameItem("tool_diamond_axe", "Diamond Axe", ItemCategory.TOOL, 1, toolType = ToolType.AXE, toolTier = 4, attackDamageBonus = 6f, miningSpeedMultiplier = 7.0f, colorArgb = 0xFF3DE8E0.toInt()),

        GameItem("tool_wood_shovel", "Wooden Shovel", ItemCategory.TOOL, 1, toolType = ToolType.SHOVEL, toolTier = 1, attackDamageBonus = 1f, miningSpeedMultiplier = 1.6f, fuelBurnTimeTicks = 200, colorArgb = 0xFFA2824E.toInt()),
        GameItem("tool_stone_shovel", "Stone Shovel", ItemCategory.TOOL, 1, toolType = ToolType.SHOVEL, toolTier = 2, attackDamageBonus = 2f, miningSpeedMultiplier = 2.6f, colorArgb = 0xFF767676.toInt()),
        GameItem("tool_iron_shovel", "Iron Shovel", ItemCategory.TOOL, 1, toolType = ToolType.SHOVEL, toolTier = 3, attackDamageBonus = 3f, miningSpeedMultiplier = 4.2f, colorArgb = 0xFFE2E8F0.toInt()),
        GameItem("tool_diamond_shovel", "Diamond Shovel", ItemCategory.TOOL, 1, toolType = ToolType.SHOVEL, toolTier = 4, attackDamageBonus = 4f, miningSpeedMultiplier = 7.0f, colorArgb = 0xFF3DE8E0.toInt()),

        // Weapons
        GameItem("weapon_wood_sword", "Wooden Sword", ItemCategory.WEAPON, 1, toolType = ToolType.SWORD, toolTier = 1, attackDamageBonus = 4f, fuelBurnTimeTicks = 200, colorArgb = 0xFFA2824E.toInt()),
        GameItem("weapon_stone_sword", "Stone Sword", ItemCategory.WEAPON, 1, toolType = ToolType.SWORD, toolTier = 2, attackDamageBonus = 5f, colorArgb = 0xFF767676.toInt()),
        GameItem("weapon_iron_sword", "Iron Sword", ItemCategory.WEAPON, 1, toolType = ToolType.SWORD, toolTier = 3, attackDamageBonus = 6f, colorArgb = 0xFFE2E8F0.toInt()),
        GameItem("weapon_diamond_sword", "Diamond Sword", ItemCategory.WEAPON, 1, toolType = ToolType.SWORD, toolTier = 4, attackDamageBonus = 7f, colorArgb = 0xFF3DE8E0.toInt()),
        GameItem("weapon_titanium_sword", "Titanium Blade", ItemCategory.WEAPON, 1, toolType = ToolType.SWORD, toolTier = 4, attackDamageBonus = 9f, colorArgb = 0xFF38BDF8.toInt()),
        GameItem("weapon_solar_sword", "Solar Greatsword", ItemCategory.WEAPON, 1, toolType = ToolType.SWORD, toolTier = 5, attackDamageBonus = 12f, colorArgb = 0xFFFFB703.toInt()),
        GameItem("weapon_netherite_sword", "Starforged Broadsword", ItemCategory.WEAPON, 1, toolType = ToolType.SWORD, toolTier = 5, attackDamageBonus = 13f, colorArgb = 0xFF9D4EDD.toInt()),

        // GTA-Style Arcade Melee & Energy Blaster Weapons
        GameItem("weapon_foam_mallet", "Toon Boom Mallet", ItemCategory.WEAPON, 1, toolType = ToolType.BATON, toolTier = 2, attackDamageBonus = 9f, fireRateSeconds = 0.42f, colorArgb = 0xFFEF4444.toInt()),
        GameItem("weapon_shock_baton", "Pulse Stun Baton", ItemCategory.WEAPON, 1, toolType = ToolType.BATON, toolTier = 3, attackDamageBonus = 8f, fireRateSeconds = 0.30f, projectileColorArgb = 0xFF38BDF8.toInt(), colorArgb = 0xFF38BDF8.toInt()),
        GameItem("weapon_plasma_blaster", "Zapper MK-II Blaster", ItemCategory.WEAPON, 1, toolType = ToolType.BLASTER, toolTier = 2, attackDamageBonus = 11f, magazineSize = 8, ammoItemId = "PLASMA_CELL", reloadSeconds = 1.0f, fireRateSeconds = 0.24f, projectileColorArgb = 0xFF00F5D4.toInt(), colorArgb = 0xFF00E5FF.toInt()),
        GameItem("weapon_nova_cannon", "Comet Scatter Carbine", ItemCategory.WEAPON, 1, toolType = ToolType.BLASTER, toolTier = 3, attackDamageBonus = 10f, magazineSize = 6, ammoItemId = "ION_CELL", reloadSeconds = 1.3f, fireRateSeconds = 0.36f, projectileColorArgb = 0xFFFF6D00.toInt(), colorArgb = 0xFFFF7A18.toInt()),
        GameItem("weapon_gravity_launcher", "Zero-G Pulse Launcher", ItemCategory.WEAPON, 1, toolType = ToolType.BLASTER, toolTier = 4, attackDamageBonus = 16f, magazineSize = 3, ammoItemId = "STAR_CHARGE", reloadSeconds = 1.5f, fireRateSeconds = 0.52f, projectileColorArgb = 0xFFC084FC.toInt(), colorArgb = 0xFFA855F7.toInt()),

        // Throwable Items (Curved Arc, Bounce, Spin, Cartoon Shatter/Reactions)
        GameItem("throw_fizz_bottle", "Cosmic Soda Bottle", ItemCategory.THROWABLE, 16, toolType = ToolType.THROWABLE, attackDamageBonus = 6f, isThrowable = true, throwBounceCount = 2, throwBreaksOnSettle = true, throwRotates = true, throwRadius = 4.5f, colorArgb = 0xFFFF9F1C.toInt()),
        GameItem("throw_potion_bottle", "Fizz-Pop Flask", ItemCategory.THROWABLE, 16, toolType = ToolType.THROWABLE, attackDamageBonus = 7f, isThrowable = true, throwBounceCount = 2, throwBreaksOnSettle = true, throwRotates = true, throwRadius = 5.5f, colorArgb = 0xFF10B981.toInt()),
        GameItem("throw_smooth_stone", "Skipper Stone", ItemCategory.THROWABLE, 32, toolType = ToolType.THROWABLE, attackDamageBonus = 8f, isThrowable = true, throwBounceCount = 2, throwBreaksOnSettle = false, throwRotates = false, throwRadius = 3.5f, colorArgb = 0xFF94A3B8.toInt()),
        GameItem("throw_plasma_orb", "Arcade Shock Orb", ItemCategory.THROWABLE, 16, toolType = ToolType.THROWABLE, attackDamageBonus = 11f, isThrowable = true, throwBounceCount = 3, throwBreaksOnSettle = true, throwRotates = true, throwRadius = 6.0f, colorArgb = 0xFF38BDF8.toInt()),

        // Armor
        GameItem("armor_leather_helmet", "Leather Cap", ItemCategory.ARMOR, 1, armorDefense = 1, armorSlot = ArmorSlot.HELMET, colorArgb = 0xFFA45A2A.toInt()),
        GameItem("armor_leather_chest", "Leather Tunic", ItemCategory.ARMOR, 1, armorDefense = 3, armorSlot = ArmorSlot.CHESTPLATE, colorArgb = 0xFFA45A2A.toInt()),
        GameItem("armor_leather_legs", "Leather Pants", ItemCategory.ARMOR, 1, armorDefense = 2, armorSlot = ArmorSlot.LEGGINGS, colorArgb = 0xFFA45A2A.toInt()),
        GameItem("armor_leather_boots", "Leather Boots", ItemCategory.ARMOR, 1, armorDefense = 1, armorSlot = ArmorSlot.BOOTS, colorArgb = 0xFFA45A2A.toInt()),

        GameItem("armor_iron_helmet", "Iron Helmet", ItemCategory.ARMOR, 1, armorDefense = 2, armorSlot = ArmorSlot.HELMET, colorArgb = 0xFFE2E8F0.toInt()),
        GameItem("armor_iron_chest", "Iron Chestplate", ItemCategory.ARMOR, 1, armorDefense = 6, armorSlot = ArmorSlot.CHESTPLATE, colorArgb = 0xFFE2E8F0.toInt()),
        GameItem("armor_iron_legs", "Iron Leggings", ItemCategory.ARMOR, 1, armorDefense = 5, armorSlot = ArmorSlot.LEGGINGS, colorArgb = 0xFFE2E8F0.toInt()),
        GameItem("armor_iron_boots", "Iron Boots", ItemCategory.ARMOR, 1, armorDefense = 2, armorSlot = ArmorSlot.BOOTS, colorArgb = 0xFFE2E8F0.toInt()),

        GameItem("armor_diamond_helmet", "Diamond Helmet", ItemCategory.ARMOR, 1, armorDefense = 3, armorSlot = ArmorSlot.HELMET, colorArgb = 0xFF3DE8E0.toInt()),
        GameItem("armor_diamond_chest", "Diamond Chestplate", ItemCategory.ARMOR, 1, armorDefense = 8, armorSlot = ArmorSlot.CHESTPLATE, colorArgb = 0xFF3DE8E0.toInt()),
        GameItem("armor_diamond_legs", "Diamond Leggings", ItemCategory.ARMOR, 1, armorDefense = 6, armorSlot = ArmorSlot.LEGGINGS, colorArgb = 0xFF3DE8E0.toInt()),
        GameItem("armor_diamond_boots", "Diamond Boots", ItemCategory.ARMOR, 1, armorDefense = 3, armorSlot = ArmorSlot.BOOTS, colorArgb = 0xFF3DE8E0.toInt()),

        GameItem("armor_titanium_helmet", "Titanium Helmet", ItemCategory.ARMOR, 1, armorDefense = 4, armorSlot = ArmorSlot.HELMET, colorArgb = 0xFF38BDF8.toInt()),
        GameItem("armor_titanium_chest", "Titanium Chestplate", ItemCategory.ARMOR, 1, armorDefense = 9, armorSlot = ArmorSlot.CHESTPLATE, colorArgb = 0xFF38BDF8.toInt()),
        GameItem("armor_titanium_legs", "Titanium Leggings", ItemCategory.ARMOR, 1, armorDefense = 7, armorSlot = ArmorSlot.LEGGINGS, colorArgb = 0xFF38BDF8.toInt()),
        GameItem("armor_titanium_boots", "Titanium Boots", ItemCategory.ARMOR, 1, armorDefense = 4, armorSlot = ArmorSlot.BOOTS, colorArgb = 0xFF38BDF8.toInt()),

        GameItem("armor_solar_helmet", "Solar Crown", ItemCategory.ARMOR, 1, armorDefense = 5, armorSlot = ArmorSlot.HELMET, colorArgb = 0xFFFFB703.toInt()),
        GameItem("armor_solar_chest", "Solar Aegis", ItemCategory.ARMOR, 1, armorDefense = 10, armorSlot = ArmorSlot.CHESTPLATE, colorArgb = 0xFFFFB703.toInt()),
        GameItem("armor_solar_legs", "Solar Greaves", ItemCategory.ARMOR, 1, armorDefense = 8, armorSlot = ArmorSlot.LEGGINGS, colorArgb = 0xFFFFB703.toInt()),
        GameItem("armor_solar_boots", "Solar Boots", ItemCategory.ARMOR, 1, armorDefense = 5, armorSlot = ArmorSlot.BOOTS, colorArgb = 0xFFFFB703.toInt()),

        // Space Suits
        GameItem("suit_basic", "Basic Commander Suit", ItemCategory.SUIT, 1, armorDefense = 0, suitTier = 0, suitMaxHpBonus = 0, colorArgb = 0xFF4A5568.toInt()),
        GameItem("suit_advanced", "Advanced Exosuit", ItemCategory.SUIT, 1, armorDefense = 4, suitTier = 2, suitMaxHpBonus = 4, colorArgb = 0xFF00E5FF.toInt()),
        GameItem("suit_netherite", "Starforged Void Suit", ItemCategory.SUIT, 1, armorDefense = 8, suitTier = 3, suitMaxHpBonus = 10, colorArgb = 0xFF9D4EDD.toInt()),
        GameItem("suit_overlord", "Cosmic Overlord Suit", ItemCategory.SUIT, 1, armorDefense = 12, suitTier = 4, suitMaxHpBonus = 10, colorArgb = 0xFFFFB703.toInt()),

        // Food, Special Items & Blaster Ammo
        GameItem("APPLE", "Apple", ItemCategory.FOOD, 64, foodRestoresHunger = 4, healBonus = 2, colorArgb = 0xFFE63946.toInt()),
        GameItem("COOKED_BEEF", "Steak", ItemCategory.FOOD, 64, foodRestoresHunger = 8, healBonus = 4, colorArgb = 0xFF8D5524.toInt()),
        GameItem("GOLDEN_APPLE", "Golden Apple", ItemCategory.FOOD, 64, foodRestoresHunger = 10, healBonus = 12, colorArgb = 0xFFFFD700.toInt()),
        GameItem("PLASMA_CELL", "Plasma Power Cell", ItemCategory.SPECIAL, 64, colorArgb = 0xFF00F5D4.toInt()),
        GameItem("ION_CELL", "Ion Scatter Cell", ItemCategory.SPECIAL, 64, colorArgb = 0xFFFF7A18.toInt()),
        GameItem("STAR_CHARGE", "Zero-G Star Charge", ItemCategory.SPECIAL, 32, colorArgb = 0xFFC084FC.toInt()),
        GameItem("MED_SPRAY", "Insta-Heal Spray", ItemCategory.SPECIAL, 8, foodRestoresHunger = 4, healBonus = 10, colorArgb = 0xFF34D399.toInt()),
        GameItem("EYE_OF_ENDER", "Eye of Ender", ItemCategory.SPECIAL, 64, colorArgb = 0xFF10B981.toInt()),
        GameItem("ENERGY_CORE", "Energy Core", ItemCategory.SPECIAL, 64, colorArgb = 0xFF00E5FF.toInt()),
        GameItem("FLINT_STEEL", "Flint & Steel", ItemCategory.SPECIAL, 1, colorArgb = 0xFFFF9100.toInt()),
        GameItem("NETHER_STAR", "Nether Star", ItemCategory.SPECIAL, 64, colorArgb = 0xFFE0FFFF.toInt())
    )

    fun getItem(id: String): GameItem? = items.firstOrNull { it.id == id }

    val recipes: List<CraftingRecipe> = listOf(
        CraftingRecipe("recipe_wood_planks", "OAK_PLANKS", 4, mapOf("OAK_LOG" to 1), ItemCategory.BLOCK, false, 2, listOf("O"), mapOf('O' to "OAK_LOG")),
        CraftingRecipe("recipe_birch_planks", "OAK_PLANKS", 4, mapOf("BIRCH_LOG" to 1), ItemCategory.BLOCK, false, 2, listOf("B"), mapOf('B' to "BIRCH_LOG")),
        CraftingRecipe("recipe_spruce_planks", "OAK_PLANKS", 4, mapOf("SPRUCE_LOG" to 1), ItemCategory.BLOCK, false, 2, listOf("S"), mapOf('S' to "SPRUCE_LOG")),
        CraftingRecipe("recipe_sticks", "STICK", 4, mapOf("OAK_PLANKS" to 2), ItemCategory.MATERIAL, false, 2, listOf("P", "P"), mapOf('P' to "OAK_PLANKS")),
        CraftingRecipe("recipe_crafting_table", "CRAFTING_TABLE", 1, mapOf("OAK_PLANKS" to 4), ItemCategory.BLOCK, false, 2, listOf("PP", "PP"), mapOf('P' to "OAK_PLANKS")),
        CraftingRecipe("recipe_torch", "TORCH", 4, mapOf("COAL" to 1, "STICK" to 1), ItemCategory.BLOCK, false, 2, listOf("C", "S"), mapOf('C' to "COAL", 'S' to "STICK")),
        CraftingRecipe("recipe_furnace", "FURNACE", 1, mapOf("COBBLESTONE" to 8), ItemCategory.BLOCK, true, 3, listOf("CCC", "C C", "CCC"), mapOf('C' to "COBBLESTONE")),
        CraftingRecipe("recipe_chest", "STORAGE_CHEST", 1, mapOf("OAK_PLANKS" to 8), ItemCategory.BLOCK, true, 3, listOf("PPP", "P P", "PPP"), mapOf('P' to "OAK_PLANKS")),
        CraftingRecipe("recipe_upgrade_forge", "UPGRADE_FORGE", 1, mapOf("IRON_INGOT" to 4, "REDSTONE" to 2, "OBSIDIAN" to 3), ItemCategory.BLOCK, true, 3, listOf("IRI", "ORO", "OOO"), mapOf('I' to "IRON_INGOT", 'R' to "REDSTONE", 'O' to "OBSIDIAN")),
        CraftingRecipe("recipe_iron_block", "STEEL_PLATING", 1, mapOf("IRON_INGOT" to 9), ItemCategory.BLOCK, true, 3, listOf("III", "III", "III"), mapOf('I' to "IRON_INGOT")),
        CraftingRecipe("recipe_tnt", "TNT", 1, mapOf("GUNPOWDER" to 5, "SAND" to 4), ItemCategory.BLOCK, true, 3, listOf("GSG", "SGS", "GSG"), mapOf('G' to "GUNPOWDER", 'S' to "SAND")),
        CraftingRecipe("recipe_helium_glow", "GLOWSTONE", 2, mapOf("HELIUM_CRYSTAL" to 2, "REDSTONE" to 1), ItemCategory.BLOCK, false, 2, listOf("HR", "H "), mapOf('H' to "HELIUM_CRYSTAL", 'R' to "REDSTONE")),
        CraftingRecipe("recipe_solar_apple", "GOLDEN_APPLE", 1, mapOf("APPLE" to 1, "SOLAR_CORE" to 1), ItemCategory.FOOD, false, 2, listOf("AS"), mapOf('A' to "APPLE", 'S' to "SOLAR_CORE")),

        // Redstone components
        CraftingRecipe("recipe_redstone_torch", "REDSTONE_TORCH", 1, mapOf("REDSTONE" to 1, "STICK" to 1), ItemCategory.BLOCK, false, 2, listOf("R", "S"), mapOf('R' to "REDSTONE", 'S' to "STICK")),
        CraftingRecipe("recipe_lever", "LEVER_OFF", 1, mapOf("STICK" to 1, "COBBLESTONE" to 1), ItemCategory.BLOCK, false, 2, listOf("S", "C"), mapOf('S' to "STICK", 'C' to "COBBLESTONE")),
        CraftingRecipe("recipe_redstone_lamp", "REDSTONE_LAMP", 1, mapOf("REDSTONE" to 4, "GLOWSTONE" to 1), ItemCategory.BLOCK, true, 3, listOf(" R ", "RGR", " R "), mapOf('R' to "REDSTONE", 'G' to "GLOWSTONE")),
        CraftingRecipe("recipe_piston", "PISTON", 1, mapOf("OAK_PLANKS" to 3, "COBBLESTONE" to 4, "IRON_INGOT" to 1, "REDSTONE" to 1), ItemCategory.BLOCK, true, 3, listOf("PPP", "CIC", "CRC"), mapOf('P' to "OAK_PLANKS", 'C' to "COBBLESTONE", 'I' to "IRON_INGOT", 'R' to "REDSTONE")),
        CraftingRecipe("recipe_sticky_piston", "STICKY_PISTON", 1, mapOf("PISTON" to 1, "BLAZE_POWDER" to 1), ItemCategory.BLOCK, false, 2, listOf("B", "P"), mapOf('B' to "BLAZE_POWDER", 'P' to "PISTON")),
        CraftingRecipe("recipe_dispenser", "DISPENSER", 1, mapOf("COBBLESTONE" to 7, "STRING" to 1, "REDSTONE" to 1), ItemCategory.BLOCK, true, 3, listOf("CCC", "CSC", "CRC"), mapOf('C' to "COBBLESTONE", 'S' to "STRING", 'R' to "REDSTONE")),

        // Pickaxes
        CraftingRecipe("recipe_wood_pick", "tool_wood_pick", 1, mapOf("OAK_PLANKS" to 3, "STICK" to 2), ItemCategory.TOOL, true, 3, listOf("PPP", " S ", " S "), mapOf('P' to "OAK_PLANKS", 'S' to "STICK")),
        CraftingRecipe("recipe_stone_pick", "tool_stone_pick", 1, mapOf("COBBLESTONE" to 3, "STICK" to 2), ItemCategory.TOOL, true, 3, listOf("CCC", " S ", " S "), mapOf('C' to "COBBLESTONE", 'S' to "STICK")),
        CraftingRecipe("recipe_iron_pick", "tool_iron_pick", 1, mapOf("IRON_INGOT" to 3, "STICK" to 2), ItemCategory.TOOL, true, 3, listOf("III", " S ", " S "), mapOf('I' to "IRON_INGOT", 'S' to "STICK")),
        CraftingRecipe("recipe_diamond_pick", "tool_diamond_pick", 1, mapOf("DIAMOND" to 3, "STICK" to 2), ItemCategory.TOOL, true, 3, listOf("DDD", " S ", " S "), mapOf('D' to "DIAMOND", 'S' to "STICK")),
        CraftingRecipe("recipe_titanium_pick", "tool_titanium_pick", 1, mapOf("TITANIUM_ORE" to 3, "STICK" to 2), ItemCategory.TOOL, true, 3, listOf("TTT", " S ", " S "), mapOf('T' to "TITANIUM_ORE", 'S' to "STICK")),
        CraftingRecipe("recipe_solar_pick", "tool_solar_pick", 1, mapOf("SOLAR_CORE" to 3, "STICK" to 2), ItemCategory.TOOL, true, 3, listOf("OOO", " S ", " S "), mapOf('O' to "SOLAR_CORE", 'S' to "STICK")),

        // Axes
        CraftingRecipe("recipe_wood_axe", "tool_wood_axe", 1, mapOf("OAK_PLANKS" to 3, "STICK" to 2), ItemCategory.TOOL, true, 3, listOf("PP ", "PS ", " S "), mapOf('P' to "OAK_PLANKS", 'S' to "STICK")),
        CraftingRecipe("recipe_stone_axe", "tool_stone_axe", 1, mapOf("COBBLESTONE" to 3, "STICK" to 2), ItemCategory.TOOL, true, 3, listOf("CC ", "CS ", " S "), mapOf('C' to "COBBLESTONE", 'S' to "STICK")),
        CraftingRecipe("recipe_iron_axe", "tool_iron_axe", 1, mapOf("IRON_INGOT" to 3, "STICK" to 2), ItemCategory.TOOL, true, 3, listOf("II ", "IS ", " S "), mapOf('I' to "IRON_INGOT", 'S' to "STICK")),
        CraftingRecipe("recipe_diamond_axe", "tool_diamond_axe", 1, mapOf("DIAMOND" to 3, "STICK" to 2), ItemCategory.TOOL, true, 3, listOf("DD ", "DS ", " S "), mapOf('D' to "DIAMOND", 'S' to "STICK")),

        // Shovels
        CraftingRecipe("recipe_wood_shovel", "tool_wood_shovel", 1, mapOf("OAK_PLANKS" to 1, "STICK" to 2), ItemCategory.TOOL, true, 3, listOf("P", "S", "S"), mapOf('P' to "OAK_PLANKS", 'S' to "STICK")),
        CraftingRecipe("recipe_stone_shovel", "tool_stone_shovel", 1, mapOf("COBBLESTONE" to 1, "STICK" to 2), ItemCategory.TOOL, true, 3, listOf("C", "S", "S"), mapOf('C' to "COBBLESTONE", 'S' to "STICK")),
        CraftingRecipe("recipe_iron_shovel", "tool_iron_shovel", 1, mapOf("IRON_INGOT" to 1, "STICK" to 2), ItemCategory.TOOL, true, 3, listOf("I", "S", "S"), mapOf('I' to "IRON_INGOT", 'S' to "STICK")),
        CraftingRecipe("recipe_diamond_shovel", "tool_diamond_shovel", 1, mapOf("DIAMOND" to 1, "STICK" to 2), ItemCategory.TOOL, true, 3, listOf("D", "S", "S"), mapOf('D' to "DIAMOND", 'S' to "STICK")),

        // Swords
        CraftingRecipe("recipe_wood_sword", "weapon_wood_sword", 1, mapOf("OAK_PLANKS" to 2, "STICK" to 1), ItemCategory.WEAPON, true, 3, listOf("P", "P", "S"), mapOf('P' to "OAK_PLANKS", 'S' to "STICK")),
        CraftingRecipe("recipe_stone_sword", "weapon_stone_sword", 1, mapOf("COBBLESTONE" to 2, "STICK" to 1), ItemCategory.WEAPON, true, 3, listOf("C", "C", "S"), mapOf('C' to "COBBLESTONE", 'S' to "STICK")),
        CraftingRecipe("recipe_iron_sword", "weapon_iron_sword", 1, mapOf("IRON_INGOT" to 2, "STICK" to 1), ItemCategory.WEAPON, true, 3, listOf("I", "I", "S"), mapOf('I' to "IRON_INGOT", 'S' to "STICK")),
        CraftingRecipe("recipe_diamond_sword", "weapon_diamond_sword", 1, mapOf("DIAMOND" to 2, "STICK" to 1), ItemCategory.WEAPON, true, 3, listOf("D", "D", "S"), mapOf('D' to "DIAMOND", 'S' to "STICK")),
        CraftingRecipe("recipe_titanium_sword", "weapon_titanium_sword", 1, mapOf("TITANIUM_ORE" to 2, "STICK" to 1), ItemCategory.WEAPON, true, 3, listOf("T", "T", "S"), mapOf('T' to "TITANIUM_ORE", 'S' to "STICK")),
        CraftingRecipe("recipe_solar_sword", "weapon_solar_sword", 1, mapOf("SOLAR_CORE" to 2, "STICK" to 1), ItemCategory.WEAPON, true, 3, listOf("O", "O", "S"), mapOf('O' to "SOLAR_CORE", 'S' to "STICK")),

        // Leather Armor
        CraftingRecipe("recipe_leather_helmet", "armor_leather_helmet", 1, mapOf("LEATHER" to 5), ItemCategory.ARMOR, true, 3, listOf("LLL", "L L"), mapOf('L' to "LEATHER")),
        CraftingRecipe("recipe_leather_chest", "armor_leather_chest", 1, mapOf("LEATHER" to 8), ItemCategory.ARMOR, true, 3, listOf("L L", "LLL", "LLL"), mapOf('L' to "LEATHER")),
        CraftingRecipe("recipe_leather_legs", "armor_leather_legs", 1, mapOf("LEATHER" to 7), ItemCategory.ARMOR, true, 3, listOf("LLL", "L L", "L L"), mapOf('L' to "LEATHER")),
        CraftingRecipe("recipe_leather_boots", "armor_leather_boots", 1, mapOf("LEATHER" to 4), ItemCategory.ARMOR, true, 3, listOf("L L", "L L"), mapOf('L' to "LEATHER")),

        // Iron Armor
        CraftingRecipe("recipe_iron_helmet", "armor_iron_helmet", 1, mapOf("IRON_INGOT" to 5), ItemCategory.ARMOR, true, 3, listOf("III", "I I"), mapOf('I' to "IRON_INGOT")),
        CraftingRecipe("recipe_iron_chest", "armor_iron_chest", 1, mapOf("IRON_INGOT" to 8), ItemCategory.ARMOR, true, 3, listOf("I I", "III", "III"), mapOf('I' to "IRON_INGOT")),
        CraftingRecipe("recipe_iron_legs", "armor_iron_legs", 1, mapOf("IRON_INGOT" to 7), ItemCategory.ARMOR, true, 3, listOf("III", "I I", "I I"), mapOf('I' to "IRON_INGOT")),
        CraftingRecipe("recipe_iron_boots", "armor_iron_boots", 1, mapOf("IRON_INGOT" to 4), ItemCategory.ARMOR, true, 3, listOf("I I", "I I"), mapOf('I' to "IRON_INGOT")),

        // Diamond Armor
        CraftingRecipe("recipe_diamond_helmet", "armor_diamond_helmet", 1, mapOf("DIAMOND" to 5), ItemCategory.ARMOR, true, 3, listOf("DDD", "D D"), mapOf('D' to "DIAMOND")),
        CraftingRecipe("recipe_diamond_chest", "armor_diamond_chest", 1, mapOf("DIAMOND" to 8), ItemCategory.ARMOR, true, 3, listOf("D D", "DDD", "DDD"), mapOf('D' to "DIAMOND")),
        CraftingRecipe("recipe_diamond_legs", "armor_diamond_legs", 1, mapOf("DIAMOND" to 7), ItemCategory.ARMOR, true, 3, listOf("DDD", "D D", "D D"), mapOf('D' to "DIAMOND")),
        CraftingRecipe("recipe_diamond_boots", "armor_diamond_boots", 1, mapOf("DIAMOND" to 4), ItemCategory.ARMOR, true, 3, listOf("D D", "D D"), mapOf('D' to "DIAMOND")),

        // Titanium & Solar Armor
        CraftingRecipe("recipe_titanium_chest", "armor_titanium_chest", 1, mapOf("TITANIUM_ORE" to 8), ItemCategory.ARMOR, true, 3, listOf("T T", "TTT", "TTT"), mapOf('T' to "TITANIUM_ORE")),
        CraftingRecipe("recipe_solar_chest", "armor_solar_chest", 1, mapOf("SOLAR_CORE" to 8), ItemCategory.ARMOR, true, 3, listOf("O O", "OOO", "OOO"), mapOf('O' to "SOLAR_CORE")),

        // Suits & Portal Progression Tech
        CraftingRecipe("recipe_suit_advanced", "suit_advanced", 1, mapOf("IRON_INGOT" to 6, "REDSTONE" to 2, "DIAMOND" to 1), ItemCategory.SUIT, true, 3, listOf("III", "RDR", "III"), mapOf('I' to "IRON_INGOT", 'R' to "REDSTONE", 'D' to "DIAMOND"), unlockPlanetUnlockId = "nether_moon"),
        CraftingRecipe("recipe_suit_netherite", "suit_netherite", 1, mapOf("DIAMOND" to 4, "OBSIDIAN" to 4, "REDSTONE" to 1), ItemCategory.SUIT, true, 3, listOf("DOD", "ORO", "DOD"), mapOf('D' to "DIAMOND", 'O' to "OBSIDIAN", 'R' to "REDSTONE"), unlockPlanetUnlockId = "end_outer"),
        CraftingRecipe("recipe_suit_overlord", "suit_overlord", 1, mapOf("TITANIUM_ORE" to 4, "SOLAR_CORE" to 4, "DIAMOND" to 1), ItemCategory.SUIT, true, 3, listOf("TST", "SDS", "TST"), mapOf('T' to "TITANIUM_ORE", 'S' to "SOLAR_CORE", 'D' to "DIAMOND"), unlockPlanetUnlockId = "sun"),
        CraftingRecipe("recipe_eye_of_ender", "EYE_OF_ENDER", 1, mapOf("ENDER_PEARL" to 1, "BLAZE_POWDER" to 1), ItemCategory.TECH, false, 2, listOf("E", "B"), mapOf('E' to "ENDER_PEARL", 'B' to "BLAZE_POWDER"), unlockPlanetUnlockId = "end_outer"),
        CraftingRecipe("recipe_energy_core", "ENERGY_CORE", 1, mapOf("REDSTONE" to 4, "IRON_INGOT" to 4, "DIAMOND" to 1), ItemCategory.TECH, true, 3, listOf("IRI", "RDR", "IRI"), mapOf('I' to "IRON_INGOT", 'R' to "REDSTONE", 'D' to "DIAMOND"), unlockPlanetUnlockId = "nether_moon"),
        CraftingRecipe("recipe_sulfur_gunpowder", "GUNPOWDER", 2, mapOf("SULFUR_ORE" to 1, "COAL" to 1), ItemCategory.MATERIAL, false, 2, listOf("SC"), mapOf('S' to "SULFUR_ORE", 'C' to "COAL")),
        CraftingRecipe("recipe_tridentite_blade", "weapon_titanium_sword", 1, mapOf("TRIDENTITE_ORE" to 2, "STICK" to 1), ItemCategory.WEAPON, true, 3, listOf("T", "T", "S"), mapOf('T' to "TRIDENTITE_ORE", 'S' to "STICK")),

        // Arcade Weapons, Throwables & Special Cells
        CraftingRecipe("recipe_foam_mallet", "weapon_foam_mallet", 1, mapOf("WOOL_WHITE" to 2, "OAK_PLANKS" to 1, "STICK" to 1), ItemCategory.WEAPON, false, 2, listOf("WW", "PS"), mapOf('W' to "WOOL_WHITE", 'P' to "OAK_PLANKS", 'S' to "STICK")),
        CraftingRecipe("recipe_shock_baton", "weapon_shock_baton", 1, mapOf("IRON_INGOT" to 1, "REDSTONE" to 1, "STICK" to 1), ItemCategory.WEAPON, false, 2, listOf("RI", " S"), mapOf('R' to "REDSTONE", 'I' to "IRON_INGOT", 'S' to "STICK")),
        CraftingRecipe("recipe_plasma_blaster", "weapon_plasma_blaster", 1, mapOf("IRON_INGOT" to 3, "REDSTONE" to 2, "GLASS" to 1), ItemCategory.WEAPON, true, 3, listOf("IIG", "RRI", "  I"), mapOf('I' to "IRON_INGOT", 'R' to "REDSTONE", 'G' to "GLASS")),
        CraftingRecipe("recipe_nova_cannon", "weapon_nova_cannon", 1, mapOf("COPPER_INGOT" to 4, "REDSTONE" to 2, "BLAZE_POWDER" to 1), ItemCategory.WEAPON, true, 3, listOf("CCB", "RRC", "  C"), mapOf('C' to "COPPER_INGOT", 'R' to "REDSTONE", 'B' to "BLAZE_POWDER")),
        CraftingRecipe("recipe_gravity_launcher", "weapon_gravity_launcher", 1, mapOf("DIAMOND" to 2, "REDSTONE" to 3, "ENDER_PEARL" to 1), ItemCategory.WEAPON, true, 3, listOf("DRD", "RER", " D "), mapOf('D' to "DIAMOND", 'R' to "REDSTONE", 'E' to "ENDER_PEARL")),
        CraftingRecipe("recipe_fizz_bottle", "throw_fizz_bottle", 4, mapOf("GLASS" to 2, "APPLE" to 1), ItemCategory.THROWABLE, false, 2, listOf("GA", "G "), mapOf('G' to "GLASS", 'A' to "APPLE")),
        CraftingRecipe("recipe_potion_bottle", "throw_potion_bottle", 4, mapOf("GLASS" to 2, "GUNPOWDER" to 1, "REDSTONE" to 1), ItemCategory.THROWABLE, false, 2, listOf("GR", "GP"), mapOf('G' to "GLASS", 'R' to "REDSTONE", 'P' to "GUNPOWDER")),
        CraftingRecipe("recipe_smooth_stone", "throw_smooth_stone", 8, mapOf("COBBLESTONE" to 2), ItemCategory.THROWABLE, false, 2, listOf("CC"), mapOf('C' to "COBBLESTONE")),
        CraftingRecipe("recipe_plasma_orb", "throw_plasma_orb", 4, mapOf("REDSTONE" to 2, "LAPIS" to 1, "GLASS" to 1), ItemCategory.THROWABLE, false, 2, listOf("RL", "RG"), mapOf('R' to "REDSTONE", 'L' to "LAPIS", 'G' to "GLASS")),
        CraftingRecipe("recipe_plasma_cell", "PLASMA_CELL", 12, mapOf("REDSTONE" to 2, "COAL" to 1), ItemCategory.SPECIAL, false, 2, listOf("RC"), mapOf('R' to "REDSTONE", 'C' to "COAL")),
        CraftingRecipe("recipe_ion_cell", "ION_CELL", 10, mapOf("COPPER_INGOT" to 1, "REDSTONE" to 2), ItemCategory.SPECIAL, false, 2, listOf("CR"), mapOf('C' to "COPPER_INGOT", 'R' to "REDSTONE")),
        CraftingRecipe("recipe_star_charge", "STAR_CHARGE", 6, mapOf("DIAMOND" to 1, "REDSTONE" to 2), ItemCategory.SPECIAL, false, 2, listOf("DR"), mapOf('D' to "DIAMOND", 'R' to "REDSTONE")),
        CraftingRecipe("recipe_med_spray", "MED_SPRAY", 2, mapOf("APPLE" to 2, "IRON_INGOT" to 1), ItemCategory.SPECIAL, false, 2, listOf("AA", "I "), mapOf('A' to "APPLE", 'I' to "IRON_INGOT")),
        CraftingRecipe("recipe_deepslate_bricks", "DEEPSLATE_BRICKS", 4, mapOf("DEEPSLATE" to 4), ItemCategory.BLOCK, false, 2, listOf("DD", "DD"), mapOf('D' to "DEEPSLATE")),
        CraftingRecipe("recipe_soul_lantern", "SOUL_LANTERN", 1, mapOf("IRON_INGOT" to 2, "TORCH" to 1, "SOUL_SAND" to 1), ItemCategory.BLOCK, true, 3, listOf(" I ", "ITI", " S "), mapOf('I' to "IRON_INGOT", 'T' to "TORCH", 'S' to "SOUL_SAND")),
        CraftingRecipe("recipe_soul_soil", "SOUL_SOIL", 2, mapOf("SOUL_SAND" to 1, "DIRT" to 1), ItemCategory.BLOCK, false, 2, listOf("SD"), mapOf('S' to "SOUL_SAND", 'D' to "DIRT")),
        CraftingRecipe("recipe_soul_sand", "SOUL_SAND", 2, mapOf("SAND" to 1, "NETHERRACK" to 1), ItemCategory.BLOCK, false, 2, listOf("SN"), mapOf('S' to "SAND", 'N' to "NETHERRACK")),
        CraftingRecipe("recipe_wither_skull", "WITHER_SKELETON_SKULL", 1, mapOf("COAL" to 4, "OBSIDIAN" to 4, "SOUL_SAND" to 1), ItemCategory.BLOCK, true, 3, listOf("OCO", "CSC", "OCO"), mapOf('O' to "OBSIDIAN", 'C' to "COAL", 'S' to "SOUL_SAND")),
        CraftingRecipe("recipe_end_portal", "END_PORTAL", 1, mapOf("OBSIDIAN" to 6, "EYE_OF_ENDER" to 2, "SOLAR_CORE" to 1), ItemCategory.SPECIAL, true, 3, listOf("OSO", "EOE", "OOO"), mapOf('O' to "OBSIDIAN", 'S' to "SOLAR_CORE", 'E' to "EYE_OF_ENDER"))
    )

    val planets: List<PlanetDef> = listOf(
        PlanetDef(
            id = "earth",
            name = "Planet Earth",
            subtitle = "Overworld Cradle",
            description = "Lush green valleys, tall oak forests, deep cave systems, and the Verity Deep Dark.",
            orderIndex = 0,
            skyTopColor = 0xFF3A86FF.toInt(),
            skyHorizonColor = 0xFF83C5BE.toInt(),
            fogColor = 0xFFCED4DA.toInt(),
            fogDensity = 0.012f,
            baseBlock = BlockType.STONE,
            fillBlock = BlockType.DIRT,
            surfaceBlock = BlockType.GRASS,
            hasOxygen = true,
            gravity = 1.0f,
            hasDayNight = true,
            enemyHp = 20,
            enemyDamage = 4,
            requiredSuitTier = 1,
            hazardLabel = "Breathable Oxygen • Night Hostiles",
            boss = BossDef(
                id = "boss_earth",
                name = "Verity Warden",
                title = "Terror of the Deep Dark",
                maxHp = 260,
                attackDamage = 9,
                primaryColor = 0xFF0A2E36.toInt(),
                accentColor = 0xFF00F5D4.toInt(),
                scale = 2.4f,
                abilityName = "Sonic Boom",
                rewardXp = 420L,
                rewardItems = mapOf("DIAMOND" to 6, "EMERALD" to 4, "REDSTONE" to 10)
            ),
            themeAccentArgb = 0xFF3A86FF.toInt()
        ),
        PlanetDef(
            id = "moon",
            name = "Earth's Moon",
            subtitle = "Lunar Outpost",
            description = "Low-gravity craters, titanium veins, and Lunar Drone defenses.",
            orderIndex = 1,
            skyTopColor = 0xFF0B090A.toInt(),
            skyHorizonColor = 0xFF161A1D.toInt(),
            fogColor = 0xFF1F2429.toInt(),
            fogDensity = 0.015f,
            baseBlock = BlockType.LUNAR_REGOLITH,
            fillBlock = BlockType.LUNAR_REGOLITH,
            surfaceBlock = BlockType.LUNAR_REGOLITH,
            hasOxygen = false,
            gravity = 0.38f,
            hasDayNight = false,
            enemyHp = 24,
            enemyDamage = 5,
            requiredSuitTier = 2,
            hazardLabel = "Low Gravity Vacuum • Suit Tier 2+",
            unlockKeyItemId = "ENERGY_CORE",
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
            id = "mercury",
            name = "Planet Mercury",
            subtitle = "Scorched Inner World",
            description = "Cratered basalt plains, blazing lava fissures, Sunfire Quartz veins, and a colossal Sun overhead.",
            orderIndex = 2,
            skyTopColor = 0xFF1C0F13.toInt(),
            skyHorizonColor = 0xFF432818.toInt(),
            fogColor = 0xFF2B1B17.toInt(),
            fogDensity = 0.016f,
            baseBlock = BlockType.MERCURY_BASALT,
            fillBlock = BlockType.MERCURY_BASALT,
            surfaceBlock = BlockType.MERCURY_BASALT,
            hasOxygen = false,
            gravity = 0.62f,
            hasDayNight = true,
            enemyHp = 30,
            enemyDamage = 6,
            requiredSuitTier = 2,
            hazardLabel = "Vacuum & Solar Scorch • Suit Tier 2+",
            unlockKeyItemId = "ENERGY_CORE",
            boss = BossDef(
                id = "boss_mercury",
                name = "Mercury Pyre Core",
                title = "Furnace of Caloris Basin",
                maxHp = 280,
                attackDamage = 8,
                primaryColor = 0xFF78350F.toInt(),
                accentColor = 0xFFFF9E00.toInt(),
                scale = 2.4f,
                abilityName = "Caloris Flare",
                rewardXp = 620L,
                rewardItems = mapOf("SUNFIRE_QUARTZ" to 6, "GOLD_INGOT" to 8, "TITANIUM_ORE" to 4)
            ),
            themeAccentArgb = 0xFFD97706.toInt()
        ),
        PlanetDef(
            id = "venus",
            name = "Planet Venus",
            subtitle = "Sulfur Cloud World",
            description = "Dense amber sulfur clouds, acid highlands, molten volcanic trenches, and Sulfur Ore deposits.",
            orderIndex = 3,
            skyTopColor = 0xFF92400E.toInt(),
            skyHorizonColor = 0xFFD97706.toInt(),
            fogColor = 0xFFB45309.toInt(),
            fogDensity = 0.024f,
            baseBlock = BlockType.VENUS_BASALT,
            fillBlock = BlockType.VENUS_BASALT,
            surfaceBlock = BlockType.ACID_CLOUDSTONE,
            hasOxygen = false,
            gravity = 0.91f,
            hasDayNight = true,
            enemyHp = 32,
            enemyDamage = 7,
            requiredSuitTier = 2,
            hazardLabel = "Corrosive Sulfur Clouds • Suit Tier 2+",
            unlockKeyItemId = "ENERGY_CORE",
            boss = BossDef(
                id = "boss_venus",
                name = "Venusian Tempest Queen",
                title = "Matriarch of Acid Clouds",
                maxHp = 300,
                attackDamage = 9,
                primaryColor = 0xFFEAB308.toInt(),
                accentColor = 0xFFFEF08A.toInt(),
                scale = 2.5f,
                abilityName = "Sulfur Maelstrom",
                rewardXp = 700L,
                rewardItems = mapOf("SULFUR_ORE" to 8, "DIAMOND" to 4, "SOLAR_CORE" to 2)
            ),
            themeAccentArgb = 0xFFFACC15.toInt()
        ),
        PlanetDef(
            id = "mars",
            name = "Planet Mars",
            subtitle = "The Red Planet",
            description = "Rust-red canyons, Martian Scorpions, and ancient terracotta spires.",
            orderIndex = 4,
            skyTopColor = 0xFF8C1D04.toInt(),
            skyHorizonColor = 0xFFBD3109.toInt(),
            fogColor = 0xFF6E1402.toInt(),
            fogDensity = 0.020f,
            baseBlock = BlockType.MARTIAN_ROCK,
            fillBlock = BlockType.RED_SAND,
            surfaceBlock = BlockType.RED_SAND,
            hasOxygen = false,
            gravity = 0.78f,
            hasDayNight = true,
            enemyHp = 34,
            enemyDamage = 7,
            requiredSuitTier = 2,
            hazardLabel = "Thin CO2 Duststorms • Suit Tier 2+",
            unlockKeyItemId = "ENERGY_CORE",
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
            id = "jupiter",
            name = "Planet Jupiter",
            subtitle = "Storm Gas Giant",
            description = "Towering amber stormstone plateaus, Metallic Hydrogen cores, and raging cyclone gusts.",
            orderIndex = 5,
            skyTopColor = 0xFF7C2D12.toInt(),
            skyHorizonColor = 0xFFEA580C.toInt(),
            fogColor = 0xFF9A3412.toInt(),
            fogDensity = 0.021f,
            baseBlock = BlockType.JUPITER_STORMSTONE,
            fillBlock = BlockType.JUPITER_STORMSTONE,
            surfaceBlock = BlockType.JUPITER_STORMSTONE,
            hasOxygen = false,
            gravity = 1.35f,
            hasDayNight = true,
            enemyHp = 38,
            enemyDamage = 8,
            requiredSuitTier = 3,
            hazardLabel = "Heavy Gravity 1.35G • Suit Tier 3+",
            unlockKeyItemId = "EYE_OF_ENDER",
            boss = BossDef(
                id = "boss_jupiter",
                name = "Great Red Colossus",
                title = "Warden of the Eternal Cyclone",
                maxHp = 380,
                attackDamage = 11,
                primaryColor = 0xFFDC2626.toInt(),
                accentColor = 0xFFFDBA74.toInt(),
                scale = 2.9f,
                abilityName = "Gale Singularity",
                rewardXp = 950L,
                rewardItems = mapOf("METALLIC_HYDROGEN" to 8, "DIAMOND" to 6, "REDSTONE" to 12)
            ),
            themeAccentArgb = 0xFFF97316.toInt()
        ),
        PlanetDef(
            id = "saturn",
            name = "Planet Saturn",
            subtitle = "Ringed Gas Giant",
            description = "Pale golden plateaus beneath crystalline planetary rings and luminous Ring Ice spires.",
            orderIndex = 6,
            skyTopColor = 0xFF422006.toInt(),
            skyHorizonColor = 0xFFCA8A04.toInt(),
            fogColor = 0xFF713F12.toInt(),
            fogDensity = 0.017f,
            baseBlock = BlockType.SATURN_GOLDSTONE,
            fillBlock = BlockType.SATURN_GOLDSTONE,
            surfaceBlock = BlockType.SATURN_GOLDSTONE,
            hasOxygen = false,
            gravity = 1.12f,
            hasDayNight = true,
            enemyHp = 40,
            enemyDamage = 8,
            requiredSuitTier = 3,
            hazardLabel = "Ring Shard Winds • Suit Tier 3+",
            unlockKeyItemId = "EYE_OF_ENDER",
            boss = BossDef(
                id = "boss_saturn",
                name = "Chronos Ring Titan",
                title = "Architect of the Crystal Rings",
                maxHp = 410,
                attackDamage = 11,
                primaryColor = 0xFFD4A359.toInt(),
                accentColor = 0xFFBAE6FD.toInt(),
                scale = 3.0f,
                abilityName = "Orbital Ring Barrage",
                rewardXp = 1050L,
                rewardItems = mapOf("RING_ICE" to 12, "HELIUM_CRYSTAL" to 6, "GOLD_INGOT" to 10)
            ),
            themeAccentArgb = 0xFFEAB308.toInt()
        ),
        PlanetDef(
            id = "uranus",
            name = "Planet Uranus",
            subtitle = "Tilted Ice Giant",
            description = "Sub-zero cyan cryostone plains, glowing Methane Crystal ridges, and eternal turquoise aurora.",
            orderIndex = 7,
            skyTopColor = 0xFF083344.toInt(),
            skyHorizonColor = 0xFF06B6D4.toInt(),
            fogColor = 0xFF155E75.toInt(),
            fogDensity = 0.018f,
            baseBlock = BlockType.URANUS_ICE,
            fillBlock = BlockType.URANUS_ICE,
            surfaceBlock = BlockType.URANUS_ICE,
            hasOxygen = false,
            gravity = 0.89f,
            hasDayNight = false,
            enemyHp = 42,
            enemyDamage = 9,
            requiredSuitTier = 3,
            hazardLabel = "Cryogenic Methane Frost • Suit Tier 3+",
            unlockKeyItemId = "EYE_OF_ENDER",
            boss = BossDef(
                id = "boss_uranus",
                name = "Boreal Ice Monarch",
                title = "Sovereign of the Tilted Poles",
                maxHp = 430,
                attackDamage = 12,
                primaryColor = 0xFF0891B2.toInt(),
                accentColor = 0xFFA5F3FC.toInt(),
                scale = 2.9f,
                abilityName = "Absolute Zero Nova",
                rewardXp = 1150L,
                rewardItems = mapOf("METHANE_CRYSTAL" to 8, "DIAMOND" to 8, "ICE" to 12)
            ),
            themeAccentArgb = 0xFF22D3EE.toInt()
        ),
        PlanetDef(
            id = "neptune",
            name = "Planet Neptune",
            subtitle = "Supersonic Abyssal Giant",
            description = "Sapphire storm basins, glacial trenches, and rare Tridentite Ore.",
            orderIndex = 8,
            skyTopColor = 0xFF091540.toInt(),
            skyHorizonColor = 0xFF1D4ED8.toInt(),
            fogColor = 0xFF1E3A8A.toInt(),
            fogDensity = 0.020f,
            baseBlock = BlockType.NEPTUNE_SLATE,
            fillBlock = BlockType.NEPTUNE_SLATE,
            surfaceBlock = BlockType.NEPTUNE_SLATE,
            hasOxygen = false,
            gravity = 1.14f,
            hasDayNight = false,
            enemyHp = 44,
            enemyDamage = 9,
            requiredSuitTier = 3,
            hazardLabel = "Supersonic Cryo Gales • Suit Tier 3+",
            unlockKeyItemId = "EYE_OF_ENDER",
            boss = BossDef(
                id = "boss_neptune",
                name = "Abyssal Trident Lord",
                title = "Emperor of the Deep Azure",
                maxHp = 460,
                attackDamage = 12,
                primaryColor = 0xFF1D4ED8.toInt(),
                accentColor = 0xFF00F5D4.toInt(),
                scale = 3.1f,
                abilityName = "Tidal Vortex",
                rewardXp = 1250L,
                rewardItems = mapOf("TRIDENTITE_ORE" to 8, "DIAMOND" to 10, "EMERALD" to 6)
            ),
            themeAccentArgb = 0xFF3B82F6.toInt()
        ),
        PlanetDef(
            id = "nether",
            name = "The Nether",
            subtitle = "Infernal Dimension",
            description = "Fiery oceans of lava, glowing quartz caverns, and hostile Blaze & Wither entities.",
            orderIndex = 9,
            skyTopColor = 0xFF3A0CA3.toInt(),
            skyHorizonColor = 0xFF7209B7.toInt(),
            fogColor = 0xFF4A154B.toInt(),
            fogDensity = 0.022f,
            baseBlock = BlockType.NETHERRACK,
            fillBlock = BlockType.NETHERRACK,
            surfaceBlock = BlockType.NETHERRACK,
            hasOxygen = false,
            gravity = 1.0f,
            hasDayNight = false,
            enemyHp = 28,
            enemyDamage = 6,
            requiredSuitTier = 2,
            hazardLabel = "Infernal Heat • Suit Tier 2+ Recommended",
            unlockKeyItemId = "ENERGY_CORE",
            boss = BossDef(
                id = "boss_nether",
                name = "Infernal Blaze Lord",
                title = "Sovereign of the Fortress",
                maxHp = 250,
                attackDamage = 8,
                primaryColor = 0xFFFF5E00.toInt(),
                accentColor = 0xFFFFD000.toInt(),
                scale = 2.4f,
                abilityName = "Solar Hellfire",
                rewardXp = 500L,
                rewardItems = mapOf("BLAZE_ROD" to 6, "GOLD_INGOT" to 10, "DIAMOND" to 4)
            ),
            themeAccentArgb = 0xFFF72585.toInt()
        ),
        PlanetDef(
            id = "end",
            name = "The End",
            subtitle = "Cosmic Beast Void",
            description = "Floating End Stone plateaus, Void Crystal sanctuaries, and Luminous Flora groves patrolled by Lumifox, Voidling, Magmox, Crysthorn, Florabeast, and Void Titan.",
            orderIndex = 10,
            skyTopColor = 0xFF10002B.toInt(),
            skyHorizonColor = 0xFF240046.toInt(),
            fogColor = 0xFF1A0033.toInt(),
            fogDensity = 0.018f,
            baseBlock = BlockType.END_STONE,
            fillBlock = BlockType.END_STONE,
            surfaceBlock = BlockType.END_STONE,
            hasOxygen = false,
            gravity = 0.85f,
            hasDayNight = false,
            enemyHp = 42,
            enemyDamage = 8,
            requiredSuitTier = 3,
            hazardLabel = "Sun-Activated End Portal Only • Suit Tier 3+",
            unlockKeyItemId = "END_PORTAL",
            boss = BossDef(
                id = "boss_end",
                name = "Void Titan",
                title = "Final Boss of the Obsidian Void",
                maxHp = 480,
                attackDamage = 13,
                primaryColor = 0xFF1B1035.toInt(),
                accentColor = 0xFF00F5D4.toInt(),
                scale = 3.2f,
                abilityName = "Abyssal Cataclysm",
                rewardXp = 1200L,
                rewardItems = mapOf("TROPHY_BLOCK" to 1, "ENDER_PEARL" to 8, "DIAMOND" to 12, "NETHER_STAR" to 1)
            ),
            themeAccentArgb = 0xFF9D4EDD.toInt()
        ),
        PlanetDef(
            id = "sun",
            name = "The Sun",
            subtitle = "Solar Star Core",
            description = "Blazing plasma storms, Solar Seraphs, and the Starforged Crucible.",
            orderIndex = 11,
            skyTopColor = 0xFFD50000.toInt(),
            skyHorizonColor = 0xFFFF6D00.toInt(),
            fogColor = 0xFFFF9100.toInt(),
            fogDensity = 0.025f,
            baseBlock = BlockType.SOLAR_STONE,
            fillBlock = BlockType.SOLAR_CORE,
            surfaceBlock = BlockType.SOLAR_STONE,
            hasOxygen = false,
            gravity = 1.2f,
            hasDayNight = false,
            enemyHp = 48,
            enemyDamage = 9,
            requiredSuitTier = 3,
            hazardLabel = "Extreme Solar Radiation • Suit Tier 3+",
            unlockKeyItemId = "suit_netherite",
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
        MissionDef("m_nether", "We Need to Go Deeper", "Craft the Advanced Exosuit or Energy Core and unlock inner Solar System worlds.", 320L) { p -> "nether" in p.unlockedPlanets },
        MissionDef("m_end", "The End?", "Activate an End Portal on The Sun and defeat the Void Titan!", 600L) { p -> "boss_end" in p.defeatedBosses },
        MissionDef("m_verity_warden", "Deep Dark Verity", "Explore the underground Ancient City and defeat the Verity Warden!", 350L) { p -> "Verity Silenced" in p.unlockedAchievements },
        MissionDef("m_wither_boss", "Withering Heights", "Build the Soul Sand/Soil T-ritual with 3 Wither Skeleton Skulls and defeat The Wither!", 650L) { p -> "Withering Heights" in p.unlockedAchievements || "boss_wither" in p.defeatedBosses },
        MissionDef("m_redstone_engineer", "Redstone Engineer", "Craft or obtain a Lever, Redstone Lamp, Piston, or Dispenser.", 220L) { p -> p.countItem("REDSTONE_LAMP") > 0L || p.countItem("PISTON") > 0L || p.countItem("DISPENSER") > 0L || p.countItem("LEVER_OFF") > 0L },
        MissionDef("m_upgrade_master", "Starforged Upgrades", "Upgrade any Pickaxe, Sword, Armor, Suit, or Furnace in the Upgrade Forge.", 260L) { p -> p.totalUpgradeCount() > 0 },
        MissionDef("m_inferno_king", "Crown of the Sun", "Forge the Cosmic Overlord Suit and defeat the Inferno King!", 1500L) { p -> "boss_sun" in p.defeatedBosses }
    )

    val smeltingRecipes: List<SmeltingRecipe> = listOf(
        SmeltingRecipe("COBBLESTONE", "STONE", 1, 0.1f),
        SmeltingRecipe("SAND", "GLASS", 1, 0.1f),
        SmeltingRecipe("RAW_IRON", "IRON_INGOT", 1, 0.7f),
        SmeltingRecipe("IRON_ORE", "IRON_INGOT", 1, 0.7f),
        SmeltingRecipe("RAW_GOLD", "GOLD_INGOT", 1, 1.0f),
        SmeltingRecipe("GOLD_ORE", "GOLD_INGOT", 1, 1.0f),
        SmeltingRecipe("COPPER_ORE", "COPPER_INGOT", 1, 0.5f),
        SmeltingRecipe("TITANIUM_ORE", "IRON_INGOT", 2, 1.2f),
        SmeltingRecipe("SOLAR_CORE", "GOLD_INGOT", 2, 2.0f),
        SmeltingRecipe("SUNFIRE_QUARTZ", "GLOWSTONE", 1, 1.0f),
        SmeltingRecipe("SULFUR_ORE", "GUNPOWDER", 2, 0.8f),
        SmeltingRecipe("METALLIC_HYDROGEN", "IRON_INGOT", 2, 1.4f),
        SmeltingRecipe("METHANE_CRYSTAL", "EMERALD", 1, 1.5f),
        SmeltingRecipe("TRIDENTITE_ORE", "DIAMOND", 1, 1.8f)
    )

    fun findSmeltingOutput(inputId: String): SmeltingRecipe? = smeltingRecipes.firstOrNull { it.inputId == inputId }

    val blockItems: List<GameItem> get() = items.filter { it.category == ItemCategory.BLOCK }
    val toolsAndWeapons: List<GameItem> get() = items.filter { it.category == ItemCategory.TOOL || it.category == ItemCategory.WEAPON }
    val throwableItems: List<GameItem> get() = items.filter { it.category == ItemCategory.THROWABLE || it.isThrowable }
    val specialItems: List<GameItem> get() = items.filter { it.category == ItemCategory.SPECIAL || it.category == ItemCategory.TECH || it.category == ItemCategory.SUIT }
    val armorPieces: List<GameItem> get() = items.filter { it.category == ItemCategory.ARMOR }
    val suits: List<GameItem> get() = items.filter { it.category == ItemCategory.SUIT }
    val techItems: List<GameItem> get() = items.filter { it.category == ItemCategory.TECH || it.category == ItemCategory.SPECIAL }
    val foods: List<GameItem> get() = items.filter { it.category == ItemCategory.FOOD }
    val materials: List<GameItem> get() = items.filter { it.category == ItemCategory.MATERIAL }
}
