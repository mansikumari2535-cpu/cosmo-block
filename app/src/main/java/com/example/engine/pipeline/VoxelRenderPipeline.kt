package com.example.engine.pipeline

import android.graphics.Color
import android.opengl.GLES20
import android.opengl.Matrix
import com.example.data.BlockType
import com.example.data.CharacterAbilityType
import com.example.data.CharacterCatalog
import com.example.data.ItemCategory
import com.example.data.ToolType
import com.example.engine.AtmosphereState
import com.example.engine.ChunkMesher
import com.example.engine.GameSimulation
import com.example.engine.MobTextureAtlas
import com.example.engine.MobTextureAtlasAndroid
import com.example.engine.ChunkMeshAndroid
import com.example.engine.PlanetWorld
import com.example.engine.VoxelTextureAtlas
import com.example.engine.VoxelTextureAtlasAndroid
import com.example.ui.ItemIconPixels
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.random.Random

/**
 * Multi-pass OpenGL ES 2.0 Infinite Voxel Rendering Pipeline:
 * 1. Dynamic Gradient Skybox Dome & Starfield Pass (zenith/horizon gradient, sunrise/sunset glow, rotating stars, Sun & Moon)
 * 2. Opaque Streaming Chunk Pass (HashMap VBO/IBO GPU cache, closest-first chunk meshing, frustum culling)
 * 3. Lit 3D Entity Pass (Minecraft articulated mobs + Bosses + TNT + Player with dynamic sunlight & colored ambient)
 * 4. Translucent Terrain Pass (Water, Ice, Glass)
 * 5. Overlay Pass (block wireframe highlight & dynamic first-person held tool/block)
 */
class VoxelRenderPipeline {
    private lateinit var skyShader: ShaderProgram
    private lateinit var worldShader: ShaderProgram
    private lateinit var litEntityShader: ShaderProgram
    private lateinit var flatShader: ShaderProgram

