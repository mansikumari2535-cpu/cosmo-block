package com.example.ui

import com.example.argbColor
import com.example.colorAlpha
import com.example.colorBlue
import com.example.colorGreen
import com.example.colorRed
import com.example.data.ArmorSlot
import com.example.data.BlockType
import com.example.data.GameCatalog
import com.example.data.GameItem
import com.example.data.ItemCategory
import com.example.data.ToolType
import com.example.engine.VoxelTextureAtlas
import kotlin.math.abs

object ItemIconPixels {
    const val ATLAS_WIDTH = 256
    const val ATLAS_HEIGHT = 256
    const val TILE_SIZE = 16
    const val TILES_PER_ROW = 16

    data class ItemUvRect(val u0: Float, val v0: Float, val u1: Float, val v1: Float)

    private val itemIndexMap: Map<String, Int> by lazy {
        val map = LinkedHashMap<String, Int>(GameCatalog.items.size * 2)
        GameCatalog.items.forEachIndexed { idx, item ->
            if (idx < TILES_PER_ROW * TILES_PER_ROW) {
                map[item.id] = idx
            }
        }
        map
    }

    fun getItemTileIndex(itemId: String): Int = itemIndexMap[itemId] ?: 0

    fun getItemTileRect(itemId: String): ItemUvRect {
        val idx = getItemTileIndex(itemId)
        val col = idx % TILES_PER_ROW
        val row = idx / TILES_PER_ROW
        val uStep = TILE_SIZE.toFloat() / ATLAS_WIDTH.toFloat()
        val vStep = TILE_SIZE.toFloat() / ATLAS_HEIGHT.toFloat()
        val padU = 0.08f / ATLAS_WIDTH.toFloat()
        val padV = 0.08f / ATLAS_HEIGHT.toFloat()
        return ItemUvRect(
            u0 = col * uStep + padU,
            v0 = row * vStep + padV,
            u1 = (col + 1) * uStep - padU,
            v1 = (row + 1) * vStep - padV
        )
    }

    fun buildItemAtlasArgbPixels(): IntArray {
        val pixels = IntArray(ATLAS_WIDTH * ATLAS_HEIGHT) { 0x00000000 }
        GameCatalog.items.forEachIndexed { idx, item ->
            if (idx >= TILES_PER_ROW * TILES_PER_ROW) return@forEachIndexed
            val tileX = (idx % TILES_PER_ROW) * TILE_SIZE
            val tileY = (idx / TILES_PER_ROW) * TILE_SIZE
            val bt = item.blockType
            val tile = if (bt != null && bt != BlockType.REDSTONE_WIRE && bt != BlockType.COPPER_ORE) {
                VoxelTextureAtlas.createBlockPreviewArgbPixels(bt)
            } else {
                paintItemIconPixels(item.id)
            }
            for (y in 0 until TILE_SIZE) {
                val dstRow = (tileY + y) * ATLAS_WIDTH + tileX
                val srcRow = y * TILE_SIZE
                for (x in 0 until TILE_SIZE) {
                    pixels[dstRow + x] = tile[srcRow + x]
                }
            }
        }
        return pixels
    }

