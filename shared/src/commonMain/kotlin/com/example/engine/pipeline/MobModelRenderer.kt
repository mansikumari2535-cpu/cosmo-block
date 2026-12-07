package com.example.engine.pipeline

import com.example.colorBlue
import com.example.colorGreen
import com.example.colorRed
import com.example.engine.EnemyEntity
import com.example.engine.GameSimulation
import com.example.engine.MobKind
import com.example.data.CUSTOM_CHARACTER_ID
import com.example.data.CharacterAccessoryKind
import com.example.data.CharacterCatalog
import com.example.data.CharacterDef
import com.example.data.CustomCharacterConfig
import com.example.data.CustomFaceStyle
import com.example.data.CustomHairStyle
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

data class CharacterPartCube(
    val x: Float,
    val y: Float,
    val z: Float,
    val sx: Float,
    val sy: Float,
    val sz: Float,
    val yawRad: Float,
    val bodyTileId: Int,
    val frontTileId: Int,
    val r: Float,
    val g: Float,
    val b: Float,
    val unlit: Boolean
)

data class FirstPersonArmStyle(
    val handR: Float,
    val handG: Float,
    val handB: Float,
    val sleeveR: Float,
    val sleeveG: Float,
    val sleeveB: Float,
    val trimR: Float,
    val trimG: Float,
    val trimB: Float,
    val thicknessScale: Float,
    val unlitAccent: Boolean
)

object MobModelRenderer {
    fun firstPersonArmStyle(
        characterId: String,
        suitColor: Int,
        customConfig: CustomCharacterConfig? = null
    ): FirstPersonArmStyle {
        val ch = CharacterCatalog.getById(characterId, customConfig)
        val spec = ch.model
        val scR = colorRed(suitColor) / 255f
        val scG = colorGreen(suitColor) / 255f
        val scB = colorBlue(suitColor) / 255f

        val isDefaultStarter = ch.id == CharacterCatalog.DEFAULT_CHARACTER_ID
        val sleeveR = if (isDefaultStarter) (colorRed(spec.sleeveArgb) / 255f * 0.72f + scR * 0.28f) else (colorRed(spec.sleeveArgb) / 255f)
        val sleeveG = if (isDefaultStarter) (colorGreen(spec.sleeveArgb) / 255f * 0.72f + scG * 0.28f) else (colorGreen(spec.sleeveArgb) / 255f)
        val sleeveB = if (isDefaultStarter) (colorBlue(spec.sleeveArgb) / 255f * 0.72f + scB * 0.28f) else (colorBlue(spec.sleeveArgb) / 255f)

        return FirstPersonArmStyle(
            handR = colorRed(spec.gloveArgb) / 255f,
            handG = colorGreen(spec.gloveArgb) / 255f,
            handB = colorBlue(spec.gloveArgb) / 255f,
            sleeveR = sleeveR.coerceIn(0.05f, 1f),
            sleeveG = sleeveG.coerceIn(0.05f, 1f),
            sleeveB = sleeveB.coerceIn(0.05f, 1f),
            trimR = colorRed(spec.accentArgb) / 255f,
            trimG = colorGreen(spec.accentArgb) / 255f,
            trimB = colorBlue(spec.accentArgb) / 255f,
            thicknessScale = (spec.armWidth / 0.20f).coerceIn(0.75f, 1.38f),
            unlitAccent = spec.accessory in setOf(
                CharacterAccessoryKind.MAGE_HALO,
                CharacterAccessoryKind.CYBER_VISOR,
                CharacterAccessoryKind.PHANTOM_SHROUD,
                CharacterAccessoryKind.ZENITH_WINGS,
                CharacterAccessoryKind.INFERNO_HORNS
            )
        )
    }

    fun drawPlayerSteve(simulation: GameSimulation, drawer: MobCubeDrawer) {
        drawPlayerCharacter(simulation, drawer)
    }

    fun drawPlayerCharacter(simulation: GameSimulation, drawer: MobCubeDrawer) {
        val customCfg = simulation.profile.customCharacterConfig()
        val ch = CharacterCatalog.getById(simulation.selectedCharacterId, customCfg)
        val speedSq = simulation.playerVx * simulation.playerVx + simulation.playerVz * simulation.playerVz
        val animMode = when {
            simulation.swingAnim > 0.05f -> "INTERACT"
            abs(simulation.playerVy) > 0.8f && !simulation.flyMode -> "JUMP"
            simulation.sprintMode && speedSq > 1.2f -> "RUN"
            speedSq > 0.1f -> "WALK"
            else -> "IDLE"
        }
        emitCharacterGeometry(
            ch = ch,
            customConfig = if (ch.id == CUSTOM_CHARACTER_ID) customCfg else null,
            px = simulation.playerX,
            py = simulation.playerY,
            pz = simulation.playerZ,
            yaw = simulation.yaw,
            walkAnim = simulation.walkAnim,
            swingAnim = simulation.swingAnim,
            ambientTime = simulation.dayTime * 120f,
            animMode = animMode,
            cloaked = simulation.phantomCloakTimer > 0f,
            drawer = drawer
        )
    }

    fun buildCharacterPreviewParts(
        characterId: String,
        animTimeSec: Float,
        animMode: String = "IDLE",
        yawRad: Float = 0f,
        customConfig: CustomCharacterConfig? = null
    ): List<CharacterPartCube> {
        val ch = CharacterCatalog.getById(characterId, customConfig)
        val walkRate = when (animMode.uppercase()) {
            "RUN" -> 11f
            "WALK" -> 6.5f
            "JUMP" -> 4.0f
            "INTERACT" -> 5.0f
            else -> 2.0f
        }
        val swingProgress = if (animMode.uppercase() == "INTERACT") ((animTimeSec * 1.4f) % 1f) else 0f
        val list = ArrayList<CharacterPartCube>(28)
        emitCharacterGeometry(
            ch = ch,
            customConfig = if (ch.id == CUSTOM_CHARACTER_ID) (customConfig ?: CustomCharacterConfig()) else null,
            px = 0f,
            py = 0f,
            pz = 0f,
            yaw = yawRad,
            walkAnim = animTimeSec * walkRate,
            swingAnim = swingProgress,
            ambientTime = animTimeSec,
            animMode = animMode.uppercase(),
            cloaked = false,
            drawer = { x, y, z, sx, sy, sz, yaw, bodyTile, frontTile, r, g, b, unlit ->
                list.add(CharacterPartCube(x, y, z, sx, sy, sz, yaw, bodyTile, frontTile, r, g, b, unlit))
            }
        )
        return list
    }

