package com.example.engine

import com.example.argbColor
import com.example.colorAlpha
import com.example.colorBlue
import com.example.colorGreen
import com.example.colorRed
import com.example.data.BlockType

object VoxelTextureAtlas {
    const val ATLAS_WIDTH = 128
    const val ATLAS_HEIGHT = 128
    const val TILE_SIZE = 16
    const val TILES_PER_ROW = 8
    const val TILES_PER_COL = 8
    const val TOTAL_TILES = 64

    enum class BlockFace { TOP, BOTTOM, NORTH, SOUTH, WEST, EAST }

    data class UV(val u0: Float, val v0: Float, val u1: Float, val v1: Float)

    fun getTileId(block: BlockType, face: BlockFace): Int {
        return when (block) {
            BlockType.GRASS -> when (face) {
                BlockFace.TOP -> 0
                BlockFace.BOTTOM -> 2
                else -> 1
            }
            BlockType.DIRT -> 2
            BlockType.STONE -> 3
            BlockType.COBBLESTONE -> 4
            BlockType.DEEPSLATE -> 5
            BlockType.BEDROCK -> 6
            BlockType.SAND -> 7
            BlockType.SANDSTONE -> 8
            BlockType.GRAVEL -> 9
            BlockType.OAK_LOG -> if (face == BlockFace.TOP || face == BlockFace.BOTTOM) 11 else 10
            BlockType.OAK_PLANKS -> 12
            BlockType.OAK_LEAVES -> 13
            BlockType.BIRCH_LOG -> if (face == BlockFace.TOP || face == BlockFace.BOTTOM) 15 else 14
            BlockType.BIRCH_LEAVES -> 13
            BlockType.SPRUCE_LOG -> if (face == BlockFace.TOP || face == BlockFace.BOTTOM) 17 else 16
            BlockType.SPRUCE_LEAVES -> 13
            BlockType.WATER -> 18
            BlockType.LAVA -> 19
            BlockType.COAL_ORE -> 20
            BlockType.COPPER_ORE -> 21
            BlockType.IRON_ORE -> 22
            BlockType.GOLD_ORE -> 23
            BlockType.REDSTONE_ORE -> 24
            BlockType.LAPIS_ORE -> 25
            BlockType.DIAMOND_ORE -> 26
            BlockType.EMERALD_ORE -> 27
            BlockType.CRAFTING_TABLE -> if (face == BlockFace.TOP) 28 else if (face == BlockFace.BOTTOM) 12 else 29
            BlockType.FURNACE -> if (face == BlockFace.TOP || face == BlockFace.BOTTOM) 30 else 31
            BlockType.STORAGE_CHEST -> if (face == BlockFace.TOP) 28 else 29
            BlockType.TORCH -> 30
            BlockType.GLASS -> 31
            BlockType.BRICKS -> 4
            BlockType.BOOKSHELF -> 29
            BlockType.TNT -> 28
            BlockType.OBSIDIAN -> 5
            BlockType.WOOL_WHITE -> 12
            BlockType.SNOW_GRASS -> if (face == BlockFace.TOP) 7 else if (face == BlockFace.BOTTOM) 2 else 1
            BlockType.SNOW_BLOCK -> 7
            BlockType.ICE -> 31
            BlockType.CACTUS -> 13
            BlockType.PUMPKIN -> 28
            BlockType.NETHERRACK -> 9
            BlockType.GLOWSTONE -> 30
            BlockType.END_STONE -> 8
            BlockType.STEEL_PLATING -> 4
            BlockType.LAUNCHPAD -> 28
            BlockType.LUNAR_REGOLITH -> 9
            BlockType.TITANIUM_ORE -> 22
            BlockType.HELIUM_CRYSTAL -> 30
            BlockType.RED_SAND -> 7
            BlockType.MARTIAN_ROCK -> 8
            BlockType.SOLAR_STONE -> 19
            BlockType.SOLAR_CORE -> 26
            BlockType.TROPHY_BLOCK -> 28
            BlockType.REDSTONE_WIRE -> 24
            BlockType.REDSTONE_WIRE_ON -> 24
            BlockType.REDSTONE_LAMP -> 29
            BlockType.REDSTONE_LAMP_ON -> 30
            BlockType.REDSTONE_TORCH -> 30
            BlockType.LEVER_OFF, BlockType.LEVER_ON -> 29
            BlockType.PISTON, BlockType.STICKY_PISTON, BlockType.PISTON_EXTENDED, BlockType.PISTON_HEAD -> 29
            BlockType.DISPENSER -> 31
            BlockType.UPGRADE_FORGE -> 28
            BlockType.MERCURY_BASALT -> 32
            BlockType.SUNFIRE_QUARTZ -> 33
            BlockType.VENUS_BASALT -> 34
            BlockType.SULFUR_ORE -> 35
            BlockType.ACID_CLOUDSTONE -> 36
            BlockType.JUPITER_STORMSTONE -> 37
            BlockType.METALLIC_HYDROGEN -> 38
            BlockType.SATURN_GOLDSTONE -> 39
            BlockType.RING_ICE -> 40
            BlockType.URANUS_ICE -> 41
            BlockType.METHANE_CRYSTAL -> 42
            BlockType.NEPTUNE_SLATE -> 43
            BlockType.TRIDENTITE_ORE -> 44
            BlockType.AIR -> 0
        }.coerceIn(0, TOTAL_TILES - 1)
    }

