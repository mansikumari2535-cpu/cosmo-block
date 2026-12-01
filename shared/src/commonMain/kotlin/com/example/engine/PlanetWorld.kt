package com.example.engine

import com.example.PlatformSyncLock
import com.example.createPlatformConcurrentMap
import com.example.data.BlockType
import com.example.data.PlanetDef
import com.example.floorDivInt
import com.example.floorModInt
import com.example.withPlatformLock
import kotlin.math.abs
import kotlin.math.min

class PlanetWorld(
    val planet: PlanetDef,
    val seed: Long = 133742L,
    val deltas: Map<String, Long> = emptyMap()
) : ChunkMesher.WorldBlockAccess {
    companion object {
        const val CHUNK_SIZE = 16
        const val ACTIVE_CHUNK_RADIUS = 6
        fun chunkKey(cx: Int, cz: Int): Long = (cx.toLong() shl 32) or (cz.toLong() and 0xFFFFFFFFL)
    }
    private val chunkMap = createPlatformConcurrentMap<Long, ChunkData>()
    private val chunkMapLock = PlatformSyncLock()
    private val dirtyChunks = createPlatformConcurrentMap<Long, Boolean>()

    fun isChunkDirty(cx: Int, cz: Int): Boolean = dirtyChunks[chunkKey(cx, cz)] ?: true
    fun clearChunkDirty(cx: Int, cz: Int) { dirtyChunks[chunkKey(cx, cz)] = false }
    fun markChunkDirty(cx: Int, cz: Int) { dirtyChunks[chunkKey(cx, cz)] = true }
    fun buildChunkMesh(cx: Int, cz: Int): ChunkMeshArrays = ChunkMesher.buildChunkArrays(this, cx, cz)

    class ChunkData(
        val cx: Int,
        val cz: Int,
        val blocks: ByteArray = ByteArray(16 * 128 * 16),
        val light: ByteArray = ByteArray(16 * 128 * 16) { 15 }
    ) {
        private val lock = PlatformSyncLock()

        fun getBlock(x: Int, y: Int, z: Int): Int {
            if (y !in 0 until 128) return 0
            val idx = (y * 16 + z) * 16 + x
            return blocks[idx].toInt() and 0xFF
        }

        fun setBlock(x: Int, y: Int, z: Int, id: Int) {
            if (y !in 0 until 128) return
            val idx = (y * 16 + z) * 16 + x
            blocks[idx] = id.toByte()
        }

        fun getLight(x: Int, y: Int, z: Int): Int {
            if (y !in 0 until 128) return 15
            val idx = (y * 16 + z) * 16 + x
            return light[idx].toInt() and 0xF
        }

        fun setLight(x: Int, y: Int, z: Int, l: Int) {
            if (y !in 0 until 128) return
            val idx = (y * 16 + z) * 16 + x
            light[idx] = l.toByte()
        }
    }

    fun chunkKey(cx: Int, cz: Int): Long = (cx.toLong() shl 32) or (cz.toLong() and 0xFFFFFFFFL)

    fun getChunk(cx: Int, cz: Int, generateIfMissing: Boolean = true): ChunkData? {
        val key = chunkKey(cx, cz)
        withPlatformLock(chunkMapLock) {
            chunkMap[key]?.let { return it }
        }
        if (!generateIfMissing) return null
        val newChunk = generateChunk(cx, cz)
        withPlatformLock(chunkMapLock) {
            chunkMap[key] = newChunk
        }
        return newChunk
    }

    private fun generateChunk(cx: Int, cz: Int): ChunkData {
        val chunk = ChunkData(cx, cz)
        val startX = cx * 16
        val startZ = cz * 16

        for (x in 0 until 16) {
            val wx = startX + x
            for (z in 0 until 16) {
                val wz = startZ + z
                val height = computeColumnHeight(wx, wz)

                for (y in 0 until 128) {
                    when {
                        y == 0 -> chunk.setBlock(x, y, z, BlockType.BEDROCK.id)
                        y < height - 3 -> chunk.setBlock(x, y, z, planet.baseBlock.id)
                        y < height -> chunk.setBlock(x, y, z, planet.fillBlock.id)
                        y == height -> {
                            val surface = if (planet.id == "earth" && computeSnow(wx, wz)) BlockType.SNOW_GRASS else planet.surfaceBlock
                            chunk.setBlock(x, y, z, surface.id)
                        }
                        y <= 62 && planet.id == "earth" -> chunk.setBlock(x, y, z, BlockType.WATER.id)
                        else -> chunk.setBlock(x, y, z, BlockType.AIR.id)
                    }
                }
            }
        }
        generateOresAndStructures(chunk, cx, cz)
        return chunk
    }

    private fun computeColumnHeight(wx: Int, wz: Int): Int {
        val baseNoise = VoxelNoise.fbm2D(wx * 0.012f, wz * 0.012f, seed + planet.orderIndex * 1000L, octaves = 4)
        val detail = VoxelNoise.fbm2D(wx * 0.05f, wz * 0.05f, seed + 42L, octaves = 2) * 8f
        val heightRange = when (planet.id) {
            "nether" -> 45f + baseNoise * 28f + detail
            "end" -> 35f + baseNoise * 20f
            "moon" -> 40f + baseNoise * 15f
            "mars" -> 50f + baseNoise * 35f + detail
            "sun" -> 55f + baseNoise * 25f
            else -> 48f + baseNoise * 26f + detail
        }
        return heightRange.toInt().coerceIn(10, 115)
    }

    private fun computeSnow(wx: Int, wz: Int): Boolean {
        return VoxelNoise.value2D(wx * 0.008f, wz * 0.008f, seed + 999L) > 0.68f
    }

    private fun generateOresAndStructures(chunk: ChunkData, cx: Int, cz: Int) {
        val startX = cx * 16
        val startZ = cz * 16
        // Starter camp at (0,0) in Earth overworld
        if (planet.id == "earth" && cx == 0 && cz == 0) {
            for (x in 6..10) {
                for (z in 6..10) {
                    val h = computeColumnHeight(startX + x, startZ + z)
                    chunk.setBlock(x, h, z, BlockType.OAK_PLANKS.id)
                }
            }
            chunk.setBlock(8, computeColumnHeight(startX + 8, startZ + 8) + 1, 8, BlockType.LAUNCHPAD.id)
            chunk.setBlock(7, computeColumnHeight(startX + 7, startZ + 8) + 1, 8, BlockType.CRAFTING_TABLE.id)
            chunk.setBlock(9, computeColumnHeight(startX + 9, startZ + 8) + 1, 8, BlockType.FURNACE.id)
        }
    }

    override fun getBlockId(wx: Int, wy: Int, wz: Int): Int {
        val cx = floorDivInt(wx, 16)
        val cz = floorDivInt(wz, 16)
        val lx = floorModInt(wx, 16)
        val lz = floorModInt(wz, 16)
        val chunk = getChunk(cx, cz, generateIfMissing = true) ?: return 0
        return chunk.getBlock(lx, wy, lz)
    }

    fun setBlockId(wx: Int, wy: Int, wz: Int, id: Int) {
        val cx = floorDivInt(wx, 16)
        val cz = floorDivInt(wz, 16)
        val lx = floorModInt(wx, 16)
        val lz = floorModInt(wz, 16)
        val chunk = getChunk(cx, cz, generateIfMissing = true) ?: return
        chunk.setBlock(lx, wy, lz, id)
    }

    override fun getBlockLight(wx: Int, wy: Int, wz: Int): Int {
        val cx = floorDivInt(wx, 16)
        val cz = floorDivInt(wz, 16)
        val lx = floorModInt(wx, 16)
        val lz = floorModInt(wz, 16)
        val chunk = getChunk(cx, cz, generateIfMissing = true) ?: return 15
        return chunk.getLight(lx, wy, lz)
    }
}
