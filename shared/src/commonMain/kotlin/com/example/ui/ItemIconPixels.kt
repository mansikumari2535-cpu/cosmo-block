package com.example.ui

import com.example.argbColor
import com.example.colorAlpha
import com.example.colorBlue
import com.example.colorGreen
import com.example.colorRed
import com.example.data.GameCatalog
import com.example.data.ToolType

object ItemIconPixels {
    fun paintItemIconPixels(itemId: String): IntArray {
        val pixels = IntArray(16 * 16) { 0x00000000 }
        val item = GameCatalog.getItem(itemId) ?: return pixels
        val baseColor = item.colorArgb

        for (y in 0 until 16) {
            for (x in 0 until 16) {
                val dx = x - 7.5f
                val dy = y - 7.5f
                val dist = dx * dx + dy * dy
                val isInside = when {
                    item.toolType != ToolType.NONE || item.id.startsWith("tool_") || item.id.startsWith("weapon_") ->
                        (x in 4..11 && y in 2..13) || (x in 2..13 && y in 10..13)
                    item.armorSlot != null || item.id.startsWith("armor_") || item.id.startsWith("suit_") ->
                        dist <= 48f && y in 2..13
                    else -> x in 2..13 && y in 2..13
                }

                if (isInside) {
                    val shade = if (x == 2 || y == 2) 1.15f else if (x == 13 || y == 13) 0.8f else 1.0f
                    val r = (colorRed(baseColor) * shade).toInt().coerceIn(0, 255)
                    val g = (colorGreen(baseColor) * shade).toInt().coerceIn(0, 255)
                    val b = (colorBlue(baseColor) * shade).toInt().coerceIn(0, 255)
                    val a = colorAlpha(baseColor)
                    pixels[y * 16 + x] = argbColor(a, r, g, b)
                }
            }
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
}