    fun getUVBounds(tileId: Int): UV {
        val col = tileId % TILES_PER_ROW
        val row = tileId / TILES_PER_ROW
        val u0 = (col * TILE_SIZE).toFloat() / ATLAS_WIDTH
        val v0 = (row * TILE_SIZE).toFloat() / ATLAS_HEIGHT
        val u1 = ((col + 1) * TILE_SIZE).toFloat() / ATLAS_WIDTH
        val v1 = ((row + 1) * TILE_SIZE).toFloat() / ATLAS_HEIGHT
        val eps = 0.0005f
        return UV(u0 + eps, v0 + eps, u1 - eps, v1 - eps)
    }

    fun buildAtlasArgbPixels(): IntArray {
        val pixels = IntArray(ATLAS_WIDTH * ATLAS_HEIGHT)
        for (tileId in 0 until TOTAL_TILES) {
            val col = tileId % TILES_PER_ROW
            val row = tileId / TILES_PER_ROW
            val startX = col * TILE_SIZE
            val startY = row * TILE_SIZE

            for (y in 0 until TILE_SIZE) {
                for (x in 0 until TILE_SIZE) {
                    val color = sampleTilePixel(tileId, x, y)
                    val px = startX + x
                    val py = startY + y
                    pixels[py * ATLAS_WIDTH + px] = color
                }
            }
        }
        return pixels
    }

    fun buildAtlasRgbaBytes(): ByteArray {
        val argb = buildAtlasArgbPixels()
        val bytes = ByteArray(argb.size * 4)
        for (i in argb.indices) {
            val c = argb[i]
            val off = i * 4
            bytes[off + 0] = colorRed(c).toByte()
            bytes[off + 1] = colorGreen(c).toByte()
            bytes[off + 2] = colorBlue(c).toByte()
            bytes[off + 3] = colorAlpha(c).toByte()
        }
        return bytes
    }

    fun createBlockPreviewArgbPixels(block: BlockType): IntArray {
        val tileId = getTileId(block, BlockFace.TOP)
        val pixels = IntArray(16 * 16)
        for (y in 0 until 16) {
            for (x in 0 until 16) {
                pixels[y * 16 + x] = sampleTilePixel(tileId, x, y)
            }
        }
        return pixels
    }

