package com.example.engine

import kotlin.math.floor

object VoxelNoise {
    private fun hash2(ix: Int, iz: Int, seed: Long): Float {
        var h = (ix * 374761393L) xor (iz * 668265263L) xor (seed * 1442695041L)
        h = (h xor (h ushr 13)) * 1274126177L
        h = h xor (h ushr 16)
        return ((h and 0xFFFFL).toFloat() / 65535.0f)
    }

    private fun hash3(ix: Int, iy: Int, iz: Int, seed: Long): Float {
        var h = (ix * 374761393L) xor (iy * 2246822519L) xor (iz * 668265263L) xor (seed * 1442695041L)
        h = (h xor (h ushr 13)) * 1274126177L
        h = h xor (h ushr 16)
        return ((h and 0xFFFFL).toFloat() / 65535.0f)
    }

    private fun smooth(t: Float): Float = t * t * (3f - 2f * t)
    private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

    fun value2D(x: Float, z: Float, seed: Long): Float {
        val ix = floor(x).toInt()
        val iz = floor(z).toInt()
        val fx = smooth(x - ix)
        val fz = smooth(z - iz)
        val v00 = hash2(ix, iz, seed)
        val v10 = hash2(ix + 1, iz, seed)
        val v01 = hash2(ix, iz + 1, seed)
        val v11 = hash2(ix + 1, iz + 1, seed)
        return lerp(lerp(v00, v10, fx), lerp(v01, v11, fx), fz)
    }

    fun value3D(x: Float, y: Float, z: Float, seed: Long): Float {
        val ix = floor(x).toInt()
        val iy = floor(y).toInt()
        val iz = floor(z).toInt()
        val fx = smooth(x - ix)
        val fy = smooth(y - iy)
        val fz = smooth(z - iz)
        val c000 = hash3(ix, iy, iz, seed)
        val c100 = hash3(ix + 1, iy, iz, seed)
        val c010 = hash3(ix, iy + 1, iz, seed)
        val c110 = hash3(ix + 1, iy + 1, iz, seed)
        val c001 = hash3(ix, iy, iz + 1, seed)
        val c101 = hash3(ix + 1, iy, iz + 1, seed)
        val c011 = hash3(ix, iy + 1, iz + 1, seed)
        val c111 = hash3(ix + 1, iy + 1, iz + 1, seed)
        val x00 = lerp(c000, c100, fx)
        val x10 = lerp(c010, c110, fx)
        val x01 = lerp(c001, c101, fx)
        val x11 = lerp(c011, c111, fx)
        return lerp(lerp(x00, x10, fy), lerp(x01, x11, fy), fz)
    }

    fun fbm2D(x: Float, z: Float, seed: Long, octaves: Int = 4): Float {
        var total = 0f
        var amp = 1f
        var freq = 1f
        var norm = 0f
        for (i in 0 until octaves) {
            total += value2D(x * freq, z * freq, seed + i * 97L) * amp
            norm += amp
            amp *= 0.5f
            freq *= 2.0f
        }
        return total / norm
    }
}