    private fun emitCharacterGeometry(
        ch: CharacterDef,
        customConfig: CustomCharacterConfig?,
        px: Float,
        py: Float,
        pz: Float,
        yaw: Float,
        walkAnim: Float,
        swingAnim: Float,
        ambientTime: Float,
        animMode: String,
        cloaked: Boolean,
        drawer: MobCubeDrawer
    ) {
        val m = ch.model
        val s = m.scale
        val cosY = cos(yaw)
        val sinY = sin(yaw)

        val pr = (colorRed(m.primaryArgb) / 255f) * (if (cloaked) 0.45f else 1f)
        val pg = (colorGreen(m.primaryArgb) / 255f) * (if (cloaked) 0.45f else 1f)
        val pb = (colorBlue(m.primaryArgb) / 255f) * (if (cloaked) 0.65f else 1f)

        val sr = (colorRed(m.secondaryArgb) / 255f) * (if (cloaked) 0.45f else 1f)
        val sg = (colorGreen(m.secondaryArgb) / 255f) * (if (cloaked) 0.45f else 1f)
        val sb = (colorBlue(m.secondaryArgb) / 255f) * (if (cloaked) 0.65f else 1f)

        val ar = colorRed(m.accentArgb) / 255f
        val ag = colorGreen(m.accentArgb) / 255f
        val ab = colorBlue(m.accentArgb) / 255f

        val glR = colorRed(m.gloveArgb) / 255f
        val glG = colorGreen(m.gloveArgb) / 255f
        val glB = colorBlue(m.gloveArgb) / 255f

        val slR = colorRed(m.sleeveArgb) / 255f
        val slG = colorGreen(m.sleeveArgb) / 255f
        val slB = colorBlue(m.sleeveArgb) / 255f

        val walkAmp = when (animMode) {
            "RUN" -> 0.34f
            "WALK" -> 0.22f
            "JUMP" -> 0.14f
            "IDLE" -> 0.03f
            else -> 0.14f
        }
        val swing = sin(walkAnim) * walkAmp
        val breathe = sin(ambientTime * 2.5f) * 0.025f
        val hoverBob = if (m.accessory in setOf(
                CharacterAccessoryKind.MAGE_HALO,
                CharacterAccessoryKind.PHANTOM_SHROUD,
                CharacterAccessoryKind.ZENITH_WINGS
            )
        ) sin(ambientTime * 3.4f) * 0.08f else 0f

        val jumpLift = if (animMode == "JUMP") abs(sin(walkAnim)) * 0.12f else 0f
        val armSwing = if (swingAnim > 0f) sin(swingAnim * PI.toFloat()) * 0.55f else -swing
        val baseY = py + jumpLift + hoverBob

        fun part(
            rightOff: Float,
            yOff: Float,
            fwdOff: Float,
            sx: Float,
            sy: Float,
            sz: Float,
            bodyTile: Int,
            frontTile: Int,
            r: Float,
            g: Float,
            b: Float,
            unlit: Boolean = false
        ) {
            val wx = px + cosY * rightOff + sinY * fwdOff
            val wy = baseY + yOff
            val wz = pz + sinY * rightOff - cosY * fwdOff
            drawer.drawCube(wx, wy, wz, sx, sy, sz, yaw, bodyTile, frontTile, r, g, b, unlit)
        }

        val legH = m.legHeight * s
        val legW = m.legWidth * s
        val torsoH = m.torsoHeight * s
        val torsoW = m.torsoWidth * s
        val torsoD = m.torsoDepth * s
        val armW = m.armWidth * s
        val armH = m.armHeight * s
        val headSize = 0.50f * m.headScale * s

        val legCenterY = legH * 0.5f
        val torsoCenterY = legH + torsoH * 0.5f + breathe * 0.4f
        val headCenterY = legH + torsoH + headSize * 0.52f + breathe
        val legOffsetX = (torsoW * 0.27f).coerceAtLeast(legW * 0.6f)
        val armOffsetX = torsoW * 0.5f + armW * 0.58f
        val armCenterY = legH + torsoH - armH * 0.48f + breathe * 0.5f

        // 1. Legs with distinct stance & stride
        val legStride = if (animMode == "JUMP") 0.16f else swing
        part(-legOffsetX, legCenterY, legStride, legW, legH, legW, -1, -1, sr, sg, sb)
        part(legOffsetX, legCenterY, -legStride, legW, legH, legW, -1, -1, sr, sg, sb)
        // Boot cuffs
        part(-legOffsetX, 0.08f * s, legStride, legW * 1.08f, 0.14f * s, legW * 1.12f, -1, -1, glR, glG, glB)
        part(legOffsetX, 0.08f * s, -legStride, legW * 1.08f, 0.14f * s, legW * 1.12f, -1, -1, glR, glG, glB)

        // 2. Torso
        part(0f, torsoCenterY, 0f, torsoW, torsoH, torsoD, -1, -1, pr, pg, pb)
        // Chest emblem/belt trim
        part(0f, legH + 0.10f * s, 0f, torsoW * 1.04f, 0.10f * s, torsoD * 1.06f, -1, -1, ar, ag, ab, unlit = m.accessory == CharacterAccessoryKind.ZENITH_WINGS)

        // 3. Arms + Distinct Gloves/Gauntlets
        val lArmFwd = if (animMode == "JUMP") 0.14f else -swing * 0.85f
        val rArmFwd = if (animMode == "INTERACT") armSwing * 0.72f else if (animMode == "JUMP") 0.14f else swing * 0.85f
        part(-armOffsetX, armCenterY, lArmFwd, armW, armH * 0.70f, armW, -1, -1, slR, slG, slB)
        part(-armOffsetX, armCenterY - armH * 0.44f, lArmFwd + armSwing * 0.08f, armW * 1.04f, armH * 0.30f, armW * 1.04f, -1, -1, glR, glG, glB)

        part(armOffsetX, armCenterY, rArmFwd, armW, armH * 0.70f, armW, -1, -1, slR, slG, slB)
        part(armOffsetX, armCenterY - armH * 0.44f, rArmFwd + (if (swingAnim > 0f) 0.18f * armSwing else 0f), armW * 1.04f, armH * 0.30f, armW * 1.04f, -1, -1, glR, glG, glB)

        // 4. Head (textured front face for 20 heroes, or procedural skin + eyes + hair for Custom Explorer)
        if (ch.id == CUSTOM_CHARACTER_ID && customConfig != null) {
            val skr = (colorRed(customConfig.skinColor) / 255f) * (if (cloaked) 0.5f else 1f)
            val skg = (colorGreen(customConfig.skinColor) / 255f) * (if (cloaked) 0.5f else 1f)
            val skb = (colorBlue(customConfig.skinColor) / 255f) * (if (cloaked) 0.7f else 1f)
            val hr = colorRed(customConfig.hairColor) / 255f
            val hg = colorGreen(customConfig.hairColor) / 255f
            val hb = colorBlue(customConfig.hairColor) / 255f
            val er = colorRed(customConfig.eyeColor) / 255f
            val eg = colorGreen(customConfig.eyeColor) / 255f
            val eb = colorBlue(customConfig.eyeColor) / 255f

            // Base skin head cube
            part(0f, headCenterY, 0f, headSize, headSize, headSize, -1, -1, skr, skg, skb, unlit = cloaked)

            // Procedural 3D Eyes & Face Expressions on front (+fwd)
            val faceFwd = headSize * 0.505f
            when (customConfig.faceStyle) {
                CustomFaceStyle.CYBER_VISOR -> {
                    part(0f, headCenterY + 0.02f * s, faceFwd, headSize * 0.84f, 0.11f * s, 0.04f, -1, -1, er, eg, eb, unlit = true)
                    part(0f, headCenterY - 0.12f * s, faceFwd, 0.16f * s, 0.04f * s, 0.03f, -1, -1, 0.25f, 0.25f, 0.30f)
                }
                CustomFaceStyle.FIERCE -> {
                    part(-0.11f * s, headCenterY + 0.03f * s, faceFwd, 0.10f * s, 0.08f * s, 0.03f, -1, -1, er, eg, eb, unlit = true)
                    part(0.11f * s, headCenterY + 0.03f * s, faceFwd, 0.10f * s, 0.08f * s, 0.03f, -1, -1, er, eg, eb, unlit = true)
                    part(-0.11f * s, headCenterY + 0.09f * s, faceFwd + 0.01f, 0.12f * s, 0.03f * s, 0.02f, -1, -1, hr, hg, hb)
                    part(0.11f * s, headCenterY + 0.09f * s, faceFwd + 0.01f, 0.12f * s, 0.03f * s, 0.02f, -1, -1, hr, hg, hb)
                    part(0f, headCenterY - 0.13f * s, faceFwd, 0.16f * s, 0.04f * s, 0.02f, -1, -1, 0.45f, 0.20f, 0.20f)
                }
                CustomFaceStyle.CHEERFUL -> {
                    part(-0.11f * s, headCenterY + 0.02f * s, faceFwd, 0.09f * s, 0.10f * s, 0.03f, -1, -1, er, eg, eb)
                    part(0.11f * s, headCenterY + 0.02f * s, faceFwd, 0.09f * s, 0.10f * s, 0.03f, -1, -1, er, eg, eb)
                    part(0f, headCenterY - 0.12f * s, faceFwd, 0.18f * s, 0.05f * s, 0.03f, -1, -1, 0.96f, 0.94f, 0.92f)
                }
                CustomFaceStyle.MYSTIC -> {
                    part(-0.11f * s, headCenterY + 0.02f * s, faceFwd, 0.11f * s, 0.09f * s, 0.03f, -1, -1, er, eg, eb, unlit = true)
                    part(0.11f * s, headCenterY + 0.02f * s, faceFwd, 0.11f * s, 0.09f * s, 0.03f, -1, -1, er, eg, eb, unlit = true)
                    part(0f, headCenterY + 0.13f * s, faceFwd, 0.05f * s, 0.05f * s, 0.03f, -1, -1, ar, ag, ab, unlit = true)
                }
                CustomFaceStyle.HEROIC -> {
                    part(-0.13f * s, headCenterY + 0.02f * s, faceFwd, 0.05f * s, 0.08f * s, 0.025f, -1, -1, 0.96f, 0.97f, 1.0f)
                    part(-0.08f * s, headCenterY + 0.02f * s, faceFwd, 0.06f * s, 0.08f * s, 0.028f, -1, -1, er, eg, eb)
                    part(0.13f * s, headCenterY + 0.02f * s, faceFwd, 0.05f * s, 0.08f * s, 0.025f, -1, -1, 0.96f, 0.97f, 1.0f)
                    part(0.08f * s, headCenterY + 0.02f * s, faceFwd, 0.06f * s, 0.08f * s, 0.028f, -1, -1, er, eg, eb)
                    part(0f, headCenterY - 0.13f * s, faceFwd, 0.15f * s, 0.04f * s, 0.025f, -1, -1, 0.55f, 0.34f, 0.25f)
                }
            }

            // Procedural 3D Hair Styles
            when (customConfig.hairStyle) {
                CustomHairStyle.SHORT -> {
                    part(0f, headCenterY + headSize * 0.44f, 0f, headSize * 1.06f, 0.14f * s, headSize * 1.06f, -1, -1, hr, hg, hb)
                    part(0f, headCenterY + headSize * 0.12f, -headSize * 0.46f, headSize * 1.04f, headSize * 0.72f, 0.10f * s, -1, -1, hr, hg, hb)
                }
                CustomHairStyle.SPIKY -> {
                    part(0f, headCenterY + headSize * 0.44f, 0f, headSize * 1.06f, 0.14f * s, headSize * 1.06f, -1, -1, hr, hg, hb)
                    part(-0.14f * s, headCenterY + headSize * 0.58f, 0.05f, 0.12f * s, 0.16f * s, 0.14f * s, -1, -1, hr, hg, hb)
                    part(0.14f * s, headCenterY + headSize * 0.58f, 0.05f, 0.12f * s, 0.16f * s, 0.14f * s, -1, -1, hr, hg, hb)
                    part(0f, headCenterY + headSize * 0.62f, -0.02f, 0.14f * s, 0.20f * s, 0.16f * s, -1, -1, hr, hg, hb)
                    part(0f, headCenterY + headSize * 0.14f, -headSize * 0.46f, headSize * 1.04f, headSize * 0.68f, 0.10f * s, -1, -1, hr, hg, hb)
                }
                CustomHairStyle.LONG_FLOWING -> {
                    part(0f, headCenterY + headSize * 0.44f, 0f, headSize * 1.08f, 0.14f * s, headSize * 1.08f, -1, -1, hr, hg, hb)
                    part(-headSize * 0.51f, headCenterY - 0.06f * s, -0.03f, 0.09f * s, headSize * 1.25f, headSize * 0.72f, -1, -1, hr, hg, hb)
                    part(headSize * 0.51f, headCenterY - 0.06f * s, -0.03f, 0.09f * s, headSize * 1.25f, headSize * 0.72f, -1, -1, hr, hg, hb)
                    part(0f, headCenterY - 0.12f * s, -headSize * 0.48f, headSize * 1.04f, headSize * 1.38f, 0.11f * s, -1, -1, hr, hg, hb)
                }
                CustomHairStyle.BOB_CUT -> {
                    part(0f, headCenterY + headSize * 0.44f, 0f, headSize * 1.08f, 0.14f * s, headSize * 1.08f, -1, -1, hr, hg, hb)
                    part(-headSize * 0.50f, headCenterY + 0.02f * s, 0f, 0.08f * s, headSize * 0.92f, headSize * 0.94f, -1, -1, hr, hg, hb)
                    part(headSize * 0.50f, headCenterY + 0.02f * s, 0f, 0.08f * s, headSize * 0.92f, headSize * 0.94f, -1, -1, hr, hg, hb)
                    part(0f, headCenterY + 0.04f * s, -headSize * 0.47f, headSize * 1.06f, headSize * 0.88f, 0.10f * s, -1, -1, hr, hg, hb)
                }
                CustomHairStyle.MOHAWK -> {
                    part(0f, headCenterY + headSize * 0.56f, 0f, 0.14f * s, 0.24f * s, headSize * 0.98f, -1, -1, hr, hg, hb)
                    part(0f, headCenterY + 0.10f * s, -headSize * 0.47f, 0.14f * s, 0.48f * s, 0.09f * s, -1, -1, hr, hg, hb)
                }
                CustomHairStyle.AFRO -> {
                    part(0f, headCenterY + 0.16f * s, -0.04f, headSize * 1.28f, headSize * 0.86f, headSize * 1.24f, -1, -1, hr, hg, hb)
                }
                CustomHairStyle.HOODED -> {
                    part(0f, headCenterY + 0.12f * s, -0.06f, headSize * 1.16f, headSize * 1.06f, headSize * 1.12f, -1, -1, hr, hg, hb)
                }
                CustomHairStyle.BALD -> Unit
            }
        } else {
            part(0f, headCenterY, 0f, headSize, headSize, headSize, m.bodyTileId, m.mobTileId, 1f, 1f, 1f, unlit = cloaked)
        }

        // 5. Unique 3D Voxel Silhouette & Accessories per Character
        when (m.accessory) {
            CharacterAccessoryKind.NONE -> Unit
            CharacterAccessoryKind.EXPLORER_PACK -> {
                // Expedition backpack + brass compass satchel + visor cap brim
                part(0f, torsoCenterY + 0.04f, -torsoD * 0.85f, torsoW * 0.78f, torsoH * 0.68f, 0.22f, -1, -1, 0.56f, 0.38f, 0.22f)
                part(0f, headCenterY + headSize * 0.38f, headSize * 0.42f, headSize * 1.06f, 0.08f, 0.18f, -1, -1, ar, ag, ab)
            }
            CharacterAccessoryKind.ADVENTURER_CAPE -> {
                // Flowing star-cape + golden star hairpin crest
                part(0f, torsoCenterY - 0.14f, -torsoD * 0.68f - abs(swing) * 0.25f, torsoW * 0.96f, torsoH * 1.05f, 0.08f, -1, -1, sr, sg, sb)
                part(0f, headCenterY + headSize * 0.58f, 0f, 0.18f, 0.14f, 0.18f, -1, -1, ar, ag, ab, unlit = true)
            }
            CharacterAccessoryKind.ASTRONAUT_HELMET -> {
                // Twin O2 tanks + glowing blue chest telemetry + visor rim
                part(-0.14f, torsoCenterY + 0.05f, -torsoD * 0.88f, 0.18f, torsoH * 0.74f, 0.20f, -1, -1, 0.82f, 0.88f, 0.94f)
                part(0.14f, torsoCenterY + 0.05f, -torsoD * 0.88f, 0.18f, torsoH * 0.74f, 0.20f, -1, -1, 0.82f, 0.88f, 0.94f)
                part(0f, torsoCenterY + 0.12f, torsoD * 0.56f, 0.24f, 0.18f, 0.06f, -1, -1, ar, ag, ab, unlit = true)
            }
            CharacterAccessoryKind.WARRIOR_CREST -> {
                // Mohawk flame plume + spiked forearm guards
                part(0f, headCenterY + headSize * 0.64f, -0.04f, 0.12f, 0.24f, headSize * 0.9f, -1, -1, ar, ag, ab, unlit = true)
                part(-armOffsetX - 0.04f, armCenterY + 0.16f, 0f, 0.18f, 0.18f, 0.26f, -1, -1, ar, ag, ab)
                part(armOffsetX + 0.04f, armCenterY + 0.16f, 0f, 0.18f, 0.18f, 0.26f, -1, -1, ar, ag, ab)
            }
            CharacterAccessoryKind.CYBER_VISOR -> {
                // Glowing chest core + dual head telemetry fins
                part(0f, torsoCenterY + 0.10f, torsoD * 0.55f, 0.18f, 0.18f, 0.06f, -1, -1, ar, ag, ab, unlit = true)
                part(-headSize * 0.56f, headCenterY + 0.08f, 0f, 0.08f, 0.26f, 0.16f, -1, -1, ar, ag, ab, unlit = true)
                part(headSize * 0.56f, headCenterY + 0.08f, 0f, 0.08f, 0.26f, 0.16f, -1, -1, ar, ag, ab, unlit = true)
            }
            CharacterAccessoryKind.ALIEN_ANTENNAE -> {
                // Twin glowing xenon antennae + bulbous head crest
                val bob = sin(ambientTime * 5f) * 0.04f
                part(-0.16f, headCenterY + headSize * 0.68f + bob, 0f, 0.06f, 0.26f, 0.06f, -1, -1, ar, ag, ab, unlit = true)
                part(0.16f, headCenterY + headSize * 0.68f - bob, 0f, 0.06f, 0.26f, 0.06f, -1, -1, ar, ag, ab, unlit = true)
                part(-0.16f, headCenterY + headSize * 0.94f + bob, 0f, 0.11f, 0.11f, 0.11f, -1, -1, ar, ag, ab, unlit = true)
                part(0.16f, headCenterY + headSize * 0.94f - bob, 0f, 0.11f, 0.11f, 0.11f, -1, -1, ar, ag, ab, unlit = true)
            }
            CharacterAccessoryKind.SCIENTIST_GOGGLES -> {
                // Flared lower lab-coat tails + atomic canister on back + goggle strap ridge
                part(0f, legH - 0.04f, -0.02f, torsoW * 1.08f, 0.34f, torsoD * 1.12f, -1, -1, 0.94f, 0.97f, 1.0f)
                part(0f, torsoCenterY + 0.04f, -torsoD * 0.80f, 0.24f, 0.40f, 0.20f, -1, -1, ar, ag, ab, unlit = true)
            }
            CharacterAccessoryKind.ENGINEER_RIG -> {
                // Overhead shoulder servo arm + cyan blueprint cylinder
                part(torsoW * 0.45f, torsoCenterY + 0.48f, -0.14f, 0.12f, 0.42f, 0.12f, -1, -1, ar, ag, ab)
                part(torsoW * 0.45f, torsoCenterY + 0.72f, 0.06f, 0.10f, 0.10f, 0.34f, -1, -1, 0.96f, 0.62f, 0.04f)
                part(0f, torsoCenterY + 0.04f, -torsoD * 0.78f, 0.38f, 0.44f, 0.20f, -1, -1, sr, sg, sb)
            }
            CharacterAccessoryKind.SOLDIER_PAULDRONS -> {
                // Heavy layered shoulder pauldrons + chest tactical plate + comms antenna
                part(-armOffsetX, torsoCenterY + torsoH * 0.36f, 0f, armW * 1.45f, 0.24f, 0.36f, -1, -1, ar, ag, ab)
                part(armOffsetX, torsoCenterY + torsoH * 0.36f, 0f, armW * 1.45f, 0.24f, 0.36f, -1, -1, ar, ag, ab)
                part(0.20f, torsoCenterY + 0.58f, -torsoD * 0.70f, 0.05f, 0.38f, 0.05f, -1, -1, 0.7f, 0.75f, 0.8f)
            }
            CharacterAccessoryKind.NINJA_SCARF -> {
                // Crimson flowing scarf tails + angled back katana scabbard
                part(0f, legH + torsoH + 0.02f, 0f, headSize * 1.04f, 0.12f, headSize * 1.04f, -1, -1, ar, ag, ab)
                part(-0.14f, torsoCenterY + 0.08f, -torsoD * 0.76f - abs(swing) * 0.3f, 0.14f, 0.55f, 0.08f, -1, -1, ar, ag, ab)
                part(0.08f, torsoCenterY + 0.18f, -torsoD * 0.70f, 0.08f, 0.86f, 0.08f, -1, -1, 0.18f, 0.20f, 0.26f)
            }
            CharacterAccessoryKind.FROST_CROWN -> {
                // 3-spire crystalline frost crown + glowing cryo back-shards
                part(0f, headCenterY + headSize * 0.66f, 0f, 0.12f, 0.28f, 0.12f, -1, -1, ar, ag, ab, unlit = true)
                part(-0.17f, headCenterY + headSize * 0.58f, 0f, 0.10f, 0.20f, 0.10f, -1, -1, ar, ag, ab, unlit = true)
                part(0.17f, headCenterY + headSize * 0.58f, 0f, 0.10f, 0.20f, 0.10f, -1, -1, ar, ag, ab, unlit = true)
                part(-0.22f, torsoCenterY + 0.24f, -torsoD * 0.78f, 0.12f, 0.44f, 0.12f, -1, -1, ar, ag, ab, unlit = true)
                part(0.22f, torsoCenterY + 0.24f, -torsoD * 0.78f, 0.12f, 0.44f, 0.12f, -1, -1, ar, ag, ab, unlit = true)
            }
            CharacterAccessoryKind.INFERNO_HORNS -> {
                // Curved obsidian & magma horns + molten chest core
                part(-0.22f, headCenterY + headSize * 0.54f, 0.06f, 0.11f, 0.28f, 0.11f, -1, -1, ar, ag, ab, unlit = true)
                part(0.22f, headCenterY + headSize * 0.54f, 0.06f, 0.11f, 0.28f, 0.11f, -1, -1, ar, ag, ab, unlit = true)
                part(0f, torsoCenterY + 0.12f, torsoD * 0.54f, 0.22f, 0.22f, 0.06f, -1, -1, ar, ag, ab, unlit = true)
            }
            CharacterAccessoryKind.PILOT_WINGS -> {
                // Twin swept aero-jet wings + glowing cyan afterburners
                part(-torsoW * 0.95f, torsoCenterY + 0.12f, -torsoD * 0.65f, 0.72f, 0.10f, 0.34f, -1, -1, pr, pg, pb)
                part(torsoW * 0.95f, torsoCenterY + 0.12f, -torsoD * 0.65f, 0.72f, 0.10f, 0.34f, -1, -1, pr, pg, pb)
                part(-0.14f, torsoCenterY - 0.08f, -torsoD * 0.85f, 0.14f, 0.24f, 0.18f, -1, -1, ar, ag, ab, unlit = true)
                part(0.14f, torsoCenterY - 0.08f, -torsoD * 0.85f, 0.14f, 0.24f, 0.18f, -1, -1, ar, ag, ab, unlit = true)
            }
            CharacterAccessoryKind.NATURE_ANTLERS -> {
                // Branching emerald-bark antlers + leaf collar
                part(-0.22f, headCenterY + headSize * 0.60f, 0f, 0.08f, 0.32f, 0.08f, -1, -1, 0.48f, 0.30f, 0.14f)
                part(0.22f, headCenterY + headSize * 0.60f, 0f, 0.08f, 0.32f, 0.08f, -1, -1, 0.48f, 0.30f, 0.14f)
                part(-0.30f, headCenterY + headSize * 0.76f, 0f, 0.14f, 0.10f, 0.10f, -1, -1, ar, ag, ab)
                part(0.30f, headCenterY + headSize * 0.76f, 0f, 0.14f, 0.10f, 0.10f, -1, -1, ar, ag, ab)
            }
            CharacterAccessoryKind.MAGE_HALO -> {
                // Orbiting cosmic mage halo ring + wizard robe skirt
                val orbitX = sin(ambientTime * 2.2f) * 0.16f
                part(0f, headCenterY + headSize * 0.76f, 0f, 0.56f, 0.07f, 0.56f, -1, -1, ar, ag, ab, unlit = true)
                part(orbitX, torsoCenterY + 0.15f, -torsoD * 0.90f, 0.14f, 0.14f, 0.14f, -1, -1, ar, ag, ab, unlit = true)
                part(0f, legH - 0.06f, 0f, torsoW * 1.12f, 0.32f, torsoD * 1.18f, -1, -1, pr, pg, pb)
            }
            CharacterAccessoryKind.TITAN_CORE -> {
                // Colossal chest reactor + oversized shoulder armor blocks
                part(-armOffsetX - 0.04f, torsoCenterY + torsoH * 0.32f, 0f, 0.38f, 0.32f, 0.44f, -1, -1, ar, ag, ab)
                part(armOffsetX + 0.04f, torsoCenterY + torsoH * 0.32f, 0f, 0.38f, 0.32f, 0.44f, -1, -1, ar, ag, ab)
                part(0f, torsoCenterY + 0.14f, torsoD * 0.55f, 0.28f, 0.28f, 0.08f, -1, -1, ar, ag, ab, unlit = true)
            }
            CharacterAccessoryKind.MINI_BOT_ANTENNA -> {
                // Cute glowing spring antenna + miniature chest battery gauge
                val bob = sin(ambientTime * 6f) * 0.04f
                part(0f, headCenterY + headSize * 0.68f + bob, 0f, 0.06f, 0.24f, 0.06f, -1, -1, 0.6f, 0.7f, 0.8f)
                part(0f, headCenterY + headSize * 0.88f + bob, 0f, 0.13f, 0.13f, 0.13f, -1, -1, ar, ag, ab, unlit = true)
            }
            CharacterAccessoryKind.HACKER_HOOD -> {
                // Raised hooded cowl + wrist cyber-deck projector
                part(0f, headCenterY + headSize * 0.16f, -0.05f, headSize * 1.14f, headSize * 0.96f, headSize * 1.14f, -1, -1, pr, pg, pb)
                part(-armOffsetX, armCenterY - 0.12f, lArmFwd + 0.06f, armW * 1.32f, 0.16f, armW * 1.45f, -1, -1, ar, ag, ab, unlit = true)
            }
            CharacterAccessoryKind.PHANTOM_SHROUD -> {
                // Tattered spectral shroud & orbiting void wisps
                val wisp = sin(ambientTime * 3.5f) * 0.14f
                part(0f, torsoCenterY - 0.12f, -torsoD * 0.66f, torsoW * 1.06f, torsoH * 1.14f, 0.10f, -1, -1, sr, sg, sb)
                part(-0.56f, torsoCenterY + 0.20f + wisp, 0f, 0.13f, 0.20f, 0.13f, -1, -1, ar, ag, ab, unlit = true)
                part(0.56f, torsoCenterY + 0.20f - wisp, 0f, 0.13f, 0.20f, 0.13f, -1, -1, ar, ag, ab, unlit = true)
            }
            CharacterAccessoryKind.ZENITH_WINGS -> {
                // Celestial golden crown + grand starlight wing-arrays + core
                val flap = sin(ambientTime * 3.2f) * 0.06f
                part(0f, headCenterY + headSize * 0.62f, 0f, headSize * 0.96f, 0.14f, headSize * 0.96f, -1, -1, 0.98f, 0.78f, 0.12f, unlit = true)
                part(0f, headCenterY + headSize * 0.78f, 0f, 0.16f, 0.18f, 0.16f, -1, -1, ar, ag, ab, unlit = true)
                part(-0.62f, torsoCenterY + 0.26f + flap, -torsoD * 0.72f, 0.78f, 0.20f, 0.12f, -1, -1, ar, ag, ab, unlit = true)
                part(0.62f, torsoCenterY + 0.26f + flap, -torsoD * 0.72f, 0.78f, 0.20f, 0.12f, -1, -1, ar, ag, ab, unlit = true)
                part(-0.48f, torsoCenterY - 0.04f - flap, -torsoD * 0.76f, 0.56f, 0.16f, 0.10f, -1, -1, 0.98f, 0.78f, 0.12f, unlit = true)
                part(0.48f, torsoCenterY - 0.04f - flap, -torsoD * 0.76f, 0.56f, 0.16f, 0.10f, -1, -1, 0.98f, 0.78f, 0.12f, unlit = true)
            }
        }
    }

