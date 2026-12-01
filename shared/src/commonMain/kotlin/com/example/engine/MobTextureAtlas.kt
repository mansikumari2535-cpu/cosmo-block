package com.example.engine

import com.example.argbColor
import com.example.colorAlpha
import com.example.colorBlue
import com.example.colorGreen
import com.example.colorRed

object MobTextureAtlas {
    const val ATLAS_SIZE = 256
    const val TILE_SIZE = 32

    data class TileRect(val u0: Float, val v0: Float, val u1: Float, val v1: Float) {
        val uSize: Float get() = u1 - u0
        val vSize: Float get() = v1 - v0
    }

    fun tileRect(tileIndex: Int): TileRect {
        val col = tileIndex % 8
        val row = tileIndex / 8
        val u0 = (col * TILE_SIZE).toFloat() / ATLAS_SIZE
        val v0 = (row * TILE_SIZE).toFloat() / ATLAS_SIZE
        val u1 = ((col + 1) * TILE_SIZE).toFloat() / ATLAS_SIZE
        val v1 = ((row + 1) * TILE_SIZE).toFloat() / ATLAS_SIZE
        val eps = 0.0005f
        return TileRect(u0 + eps, v0 + eps, u1 - eps, v1 - eps)
    }

    fun buildMobAtlasArgbPixels(): IntArray {
        val pixels = IntArray(ATLAS_SIZE * ATLAS_SIZE) { 0x00000000 }
        for (tileId in 0 until 32) {
            val col = tileId % 8
            val row = tileId / 8
            val startX = col * TILE_SIZE
            val startY = row * TILE_SIZE

            for (y in 0 until TILE_SIZE) {
                for (x in 0 until TILE_SIZE) {
                    val color = sampleMobPixel(tileId, x, y)
                    pixels[(startY + y) * ATLAS_SIZE + (startX + x)] = color
                }
            }
        }
        return pixels
    }

    fun buildMobAtlasRgbaBytes(): ByteArray {
        val argb = buildMobAtlasArgbPixels()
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

    private fun sampleMobPixel(tileId: Int, x: Int, y: Int): Int {
        val edge = x == 0 || x == 31 || y == 0 || y == 31
        val baseArgb = when (tileId) {
            0 -> if (edge) 0xFF2A4365.toInt() else 0xFF4A5568.toInt() // Steve body/skin
            1 -> if (x in 10..21 && y in 8..15) 0xFF1A202C.toInt() else 0xFFE2E8F0.toInt() // Steve face
            2 -> if (edge) 0xFF1A202C.toInt() else 0xFF2D3748.toInt() // Steve hair/pants
            3 -> if (edge) 0xFF742A2A.toInt() else 0xFF9B2C2C.toInt() // Zombie
            4 -> if (edge) 0xFF22543D.toInt() else 0xFF276749.toInt() // Creeper
            5 -> if (edge) 0xFF1A202C.toInt() else 0xFF2D3748.toInt() // Enderman
            6 -> if (edge) 0xFF10B981.toInt() else 0xFF059669.toInt() // Warden / Verity
            7 -> if (edge) 0xFF7C3AED.toInt() else 0xFF9333EA.toInt() // Ender Dragon / Pokemon
            else -> if ((x + y) % 5 == 0) 0xFFCBD5E1.toInt() else 0xFF64748B.toInt()
        }
        return baseArgb
    }
}