    private var atlasTextureId = 0
    private var itemAtlasTextureId = 0
    private var mobAtlasTextureId = 0
    private var cachedPlanetId: String = ""
    private var cachedSeed: Long = -1L
    private val gpuChunks = HashMap<Long, GpuChunkMesh>()

    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)

    private var cubeVboId = 0
    private var cubeIboId = 0
    private var skyVboId = 0
    private var skyIboId = 0
    private var skyIndexCount = 0
    private lateinit var wireVertBuf: FloatBuffer
    private lateinit var starVertBuf: FloatBuffer
    private var starCount = 0

    fun initialize() {
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        GLES20.glCullFace(GLES20.GL_BACK)

        skyShader = ShaderProgram(SKY_VS, SKY_FS, "SkyboxDomeShader")
        worldShader = ShaderProgram(WORLD_VS, WORLD_FS, "WorldVoxelShader")
        litEntityShader = ShaderProgram(ENTITY_VS, ENTITY_FS, "LitEntityShader")
        flatShader = ShaderProgram(FLAT_VS, FLAT_FS, "FlatOverlayShader")

        atlasTextureId = VoxelTextureAtlasAndroid.createAndUploadTexture()
        itemAtlasTextureId = uploadItemAtlasTexture()
        mobAtlasTextureId = MobTextureAtlasAndroid.createAndUploadTexture()
        initStaticGeometry()
    }

    private fun uploadItemAtlasTexture(): Int {
        val rgba = ItemIconPixels.buildItemAtlasRgbaBytes()
        val buf = ByteBuffer.allocateDirect(rgba.size).order(ByteOrder.nativeOrder())
        buf.put(rgba)
        buf.position(0)
        val texIds = IntArray(1)
        GLES20.glGenTextures(1, texIds, 0)
        val texId = texIds[0]
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texId)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_NEAREST)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_NEAREST)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexImage2D(
            GLES20.GL_TEXTURE_2D, 0, GLES20.GL_RGBA,
            ItemIconPixels.ATLAS_WIDTH, ItemIconPixels.ATLAS_HEIGHT, 0,
            GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, buf
        )
        return texId
    }

    fun renderFrame(simulation: GameSimulation, camera: Camera3D, atmosphere: AtmosphereState) {
        val world = simulation.world
        val planet = world.planet
        val pcx = Math.floorDiv(floor(simulation.playerX).toInt(), PlanetWorld.CHUNK_SIZE)
        val pcz = Math.floorDiv(floor(simulation.playerZ).toInt(), PlanetWorld.CHUNK_SIZE)

        syncInfiniteChunks(world, pcx, pcz)

        val fogR = atmosphere.fogR
        val fogG = atmosphere.fogG
        val fogB = atmosphere.fogB

        GLES20.glClearColor(fogR, fogG, fogB, 1.0f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        val qualityFactor = when (simulation.profile.graphicsQuality) {
            "LOW" -> 1.45f
            "HIGH" -> 0.72f
            else -> 1.0f
        }
        val effectiveFogDensity = planet.fogDensity * qualityFactor

        val visionBoost = when (CharacterCatalog.getById(simulation.selectedCharacterId).abilityType) {
            CharacterAbilityType.ENERGY_VISION -> 0.42f
            CharacterAbilityType.ZENITH_SUPREME -> 0.20f
            else -> 0f
        }

        // Pass 1: Gradient Skybox Dome, Rotating Stars & Celestial Bodies
        renderSkyPass(simulation, camera, atmosphere)

        // Pass 2: Opaque Streaming Voxel Chunks
        renderTerrainPass(camera, pcx, pcz, atmosphere, effectiveFogDensity, visionBoost, translucent = false)

        // Pass 3: Articulated Minecraft Mobs, Bosses, TNT, Playable Characters
        renderEntitiesPass(simulation, camera, atmosphere)

        // Pass 4: Translucent Water, Ice & Glass
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        GLES20.glDepthMask(false)
        renderTerrainPass(camera, pcx, pcz, atmosphere, effectiveFogDensity, visionBoost, translucent = true)
        GLES20.glDepthMask(true)
        GLES20.glDisable(GLES20.GL_BLEND)

        // Pass 5: Target Highlight & Held Item
        renderTargetWireframe(simulation, camera)
        if (!simulation.thirdPersonCamera) {
            renderFirstPersonTool(simulation, camera, atmosphere)
        }
    }

    private fun syncInfiniteChunks(world: PlanetWorld, pcx: Int, pcz: Int) {
        if (cachedPlanetId != world.planet.id || cachedSeed != world.seed) {
            cachedPlanetId = world.planet.id
            cachedSeed = world.seed
            gpuChunks.values.forEach { it.release() }
            gpuChunks.clear()
        }

        val radius = PlanetWorld.ACTIVE_CHUNK_RADIUS
        val evictDist = radius + 2
        val iter = gpuChunks.entries.iterator()
        while (iter.hasNext()) {
            val entry = iter.next()
            val key = entry.key
            val cx = (key shr 32).toInt()
            val cz = key.toInt()
            if (abs(cx - pcx) > evictDist || abs(cz - pcz) > evictDist) {
                entry.value.release()
                iter.remove()
            }
        }

        // Build dirty chunks closest-first up to 4 per frame
        var built = 0
        for (r in 0..radius) {
            for (dz in -r..r) {
                for (dx in -r..r) {
                    if (abs(dx) != r && abs(dz) != r) continue
                    val cx = pcx + dx
                    val cz = pcz + dz
                    if (world.getChunk(cx, cz) == null) continue
                    val key = world.chunkKey(cx, cz)
                    if (world.isChunkDirty(cx, cz) || !gpuChunks.containsKey(key)) {
                        gpuChunks[key]?.release()
                        val cpuMesh = ChunkMeshAndroid.buildChunkMesh(world, cx, cz)
                        gpuChunks[key] = GpuChunkMesh(cpuMesh)
                        world.clearChunkDirty(cx, cz)
                        built++
                        if (built >= 4) return
                    }
                }
            }
        }
    }

    private fun renderSkyPass(simulation: GameSimulation, camera: Camera3D, atmosphere: AtmosphereState) {
        GLES20.glDisable(GLES20.GL_DEPTH_TEST)
        GLES20.glDepthMask(false)
        GLES20.glDisable(GLES20.GL_CULL_FACE)

        // 1. 3D Gradient Skybox Sphere centered on camera eye
        skyShader.use()
        val skyPosAttr = skyShader.attrib("aPos")
        GLES20.glEnableVertexAttribArray(skyPosAttr)
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, camera.eyeX, camera.eyeY, camera.eyeZ)
        Matrix.multiplyMM(mvpMatrix, 0, camera.vpMatrix, 0, modelMatrix, 0)
        skyShader.setMat4("uMvp", mvpMatrix)
        skyShader.setVec3("uZenithColor", atmosphere.skyTopR, atmosphere.skyTopG, atmosphere.skyTopB)
        skyShader.setVec3("uHorizonColor", atmosphere.skyHorizonR, atmosphere.skyHorizonG, atmosphere.skyHorizonB)
        skyShader.setVec3("uGlowColor", atmosphere.glowR, atmosphere.glowG, atmosphere.glowB)
        skyShader.setVec3("uSunDir", atmosphere.sunDirX, atmosphere.sunDirY, atmosphere.sunDirZ)
        skyShader.setFloat("uGlowStrength", atmosphere.glowStrength)

        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, skyVboId)
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, skyIboId)
        GLES20.glVertexAttribPointer(skyPosAttr, 3, GLES20.GL_FLOAT, false, 12, 0)
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, skyIndexCount, GLES20.GL_UNSIGNED_SHORT, 0)
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, 0)
        GLES20.glDisableVertexAttribArray(skyPosAttr)

        GLES20.glEnable(GLES20.GL_CULL_FACE)

        // 2. Blended rotating starfield (fades out at noon, peaks at midnight & space worlds)
        if (atmosphere.starAlpha > 0.02f) {
            GLES20.glEnable(GLES20.GL_BLEND)
            GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
            flatShader.use()
            val posAttr = flatShader.attrib("aPos")
            GLES20.glEnableVertexAttribArray(posAttr)

            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, camera.eyeX, camera.eyeY, camera.eyeZ)
            Matrix.rotateM(modelMatrix, 0, atmosphere.dayTimeNormalized * 360f * 0.4f, 0.2f, 1f, 0.1f)
            Matrix.multiplyMM(mvpMatrix, 0, camera.vpMatrix, 0, modelMatrix, 0)
            flatShader.setMat4("uMvp", mvpMatrix)
            flatShader.setVec4("uColor", 0.90f, 0.95f, 1.0f, atmosphere.starAlpha)
            GLES20.glVertexAttribPointer(posAttr, 3, GLES20.GL_FLOAT, false, 0, starVertBuf)
            GLES20.glDrawArrays(GLES20.GL_POINTS, 0, starCount)
            GLES20.glDisableVertexAttribArray(posAttr)
            GLES20.glDisable(GLES20.GL_BLEND)
        }

        // 3. Orbiting Minecraft Sun & Moon / Ringed Planet
        litEntityShader.use()
        val ePosAttr = litEntityShader.attrib("aPos")
        val eNormAttr = litEntityShader.attrib("aNormal")
        val eUvAttr = litEntityShader.attrib("aUv")
        GLES20.glEnableVertexAttribArray(ePosAttr)
        GLES20.glEnableVertexAttribArray(eNormAttr)
        GLES20.glEnableVertexAttribArray(eUvAttr)
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, cubeVboId)
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, cubeIboId)
        GLES20.glVertexAttribPointer(ePosAttr, 3, GLES20.GL_FLOAT, false, ENTITY_STRIDE, 0)
        GLES20.glVertexAttribPointer(eNormAttr, 3, GLES20.GL_FLOAT, false, ENTITY_STRIDE, 12)
        GLES20.glVertexAttribPointer(eUvAttr, 2, GLES20.GL_FLOAT, false, ENTITY_STRIDE, 24)
        litEntityShader.setVec3("uLightDir", atmosphere.lightDirX, atmosphere.lightDirY, atmosphere.lightDirZ)
        litEntityShader.setVec3("uAmbientLight", atmosphere.ambientR, atmosphere.ambientG, atmosphere.ambientB)
        litEntityShader.setVec4("uTexRect", 0f, 0f, 1f, 1f)
        litEntityShader.setFloat("uUseTexture", 0f)

        val pid = simulation.world.planet.id
        val sunAngle = atmosphere.dayTimeNormalized * 2f * PI.toFloat()
        val sx = camera.eyeX + cos(sunAngle) * 86f
        val sy = camera.eyeY + sin(sunAngle) * 76f
        val sz = camera.eyeZ - 32f
        if (sy > camera.eyeY - 12f) {
            val sunSize = when (pid) {
                "mercury" -> 18f
                "sun" -> 16f
                "venus" -> 9.5f
                "mars" -> 5.2f
                "jupiter" -> 3.8f
                "saturn" -> 3.2f
                "uranus" -> 2.6f
                "neptune" -> 2.2f
                else -> 7.5f
            }
            drawLitCube(
                camera.vpMatrix, sx, sy, sz, sunSize, sunSize, sunSize, 0f,
                atmosphere.sunColorR, atmosphere.sunColorG, atmosphere.sunColorB, 1.0f, unlit = true
            )
            if (pid == "sun") {
                // Radiant outer solar corona flare ring
                drawLitCube(
                    camera.vpMatrix, sx, sy, sz, 24f, 24f, 1.2f, 0.35f,
                    1.0f, 0.56f, 0.05f, 1.0f, unlit = true
                )
            }
        }

        when (pid) {
            "earth" -> {
                val mx = camera.eyeX - cos(sunAngle) * 86f
                val my = camera.eyeY - sin(sunAngle) * 76f
                if (my > camera.eyeY - 12f) {
                    drawLitCube(camera.vpMatrix, mx, my, sz, 5.8f, 5.8f, 5.8f, 0f, 0.88f, 0.92f, 1.0f, 1.0f, unlit = true)
                }
            }
            "mars" -> {
                // Phobos & Deimos twin moons orbiting Mars
                val mx = camera.eyeX - cos(sunAngle) * 84f
                val my = camera.eyeY - sin(sunAngle) * 72f
                if (my > camera.eyeY - 12f) {
                    drawLitCube(camera.vpMatrix, mx, my, sz, 3.6f, 2.9f, 3.2f, 0.3f, 0.78f, 0.66f, 0.58f, 1.0f, unlit = true)
                    drawLitCube(camera.vpMatrix, mx + 12f, my + 7f, sz - 8f, 2.0f, 1.8f, 2.0f, 0.6f, 0.85f, 0.76f, 0.70f, 1.0f, unlit = true)
                }
            }
            "moon" -> {
                // Blue-green Earth rising above the Lunar horizon
                val ex = camera.eyeX - 52f
                val ey = camera.eyeY + 34f
                val ez = camera.eyeZ - 48f
                drawLitCube(camera.vpMatrix, ex, ey, ez, 9.5f, 9.5f, 9.5f, 0.35f, 0.16f, 0.52f, 0.95f, 1.0f, unlit = true)
                drawLitCube(camera.vpMatrix, ex + 1.4f, ey + 1.2f, ez + 1.4f, 6.2f, 5.4f, 6.2f, 0.35f, 0.30f, 0.78f, 0.36f, 1.0f, unlit = true)
            }
            "mercury" -> {
                // Scorching coronal flare & inner solar prominence
                val fx = camera.eyeX + 46f
                val fy = camera.eyeY + 40f
                val fz = camera.eyeZ - 54f
                drawLitCube(camera.vpMatrix, fx, fy, fz, 13f, 13f, 13f, 0.25f, 1.0f, 0.65f, 0.20f, 1.0f, unlit = true)
            }
            "venus" -> {
                // Sulfur cloud halo & bright morning star
                val vx = camera.eyeX - 50f
                val vy = camera.eyeY + 36f
                val vz = camera.eyeZ - 48f
                drawLitCube(camera.vpMatrix, vx, vy, vz, 8.2f, 8.2f, 8.2f, 0.2f, 0.96f, 0.78f, 0.34f, 1.0f, unlit = true)
            }
            "jupiter" -> {
                // Giant banded gas planet + Galilean moons
                val jx = camera.eyeX - 50f
                val jy = camera.eyeY + 38f
                val jz = camera.eyeZ - 52f
                drawLitCube(camera.vpMatrix, jx, jy, jz, 12.5f, 11.2f, 12.5f, 0.18f, 0.88f, 0.56f, 0.34f, 1.0f, unlit = true)
                drawLitCube(camera.vpMatrix, jx, jy - 2.2f, jz, 12.8f, 2.4f, 12.8f, 0.18f, 0.78f, 0.26f, 0.16f, 1.0f, unlit = true)
                drawLitCube(camera.vpMatrix, jx + 15f, jy + 5f, jz + 4f, 2.2f, 2.2f, 2.2f, 0f, 0.95f, 0.88f, 0.50f, 1.0f, unlit = true)
            }
            "saturn" -> {
                // Golden globe + wide crystalline ring
                val ax = camera.eyeX - 52f
                val ay = camera.eyeY + 38f
                val az = camera.eyeZ - 50f
                drawLitCube(camera.vpMatrix, ax, ay, az, 9.2f, 8.6f, 9.2f, 0.35f, 0.94f, 0.82f, 0.48f, 1.0f, unlit = true)
                drawLitCube(camera.vpMatrix, ax, ay, az, 21f, 0.7f, 21f, 0.35f, 0.98f, 0.90f, 0.65f, 0.95f, unlit = true)
            }
            "uranus" -> {
                // Ice-cyan globe + steeply tilted ring
                val ux = camera.eyeX - 50f
                val uy = camera.eyeY + 36f
                val uz = camera.eyeZ - 48f
                drawLitCube(camera.vpMatrix, ux, uy, uz, 8.0f, 8.0f, 8.0f, 0.2f, 0.40f, 0.90f, 0.96f, 1.0f, unlit = true)
                drawLitCube(camera.vpMatrix, ux, uy, uz, 1.0f, 16f, 16f, 0.2f, 0.75f, 0.98f, 1.0f, 0.9f, unlit = true)
            }
            "neptune" -> {
                // Deep sapphire globe + icy Triton moon
                val nx = camera.eyeX - 52f
                val ny = camera.eyeY + 38f
                val nz = camera.eyeZ - 50f
                drawLitCube(camera.vpMatrix, nx, ny, nz, 8.4f, 8.4f, 8.4f, 0.25f, 0.18f, 0.42f, 0.98f, 1.0f, unlit = true)
                drawLitCube(camera.vpMatrix, nx + 13f, ny + 6f, nz + 3f, 2.4f, 2.4f, 2.4f, 0f, 0.76f, 0.92f, 1.0f, 1.0f, unlit = true)
            }
            "end" -> {
                // Violet End Void Star & Floating Ring
                val rx = camera.eyeX - 48f
                val ry = camera.eyeY + 42f
                val rz = camera.eyeZ - 48f
                drawLitCube(camera.vpMatrix, rx, ry, rz, 6.5f, 6.5f, 6.5f, 0.4f, 0.78f, 0.25f, 0.96f, 1.0f, unlit = true)
                drawLitCube(camera.vpMatrix, rx, ry, rz, 14f, 0.5f, 14f, 0.4f, 0.0f, 0.92f, 1.0f, 0.90f, unlit = true)
            }
            else -> {
                val rx = camera.eyeX - 58f
                val ry = camera.eyeY + 38f
                val rz = camera.eyeZ - 48f
                drawLitCube(camera.vpMatrix, rx, ry, rz, 6f, 6f, 6f, 0.4f, 0.62f, 0.30f, 0.88f, 1.0f)
                drawLitCube(camera.vpMatrix, rx, ry, rz, 12f, 0.4f, 12f, 0.4f, 0.0f, 0.90f, 1.0f, 0.85f)
            }
        }

        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, 0)
        GLES20.glDisableVertexAttribArray(ePosAttr)
        GLES20.glDisableVertexAttribArray(eNormAttr)
        GLES20.glDisableVertexAttribArray(eUvAttr)
        GLES20.glDepthMask(true)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
    }

    private fun renderTerrainPass(
        camera: Camera3D,
        pcx: Int,
        pcz: Int,
        atmosphere: AtmosphereState,
        fogDensity: Float,
        visionBoost: Float,
        translucent: Boolean
    ) {
        worldShader.use()
        worldShader.setMat4("uMvp", camera.vpMatrix)
        worldShader.setVec3("uViewPos", camera.eyeX, camera.eyeY, camera.eyeZ)
        worldShader.setVec3("uFogColor", atmosphere.fogR, atmosphere.fogG, atmosphere.fogB)
        worldShader.setFloat("uFogDensity", fogDensity)
        worldShader.setVec3(
            "uAmbientLight",
            (atmosphere.ambientR + visionBoost).coerceAtMost(1.22f),
            (atmosphere.ambientG + visionBoost).coerceAtMost(1.22f),
            (atmosphere.ambientB + visionBoost).coerceAtMost(1.24f)
        )

        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, atlasTextureId)
        worldShader.setInt("uTexture", 0)

        val posAttr = worldShader.attrib("aPos")
        val uvAttr = worldShader.attrib("aUv")
        val colAttr = worldShader.attrib("aColor")
        GLES20.glEnableVertexAttribArray(posAttr)
        GLES20.glEnableVertexAttribArray(uvAttr)
        GLES20.glEnableVertexAttribArray(colAttr)

        val radius = PlanetWorld.ACTIVE_CHUNK_RADIUS
        val stride = ChunkMesher.FLOATS_PER_VERTEX * 4
        for (cz in (pcz - radius)..(pcz + radius)) {
            for (cx in (pcx - radius)..(pcx + radius)) {
                if (!camera.isChunkVisible(cx, cz)) continue
                val mesh = gpuChunks[PlanetWorld.chunkKey(cx, cz)] ?: continue
                val vbo = if (translucent) mesh.transVboId else mesh.opaqueVboId
                val ibo = if (translucent) mesh.transIboId else mesh.opaqueIboId
                val count = if (translucent) mesh.transIndexCount else mesh.opaqueIndexCount
                if (vbo == 0 || ibo == 0 || count == 0) continue

                GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vbo)
                GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, ibo)
                GLES20.glVertexAttribPointer(posAttr, 3, GLES20.GL_FLOAT, false, stride, 0)
                GLES20.glVertexAttribPointer(uvAttr, 2, GLES20.GL_FLOAT, false, stride, 3 * 4)
                GLES20.glVertexAttribPointer(colAttr, 4, GLES20.GL_FLOAT, false, stride, 5 * 4)

                GLES20.glDrawElements(GLES20.GL_TRIANGLES, count, GLES20.GL_UNSIGNED_SHORT, 0)
            }
        }

        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, 0)
        GLES20.glDisableVertexAttribArray(posAttr)
        GLES20.glDisableVertexAttribArray(uvAttr)
        GLES20.glDisableVertexAttribArray(colAttr)
    }

    private fun renderEntitiesPass(simulation: GameSimulation, camera: Camera3D, atmosphere: AtmosphereState) {
        litEntityShader.use()
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, mobAtlasTextureId)
        litEntityShader.setInt("uTexture", 0)

        val posAttr = litEntityShader.attrib("aPos")
        val normAttr = litEntityShader.attrib("aNormal")
        val uvAttr = litEntityShader.attrib("aUv")
        GLES20.glEnableVertexAttribArray(posAttr)
        GLES20.glEnableVertexAttribArray(normAttr)
        GLES20.glEnableVertexAttribArray(uvAttr)
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, cubeVboId)
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, cubeIboId)
        GLES20.glVertexAttribPointer(posAttr, 3, GLES20.GL_FLOAT, false, ENTITY_STRIDE, 0)
        GLES20.glVertexAttribPointer(normAttr, 3, GLES20.GL_FLOAT, false, ENTITY_STRIDE, 12)
        GLES20.glVertexAttribPointer(uvAttr, 2, GLES20.GL_FLOAT, false, ENTITY_STRIDE, 24)
        litEntityShader.setVec3("uLightDir", atmosphere.lightDirX, atmosphere.lightDirY, atmosphere.lightDirZ)
        litEntityShader.setVec3("uAmbientLight", atmosphere.ambientR, atmosphere.ambientG, atmosphere.ambientB)

        val mobDrawer = MobCubeDrawer { x, y, z, sx, sy, sz, yawRad, bodyTileId, frontTileId, r, g, b, unlit ->
            if (bodyTileId < 0) {
                drawLitCube(camera.vpMatrix, x, y, z, sx, sy, sz, yawRad, r, g, b, 1f, unlit)
            } else {
                drawTexturedMobCube(camera.vpMatrix, x, y, z, sx, sy, sz, yawRad, bodyTileId, frontTileId, r, g, b, unlit)
            }
        }

        // 1. Third-Person Active Playable Character
        if (simulation.thirdPersonCamera) {
            MobModelRenderer.drawPlayerCharacter(simulation, mobDrawer)
        }

        // 2. Primed Flashing TNT blocks
        for (tnt in simulation.snapshotTnts()) {
            val flash = ((tnt.fuse * 10f).toInt() % 2 == 0)
            val swell = 1.0f + sin(tnt.fuse * 14f) * 0.08f
            drawLitCube(
                camera.vpMatrix, tnt.x + 0.5f, tnt.y + 0.5f, tnt.z + 0.5f,
                swell, swell, swell, 0f,
                if (flash) 1f else 0.86f, if (flash) 1f else 0.21f, if (flash) 1f else 0.15f, 1f, unlit = flash
            )
        }

        // 3. Articulated Minecraft Mobs & Bosses (with authentic 16px textures, proportions & colors)
        for (e in simulation.snapshotEnemies()) {
            MobModelRenderer.drawMob(e, simulation, mobDrawer)
        }

        // 4. Projectiles, Tumbling Throwables & Particles
        for (p in simulation.snapshotProjectiles()) {
            drawLitCube(
                camera.vpMatrix, p.x, p.y, p.z, p.size, p.size * 0.72f, p.size * 1.45f, 0f,
                Color.red(p.color) / 255f, Color.green(p.color) / 255f, Color.blue(p.color) / 255f, 1f, unlit = true
            )
        }
        for (t in simulation.snapshotThrowables()) {
            val rxDeg = Math.toDegrees(t.rotX.toDouble()).toFloat()
            val ryDeg = Math.toDegrees(t.rotY.toDouble()).toFloat()
            val rzDeg = Math.toDegrees(t.rotZ.toDouble()).toFloat()
            val pr = Color.red(t.primaryColor) / 255f
            val pg = Color.green(t.primaryColor) / 255f
            val pb = Color.blue(t.primaryColor) / 255f
            val ar = Color.red(t.accentColor) / 255f
            val ag = Color.green(t.accentColor) / 255f
            val ab = Color.blue(t.accentColor) / 255f
            if (t.isBottle) {
                // Tumbling 3D bottle: body + glass neck + colored cap
                drawRotatedThrowablePart(camera.vpMatrix, t.x, t.y, t.z, rxDeg, ryDeg, rzDeg, 0f, 0f, 0f, 0.21f, 0.34f, 0.21f, pr, pg, pb, unlit = false)
                drawRotatedThrowablePart(camera.vpMatrix, t.x, t.y, t.z, rxDeg, ryDeg, rzDeg, 0f, 0.22f, 0f, 0.11f, 0.13f, 0.11f, 0.85f, 0.94f, 1.0f, unlit = false)
                drawRotatedThrowablePart(camera.vpMatrix, t.x, t.y, t.z, rxDeg, ryDeg, rzDeg, 0f, 0.30f, 0f, 0.13f, 0.06f, 0.13f, ar, ag, ab, unlit = false)
            } else if (t.isOrb) {
                drawRotatedThrowablePart(camera.vpMatrix, t.x, t.y, t.z, rxDeg, ryDeg, rzDeg, 0f, 0f, 0f, 0.28f, 0.28f, 0.28f, pr, pg, pb, unlit = true)
                drawRotatedThrowablePart(camera.vpMatrix, t.x, t.y, t.z, rxDeg, ryDeg, rzDeg, 0f, 0f, 0f, 0.15f, 0.15f, 0.15f, ar, ag, ab, unlit = true)
            } else {
                drawRotatedThrowablePart(camera.vpMatrix, t.x, t.y, t.z, rxDeg, ryDeg, rzDeg, 0f, 0f, 0f, 0.26f, 0.18f, 0.24f, pr, pg, pb, unlit = false)
            }
        }
        for (pt in simulation.snapshotParticles()) {
            val s = pt.size * (pt.life / pt.maxLife).coerceIn(0.2f, 1f)
            drawLitCube(
                camera.vpMatrix, pt.x, pt.y, pt.z, s, s, s, 0f,
                Color.red(pt.color) / 255f, Color.green(pt.color) / 255f, Color.blue(pt.color) / 255f, 1f, unlit = true
            )
        }

        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, 0)
        GLES20.glDisableVertexAttribArray(posAttr)
        GLES20.glDisableVertexAttribArray(normAttr)
        GLES20.glDisableVertexAttribArray(uvAttr)
    }

    private fun renderTargetWireframe(simulation: GameSimulation, camera: Camera3D) {
        val hit = simulation.currentHit ?: return
        flatShader.use()
        val posAttr = flatShader.attrib("aPos")
        GLES20.glEnableVertexAttribArray(posAttr)

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, hit.x + 0.5f, hit.y + 0.5f, hit.z + 0.5f)
        Matrix.scaleM(modelMatrix, 0, 1.015f, 1.015f, 1.015f)
        Matrix.multiplyMM(mvpMatrix, 0, camera.vpMatrix, 0, modelMatrix, 0)
        flatShader.setMat4("uMvp", mvpMatrix)

        val pulse = if (simulation.miningProgress > 0f) 1.0f else 0.65f
        flatShader.setVec4("uColor", 0.15f, 0.15f, 0.15f, pulse)
        GLES20.glLineWidth(3.0f)
        GLES20.glVertexAttribPointer(posAttr, 3, GLES20.GL_FLOAT, false, 0, wireVertBuf)
        GLES20.glDrawArrays(GLES20.GL_LINES, 0, 24)
        GLES20.glDisableVertexAttribArray(posAttr)
    }

    private fun drawFpPart(
        projMatrix: FloatArray,
        ax: Float, ay: Float, az: Float,
        rxDeg: Float, ryDeg: Float,
        lx: Float, ly: Float, lz: Float,
        sx: Float, sy: Float, sz: Float,
        r: Float, g: Float, b: Float
    ) {
        val rx = rxDeg * PI.toFloat() / 180f
        val ry = ryDeg * PI.toFloat() / 180f
        val y1 = ly * cos(rx) - lz * sin(rx)
        val z1 = ly * sin(rx) + lz * cos(rx)
        val wx = lx * cos(ry) + z1 * sin(ry)
        val wz = -lx * sin(ry) + z1 * cos(ry)

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, ax + wx, ay + y1, az + wz)
        Matrix.rotateM(modelMatrix, 0, ryDeg, 0f, 1f, 0f)
        Matrix.rotateM(modelMatrix, 0, rxDeg, 1f, 0f, 0f)
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
        Matrix.multiplyMM(mvpMatrix, 0, projMatrix, 0, modelMatrix, 0)
        litEntityShader.setMat4("uMvp", mvpMatrix)
        litEntityShader.setMat4("uModel", modelMatrix)
        litEntityShader.setVec4("uColor", r, g, b, 1f)
        litEntityShader.setFloat("uUnlit", 0f)
        litEntityShader.setFloat("uUseTexture", 0f)
        litEntityShader.setVec4("uTexRect", 0f, 0f, 1f, 1f)
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, 36, GLES20.GL_UNSIGNED_SHORT, 0)
    }

    private fun renderFirstPersonTool(simulation: GameSimulation, camera: Camera3D, atmosphere: AtmosphereState) {
        GLES20.glClear(GLES20.GL_DEPTH_BUFFER_BIT)
        litEntityShader.use()
        val posAttr = litEntityShader.attrib("aPos")
        val normAttr = litEntityShader.attrib("aNormal")
        val uvAttr = litEntityShader.attrib("aUv")
        GLES20.glEnableVertexAttribArray(posAttr)
        GLES20.glEnableVertexAttribArray(normAttr)
        GLES20.glEnableVertexAttribArray(uvAttr)
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, cubeVboId)
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, cubeIboId)
        GLES20.glVertexAttribPointer(posAttr, 3, GLES20.GL_FLOAT, false, ENTITY_STRIDE, 0)
        GLES20.glVertexAttribPointer(normAttr, 3, GLES20.GL_FLOAT, false, ENTITY_STRIDE, 12)
        GLES20.glVertexAttribPointer(uvAttr, 2, GLES20.GL_FLOAT, false, ENTITY_STRIDE, 24)
        litEntityShader.setVec3("uLightDir", 0.4f, 0.8f, 0.5f)
        litEntityShader.setVec3(
            "uAmbientLight",
            atmosphere.ambientR.coerceAtLeast(0.55f),
            atmosphere.ambientG.coerceAtLeast(0.57f),
            atmosphere.ambientB.coerceAtLeast(0.62f)
        )
        litEntityShader.setInt("uTexture", 0)

        val swing = sin(simulation.swingAnim * PI.toFloat())
        val bobX = cos(simulation.walkAnim * 0.5f) * 0.015f
        val bobY = sin(simulation.walkAnim) * 0.024f
        val itemId = simulation.heldItemId

        val customCfg = simulation.profile.customCharacterConfig()
        val armStyle = MobModelRenderer.firstPersonArmStyle(simulation.selectedCharacterId, simulation.suitColor, customCfg)
        val charSkin = CharacterCatalog.getById(simulation.selectedCharacterId, customCfg).model.skinArgb
        val cloakMix = if (simulation.phantomCloakTimer > 0f) 0.45f else 0f
        fun tintCloak(base: Float, glow: Float): Float = base * (1f - cloakMix) + glow * cloakMix

        val sr = tintCloak(armStyle.sleeveR, 0.35f).coerceIn(0.14f, 1.0f)
        val sg = tintCloak(armStyle.sleeveG, 0.88f).coerceIn(0.14f, 1.0f)
        val sb = tintCloak(armStyle.sleeveB, 0.98f).coerceIn(0.18f, 1.0f)
        val skinR = tintCloak(Color.red(charSkin) / 255f, 0.40f)
        val skinG = tintCloak(Color.green(charSkin) / 255f, 0.90f)
        val skinB = tintCloak(Color.blue(charSkin) / 255f, 0.98f)
        val glR = tintCloak(armStyle.handR, 0.45f)
        val glG = tintCloak(armStyle.handG, 0.94f)
        val glB = tintCloak(armStyle.handB, 1.0f)
        val armScale = armStyle.thicknessScale

        if (itemId.isBlank()) {
            val ax = 0.44f + bobX - swing * 0.16f
            val ay = -0.34f + bobY - swing * 0.10f
            val az = -0.60f - swing * 0.14f
            val rx = -58f - swing * 38f
            val ry = 22f + swing * 16f
            drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, 0.13f, 0f, 0.135f * armScale, 0.13f, 0.135f * armScale, glR, glG, glB)
            drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, 0.01f, 0f, 0.135f * armScale, 0.16f, 0.135f * armScale, skinR, skinG, skinB)
            drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, -0.14f, 0f, 0.155f * armScale, 0.18f, 0.155f * armScale, sr, sg, sb)
        } else {
            val heldBlock = simulation.selectedBlock
            val isFlatFixture = heldBlock == BlockType.TORCH ||
                heldBlock == BlockType.REDSTONE_TORCH ||
                heldBlock == BlockType.LEVER_OFF ||
                heldBlock == BlockType.LEVER_ON ||
                heldBlock == BlockType.REDSTONE_WIRE ||
                heldBlock == BlockType.REDSTONE_WIRE_ON

            val hc = simulation.heldItemColor
            val hr = Color.red(hc) / 255f
            val hg = Color.green(hc) / 255f
            val hb = Color.blue(hc) / 255f

            when {
                heldBlock != null && !isFlatFixture -> {
                    val ax = 0.45f + bobX - swing * 0.15f
                    val ay = -0.34f + bobY - swing * 0.16f
                    val az = -0.72f - swing * 0.08f
                    val topUv = VoxelTextureAtlas.getUVBounds(VoxelTextureAtlas.getTileId(heldBlock, VoxelTextureAtlas.BlockFace.TOP))
                    val sideUv = VoxelTextureAtlas.getUVBounds(VoxelTextureAtlas.getTileId(heldBlock, VoxelTextureAtlas.BlockFace.SOUTH))

                    GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
                    GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, atlasTextureId)
                    Matrix.setIdentityM(modelMatrix, 0)
                    Matrix.translateM(modelMatrix, 0, ax, ay, az)
                    Matrix.rotateM(modelMatrix, 0, 26f - swing * 32f, 0f, 1f, 0f)
                    Matrix.rotateM(modelMatrix, 0, -12f - swing * 24f, 1f, 0f, 0f)
                    Matrix.scaleM(modelMatrix, 0, 0.25f, 0.25f, 0.25f)
                    Matrix.multiplyMM(mvpMatrix, 0, camera.projMatrix, 0, modelMatrix, 0)
                    litEntityShader.setMat4("uMvp", mvpMatrix)
                    litEntityShader.setMat4("uModel", modelMatrix)
                    litEntityShader.setVec4("uColor", 1f, 1f, 1f, 1f)
                    litEntityShader.setFloat("uUnlit", 0f)
                    litEntityShader.setFloat("uUseTexture", 1f)
                    litEntityShader.setVec4("uTexRect", sideUv.u0, sideUv.v0, sideUv.u1 - sideUv.u0, sideUv.v1 - sideUv.v0)
                    GLES20.glDrawElements(GLES20.GL_TRIANGLES, 24, GLES20.GL_UNSIGNED_SHORT, 0)
                    litEntityShader.setVec4("uTexRect", topUv.u0, topUv.v0, topUv.u1 - topUv.u0, topUv.v1 - topUv.v0)
                    GLES20.glDrawElements(GLES20.GL_TRIANGLES, 12, GLES20.GL_UNSIGNED_SHORT, 48)

                    drawFpPart(camera.projMatrix, 0.56f + bobX - swing * 0.14f, -0.50f + bobY - swing * 0.12f, -0.52f, -54f - swing * 24f, 20f, 0f, 0f, 0f, 0.13f, 0.24f, 0.13f, skinR, skinG, skinB)
                }
                itemId == "STICK" || itemId == "BLAZE_ROD" -> {
                    val ax = 0.43f + bobX - swing * 0.14f
                    val ay = -0.32f + bobY - swing * 0.15f
                    val az = -0.66f - swing * 0.08f
                    val rx = -28f - swing * 52f
                    val ry = 18f + swing * 12f
                    val rr = if (itemId == "BLAZE_ROD") 1.0f else 0.55f
                    val rg = if (itemId == "BLAZE_ROD") 0.72f else 0.37f
                    val rb = if (itemId == "BLAZE_ROD") 0.10f else 0.20f
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0.02f, -0.15f, 0.03f, 0.11f, 0.14f, 0.11f, skinR, skinG, skinB)
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, 0.04f, 0f, 0.055f, 0.42f, 0.055f, rr, rg, rb)
                }
                simulation.equippedToolType == ToolType.PICKAXE -> {
                    val ax = 0.43f + bobX - swing * 0.14f
                    val ay = -0.33f + bobY - swing * 0.15f
                    val az = -0.66f - swing * 0.08f
                    val rx = -24f - swing * 56f
                    val ry = 18f + swing * 14f
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0.02f, -0.15f, 0.02f, 0.11f, 0.13f, 0.11f, skinR, skinG, skinB)
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, -0.02f, 0f, 0.055f, 0.36f, 0.055f, 0.52f, 0.35f, 0.19f)
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, 0.17f, 0f, 0.14f, 0.075f, 0.07f, hr, hg, hb)
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, 0.135f, -0.10f, 0.06f, 0.06f, 0.10f, hr * 0.92f, hg * 0.92f, hb * 0.92f)
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, 0.135f, 0.10f, 0.06f, 0.06f, 0.10f, hr * 0.92f, hg * 0.92f, hb * 0.92f)
                }
                simulation.equippedToolType == ToolType.AXE -> {
                    val ax = 0.43f + bobX - swing * 0.14f
                    val ay = -0.33f + bobY - swing * 0.15f
                    val az = -0.66f - swing * 0.08f
                    val rx = -24f - swing * 56f
                    val ry = 18f + swing * 14f
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0.02f, -0.15f, 0.02f, 0.11f, 0.13f, 0.11f, skinR, skinG, skinB)
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, -0.02f, 0f, 0.055f, 0.36f, 0.055f, 0.52f, 0.35f, 0.19f)
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, 0.14f, -0.02f, 0.075f, 0.11f, 0.10f, hr * 0.85f, hg * 0.85f, hb * 0.85f)
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, 0.11f, -0.10f, 0.045f, 0.17f, 0.10f, hr, hg, hb)
                }
                simulation.equippedToolType == ToolType.SHOVEL -> {
                    val ax = 0.43f + bobX - swing * 0.14f
                    val ay = -0.34f + bobY - swing * 0.15f
                    val az = -0.66f - swing * 0.08f
                    val rx = -26f - swing * 52f
                    val ry = 18f + swing * 12f
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0.02f, -0.15f, 0.02f, 0.11f, 0.13f, 0.11f, skinR, skinG, skinB)
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, -0.01f, 0f, 0.05f, 0.36f, 0.05f, 0.52f, 0.35f, 0.19f)
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, 0.21f, 0f, 0.12f, 0.15f, 0.045f, hr, hg, hb)
                }
                itemId == "weapon_foam_mallet" -> {
                    val ax = 0.43f + bobX - swing * 0.14f
                    val ay = -0.34f + bobY - swing * 0.16f
                    val az = -0.66f - swing * 0.08f
                    val rx = -22f - swing * 62f
                    val ry = 18f + swing * 12f
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0.02f, -0.15f, 0.02f, 0.11f, 0.13f, 0.11f, skinR, skinG, skinB)
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, -0.02f, 0f, 0.055f, 0.36f, 0.055f, 0.55f, 0.37f, 0.20f)
                    // Oversized cartoon red & yellow mallet head
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, 0.21f, 0f, 0.18f, 0.17f, 0.28f, 0.92f, 0.22f, 0.22f)
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, 0.21f, -0.14f, 0.19f, 0.18f, 0.04f, 0.98f, 0.80f, 0.08f)
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, 0.21f, 0.14f, 0.19f, 0.18f, 0.04f, 0.98f, 0.80f, 0.08f)
                }
                simulation.equippedToolType == ToolType.BATON -> {
                    val ax = 0.43f + bobX - swing * 0.14f
                    val ay = -0.34f + bobY - swing * 0.15f
                    val az = -0.66f - swing * 0.08f
                    val rx = -24f - swing * 58f
                    val ry = 16f + swing * 14f
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0.02f, -0.14f, 0.02f, 0.11f, 0.12f, 0.11f, skinR, skinG, skinB)
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, -0.09f, 0f, 0.06f, 0.16f, 0.06f, 0.15f, 0.18f, 0.24f)
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, 0.14f, 0f, 0.055f, 0.36f, 0.055f, 0.75f, 0.82f, 0.90f)
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, 0.32f, 0f, 0.085f, 0.08f, 0.085f, hr, hg, hb)
                }
                simulation.equippedToolType == ToolType.BLASTER -> {
                    val recoilZ = swing * 0.07f
                    val recoilRx = swing * 16f
                    val ax = 0.40f + bobX
                    val ay = -0.30f + bobY + swing * 0.04f
                    val az = -0.64f + recoilZ
                    val rx = -6f + recoilRx
                    val ry = 10f
                    // Player hand + blaster grip
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0.01f, -0.11f, 0.06f, 0.10f, 0.13f, 0.10f, skinR, skinG, skinB)
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, -0.09f, 0.07f, 0.065f, 0.15f, 0.08f, 0.16f, 0.20f, 0.28f)
                    // Main receiver & barrel
                    val bodyW = if (itemId == "weapon_gravity_launcher") 0.13f else 0.095f
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, 0.02f, -0.03f, bodyW, 0.11f, 0.34f, 0.26f, 0.32f, 0.42f)
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, 0.04f, -0.18f, bodyW * 0.72f, 0.07f, 0.18f, 0.14f, 0.18f, 0.26f)
                    // Glowing energy chamber & muzzle
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, 0.055f, -0.02f, bodyW * 0.65f, 0.045f, 0.18f, hr, hg, hb)
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, 0.04f, -0.27f, bodyW * 0.6f, 0.06f, 0.04f, hr, hg, hb)
                }
                itemId == "throw_fizz_bottle" || itemId == "throw_potion_bottle" -> {
                    val ax = 0.42f + bobX - swing * 0.12f
                    val ay = -0.32f + bobY - swing * 0.14f
                    val az = -0.64f - swing * 0.06f
                    val rx = -14f - swing * 32f
                    val ry = 18f - swing * 12f
                    val capR = if (itemId == "throw_fizz_bottle") 0.88f else 0.68f
                    val capG = if (itemId == "throw_fizz_bottle") 0.16f else 0.95f
                    val capB = if (itemId == "throw_fizz_bottle") 0.16f else 0.80f
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0.03f, -0.08f, 0.03f, 0.11f, 0.12f, 0.11f, skinR, skinG, skinB)
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, -0.02f, 0f, 0.13f, 0.20f, 0.13f, hr, hg, hb)
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, 0.11f, 0f, 0.07f, 0.08f, 0.07f, 0.85f, 0.94f, 1.0f)
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, 0.16f, 0f, 0.085f, 0.04f, 0.085f, capR, capG, capB)
                }
                itemId == "throw_smooth_stone" -> {
                    val ax = 0.42f + bobX - swing * 0.12f
                    val ay = -0.33f + bobY - swing * 0.14f
                    val az = -0.64f - swing * 0.06f
                    val rx = -12f - swing * 30f
                    val ry = 22f
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0.03f, -0.09f, 0.04f, 0.12f, 0.12f, 0.12f, skinR, skinG, skinB)
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, 0.01f, 0f, 0.16f, 0.11f, 0.15f, hr, hg, hb)
                }
                itemId == "throw_plasma_orb" -> {
                    val ax = 0.42f + bobX - swing * 0.12f
                    val ay = -0.32f + bobY - swing * 0.14f
                    val az = -0.64f - swing * 0.06f
                    val rx = -12f - swing * 28f
                    val ry = 24f
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0.03f, -0.09f, 0.04f, 0.11f, 0.12f, 0.11f, skinR, skinG, skinB)
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, 0.02f, 0f, 0.16f, 0.16f, 0.16f, hr, hg, hb)
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, 0.02f, 0f, 0.09f, 0.09f, 0.09f, 1f, 1f, 1f)
                }
                simulation.equippedToolType == ToolType.SWORD || simulation.heldItemCategory == ItemCategory.WEAPON -> {
                    val ax = 0.42f + bobX - swing * 0.14f
                    val ay = -0.34f + bobY - swing * 0.16f
                    val az = -0.66f - swing * 0.08f
                    val rx = -24f - swing * 58f
                    val ry = 16f + swing * 12f
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0.02f, -0.14f, 0.02f, 0.11f, 0.12f, 0.11f, skinR, skinG, skinB)
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, -0.09f, 0f, 0.055f, 0.15f, 0.055f, 0.46f, 0.30f, 0.16f)
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, -0.01f, 0f, 0.19f, 0.045f, 0.075f, hr * 0.72f, hg * 0.72f, hb * 0.72f)
                    drawFpPart(camera.projMatrix, ax, ay, az, rx, ry, 0f, 0.21f, 0f, 0.075f, 0.40f, 0.032f, hr, hg, hb)
                }
                else -> {
                    val ax = 0.43f + bobX - swing * 0.13f
                    val ay = -0.30f + bobY - swing * 0.14f
                    val az = -0.66f - swing * 0.07f
                    val uv = ItemIconPixels.getItemTileRect(itemId)
                    GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
                    GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, itemAtlasTextureId)
                    Matrix.setIdentityM(modelMatrix, 0)
                    Matrix.translateM(modelMatrix, 0, ax, ay, az)
                    Matrix.rotateM(modelMatrix, 0, 22f - swing * 18f, 0f, 1f, 0f)
                    Matrix.rotateM(modelMatrix, 0, -14f - swing * 36f, 1f, 0f, 0f)
                    Matrix.scaleM(modelMatrix, 0, 0.22f, 0.22f, 0.035f)
                    Matrix.multiplyMM(mvpMatrix, 0, camera.projMatrix, 0, modelMatrix, 0)
                    litEntityShader.setMat4("uMvp", mvpMatrix)
                    litEntityShader.setMat4("uModel", modelMatrix)
                    litEntityShader.setVec4("uColor", 1f, 1f, 1f, 1f)
                    litEntityShader.setFloat("uUnlit", 0f)
                    litEntityShader.setFloat("uUseTexture", 1f)
                    litEntityShader.setVec4("uTexRect", uv.u0, uv.v0, uv.u1 - uv.u0, uv.v1 - uv.v0)
                    GLES20.glDrawElements(GLES20.GL_TRIANGLES, 36, GLES20.GL_UNSIGNED_SHORT, 0)

                    drawFpPart(camera.projMatrix, 0.54f + bobX - swing * 0.12f, -0.46f + bobY - swing * 0.12f, -0.54f, -54f - swing * 24f, 20f, 0f, 0f, 0f, 0.12f, 0.22f, 0.12f, skinR, skinG, skinB)
                }
            }
        }

        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, 0)
        GLES20.glDisableVertexAttribArray(posAttr)
        GLES20.glDisableVertexAttribArray(normAttr)
        GLES20.glDisableVertexAttribArray(uvAttr)
    }

    private fun drawRotatedThrowablePart(
        vp: FloatArray,
        wx: Float, wy: Float, wz: Float,
        rxDeg: Float, ryDeg: Float, rzDeg: Float,
        lx: Float, ly: Float, lz: Float,
        sx: Float, sy: Float, sz: Float,
        r: Float, g: Float, b: Float,
        unlit: Boolean = false
    ) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, wx, wy, wz)
        Matrix.rotateM(modelMatrix, 0, ryDeg, 0f, 1f, 0f)
        Matrix.rotateM(modelMatrix, 0, rxDeg, 1f, 0f, 0f)
        Matrix.rotateM(modelMatrix, 0, rzDeg, 0f, 0f, 1f)
        Matrix.translateM(modelMatrix, 0, lx, ly, lz)
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
        Matrix.multiplyMM(mvpMatrix, 0, vp, 0, modelMatrix, 0)
        litEntityShader.setMat4("uMvp", mvpMatrix)
        litEntityShader.setMat4("uModel", modelMatrix)
        litEntityShader.setVec4("uColor", r, g, b, 1f)
        litEntityShader.setFloat("uUnlit", if (unlit) 1f else 0f)
        litEntityShader.setFloat("uUseTexture", 0f)
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, 36, GLES20.GL_UNSIGNED_SHORT, 0)
    }

    private fun drawLitCube(
        vp: FloatArray,
        x: Float, y: Float, z: Float,
        sx: Float, sy: Float, sz: Float,
        yawRad: Float,
        r: Float, g: Float, b: Float, a: Float,
        unlit: Boolean = false
    ) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        if (yawRad != 0f) {
            Matrix.rotateM(modelMatrix, 0, -Math.toDegrees(yawRad.toDouble()).toFloat(), 0f, 1f, 0f)
        }
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
        Matrix.multiplyMM(mvpMatrix, 0, vp, 0, modelMatrix, 0)
        litEntityShader.setMat4("uMvp", mvpMatrix)
        litEntityShader.setMat4("uModel", modelMatrix)
        litEntityShader.setVec4("uColor", r, g, b, a)
        litEntityShader.setFloat("uUnlit", if (unlit) 1f else 0f)
        litEntityShader.setFloat("uUseTexture", 0f)
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, 36, GLES20.GL_UNSIGNED_SHORT, 0)
    }

    private fun drawTexturedMobCube(
        vp: FloatArray,
        x: Float, y: Float, z: Float,
        sx: Float, sy: Float, sz: Float,
        yawRad: Float,
        bodyTileId: Int,
        frontTileId: Int,
        r: Float, g: Float, b: Float,
        unlit: Boolean = false
    ) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        if (yawRad != 0f) {
            Matrix.rotateM(modelMatrix, 0, -Math.toDegrees(yawRad.toDouble()).toFloat(), 0f, 1f, 0f)
        }
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
        Matrix.multiplyMM(mvpMatrix, 0, vp, 0, modelMatrix, 0)
        litEntityShader.setMat4("uMvp", mvpMatrix)
        litEntityShader.setMat4("uModel", modelMatrix)
        litEntityShader.setVec4("uColor", r, g, b, 1f)
        litEntityShader.setFloat("uUnlit", if (unlit) 1f else 0f)
        litEntityShader.setFloat("uUseTexture", 1f)

        val bodyRect = MobTextureAtlas.tileRect(bodyTileId)
        if (frontTileId == bodyTileId) {
            litEntityShader.setVec4("uTexRect", bodyRect.u0, bodyRect.v0, bodyRect.uSize, bodyRect.vSize)
            GLES20.glDrawElements(GLES20.GL_TRIANGLES, 36, GLES20.GL_UNSIGNED_SHORT, 0)
        } else {
            // Face 1 (-Z front) uses frontTileId (byte offset 12, 6 indices); remaining 5 faces use bodyTileId
            val frontRect = MobTextureAtlas.tileRect(frontTileId)
            litEntityShader.setVec4("uTexRect", frontRect.u0, frontRect.v0, frontRect.uSize, frontRect.vSize)
            GLES20.glDrawElements(GLES20.GL_TRIANGLES, 6, GLES20.GL_UNSIGNED_SHORT, 12)

            litEntityShader.setVec4("uTexRect", bodyRect.u0, bodyRect.v0, bodyRect.uSize, bodyRect.vSize)
            GLES20.glDrawElements(GLES20.GL_TRIANGLES, 6, GLES20.GL_UNSIGNED_SHORT, 0)
            GLES20.glDrawElements(GLES20.GL_TRIANGLES, 24, GLES20.GL_UNSIGNED_SHORT, 24)
        }
    }

    private fun initStaticGeometry() {
        val h = 0.5f
        val cubeData = floatArrayOf(
            // Face 0: +Z (Back)
            -h, -h,  h,  0f,  0f,  1f, 0f, 1f,
             h, -h,  h,  0f,  0f,  1f, 1f, 1f,
             h,  h,  h,  0f,  0f,  1f, 1f, 0f,
            -h,  h,  h,  0f,  0f,  1f, 0f, 0f,
            // Face 1: -Z (Front)
             h, -h, -h,  0f,  0f, -1f, 0f, 1f,
            -h, -h, -h,  0f,  0f, -1f, 1f, 1f,
            -h,  h, -h,  0f,  0f, -1f, 1f, 0f,
             h,  h, -h,  0f,  0f, -1f, 0f, 0f,
            // Face 2: +X (Right)
             h, -h,  h,  1f,  0f,  0f, 0f, 1f,
             h, -h, -h,  1f,  0f,  0f, 1f, 1f,
             h,  h, -h,  1f,  0f,  0f, 1f, 0f,
             h,  h,  h,  1f,  0f,  0f, 0f, 0f,
            // Face 3: -X (Left)
            -h, -h, -h, -1f,  0f,  0f, 0f, 1f,
            -h, -h,  h, -1f,  0f,  0f, 1f, 1f,
            -h,  h,  h, -1f,  0f,  0f, 1f, 0f,
            -h,  h, -h, -1f,  0f,  0f, 0f, 0f,
            // Face 4: +Y (Top)
            -h,  h,  h,  0f,  1f,  0f, 0f, 1f,
             h,  h,  h,  0f,  1f,  0f, 1f, 1f,
             h,  h, -h,  0f,  1f,  0f, 1f, 0f,
            -h,  h, -h,  0f,  1f,  0f, 0f, 0f,
            // Face 5: -Y (Bottom)
            -h, -h, -h,  0f, -1f,  0f, 0f, 1f,
             h, -h, -h,  0f, -1f,  0f, 1f, 1f,
             h, -h,  h,  0f, -1f,  0f, 1f, 0f,
            -h, -h,  h,  0f, -1f,  0f, 0f, 0f
        )
        val cubeIndices = shortArrayOf(
            0, 1, 2, 0, 2, 3,
            4, 5, 6, 4, 6, 7,
            8, 9, 10, 8, 10, 11,
            12, 13, 14, 12, 14, 15,
            16, 17, 18, 16, 18, 19,
            20, 21, 22, 20, 22, 23
        )
        val vb = ByteBuffer.allocateDirect(cubeData.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
            put(cubeData); position(0)
        }
        val ib = ByteBuffer.allocateDirect(cubeIndices.size * 2).order(ByteOrder.nativeOrder()).asShortBuffer().apply {
            put(cubeIndices); position(0)
        }
        val ids = IntArray(2)
        GLES20.glGenBuffers(2, ids, 0)
        cubeVboId = ids[0]
        cubeIboId = ids[1]
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, cubeVboId)
        GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, cubeData.size * 4, vb, GLES20.GL_STATIC_DRAW)
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, cubeIboId)
        GLES20.glBufferData(GLES20.GL_ELEMENT_ARRAY_BUFFER, cubeIndices.size * 2, ib, GLES20.GL_STATIC_DRAW)
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, 0)

        val wireVerts = floatArrayOf(
            -h,-h,-h, h,-h,-h,  h,-h,-h, h,-h,h,  h,-h,h, -h,-h,h,  -h,-h,h, -h,-h,-h,
            -h, h,-h, h, h,-h,  h, h,-h, h, h,h,  h, h,h, -h, h,h,  -h, h,h, -h, h,-h,
            -h,-h,-h,-h, h,-h,  h,-h,-h, h, h,-h,  h,-h,h, h, h,h,  -h,-h,h,-h, h,h
        )
        wireVertBuf = ByteBuffer.allocateDirect(wireVerts.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
            put(wireVerts); position(0)
        }

        starCount = 320
        val stars = FloatArray(starCount * 3)
        val rng = Random(42)
        for (i in 0 until starCount) {
            val theta = rng.nextFloat() * 2f * PI.toFloat()
            val phi = rng.nextFloat() * PI.toFloat() * 0.65f
            val r = 98f
            stars[i * 3] = r * sin(phi) * cos(theta)
            stars[i * 3 + 1] = r * cos(phi) + 8f
            stars[i * 3 + 2] = r * sin(phi) * sin(theta)
        }
        starVertBuf = ByteBuffer.allocateDirect(stars.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
            put(stars); position(0)
        }

        // Procedural UV Sphere Skybox Dome (radius 115)
        val stacks = 12
        val slices = 20
        val skyRadius = 115f
        val skyVerts = ArrayList<Float>((stacks + 1) * (slices + 1) * 3)
        val skyIndices = ArrayList<Short>(stacks * slices * 6)
        for (st in 0..stacks) {
            val v = st.toFloat() / stacks
            val phi = v * PI.toFloat()
            val y = cos(phi) * skyRadius
            val ringR = sin(phi) * skyRadius
            for (sl in 0..slices) {
                val u = sl.toFloat() / slices
                val theta = u * 2f * PI.toFloat()
                skyVerts.add(cos(theta) * ringR)
                skyVerts.add(y)
                skyVerts.add(sin(theta) * ringR)
            }
        }
        for (st in 0 until stacks) {
            for (sl in 0 until slices) {
                val a = (st * (slices + 1) + sl).toShort()
                val b = ((st + 1) * (slices + 1) + sl).toShort()
                val c = ((st + 1) * (slices + 1) + (sl + 1)).toShort()
                val d = (st * (slices + 1) + (sl + 1)).toShort()
                skyIndices.add(a); skyIndices.add(b); skyIndices.add(c)
                skyIndices.add(a); skyIndices.add(c); skyIndices.add(d)
            }
        }
        skyIndexCount = skyIndices.size
        val svb = ByteBuffer.allocateDirect(skyVerts.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
            for (f in skyVerts) put(f)
            position(0)
        }
        val sib = ByteBuffer.allocateDirect(skyIndices.size * 2).order(ByteOrder.nativeOrder()).asShortBuffer().apply {
            for (s in skyIndices) put(s)
            position(0)
        }
        val skyIds = IntArray(2)
        GLES20.glGenBuffers(2, skyIds, 0)
        skyVboId = skyIds[0]
        skyIboId = skyIds[1]
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, skyVboId)
        GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, skyVerts.size * 4, svb, GLES20.GL_STATIC_DRAW)
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, skyIboId)
        GLES20.glBufferData(GLES20.GL_ELEMENT_ARRAY_BUFFER, skyIndices.size * 2, sib, GLES20.GL_STATIC_DRAW)
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, 0)
    }

    companion object {
        private const val ENTITY_STRIDE = 8 * 4

        private const val SKY_VS = """
            uniform mat4 uMvp;
            attribute vec3 aPos;
            varying vec3 vDir;
            void main() {
                vDir = normalize(aPos);
                gl_Position = uMvp * vec4(aPos, 1.0);
            }
        """

        private const val SKY_FS = """
            precision mediump float;
            uniform vec3 uZenithColor;
            uniform vec3 uHorizonColor;
            uniform vec3 uGlowColor;
            uniform vec3 uSunDir;
            uniform float uGlowStrength;
            varying vec3 vDir;
            void main() {
                vec3 dir = normalize(vDir);
                float h = clamp(dir.y, 0.0, 1.0);
                float horizonCurve = pow(1.0 - h, 2.1);
                vec3 sky = mix(uZenithColor, uHorizonColor, horizonCurve);
                float sunAlign = max(dot(dir, normalize(uSunDir)), 0.0);
                float sunGlow = pow(sunAlign, 5.0) * uGlowStrength * (0.45 + 0.55 * horizonCurve);
                sky = mix(sky, uGlowColor, clamp(sunGlow, 0.0, 0.85));
                gl_FragColor = vec4(sky, 1.0);
            }
        """

        private const val WORLD_VS = """
            uniform mat4 uMvp;
            attribute vec3 aPos;
            attribute vec2 aUv;
            attribute vec4 aColor;
            varying vec2 vUv;
            varying vec4 vColor;
            varying vec3 vWorldPos;
            void main() {
                vUv = aUv;
                vColor = aColor;
                vWorldPos = aPos;
                gl_Position = uMvp * vec4(aPos, 1.0);
            }
        """

        private const val WORLD_FS = """
            precision mediump float;
            uniform sampler2D uTexture;
            uniform vec3 uViewPos;
            uniform vec3 uFogColor;
            uniform float uFogDensity;
            uniform vec3 uAmbientLight;
            varying vec2 vUv;
            varying vec4 vColor;
            varying vec3 vWorldPos;
            void main() {
                vec4 tex = texture2D(uTexture, vUv);
                if (tex.a * vColor.a < 0.08) discard;
                vec3 lit = tex.rgb * vColor.rgb * uAmbientLight;
                float dist = length(vWorldPos - uViewPos);
                float fogFactor = 1.0 - exp(-pow(dist * uFogDensity, 2.0));
                fogFactor = clamp(fogFactor, 0.0, 1.0);
                vec3 finalCol = mix(lit, uFogColor, fogFactor);
                gl_FragColor = vec4(finalCol, tex.a * vColor.a);
            }
        """

        private const val ENTITY_VS = """
            uniform mat4 uMvp;
            uniform mat4 uModel;
            uniform vec4 uTexRect;
            attribute vec3 aPos;
            attribute vec3 aNormal;
            attribute vec2 aUv;
            varying vec3 vNormal;
            varying vec2 vUv;
            void main() {
                vNormal = normalize((uModel * vec4(aNormal, 0.0)).xyz);
                vUv = uTexRect.xy + aUv * uTexRect.zw;
                gl_Position = uMvp * vec4(aPos, 1.0);
            }
        """

        private const val ENTITY_FS = """
            precision mediump float;
            uniform sampler2D uTexture;
            uniform vec4 uColor;
            uniform vec3 uLightDir;
            uniform vec3 uAmbientLight;
            uniform float uUnlit;
            uniform float uUseTexture;
            varying vec3 vNormal;
            varying vec2 vUv;
            void main() {
                vec4 base = uColor;
                if (uUseTexture > 0.5) {
                    vec4 tex = texture2D(uTexture, vUv);
                    base = vec4(tex.rgb * uColor.rgb, tex.a * uColor.a);
                }
                if (base.a < 0.1) discard;
                if (uUnlit > 0.5) {
                    gl_FragColor = base;
                    return;
                }
                vec3 n = normalize(vNormal);
                float diff = max(dot(n, normalize(uLightDir)), 0.0);
                float shade = 0.44 + 0.56 * diff;
                gl_FragColor = vec4(base.rgb * uAmbientLight * shade, base.a);
            }
        """

        private const val FLAT_VS = """
            uniform mat4 uMvp;
            attribute vec3 aPos;
            void main() {
                gl_Position = uMvp * vec4(aPos, 1.0);
                gl_PointSize = 3.0;
            }
        """

        private const val FLAT_FS = """
            precision mediump float;
            uniform vec4 uColor;
            void main() {
                gl_FragColor = uColor;
            }
        """
    }
}
