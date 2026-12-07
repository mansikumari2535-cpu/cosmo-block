package com.example.engine

import com.example.argbColor
import com.example.colorAlpha
import com.example.colorBlue
import com.example.colorGreen
import com.example.colorRed
import com.example.data.BlockType

object VoxelTextureAtlas {
    const val ATLAS_WIDTH = 256
    const val ATLAS_HEIGHT = 256
    const val TILE_SIZE = 16
    const val TILES_PER_ROW = 16
    const val TILES_PER_COL = 16
    const val TOTAL_TILES = 256

    enum class BlockFace { TOP, BOTTOM, NORTH, SOUTH, WEST, EAST }

    data class UV(val u0: Float, val v0: Float, val u1: Float, val v1: Float)

    fun getTileId(block: BlockType, face: BlockFace): Int {
        return when (block) {
            BlockType.AIR -> 0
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
            BlockType.SANDSTONE -> when (face) {
                BlockFace.TOP -> 7
                BlockFace.BOTTOM -> 8
                else -> 8
            }
            BlockType.GRAVEL -> 9
            BlockType.OAK_LOG -> if (face == BlockFace.TOP || face == BlockFace.BOTTOM) 11 else 10
            BlockType.OAK_PLANKS -> 12
            BlockType.OAK_LEAVES -> 13
            BlockType.BIRCH_LOG -> if (face == BlockFace.TOP || face == BlockFace.BOTTOM) 15 else 14
            BlockType.BIRCH_LEAVES -> 16
            BlockType.SPRUCE_LOG -> if (face == BlockFace.TOP || face == BlockFace.BOTTOM) 18 else 17
            BlockType.SPRUCE_LEAVES -> 19
            BlockType.WATER -> 20
            BlockType.LAVA -> 21
            BlockType.COAL_ORE -> 22
            BlockType.COPPER_ORE -> 23
            BlockType.IRON_ORE -> 24
            BlockType.GOLD_ORE -> 25
            BlockType.REDSTONE_ORE -> 26
            BlockType.LAPIS_ORE -> 27
            BlockType.DIAMOND_ORE -> 28
            BlockType.EMERALD_ORE -> 29
            BlockType.CRAFTING_TABLE -> when (face) {
                BlockFace.TOP -> 30
                BlockFace.BOTTOM -> 12
                BlockFace.SOUTH, BlockFace.NORTH -> 31
                else -> 32
            }
            BlockType.FURNACE -> when (face) {
                BlockFace.TOP, BlockFace.BOTTOM -> 35
                BlockFace.SOUTH, BlockFace.NORTH -> 33
                else -> 34
            }
            BlockType.STORAGE_CHEST -> when (face) {
                BlockFace.TOP, BlockFace.BOTTOM -> 38
                BlockFace.SOUTH, BlockFace.NORTH -> 36
                else -> 37
            }
            BlockType.TORCH -> 39
            BlockType.GLASS -> 40
            BlockType.BRICKS -> 41
            BlockType.BOOKSHELF -> if (face == BlockFace.TOP || face == BlockFace.BOTTOM) 12 else 42
            BlockType.TNT -> when (face) {
                BlockFace.TOP, BlockFace.BOTTOM -> 44
                else -> 43
            }
            BlockType.OBSIDIAN -> 45
            BlockType.WOOL_WHITE -> 46
            BlockType.SNOW_GRASS -> when (face) {
                BlockFace.TOP -> 48
                BlockFace.BOTTOM -> 2
                else -> 47
            }
            BlockType.SNOW_BLOCK -> 48
            BlockType.ICE -> 49
            BlockType.CACTUS -> when (face) {
                BlockFace.TOP, BlockFace.BOTTOM -> 51
                else -> 50
            }
            BlockType.PUMPKIN -> when (face) {
                BlockFace.TOP, BlockFace.BOTTOM -> 54
                BlockFace.SOUTH, BlockFace.NORTH -> 52
                else -> 53
            }
            BlockType.NETHERRACK -> 55
            BlockType.GLOWSTONE -> 56
            BlockType.END_STONE -> 57
            BlockType.STEEL_PLATING -> 58
            BlockType.LAUNCHPAD -> if (face == BlockFace.TOP) 59 else 60
            BlockType.LUNAR_REGOLITH -> 61
            BlockType.TITANIUM_ORE -> 62
            BlockType.HELIUM_CRYSTAL -> 63
            BlockType.RED_SAND -> 64
            BlockType.MARTIAN_ROCK -> 65
            BlockType.SOLAR_STONE -> 66
            BlockType.SOLAR_CORE -> 67
            BlockType.TROPHY_BLOCK -> if (face == BlockFace.TOP) 68 else 69
            BlockType.REDSTONE_WIRE -> 70
            BlockType.REDSTONE_WIRE_ON -> 71
            BlockType.REDSTONE_LAMP -> 72
            BlockType.REDSTONE_LAMP_ON -> 73
            BlockType.REDSTONE_TORCH -> 74
            BlockType.LEVER_OFF -> 75
            BlockType.LEVER_ON -> 76
            BlockType.PISTON -> when (face) {
                BlockFace.TOP -> 77
                BlockFace.BOTTOM -> 79
                else -> 78
            }
            BlockType.STICKY_PISTON -> when (face) {
                BlockFace.TOP -> 80
                BlockFace.BOTTOM -> 79
                else -> 78
            }
            BlockType.PISTON_EXTENDED -> when (face) {
                BlockFace.TOP -> 81
                BlockFace.BOTTOM -> 79
                else -> 78
            }
            BlockType.PISTON_HEAD -> when (face) {
                BlockFace.TOP -> 77
                else -> 81
            }
            BlockType.DISPENSER -> when (face) {
                BlockFace.TOP, BlockFace.BOTTOM -> 35
                BlockFace.SOUTH, BlockFace.NORTH -> 82
                else -> 34
            }
            BlockType.UPGRADE_FORGE -> when (face) {
                BlockFace.TOP -> 83
                else -> 84
            }
            BlockType.MERCURY_BASALT -> 85
            BlockType.SUNFIRE_QUARTZ -> 86
            BlockType.VENUS_BASALT -> 87
            BlockType.SULFUR_ORE -> 88
            BlockType.ACID_CLOUDSTONE -> 89
            BlockType.JUPITER_STORMSTONE -> 90
            BlockType.METALLIC_HYDROGEN -> 91
            BlockType.SATURN_GOLDSTONE -> 92
            BlockType.RING_ICE -> 93
            BlockType.URANUS_ICE -> 94
            BlockType.METHANE_CRYSTAL -> 95
            BlockType.NEPTUNE_SLATE -> 96
            BlockType.TRIDENTITE_ORE -> 97
            BlockType.SCULK -> 98
            BlockType.SCULK_SENSOR -> if (face == BlockFace.TOP) 99 else 100
            BlockType.SCULK_SHRIEKER -> when (face) {
                BlockFace.TOP -> 101
                BlockFace.BOTTOM -> 98
                else -> 102
            }
            BlockType.SCULK_CATALYST -> if (face == BlockFace.TOP) 103 else 104
            BlockType.SCULK_VEIN -> 105
            BlockType.DEEPSLATE_BRICKS -> 106
            BlockType.REINFORCED_DEEPSLATE -> if (face == BlockFace.TOP || face == BlockFace.BOTTOM) 107 else 108
            BlockType.SOUL_LANTERN -> if (face == BlockFace.TOP || face == BlockFace.BOTTOM) 109 else 110
            BlockType.SOUL_SAND -> 111
            BlockType.SOUL_SOIL -> 112
            BlockType.WITHER_SKELETON_SKULL -> when (face) {
                BlockFace.SOUTH, BlockFace.NORTH -> 113
                else -> 114
            }
            BlockType.END_PORTAL -> if (face == BlockFace.TOP || face == BlockFace.BOTTOM) 115 else 116
            BlockType.VOID_CRYSTAL -> 117
            BlockType.LUMINOUS_FLORA -> 118
            BlockType.ABYSSAL_SPIRES -> 119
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
                    pixels[(startY + y) * ATLAS_WIDTH + (startX + x)] = sampleTilePixel(tileId, x, y)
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
        if (block == BlockType.AIR) return IntArray(16 * 16)
        // Non-cubic fixtures render their crisp 2D icon silhouette
        if (block == BlockType.TORCH || block == BlockType.REDSTONE_TORCH ||
            block == BlockType.LEVER_OFF || block == BlockType.LEVER_ON ||
            block == BlockType.REDSTONE_WIRE || block == BlockType.REDSTONE_WIRE_ON
        ) {
            val frontTile = getTileId(block, BlockFace.SOUTH)
            return IntArray(16 * 16) { idx ->
                sampleTilePixel(frontTile, idx % 16, idx / 16)
            }
        }

        // Render an authentic miniature isometric 3D block icon (TOP + SOUTH front + EAST side)
        val topTile = getTileId(block, BlockFace.TOP)
        val frontTile = getTileId(block, BlockFace.SOUTH)
        val sideTile = getTileId(block, BlockFace.EAST)
        val out = IntArray(16 * 16) { 0x00000000 }

        for (y in 0 until 16) {
            for (x in 0 until 16) {
                // Normalized coords around center (7.5, 7.5)
                val dx = x - 7.5f
                if (kotlin.math.abs(dx) > 6.8f) continue

                // Isometric diamond top face: y spans [1..8] with slope 0.5
                val absDx = kotlin.math.abs(dx)
                val topMinY = 1.0f + absDx * 0.5f
                val topMaxY = 8.0f - absDx * 0.5f
                val bottomLimit = 14.5f - absDx * 0.5f

                if (y >= topMinY && y <= topMaxY) {
                    val uNorm = ((dx / 6.5f) + (y - 4.5f) / 3.5f) * 0.5f + 0.5f
                    val vNorm = ((y - 4.5f) / 3.5f - (dx / 6.5f)) * 0.5f + 0.5f
                    val tx = (uNorm * 15f).toInt().coerceIn(0, 15)
                    val ty = (vNorm * 15f).toInt().coerceIn(0, 15)
                    out[y * 16 + x] = shadeArgb(sampleTilePixel(topTile, tx, ty), 1.06f)
                } else if (y > topMaxY && y <= bottomLimit) {
                    val faceH = (bottomLimit - topMaxY).coerceAtLeast(1f)
                    val ty = (((y - topMaxY) / faceH) * 15f).toInt().coerceIn(0, 15)
                    if (dx <= 0f) {
                        val tx = (((dx + 6.8f) / 6.8f) * 15f).toInt().coerceIn(0, 15)
                        out[y * 16 + x] = shadeArgb(sampleTilePixel(frontTile, tx, ty), 0.88f)
                    } else {
                        val tx = ((dx / 6.8f) * 15f).toInt().coerceIn(0, 15)
                        out[y * 16 + x] = shadeArgb(sampleTilePixel(sideTile, tx, ty), 0.72f)
                    }
                }
            }
        }
        return out
    }

    private fun hash(x: Int, y: Int, seed: Int): Int {
        var h = (x * 374761393) xor (y * 668265263) xor (seed * 1442695041)
        h = (h xor (h ushr 13)) * 1274126177
        return (h xor (h ushr 16)) and 0xFF
    }

    private fun shadeArgb(c: Int, factor: Float): Int {
        val a = colorAlpha(c)
        if (a == 0) return 0
        val r = (colorRed(c) * factor).toInt().coerceIn(0, 255)
        val g = (colorGreen(c) * factor).toInt().coerceIn(0, 255)
        val b = (colorBlue(c) * factor).toInt().coerceIn(0, 255)
        return argbColor(a, r, g, b)
    }

    private fun mix(c1: Int, c2: Int, t: Float): Int {
        val f = t.coerceIn(0f, 1f)
        val r = (colorRed(c1) * (1f - f) + colorRed(c2) * f).toInt().coerceIn(0, 255)
        val g = (colorGreen(c1) * (1f - f) + colorGreen(c2) * f).toInt().coerceIn(0, 255)
        val b = (colorBlue(c1) * (1f - f) + colorBlue(c2) * f).toInt().coerceIn(0, 255)
        val a = (colorAlpha(c1) * (1f - f) + colorAlpha(c2) * f).toInt().coerceIn(0, 255)
        return argbColor(a, r, g, b)
    }

    private fun sampleOre(x: Int, y: Int, baseTile: Int, oreColor: Int, oreHighlight: Int, seed: Int): Int {
        val rock = sampleTilePixel(baseTile, x, y)
        // Discrete clustered ore veins instead of regular stripes
        val cx = x / 2
        val cy = y / 2
        val vein = hash(cx, cy, seed)
        val detail = hash(x, y, seed + 19)
        return when {
            vein > 218 && detail > 70 -> oreHighlight
            vein > 186 && detail > 45 -> oreColor
            else -> rock
        }
    }

    private fun sampleTilePixel(tileId: Int, x: Int, y: Int): Int {
        val n = hash(x, y, tileId + 11)
        val grain = 0.90f + (n / 255f) * 0.20f
        val edge = x == 0 || x == 15 || y == 0 || y == 15

        return when (tileId) {
            // 0: Grass Top (lush Minetest meadow green blades)
            0 -> when {
                n > 215 -> 0xFF72B84A.toInt()
                n > 130 -> 0xFF5D9E3F.toInt()
                n > 55 -> 0xFF4D8B33.toInt()
                else -> 0xFF3F7729.toInt()
            }
            // 1: Grass Side (green turf cap over brown dirt with jagged grass tufts)
            1 -> {
                val grassDepth = 3 + (hash(x, 0, 91) % 3)
                when {
                    y < grassDepth - 1 -> if (n > 150) 0xFF6BB147.toInt() else 0xFF539237.toInt()
                    y == grassDepth - 1 -> 0xFF427A2B.toInt()
                    else -> sampleTilePixel(2, x, y)
                }
            }
            // 2: Dirt
            2 -> when {
                n > 225 -> 0xFF9B7250.toInt()
                n > 140 -> 0xFF866043.toInt()
                n > 55 -> 0xFF735036.toInt()
                else -> 0xFF5E402A.toInt()
            }
            // 3: Smooth Stone
            3 -> shadeArgb(if (n > 190) 0xFF8E8E8E.toInt() else if (n > 75) 0xFF7D7D7D.toInt() else 0xFF6B6B6B.toInt(), 0.96f + (n % 9) * 0.01f)
            // 4: Cobblestone (cracked stone mortar grid)
            4 -> {
                val mortar = (y % 5 == 0) || ((x + (y / 5) * 4) % 6 == 0)
                if (mortar) 0xFF4D4D4D.toInt()
                else if (n > 170) 0xFF8E8E8E.toInt()
                else 0xFF747474.toInt()
            }
            // 5: Deepslate
            5 -> {
                val layer = (y % 4 == 0 && n > 100) || (x % 6 == 0 && n < 70)
                if (layer) 0xFF33333A.toInt() else shadeArgb(0xFF4B4B54.toInt(), grain)
            }
            // 6: Bedrock
            6 -> if (n > 195) 0xFF5A5A5A.toInt() else if (n > 90) 0xFF323232.toInt() else 0xFF1A1A1A.toInt()
            // 7: Sand
            7 -> shadeArgb(if (n > 180) 0xFFE8DCA6.toInt() else 0xFFDFD29A.toInt(), grain)
            // 8: Sandstone
            8 -> when {
                y in 0..2 -> 0xFFE6D59B.toInt()
                y in 6..7 || y in 12..13 -> 0xFFC2AD6E.toInt()
                else -> shadeArgb(0xFFD9C789.toInt(), grain)
            }
            // 9: Gravel
            9 -> when {
                n > 205 -> 0xFFABA3A3.toInt()
                n > 120 -> 0xFF847E7E.toInt()
                n > 50 -> 0xFF6E6868.toInt()
                else -> 0xFF575252.toInt()
            }
            // 10: Oak Log Side (vertical bark grooves)
            10 -> {
                val groove = (x % 3 == 0 && (y + x) % 5 != 0)
                if (groove) 0xFF47331B.toInt() else shadeArgb(0xFF6E5130.toInt(), grain)
            }
            // 11: Oak Log Top (growth rings inside bark rim)
            11 -> {
                val d = maxOf(kotlin.math.abs(x - 7.5f), kotlin.math.abs(y - 7.5f))
                when {
                    d > 6.4f -> 0xFF5B3E1F.toInt()
                    d in 4.0f..5.0f || d < 2.2f -> 0xFF9C7A49.toInt()
                    else -> 0xFFC29E68.toInt()
                }
            }
            // 12: Oak Planks (horizontal wood planks + joints)
            12 -> {
                val seamH = y == 0 || y == 4 || y == 8 || y == 12
                val seamV = (y / 4 % 2 == 0 && x == 7) || (y / 4 % 2 == 1 && (x == 3 || x == 12))
                if (seamH || seamV) 0xFF7B5D32.toInt() else shadeArgb(0xFFA88550.toInt(), grain)
            }
            // 13: Oak Leaves
            13 -> {
                val leaf = hash(x / 2, y / 2, 133)
                when {
                    leaf > 200 -> 0xFF285D1A.toInt()
                    leaf > 95 -> 0xFF3E892B.toInt()
                    leaf > 45 -> 0xFF509F3A.toInt()
                    else -> 0xFF1E4914.toInt()
                }
            }
            // 14: Birch Log Side (white bark with dark horizontal lenticels)
            14 -> {
                val spot = (y in 2..3 && x in 2..6) || (y in 6..7 && x in 9..13) || (y in 11..12 && x in 4..8) || (y == 14 && x in 10..14)
                if (spot) 0xFF3B3935.toInt() else shadeArgb(0xFFE3E0D8.toInt(), grain)
            }
            // 15: Birch Log Top
            15 -> {
                val d = maxOf(kotlin.math.abs(x - 7.5f), kotlin.math.abs(y - 7.5f))
                if (d > 6.4f) 0xFFDBD8D0.toInt() else if (d in 3.8f..4.8f) 0xFFB8A274.toInt() else 0xFFD9C38C.toInt()
            }
            // 16: Birch Leaves
            16 -> {
                val leaf = hash(x / 2, y / 2, 166)
                when {
                    leaf > 185 -> 0xFF426A2B.toInt()
                    leaf > 75 -> 0xFF619442.toInt()
                    else -> 0xFF7BB05A.toInt()
                }
            }
            // 17: Spruce Log Side
            17 -> if (x % 3 == 0) 0xFF25170B.toInt() else shadeArgb(0xFF442C18.toInt(), grain)
            // 18: Spruce Log Top
            18 -> {
                val d = maxOf(kotlin.math.abs(x - 7.5f), kotlin.math.abs(y - 7.5f))
                if (d > 6.4f) 0xFF322011.toInt() else 0xFF6F4D32.toInt()
            }
            // 19: Spruce Leaves
            19 -> {
                val leaf = hash(x / 2, y / 2, 199)
                if (leaf > 165) 0xFF1B351F.toInt() else if (leaf > 65) 0xFF2E5434.toInt() else 0xFF3F6E47.toInt()
            }
            // 20: Water (semi-translucent ocean blue ripples)
            20 -> {
                val ripple = (x + y * 2) % 7 == 0
                if (ripple) 0xC85A92FF.toInt() else 0xB82A62E8.toInt()
            }
            // 21: Lava (molten orange/yellow crust)
            21 -> when {
                n > 205 -> 0xFFFFEA55.toInt()
                n > 110 -> 0xFFFF6A00.toInt()
                else -> 0xFFD93600.toInt()
            }
            // 22..29: Distinct Overworld Ores
            22 -> sampleOre(x, y, 3, 0xFF222222.toInt(), 0xFF3D3D3D.toInt(), 220)
            23 -> sampleOre(x, y, 3, 0xFFDA7148.toInt(), 0xFF4CA88B.toInt(), 230)
            24 -> sampleOre(x, y, 3, 0xFFD6A888.toInt(), 0xFFF2D6C2.toInt(), 240)
            25 -> sampleOre(x, y, 3, 0xFFF2C92E.toInt(), 0xFFFFF480.toInt(), 250)
            26 -> sampleOre(x, y, 3, 0xFFD91A1A.toInt(), 0xFFFF6E6E.toInt(), 260)
            27 -> sampleOre(x, y, 3, 0xFF1E48BA.toInt(), 0xFF5E8FFF.toInt(), 270)
            28 -> sampleOre(x, y, 3, 0xFF2CD8D0.toInt(), 0xFFA6FFF9.toInt(), 280)
            29 -> sampleOre(x, y, 3, 0xFF17DD62.toInt(), 0xFF8CFFAE.toInt(), 290)

            // 30: Crafting Table Top (3x3 crafting grid on wood)
            30 -> {
                val rim = x <= 1 || x >= 14 || y <= 1 || y >= 14
                val gridLine = (x == 5 || x == 10 || y == 5 || y == 10) && x in 2..13 && y in 2..13
                when {
                    rim -> 0xFF5B3A1D.toInt()
                    gridLine -> 0xFF422811.toInt()
                    else -> 0xFFB0824F.toInt()
                }
            }
            // 31: Crafting Table Front (saw + wood panel)
            31 -> when {
                edge -> 0xFF5B3A1D.toInt()
                y in 3..5 && x in 4..11 -> 0xFF3B2410.toInt()
                y in 6..10 && x in 5..7 -> 0xFFB5C0CB.toInt()
                y in 6..9 && x in 10..11 -> 0xFF5A6572.toInt()
                else -> sampleTilePixel(12, x, y)
            }
            // 32: Crafting Table Side (planks + darker framed tools)
            32 -> when {
                edge -> 0xFF5B3A1D.toInt()
                y in 4..9 && x in 4..11 && (x == 6 || y == 5) -> 0xFF4B5563.toInt()
                else -> sampleTilePixel(12, x, y)
            }

            // 33: Furnace Front (stone frame + glowing coal hearth)
            33 -> when {
                edge || y in 0..2 || y == 8 -> 0xFF5E5E5E.toInt()
                y in 4..6 && x in 4..11 -> 0xFF232323.toInt()
                y in 10..14 && x in 4..11 -> if (y == 12 || n > 140) 0xFFFF7B00.toInt() else 0xFFFFD000.toInt()
                else -> sampleTilePixel(4, x, y)
            }
            // 34: Furnace Side
            34 -> if (edge || y == 7) 0xFF5B5B5B.toInt() else sampleTilePixel(3, x, y)
            // 35: Furnace/Dispenser Top (stone tile with dark border)
            35 -> if (x <= 1 || x >= 14 || y <= 1 || y >= 14) 0xFF575757.toInt() else sampleTilePixel(3, x, y)

            // 36: Chest Front (oak planks + black trim + brass latch)
            36 -> when {
                edge -> 0xFF4A2E12.toInt()
                y == 6 -> 0xFF33200B.toInt()
                x in 7..8 && y in 5..8 -> 0xFFE5E7EB.toInt()
                else -> shadeArgb(0xFFA97538.toInt(), grain)
            }
            // 37: Chest Side
            37 -> when {
                edge -> 0xFF4A2E12.toInt()
                y == 6 -> 0xFF33200B.toInt()
                else -> shadeArgb(0xFFA97538.toInt(), grain)
            }
            // 38: Chest Top
            38 -> if (edge) 0xFF4A2E12.toInt() else shadeArgb(0xFFB58042.toInt(), grain)

            // 39: Torch (wooden stick + bright flame tip on transparent bg)
            39 -> when {
                x in 7..8 && y in 2..3 -> 0xFFFFFFA6.toInt()
                x in 6..9 && y in 4..5 -> 0xFFFF9E00.toInt()
                x in 7..8 && y in 6..15 -> if (y % 2 == 0) 0xFF7D562E.toInt() else 0xFF664422.toInt()
                else -> 0x00000000
            }

            // 40: Glass (crisp white/cyan frame, subtle diagonal glint, clear interior)
            40 -> when {
                edge -> 0xFFE2F6FF.toInt()
                (x == 3 && y == 3) || (x == 4 && y == 2) || (x == 11 && y == 12) -> 0xCCF0FBFF.toInt()
                else -> 0x26A8E4FF.toInt()
            }

            // 41: Bricks (red terracotta bricks + light grey mortar)
            41 -> {
                val mortarH = y % 4 == 0
                val offset = if ((y / 4) % 2 == 0) 0 else 4
                val mortarV = (x + offset) % 8 == 0
                if (mortarH || mortarV) 0xFFC2BDB5.toInt()
                else shadeArgb(0xFF9E4434.toInt(), grain)
            }

            // 42: Bookshelf (oak top/bottom + colorful book spines inside shelf)
            42 -> when {
                y <= 1 || y >= 14 || y in 7..8 -> sampleTilePixel(12, x, y)
                x == 0 || x == 15 -> 0xFF7B5D32.toInt()
                else -> {
                    val colIdx = (x / 2 + y / 7 * 3) % 5
                    val base = when (colIdx) {
                        0 -> 0xFFB83232.toInt()
                        1 -> 0xFF2B6CB0.toInt()
                        2 -> 0xFF2F855A.toInt()
                        3 -> 0xFFC0841D.toInt()
                        else -> 0xFF744210.toInt()
                    }
                    if (y == 2 || y == 9) shadeArgb(base, 1.2f) else base
                }
            }

            // 43: TNT Side (red wrapper + white band + TNT lettering)
            43 -> when {
                y in 5..10 -> {
                    val letterT1 = x in 2..4 && (y == 6 || x == 3)
                    val letterN = (x == 6 || x == 9 || (x == 7 && y == 7) || (x == 8 && y == 8)) && y in 6..9
                    val letterT2 = x in 11..13 && (y == 6 || x == 12)
                    if (letterT1 || letterN || letterT2) 0xFF1F1F1F.toInt() else 0xFFF3F4F6.toInt()
                }
                else -> if (x % 2 == 0) 0xFFD93224.toInt() else 0xFFB82419.toInt()
            }
            // 44: TNT Top
            44 -> if (x in 6..9 && y in 6..9) 0xFF262626.toInt() else if (x % 2 == 0) 0xFFD93224.toInt() else 0xFFB82419.toInt()

            // 45: Obsidian
            45 -> when {
                n > 215 -> 0xFF553482.toInt()
                n > 110 -> 0xFF201533.toInt()
                else -> 0xFF100A1B.toInt()
            }

            // 46: White Wool (soft woven fabric squares)
            46 -> shadeArgb(if ((x + y) % 4 == 0) 0xFFE1E4E8.toInt() else 0xFFF4F6F8.toInt(), 0.96f + (n % 7) * 0.01f)

            // 47: Snow Grass Side
            47 -> {
                val depth = 4 + (hash(x, 0, 47) % 3)
                if (y < depth) if (n > 180) 0xFFFFFFFF.toInt() else 0xFFEAF5FA.toInt()
                else sampleTilePixel(2, x, y)
            }
            // 48: Snow Block
            48 -> if (n > 185) 0xFFFFFFFF.toInt() else 0xFFE6F3F9.toInt()

            // 49: Packed Ice
            49 -> {
                val glint = (x - y in -1..1 && x in 3..9) || edge
                if (glint) 0xFFD8F0FF.toInt() else 0xDD7EC1FF.toInt()
            }

            // 50: Cactus Side (ribbed green stripes + pale spines)
            50 -> when {
                (x == 2 || x == 13) && (y % 4 == 1) -> 0xFFDDE8C0.toInt()
                x % 3 == 0 -> 0xFF1E591A.toInt()
                else -> 0xFF2E7E28.toInt()
            }
            // 51: Cactus Top
            51 -> if (edge) 0xFF1E591A.toInt() else 0xFF3E9436.toInt()

            // 52: Jack o'Lantern Front (ribbed orange pumpkin + glowing face)
            52 -> {
                val eyeL = x in 3..5 && y in 4..6
                val eyeR = x in 10..12 && y in 4..6
                val mouth = (y in 9..11 && x in 3..12 && (y == 10 || x % 2 == 0))
                when {
                    eyeL || eyeR || mouth -> 0xFFFFEA61.toInt()
                    x % 3 == 0 -> 0xFFA85A0D.toInt()
                    else -> 0xFFD97D1A.toInt()
                }
            }
            // 53: Pumpkin Side
            53 -> if (x % 3 == 0) 0xFFA85A0D.toInt() else shadeArgb(0xFFD97D1A.toInt(), grain)
            // 54: Pumpkin Top (green stem center)
            54 -> if (x in 6..9 && y in 6..9) 0xFF4D6B2A.toInt() else if ((x + y) % 3 == 0) 0xFFA85A0D.toInt() else 0xFFD97D1A.toInt()

            // 55: Netherrack
            55 -> when {
                n > 200 -> 0xFF8C3B3B.toInt()
                n > 100 -> 0xFF6B2828.toInt()
                else -> 0xFF4A1818.toInt()
            }

            // 56: Glowstone (bright golden crystal clusters)
            56 -> when {
                n > 175 -> 0xFFFFF6B3.toInt()
                n > 90 -> 0xFFF5BF4E.toInt()
                else -> 0xFFAA711D.toInt()
            }

            // 57: End Stone
            57 -> shadeArgb(if (n > 170) 0xFFEBEFAD.toInt() else 0xFFCFD18E.toInt(), grain)

            // 58: Iron Block / Steel Plating
            58 -> when {
                edge -> 0xFFB0B8C2.toInt()
                x == 1 || y == 1 -> 0xFFF5F8FA.toInt()
                else -> shadeArgb(0xFFD9E0E6.toInt(), grain)
            }

            // 59: Launchpad Top (neon cyan warp pad target)
            59 -> {
                val d = maxOf(kotlin.math.abs(x - 7.5f), kotlin.math.abs(y - 7.5f))
                when {
                    d > 6.3f -> 0xFF1F1630.toInt()
                    d in 4.2f..5.3f || d < 2.1f -> 0xFF00E5FF.toInt()
                    else -> 0xFF6D28D9.toInt()
                }
            }
            // 60: Launchpad Side
            60 -> if (y in 6..9) 0xFF00E5FF.toInt() else 0xFF1F1630.toInt()

            // 61: Lunar Regolith (pitted pale grey dust)
            61 -> {
                val crater = (x in 4..6 && y in 5..7) || (x in 10..12 && y in 10..12)
                if (crater) 0xFF646B78.toInt() else shadeArgb(0xFF9197A4.toInt(), grain)
            }
            // 62: Titanium Ore
            62 -> sampleOre(x, y, 61, 0xFF38BDF8.toInt(), 0xFFE0F2FE.toInt(), 620)
            // 63: Helium Crystal
            63 -> sampleOre(x, y, 45, 0xFF9333EA.toInt(), 0xFF00F5D4.toInt(), 630)
            // 64: Red Sand
            64 -> shadeArgb(if (n > 175) 0xFFC7553B.toInt() else 0xFFB04630.toInt(), grain)
            // 65: Martian Terracotta
            65 -> if (y % 4 == 0) 0xFF833826.toInt() else shadeArgb(0xFFA24D37.toInt(), grain)
            // 66: Magma / Solar Stone
            66 -> when {
                n > 185 -> 0xFFFFEA55.toInt()
                n > 110 -> 0xFFFF6D00.toInt()
                else -> 0xFF42170D.toInt()
            }
            // 67: Solar Core
            67 -> sampleOre(x, y, 66, 0xFFFFB703.toInt(), 0xFFFFFFFF.toInt(), 670)
            // 68: Trophy Block Top
            68 -> when {
                edge -> 0xFFFFB703.toInt()
                x in 5..10 && y in 5..10 -> 0xFF00F5D4.toInt()
                else -> 0xFF7B2CBF.toInt()
            }
            // 69: Trophy Block Side
            69 -> when {
                edge -> 0xFFFFB703.toInt()
                y == 7 || x == 7 -> 0xFF00E5FF.toInt()
                else -> 0xFF5B21B6.toInt()
            }
            // 70: Redstone Wire (Off)
            70 -> if (x in 6..9 || y in 6..9) 0xFF7A1111.toInt() else 0xFF3D0C0C.toInt()
            // 71: Redstone Wire (On)
            71 -> if (x in 6..9 || y in 6..9) 0xFFFF3838.toInt() else 0xFF6B0F0F.toInt()
            // 72: Redstone Lamp (Off)
            72 -> if (edge || x == y || x + y == 15) 0xFF3E291A.toInt() else 0xFF6B4B33.toInt()
            // 73: Redstone Lamp (On)
            73 -> if (edge) 0xFFB87B28.toInt() else if (x in 4..11 && y in 4..11) 0xFFFFF3B0.toInt() else 0xFFFFBD45.toInt()
            // 74: Redstone Torch
            74 -> when {
                x in 6..9 && y in 3..6 -> 0xFFFF3333.toInt()
                x in 7..8 && y == 4 -> 0xFFFFB3B3.toInt()
                x in 7..8 && y in 7..15 -> 0xFF7D562E.toInt()
                else -> 0x00000000
            }
            // 75: Lever Off
            75 -> when {
                x in 4..11 && y in 11..15 -> 0xFF6E6E6E.toInt()
                x in 7..8 && y in 4..11 -> 0xFF8C6239.toInt()
                else -> 0x00000000
            }
            // 76: Lever On
            76 -> when {
                x in 4..11 && y in 11..15 -> 0xFF00E5FF.toInt()
                x in 7..8 && y in 4..11 -> 0xFFA27646.toInt()
                else -> 0x00000000
            }
            // 77: Piston Top (wooden pusher plate)
            77 -> if (edge) 0xFF6B4E2E.toInt() else sampleTilePixel(12, x, y)
            // 78: Piston Side
            78 -> when {
                y <= 3 -> 0xFFA88550.toInt()
                y == 4 -> 0xFF474747.toInt()
                else -> sampleTilePixel(4, x, y)
            }
            // 79: Piston Bottom
            79 -> sampleTilePixel(4, x, y)
            // 80: Sticky Piston Top (green slime center on wood plate)
            80 -> if (x in 3..12 && y in 3..12) 0xFF43A047.toInt() else sampleTilePixel(12, x, y)
            // 81: Extended Piston / Head
            81 -> if (x in 6..9 && y in 6..9) 0xFFCBD5E1.toInt() else sampleTilePixel(12, x, y)
            // 82: Dispenser Front (stone with glowing dark aperture)
            82 -> when {
                edge -> 0xFF4F4F4F.toInt()
                x in 5..10 && y in 4..9 -> 0xFF1E1E1E.toInt()
                x in 6..9 && y in 11..13 -> 0xFF282828.toInt()
                else -> sampleTilePixel(4, x, y)
            }
            // 83: Upgrade Forge Top
            83 -> when {
                edge -> 0xFFFFB703.toInt()
                x in 5..10 && y in 5..10 -> 0xFF00E5FF.toInt()
                else -> 0xFF3B2E58.toInt()
            }
            // 84: Upgrade Forge Side
            84 -> when {
                y <= 2 -> 0xFF00E5FF.toInt()
                y >= 13 -> 0xFF241B38.toInt()
                x in 5..10 && y in 5..10 -> 0xFFFFB703.toInt()
                else -> 0xFF3B2E58.toInt()
            }
            // 85..97: Outer Solar System Blocks
            85 -> shadeArgb(if (n > 185) 0xFF4A4246.toInt() else 0xFF5F545A.toInt(), grain) // Mercury Basalt
            86 -> sampleOre(x, y, 85, 0xFFFF9E00.toInt(), 0xFFFFE57F.toInt(), 860) // Sunfire Quartz
            87 -> shadeArgb(if (n > 170) 0xFF7D4E1F.toInt() else 0xFF9C682B.toInt(), grain) // Venus Basalt
            88 -> sampleOre(x, y, 87, 0xFFEAB308.toInt(), 0xFFFEF08A.toInt(), 880) // Sulfur Ore
            89 -> if (y % 4 == 0) 0xFFFDE047.toInt() else shadeArgb(0xFFEAB308.toInt(), grain) // Acid Cloudstone
            90 -> if (y % 3 == 0) 0xFFB84210.toInt() else shadeArgb(0xFFD97706.toInt(), grain) // Jupiter Stormstone
            91 -> sampleOre(x, y, 90, 0xFF38BDF8.toInt(), 0xFFE0F2FE.toInt(), 910) // Metallic Hydrogen
            92 -> if (y % 4 == 0) 0xFFE6C27A.toInt() else shadeArgb(0xFFD4A359.toInt(), grain) // Saturn Goldstone
            93 -> if (edge || (x - y) in -1..1) 0xEEFFFFFF.toInt() else 0xCCE0F2FE.toInt() // Ring Ice
            94 -> if ((x + y) % 5 == 0) 0xFF67E8F9.toInt() else shadeArgb(0xFF22D3EE.toInt(), grain) // Uranus Ice
            95 -> sampleOre(x, y, 94, 0xFF0E7490.toInt(), 0xFFCFFAFE.toInt(), 950) // Methane Crystal
            96 -> shadeArgb(if (n > 170) 0xFF1E3A8A.toInt() else 0xFF1D4ED8.toInt(), grain) // Neptune Slate
            97 -> sampleOre(x, y, 96, 0xFF00F5D4.toInt(), 0xFFCCFFF5.toInt(), 970) // Tridentite Ore
            // 98: Sculk (dark abyssal teal with luminous cyan stardust spots)
            98 -> when {
                n > 232 || ((x * 5 + y * 9) % 29 == 0) -> 0xFF00E5FF.toInt()
                n > 175 -> 0xFF0F404D.toInt()
                n > 90 -> 0xFF09222C.toInt()
                else -> 0xFF041118.toInt()
            }
            // 99: Sculk Sensor Top (cyan acoustic tendrils & core ring)
            99 -> {
                val center = x in 5..10 && y in 5..10
                val tendrilTip = (x in 1..3 && y in 1..3) || (x in 12..14 && y in 1..3) || (x in 1..3 && y in 12..14) || (x in 12..14 && y in 12..14)
                when {
                    tendrilTip -> if (x in 2..2 || y in 2..2 || x == 13 || y == 13) 0xFFBDF8FF.toInt() else 0xFF00D4C8.toInt()
                    edge -> 0xFF0B2530.toInt()
                    center -> if ((x + y) % 2 == 0) 0xFF00F5D4.toInt() else 0xFF0891B2.toInt()
                    else -> if (n > 170) 0xFF0E3B4A.toInt() else 0xFF08222B.toInt()
                }
            }
            // 100: Sculk Sensor Side
            100 -> when {
                y <= 3 && (x in 2..4 || x in 11..13) -> if (y <= 1) 0xFFBDF8FF.toInt() else 0xFF00E5FF.toInt()
                y == 4 -> 0xFF00B4D8.toInt()
                y in 6..13 && !edge -> if (n > 190) 0xFF00C2B8.toInt() else 0xFF0B2C38.toInt()
                else -> 0xFF061922.toInt()
            }
            // 101: Sculk Shrieker Top (bone-white outer ring & cyan soul vortex)
            101 -> {
                val inner = x in 4..11 && y in 4..11
                val core = x in 6..9 && y in 6..9
                when {
                    core -> if ((x + y) % 2 == 0) 0xFFE0FFFF.toInt() else 0xFF00F5D4.toInt()
                    inner -> if (x == 4 || x == 11 || y == 4 || y == 11) 0xFFE6DEC8.toInt() else 0xFF07232E.toInt()
                    else -> shadeArgb(0xFF09222C.toInt(), grain)
                }
            }
            // 102: Sculk Shrieker Side (dark sculk base + bone-white fangs & cyan core)
            102 -> when {
                y >= 11 -> shadeArgb(0xFF08222C.toInt(), grain)
                (x in 2..4 || x in 11..13) && y in 2..10 -> if (x == 3 || x == 12) 0xFFF3ECE0.toInt() else 0xFFCFC6B2.toInt()
                x in 6..9 && y in 4..10 -> if (y in 5..8) 0xFF00F5D4.toInt() else 0xFF083344.toInt()
                else -> 0xFF071B24.toInt()
            }
            // 103: Sculk Catalyst Top (pale bone bloom speckled with sculk buds)
            103 -> when {
                edge -> 0xFF0A242E.toInt()
                n > 205 -> 0xFF00D4C8.toInt()
                n > 155 -> 0xFFD0C9B8.toInt()
                else -> 0xFFEAE3D2.toInt()
            }
            // 104: Sculk Catalyst Side
            104 -> when {
                y <= 2 -> 0xFFE6DEC8.toInt()
                edge -> 0xFF06161E.toInt()
                x in 5..10 && y in 6..11 -> 0xFF00E5FF.toInt()
                else -> shadeArgb(0xFF0A242E.toInt(), grain)
            }
            // 105: Sculk Vein (dark slate veined with glowing cyan tendrils)
            105 -> {
                val vein = (x == y || x + y == 15 || (y == 7 && x in 2..13) || (x == 8 && y in 3..12))
                when {
                    vein && n > 90 -> 0xFF00F5D4.toInt()
                    n > 210 -> 0xFF00B4D8.toInt()
                    else -> shadeArgb(0xFF1A2229.toInt(), grain)
                }
            }
            // 106: Deepslate Bricks
            106 -> {
                val mortar = (y % 4 == 0) || (((x + (y / 4) * 4) % 8) == 0)
                if (mortar) 0xFF1E2026.toInt() else shadeArgb(0xFF3E4049.toInt(), grain)
            }
            // 107: Reinforced Deepslate Top
            107 -> {
                val border = x <= 2 || x >= 13 || y <= 2 || y >= 13
                val innerFrame = x in 4..11 && y in 4..11
                when {
                    border -> shadeArgb(0xFF282E36.toInt(), grain)
                    innerFrame && (x == 4 || x == 11 || y == 4 || y == 11) -> 0xFF6B858E.toInt()
                    innerFrame -> shadeArgb(0xFF1A2026.toInt(), grain)
                    else -> 0xFF3E4A52.toInt()
                }
            }
            // 108: Reinforced Deepslate Side
            108 -> when {
                y <= 2 || y >= 13 -> shadeArgb(0xFF282E36.toInt(), grain)
                x % 4 == 0 -> 0xFF5D7680.toInt()
                x % 4 == 1 -> 0xFF3A464F.toInt()
                else -> 0xFF1E242B.toInt()
            }
            // 109: Soul Lantern Top / Base
            109 -> if (edge) 0xFF1F2630.toInt() else 0xFF374151.toInt()
            // 110: Soul Lantern Side (forged iron frame + luminous cyan soul fire)
            110 -> when {
                x <= 2 || x >= 13 || y <= 2 || y >= 13 -> 0xFF242C36.toInt()
                x in 6..9 && y in 5..10 -> 0xFFE0FFFF.toInt()
                x in 4..11 && y in 4..11 -> 0xFF00F5D4.toInt()
                else -> 0xFF374151.toInt()
            }
            // 111: Soul Sand (dark umber sand with haunting sunken faces)
            111 -> {
                val soulFace = ((x == 4 || x == 6) && y == 4) || (x == 5 && y == 6) ||
                    ((x == 10 || x == 12) && y == 10) || (x == 11 && y == 12)
                if (soulFace) 0xFF261A14.toInt() else shadeArgb(if (n > 170) 0xFF5E4739.toInt() else 0xFF47352A.toInt(), grain)
            }
            // 112: Soul Soil (fibrous dark soul earth)
            112 -> {
                val streak = (x + y * 2) % 6 == 0
                if (streak) 0xFF2C2019.toInt() else shadeArgb(if (n > 180) 0xFF564236.toInt() else 0xFF423127.toInt(), grain)
            }
            // 113: Wither Skeleton Skull Front (charred skull face with glowing ash eyes & teeth)
            113 -> {
                val eyeL = x in 3..5 && y in 6..8
                val eyeR = x in 10..12 && y in 6..8
                val nose = x in 7..8 && y in 9..10
                val teeth = y in 12..13 && x in 4..11 && x % 2 == 0
                when {
                    eyeL || eyeR -> 0xFF9CA3AF.toInt()
                    nose -> 0xFF0B0A0D.toInt()
                    teeth -> 0xFF6B7280.toInt()
                    else -> shadeArgb(0xFF232026.toInt(), grain)
                }
            }
            // 114: Wither Skeleton Skull Top / Side
            114 -> shadeArgb(if (n > 190) 0xFF2E2A32.toInt() else 0xFF1B181E.toInt(), grain)
            // 115: End Portal Swirling Abyssal Vortex (violet-cyan-solar gold portal core)
            115 -> {
                val dx = x - 7.5f
                val dy = y - 7.5f
                val d2 = dx * dx + dy * dy
                when {
                    edge -> if ((x + y) % 3 == 0) 0xFFFFD60A.toInt() else 0xFF1F1630.toInt()
                    d2 < 8f -> 0xFF00F5D4.toInt()
                    d2 < 24f -> if ((x + y) % 2 == 0) 0xFF9D4EDD.toInt() else 0xFF7C3AED.toInt()
                    else -> if ((x * 2 + y) % 5 == 0) 0xFF38BDF8.toInt() else 0xFF2E1065.toInt()
                }
            }
            // 116: End Portal Frame Side (obsidian casing with solar-gold & cyan portal eye inlay)
            116 -> when {
                y <= 2 -> 0xFF00F5D4.toInt()
                edge -> 0xFF1A1128.toInt()
                x in 5..10 && y in 5..10 -> if (x in 7..8 && y in 7..8) 0xFFFFEA00.toInt() else 0xFF9D4EDD.toInt()
                else -> shadeArgb(0xFF2D1E45.toInt(), grain)
            }
            // 117: Void Crystal (faceted luminous cyan-amethyst crystalline block)
            117 -> when {
                edge -> 0xFFBAE6FD.toInt()
                (x + y) % 4 == 0 -> 0xFFE0F2FE.toInt()
                x in 5..10 && y in 4..11 -> 0xFF9D4EDD.toInt()
                else -> shadeArgb(0xFF38BDF8.toInt(), grain)
            }
            // 118: Luminous Flora (emerald vine block speckled with glowing cosmic blossom buds)
            118 -> when {
                (x in 4..6 && y in 3..5) || (x in 10..12 && y in 8..10) -> 0xFFF472B6.toInt()
                (x + y * 3) % 7 == 0 -> 0xFFA7F3D0.toInt()
                else -> shadeArgb(if (n > 170) 0xFF10B981.toInt() else 0xFF065F46.toInt(), grain)
            }
            // 119: Purpur Basalt Spire Block
            119 -> {
                val seam = (y % 8 == 0) || (((x + (y / 8) * 4) % 8) == 0)
                if (seam) 0xFF240C47.toInt() else shadeArgb(if (n > 175) 0xFF6D28D9.toInt() else 0xFF4C1D95.toInt(), grain)
            }
            else -> sampleTilePixel(2, x, y)
        }
    }
}
