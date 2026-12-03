package com.example.ui

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import com.example.data.ArmorSlot
import com.example.data.GameCatalog
import com.example.data.GameItem
import com.example.data.ItemCategory
import com.example.data.ToolType
import com.example.data.color
import com.example.engine.VoxelTextureAtlasAndroid
import java.util.concurrent.ConcurrentHashMap

private object ItemIconCache {
    private val cache = ConcurrentHashMap<String, ImageBitmap>()

    fun get(itemId: String): ImageBitmap? {
        if (itemId.isBlank()) return null
        cache[itemId]?.let { return it }
        val item = GameCatalog.getItem(itemId) ?: return null
        val bt = item.blockType
        val bmp = if (bt != null) {
            VoxelTextureAtlasAndroid.createBlockPreviewBitmap(bt)
        } else {
            paintPixelItem(item)
        }
        val img = bmp.asImageBitmap()
        cache[itemId] = img
        return img
    }

    private fun paintPixelItem(item: GameItem): Bitmap {
        val bmp = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888)
        val main = item.color.toArgb()
        val dark = shade(main, 0.72f)
        val light = shade(main, 1.25f)
        val wood = 0xFF7D5832.toInt()
        val woodDark = 0xFF54391D.toInt()

        fun px(x: Int, y: Int, c: Int) {
            if (x in 0..15 && y in 0..15) bmp.setPixel(x, y, c)
        }

        fun drawHandle(fromIdx: Int = 2, toIdx: Int = 9) {
            for (i in fromIdx..toIdx) {
                px(i, 15 - i, wood)
                px(i, 14 - i, woodDark)
            }
        }