    fun buildItemAtlasRgbaBytes(): ByteArray {
        val argb = buildItemAtlasArgbPixels()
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

    fun paintItemIconPixels(itemId: String): IntArray {
        val pixels = IntArray(16 * 16) { 0x00000000 }
        val item = GameCatalog.getItem(itemId) ?: return pixels

        val bt = item.blockType
        if (bt != null && item.id != "REDSTONE" && item.id != "COPPER_ORE") {
            return VoxelTextureAtlas.createBlockPreviewArgbPixels(bt)
        }

        val main = item.colorArgb
        val dark = shade(main, 0.70f)
        val deeper = shade(main, 0.50f)
        val light = shade(main, 1.26f)
        val outline = 0xFF14171E.toInt()
        val wood = 0xFF8C6239.toInt()
        val woodLight = 0xFFA87A4C.toInt()
        val woodDark = 0xFF54391D.toInt()

        fun px(x: Int, y: Int, c: Int) {
            if (x in 0..15 && y in 0..15) {
                pixels[y * 16 + x] = c
            }
        }

        fun drawHandle(fromIdx: Int = 2, toIdx: Int = 9, col: Int = wood, colDark: Int = woodDark) {
            for (i in fromIdx..toIdx) {
                px(i, 15 - i, col)
                px(i, 14 - i, colDark)
            }
        }

        when {
            item.id == "STICK" -> {
                drawHandle(2, 13, woodLight, woodDark)
                px(2, 13, woodDark)
                px(13, 2, woodLight)
            }
            item.id == "BLAZE_ROD" -> {
                drawHandle(2, 13, 0xFFFFB703.toInt(), 0xFFFF6D00.toInt())
                for (i in 4..12 step 2) {
                    px(i - 1, 14 - i, 0xFFFFF2A6.toInt())
                    px(i + 1, 15 - i, 0xFFFF6D00.toInt())
                }
            }
            item.id == "FLINT_STEEL" -> {
                for (x in 4..11) for (y in 4..11) {
                    if (x == 4 || x == 11 || y == 4 || y == 11) {
                        px(x, y, 0xFFD0D6DE.toInt())
                    } else if (x == 5 || y == 5) {
                        px(x, y, 0xFF94A3B8.toInt())
                    }
                }
                px(4, 10, 0xFF333842.toInt()); px(5, 11, 0xFF333842.toInt()); px(6, 11, 0xFF1E222A.toInt())
                px(9, 5, 0xFFFF9100.toInt()); px(10, 6, 0xFFFFEA00.toInt()); px(11, 4, 0xFFFFD600.toInt())
            }
            item.toolType == ToolType.PICKAXE -> {
                drawHandle(2, 10)
                val headCoords = listOf(
                    5 to 2, 6 to 2, 7 to 2, 8 to 2, 9 to 2, 10 to 3,
                    11 to 4, 12 to 5, 12 to 6, 12 to 7, 12 to 8, 11 to 9,
                    10 to 4, 11 to 5, 9 to 3, 11 to 6
                )
                for ((hx, hy) in headCoords) px(hx, hy, main)
                px(6, 2, light); px(7, 2, light); px(10, 3, light)
                px(11, 8, dark); px(12, 7, dark); px(5, 2, dark)
            }
            item.toolType == ToolType.AXE -> {
                drawHandle(2, 11)
                for (x in 7..12) for (y in 2..6) px(x, y, main)
                for (x in 9..13) for (y in 4..8) px(x, y, main)
                px(12, 3, light); px(13, 5, light)
                px(12, 7, dark); px(9, 8, dark)
            }
            item.toolType == ToolType.SHOVEL -> {
                drawHandle(2, 9)
                for (x in 9..13) for (y in 2..6) px(x, y, main)
                px(12, 3, light); px(13, 2, light)
                px(10, 5, dark); px(9, 6, dark)
            }
            item.id == "weapon_foam_mallet" -> {
                drawHandle(2, 8, woodLight, woodDark)
                // Oversized cartoon red/yellow striped mallet head
                for (x in 6..13) for (y in 2..8) {
                    val corner = (x == 6 || x == 13) && (y == 2 || y == 8)
                    if (!corner) {
                        val stripe = (x - y) in -1..1
                        px(x, y, if (stripe) 0xFFFACC15.toInt() else if (y == 2 || x == 6) light else if (y == 8 || x == 13) dark else main)
                    }
                }
            }
            item.toolType == ToolType.BATON -> {
                px(2, 13, 0xFF1E293B.toInt()); px(3, 12, 0xFF334155.toInt()); px(4, 11, 0xFF475569.toInt())
                px(4, 10, 0xFF94A3B8.toInt()); px(5, 11, 0xFF94A3B8.toInt())
                for (i in 5..12) {
                    px(i, 15 - i, 0xFFCBD5E1.toInt())
                    px(i - 1, 15 - i, light)
                }
                px(12, 3, main); px(13, 2, 0xFFE0F2FE.toInt()); px(11, 2, main); px(13, 4, main)
            }
            item.toolType == ToolType.BLASTER -> {
                val frame = 0xFF334155.toInt()
                val frameDark = 0xFF1E293B.toInt()
                // Angled grip
                for (y in 8..13) {
                    val gx = 3 + ((13 - y) / 3)
                    px(gx, y, frameDark); px(gx + 1, y, frame)
                }
                // Receiver & barrel
                for (x in 2..13) for (y in 5..8) {
                    val top = y == 5
                    val bot = y == 8
                    px(x, y, if (top) light else if (bot) frameDark else if (x in 5..9 && y in 6..7) main else frame)
                }
                // Glowing muzzle & energy cell
                px(14, 6, 0xFFFFFFFF.toInt()); px(14, 7, main)
                px(6, 6, 0xFFFFFFFF.toInt()); px(7, 6, light)
            }
            item.id == "throw_fizz_bottle" || item.id == "throw_potion_bottle" -> {
                val cap = 0xFFDC2626.toInt()
                val glass = 0xFFE2E8F0.toInt()
                val glassShade = 0xFF94A3B8.toInt()
                // Bottle cap & neck
                px(7, 2, cap); px(8, 2, cap)
                px(7, 3, glassShade); px(8, 3, glass)
                px(7, 4, glass); px(8, 4, glassShade)
                px(6, 5, glass); px(7, 5, light); px(8, 5, main); px(9, 5, glassShade)
                // Bottle body with liquid & shine
                for (y in 6..13) {
                    for (x in 5..10) {
                        val border = x == 5 || x == 10 || y == 13
                        val color = when {
                            border -> if (x == 10 || y == 13) glassShade else glass
                            x == 6 && y in 7..11 -> light
                            y >= 8 -> main
                            else -> 0xFFF8FAFC.toInt()
                        }
                        px(x, y, color)
                    }
                }
            }
            item.id == "throw_smooth_stone" -> {
                val stoneLight = 0xFFCBD5E1.toInt()
                val stoneMid = 0xFF94A3B8.toInt()
                val stoneDark = 0xFF475569.toInt()
                for (x in 3..12) for (y in 4..11) {
                    val d = ((x - 7.5f) * (x - 7.5f)) / 24f + ((y - 7.5f) * (y - 7.5f)) / 14f
                    if (d <= 1.0f) {
                        px(x, y, if (x <= 6 && y <= 6) stoneLight else if (d > 0.72f || y >= 10) stoneDark else stoneMid)
                    }
                }
            }
            item.id == "throw_plasma_orb" -> {
                for (x in 3..12) for (y in 3..12) {
                    val d2 = (x - 7.5f) * (x - 7.5f) + (y - 7.5f) * (y - 7.5f)
                    if (d2 <= 21f) {
                        px(x, y, if (d2 <= 4.5f) 0xFFFFFFFF.toInt() else if (d2 >= 15f) dark else main)
                    }
                }
            }
            item.id == "PLASMA_CELL" || item.id == "ION_CELL" || item.id == "STAR_CHARGE" -> {
                val casing = 0xFF334155.toInt()
                val casingLight = 0xFF64748B.toInt()
                px(7, 2, casingLight); px(8, 2, casingLight)
                for (x in 4..11) for (y in 3..13) {
                    val rim = x == 4 || x == 11 || y == 3 || y == 13
                    val core = x in 6..9 && y in 6..10
                    px(x, y, when {
                        rim -> casing
                        core -> if (x == 7 && y in 7..8) 0xFFFFFFFF.toInt() else main
                        else -> casingLight
                    })
                }
            }
            item.id == "MED_SPRAY" -> {
                val body = 0xFFF8FAFC.toInt()
                val rim = 0xFF64748B.toInt()
                px(7, 2, 0xFF0F172A.toInt()); px(8, 2, 0xFF10B981.toInt()); px(9, 2, 0xFF10B981.toInt())
                px(7, 3, rim); px(8, 3, rim)
                for (x in 4..11) for (y in 4..13) {
                    val border = x == 4 || x == 11 || y == 4 || y == 13
                    val cross = (x in 7..8 && y in 6..11) || (y in 8..9 && x in 5..10)
                    px(x, y, if (border) rim else if (cross) 0xFF10B981.toInt() else body)
                }
            }
            item.toolType == ToolType.SWORD -> {
                px(2, 13, woodDark); px(3, 12, wood)
                px(3, 9, dark); px(4, 10, main); px(5, 11, main); px(6, 12, dark)
                for (i in 5..13) {
                    px(i, 15 - i, main)
                    px(i - 1, 15 - i, light)
                    px(i, 16 - i, dark)
                }
                px(13, 2, light)
            }
            item.armorSlot == ArmorSlot.HELMET -> {
                for (x in 3..12) for (y in 3..10) {
                    if (y < 7 || x <= 5 || x >= 10) {
                        px(x, y, if (y == 3 || x == 3 || x == 12) dark else main)
                    }
                }
                px(5, 4, light); px(6, 4, light); px(7, 4, light)
            }
            item.armorSlot == ArmorSlot.CHESTPLATE -> {
                for (x in 2..13) for (y in 2..13) {
                    val shoulder = y in 2..6
                    val torso = x in 4..11 && y in 4..13
                    val neck = x in 6..9 && y in 2..3
                    if ((shoulder || torso) && !neck) {
                        px(x, y, if (x == 2 || x == 13 || y == 13) dark else main)
                    }
                }
                px(5, 6, light); px(10, 6, light)
            }
            item.category == ItemCategory.SUIT -> {
                for (x in 2..13) for (y in 2..13) {
                    val shoulder = y in 2..6
                    val torso = x in 4..11 && y in 4..13
                    val neck = x in 6..9 && y in 2..3
                    if ((shoulder || torso) && !neck) {
                        px(x, y, if (x == 2 || x == 13 || y == 13) dark else main)
                    }
                }
                // Visor / Reactor core stripes
                px(5, 6, light); px(10, 6, light)
                px(7, 7, 0xFF00E5FF.toInt()); px(8, 7, 0xFF00E5FF.toInt())
                px(7, 8, 0xFF38BDF8.toInt()); px(8, 8, 0xFF38BDF8.toInt())
                px(4, 10, deeper); px(11, 10, deeper)
            }
            item.armorSlot == ArmorSlot.LEGGINGS -> {
                for (x in 4..11) for (y in 2..5) px(x, y, main)
                for (y in 6..13) {
                    px(4, y, dark); px(5, y, main); px(6, y, main)
                    px(9, y, main); px(10, y, main); px(11, y, dark)
                }
                px(6, 3, light); px(9, 3, light)
            }
            item.armorSlot == ArmorSlot.BOOTS -> {
                for (y in 7..13) {
                    px(3, y, main); px(4, y, main); px(5, y, dark)
                    px(10, y, main); px(11, y, main); px(12, y, dark)
                }
                for (x in 2..5) px(x, 13, dark)
                for (x in 10..13) px(x, 13, dark)
            }
            item.id == "COAL" -> {
                for (x in 4..11) for (y in 4..11) {
                    val d = abs(x - 7.5f) + abs(y - 7.5f)
                    if (d <= 5.2f) {
                        px(x, y, if (d < 2.2f) 0xFF4B4E58.toInt() else if (d > 3.8f) 0xFF141519.toInt() else 0xFF2B2D33.toInt())
                    }
                }
            }
            item.id == "IRON_INGOT" || item.id == "GOLD_INGOT" || item.id == "COPPER_INGOT" -> {
                for (y in 5..10) {
                    val shift = (7 - y) / 2
                    for (x in (3 + shift)..(11 + shift)) {
                        val edge = y == 5 || y == 10 || x == 3 + shift || x == 11 + shift
                        px(x, y, if (y <= 6 && !edge) light else if (y >= 9 || edge) dark else main)
                    }
                }
            }
            item.id == "RAW_IRON" || item.id == "RAW_GOLD" || item.id == "COPPER_ORE" -> {
                val rock = 0xFF6B6560.toInt()
                val rockDark = 0xFF48433F.toInt()
                for (x in 3..12) for (y in 4..12) {
                    val d = abs(x - 7.5f) + abs(y - 7.5f)
                    if (d <= 5.5f) {
                        val isNugget = ((x in 5..7 && y in 5..7) || (x in 8..11 && y in 7..10) || (x in 4..6 && y in 9..11))
                        px(x, y, if (isNugget) (if (y % 2 == 0) light else main) else if (d > 4.2f) rockDark else rock)
                    }
                }
            }
            item.id == "DIAMOND" || item.id == "EMERALD" -> {
                for (y in 2..13) {
                    val half = if (y <= 7) (y - 1).coerceAtMost(5) else (14 - y).coerceAtMost(5)
                    for (x in (7 - half)..(8 + half)) {
                        px(x, y, if (x <= 6 && y <= 6) light else if (y > 9 || x == 7 - half || x == 8 + half) dark else main)
                    }
                }
                px(6, 5, 0xFFFFFFFF.toInt())
            }
            item.id == "LAPIS" -> {
                for (x in 4..11) for (y in 3..12) {
                    val d = abs(x - 7.5f) + abs(y - 7.5f)
                    if (d <= 5.6f) {
                        px(x, y, if ((x + y) % 3 == 0) 0xFF5A9BFF.toInt() else if (d > 4.2f) dark else main)
                    }
                }
            }
            item.id == "REDSTONE" -> {
                val glow = 0xFFFF7A7A.toInt()
                val dustCoords = listOf(
                    6 to 5, 7 to 5, 8 to 5,
                    5 to 6, 6 to 6, 7 to 6, 8 to 6, 9 to 6,
                    4 to 7, 5 to 7, 6 to 7, 7 to 7, 8 to 7, 9 to 7, 10 to 7,
                    4 to 8, 5 to 8, 6 to 8, 7 to 8, 8 to 8, 9 to 8, 10 to 8,
                    5 to 9, 6 to 9, 7 to 9, 8 to 9, 9 to 9, 10 to 9,
                    3 to 10, 5 to 10, 6 to 10, 7 to 10, 8 to 10, 11 to 10,
                    6 to 11, 8 to 11, 10 to 11
                )
                for ((dx, dy) in dustCoords) {
                    px(dx, dy, if (dy <= 6 || (dx + dy) % 4 == 0) glow else if (dy >= 10) dark else main)
                }
            }
            item.id == "BLAZE_POWDER" || item.id == "GUNPOWDER" -> {
                for (x in 4..11) for (y in 5..12) {
                    val d = abs(x - 7.5f) * 0.8f + abs(y - 9.0f)
                    if (d <= 4.4f) {
                        px(x, y, if ((x * 3 + y) % 5 == 0) light else if (y >= 11) dark else main)
                    }
                }
                px(5, 4, light); px(9, 4, main)
            }
            item.id == "LEATHER" -> {
                for (x in 3..12) for (y in 3..12) {
                    val cutout = (x <= 4 && y <= 4) || (x >= 11 && y <= 4) || (x in 7..8 && y >= 11)
                    if (!cutout) {
                        px(x, y, if (x == 3 || y == 3 || x == 12 || y == 12) dark else if (y in 4..6) light else main)
                    }
                }
            }
            item.id == "STRING" -> {
                for (y in 3..12) {
                    px(6, y, 0xFFE2E8F0.toInt())
                    px(9, y, 0xFFCBD5E1.toInt())
                }
                for (x in 5..10) {
                    px(x, 4, 0xFFFFFFFF.toInt())
                    px(x, 7, 0xFFE2E8F0.toInt())
                    px(x, 11, 0xFFCBD5E1.toInt())
                }
            }
            item.id == "ENDER_PEARL" || item.id == "EYE_OF_ENDER" -> {
                for (x in 3..12) for (y in 3..12) {
                    val d2 = (x - 7.5f) * (x - 7.5f) + (y - 7.5f) * (y - 7.5f)
                    if (d2 <= 22f) {
                        val rim = d2 >= 16f
                        px(x, y, if (rim) 0xFF042F2E.toInt() else if (x <= 6 && y <= 6) light else main)
                    }
                }
                if (item.id == "EYE_OF_ENDER") {
                    for (y in 5..10) px(7, y, 0xFF0A0A0C.toInt())
                    px(8, 6, 0xFFFDE047.toInt()); px(8, 8, 0xFF10B981.toInt())
                } else {
                    px(5, 5, 0xFF99F6E4.toInt()); px(6, 5, 0xFF5EEAD4.toInt())
                }
            }
            item.id == "ENERGY_CORE" -> {
                for (x in 4..11) for (y in 4..11) {
                    val ring = x == 4 || x == 11 || y == 4 || y == 11
                    px(x, y, if (ring) 0xFF334155.toInt() else if (x in 6..9 && y in 6..9) 0xFFE0F7FA.toInt() else 0xFF00E5FF.toInt())
                }
                px(7, 7, 0xFFFFFFFF.toInt()); px(8, 8, 0xFFFFFFFF.toInt())
            }
            item.id == "NETHER_STAR" -> {
                // Radiant 4-point Nether Star sprite with cyan-white core & violet aura outline
                for (x in 1..14) for (y in 1..14) {
                    val dx = abs(x - 7.5f)
                    val dy = abs(y - 7.5f)
                    val starDist = (dx + dy * 0.42f).coerceAtMost(dy + dx * 0.42f)
                    val diamondDist = dx + dy
                    if (diamondDist <= 3.6f || starDist <= 2.3f) {
                        val color = when {
                            dx <= 1.6f && dy <= 1.6f -> 0xFFFFFFFF.toInt()
                            diamondDist <= 3.0f -> 0xFFE0FFFF.toInt()
                            starDist <= 1.6f -> 0xFFC084FC.toInt()
                            else -> 0xFF7C3AED.toInt()
                        }
                        px(x, y, color)
                    }
                }
            }
            item.id == "APPLE" || item.id == "GOLDEN_APPLE" -> {
                px(7, 2, wood); px(8, 3, wood)
                px(9, 2, 0xFF4CAF50.toInt())
                for (x in 4..11) for (y in 4..12) {
                    if (!((x == 4 || x == 11) && (y == 4 || y == 12)) && !(x in 7..8 && y == 4)) {
                        px(x, y, if (x in 5..6 && y in 5..6) light else if (y >= 11) dark else main)
                    }
                }
            }
            item.category == ItemCategory.FOOD -> {
                for (x in 3..12) for (y in 5..11) {
                    if (!(x == 3 && y == 5) && !(x == 12 && y == 11)) {
                        px(x, y, if (y == 5 || x == 4) light else if (y == 11 || x == 12) dark else main)
                    }
                }
                px(12, 5, 0xFFEAE5D5.toInt()); px(13, 4, 0xFFEAE5D5.toInt())
            }
            else -> {
                for (x in 4..11) for (y in 4..11) {
                    val d = abs(x - 7.5f) + abs(y - 7.5f)
                    if (d <= 5.2f) {
                        px(x, y, if (d < 2.2f) light else if (d > 4.0f) dark else main)
                    }
                }
            }
        }

        // Subtle crisp perimeter bevel
        for (i in pixels.indices) {
            if (pixels[i] == outline) continue
        }
        return pixels
    }

    fun paintItemIconRgbaBytes(itemId: String): ByteArray {
        val argb = paintItemIconPixels(itemId)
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

    private fun shade(argb: Int, factor: Float): Int {
        val a = colorAlpha(argb)
        val r = (colorRed(argb) * factor).toInt().coerceIn(0, 255)
        val g = (colorGreen(argb) * factor).toInt().coerceIn(0, 255)
        val b = (colorBlue(argb) * factor).toInt().coerceIn(0, 255)
        return argbColor(a, r, g, b)
    }
}
