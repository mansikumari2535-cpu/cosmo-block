package com.example.engine.pipeline

import android.opengl.GLES20
import com.example.engine.ChunkMesh

class GpuChunkMesh(mesh: ChunkMesh) {
    val opaqueVboId: Int
    val opaqueIboId: Int
    val opaqueIndexCount: Int = mesh.opaqueIndexCount

    val transVboId: Int
    val transIboId: Int
    val transIndexCount: Int = mesh.transIndexCount

    init {
        if (mesh.opaqueVertexBuffer != null && mesh.opaqueIndexBuffer != null && opaqueIndexCount > 0) {
            val ids = IntArray(2)
            GLES20.glGenBuffers(2, ids, 0)
            opaqueVboId = ids[0]
            opaqueIboId = ids[1]

            mesh.opaqueVertexBuffer.position(0)
            GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, opaqueVboId)
            GLES20.glBufferData(
                GLES20.GL_ARRAY_BUFFER,
                mesh.opaqueVertexBuffer.capacity() * 4,
                mesh.opaqueVertexBuffer,
                GLES20.GL_STATIC_DRAW
            )

            mesh.opaqueIndexBuffer.position(0)
            GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, opaqueIboId)
            GLES20.glBufferData(
                GLES20.GL_ELEMENT_ARRAY_BUFFER,
                mesh.opaqueIndexBuffer.capacity() * 2,
                mesh.opaqueIndexBuffer,
                GLES20.GL_STATIC_DRAW
            )
        } else {
            opaqueVboId = 0
            opaqueIboId = 0
        }

        if (mesh.transVertexBuffer != null && mesh.transIndexBuffer != null && transIndexCount > 0) {
            val ids = IntArray(2)
            GLES20.glGenBuffers(2, ids, 0)
            transVboId = ids[0]
            transIboId = ids[1]

            mesh.transVertexBuffer.position(0)
            GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, transVboId)
            GLES20.glBufferData(
                GLES20.GL_ARRAY_BUFFER,
                mesh.transVertexBuffer.capacity() * 4,
                mesh.transVertexBuffer,
                GLES20.GL_STATIC_DRAW
            )

            mesh.transIndexBuffer.position(0)
            GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, transIboId)
            GLES20.glBufferData(
                GLES20.GL_ELEMENT_ARRAY_BUFFER,
                mesh.transIndexBuffer.capacity() * 2,
                mesh.transIndexBuffer,
                GLES20.GL_STATIC_DRAW
            )
        } else {
            transVboId = 0
            transIboId = 0
        }

        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, 0)
    }

    fun release() {
        val toDelete = mutableListOf<Int>()
        if (opaqueVboId != 0) toDelete.add(opaqueVboId)
        if (opaqueIboId != 0) toDelete.add(opaqueIboId)
        if (transVboId != 0) toDelete.add(transVboId)
        if (transIboId != 0) toDelete.add(transIboId)
        if (toDelete.isNotEmpty()) {
            GLES20.glDeleteBuffers(toDelete.size, toDelete.toIntArray(), 0)
        }
    }
}
