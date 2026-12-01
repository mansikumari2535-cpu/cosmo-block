package com.example.engine

import com.example.data.BlockType
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer

class ChunkMesh(
    val opaqueVertexBuffer: FloatBuffer?,
    val opaqueIndexBuffer: ShortBuffer?,
    val opaqueIndexCount: Int,
    val transVertexBuffer: FloatBuffer?,
    val transIndexBuffer: ShortBuffer?,
    val transIndexCount: Int
)

object ChunkMesher {
    const val FLOATS_PER_VERTEX = 9

    private class MeshBuilder {
        private var verts = FloatArray(4096 * FLOATS_PER_VERTEX)
        private var vCount = 0
        private var indices = ShortArray(6144)
        private var iCount = 0

        fun addQuad(
            x0: Float, y0: Float, z0: Float,
            x1: Float, y1: Float, z1: Float,
            x2: Float, y2: Float, z2: Float,
            x3: Float, y3: Float, z3: Float,
            u0: Float, v0: Float, u1: Float, v1: Float,
            r: Float, g: Float, b: Float, a: Float
        ) {
            if (vCount + 4 >= Short.MAX_VALUE) return
            val neededV = (vCount + 4) * FLOATS_PER_VERTEX
            if (neededV > verts.size) {
                verts = verts.copyOf(verts.size * 2)
            }
            if (iCount + 6 > indices.size) {
                indices = indices.copyOf(indices.size * 2)
            }
            val baseIdx = vCount
            putVert(x0, y0, z0, u0, v1, r, g, b, a)
            putVert(x1, y1, z1, u1, v1, r, g, b, a)
            putVert(x2, y2, z2, u1, v0, r, g, b, a)
            putVert(x3, y3, z3, u0, v0, r, g, b, a)

            indices[iCount++] = baseIdx.toShort()
            indices[iCount++] = (baseIdx + 1).toShort()
            indices[iCount++] = (baseIdx + 2).toShort()
            indices[iCount++] = baseIdx.toShort()
            indices[iCount++] = (baseIdx + 2).toShort()
            indices[iCount++] = (baseIdx + 3).toShort()
        }

        private fun putVert(
            x: Float, y: Float, z: Float,
            u: Float, v: Float,
            r: Float, g: Float, b: Float, a: Float
        ) {
            var p = vCount * FLOATS_PER_VERTEX
            verts[p++] = x
            verts[p++] = y
            verts[p++] = z
            verts[p++] = u
            verts[p++] = v
            verts[p++] = r
            verts[p++] = g
            verts[p++] = b
            verts[p] = a
            vCount++
        }

        fun buildBuffers(): Triple<FloatBuffer?, ShortBuffer?, Int> {
            if (iCount == 0) return Triple(null, null, 0)
            val vb = ByteBuffer.allocateDirect(vCount * FLOATS_PER_VERTEX * 4)
                .order(ByteOrder.nativeOrder()).asFloatBuffer()
            vb.put(verts, 0, vCount * FLOATS_PER_VERTEX)
            vb.position(0)

            val ib = ByteBuffer.allocateDirect(iCount * 2)
                .order(ByteOrder.nativeOrder()).asShortBuffer()
            ib.put(indices, 0, iCount)
            ib.position(0)
            return Triple(vb, ib, iCount)
        }
    }

