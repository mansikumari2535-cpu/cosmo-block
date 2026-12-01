package com.example.engine

import android.graphics.Bitmap
import android.graphics.Color
import android.opengl.GLES20
import android.opengl.GLUtils
import com.example.data.BlockType

enum class BlockFace {
    TOP,
    BOTTOM,
    FRONT,
    BACK,
    RIGHT,
    LEFT
}

object VoxelTextureAtlas {
    const val GRID_SIZE = 16
    const val TILE_PX = 16
    const val ATLAS_PX = GRID_SIZE * TILE_PX // 256x256

    // Dedicated tile indices (0..255) for per-face textures
    private const val TILE_GRASS_TOP = 1
    private const val TILE_GRASS_SIDE = 2
    private const val TILE_DIRT = 3
    private const val TILE_STONE = 4
    private const val TILE_COBBLESTONE = 5
    private const val TILE_DEEPSLATE = 6
    private const val TILE_BEDROCK = 7
    private const val TILE_SAND = 8
    private const val TILE_SANDSTONE_TOP = 9
    private const val TILE_SANDSTONE_SIDE = 10
    private const val TILE_GRAVEL = 11
    private const val TILE_OAK_LOG_TOP = 12
    private const val TILE_OAK_LOG_SIDE = 13
    private const val TILE_OAK_PLANKS = 14
    private const val TILE_OAK_LEAVES = 15
    private const val TILE_BIRCH_LOG_TOP = 16
    private const val TILE_BIRCH_LOG_SIDE = 17
    private const val TILE_BIRCH_LEAVES = 18
    private const val TILE_SPRUCE_LOG_TOP = 19
    private const val TILE_SPRUCE_LOG_SIDE = 20
    private const val TILE_SPRUCE_LEAVES = 21
    private const val TILE_WATER = 22
    private const val TILE_LAVA = 23
    private const val TILE_COAL_ORE = 24
    private const val TILE_COPPER_ORE = 25
    private const val TILE_IRON_ORE = 26
    private const val TILE_GOLD_ORE = 27
    private const val TILE_REDSTONE_ORE = 28
    private const val TILE_LAPIS_ORE = 29
    private const val TILE_DIAMOND_ORE = 30
    private const val TILE_EMERALD_ORE = 31
    private const val TILE_CRAFTING_TOP = 32
    private const val TILE_CRAFTING_SIDE = 33
    private const val TILE_FURNACE_FRONT = 34
    private const val TILE_FURNACE_SIDE = 35
    private const val TILE_FURNACE_TOP = 36
    private const val TILE_CHEST_FRONT = 37
    private const val TILE_CHEST_SIDE = 38
    private const val TILE_CHEST_TOP = 39
    private const val TILE_TORCH = 40
    private const val TILE_GLASS = 41
    private const val TILE_BRICKS = 42
    private const val TILE_BOOKSHELF = 43
    private const val TILE_TNT_SIDE = 44
    private const val TILE_TNT_TOP = 45
    private const val TILE_OBSIDIAN = 46
    private const val TILE_WOOL_WHITE = 47
    private const val TILE_SNOW_BLOCK = 48
    private const val TILE_SNOW_SIDE = 49
    private const val TILE_ICE = 50
    private const val TILE_CACTUS_SIDE = 51
    private const val TILE_CACTUS_TOP = 52
    private const val TILE_PUMPKIN_SIDE = 53
    private const val TILE_PUMPKIN_FACE = 54
    private const val TILE_NETHERRACK = 55
    private const val TILE_GLOWSTONE = 56
    private const val TILE_END_STONE = 57
    private const val TILE_STEEL_PLATING = 58
    private const val TILE_LAUNCHPAD = 59
    private const val TILE_LUNAR_REGOLITH = 60
    private const val TILE_TITANIUM_ORE = 61
    private const val TILE_HELIUM_CRYSTAL = 62
    private const val TILE_RED_SAND = 63
    private const val TILE_MARTIAN_ROCK = 64
    private const val TILE_SOLAR_STONE = 65
    private const val TILE_SOLAR_CORE = 66
    private const val TILE_TROPHY = 67
    private const val TILE_REDSTONE_WIRE_OFF = 68
    private const val TILE_REDSTONE_WIRE_ON = 69
    private const val TILE_REDSTONE_TORCH = 70
    private const val TILE_LEVER_OFF = 71
    private const val TILE_LEVER_ON = 72
    private const val TILE_LAMP_OFF = 73
    private const val TILE_LAMP_ON = 74
    private const val TILE_PISTON_SIDE = 75
    private const val TILE_PISTON_TOP = 76
    private const val TILE_PISTON_HEAD = 77
    private const val TILE_DISPENSER_FRONT = 78
    private const val TILE_UPGRADE_FORGE_TOP = 79
    private const val TILE_UPGRADE_FORGE_SIDE = 80

