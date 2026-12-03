package com.example.engine.pipeline

import com.example.engine.GameSimulation
import com.example.engine.PlanetWorld
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.sqrt

object Matrix4Math {
    fun setIdentityM(m: FloatArray, rmOffset: Int) {
        m[rmOffset + 0] = 1f; m[rmOffset + 1] = 0f; m[rmOffset + 2] = 0f; m[rmOffset + 3] = 0f
        m[rmOffset + 4] = 0f; m[rmOffset + 5] = 1f; m[rmOffset + 6] = 0f; m[rmOffset + 7] = 0f
        m[rmOffset + 8] = 0f; m[rmOffset + 9] = 0f; m[rmOffset + 10] = 1f; m[rmOffset + 11] = 0f
        m[rmOffset + 12] = 0f; m[rmOffset + 13] = 0f; m[rmOffset + 14] = 0f; m[rmOffset + 15] = 1f
    }

    fun perspectiveM(m: FloatArray, offset: Int, fovyDeg: Float, aspect: Float, zNear: Float, zFar: Float) {
        val f = (1.0 / kotlin.math.tan(fovyDeg * (PI / 360.0))).toFloat()
        setIdentityM(m, offset)
        m[offset + 0] = f / aspect
        m[offset + 5] = f
        m[offset + 10] = (zFar + zNear) / (zNear - zFar)
        m[offset + 11] = -1f
        m[offset + 14] = (2f * zFar * zNear) / (zNear - zFar)
        m[offset + 15] = 0f
    }

    fun setLookAtM(
        rm: FloatArray, rmOffset: Int,
        eyeX: Float, eyeY: Float, eyeZ: Float,
        centerX: Float, centerY: Float, centerZ: Float,
        upX: Float, upY: Float, upZ: Float
    ) {
        var fx = centerX - eyeX
        var fy = centerY - eyeY
        var fz = centerZ - eyeZ
        val rlf = 1f / sqrt(fx * fx + fy * fy + fz * fz).coerceAtLeast(0.0001f)
        fx *= rlf; fy *= rlf; fz *= rlf

        var sx = fy * upZ - fz * upY
        var sy = fz * upX - fx * upZ
        var sz = fx * upY - fy * upX
        val rls = 1f / sqrt(sx * sx + sy * sy + sz * sz).coerceAtLeast(0.0001f)
        sx *= rls; sy *= rls; sz *= rls

        val ux = sy * fz - sz * fy
        val uy = sz * fx - sx * fz
        val uz = sx * fy - sy * fx

        rm[rmOffset + 0] = sx; rm[rmOffset + 4] = sy; rm[rmOffset + 8] = sz; rm[rmOffset + 12] = 0f
        rm[rmOffset + 1] = ux; rm[rmOffset + 5] = uy; rm[rmOffset + 9] = uz; rm[rmOffset + 13] = 0f
        rm[rmOffset + 2] = -fx; rm[rmOffset + 6] = -fy; rm[rmOffset + 10] = -fz; rm[rmOffset + 14] = 0f
        rm[rmOffset + 3] = 0f; rm[rmOffset + 7] = 0f; rm[rmOffset + 11] = 0f; rm[rmOffset + 15] = 1f

        translateM(rm, rmOffset, -eyeX, -eyeY, -eyeZ)
    }

    fun translateM(m: FloatArray, mOffset: Int, x: Float, y: Float, z: Float) {
        for (i in 0..3) {
            val mi = mOffset + i
            m[mi + 12] = m[mi] * x + m[mi + 4] * y + m[mi + 8] * z + m[mi + 12]
        }
    }

    fun multiplyMM(result: FloatArray, resultOffset: Int, lhs: FloatArray, lhsOffset: Int, rhs: FloatArray, rhsOffset: Int) {
        for (i in 0..3) {
            val rhsi = rhsOffset + i * 4
            val ri = resultOffset + i * 4
            for (j in 0..3) {
                val lhsi = lhsOffset + j
                result[ri + j] = lhs[lhsi] * rhs[rhsi] +
                    lhs[lhsi + 4] * rhs[rhsi + 1] +
                    lhs[lhsi + 8] * rhs[rhsi + 2] +
                    lhs[lhsi + 12] * rhs[rhsi + 3]
            }
        }
    }
}

class Camera3D {
    var x: Float = 0.5f
    var y: Float = 40.62f
    var z: Float = 0.5f

    val eyeX: Float get() = x
    val eyeY: Float get() = y
    val eyeZ: Float get() = z

    var pitch: Float = 0.12f
    var yaw: Float = 0f
    var aspectRatio: Float = 1.6f

    val viewMatrix = FloatArray(16)
    val projectionMatrix = FloatArray(16)
    val viewProjMatrix = FloatArray(16)
    val vpMatrix: FloatArray get() = viewProjMatrix
    val projMatrix: FloatArray get() = projectionMatrix

    fun updateMatrices(aspect: Float) {
        aspectRatio = aspect
        Matrix4Math.perspectiveM(projectionMatrix, 0, 70f, aspect, 0.1f, 500f)

        val cosP = cos(pitch)
        val sinP = sin(pitch)
        val cosY = cos(yaw)
        val sinY = sin(yaw)

        val dirX = sinY * cosP
        val dirY = -sinP
        val dirZ = -cosY * cosP

        val centerX = x + dirX * 10f
        val centerY = y + dirY * 10f
        val centerZ = z + dirZ * 10f

        Matrix4Math.setLookAtM(viewMatrix, 0, x, y, z, centerX, centerY, centerZ, 0f, 1f, 0f)
        Matrix4Math.multiplyMM(viewProjMatrix, 0, projectionMatrix, 0, viewMatrix, 0)
    }

    fun updatePerspective(width: Int, height: Int) {
        val aspect = width.toFloat() / height.toFloat().coerceAtLeast(1f)
        updateMatrices(aspect)
    }

    fun updateLook(simulation: GameSimulation, world: PlanetWorld) {
        yaw = simulation.yaw
        pitch = simulation.pitch

        val headX = simulation.playerX
        val headY = simulation.playerY + 1.62f
        val headZ = simulation.playerZ

        if (!simulation.thirdPersonCamera) {
            x = headX
            y = headY
            z = headZ
        } else {
            val cosP = cos(pitch)
            val sinP = sin(pitch)
            val cosY = cos(yaw)
            val sinY = sin(yaw)
            val dirX = sinY * cosP
            val dirY = -sinP
            val dirZ = -cosY * cosP

            var camDist = 3.8f
            var d = 0.4f
            while (d <= 3.8f) {
                val tx = headX - dirX * d
                val ty = headY - dirY * d
                val tz = headZ - dirZ * d
                if (world.getBlock(floor(tx).toInt(), floor(ty).toInt(), floor(tz).toInt()).solid) {
                    camDist = (d - 0.35f).coerceAtLeast(0.5f)
                    break
                }
                d += 0.25f
            }
            x = headX - dirX * camDist
            y = headY - dirY * camDist
            z = headZ - dirZ * camDist
        }

        updateMatrices(aspectRatio)
    }

    fun isChunkVisible(cx: Int, cz: Int): Boolean = true
}