        when {
            item.id == "FLINT_STEEL" -> {
                for (x in 4..11) for (y in 4..11) {
                    if (x == 4 || x == 11 || y == 4 || y == 11) px(x, y, 0xFFD0D0D0.toInt())
                }
                px(5, 9, 0xFF282828.toInt()); px(6, 10, 0xFF282828.toInt())
                px(9, 5, 0xFFFF9100.toInt()); px(10, 6, 0xFFFFEA00.toInt())
            }
            item.toolType == ToolType.PICKAXE -> {
                drawHandle(2, 10)
                // Classic diagonal curved pickaxe head
                val headCoords = listOf(
                    5 to 2, 6 to 2, 7 to 2, 8 to 2, 9 to 2, 10 to 3,
                    11 to 4, 12 to 5, 12 to 6, 12 to 7, 12 to 8, 11 to 9,
                    10 to 4, 11 to 5, 9 to 3, 11 to 6
                )
                for ((hx, hy) in headCoords) px(hx, hy, main)
                px(7, 2, light); px(10, 3, light); px(12, 6, dark)
            }
            item.toolType == ToolType.AXE -> {
                drawHandle(2, 11)
                for (x in 7..12) for (y in 2..6) px(x, y, main)
                for (x in 9..13) for (y in 4..8) px(x, y, main)
                px(12, 3, light); px(12, 7, dark)
            }
            item.toolType == ToolType.SHOVEL -> {
                drawHandle(2, 9)
                for (x in 9..13) for (y in 2..6) px(x, y, main)
                px(12, 3, light); px(10, 5, dark)
            }
            item.toolType == ToolType.SWORD -> {
                px(2, 13, woodDark); px(3, 12, wood)
                // Crossguard
                px(3, 9, dark); px(4, 10, main); px(5, 11, main); px(6, 12, dark)
                // Diagonal blade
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
                px(5, 4, light); px(6, 4, light)
            }
            item.armorSlot == ArmorSlot.CHESTPLATE || item.category == ItemCategory.SUIT -> {
                for (x in 2..13) for (y in 2..13) {
                    val shoulder = y in 2..6
                    val torso = x in 4..11 && y in 4..13
                    val neck = x in 6..9 && y in 2..3
                    if ((shoulder || torso) && !neck) {
                        px(x, y, if (x == 2 || x == 13 || y == 13) dark else main)
                    }
                }
                px(6, 6, light); px(9, 6, light)
                if (item.category == ItemCategory.SUIT) {
                    px(7, 7, 0xFF00E5FF.toInt()); px(8, 7, 0xFF00E5FF.toInt())
                }
            }
            item.armorSlot == ArmorSlot.LEGGINGS -> {
                for (x in 4..11) for (y in 2..5) px(x, y, main)
                for (y in 6..13) {
                    px(4, y, dark); px(5, y, main); px(6, y, main)
                    px(9, y, main); px(10, y, main); px(11, y, dark)
                }
            }
            item.armorSlot == ArmorSlot.BOOTS -> {
                for (y in 7..13) {
                    px(3, y, main); px(4, y, main); px(5, y, dark)
                    px(10, y, main); px(11, y, main); px(12, y, dark)
                }
                for (x in 2..5) px(x, 13, dark)
                for (x in 10..13) px(x, 13, dark)
            }
            item.id == "STICK" -> {
                drawHandle(3, 12)
            }
            item.id == "IRON_INGOT" || item.id == "GOLD_INGOT" -> {
                for (x in 3..12) for (y in 5..10) {
                    px(x, y, if (y == 5 || x == 3) light else if (y == 10 || x == 12) dark else main)
                }
            }
            item.id == "DIAMOND" || item.id == "EMERALD" -> {
                for (y in 2..13) {
                    val half = if (y <= 7) (y - 1).coerceAtMost(5) else (14 - y).coerceAtMost(5)
                    for (x in (7 - half)..(8 + half)) {
                        px(x, y, if (x <= 6 && y <= 6) light else if (y > 9) dark else main)
                    }
                }
            }
            item.id == "APPLE" || item.id == "GOLDEN_APPLE" -> {
                px(7, 2, wood); px(8, 3, wood)
                for (x in 4..11) for (y in 4..12) {
                    if (!((x == 4 || x == 11) && (y == 4 || y == 12))) {
                        px(x, y, if (x in 5..6 && y in 5..6) light else if (y > 10) dark else main)
                    }
                }
            }
            item.category == ItemCategory.FOOD -> {
                for (x in 3..12) for (y in 5..11) {
                    if (!(x == 3 && y == 5) && !(x == 12 && y == 11)) {
                        px(x, y, if (y == 5) light else if (y == 11) dark else main)
                    }
                }
                px(12, 5, 0xFFEAE5D5.toInt()); px(13, 4, 0xFFEAE5D5.toInt())
            }
            item.id == "REDSTONE" -> {
                // Glowing Redstone Dust pile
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
            else -> {
                // Gem/dust/orb silhouette
                for (x in 4..11) for (y in 4..11) {
                    val d = kotlin.math.abs(x - 7.5f) + kotlin.math.abs(y - 7.5f)
                    if (d <= 5.2f) {
                        px(x, y, if (d < 2.2f) light else if (d > 4.0f) dark else main)
                    }
                }
            }
        }
        return bmp
    }

    private fun shade(argb: Int, factor: Float): Int {
        val a = AndroidColor.alpha(argb)
        val r = (AndroidColor.red(argb) * factor).toInt().coerceIn(0, 255)
        val g = (AndroidColor.green(argb) * factor).toInt().coerceIn(0, 255)
        val b = (AndroidColor.blue(argb) * factor).toInt().coerceIn(0, 255)
        return AndroidColor.argb(a, r, g, b)
    }
}

@Composable
fun MinecraftItemIcon(
    itemId: String,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    val bmp = remember(itemId) { ItemIconCache.get(itemId) }
    if (bmp != null) {
        Image(
            bitmap = bmp,
            contentDescription = contentDescription,
            filterQuality = FilterQuality.None,
            modifier = modifier
        )
    }
}
