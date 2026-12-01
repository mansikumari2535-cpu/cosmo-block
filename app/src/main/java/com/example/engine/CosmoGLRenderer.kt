package com.example.engine

import android.opengl.GLSurfaceView
import com.example.engine.pipeline.Camera3D
import com.example.engine.pipeline.VoxelRenderPipeline
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

class CosmoGLRenderer(
    private val simulation: GameSimulation,
    private val onHudUpdate: (HudSnapshot) -> Unit
) : GLSurfaceView.Renderer {

    private val camera = Camera3D()
    private val pipeline = VoxelRenderPipeline()

    private var lastFrameNs = System.nanoTime()
    private var hudTimer = 0f

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        pipeline.initialize()
        lastFrameNs = System.nanoTime()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        android.opengl.GLES20.glViewport(0, 0, width, height)
        camera.updatePerspective(width, height)
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = System.nanoTime()
        val dt = ((now - lastFrameNs) / 1_000_000_000.0f).coerceIn(0.001f, 0.05f)
        lastFrameNs = now

        val hud = simulation.step(dt)
        hudTimer += dt
        if (hudTimer >= 0.08f) {
            hudTimer = 0f
            onHudUpdate(hud)
        }

        val world = simulation.world
        val atmosphere = DayNightAtmosphere.compute(world.planet, hud.dayTimeNormalized)

        camera.updateLook(simulation, world)
        pipeline.renderFrame(simulation, camera, atmosphere)
    }
}