    fun buildChunkMesh(world: PlanetWorld, cx: Int, cz: Int): ChunkMesh {
        val opaque = MeshBuilder()
        val trans = MeshBuilder()

        val startX = cx * PlanetWorld.CHUNK_SIZE
        val startZ = cz * PlanetWorld.CHUNK_SIZE
        val endX = startX + PlanetWorld.CHUNK_SIZE
        val endZ = startZ + PlanetWorld.CHUNK_SIZE

        for (y in 0 until PlanetWorld.WORLD_HEIGHT) {
            for (z in startZ until endZ) {
                for (x in startX until endX) {
                    val block = world.getBlock(x, y, z)
                    if (block == BlockType.AIR) continue

                    val fx = x.toFloat()
                    val fy = y.toFloat()
                    val fz = z.toFloat()

                    // Custom non-cube Redstone & Torch geometry
                    when (block) {
                        BlockType.TORCH -> {
                            addTorchGeometry(opaque, block, fx, fy, fz, 1.35f)
                            continue
                        }
                        BlockType.REDSTONE_TORCH -> {
                            addTorchGeometry(opaque, block, fx, fy, fz, 1.45f)
                            continue
                        }
                        BlockType.REDSTONE_WIRE, BlockType.REDSTONE_WIRE_ON -> {
                            addRedstoneWireGeometry(opaque, block, fx, fy, fz)
                            continue
                        }
                        BlockType.LEVER_OFF, BlockType.LEVER_ON -> {
                            addLeverGeometry(opaque, block, fx, fy, fz)
                            continue
                        }
                        else -> {}
                    }

                    val builder = if (block.transparent) trans else opaque
                    val alpha = when (block) {
                        BlockType.WATER -> 0.72f
                        BlockType.ICE -> 0.78f
                        BlockType.GLASS -> 0.85f
                        else -> 1.0f
                    }
                    val emissiveBoost = if (block.emissive) 1.25f else 1.0f

                    // +Y Top
                    if (shouldRenderFace(block, world.getBlock(x, y + 1, z))) {
                        val uv = VoxelTextureAtlas.getUVBounds(block, BlockFace.TOP)
                        val l = 1.0f * emissiveBoost
                        val topY = if (block == BlockType.WATER && world.getBlock(x, y + 1, z) == BlockType.AIR) fy + 0.88f else fy + 1f
                        builder.addQuad(
                            fx, topY, fz + 1f,
                            fx + 1f, topY, fz + 1f,
                            fx + 1f, topY, fz,
                            fx, topY, fz,
                            uv[0], uv[1], uv[2], uv[3], l, l, l, alpha
                        )
                    }
                    // -Y Bottom
                    if (shouldRenderFace(block, world.getBlock(x, y - 1, z))) {
                        val uv = VoxelTextureAtlas.getUVBounds(block, BlockFace.BOTTOM)
                        val l = 0.54f * emissiveBoost
                        builder.addQuad(
                            fx, fy, fz,
                            fx + 1f, fy, fz,
                            fx + 1f, fy, fz + 1f,
                            fx, fy, fz + 1f,
                            uv[0], uv[1], uv[2], uv[3], l, l, l, alpha
                        )
                    }
                    // +Z Front
                    if (shouldRenderFace(block, world.getBlock(x, y, z + 1))) {
                        val uv = VoxelTextureAtlas.getUVBounds(block, BlockFace.FRONT)
                        val l = 0.86f * emissiveBoost
                        builder.addQuad(
                            fx, fy, fz + 1f,
                            fx + 1f, fy, fz + 1f,
                            fx + 1f, fy + 1f, fz + 1f,
                            fx, fy + 1f, fz + 1f,
                            uv[0], uv[1], uv[2], uv[3], l, l, l, alpha
                        )
                    }
                    // -Z Back
                    if (shouldRenderFace(block, world.getBlock(x, y, z - 1))) {
                        val uv = VoxelTextureAtlas.getUVBounds(block, BlockFace.BACK)
                        val l = 0.82f * emissiveBoost
                        builder.addQuad(
                            fx + 1f, fy, fz,
                            fx, fy, fz,
                            fx, fy + 1f, fz,
                            fx + 1f, fy + 1f, fz,
                            uv[0], uv[1], uv[2], uv[3], l, l, l, alpha
                        )
                    }
                    // +X Right
                    if (shouldRenderFace(block, world.getBlock(x + 1, y, z))) {
                        val uv = VoxelTextureAtlas.getUVBounds(block, BlockFace.RIGHT)
                        val l = 0.74f * emissiveBoost
                        builder.addQuad(
                            fx + 1f, fy, fz + 1f,
                            fx + 1f, fy, fz,
                            fx + 1f, fy + 1f, fz,
                            fx + 1f, fy + 1f, fz + 1f,
                            uv[0], uv[1], uv[2], uv[3], l, l, l, alpha
                        )
                    }
                    // -X Left
                    if (shouldRenderFace(block, world.getBlock(x - 1, y, z))) {
                        val uv = VoxelTextureAtlas.getUVBounds(block, BlockFace.LEFT)
                        val l = 0.70f * emissiveBoost
                        builder.addQuad(
                            fx, fy, fz,
                            fx, fy, fz + 1f,
                            fx, fy + 1f, fz + 1f,
                            fx, fy + 1f, fz,
                            uv[0], uv[1], uv[2], uv[3], l, l, l, alpha
                        )
                    }
                }
            }
        }

        val (ovb, oib, oc) = opaque.buildBuffers()
        val (tvb, tib, tc) = trans.buildBuffers()
        return ChunkMesh(ovb, oib, oc, tvb, tib, tc)
    }

