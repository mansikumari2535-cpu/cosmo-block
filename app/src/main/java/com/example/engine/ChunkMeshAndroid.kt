package com.example.engine

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer

class ChunkMesh(arrays: ChunkMeshArrays) {
    val opaqueVertexBuffer: FloatBuffer = ByteBuffer.allocateDirect(arrays.opaqueVerts.size * 4)
        .order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
            put(arrays.opaqueVerts)
            position(0)
        }

    val opaqueIndexBuffer: ShortBuffer = ByteBuffer.allocateDirect(arrays.opaqueIndices.size * 2)
        .order(ByteOrder.nativeOrder()).asShortBuffer().apply {
            put(arrays.opaqueIndices)
            position(0)
        }
    val opaqueIndexCount: Int = arrays.opaqueIndexCount

    val transVertexBuffer: FloatBuffer = ByteBuffer.allocateDirect(arrays.transVerts.size * 4)
        .order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
            put(arrays.transVerts)
            position(0)
        }

    val transIndexBuffer: ShortBuffer = ByteBuffer.allocateDirect(arrays.transIndices.size * 2)
        .order(ByteOrder.nativeOrder()).asShortBuffer().apply {
            put(arrays.transIndices)
            position(0)
        }
    val transIndexCount: Int = arrays.transIndexCount
}

object ChunkMeshAndroid {
    fun buildChunkMesh(world: PlanetWorld, cx: Int, cz: Int): ChunkMesh {
        val arrays = ChunkMesher.buildChunkArrays(
            object : ChunkMesher.WorldBlockAccess {
                override fun getBlockId(wx: Int, wy: Int, wz: Int) = world.getBlockId(wx, wy, wz)
                override fun getBlockLight(wx: Int, wy: Int, wz: Int) = world.getBlockLight(wx, wy, wz)
            },
            cx, cz
        )
        return ChunkMesh(arrays)
    }
}
