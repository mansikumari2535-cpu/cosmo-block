package com.example.engine

import com.example.data.BlockType

data class ChunkMeshArrays(
    val opaqueVerts: FloatArray,
    val opaqueIndices: ShortArray,
    val opaqueIndexCount: Int,
    val transVerts: FloatArray,
    val transIndices: ShortArray,
    val transIndexCount: Int
)

object ChunkMesher {
    const val FLOATS_PER_VERTEX = 9 // x, y, z, u, v, r, g, b, a

    interface WorldBlockAccess {
        fun getBlockId(wx: Int, wy: Int, wz: Int): Int
        fun getBlockLight(wx: Int, wy: Int, wz: Int): Int
    }

    fun buildChunkArrays(
        world: WorldBlockAccess,
        chunkX: Int,
        chunkZ: Int,
        chunkSizeX: Int = 16,
        chunkSizeY: Int = 128,
        chunkSizeZ: Int = 16
    ): ChunkMeshArrays {
        val opaquePosList = ArrayList<Float>()
        val opaqueIdxList = ArrayList<Short>()
        val transPosList = ArrayList<Float>()
        val transIdxList = ArrayList<Short>()

        var opaqueVertexCount = 0
        var transVertexCount = 0

        val startWx = chunkX * chunkSizeX
        val startWz = chunkZ * chunkSizeZ

        for (cx in 0 until chunkSizeX) {
            val wx = startWx + cx
            for (cz in 0 until chunkSizeZ) {
                val wz = startWz + cz
                for (wy in 0 until chunkSizeY) {
                    val blockId = world.getBlockId(wx, wy, wz)
                    if (blockId <= 0) continue
                    val block = BlockType.fromId(blockId)
                    val isTrans = block.transparent

                    // Check 6 neighbors
                    val neighbors = booleanArrayOf(
                        isSolidNeighbor(world, wx, wy + 1, wz, block), // TOP
                        isSolidNeighbor(world, wx, wy - 1, wz, block), // BOTTOM
                        isSolidNeighbor(world, wx, wy, wz - 1, block), // NORTH
                        isSolidNeighbor(world, wx, wy, wz + 1, block), // SOUTH
                        isSolidNeighbor(world, wx - 1, wy, wz, block), // WEST
                        isSolidNeighbor(world, wx + 1, wy, wz, block)  // EAST
                    )

                    val lightVal = world.getBlockLight(wx, wy, wz).toFloat() / 15f
                    val lightShade = (0.45f + lightVal * 0.55f).coerceIn(0.1f, 1.0f)
                    val pr = (red(block.primaryColor) * lightShade)
                    val pg = (green(block.primaryColor) * lightShade)
                    val pb = (blue(block.primaryColor) * lightShade)
                    val pa = if (isTrans) 0.8f else 1.0f

                    val targetVerts = if (isTrans) transPosList else opaquePosList
                    val targetIndices = if (isTrans) transIdxList else opaqueIdxList
                    var vCountRef = if (isTrans) transVertexCount else opaqueVertexCount

                    for (faceIdx in 0..5) {
                        if (neighbors[faceIdx]) continue // Culled
                        val face = VoxelTextureAtlas.BlockFace.entries[faceIdx]
                        val uv = VoxelTextureAtlas.getUVBounds(VoxelTextureAtlas.getTileId(block, face))

                        val faceVerts = getFaceVertices(wx.toFloat(), wy.toFloat(), wz.toFloat(), faceIdx)
                        val idxBase = vCountRef.toShort()

                        for (i in 0 until 4) {
                            val fv = faceVerts[i]
                            targetVerts.add(fv.x)
                            targetVerts.add(fv.y)
                            targetVerts.add(fv.z)
                            val (u, v) = when (i) {
                                0 -> Pair(uv.u0, uv.v1)
                                1 -> Pair(uv.u1, uv.v1)
                                2 -> Pair(uv.u1, uv.v0)
                                else -> Pair(uv.u0, uv.v0)
                            }
                            targetVerts.add(u)
                            targetVerts.add(v)
                            targetVerts.add(pr)
                            targetVerts.add(pg)
                            targetVerts.add(pb)
                            targetVerts.add(pa)
                        }

                        targetIndices.add(idxBase)
                        targetIndices.add((idxBase + 1).toShort())
                        targetIndices.add((idxBase + 2).toShort())
                        targetIndices.add(idxBase)
                        targetIndices.add((idxBase + 2).toShort())
                        targetIndices.add((idxBase + 3).toShort())

                        vCountRef += 4
                    }

                    if (isTrans) {
                        transVertexCount = vCountRef
                    } else {
                        opaqueVertexCount = vCountRef
                    }
                }
            }
        }

        return ChunkMeshArrays(
            opaqueVerts = opaquePosList.toFloatArray(),
            opaqueIndices = opaqueIdxList.toShortArray(),
            opaqueIndexCount = opaqueIdxList.size,
            transVerts = transPosList.toFloatArray(),
            transIndices = transIdxList.toShortArray(),
            transIndexCount = transIdxList.size
        )
    }

    private fun isSolidNeighbor(world: WorldBlockAccess, wx: Int, wy: Int, wz: Int, currentBlock: BlockType): Boolean {
        if (wy < 0 || wy >= 128) return false
        val neighborId = world.getBlockId(wx, wy, wz)
        if (neighborId <= 0) return false
        val nBlock = BlockType.fromId(neighborId)
        if (nBlock.transparent && nBlock != currentBlock) return false
        return nBlock.solid
    }

    data class Vec3(val x: Float, val y: Float, val z: Float)

    private fun getFaceVertices(x: Float, y: Float, z: Float, faceIdx: Int): Array<Vec3> {
        val x1 = x + 1f
        val y1 = y + 1f
        val z1 = z + 1f
        return when (faceIdx) {
            0 -> arrayOf(Vec3(x, y1, z), Vec3(x1, y1, z), Vec3(x1, y1, z1), Vec3(x, y1, z1)) // TOP
            1 -> arrayOf(Vec3(x, y, z1), Vec3(x1, y, z1), Vec3(x1, y, z), Vec3(x, y, z))     // BOTTOM
            2 -> arrayOf(Vec3(x1, y, z), Vec3(x, y, z), Vec3(x, y1, z), Vec3(x1, y1, z))     // NORTH (-Z)
            3 -> arrayOf(Vec3(x, y, z1), Vec3(x1, y, z1), Vec3(x1, y1, z1), Vec3(x, y1, z1)) // SOUTH (+Z)
            4 -> arrayOf(Vec3(x, y, z), Vec3(x, y, z1), Vec3(x, y1, z1), Vec3(x, y1, z))     // WEST (-X)
            else -> arrayOf(Vec3(x1, y, z1), Vec3(x1, y, z), Vec3(x1, y1, z), Vec3(x1, y1, z1)) // EAST (+X)
        }
    }

    private fun red(c: Int): Float = ((c ushr 16) and 0xFF) / 255f
    private fun green(c: Int): Float = ((c ushr 8) and 0xFF) / 255f
    private fun blue(c: Int): Float = (c and 0xFF) / 255f
}