    private fun addTorchGeometry(builder: MeshBuilder, block: BlockType, fx: Float, fy: Float, fz: Float, brightness: Float) {
        val uv = VoxelTextureAtlas.getUVBounds(block, BlockFace.FRONT)
        val x0 = fx + 0.42f
        val x1 = fx + 0.58f
        val z0 = fz + 0.42f
        val z1 = fz + 0.58f
        val y0 = fy
        val y1 = fy + 0.68f
        // Top flame
        builder.addQuad(x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, uv[0], uv[1], uv[2], uv[3], brightness, brightness, brightness, 1f)
        // Front
        builder.addQuad(x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, uv[0], uv[1], uv[2], uv[3], brightness, brightness, brightness, 1f)
        // Back
        builder.addQuad(x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, uv[0], uv[1], uv[2], uv[3], brightness, brightness, brightness, 1f)
        // Right
        builder.addQuad(x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, uv[0], uv[1], uv[2], uv[3], brightness, brightness, brightness, 1f)
        // Left
        builder.addQuad(x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, uv[0], uv[1], uv[2], uv[3], brightness, brightness, brightness, 1f)
    }

    private fun addRedstoneWireGeometry(builder: MeshBuilder, block: BlockType, fx: Float, fy: Float, fz: Float) {
        val uv = VoxelTextureAtlas.getUVBounds(block, BlockFace.TOP)
        val l = if (block == BlockType.REDSTONE_WIRE_ON) 1.48f else 0.85f
        val yTop = fy + 0.08f
        val yBot = fy + 0.01f
        // Flat cross carpet covering full 1x1 cell top cleanly
        // E-W bar
        addSmallBox(builder, fx + 0.02f, yBot, fz + 0.34f, fx + 0.98f, yTop, fz + 0.66f, uv, l)
        // N-S bar
        addSmallBox(builder, fx + 0.34f, yBot, fz + 0.02f, fx + 0.66f, yTop + 0.01f, fz + 0.98f, uv, l)
    }

    private fun addLeverGeometry(builder: MeshBuilder, block: BlockType, fx: Float, fy: Float, fz: Float) {
        val isOn = block == BlockType.LEVER_ON
        val uv = VoxelTextureAtlas.getUVBounds(block, BlockFace.FRONT)
        val l = if (isOn) 1.32f else 0.95f
        // Base block
        addSmallBox(builder, fx + 0.28f, fy, fz + 0.28f, fx + 0.72f, fy + 0.22f, fz + 0.72f, uv, l)
        // Handle tilted left (OFF) or right (ON)
        val hx0 = if (isOn) fx + 0.56f else fx + 0.28f
        val hx1 = hx0 + 0.16f
        addSmallBox(builder, hx0, fy + 0.22f, fz + 0.42f, hx1, fy + 0.72f, fz + 0.58f, uv, l)
    }

    private fun addSmallBox(
        builder: MeshBuilder,
        x0: Float, y0: Float, z0: Float,
        x1: Float, y1: Float, z1: Float,
        uv: FloatArray,
        l: Float
    ) {
        builder.addQuad(x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, uv[0], uv[1], uv[2], uv[3], l, l, l, 1f)
        builder.addQuad(x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, uv[0], uv[1], uv[2], uv[3], l * 0.9f, l * 0.9f, l * 0.9f, 1f)
        builder.addQuad(x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, uv[0], uv[1], uv[2], uv[3], l * 0.9f, l * 0.9f, l * 0.9f, 1f)
        builder.addQuad(x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, uv[0], uv[1], uv[2], uv[3], l * 0.85f, l * 0.85f, l * 0.85f, 1f)
        builder.addQuad(x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, uv[0], uv[1], uv[2], uv[3], l * 0.85f, l * 0.85f, l * 0.85f, 1f)
    }

    private fun shouldRenderFace(current: BlockType, neighbor: BlockType): Boolean {
        if (neighbor.isNonOccluding()) return true
        if (current.transparent && neighbor == current) return false
        return neighbor.transparent
    }
}