    fun getTileId(block: BlockType, face: BlockFace): Int {
        return when (block) {
            BlockType.GRASS -> when (face) {
                BlockFace.TOP -> TILE_GRASS_TOP
                BlockFace.BOTTOM -> TILE_DIRT
                else -> TILE_GRASS_SIDE
            }
            BlockType.DIRT -> TILE_DIRT
            BlockType.STONE -> TILE_STONE
            BlockType.COBBLESTONE -> TILE_COBBLESTONE
            BlockType.DEEPSLATE -> TILE_DEEPSLATE
            BlockType.BEDROCK -> TILE_BEDROCK
            BlockType.SAND -> TILE_SAND
            BlockType.SANDSTONE -> when (face) {
                BlockFace.TOP, BlockFace.BOTTOM -> TILE_SANDSTONE_TOP
                else -> TILE_SANDSTONE_SIDE
            }
            BlockType.GRAVEL -> TILE_GRAVEL
            BlockType.OAK_LOG -> when (face) {
                BlockFace.TOP, BlockFace.BOTTOM -> TILE_OAK_LOG_TOP
                else -> TILE_OAK_LOG_SIDE
            }
            BlockType.OAK_PLANKS -> TILE_OAK_PLANKS
            BlockType.OAK_LEAVES -> TILE_OAK_LEAVES
            BlockType.BIRCH_LOG -> when (face) {
                BlockFace.TOP, BlockFace.BOTTOM -> TILE_BIRCH_LOG_TOP
                else -> TILE_BIRCH_LOG_SIDE
            }
            BlockType.BIRCH_LEAVES -> TILE_BIRCH_LEAVES
            BlockType.SPRUCE_LOG -> when (face) {
                BlockFace.TOP, BlockFace.BOTTOM -> TILE_SPRUCE_LOG_TOP
                else -> TILE_SPRUCE_LOG_SIDE
            }
            BlockType.SPRUCE_LEAVES -> TILE_SPRUCE_LEAVES
            BlockType.WATER -> TILE_WATER
            BlockType.LAVA -> TILE_LAVA
            BlockType.COAL_ORE -> TILE_COAL_ORE
            BlockType.COPPER_ORE -> TILE_COPPER_ORE
            BlockType.IRON_ORE -> TILE_IRON_ORE
            BlockType.GOLD_ORE -> TILE_GOLD_ORE
            BlockType.REDSTONE_ORE -> TILE_REDSTONE_ORE
            BlockType.LAPIS_ORE -> TILE_LAPIS_ORE
            BlockType.DIAMOND_ORE -> TILE_DIAMOND_ORE
            BlockType.EMERALD_ORE -> TILE_EMERALD_ORE
            BlockType.CRAFTING_TABLE -> when (face) {
                BlockFace.TOP -> TILE_CRAFTING_TOP
                BlockFace.BOTTOM -> TILE_OAK_PLANKS
                else -> TILE_CRAFTING_SIDE
            }
            BlockType.FURNACE -> when (face) {
                BlockFace.FRONT -> TILE_FURNACE_FRONT
                BlockFace.TOP, BlockFace.BOTTOM -> TILE_FURNACE_TOP
                else -> TILE_FURNACE_SIDE
            }
            BlockType.STORAGE_CHEST -> when (face) {
                BlockFace.FRONT -> TILE_CHEST_FRONT
                BlockFace.TOP, BlockFace.BOTTOM -> TILE_CHEST_TOP
                else -> TILE_CHEST_SIDE
            }
            BlockType.TORCH -> TILE_TORCH
            BlockType.GLASS -> TILE_GLASS
            BlockType.BRICKS -> TILE_BRICKS
            BlockType.BOOKSHELF -> when (face) {
                BlockFace.TOP, BlockFace.BOTTOM -> TILE_OAK_PLANKS
                else -> TILE_BOOKSHELF
            }
            BlockType.TNT -> when (face) {
                BlockFace.TOP, BlockFace.BOTTOM -> TILE_TNT_TOP
                else -> TILE_TNT_SIDE
            }
            BlockType.OBSIDIAN -> TILE_OBSIDIAN
            BlockType.WOOL_WHITE -> TILE_WOOL_WHITE
            BlockType.SNOW_GRASS -> when (face) {
                BlockFace.TOP -> TILE_SNOW_BLOCK
                BlockFace.BOTTOM -> TILE_DIRT
                else -> TILE_SNOW_SIDE
            }
            BlockType.SNOW_BLOCK -> TILE_SNOW_BLOCK
            BlockType.ICE -> TILE_ICE
            BlockType.CACTUS -> when (face) {
                BlockFace.TOP, BlockFace.BOTTOM -> TILE_CACTUS_TOP
                else -> TILE_CACTUS_SIDE
            }
            BlockType.PUMPKIN -> when (face) {
                BlockFace.FRONT -> TILE_PUMPKIN_FACE
                else -> TILE_PUMPKIN_SIDE
            }
            BlockType.NETHERRACK -> TILE_NETHERRACK
            BlockType.GLOWSTONE -> TILE_GLOWSTONE
            BlockType.END_STONE -> TILE_END_STONE
            BlockType.STEEL_PLATING -> TILE_STEEL_PLATING
            BlockType.LAUNCHPAD -> TILE_LAUNCHPAD
            BlockType.LUNAR_REGOLITH -> TILE_LUNAR_REGOLITH
            BlockType.TITANIUM_ORE -> TILE_TITANIUM_ORE
            BlockType.HELIUM_CRYSTAL -> TILE_HELIUM_CRYSTAL
            BlockType.RED_SAND -> TILE_RED_SAND
            BlockType.MARTIAN_ROCK -> TILE_MARTIAN_ROCK
            BlockType.SOLAR_STONE -> TILE_SOLAR_STONE
            BlockType.SOLAR_CORE -> TILE_SOLAR_CORE
            BlockType.TROPHY_BLOCK -> TILE_TROPHY
            BlockType.REDSTONE_WIRE -> TILE_REDSTONE_WIRE_OFF
            BlockType.REDSTONE_WIRE_ON -> TILE_REDSTONE_WIRE_ON
            BlockType.REDSTONE_TORCH -> TILE_REDSTONE_TORCH
            BlockType.LEVER_OFF -> TILE_LEVER_OFF
            BlockType.LEVER_ON -> TILE_LEVER_ON
            BlockType.REDSTONE_LAMP -> TILE_LAMP_OFF
            BlockType.REDSTONE_LAMP_ON -> TILE_LAMP_ON
            BlockType.PISTON, BlockType.PISTON_EXTENDED -> when (face) {
                BlockFace.TOP -> TILE_PISTON_TOP
                BlockFace.BOTTOM -> TILE_FURNACE_TOP
                else -> TILE_PISTON_SIDE
            }
            BlockType.PISTON_HEAD -> TILE_PISTON_HEAD
            BlockType.DISPENSER -> when (face) {
                BlockFace.FRONT -> TILE_DISPENSER_FRONT
                BlockFace.TOP, BlockFace.BOTTOM -> TILE_FURNACE_TOP
                else -> TILE_FURNACE_SIDE
            }
            BlockType.UPGRADE_FORGE -> when (face) {
                BlockFace.TOP -> TILE_UPGRADE_FORGE_TOP
                else -> TILE_UPGRADE_FORGE_SIDE
            }
            BlockType.AIR -> 0
        }
    }