    fun drawMob(enemy: EnemyEntity, simulation: GameSimulation, drawer: MobCubeDrawer) {
        val x = enemy.x
        val y = enemy.y
        val z = enemy.z
        val s = enemy.scale
        val yaw = enemy.yaw
        val cosY = cos(yaw)
        val sinY = sin(yaw)
        val walk = sin(enemy.walkCycle) * 0.25f * s

        val flash = enemy.hitFlashTimer > 0f
        val pr = if (flash) 1.0f else colorRed(enemy.primaryColor) / 255f
        val pg = if (flash) 0.3f else colorGreen(enemy.primaryColor) / 255f
        val pb = if (flash) 0.3f else colorBlue(enemy.primaryColor) / 255f
        val ar = if (flash) 1.0f else colorRed(enemy.accentColor) / 255f
        val ag = if (flash) 0.5f else colorGreen(enemy.accentColor) / 255f
        val ab = if (flash) 0.5f else colorBlue(enemy.accentColor) / 255f

        val bodyTile = enemy.kind.bodyTileId
        val frontTile = enemy.kind.frontTileId

        when (enemy.kind) {
            MobKind.SPIDER, MobKind.MARTIAN_SCORPION, MobKind.SOLAR_SCARAB, MobKind.ACID_CRAWLER -> {
                // Broad abdomen + head + 4 articulated leg pairs
                drawer.drawCube(x, y + 0.45f * s, z, 0.9f * s, 0.48f * s, 1.15f * s, yaw, bodyTile, frontTile, pr, pg, pb, false)
                drawer.drawCube(x + sinY * 0.65f * s, y + 0.50f * s, z - cosY * 0.65f * s, 0.52f * s, 0.42f * s, 0.48f * s, yaw, frontTile, frontTile, ar, ag, ab, true)
                for (i in -1..1) {
                    val off = i * 0.32f * s
                    drawer.drawCube(x - cosY * 0.6f * s + sinY * off, y + 0.26f * s, z - sinY * 0.6f * s - cosY * off, 0.55f * s, 0.14f * s, 0.14f * s, yaw, -1, -1, pr, pg, pb, false)
                    drawer.drawCube(x + cosY * 0.6f * s + sinY * off, y + 0.26f * s, z + sinY * 0.6f * s - cosY * off, 0.55f * s, 0.14f * s, 0.14f * s, yaw, -1, -1, pr, pg, pb, false)
                }
            }
            MobKind.PIG, MobKind.COW, MobKind.SHEEP -> {
                // Quadruped body + head + 4 short legs
                drawer.drawCube(x, y + 0.65f * s, z, 0.65f * s, 0.55f * s, 1.0f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                drawer.drawCube(x + sinY * 0.6f * s, y + 0.85f * s, z - cosY * 0.6f * s, 0.48f * s, 0.48f * s, 0.48f * s, yaw, frontTile, frontTile, ar, ag, ab, false)
                drawer.drawCube(x - cosY * 0.2f * s + sinY * 0.35f * s, y + 0.25f * s, z - sinY * 0.2f * s - cosY * 0.35f * s + walk * 0.2f, 0.18f * s, 0.45f * s, 0.18f * s, yaw, -1, -1, pr, pg, pb, false)
                drawer.drawCube(x + cosY * 0.2f * s + sinY * 0.35f * s, y + 0.25f * s, z + sinY * 0.2f * s - cosY * 0.35f * s - walk * 0.2f, 0.18f * s, 0.45f * s, 0.18f * s, yaw, -1, -1, pr, pg, pb, false)
                drawer.drawCube(x - cosY * 0.2f * s - sinY * 0.35f * s, y + 0.25f * s, z - sinY * 0.2f * s + cosY * 0.35f * s - walk * 0.2f, 0.18f * s, 0.45f * s, 0.18f * s, yaw, -1, -1, pr, pg, pb, false)
                drawer.drawCube(x + cosY * 0.2f * s - sinY * 0.35f * s, y + 0.25f * s, z + sinY * 0.2f * s + cosY * 0.35f * s + walk * 0.2f, 0.18f * s, 0.45f * s, 0.18f * s, yaw, -1, -1, pr, pg, pb, false)
            }
            MobKind.CHICKEN -> {
                drawer.drawCube(x, y + 0.42f * s, z, 0.36f * s, 0.36f * s, 0.46f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                drawer.drawCube(x + sinY * 0.24f * s, y + 0.68f * s, z - cosY * 0.24f * s, 0.26f * s, 0.30f * s, 0.26f * s, yaw, frontTile, frontTile, ar, ag, ab, false)
                drawer.drawCube(x - cosY * 0.10f * s, y + 0.14f * s, z - sinY * 0.10f * s, 0.08f * s, 0.28f * s, 0.08f * s, yaw, -1, -1, 0.95f, 0.62f, 0.05f, false)
                drawer.drawCube(x + cosY * 0.10f * s, y + 0.14f * s, z + sinY * 0.10f * s, 0.08f * s, 0.28f * s, 0.08f * s, yaw, -1, -1, 0.95f, 0.62f, 0.05f, false)
            }
            MobKind.SOLAR_SERAPH, MobKind.PLASMA_WRAITH, MobKind.SULFUR_WRAITH, MobKind.GALE_SPARK,
            MobKind.CRYO_WRAITH, MobKind.FROST_SHADE, MobKind.ABYSSAL_DRIFTER, MobKind.BLAZE_SENTINEL -> {
                // Floating cosmic wraith with hovering core & orbiting crystals/wings
                val bob = sin(simulation.dayTime * 30f + x) * 0.14f * s
                drawer.drawCube(x, y + 1.05f * s + bob, z, 0.48f * s, 0.78f * s, 0.36f * s, yaw, bodyTile, frontTile, pr, pg, pb, false)
                drawer.drawCube(x, y + 1.66f * s + bob, z, 0.46f * s, 0.46f * s, 0.46f * s, yaw, frontTile, frontTile, ar, ag, ab, true)
                drawer.drawCube(x - cosY * 0.52f * s, y + 1.15f * s - bob, z - sinY * 0.52f * s, 0.16f * s, 0.55f * s, 0.16f * s, yaw, -1, -1, ar, ag, ab, true)
                drawer.drawCube(x + cosY * 0.52f * s, y + 1.15f * s - bob, z + sinY * 0.52f * s, 0.16f * s, 0.55f * s, 0.16f * s, yaw, -1, -1, ar, ag, ab, true)
            }
            MobKind.CRATER_GOLEM, MobKind.MAGMA_BRUTE, MobKind.SCORCH_GOLEM, MobKind.STORM_LEVIATHAN,
            MobKind.RING_SENTINEL, MobKind.GLACIER_STALKER, MobKind.TRIDENT_GUARD -> {
                // Heavy armored planetary sentinel / golem
                drawer.drawCube(x - cosY * 0.18f * s, y + 0.42f * s, z - sinY * 0.18f * s + walk * 0.2f, 0.28f * s, 0.78f * s, 0.28f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                drawer.drawCube(x + cosY * 0.18f * s, y + 0.42f * s, z + sinY * 0.18f * s - walk * 0.2f, 0.28f * s, 0.78f * s, 0.28f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                drawer.drawCube(x, y + 1.18f * s, z, 0.86f * s, 0.82f * s, 0.44f * s, yaw, bodyTile, frontTile, pr, pg, pb, false)
                drawer.drawCube(x, y + 1.82f * s, z, 0.54f * s, 0.50f * s, 0.50f * s, yaw, frontTile, frontTile, ar, ag, ab, enemy.isBoss)
                drawer.drawCube(x - cosY * 0.60f * s, y + 1.05f * s, z - sinY * 0.60f * s - walk * 0.25f, 0.26f * s, 0.96f * s, 0.26f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                drawer.drawCube(x + cosY * 0.60f * s, y + 1.05f * s, z + sinY * 0.60f * s + walk * 0.25f, 0.26f * s, 0.96f * s, 0.26f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
            }
            MobKind.VERITY_WARDEN -> {
                // Tall Deep Dark Warden with wide sculpted shoulders, glowing cyan rib core, and ear tendrils
                drawer.drawCube(x, y + 0.45f * s, z, 0.38f * s, 0.9f * s, 0.38f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                drawer.drawCube(x, y + 1.25f * s, z, 1.05f * s, 0.95f * s, 0.56f * s, yaw, bodyTile, frontTile, pr, pg, pb, false)
                // Glowing cyan Verity Sonic Heart
                drawer.drawCube(x + sinY * 0.22f * s, y + 1.25f * s, z - cosY * 0.22f * s, 0.44f * s, 0.44f * s, 0.2f * s, yaw, -1, -1, ar, ag, ab, true)
                // Huge head + acoustic horns
                drawer.drawCube(x, y + 1.98f * s, z, 0.72f * s, 0.62f * s, 0.56f * s, yaw, frontTile, frontTile, pr, pg, pb, false)
                drawer.drawCube(x - cosY * 0.52f * s, y + 2.15f * s, z - sinY * 0.52f * s, 0.32f * s, 0.42f * s, 0.14f * s, yaw, -1, -1, ar, ag, ab, true)
                drawer.drawCube(x + cosY * 0.52f * s, y + 2.15f * s, z + sinY * 0.52f * s, 0.32f * s, 0.42f * s, 0.14f * s, yaw, -1, -1, ar, ag, ab, true)
                // Heavy arms
                drawer.drawCube(x - cosY * 0.72f * s, y + 1.05f * s, z - sinY * 0.72f * s, 0.28f * s, 1.05f * s, 0.28f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                drawer.drawCube(x + cosY * 0.72f * s, y + 1.05f * s, z + sinY * 0.72f * s, 0.28f * s, 1.05f * s, 0.28f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
            }
            MobKind.WITHER_BOSS -> {
                // Iconic hovering 3-headed Wither Boss (ribbed spine + T-shoulders + 3 skulls)
                val bob = sin(simulation.dayTime * 36f + x) * 0.16f * s
                val bodyY = y + bob
                // Ribbed obsidian spine & lower tail
                drawer.drawCube(x - sinY * 0.16f * s, bodyY + 0.35f * s, z + cosY * 0.16f * s, 0.24f * s, 0.62f * s, 0.24f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                drawer.drawCube(x, bodyY + 0.96f * s, z, 0.42f * s, 0.84f * s, 0.34f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                // Horizontal bone rib rings
                drawer.drawCube(x, bodyY + 1.15f * s, z, 0.72f * s, 0.14f * s, 0.42f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                drawer.drawCube(x, bodyY + 0.82f * s, z, 0.62f * s, 0.14f * s, 0.38f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                // Wide T-bar shoulders
                drawer.drawCube(x, bodyY + 1.48f * s, z, 1.56f * s, 0.26f * s, 0.32f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                // Central Main Skull
                drawer.drawCube(x + sinY * 0.08f * s, bodyY + 1.94f * s, z - cosY * 0.08f * s, 0.56f * s, 0.56f * s, 0.56f * s, yaw, bodyTile, frontTile, 1f, 1f, 1f, true)
                // Left & Right Satellite Skulls
                drawer.drawCube(x - cosY * 0.66f * s, bodyY + 1.82f * s, z - sinY * 0.66f * s, 0.40f * s, 0.40f * s, 0.40f * s, yaw, bodyTile, frontTile, 1f, 1f, 1f, true)
                drawer.drawCube(x + cosY * 0.66f * s, bodyY + 1.82f * s, z + sinY * 0.66f * s, 0.40f * s, 0.40f * s, 0.40f * s, yaw, bodyTile, frontTile, 1f, 1f, 1f, true)
                // Glowing Wither Core (brighter when below 50% HP Wither Armor)
                val armored = enemy.hp * 2 <= enemy.maxHp
                drawer.drawCube(x, bodyY + 1.05f * s, z, 0.24f * s, 0.32f * s, 0.40f * s, yaw, -1, -1, if (armored) 0.4f else ar, if (armored) 0.95f else ag, 1.0f, true)
            }
            MobKind.LUMIFOX -> {
                // Agile radiant void-fox with sleek muzzle, glowing starlight twin tails & tall tipped ears
                val hop = abs(sin(simulation.dayTime * 34f + x)) * 0.14f * s
                val tailWag = sin(simulation.dayTime * 28f + z) * 0.22f * s
                // Legs
                drawer.drawCube(x - cosY * 0.18f * s + sinY * 0.26f * s, y + 0.22f * s, z - sinY * 0.18f * s - cosY * 0.26f * s + walk * 0.25f, 0.15f * s, 0.42f * s, 0.15f * s, yaw, -1, -1, pr, pg, pb, false)
                drawer.drawCube(x + cosY * 0.18f * s + sinY * 0.26f * s, y + 0.22f * s, z + sinY * 0.18f * s - cosY * 0.26f * s - walk * 0.25f, 0.15f * s, 0.42f * s, 0.15f * s, yaw, -1, -1, pr, pg, pb, false)
                drawer.drawCube(x - cosY * 0.18f * s - sinY * 0.28f * s, y + 0.22f * s, z - sinY * 0.18f * s + cosY * 0.28f * s - walk * 0.25f, 0.15f * s, 0.42f * s, 0.15f * s, yaw, -1, -1, pr, pg, pb, false)
                drawer.drawCube(x + cosY * 0.18f * s - sinY * 0.28f * s, y + 0.22f * s, z + sinY * 0.18f * s + cosY * 0.28f * s + walk * 0.25f, 0.15f * s, 0.42f * s, 0.15f * s, yaw, -1, -1, pr, pg, pb, false)
                // Sleek fox body + glowing chest ruff
                drawer.drawCube(x, y + 0.58f * s + hop, z, 0.52f * s, 0.44f * s, 0.90f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                // Head + pointed snout + tall ears
                drawer.drawCube(x + sinY * 0.46f * s, y + 0.90f * s + hop, z - cosY * 0.46f * s, 0.46f * s, 0.42f * s, 0.46f * s, yaw, frontTile, frontTile, 1f, 1f, 1f, true)
                drawer.drawCube(x + sinY * 0.72f * s, y + 0.80f * s + hop, z - cosY * 0.72f * s, 0.22f * s, 0.16f * s, 0.22f * s, yaw, -1, -1, 1f, 0.94f, 0.65f, true)
                drawer.drawCube(x - cosY * 0.16f * s + sinY * 0.42f * s, y + 1.24f * s + hop, z - sinY * 0.16f * s - cosY * 0.42f * s, 0.12f * s, 0.26f * s, 0.10f * s, yaw, -1, -1, ar, ag, ab, true)
                drawer.drawCube(x + cosY * 0.16f * s + sinY * 0.42f * s, y + 1.24f * s + hop, z + sinY * 0.16f * s - cosY * 0.42f * s, 0.12f * s, 0.26f * s, 0.10f * s, yaw, -1, -1, ar, ag, ab, true)
                // Twin radiant tails
                drawer.drawCube(x - cosY * 0.14f * s - sinY * 0.66f * s + tailWag * 0.4f, y + 0.76f * s + hop, z - sinY * 0.14f * s + cosY * 0.66f * s, 0.18f * s, 0.20f * s, 0.68f * s, yaw, -1, -1, ar, ag, ab, true)
                drawer.drawCube(x + cosY * 0.14f * s - sinY * 0.66f * s - tailWag * 0.4f, y + 0.76f * s + hop, z + sinY * 0.14f * s + cosY * 0.66f * s, 0.18f * s, 0.20f * s, 0.68f * s, yaw, -1, -1, ar, ag, ab, true)
            }
            MobKind.VOIDLING -> {
                // Sleek hovering obsidian-violet phase stalker with floating scythe arms & orbital wisps
                val hover = sin(simulation.dayTime * 32f + x) * 0.18f * s
                drawer.drawCube(x, y + 0.96f * s + hover, z, 0.42f * s, 0.88f * s, 0.34f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                drawer.drawCube(x, y + 1.68f * s + hover, z, 0.48f * s, 0.48f * s, 0.48f * s, yaw, frontTile, frontTile, 1f, 1f, 1f, true)
                // Curved horn fins + floating rune blades
                drawer.drawCube(x - cosY * 0.46f * s, y + 1.12f * s - hover, z - sinY * 0.46f * s, 0.14f * s, 0.72f * s, 0.22f * s, yaw, -1, -1, ar, ag, ab, true)
                drawer.drawCube(x + cosY * 0.46f * s, y + 1.12f * s - hover, z + sinY * 0.46f * s, 0.14f * s, 0.72f * s, 0.22f * s, yaw, -1, -1, ar, ag, ab, true)
                drawer.drawCube(x - sinY * 0.36f * s, y + 0.42f * s + hover, z + cosY * 0.36f * s, 0.22f * s, 0.22f * s, 0.22f * s, yaw, -1, -1, ar, ag, ab, true)
            }
            MobKind.MAGMOX -> {
                // Heavy horned obsidian-magma void brute with glowing chest forge & curved magma horns
                drawer.drawCube(x - cosY * 0.22f * s, y + 0.42f * s, z - sinY * 0.22f * s + walk * 0.2f, 0.30f * s, 0.82f * s, 0.30f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                drawer.drawCube(x + cosY * 0.22f * s, y + 0.42f * s, z + sinY * 0.22f * s - walk * 0.2f, 0.30f * s, 0.82f * s, 0.30f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                drawer.drawCube(x, y + 1.22f * s, z, 0.96f * s, 0.88f * s, 0.56f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                drawer.drawCube(x + sinY * 0.28f * s, y + 1.24f * s, z - cosY * 0.28f * s, 0.36f * s, 0.36f * s, 0.10f * s, yaw, -1, -1, ar, ag, ab, true)
                drawer.drawCube(x, y + 1.88f * s, z, 0.58f * s, 0.52f * s, 0.52f * s, yaw, frontTile, frontTile, 1f, 1f, 1f, true)
                // Giant magma horns & spiked gauntlets
                drawer.drawCube(x - cosY * 0.34f * s, y + 2.22f * s, z - sinY * 0.34f * s, 0.14f * s, 0.36f * s, 0.14f * s, yaw, -1, -1, ar, ag, ab, true)
                drawer.drawCube(x + cosY * 0.34f * s, y + 2.22f * s, z + sinY * 0.34f * s, 0.14f * s, 0.36f * s, 0.14f * s, yaw, -1, -1, ar, ag, ab, true)
                drawer.drawCube(x - cosY * 0.68f * s, y + 1.08f * s, z - sinY * 0.68f * s - walk * 0.2f, 0.32f * s, 0.98f * s, 0.32f * s, yaw, bodyTile, bodyTile, ar, ag, ab, false)
                drawer.drawCube(x + cosY * 0.68f * s, y + 1.08f * s, z + sinY * 0.68f * s + walk * 0.2f, 0.32f * s, 0.98f * s, 0.32f * s, yaw, bodyTile, bodyTile, ar, ag, ab, false)
            }
            MobKind.CRYSTHORN -> {
                // Faceted prism-crystal sentinel with towering amethyst dorsal crystal spires & crystalline arms
                val pulse = sin(simulation.dayTime * 28f + z) * 0.08f * s
                drawer.drawCube(x - cosY * 0.18f * s, y + 0.42f * s, z - sinY * 0.18f * s + walk * 0.2f, 0.24f * s, 0.78f * s, 0.24f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                drawer.drawCube(x + cosY * 0.18f * s, y + 0.42f * s, z + sinY * 0.18f * s - walk * 0.2f, 0.24f * s, 0.78f * s, 0.24f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                drawer.drawCube(x, y + 1.18f * s, z, 0.74f * s, 0.80f * s, 0.44f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                drawer.drawCube(x, y + 1.82f * s, z, 0.50f * s, 0.52f * s, 0.50f * s, yaw, frontTile, frontTile, 1f, 1f, 1f, true)
                // Dorsal crystal horn spires
                drawer.drawCube(x, y + 2.28f * s + pulse, z, 0.18f * s, 0.46f * s, 0.18f * s, yaw, -1, -1, ar, ag, ab, true)
                drawer.drawCube(x - cosY * 0.26f * s, y + 1.76f * s, z - sinY * 0.26f * s + cosY * 0.22f * s, 0.16f * s, 0.44f * s, 0.16f * s, yaw, -1, -1, ar, ag, ab, true)
                drawer.drawCube(x + cosY * 0.26f * s, y + 1.76f * s, z + sinY * 0.26f * s + cosY * 0.22f * s, 0.16f * s, 0.44f * s, 0.16f * s, yaw, -1, -1, ar, ag, ab, true)
                // Crystal prism arms
                drawer.drawCube(x - cosY * 0.54f * s, y + 1.08f * s, z - sinY * 0.54f * s - walk * 0.2f, 0.22f * s, 0.84f * s, 0.24f * s, yaw, -1, -1, pr, pg, pb, true)
                drawer.drawCube(x + cosY * 0.54f * s, y + 1.08f * s, z + sinY * 0.54f * s + walk * 0.2f, 0.22f * s, 0.84f * s, 0.24f * s, yaw, -1, -1, pr, pg, pb, true)
            }
            MobKind.FLORABEAST -> {
                // Bioluminescent cosmic-flora beast with blooming flower crown, vine tendrils & bark legs
                val bloom = sin(simulation.dayTime * 22f + x) * 0.08f * s
                drawer.drawCube(x - cosY * 0.18f * s, y + 0.36f * s, z - sinY * 0.18f * s + walk * 0.2f, 0.22f * s, 0.68f * s, 0.22f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                drawer.drawCube(x + cosY * 0.18f * s, y + 0.36f * s, z + sinY * 0.18f * s - walk * 0.2f, 0.22f * s, 0.68f * s, 0.22f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                drawer.drawCube(x, y + 1.04f * s, z, 0.62f * s, 0.72f * s, 0.40f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                drawer.drawCube(x, y + 1.66f * s, z, 0.50f * s, 0.48f * s, 0.48f * s, yaw, frontTile, frontTile, 1f, 1f, 1f, true)
                // Blooming star-flower petals around head
                drawer.drawCube(x - cosY * 0.34f * s, y + 1.98f * s + bloom, z - sinY * 0.34f * s, 0.22f * s, 0.14f * s, 0.22f * s, yaw, -1, -1, ar, ag, ab, true)
                drawer.drawCube(x + cosY * 0.34f * s, y + 1.98f * s + bloom, z + sinY * 0.34f * s, 0.22f * s, 0.14f * s, 0.22f * s, yaw, -1, -1, ar, ag, ab, true)
                drawer.drawCube(x, y + 2.04f * s + bloom, z, 0.20f * s, 0.20f * s, 0.20f * s, yaw, -1, -1, 0.98f, 0.92f, 0.35f, true)
                // Thorny vine arms
                drawer.drawCube(x - cosY * 0.44f * s, y + 1.02f * s, z - sinY * 0.44f * s - walk * 0.25f, 0.18f * s, 0.72f * s, 0.18f * s, yaw, bodyTile, bodyTile, 0.20f, 0.85f, 0.55f, false)
                drawer.drawCube(x + cosY * 0.44f * s, y + 1.02f * s, z + sinY * 0.44f * s + walk * 0.25f, 0.18f * s, 0.72f * s, 0.18f * s, yaw, bodyTile, bodyTile, 0.20f, 0.85f, 0.55f, false)
            }
            MobKind.VOID_TITAN -> {
                // Colossal End Final Boss: Abyssal crown, armored pauldrons, glowing core reactor & orbiting monolith wings
                val hover = sin(simulation.dayTime * 28f + x) * 0.16f * s
                val wingPulse = cos(simulation.dayTime * 36f) * 0.18f * s
                val enraged = enemy.hp * 2 <= enemy.maxHp
                // Towering legs + obsidian torso + glowing abyssal core
                drawer.drawCube(x - cosY * 0.26f * s, y + 0.48f * s, z - sinY * 0.26f * s + walk * 0.2f, 0.34f * s, 0.92f * s, 0.34f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                drawer.drawCube(x + cosY * 0.26f * s, y + 0.48f * s, z + sinY * 0.26f * s - walk * 0.2f, 0.34f * s, 0.92f * s, 0.34f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                drawer.drawCube(x, y + 1.38f * s, z, 1.06f * s, 1.02f * s, 0.58f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                drawer.drawCube(x + sinY * 0.32f * s, y + 1.40f * s, z - cosY * 0.32f * s, 0.42f * s, 0.42f * s, 0.12f * s, yaw, -1, -1, if (enraged) 0.98f else ar, if (enraged) 0.35f else ag, ab, true)
                // Head + 3-point Void Crown
                drawer.drawCube(x, y + 2.16f * s, z, 0.64f * s, 0.62f * s, 0.60f * s, yaw, frontTile, frontTile, 1f, 1f, 1f, true)
                drawer.drawCube(x, y + 2.66f * s, z, 0.18f * s, 0.38f * s, 0.18f * s, yaw, -1, -1, ar, ag, ab, true)
                drawer.drawCube(x - cosY * 0.28f * s, y + 2.58f * s, z - sinY * 0.28f * s, 0.14f * s, 0.30f * s, 0.14f * s, yaw, -1, -1, 0.62f, 0.30f, 0.94f, true)
                drawer.drawCube(x + cosY * 0.28f * s, y + 2.58f * s, z + sinY * 0.28f * s, 0.14f * s, 0.30f * s, 0.14f * s, yaw, -1, -1, 0.62f, 0.30f, 0.94f, true)
                // Armored shoulder pauldrons & colossal arms
                drawer.drawCube(x - cosY * 0.72f * s, y + 1.82f * s, z - sinY * 0.72f * s, 0.44f * s, 0.36f * s, 0.48f * s, yaw, -1, -1, 0.62f, 0.30f, 0.94f, true)
                drawer.drawCube(x + cosY * 0.72f * s, y + 1.82f * s, z + sinY * 0.72f * s, 0.44f * s, 0.36f * s, 0.48f * s, yaw, -1, -1, 0.62f, 0.30f, 0.94f, true)
                drawer.drawCube(x - cosY * 0.76f * s, y + 1.15f * s, z - sinY * 0.76f * s - walk * 0.2f, 0.32f * s, 1.08f * s, 0.32f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                drawer.drawCube(x + cosY * 0.76f * s, y + 1.15f * s, z + sinY * 0.76f * s + walk * 0.2f, 0.32f * s, 1.08f * s, 0.32f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                // Orbiting Abyssal Monolith Wing Arrays
                drawer.drawCube(x - cosY * 1.18f * s, y + 1.72f * s + hover + wingPulse, z - sinY * 1.18f * s + cosY * 0.25f * s, 0.18f * s, 0.96f * s, 0.44f * s, yaw, -1, -1, ar, ag, ab, true)
                drawer.drawCube(x + cosY * 1.18f * s, y + 1.72f * s + hover - wingPulse, z + sinY * 1.18f * s + cosY * 0.25f * s, 0.18f * s, 0.96f * s, 0.44f * s, yaw, -1, -1, ar, ag, ab, true)
            }
            else -> {
                // Classic Humanoid Minecraft proportions (Head 0.5, Torso 0.75, Limbs 0.70)
                drawer.drawCube(x - cosY * 0.13f * s, y + 0.36f * s, z - sinY * 0.13f * s + walk * 0.2f, 0.22f * s, 0.70f * s, 0.22f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                drawer.drawCube(x + cosY * 0.13f * s, y + 0.36f * s, z + sinY * 0.13f * s - walk * 0.2f, 0.22f * s, 0.70f * s, 0.22f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                drawer.drawCube(x, y + 1.05f * s, z, 0.50f * s, 0.72f * s, 0.28f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                drawer.drawCube(x, y + 1.66f * s, z, 0.50f * s, 0.50f * s, 0.50f * s, yaw, frontTile, frontTile, ar, ag, ab, enemy.isBoss)
                if (enemy.kind != MobKind.CREEPER) {
                    drawer.drawCube(x - cosY * 0.36f * s, y + 1.05f * s, z - sinY * 0.36f * s - walk * 0.2f, 0.20f * s, 0.68f * s, 0.20f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                    drawer.drawCube(x + cosY * 0.36f * s, y + 1.05f * s, z + sinY * 0.36f * s + walk * 0.2f, 0.20f * s, 0.68f * s, 0.20f * s, yaw, bodyTile, bodyTile, pr, pg, pb, false)
                }
            }
        }
    }
}
