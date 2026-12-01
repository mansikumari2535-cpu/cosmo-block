package com.example.engine.pipeline

import android.opengl.GLES20
import android.util.Log

class ShaderProgram(
    vertexSource: String,
    fragmentSource: String,
    private val label: String = "ShaderProgram"
) {
    val programId: Int
    private val uniformCache = HashMap<String, Int>()
    private val attribCache = HashMap<String, Int>()

    init {
        val vs = compileShader(GLES20.GL_VERTEX_SHADER, vertexSource)
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentSource)
        val prog = GLES20.glCreateProgram()
        GLES20.glAttachShader(prog, vs)
        GLES20.glAttachShader(prog, fs)
        GLES20.glLinkProgram(prog)

        val linkStatus = IntArray(1)
        GLES20.glGetProgramiv(prog, GLES20.GL_LINK_STATUS, linkStatus, 0)
        if (linkStatus[0] == 0) {
            val info = GLES20.glGetProgramInfoLog(prog)
            Log.e(TAG, "$label link failed: $info")
            GLES20.glDeleteProgram(prog)
            throw IllegalStateException("Failed to link $label: $info")
        }
        GLES20.glDeleteShader(vs)
        GLES20.glDeleteShader(fs)
        programId = prog
    }

    fun use() {
        GLES20.glUseProgram(programId)
    }

    fun attrib(name: String): Int {
        return attribCache.getOrPut(name) {
            GLES20.glGetAttribLocation(programId, name)
        }
    }

    fun uniform(name: String): Int {
        return uniformCache.getOrPut(name) {
            GLES20.glGetUniformLocation(programId, name)
        }
    }

    fun setMat4(name: String, matrix: FloatArray) {
        GLES20.glUniformMatrix4fv(uniform(name), 1, false, matrix, 0)
    }

    fun setVec3(name: String, x: Float, y: Float, z: Float) {
        GLES20.glUniform3f(uniform(name), x, y, z)
    }

    fun setVec4(name: String, x: Float, y: Float, z: Float, w: Float) {
        GLES20.glUniform4f(uniform(name), x, y, z, w)
    }

    fun setFloat(name: String, value: Float) {
        GLES20.glUniform1f(uniform(name), value)
    }

    fun setInt(name: String, value: Int) {
        GLES20.glUniform1i(uniform(name), value)
    }

    fun release() {
        GLES20.glDeleteProgram(programId)
    }

    private fun compileShader(type: Int, source: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, source)
        GLES20.glCompileShader(shader)
        val compiled = IntArray(1)
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, compiled, 0)
        if (compiled[0] == 0) {
            val info = GLES20.glGetShaderInfoLog(shader)
            Log.e(TAG, "$label shader compile failed: $info")
            GLES20.glDeleteShader(shader)
            throw IllegalStateException("Failed to compile shader ($label): $info")
        }
        return shader
    }

    companion object {
        private const val TAG = "CosmoShader"
    }
}