    fun buildAtlasBitmap(): Bitmap {
        val bitmap = Bitmap.createBitmap(ATLAS_PX, ATLAS_PX, Bitmap.Config.ARGB_8888)
        for (tileId in 1..80) {
            val tx = (tileId % GRID_SIZE) * TILE_PX
            val ty = (tileId / GRID_SIZE) * TILE_PX
            paintTile(bitmap, tx, ty, tileId)
        }
        return bitmap
    }

    fun createBlockPreviewBitmap(block: BlockType): Bitmap {
        val bmp = Bitmap.createBitmap(TILE_PX, TILE_PX, Bitmap.Config.ARGB_8888)
        val previewTile = when (block) {
            BlockType.GRASS, BlockType.SNOW_GRASS -> getTileId(block, BlockFace.FRONT)
            BlockType.CRAFTING_TABLE, BlockType.UPGRADE_FORGE -> getTileId(block, BlockFace.TOP)
            BlockType.FURNACE -> TILE_FURNACE_FRONT
            BlockType.STORAGE_CHEST -> TILE_CHEST_FRONT
            BlockType.PUMPKIN -> TILE_PUMPKIN_FACE
            BlockType.DISPENSER -> TILE_DISPENSER_FRONT
            else -> getTileId(block, BlockFace.FRONT)
        }
        paintTile(bmp, 0, 0, previewTile)
        return bmp
    }