    private fun sampleTilePixel(tileId: Int, x: Int, y: Int): Int {
        val edge = x == 0 || x == 15 || y == 0 || y == 15
        val shadow = if (y == 15) 0.82f else if (y == 0) 1.12f else 1.0f

        val baseArgb = when (tileId) {
            0 -> if (y < 6) 0xFF5D9E3F.toInt() else 0xFF866043.toInt() // Grass top
            1 -> if (x == 0 || x == 15 || y == 0 || y == 15) 0xFF47802D.toInt() else 0xFF5D9E3F.toInt() // Grass side
            2 -> 0xFF866043.toInt() // Dirt
            3 -> 0xFF7D7D7D.toInt() // Stone
            4 -> 0xFF767676.toInt() // Cobble
            5 -> 0xFF4D4D54.toInt() // Deepslate
            6 -> 0xFF343434.toInt() // Bedrock
            7 -> 0xFFDFD29A.toInt() // Sand
            8 -> 0xFFD9C789.toInt() // Sandstone
            9 -> 0xFF847E7E.toInt() // Gravel
            10 -> if (x in 4..11) 0xFF8A623B.toInt() else 0xFF5B3E1F.toInt() // Log side
            11 -> 0xFFB8945F.toInt() // Log top
            12 -> 0xFFA2824E.toInt() // Planks
            13 -> if ((x + y) % 3 == 0) 0xFF285D1A.toInt() else 0xFF3A7E28.toInt() // Leaves
            14 -> 0xFFD9D6CE.toInt() // Birch side
            15 -> 0xFFE8E4DC.toInt() // Birch top
            16 -> 0xFF3E2916.toInt() // Spruce side
            17 -> 0xFF5C4033.toInt() // Spruce top
            18 -> 0xAA2B5FE8.toInt() // Water
            19 -> 0xFFFF5E00.toInt() // Lava
            20 -> if ((x + y) % 4 == 0) 0xFF1E1E1E.toInt() else 0xFF7A7A7A.toInt() // Coal ore
            21 -> if ((x + y) % 4 == 0) 0xFFDA7148.toInt() else 0xFF7A7A7A.toInt() // Copper ore
            22 -> if ((x + y) % 4 == 0) 0xFFD8AF93.toInt() else 0xFF7A7A7A.toInt() // Iron ore
            23 -> if ((x + y) % 4 == 0) 0xFFFCEE4B.toInt() else 0xFF7A7A7A.toInt() // Gold ore
            24 -> if ((x + y) % 4 == 0) 0xFFE61919.toInt() else 0xFF7A7A7A.toInt() // Redstone ore
            25 -> if ((x + y) % 4 == 0) 0xFF1D47B8.toInt() else 0xFF7A7A7A.toInt() // Lapis ore
            26 -> if ((x + y) % 4 == 0) 0xFF3DE8E0.toInt() else 0xFF7A7A7A.toInt() // Diamond ore
            27 -> if ((x + y) % 4 == 0) 0xFF17DD62.toInt() else 0xFF7A7A7A.toInt() // Emerald ore
            28 -> if (edge) 0xFF4A2E12.toInt() else 0xFF9F7143.toInt() // Crafting top / TNT
            29 -> if (x in 2..13 && y in 2..13) 0xFF6B4727.toInt() else 0xFFC79B68.toInt() // Side panel
            30 -> if (x in 5..10 && y in 5..10) 0xFFFF6A00.toInt() else 0xFF555555.toInt() // Furnace / Torch / Glowstone
            31 -> if (edge) 0xCCFFFFFF.toInt() else 0x44CBEFFF.toInt() // Glass
            32 -> if ((x * 3 + y * 5) % 7 == 0) 0xFF3B3538.toInt() else 0xFF5C5258.toInt() // Mercury Basalt
            33 -> if ((x + y) % 4 == 0) 0xFFFF9E00.toInt() else 0xFF5C5258.toInt() // Sunfire Quartz
            34 -> if ((x * 2 + y * 3) % 6 == 0) 0xFF7C4D1E.toInt() else 0xFF9A6628.toInt() // Venus Basalt
            35 -> if ((x + y) % 4 == 0) 0xFFFACC15.toInt() else 0xFF7C4D1E.toInt() // Sulfur Ore
            36 -> if (y % 4 == 0) 0xFFFDE047.toInt() else 0xFFEAB308.toInt() // Acid Cloudstone
            37 -> if (y % 3 == 0) 0xFFC2410C.toInt() else 0xFFD97706.toInt() // Jupiter Stormstone
            38 -> if ((x + y) % 4 == 0) 0xFF38BDF8.toInt() else 0xFF9A3412.toInt() // Metallic Hydrogen
            39 -> if (y % 4 == 0) 0xFFE6C27A.toInt() else 0xFFD4A359.toInt() // Saturn Goldstone
            40 -> if (edge) 0xDDFFFFFF.toInt() else 0xAAE0F2FE.toInt() // Ring Ice
            41 -> if ((x + y) % 5 == 0) 0xFF67E8F9.toInt() else 0xFF22D3EE.toInt() // Uranus Ice
            42 -> if ((x + y) % 4 == 0) 0xFFA5F3FC.toInt() else 0xFF0E7490.toInt() // Methane Crystal
            43 -> if ((x * 3 + y) % 6 == 0) 0xFF1E3A8A.toInt() else 0xFF1D4ED8.toInt() // Neptune Slate
            44 -> if ((x + y) % 4 == 0) 0xFF00F5D4.toInt() else 0xFF1E3A8A.toInt() // Tridentite Ore
            else -> 0xFF866043.toInt()
        }

        val r = (colorRed(baseArgb) * shadow).toInt().coerceIn(0, 255)
        val g = (colorGreen(baseArgb) * shadow).toInt().coerceIn(0, 255)
        val b = (colorBlue(baseArgb) * shadow).toInt().coerceIn(0, 255)
        val a = colorAlpha(baseArgb)
        return argbColor(a, r, g, b)
    }
}
