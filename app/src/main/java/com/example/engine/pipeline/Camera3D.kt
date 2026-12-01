package com.example.engine.pipeline

import android.opengl.Matrix
import com.example.engine.GameSimulation
import com.example.engine.PlanetWorld
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class Camera3D(
    val fovDegrees: Float = 70f,
    val nearPlane: Float = 0.1f,
    val farPlane: Float = 190f
) {
    val projMatrix = FloatArray(16)
    val viewMatrix = FloatArray(16)
    val vpMatrix = FloatArray(16)

    var eyeX: Float = 0f
        private set
    var eyeY: Float = 0f
        private set
    var eyeZ: Float = 0f
        private set
    var forwardX: Float = 0f
        private set
    var forwardY: Float = 0f
        private set
    var forwardZ: Float = -1f
        private set

    fun updatePerspective(width: Int, height: Int) {
        val aspect = width.toFloat() / height.coerceAtLeast(1).toFloat()
        Matrix.perspectiveM(projMatrix, 0, fovDegrees, aspect, nearPlane, farPlane)
    }

    fun updateLook(simulation: GameSimulation, world: PlanetWorld) {
        val px = simulation.playerX
        val crouchOffset = if (simulation.sneakMode && !simulation.flyMode) 0.24f else 0f
        val py = simulation.playerY + 1.52f - crouchOffset
        val pz = simulation.playerZ

        forwardX = sin(simulation.yaw) * cos(simulation.pitch)
        forwardY = sin(simulation.pitch)
        forwardZ = -cos(simulation.yaw) * cos(simulation.pitch)

        if (!simulation.thirdPersonCamera) {
            eyeX = px
            eyeY = py
            eyeZ = pz
            Matrix.setLookAtM(
                viewMatrix, 0,
                eyeX, eyeY, eyeZ,
                eyeX + forwardX, eyeY + forwardY, eyeZ + forwardZ,
                0f, 1f, 0f
            )
        } else {
            var dist = 4.2f
            val hit = world.raycast(px, py, pz, -forwardX, -forwardY, -forwardZ, 4.2f)
            if (hit != null) {
                dist = (hit.distance - 0.35f).coerceAtLeast(1.0f)
            }
            eyeX = px - forwardX * dist
            eyeY = py - forwardY * dist + 0.45f
            eyeZ = pz - forwardZ * dist
            Matrix.setLookAtM(
                viewMatrix, 0,
                eyeX, eyeY, eyeZ,
                px, py, pz,
                0f, 1f, 0f
            )
        }

        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)
    }

    /**
     * Fast horizontal cone/frustum cull for 16x16 chunks.
     * Always keeps the chunk containing the camera and immediate neighbors to avoid pop-in.
     */
    fun isChunkVisible(cx: Int, cz: Int): Boolean {
        val chunkCenterX = (cx + 0.5f) * PlanetWorld.CHUNK_SIZE
        val chunkCenterZ = (cz + 0.5f) * PlanetWorld.CHUNK_SIZE
        val dx = chunkCenterX - eyeX
        val dz = chunkCenterZ - eyeZ
        val distSq = dx * dx + dz * dz
        // Keep close chunks unconditionally (within ~26 blocks)
        if (distSq < 26f * 26f) return true

        val horizLen = sqrt(forwardX * forwardX + forwardZ * forwardZ).coerceAtLeast(0.001f)
        val fx = forwardX / horizLen
        val fz = forwardZ / horizLen
        val dist = sqrt(distSq)
        val dot = (dx / dist) * fx + (dz / dist) * fz
        // Wide FOV cone (cos ~ 75 deg) plus chunk bounding radius forgiveness
        return dot > 0.15f
    }
}