    fun createAndUploadTexture(): Int {
        val bitmap = buildAtlasBitmap()
        val texIds = IntArray(1)
        GLES20.glGenTextures(1, texIds, 0)
        val texId = texIds[0]
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texId)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_NEAREST)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_NEAREST)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bitmap, 0)
        bitmap.recycle()
        return texId
    }

    fun getUVBounds(block: BlockType, face: BlockFace): FloatArray {
        val tileId = getTileId(block, face)
        val col = tileId % GRID_SIZE
        val row = tileId / GRID_SIZE
        val step = 1.0f / GRID_SIZE
        val pad = 0.0015f
        val u0 = col * step + pad
        val v0 = row * step + pad
        val u1 = (col + 1) * step - pad
        val v1 = (row + 1) * step - pad
        return floatArrayOf(u0, v0, u1, v1)
    }

    private fun hash(px: Int, py: Int, salt: Int): Int {
        var h = (px * 374761393) xor (py * 668265263) xor (salt * 1442695041)
        h = (h xor (h ushr 13)) * 1274126177
        return (h xor (h ushr 16)) and 0xFF
    }

    private fun paintTile(bmp: Bitmap, ox: Int, oy: Int, tileId: Int) {
        for (py in 0 until TILE_PX) {
            for (px in 0 until TILE_PX) {
                val n = hash(px, py, tileId)
                val color = computePixel(px, py, n, tileId)
                bmp.setPixel(ox + px, oy + py, color)
            }
        }
    }

    private fun computePixel(px: Int, py: Int, n: Int, tileId: Int): Int {
        return when (tileId) {
            TILE_GRASS_TOP -> {
                val shades = intArrayOf(0xFF5D9E3F.toInt(), 0xFF539236.toInt(), 0xFF69AD49.toInt(), 0xFF4A8530.toInt())
                shades[n % shades.size]
            }
            TILE_DIRT -> dirtPixel(n)
            TILE_GRASS_SIDE -> {
                val edge = 2 + (hash(px, 0, 91) % 3)
                if (py <= edge) {
                    if (py == edge && n % 2 == 0) 0xFF47802D.toInt() else 0xFF5D9E3F.toInt()
                } else {
                    dirtPixel(n)
                }
            }
            TILE_SNOW_SIDE -> {
                val edge = 2 + (hash(px, 0, 73) % 3)
                if (py <= edge) {
                    if (n % 5 == 0) 0xFFD9EAF2.toInt() else 0xFFF3FAFD.toInt()
                } else {
                    dirtPixel(n)
                }
            }
            TILE_STONE -> stonePixel(n, 0xFF7D7D7D.toInt())
            TILE_COBBLESTONE -> {
                val gridX = (px + (py / 4) * 2) % 6
                val gridY = py % 4
                if (gridX == 0 || gridY == 0) 0xFF4F4F4F.toInt()
                else stonePixel(n, 0xFF7D7D7D.toInt())
            }
            TILE_DEEPSLATE -> {
                val band = if (py % 4 == 0) 0.85f else 1.0f
                tint(stonePixel(n, 0xFF4B4B52.toInt()), band)
            }
            TILE_BEDROCK -> {
                when {
                    n < 60 -> 0xFF1A1A1A.toInt()
                    n < 140 -> 0xFF333333.toInt()
                    n < 210 -> 0xFF525252.toInt()
                    else -> 0xFF707070.toInt()
                }
            }
            TILE_SAND -> {
                val shades = intArrayOf(0xFFDFD29A.toInt(), 0xFFD5C68C.toInt(), 0xFFE6DA9F.toInt(), 0xFFCBB97B.toInt())
                shades[n % shades.size]
            }
            TILE_SANDSTONE_TOP -> tint(0xFFDFD29A.toInt(), 0.92f + (n % 5) * 0.03f)
            TILE_SANDSTONE_SIDE -> {
                when {
                    py in 0..2 -> 0xFFE6DA9F.toInt()
                    py == 3 || py == 9 -> 0xFFB8A262.toInt()
                    else -> tint(0xFFD9C789.toInt(), 0.92f + (n % 4) * 0.04f)
                }
            }
            TILE_GRAVEL -> {
                val shades = intArrayOf(0xFF847E7E.toInt(), 0xFF6B6565.toInt(), 0xFF9E9696.toInt(), 0xFF575252.toInt())
                shades[n % shades.size]
            }
            TILE_OAK_LOG_TOP -> logTopPixel(px, py, 0xFF6B5130.toInt(), 0xFFB8945F.toInt(), 0xFF9C7A49.toInt())
            TILE_OAK_LOG_SIDE -> {
                if (px % 3 == 0) 0xFF4B371E.toInt()
                else if ((px + py / 2) % 4 == 0) 0xFF5C4426.toInt()
                else 0xFF6B5130.toInt()
            }
            TILE_BIRCH_LOG_TOP -> logTopPixel(px, py, 0xFFD9D6CE.toInt(), 0xFFC8B27A.toInt(), 0xFFA6905A.toInt())
            TILE_BIRCH_LOG_SIDE -> {
                val spot = ((py == 3 || py == 4) && px in 2..6) ||
                    ((py == 9 || py == 10) && px in 9..14) ||
                    ((py == 13) && px in 4..8) ||
                    (px == 0 && py % 5 == 0)
                if (spot) 0xFF3E3D39.toInt() else if (n % 6 == 0) 0xFFC7C4BC.toInt() else 0xFFEAE7DF.toInt()
            }
            TILE_SPRUCE_LOG_TOP -> logTopPixel(px, py, 0xFF3E2916.toInt(), 0xFF7D5C3B.toInt(), 0xFF62452A.toInt())
            TILE_SPRUCE_LOG_SIDE -> {
                if (px % 3 == 0) 0xFF291A0D.toInt() else if (n % 4 == 0) 0xFF4D331B.toInt() else 0xFF3E2916.toInt()
            }
            TILE_OAK_PLANKS -> {
                val seamH = py % 4 == 0
                val seamV = (px == 0 && (py / 4) % 2 == 0) || (px == 8 && (py / 4) % 2 == 1)
                if (seamH || seamV) 0xFF72562D.toInt()
                else tint(0xFFA2824E.toInt(), 0.92f + ((px + py * 3) % 4) * 0.04f)
            }
            TILE_OAK_LEAVES -> leavesPixel(n, 0xFF3A7E28.toInt(), 0xFF285D1A.toInt(), 0xFF51A33B.toInt())
            TILE_BIRCH_LEAVES -> leavesPixel(n, 0xFF5D8E40.toInt(), 0xFF446D2D.toInt(), 0xFF79AD58.toInt())
            TILE_SPRUCE_LEAVES -> leavesPixel(n, 0xFF2E5434.toInt(), 0xFF1F3C24.toInt(), 0xFF42734A.toInt())
            TILE_WATER -> {
                val ripple = (px + py) % 5 == 0
                if (ripple) 0xBB4B80FA.toInt() else 0xAA265CE0.toInt()
            }
            TILE_LAVA -> {
                when {
                    n < 45 -> 0xFFFFEA00.toInt()
                    n < 140 -> 0xFFFF6A00.toInt()
                    else -> 0xFFD93600.toInt()
                }
            }
            TILE_COAL_ORE -> orePixel(px, py, n, 0xFF1A1A1A.toInt(), 0xFF383838.toInt())
            TILE_COPPER_ORE -> orePixel(px, py, n, 0xFFDA7148.toInt(), 0xFF47A688.toInt())
            TILE_IRON_ORE -> orePixel(px, py, n, 0xFFD8AF93.toInt(), 0xFFF2D4BE.toInt())
            TILE_GOLD_ORE -> orePixel(px, py, n, 0xFFFCEE4B.toInt(), 0xFFFFB703.toInt())
            TILE_REDSTONE_ORE -> orePixel(px, py, n, 0xFFE61919.toInt(), 0xFFFF7A7A.toInt())
            TILE_LAPIS_ORE -> orePixel(px, py, n, 0xFF1D47B8.toInt(), 0xFF4E82FA.toInt())
            TILE_DIAMOND_ORE -> orePixel(px, py, n, 0xFF3DE8E0.toInt(), 0xFFA6FFF9.toInt())
            TILE_EMERALD_ORE -> orePixel(px, py, n, 0xFF17DD62.toInt(), 0xFF9BFFBE.toInt())
            TILE_CRAFTING_TOP -> {
                val border = px == 0 || py == 0 || px == 15 || py == 15
                val gridLine = px == 5 || px == 10 || py == 5 || py == 10
                when {
                    border -> 0xFF6B4727.toInt()
                    gridLine -> 0xFF4D3118.toInt()
                    else -> tint(0xFFB58958.toInt(), 0.94f + (n % 3) * 0.04f)
                }
            }
            TILE_CRAFTING_SIDE -> {
                val frame = px == 0 || py == 0 || px == 15 || py == 15 || py == 3
                val saw = px in 3..6 && py in 6..12
                val hammer = px in 10..12 && py in 6..12
                when {
                    frame -> 0xFF6B4727.toInt()
                    saw || hammer -> 0xFFB0BEC5.toInt()
                    else -> 0xFF9F7143.toInt()
                }
            }
            TILE_FURNACE_TOP -> {
                val rim = px == 0 || py == 0 || px == 15 || py == 15
                if (rim) 0xFF555555.toInt() else stonePixel(n, 0xFF8A8A8A.toInt())
            }
            TILE_FURNACE_SIDE -> computePixel(px, py, n, TILE_COBBLESTONE)
            TILE_FURNACE_FRONT -> {
                val border = px == 0 || py == 0 || px == 15 || py == 15
                val upperSlot = px in 4..11 && py in 3..5
                val fireBox = px in 4..11 && py in 9..14
                val embers = px in 5..10 && py in 11..13
                when {
                    border -> 0xFF525252.toInt()
                    embers -> if ((px + py) % 2 == 0) 0xFFFF8C00.toInt() else 0xFFFFD000.toInt()
                    upperSlot || fireBox -> 0xFF222222.toInt()
                    else -> stonePixel(n, 0xFF7C7C7C.toInt())
                }
            }
            TILE_CHEST_TOP, TILE_CHEST_SIDE -> {
                val border = px == 0 || py == 0 || px == 15 || py == 15
                val seam = py == 5
                when {
                    border || seam -> 0xFF4A3112.toInt()
                    else -> tint(0xFFA07238.toInt(), 0.92f + (n % 4) * 0.03f)
                }
            }
            TILE_CHEST_FRONT -> {
                val border = px == 0 || py == 0 || px == 15 || py == 15
                val seam = py == 5
                val latch = px in 6..9 && py in 4..7
                when {
                    latch -> 0xFFD9DCE0.toInt()
                    border || seam -> 0xFF4A3112.toInt()
                    else -> tint(0xFFA07238.toInt(), 0.92f + (n % 4) * 0.03f)
                }
            }
            TILE_TORCH -> {
                when {
                    px in 6..9 && py in 1..4 -> if (px in 7..8 && py in 2..3) 0xFFFFFF99.toInt() else 0xFFFF9800.toInt()
                    px in 7..8 && py >= 5 -> 0xFF7A562E.toInt()
                    else -> 0xFF2E1E0F.toInt()
                }
            }
            TILE_GLASS -> {
                val frame = px == 0 || py == 0 || px == 15 || py == 15
                val glint = (px == 3 && py == 3) || (px == 4 && py == 2) || (px == 12 && py == 11) || (px == 11 && py == 12)
                when {
                    frame -> 0xDDA8E0FF.toInt()
                    glint -> 0xEEFFFFFF.toInt()
                    else -> 0x33A8E0FF.toInt()
                }
            }
            TILE_BRICKS -> {
                val mortarH = py % 4 == 0
                val offset = if ((py / 4) % 2 == 0) 0 else 4
                val mortarV = (px + offset) % 8 == 0
                if (mortarH || mortarV) 0xFFB8B3AA.toInt() else tint(0xFF9B4B3B.toInt(), 0.9f + (n % 5) * 0.04f)
            }
            TILE_BOOKSHELF -> {
                if (py in 0..1 || py in 7..8 || py in 14..15) {
                    tint(0xFFA2824E.toInt(), 0.92f + (n % 3) * 0.04f)
                } else {
                    val bookPalette = intArrayOf(0xFFD14B3E.toInt(), 0xFF3E6FD1.toInt(), 0xFF4CAF50.toInt(), 0xFFE6B83E.toInt(), 0xFF8E44AD.toInt())
                    if (px == 0 || px == 15) 0xFF72562D.toInt()
                    else if (py == 2 || py == 9) 0xFF2B1C0E.toInt()
                    else bookPalette[(px / 2 + py / 7) % bookPalette.size]
                }
            }
            TILE_TNT_TOP -> {
                val fuse = px in 7..8 && py in 7..8
                when {
                    fuse -> 0xFF212121.toInt()
                    px in 3..12 && py in 3..12 && ((px + py) % 2 == 0) -> 0xFF383838.toInt()
                    else -> 0xFFDB3527.toInt()
                }
            }
            TILE_TNT_SIDE -> {
                when {
                    py in 5..10 -> {
                        val isT1 = (py == 6 && px in 2..4) || (px == 3 && py in 6..9)
                        val isN = (px == 6 && py in 6..9) || (px == 9 && py in 6..9) || (px == 7 && py == 7) || (px == 8 && py == 8)
                        val isT2 = (py == 6 && px in 11..13) || (px == 12 && py in 6..9)
                        if (isT1 || isN || isT2) 0xFF1A1A1A.toInt() else 0xFFECECEC.toInt()
                    }
                    px % 2 == 0 -> 0xFFDB3527.toInt()
                    else -> 0xFFB8261A.toInt()
                }
            }
            TILE_OBSIDIAN -> {
                when {
                    n < 40 -> 0xFF5B3B8C.toInt()
                    n < 120 -> 0xFF2C1E45.toInt()
                    else -> 0xFF140D22.toInt()
                }
            }
            TILE_WOOL_WHITE -> tint(0xFFEAEAEA.toInt(), 0.92f + (n % 4) * 0.03f)
            TILE_SNOW_BLOCK -> tint(0xFFF2F8FC.toInt(), 0.94f + (n % 4) * 0.02f)
            TILE_ICE -> {
                val streak = (px + py == 9) || (px + py == 19)
                if (streak) 0xDDE0F4FF.toInt() else 0xBB7DC2FF.toInt()
            }
            TILE_CACTUS_TOP -> {
                val border = px == 0 || py == 0 || px == 15 || py == 15
                if (border) 0xFF1E591A.toInt() else 0xFF429E3B.toInt()
            }
            TILE_CACTUS_SIDE -> {
                val spine = (px % 4 == 1 && py % 5 == 2)
                when {
                    spine -> 0xFF163D13.toInt()
                    px % 3 == 0 -> 0xFF21611C.toInt()
                    else -> 0xFF2D7D28.toInt()
                }
            }
            TILE_PUMPKIN_SIDE -> {
                if (px % 4 == 0) 0xFF9E530B.toInt() else 0xFFD47B19.toInt()
            }
            TILE_PUMPKIN_FACE -> {
                val leftEye = px in 3..5 && py in 4..6
                val rightEye = px in 10..12 && py in 4..6
                val mouth = (py in 10..12 && px in 3..12 && (px % 2 == 1 || py == 11))
                when {
                    leftEye || rightEye || mouth -> 0xFFFFE566.toInt()
                    px % 4 == 0 -> 0xFF9E530B.toInt()
                    else -> 0xFFD47B19.toInt()
                }
            }
            TILE_NETHERRACK -> {
                when {
                    n < 60 -> 0xFF4A1616.toInt()
                    n < 150 -> 0xFF6E2929.toInt()
                    else -> 0xFF8C3B3B.toInt()
                }
            }
            TILE_GLOWSTONE -> {
                when {
                    n < 55 -> 0xFFB87F24.toInt()
                    n < 160 -> 0xFFF6C35A.toInt()
                    else -> 0xFFFFF5B8.toInt()
                }
            }
            TILE_END_STONE -> {
                when {
                    n < 65 -> 0xFFC2C482.toInt()
                    n < 180 -> 0xFFDEE09C.toInt()
                    else -> 0xFFF0F2BE.toInt()
                }
            }
            TILE_STEEL_PLATING -> {
                val border = px == 0 || py == 0 || px == 15 || py == 15
                if (border) 0xFFB0B0B0.toInt() else tint(0xFFE0E0E0.toInt(), 0.94f + (n % 3) * 0.03f)
            }
            TILE_LAUNCHPAD -> {
                val ring = px in 2..13 && py in 2..13 && (px == 2 || px == 13 || py == 2 || py == 13)
                val center = px in 6..9 && py in 6..9
                when {
                    center -> 0xFF9D4EDD.toInt()
                    ring -> 0xFF00E5FF.toInt()
                    else -> 0xFF1F1630.toInt()
                }
            }
            TILE_LUNAR_REGOLITH -> stonePixel(n, 0xFF8C929E.toInt())
            TILE_TITANIUM_ORE -> orePixel(px, py, n, 0xFFCBD5E1.toInt(), 0xFF38BDF8.toInt())
            TILE_HELIUM_CRYSTAL -> orePixel(px, py, n, 0xFF9D4EDD.toInt(), 0xFF00E5FF.toInt())
            TILE_RED_SAND -> tint(0xFFB54A33.toInt(), 0.90f + (n % 5) * 0.04f)
            TILE_MARTIAN_ROCK -> tint(0xFF9E4B35.toInt(), 0.88f + (n % 4) * 0.05f)
            TILE_SOLAR_STONE -> {
                val crack = (px + py * 2) % 7 == 0
                if (crack) 0xFFFF9100.toInt() else 0xFF4A180D.toInt()
            }
            TILE_SOLAR_CORE -> orePixel(px, py, n, 0xFFFFEA00.toInt(), 0xFFFFFFFF.toInt())
            TILE_TROPHY -> {
                val star = (px == 7 || px == 8 || py == 7 || py == 8) && px in 3..12 && py in 3..12
                if (star) 0xFFFFB703.toInt() else 0xFF5B21B6.toInt()
            }
            TILE_REDSTONE_WIRE_OFF -> {
                val cross = px in 6..9 || py in 6..9
                val core = px in 5..10 && py in 5..10
                when {
                    core -> if (n % 3 == 0) 0xFF9E1C1C.toInt() else 0xFF6B0F0F.toInt()
                    cross -> if ((px + py) % 2 == 0) 0xFF7A1212.toInt() else 0xFF540B0B.toInt()
                    else -> 0xFF2B1212.toInt()
                }
            }
            TILE_REDSTONE_WIRE_ON -> {
                val cross = px in 6..9 || py in 6..9
                val core = px in 5..10 && py in 5..10
                when {
                    core -> if (n % 2 == 0) 0xFFFF7A33.toInt() else 0xFFFF1A1A.toInt()
                    cross -> if ((px + py) % 2 == 0) 0xFFFF3B1F.toInt() else 0xFFE60000.toInt()
                    else -> 0xFF5E0D0D.toInt()
                }
            }
            TILE_REDSTONE_TORCH -> {
                when {
                    px in 6..9 && py in 1..4 -> if (px in 7..8 && py in 2..3) 0xFFFFCCCC.toInt() else 0xFFFF2222.toInt()
                    px in 7..8 && py >= 5 -> 0xFF7A562E.toInt()
                    else -> 0xFF2E1E0F.toInt()
                }
            }
            TILE_LEVER_OFF -> {
                val base = py >= 11 && px in 3..12
                val stick = px in 6..9 && py in 3..10
                when {
                    stick -> 0xFF8C6239.toInt()
                    base -> stonePixel(n, 0xFF6B6B6B.toInt())
                    else -> 0xFF282828.toInt()
                }
            }
            TILE_LEVER_ON -> {
                val base = py >= 11 && px in 3..12
                val tip = px in 6..9 && py in 2..4
                val stick = px in 6..9 && py in 5..10
                when {
                    tip -> 0xFFFF2A2A.toInt()
                    stick -> 0xFF8C6239.toInt()
                    base -> stonePixel(n, 0xFF6B6B6B.toInt())
                    else -> 0xFF331515.toInt()
                }
            }
            TILE_LAMP_OFF -> {
                val frame = px == 0 || py == 0 || px == 15 || py == 15 || ((px == 4 || px == 11) && (py == 4 || py == 11))
                when {
                    frame -> 0xFF382312.toInt()
                    (px + py) % 3 == 0 -> 0xFF785129.toInt()
                    else -> 0xFF54391D.toInt()
                }
            }
            TILE_LAMP_ON -> {
                val frame = px == 0 || py == 0 || px == 15 || py == 15
                val center = px in 4..11 && py in 4..11
                when {
                    frame -> 0xFF9E6B24.toInt()
                    center -> if ((px + py) % 2 == 0) 0xFFFFFFCC.toInt() else 0xFFFFEE88.toInt()
                    else -> 0xFFFFB703.toInt()
                }
            }
            TILE_PISTON_SIDE -> {
                val rim = py in 0..3
                val seam = py == 4
                val redCore = px in 6..9 && py in 9..12
                when {
                    rim -> tint(0xFFA2824E.toInt(), 0.92f + (n % 3) * 0.04f)
                    seam -> 0xFF383838.toInt()
                    redCore -> 0xFFE61919.toInt()
                    else -> stonePixel(n, 0xFF7D7D7D.toInt())
                }
            }
            TILE_PISTON_TOP -> {
                val border = px == 0 || py == 0 || px == 15 || py == 15
                val inner = px in 5..10 && py in 5..10
                when {
                    border -> 0xFF6B4E24.toInt()
                    inner -> 0xFF916C38.toInt()
                    else -> tint(0xFFB58958.toInt(), 0.94f + (n % 3) * 0.03f)
                }
            }
            TILE_PISTON_HEAD -> {
                val shaft = py > 4 && px in 5..10
                val plate = py <= 4
                when {
                    plate -> 0xFFA2824E.toInt()
                    shaft -> 0xFFB0BEC5.toInt()
                    else -> 0xFF525866.toInt()
                }
            }
            TILE_DISPENSER_FRONT -> {
                val border = px == 0 || py == 0 || px == 15 || py == 15
                val muzzle = px in 5..10 && py in 4..9
                val innerGlow = px in 7..8 && py in 6..7
                val vent = px in 6..9 && py in 12..13
                when {
                    innerGlow -> 0xFFFF2A2A.toInt()
                    muzzle || vent -> 0xFF1A1C22.toInt()
                    border -> 0xFF454852.toInt()
                    else -> stonePixel(n, 0xFF727682.toInt())
                }
            }
            TILE_UPGRADE_FORGE_TOP -> {
                val border = px == 0 || py == 0 || px == 15 || py == 15
                val rune = (px in 3..12 && (py == 3 || py == 12)) || (py in 3..12 && (px == 3 || px == 12))
                val core = px in 6..9 && py in 6..9
                when {
                    core -> 0xFF00E5FF.toInt()
                    rune -> 0xFFFFD60A.toInt()
                    border -> 0xFF1A132B.toInt()
                    else -> 0xFF2B2240.toInt()
                }
            }
            TILE_UPGRADE_FORGE_SIDE -> {
                val topCap = py <= 3
                val trim = py == 4 || px == 0 || px == 15
                val sigil = px in 6..9 && py in 8..11
                when {
                    topCap -> 0xFF3E3556.toInt()
                    trim -> 0xFFFFD60A.toInt()
                    sigil -> 0xFF00E5FF.toInt()
                    else -> 0xFF1E1730.toInt()
                }
            }
            else -> 0xFFFF00FF.toInt()
        }
    }

    private fun dirtPixel(n: Int): Int {
        val shades = intArrayOf(0xFF866043.toInt(), 0xFF78543A.toInt(), 0xFF6B4930.toInt(), 0xFF997051.toInt())
        return shades[n % shades.size]
    }

    private fun stonePixel(n: Int, base: Int): Int {
        val f = 0.86f + (n % 6) * 0.05f
        return tint(base, f)
    }

    private fun leavesPixel(n: Int, p: Int, s: Int, a: Int): Int {
        return when {
            n < 75 -> s
            n < 185 -> p
            else -> a
        }
    }

    private fun logTopPixel(px: Int, py: Int, bark: Int, wood: Int, ring: Int): Int {
        val dx = kotlin.math.abs(px - 7.5f)
        val dy = kotlin.math.abs(py - 7.5f)
        val d = maxOf(dx, dy)
        return when {
            d > 6.5f -> bark
            d in 3.5f..4.6f -> ring
            else -> wood
        }
    }

    private fun orePixel(px: Int, py: Int, n: Int, vein: Int, sparkle: Int): Int {
        val hitVein = (px in 3..5 && py in 3..5) ||
            (px in 10..12 && py in 4..6) ||
            (px in 5..7 && py in 10..12) ||
            (px in 11..13 && py in 10..11)
        val hitSparkle = (px == 4 && py == 4) || (px == 11 && py == 5) || (px == 6 && py == 11)
        return when {
            hitSparkle -> sparkle
            hitVein -> vein
            else -> stonePixel(n, 0xFF7A7A7A.toInt())
        }
    }

    private fun tint(argb: Int, factor: Float): Int {
        val a = Color.alpha(argb)
        val r = (Color.red(argb) * factor).toInt().coerceIn(0, 255)
        val g = (Color.green(argb) * factor).toInt().coerceIn(0, 255)
        val b = (Color.blue(argb) * factor).toInt().coerceIn(0, 255)
        return Color.argb(a, r, g, b)
    }
}
