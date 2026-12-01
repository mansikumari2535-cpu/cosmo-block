package com.example.engine.pipeline

import android.graphics.Color
import com.example.data.EnderPokemonPokedex
import com.example.data.PokemonShape
import com.example.data.PokemonSpecies
import com.example.engine.EnemyEntity
import com.example.engine.GameSimulation
import com.example.engine.MobKind
import com.example.engine.MobTextureAtlas
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

fun interface MobCubeDrawer {
    fun drawCube(
        x: Float,
        y: Float,
        z: Float,
        sx: Float,
        sy: Float,
        sz: Float,
        yawRad: Float,
        bodyTileId: Int,
        frontTileId: Int,
        r: Float,
        g: Float,
        b: Float,
        unlit: Boolean
    )
}

/**
 * Renders articulated Minecraft mobs and third-person Steve using authentic
 * 1/16-block pixel proportions, colors, and crisp 16x16 nearest-neighbor textures.
 */
object MobModelRenderer {
    private const val PX = 0.0625f // 1 Minecraft texture pixel = 1/16 block

    fun drawMob(
        e: EnemyEntity,
        simulation: GameSimulation,
        drawer: MobCubeDrawer
    ) {
        val creeperBlink = e.kind == MobKind.CREEPER && e.fuseTimer > 0f && ((e.fuseTimer * 12f).toInt() % 2 == 0)
        val hurt = e.hitFlash > 0f
        val rTint = if (hurt) 1.0f else 1.0f
        val gTint = if (hurt) 0.42f else 1.0f
        val bTint = if (hurt) 0.42f else 1.0f

        val fx = sin(e.yaw)
        val fz = -cos(e.yaw)
        val rx = cos(e.yaw)
        val rz = sin(e.yaw)
        val swing = sin(e.walkPhase) * (3.2f * PX)

        fun part(
            localRight: Float,
            localY: Float,
            localForward: Float,
            wPx: Float,
            hPx: Float,
            dPx: Float,
            bodyTile: Int,
            frontTile: Int = bodyTile,
            r: Float = rTint,
            g: Float = gTint,
            b: Float = bTint,
            unlit: Boolean = false
        ) {
            val wx = e.x + rx * localRight + fx * localForward
            val wy = e.y + localY
            val wz = e.z + rz * localRight + fz * localForward
            drawer.drawCube(
                wx, wy, wz,
                wPx * PX, hPx * PX, dPx * PX,
                e.yaw,
                bodyTile, frontTile,
                r, g, b, unlit
            )
        }

        when (e.kind) {
            MobKind.PIG -> {
                // Pig: 10x8x16 body, 8x8x8 head, 4x3x1 snout, 4 legs (4x6x4)
                part(0f, 10f * PX, 0f, 10f, 8f, 16f, MobTextureAtlas.TILE_PIG_BODY)
                part(0f, 12f * PX, 8f * PX, 8f, 8f, 8f, MobTextureAtlas.TILE_PIG_BODY, MobTextureAtlas.TILE_PIG_FACE)
                part(0f, 10.5f * PX, 12.5f * PX, 4f, 3f, 1f, MobTextureAtlas.TILE_PIG_BODY, MobTextureAtlas.TILE_PIG_SNOUT)
                drawQuadrupedLegs(
                    e, drawer, swing,
                    legWPx = 4f, legHPx = 6f, legDPx = 4f,
                    offsetX = 3f * PX, fwdZ = 5f * PX, backZ = -6f * PX,
                    tileId = MobTextureAtlas.TILE_PIG_BODY,
                    r = rTint * 0.94f, g = gTint * 0.94f, b = bTint * 0.94f
                )
            }
            MobKind.COW -> {
                // Cow: 12x10x18 body, 8x8x6 head, 2 horns, udder, 4 legs (4x12x4)
                part(0f, 17f * PX, 0f, 12f, 10f, 18f, MobTextureAtlas.TILE_COW_BODY)
                part(0f, 20f * PX, 10f * PX, 8f, 8f, 6f, MobTextureAtlas.TILE_COW_BODY, MobTextureAtlas.TILE_COW_FACE)
                // Horns (1x3x1)
                part(-4.5f * PX, 24.5f * PX, 9.5f * PX, 1.2f, 3f, 1.2f, -1, -1, rTint * 0.78f, gTint * 0.74f, bTint * 0.66f)
                part(4.5f * PX, 24.5f * PX, 9.5f * PX, 1.2f, 3f, 1.2f, -1, -1, rTint * 0.78f, gTint * 0.74f, bTint * 0.66f)
                // Pink Udder
                part(0f, 11.5f * PX, -4f * PX, 4f, 1.2f, 6f, -1, -1, rTint * 0.93f, gTint * 0.68f, bTint * 0.69f)
                drawQuadrupedLegs(
                    e, drawer, swing,
                    legWPx = 4f, legHPx = 12f, legDPx = 4f,
                    offsetX = 4f * PX, fwdZ = 6f * PX, backZ = -7f * PX,
                    tileId = MobTextureAtlas.TILE_COW_BODY,
                    r = rTint * 0.92f, g = gTint * 0.92f, b = bTint * 0.92f
                )
            }
            MobKind.SHEEP -> {
                // Sheep: 12x10x16 fluffy wool body, 6x6x8 head, 4 legs (4x12x4) with wool cuffs
                part(0f, 16f * PX, 0f, 12f, 10f, 16f, MobTextureAtlas.TILE_SHEEP_WOOL)
                part(0f, 18f * PX, 9f * PX, 6f, 6f, 8f, MobTextureAtlas.TILE_SHEEP_WOOL, MobTextureAtlas.TILE_SHEEP_FACE)
                drawQuadrupedLegs(
                    e, drawer, swing,
                    legWPx = 3.6f, legHPx = 12f, legDPx = 3.6f,
                    offsetX = 3.5f * PX, fwdZ = 5f * PX, backZ = -6f * PX,
                    tileId = -1,
                    r = rTint * 0.90f, g = gTint * 0.76f, b = bTint * 0.66f
                )
                // Upper wool leg cuffs
                drawQuadrupedLegs(
                    e, drawer, swing,
                    legWPx = 4.2f, legHPx = 4.5f, legDPx = 4.2f,
                    offsetX = 3.5f * PX, fwdZ = 5f * PX, backZ = -6f * PX,
                    yCenterOverride = 10f * PX,
                    tileId = MobTextureAtlas.TILE_SHEEP_WOOL,
                    r = rTint, g = gTint, b = bTint
                )
            }
            MobKind.CHICKEN -> {
                // Chicken: 6x6x8 body, 4x6x3 head, 4x2x2 orange beak, 2x2x2 red wattle, wings, 2 legs
                part(0f, 8f * PX, 0f, 6f, 6f, 8f, MobTextureAtlas.TILE_CHICKEN_BODY)
                part(0f, 11f * PX, 4f * PX, 4f, 6f, 3f, MobTextureAtlas.TILE_CHICKEN_BODY, MobTextureAtlas.TILE_CHICKEN_FACE)
                // Beak & Wattle
                part(0f, 11f * PX, 6.5f * PX, 4f, 2f, 2f, -1, -1, rTint * 0.92f, gTint * 0.66f, bTint * 0.10f)
                part(0f, 9f * PX, 6f * PX, 2f, 2f, 2f, -1, -1, rTint * 0.80f, gTint * 0.14f, bTint * 0.14f)
                // Wings (1x4x6)
                part(-3.5f * PX, 9f * PX, 0f, 1f, 4f, 6f, MobTextureAtlas.TILE_CHICKEN_BODY)
                part(3.5f * PX, 9f * PX, 0f, 1f, 4f, 6f, MobTextureAtlas.TILE_CHICKEN_BODY)
                // 2 Yellow Legs
                part(-1.5f * PX, 2.5f * PX, swing * 0.6f, 1.5f, 5f, 1.5f, -1, -1, rTint * 0.90f, gTint * 0.68f, bTint * 0.12f)
                part(1.5f * PX, 2.5f * PX, -swing * 0.6f, 1.5f, 5f, 1.5f, -1, -1, rTint * 0.90f, gTint * 0.68f, bTint * 0.12f)
            }
            MobKind.CREEPER -> {
                val swell = 1.0f + e.fuseTimer * 0.20f
                val bodyTile = if (creeperBlink) -1 else MobTextureAtlas.TILE_CREEPER_SKIN
                val faceTile = if (creeperBlink) -1 else MobTextureAtlas.TILE_CREEPER_FACE
                val unlit = creeperBlink
                val cr = if (creeperBlink) 1f else rTint
                val cg = if (creeperBlink) 1f else gTint
                val cb = if (creeperBlink) 1f else bTint

                // Creeper: 8x12x4 torso, 8x8x8 head, 4 feet (4x6x4)
                part(0f, 12f * PX * swell, 0f, 8f * swell, 12f * swell, 4f * swell, bodyTile, bodyTile, cr, cg, cb, unlit)
                part(0f, 22f * PX * swell, 0f, 8f * swell, 8f * swell, 8f * swell, bodyTile, faceTile, cr, cg, cb, unlit)
                drawQuadrupedLegs(
                    e, drawer, swing,
                    legWPx = 4f * swell, legHPx = 6f * swell, legDPx = 4f * swell,
                    offsetX = 2f * PX * swell, fwdZ = 4f * PX * swell, backZ = -4f * PX * swell,
                    tileId = bodyTile,
                    r = cr, g = cg, b = cb, unlit = unlit
                )
            }
            MobKind.ZOMBIE -> {
                // Zombie: 8x8x8 head, 8x12x4 shirt torso, 4x12x4 pants legs, outstretched 4x4x12 arms
                drawBipedHumanoid(
                    e, drawer, swing, scale = 1.0f,
                    headTile = MobTextureAtlas.TILE_ZOMBIE_SKIN,
                    faceTile = MobTextureAtlas.TILE_ZOMBIE_FACE,
                    torsoTile = MobTextureAtlas.TILE_ZOMBIE_TORSO,
                    legTile = MobTextureAtlas.TILE_ZOMBIE_LEGS,
                    armTile = MobTextureAtlas.TILE_ZOMBIE_SKIN,
                    sleeveTile = MobTextureAtlas.TILE_ZOMBIE_TORSO,
                    limbPx = 4f,
                    armsOut = true,
                    r = rTint, g = gTint, b = bTint
                )
            }
            MobKind.SKELETON -> {
                // Skeleton: 8x8x8 skull, 8x12x4 ribcage torso, thin 2x12x2 bone legs, outstretched 2x2x12 bone arms + bow
                drawBipedHumanoid(
                    e, drawer, swing, scale = 1.0f,
                    headTile = MobTextureAtlas.TILE_SKELETON_BONE,
                    faceTile = MobTextureAtlas.TILE_SKELETON_FACE,
                    torsoTile = MobTextureAtlas.TILE_SKELETON_TORSO,
                    legTile = MobTextureAtlas.TILE_SKELETON_BONE,
                    armTile = MobTextureAtlas.TILE_SKELETON_BONE,
                    sleeveTile = MobTextureAtlas.TILE_SKELETON_BONE,
                    limbPx = 2f,
                    armsOut = true,
                    r = rTint, g = gTint, b = bTint
                )
                // Held Wooden Bow on right arm
                part(5.5f * PX, 22f * PX, 10.5f * PX, 1.5f, 8f, 1.5f, -1, -1, rTint * 0.45f, gTint * 0.28f, bTint * 0.14f)
            }
            MobKind.SPIDER -> {
                // Spider: 8x8x8 head, 6x6x6 thorax, 10x8x12 abdomen, 8 splayed legs
                part(0f, 5f * PX, 7f * PX, 8f, 8f, 8f, MobTextureAtlas.TILE_SPIDER_BODY, MobTextureAtlas.TILE_SPIDER_FACE)
                part(0f, 5f * PX, 0f, 6f, 6f, 6f, MobTextureAtlas.TILE_SPIDER_BODY)
                part(0f, 6f * PX, -9f * PX, 10f, 8f, 12f, MobTextureAtlas.TILE_SPIDER_BODY)
                // Glowing red spider eye overlay at night
                if (!hurt) {
                    part(0f, 5.2f * PX, 11.15f * PX, 6.2f, 1.8f, 0.3f, -1, -1, 0.95f, 0.12f, 0.12f, unlit = true)
                }
                // 8 Wide Splayed Spider Legs (4 per side)
                val zOffsets = floatArrayOf(5f * PX, 2f * PX, -1.5f * PX, -5f * PX)
                for (i in 0 until 4) {
                    val phase = if (i % 2 == 0) swing else -swing
                    part(
                        -10f * PX, (3.2f * PX) + (if (i % 2 == 0) 0.04f else -0.02f),
                        zOffsets[i] + phase * 0.7f,
                        14f, 2f, 2f, MobTextureAtlas.TILE_SPIDER_BODY
                    )
                    part(
                        10f * PX, (3.2f * PX) + (if (i % 2 == 1) 0.04f else -0.02f),
                        zOffsets[i] - phase * 0.7f,
                        14f, 2f, 2f, MobTextureAtlas.TILE_SPIDER_BODY
                    )
                }
            }
            MobKind.ENDERMAN -> {
                // Enderman: 2.9 blocks tall (46px)! 2px ultra-thin 30px legs & arms, 8x12x4 torso, 8x8x8 head + glowing magenta eyes
                part(0f, 42f * PX, 0f, 8f, 8f, 8f, MobTextureAtlas.TILE_ENDERMAN_BODY, MobTextureAtlas.TILE_ENDERMAN_FACE)
                part(0f, 32f * PX, 0f, 8f, 12f, 4f, MobTextureAtlas.TILE_ENDERMAN_BODY)
                // 2 Ultra-long Legs (2x30x2)
                part(-2f * PX, 15f * PX, swing, 2f, 30f, 2f, MobTextureAtlas.TILE_ENDERMAN_BODY)
                part(2f * PX, 15f * PX, -swing, 2f, 30f, 2f, MobTextureAtlas.TILE_ENDERMAN_BODY)
                // 2 Ultra-long Arms (2x30x2)
                part(-5f * PX, 21f * PX, -swing * 0.7f, 2f, 30f, 2f, MobTextureAtlas.TILE_ENDERMAN_BODY)
                part(5f * PX, 21f * PX, swing * 0.7f, 2f, 30f, 2f, MobTextureAtlas.TILE_ENDERMAN_BODY)
                // Glowing Magenta Eyes in darkness
                if (!hurt) {
                    part(-2.2f * PX, 41.5f * PX, 4.15f * PX, 2.4f, 1.1f, 0.3f, -1, -1, 0.90f, 0.22f, 1.0f, unlit = true)
                    part(2.2f * PX, 41.5f * PX, 4.15f * PX, 2.4f, 1.1f, 0.3f, -1, -1, 0.90f, 0.22f, 1.0f, unlit = true)
                }
            }
            MobKind.VERITY_WARDEN -> {
                // Verity Warden: Towering ~2.8-block Deep Dark Sculk Titan with pulsing cyan soul heart & twin sensor antlers
                val s = 1.25f
                val wSwing = swing * 0.85f
                val pulse = 0.72f + 0.28f * sin(e.walkPhase * 1.4f)
                // Heavy Legs
                part(-3.5f * PX * s, 6f * PX * s, wSwing, 5f * s, 12f * s, 5f * s, MobTextureAtlas.TILE_VERITY_WARDEN_BODY)
                part(3.5f * PX * s, 6f * PX * s, -wSwing, 5f * s, 12f * s, 5f * s, MobTextureAtlas.TILE_VERITY_WARDEN_BODY)
                // Broad Armored Sculk Torso
                part(0f, 19f * PX * s, 0f, 15f * s, 15f * s, 9f * s, MobTextureAtlas.TILE_VERITY_WARDEN_BODY)
                // Pulsing Cyan Verity Heart Core
                part(0f, 20f * PX * s, 4.8f * PX * s, 6f * s, 6f * s, 1.2f * s, MobTextureAtlas.TILE_VERITY_WARDEN_HEART, MobTextureAtlas.TILE_VERITY_WARDEN_HEART, pulse, 1.0f, 0.98f, unlit = !hurt)
                // Massive Blind Sculk Head
                part(0f, 30.5f * PX * s, 1f * PX * s, 11f * s, 9f * s, 9f * s, MobTextureAtlas.TILE_VERITY_WARDEN_BODY, MobTextureAtlas.TILE_VERITY_WARDEN_FACE)
                // Twin Acoustic Sculk Tendril Antlers
                part(-7.5f * PX * s, 35.5f * PX * s, 0.5f * PX * s, 5f * s, 8f * s, 2.5f * s, -1, -1, 0.04f, 0.65f * pulse, 0.72f * pulse, unlit = !hurt)
                part(7.5f * PX * s, 35.5f * PX * s, 0.5f * PX * s, 5f * s, 8f * s, 2.5f * s, -1, -1, 0.04f, 0.65f * pulse, 0.72f * pulse, unlit = !hurt)
                // Hulking Arms
                part(-10.2f * PX * s, 19f * PX * s, -wSwing * 1.1f + 2f * PX, 5f * s, 16f * s, 5f * s, MobTextureAtlas.TILE_VERITY_WARDEN_BODY)
                part(10.2f * PX * s, 19f * PX * s, wSwing * 1.1f + 2f * PX, 5f * s, 16f * s, 5f * s, MobTextureAtlas.TILE_VERITY_WARDEN_BODY)
            }
            MobKind.ENDER_POKEMON -> {
                val sp = EnderPokemonPokedex.getByDex(e.pokemonDexNumber.coerceAtLeast(1))
                drawEnderPokemon(e, sp, drawer, scale = 1.15f, swing = swing, hurt = hurt)
            }
            MobKind.BLAZE_SENTINEL -> {
                // Blaze Sentinel: Smoky central fire-column, blazing face, and 8 orbiting golden Blaze rods
                part(0f, 22f * PX, 0f, 8f, 8f, 8f, MobTextureAtlas.TILE_BLAZE_BODY, MobTextureAtlas.TILE_BLAZE_FACE)
                part(0f, 12f * PX, 0f, 4f, 12f, 4f, MobTextureAtlas.TILE_BLAZE_BODY, unlit = true)
                val orbit = e.walkPhase * 0.9f
                for (i in 0 until 4) {
                    val ang = orbit + i * 1.5708f
                    val ox = cos(ang) * 7.5f * PX
                    val oz = sin(ang) * 7.5f * PX
                    drawer.drawCube(
                        e.x + ox, e.y + 15f * PX + sin(orbit * 2f + i) * 2f * PX, e.z + oz,
                        2f * PX, 9f * PX, 2f * PX, ang,
                        MobTextureAtlas.TILE_BLAZE_BODY, MobTextureAtlas.TILE_BLAZE_BODY, rTint, gTint, bTint, true
                    )
                    val angLow = -orbit * 0.8f + i * 1.5708f + 0.78f
                    drawer.drawCube(
                        e.x + cos(angLow) * 5.2f * PX, e.y + 7f * PX, e.z + sin(angLow) * 5.2f * PX,
                        1.8f * PX, 7.5f * PX, 1.8f * PX, angLow,
                        MobTextureAtlas.TILE_BLAZE_BODY, MobTextureAtlas.TILE_BLAZE_BODY, rTint * 0.95f, gTint * 0.85f, bTint * 0.6f, true
                    )
                }
            }
            MobKind.NETHER_BRUTE -> {
                // Piglin Brute: Broad Netherite-trimmed warrior with boar tusks, ear flaps, and golden-obsidian axe
                part(0f, 18f * PX, 0f, 10f, 12f, 5f, MobTextureAtlas.TILE_NETHER_BRUTE_ARMOR)
                part(0f, 28f * PX, 0f, 8f, 8f, 8f, MobTextureAtlas.TILE_NETHER_BRUTE_BODY, MobTextureAtlas.TILE_NETHER_BRUTE_FACE)
                // Floppy Piglin Ears & Ivory Tusks
                part(-4.8f * PX, 28f * PX, 0f, 1.4f, 4.5f, 3.5f, MobTextureAtlas.TILE_NETHER_BRUTE_BODY)
                part(4.8f * PX, 28f * PX, 0f, 1.4f, 4.5f, 3.5f, MobTextureAtlas.TILE_NETHER_BRUTE_BODY)
                // Muscular legs & arms
                part(-2.5f * PX, 6f * PX, swing, 4.5f, 12f, 4.5f, MobTextureAtlas.TILE_NETHER_BRUTE_ARMOR)
                part(2.5f * PX, 6f * PX, -swing, 4.5f, 12f, 4.5f, MobTextureAtlas.TILE_NETHER_BRUTE_ARMOR)
                part(-7f * PX, 18f * PX, -swing * 0.9f, 4f, 12f, 4f, MobTextureAtlas.TILE_NETHER_BRUTE_BODY)
                part(7f * PX, 19f * PX, swing * 0.9f + 2f * PX, 4f, 12f, 4f, MobTextureAtlas.TILE_NETHER_BRUTE_BODY)
                // Golden Battleaxe in right hand
                part(7f * PX, 17f * PX, 8f * PX, 1.5f, 2f, 12f, -1, -1, rTint * 0.35f, gTint * 0.20f, bTint * 0.12f)
                part(7f * PX, 20f * PX, 12f * PX, 1.6f, 6f, 4.5f, -1, -1, rTint * 0.98f, gTint * 0.80f, bTint * 0.14f)
            }
            MobKind.VOID_SHULKER -> {
                // Void Shulker: Purpur End shell that lifts open to fire from its glowing core head
                val openLift = e.fuseTimer * 7f * PX + abs(sin(e.walkPhase * 0.5f)) * 1.6f * PX
                part(0f, 3.5f * PX, 0f, 13f, 7f, 13f, MobTextureAtlas.TILE_SHULKER_SHELL)
                part(0f, 11.5f * PX + openLift, 0f, 13f, 7f, 13f, MobTextureAtlas.TILE_SHULKER_SHELL)
                part(0f, 8.5f * PX + openLift * 0.4f, 0f, 8f, 8f, 8f, MobTextureAtlas.TILE_SHULKER_HEAD, MobTextureAtlas.TILE_SHULKER_HEAD, unlit = !hurt)
            }
            MobKind.ENDER_REAVER -> {
                // Void Phantom: Sleek swooping obsidian-violet winged End stalker
                val flap = sin(e.walkPhase * 1.4f) * 3.5f * PX
                part(0f, 13f * PX, 0f, 8f, 7f, 14f, MobTextureAtlas.TILE_REAVER_BODY)
                part(0f, 14f * PX, 9f * PX, 7f, 6f, 7f, MobTextureAtlas.TILE_REAVER_BODY, MobTextureAtlas.TILE_REAVER_FACE)
                part(0f, 13.5f * PX, -11f * PX, 4f, 4f, 9f, MobTextureAtlas.TILE_REAVER_BODY)
                // Wide articulated bat wings
                part(-11f * PX, 15f * PX + flap, 0f, 14f, 2f, 10f, MobTextureAtlas.TILE_REAVER_BODY)
                part(11f * PX, 15f * PX + flap, 0f, 14f, 2f, 10f, MobTextureAtlas.TILE_REAVER_BODY)
                part(-20f * PX, 16f * PX + flap * 1.4f, -1f * PX, 8f, 1.5f, 7f, -1, -1, rTint * 0.48f, gTint * 0.22f, bTint * 0.90f, unlit = !hurt)
                part(20f * PX, 16f * PX + flap * 1.4f, -1f * PX, 8f, 1.5f, 7f, -1, -1, rTint * 0.48f, gTint * 0.22f, bTint * 0.90f, unlit = !hurt)
            }
            MobKind.LUNAR_DRONE -> {
                // Lunar Sentinel: Hovering titanium security drone with glowing cyan scanner eye & orbiting pods
                part(0f, 11f * PX, 0f, 10f, 10f, 10f, MobTextureAtlas.TILE_LUNAR_DRONE_SHELL, MobTextureAtlas.TILE_LUNAR_DRONE_EYE)
                part(0f, 11f * PX, 5.2f * PX, 6f, 3f, 0.6f, -1, -1, 0f, 0.92f, 1f, unlit = !hurt)
                part(0f, 18f * PX, 0f, 1.5f, 5f, 1.5f, -1, -1, rTint * 0.8f, gTint * 0.85f, bTint * 0.92f)
                part(0f, 4.5f * PX, 0f, 5f, 2.5f, 5f, -1, -1, 0.22f, 0.88f, 1.0f, unlit = true)
                val orbit = e.walkPhase * 1.1f
                drawer.drawCube(
                    e.x + cos(orbit) * 0.68f, e.y + 11f * PX, e.z + sin(orbit) * 0.68f,
                    2.5f * PX, 5f * PX, 2.5f * PX, orbit, MobTextureAtlas.TILE_LUNAR_DRONE_SHELL, MobTextureAtlas.TILE_LUNAR_DRONE_SHELL, rTint, gTint, bTint, false
                )
                drawer.drawCube(
                    e.x - cos(orbit) * 0.68f, e.y + 11f * PX, e.z - sin(orbit) * 0.68f,
                    2.5f * PX, 5f * PX, 2.5f * PX, orbit, MobTextureAtlas.TILE_LUNAR_DRONE_SHELL, MobTextureAtlas.TILE_LUNAR_DRONE_SHELL, rTint, gTint, bTint, false
                )
            }
            MobKind.SELENITE_GOLEM -> {
                // Crater Titan: Wide regolith golem with glowing Helium Crystal chest core
                part(0f, 21f * PX, 0f, 14f, 13f, 8f, MobTextureAtlas.TILE_SELENITE_BODY)
                part(0f, 22f * PX, 4.2f * PX, 4.5f, 4.5f, 0.8f, -1, -1, 0.62f, 0.30f, 1.0f, unlit = !hurt)
                part(0f, 32f * PX, 1f * PX, 8f, 8f, 8f, MobTextureAtlas.TILE_SELENITE_BODY, MobTextureAtlas.TILE_SELENITE_FACE)
                part(-3.8f * PX, 7.5f * PX, swing, 5f, 15f, 5f, MobTextureAtlas.TILE_SELENITE_BODY)
                part(3.8f * PX, 7.5f * PX, -swing, 5f, 15f, 5f, MobTextureAtlas.TILE_SELENITE_BODY)
                part(-9.8f * PX, 19f * PX, -swing * 1.1f, 5f, 16f, 5f, MobTextureAtlas.TILE_SELENITE_BODY)
                part(9.8f * PX, 19f * PX, swing * 1.1f, 5f, 16f, 5f, MobTextureAtlas.TILE_SELENITE_BODY)
            }
            MobKind.MARTIAN_RAIDER -> {
                // Martian Stalker: Lean crimson alien hunter with 3 glowing green eyes, antennae, and chitin blades
                drawBipedHumanoid(
                    e, drawer, swing * 1.25f, scale = 1.05f,
                    headTile = MobTextureAtlas.TILE_MARTIAN_BODY,
                    faceTile = MobTextureAtlas.TILE_MARTIAN_FACE,
                    torsoTile = MobTextureAtlas.TILE_MARTIAN_BODY,
                    legTile = MobTextureAtlas.TILE_MARTIAN_BODY,
                    armTile = MobTextureAtlas.TILE_MARTIAN_BODY,
                    sleeveTile = MobTextureAtlas.TILE_MARTIAN_BODY,
                    limbPx = 3f,
                    armsOut = true,
                    r = rTint, g = gTint, b = bTint
                )
                // Twin Martian Antennae + Glowing Green Claws
                part(-2.6f * PX, 35.5f * PX, 0f, 1.2f, 6f, 1.2f, -1, -1, 0.30f, 0.90f, 0.50f, unlit = !hurt)
                part(2.6f * PX, 35.5f * PX, 0f, 1.2f, 6f, 1.2f, -1, -1, 0.30f, 0.90f, 0.50f, unlit = !hurt)
            }
            MobKind.DUST_SCORCHER -> {
                // Sandstorm Fiend: Floating terracotta vortex core + 4 orbiting red-sand shield plates
                part(0f, 16f * PX, 0f, 7f, 12f, 7f, MobTextureAtlas.TILE_SCORCHER_BODY, MobTextureAtlas.TILE_SCORCHER_FACE)
                part(0f, 6f * PX, 0f, 4f, 8f, 4f, MobTextureAtlas.TILE_SCORCHER_BODY)
                part(0f, 24.5f * PX, 0f, 8f, 7f, 8f, MobTextureAtlas.TILE_SCORCHER_BODY, MobTextureAtlas.TILE_SCORCHER_FACE)
                val spin = e.walkPhase * 1.25f
                for (i in 0 until 4) {
                    val a = spin + i * 1.5708f
                    drawer.drawCube(
                        e.x + cos(a) * 0.62f, e.y + (13f + (i % 2) * 5f) * PX, e.z + sin(a) * 0.62f,
                        4.5f * PX, 6f * PX, 1.6f * PX, -a, MobTextureAtlas.TILE_SCORCHER_BODY, MobTextureAtlas.TILE_SCORCHER_BODY,
                        rTint, gTint * 0.88f, bTint * 0.80f, false
                    )
                }
            }
            MobKind.SOLAR_SERAPH -> {
                // Corona Seraph: Radiant golden-white sun angel with 4 blazing wings & floating halo
                val flap = sin(e.walkPhase * 1.2f) * 3.0f * PX
                part(0f, 15f * PX, 0f, 8f, 13f, 5f, MobTextureAtlas.TILE_SOLAR_SERAPH_BODY, unlit = !hurt)
                part(0f, 25.5f * PX, 0f, 8f, 8f, 8f, MobTextureAtlas.TILE_SOLAR_SERAPH_BODY, MobTextureAtlas.TILE_SOLAR_SERAPH_FACE, unlit = !hurt)
                // Floating Golden Halo Ring
                part(0f, 32f * PX, 0f, 9f, 1.5f, 9f, -1, -1, 1.0f, 0.96f, 0.45f, unlit = true)
                // 4 Blazing Solar Wings
                part(-10f * PX, 20f * PX + flap, -2f * PX, 12f, 4f, 2f, -1, -1, 1.0f, 0.85f, 0.15f, unlit = !hurt)
                part(10f * PX, 20f * PX + flap, -2f * PX, 12f, 4f, 2f, -1, -1, 1.0f, 0.85f, 0.15f, unlit = !hurt)
                part(-8.5f * PX, 13f * PX - flap * 0.7f, -2f * PX, 9f, 3.5f, 2f, -1, -1, 1.0f, 0.55f, 0.05f, unlit = !hurt)
                part(8.5f * PX, 13f * PX - flap * 0.7f, -2f * PX, 9f, 3.5f, 2f, -1, -1, 1.0f, 0.55f, 0.05f, unlit = !hurt)
            }
            MobKind.FLARE_TITAN -> {
                // Inferno Colossus: Towering molten-obsidian giant with glowing lava core & solar crown
                drawBipedHumanoid(
                    e, drawer, swing * 0.85f, scale = 1.28f,
                    headTile = MobTextureAtlas.TILE_FLARE_TITAN_BODY,
                    faceTile = MobTextureAtlas.TILE_FLARE_TITAN_FACE,
                    torsoTile = MobTextureAtlas.TILE_FLARE_TITAN_BODY,
                    legTile = MobTextureAtlas.TILE_FLARE_TITAN_BODY,
                    armTile = MobTextureAtlas.TILE_FLARE_TITAN_BODY,
                    sleeveTile = MobTextureAtlas.TILE_BLAZE_BODY,
                    limbPx = 5f,
                    armsOut = false,
                    r = rTint, g = gTint, b = bTint
                )
                // Glowing Lava Heart Core + Crown Spikes
                part(0f, 23f * PX, 3.2f * PX, 5f, 5f, 1.2f, -1, -1, 1.0f, 0.72f, 0.08f, unlit = !hurt)
                part(-4f * PX, 43f * PX, 0f, 2f, 5f, 2f, -1, -1, 1.0f, 0.84f, 0.10f, unlit = !hurt)
                part(4f * PX, 43f * PX, 0f, 2f, 5f, 2f, -1, -1, 1.0f, 0.84f, 0.10f, unlit = !hurt)
            }
            MobKind.BOSS -> {
                val bossDef = simulation.world.planet.boss
                val scale = bossDef.scale
                val bc = e.color
                val br = (Color.red(bc) / 255f) * (if (hurt) 1.3f else 1f)
                val bg = (Color.green(bc) / 255f) * (if (hurt) 0.5f else 1f)
                val bb = (Color.blue(bc) / 255f) * (if (hurt) 0.5f else 1f)
                val accent = bossDef.accentColor
                val ar = Color.red(accent) / 255f
                val ag = Color.green(accent) / 255f
                val ab = Color.blue(accent) / 255f
                val bob = sin(e.walkPhase) * 0.14f * scale
                val orbit = e.walkPhase * 0.7f

                when (bossDef.id) {
                    "boss_nether" -> {
                        // Three-Headed Wither: Dark ribcage spine + 3 skulls + orbiting ember shields
                        drawer.drawCube(e.x, e.y + 1.0f * scale + bob, e.z, 0.35f * scale, 1.2f * scale, 0.35f * scale, e.yaw, -1, -1, br, bg, bb, false)
                        drawer.drawCube(e.x, e.y + 1.35f * scale + bob, e.z, 1.2f * scale, 0.25f * scale, 0.35f * scale, e.yaw, -1, -1, br, bg, bb, false)
                        drawer.drawCube(e.x, e.y + 1.78f * scale + bob, e.z, 0.55f * scale, 0.55f * scale, 0.55f * scale, e.yaw, MobTextureAtlas.TILE_SKELETON_BONE, MobTextureAtlas.TILE_SKELETON_FACE, br * 1.4f, bg * 1.4f, bb * 1.4f, false)
                        drawer.drawCube(e.x - rx * 0.65f * scale, e.y + 1.62f * scale + bob, e.z - rz * 0.65f * scale, 0.42f * scale, 0.42f * scale, 0.42f * scale, e.yaw, MobTextureAtlas.TILE_SKELETON_BONE, MobTextureAtlas.TILE_SKELETON_FACE, br * 1.3f, bg * 1.3f, bb * 1.3f, false)
                        drawer.drawCube(e.x + rx * 0.65f * scale, e.y + 1.62f * scale + bob, e.z + rz * 0.65f * scale, 0.42f * scale, 0.42f * scale, 0.42f * scale, e.yaw, MobTextureAtlas.TILE_SKELETON_BONE, MobTextureAtlas.TILE_SKELETON_FACE, br * 1.3f, bg * 1.3f, bb * 1.3f, false)
                    }
                    "boss_end" -> {
                        // Ender Pokemon Team Boss: Transforms across all 1,025 Pokemon in massive Void-Aura scale!
                        val sp = EnderPokemonPokedex.getByDex(e.pokemonDexNumber.coerceAtLeast(384))
                        drawEnderPokemon(e, sp, drawer, scale = 2.35f, swing = swing, hurt = hurt)
                    }
                    "boss_moon" -> {
                        // Lunar Destroyer Orbital Siege Mech: Armored dome + 4 heavy mechanical legs + glowing visor
                        drawer.drawCube(e.x, e.y + 1.35f * scale + bob, e.z, 1.15f * scale, 0.75f * scale, 1.15f * scale, e.yaw, MobTextureAtlas.TILE_LUNAR_DRONE_SHELL, MobTextureAtlas.TILE_LUNAR_DRONE_EYE, br, bg, bb, false)
                        drawer.drawCube(e.x + fx * 0.60f * scale, e.y + 1.38f * scale + bob, e.z + fz * 0.60f * scale, 0.56f * scale, 0.22f * scale, 0.14f * scale, e.yaw, -1, -1, 0f, 0.92f, 1f, true)
                        for (lxSign in floatArrayOf(-1f, 1f)) {
                            for (lzSign in floatArrayOf(-1f, 1f)) {
                                drawer.drawCube(
                                    e.x + rx * 0.72f * lxSign * scale + fx * 0.55f * lzSign * scale,
                                    e.y + 0.58f * scale,
                                    e.z + rz * 0.72f * lxSign * scale + fz * 0.55f * lzSign * scale,
                                    0.28f * scale, 1.15f * scale, 0.28f * scale, e.yaw, -1, -1, br * 0.75f, bg * 0.75f, bb * 0.85f, false
                                )
                            }
                        }
                    }
                    "boss_sun" -> {
                        // Inferno King: Towering solar emperor with blazing crown, 4 corona wings, and orbiting star cores
                        val flap = sin(e.walkPhase * 1.1f) * 0.22f * scale
                        drawer.drawCube(e.x, e.y + 1.05f * scale + bob, e.z, 0.95f * scale, 1.25f * scale, 0.68f * scale, e.yaw, MobTextureAtlas.TILE_FLARE_TITAN_BODY, MobTextureAtlas.TILE_SOLAR_SERAPH_BODY, br, bg, bb, false)
                        drawer.drawCube(e.x, e.y + 1.92f * scale + bob, e.z, 0.68f * scale, 0.65f * scale, 0.68f * scale, e.yaw, MobTextureAtlas.TILE_SOLAR_SERAPH_BODY, MobTextureAtlas.TILE_SOLAR_SERAPH_FACE, 1f, 0.92f, 0.4f, true)
                        drawer.drawCube(e.x, e.y + 2.42f * scale + bob, e.z, 0.85f * scale, 0.22f * scale, 0.85f * scale, e.yaw, -1, -1, ar, ag, ab, true)
                        drawer.drawCube(e.x - rx * 1.25f * scale, e.y + 1.40f * scale + bob + flap, e.z - rz * 1.25f * scale, 1.4f * scale, 0.32f * scale, 0.22f * scale, e.yaw, -1, -1, ar, ag, ab, true)
                        drawer.drawCube(e.x + rx * 1.25f * scale, e.y + 1.40f * scale + bob + flap, e.z + rz * 1.25f * scale, 1.4f * scale, 0.32f * scale, 0.22f * scale, e.yaw, -1, -1, ar, ag, ab, true)
                    }
                    else -> {
                        // Warden Colossus (Earth) & Crimson King (Mars) armored titan silhouette
                        drawer.drawCube(e.x, e.y + 0.95f * scale + bob, e.z, 0.95f * scale, 1.05f * scale, 0.72f * scale, e.yaw, -1, -1, br, bg, bb, false)
                        drawer.drawCube(e.x, e.y + 1.75f * scale + bob, e.z, 0.62f * scale, 0.58f * scale, 0.62f * scale, e.yaw, -1, -1, br * 0.9f, bg * 0.9f, bb * 0.9f, false)
                        drawer.drawCube(e.x + fx * 0.28f * scale, e.y + 1.78f * scale + bob, e.z + fz * 0.28f * scale, 0.44f * scale, 0.16f * scale, 0.14f * scale, e.yaw, -1, -1, ar, ag, ab, true)
                        drawer.drawCube(e.x - rx * 0.42f * scale, e.y + 2.15f * scale + bob, e.z - rz * 0.42f * scale, 0.18f * scale, 0.44f * scale, 0.18f * scale, e.yaw, -1, -1, ar, ag, ab, true)
                        drawer.drawCube(e.x + rx * 0.42f * scale, e.y + 2.15f * scale + bob, e.z + rz * 0.42f * scale, 0.18f * scale, 0.44f * scale, 0.18f * scale, e.yaw, -1, -1, ar, ag, ab, true)
                    }
                }
                // Orbiting energy crystals for every boss
                drawer.drawCube(e.x + cos(orbit) * 1.45f * scale, e.y + 1.85f * scale, e.z + sin(orbit) * 1.45f * scale, 0.34f * scale, 0.34f * scale, 0.34f * scale, orbit, -1, -1, ar, ag, ab, true)
                drawer.drawCube(e.x - cos(orbit) * 1.45f * scale, e.y + 1.85f * scale, e.z - sin(orbit) * 1.45f * scale, 0.34f * scale, 0.34f * scale, 0.34f * scale, orbit, -1, -1, ar, ag, ab, true)
            }
        }
    }

    fun drawPlayerSteve(simulation: GameSimulation, drawer: MobCubeDrawer) {
        val sc = simulation.suitColor
        val sr = Color.red(sc) / 255f
        val sg = Color.green(sc) / 255f
        val sb = Color.blue(sc) / 255f
        val swing = sin(simulation.walkAnim) * (3.2f * PX)
        val fx = sin(simulation.yaw)
        val fz = -cos(simulation.yaw)
        val rx = cos(simulation.yaw)
        val rz = sin(simulation.yaw)

        fun part(lr: Float, ly: Float, lf: Float, wPx: Float, hPx: Float, dPx: Float, bodyTile: Int, frontTile: Int = bodyTile, r: Float = 1f, g: Float = 1f, b: Float = 1f) {
            drawer.drawCube(
                simulation.playerX + rx * lr + fx * lf,
                simulation.playerY + ly,
                simulation.playerZ + rz * lr + fz * lf,
                wPx * PX, hPx * PX, dPx * PX,
                simulation.yaw, bodyTile, frontTile, r, g, b, false
            )
        }

        // Legs (4x12x4)
        part(-2f * PX, 6f * PX, swing, 4f, 12f, 4f, MobTextureAtlas.TILE_ZOMBIE_LEGS)
        part(2f * PX, 6f * PX, -swing, 4f, 12f, 4f, MobTextureAtlas.TILE_ZOMBIE_LEGS)
        // Suit Torso (8x12x4)
        part(0f, 18f * PX, 0f, 8f, 12f, 4f, -1, -1, sr, sg, sb)
        // Head (8x8x8)
        part(0f, 28f * PX, 0f, 8f, 8f, 8f, MobTextureAtlas.TILE_STEVE_SKIN, MobTextureAtlas.TILE_STEVE_FACE)
        // Arms (4x12x4)
        part(-6f * PX, 18f * PX, -swing, 4f, 12f, 4f, MobTextureAtlas.TILE_STEVE_SKIN)
        part(6f * PX, 18f * PX, swing, 4f, 12f, 4f, MobTextureAtlas.TILE_STEVE_SKIN)
    }

    private fun drawQuadrupedLegs(
        e: EnemyEntity,
        drawer: MobCubeDrawer,
        swing: Float,
        legWPx: Float,
        legHPx: Float,
        legDPx: Float,
        offsetX: Float,
        fwdZ: Float,
        backZ: Float,
        tileId: Int,
        r: Float,
        g: Float,
        b: Float,
        yCenterOverride: Float? = null,
        unlit: Boolean = false
    ) {
        val fx = sin(e.yaw)
        val fz = -cos(e.yaw)
        val rx = cos(e.yaw)
        val rz = sin(e.yaw)
        val yC = yCenterOverride ?: (legHPx * 0.5f * PX)

        fun leg(lr: Float, lf: Float) {
            drawer.drawCube(
                e.x + rx * lr + fx * lf,
                e.y + yC,
                e.z + rz * lr + fz * lf,
                legWPx * PX, legHPx * PX, legDPx * PX,
                e.yaw, tileId, tileId, r, g, b, unlit
            )
        }
        leg(-offsetX, fwdZ + swing)
        leg(offsetX, fwdZ - swing)
        leg(-offsetX, backZ - swing)
        leg(offsetX, backZ + swing)
    }

    private fun drawBipedHumanoid(
        e: EnemyEntity,
        drawer: MobCubeDrawer,
        swing: Float,
        scale: Float,
        headTile: Int,
        faceTile: Int,
        torsoTile: Int,
        legTile: Int,
        armTile: Int,
        sleeveTile: Int,
        limbPx: Float,
        armsOut: Boolean,
        r: Float,
        g: Float,
        b: Float
    ) {
        val fx = sin(e.yaw)
        val fz = -cos(e.yaw)
        val rx = cos(e.yaw)
        val rz = sin(e.yaw)
        val s = PX * scale

        fun part(lr: Float, ly: Float, lf: Float, wPx: Float, hPx: Float, dPx: Float, body: Int, front: Int = body) {
            drawer.drawCube(
                e.x + rx * lr + fx * lf,
                e.y + ly,
                e.z + rz * lr + fz * lf,
                wPx * s, hPx * s, dPx * s,
                e.yaw, body, front, r, g, b, false
            )
        }

        // Legs (limbPx x 12 x limbPx)
        part(-2f * s, 6f * s, swing, limbPx, 12f, limbPx, legTile)
        part(2f * s, 6f * s, -swing, limbPx, 12f, limbPx, legTile)
        // Torso (8 x 12 x 4)
        part(0f, 18f * s, 0f, 8f, 12f, 4f, torsoTile)
        // Head (8 x 8 x 8)
        part(0f, 28f * s, 0f, 8f, 8f, 8f, headTile, faceTile)
        // Arms
        val armX = (4f + limbPx * 0.5f) * s
        if (armsOut) {
            part(-armX, 22f * s, 6f * s, limbPx, limbPx, 10f, armTile)
            part(armX, 22f * s, 6f * s, limbPx, limbPx, 10f, armTile)
            if (sleeveTile != armTile) {
                part(-armX, 22f * s, 1f * s, limbPx + 0.3f, limbPx + 0.3f, 4f, sleeveTile)
                part(armX, 22f * s, 1f * s, limbPx + 0.3f, limbPx + 0.3f, 4f, sleeveTile)
            }
        } else {
            part(-armX, 18f * s, -swing, limbPx, 12f, limbPx, armTile)
            part(armX, 18f * s, swing, limbPx, 12f, limbPx, armTile)
        }
    }

    private fun drawEnderPokemon(
        e: EnemyEntity,
        species: PokemonSpecies,
        drawer: MobCubeDrawer,
        scale: Float,
        swing: Float,
        hurt: Boolean
    ) {
        val pc = species.primaryColor
        val ac = species.accentColor
        val pr = (Color.red(pc) / 255f) * (if (hurt) 1.25f else 1f)
        val pg = (Color.green(pc) / 255f) * (if (hurt) 0.45f else 1f)
        val pb = (Color.blue(pc) / 255f) * (if (hurt) 0.45f else 1f)
        val ar = Color.red(ac) / 255f
        val ag = Color.green(ac) / 255f
        val ab = Color.blue(ac) / 255f

        val fx = sin(e.yaw)
        val fz = -cos(e.yaw)
        val rx = cos(e.yaw)
        val rz = sin(e.yaw)
        val s = PX * scale

        fun cube(
            lr: Float,
            ly: Float,
            lf: Float,
            wPx: Float,
            hPx: Float,
            dPx: Float,
            bodyTile: Int = MobTextureAtlas.TILE_POKEMON_BODY,
            faceTile: Int = bodyTile,
            r: Float = pr,
            g: Float = pg,
            b: Float = pb,
            unlit: Boolean = false
        ) {
            drawer.drawCube(
                e.x + rx * lr + fx * lf,
                e.y + ly,
                e.z + rz * lr + fz * lf,
                wPx * s, hPx * s, dPx * s,
                e.yaw, bodyTile, faceTile, r, g, b, unlit
            )
        }

        val flap = sin(e.walkPhase * 1.15f) * 3.5f * s
        val bob = sin(e.walkPhase * 0.9f) * 2.0f * s

        when (species.shape) {
            PokemonShape.QUADRUPED -> {
                // 4 legs + broad body + expressive head + ears + tail
                cube(0f, 11f * s, 0f, 10f, 8f, 14f)
                cube(0f, 14f * s, 9f * s, 8f, 8f, 8f, faceTile = MobTextureAtlas.TILE_POKEMON_FACE)
                cube(-3f * s, 19.5f * s, 8f * s, 2.2f, 4.5f, 2.2f, r = ar, g = ag, b = ab)
                cube(3f * s, 19.5f * s, 8f * s, 2.2f, 4.5f, 2.2f, r = ar, g = ag, b = ab)
                cube(0f, 13f * s, -9f * s, 3f, 3f, 6f, MobTextureAtlas.TILE_POKEMON_ENDER_TRIM, MobTextureAtlas.TILE_POKEMON_ENDER_TRIM, 1f, 1f, 1f, unlit = !hurt)
                drawQuadrupedLegs(
                    e, drawer, swing,
                    legWPx = 3.5f * scale, legHPx = 8f * scale, legDPx = 3.5f * scale,
                    offsetX = 3.2f * s, fwdZ = 5f * s, backZ = -5f * s,
                    tileId = MobTextureAtlas.TILE_POKEMON_BODY, r = pr * 0.9f, g = pg * 0.9f, b = pb * 0.9f
                )
            }
            PokemonShape.WINGED -> {
                // Winged Pokemon (Charizard, Dragonite, Giratina, Lugia, Yveltal, Koraidon)
                cube(0f, 14f * s, 0f, 10f, 12f, 8f)
                cube(0f, 23.5f * s, 2f * s, 8f, 8f, 8f, faceTile = MobTextureAtlas.TILE_POKEMON_FACE)
                cube(-3f * s, 29f * s, 1f * s, 2f, 4f, 2f, r = ar, g = ag, b = ab)
                cube(3f * s, 29f * s, 1f * s, 2f, 4f, 2f, r = ar, g = ag, b = ab)
                // Flapping Ender-trimmed Wings
                cube(-13f * s, 18f * s + flap, -2f * s, 16f, 2f, 9f, MobTextureAtlas.TILE_POKEMON_ENDER_TRIM, MobTextureAtlas.TILE_POKEMON_ENDER_TRIM, ar, ag, ab, unlit = !hurt)
                cube(13f * s, 18f * s + flap, -2f * s, 16f, 2f, 9f, MobTextureAtlas.TILE_POKEMON_ENDER_TRIM, MobTextureAtlas.TILE_POKEMON_ENDER_TRIM, ar, ag, ab, unlit = !hurt)
                // Tail & Flame/Orb Tip
                cube(0f, 10f * s, -9f * s, 4f, 4f, 11f)
                cube(0f, 12f * s, -15f * s, 3f, 3f, 3f, -1, -1, ar, ag, ab, unlit = true)
                cube(-3f * s, 5f * s, swing, 4f, 10f, 4f)
                cube(3f * s, 5f * s, -swing, 4f, 10f, 4f)
            }
            PokemonShape.SERPENT -> {
                // Undulating Serpentine Dragon (Rayquaza, Gyarados, Milotic, Eternatus, Miraidon)
                for (seg in 0 until 5) {
                    val phase = e.walkPhase * 1.2f - seg * 0.85f
                    val sy = (14f + sin(phase) * 3.5f) * s
                    val sx = sin(phase * 0.6f) * 2.5f * s
                    val sz = (6f - seg * 5.2f) * s
                    val segSize = (9f - seg * 1.1f).coerceAtLeast(4f)
                    if (seg == 0) {
                        cube(sx, sy + 2f * s, sz, 9f, 9f, 9f, faceTile = MobTextureAtlas.TILE_POKEMON_FACE)
                        cube(sx - 4f * s, sy + 7.5f * s, sz, 2f, 4f, 2f, -1, -1, ar, ag, ab, unlit = !hurt)
                        cube(sx + 4f * s, sy + 7.5f * s, sz, 2f, 4f, 2f, -1, -1, ar, ag, ab, unlit = !hurt)
                    } else {
                        cube(sx, sy, sz, segSize, segSize, segSize)
                        if (seg % 2 == 1) {
                            cube(sx - (segSize * 0.7f) * s, sy, sz, 4f, 1.5f, 3f, -1, -1, ar, ag, ab, unlit = !hurt)
                            cube(sx + (segSize * 0.7f) * s, sy, sz, 4f, 1.5f, 3f, -1, -1, ar, ag, ab, unlit = !hurt)
                        }
                    }
                }
            }
            PokemonShape.AVIAN -> {
                // Feathered Avian / Legendary Bird (Articuno, Zapdos, Moltres, Ho-Oh, Talonflame, Corviknight)
                cube(0f, 16f * s + bob, 0f, 8f, 10f, 10f)
                cube(0f, 24f * s + bob, 4f * s, 7f, 7f, 7f, faceTile = MobTextureAtlas.TILE_POKEMON_FACE)
                cube(0f, 23f * s + bob, 8.5f * s, 3f, 2f, 4f, -1, -1, ar, ag, ab)
                cube(-12f * s, 19f * s + bob + flap, 0f, 15f, 2f, 8f, MobTextureAtlas.TILE_POKEMON_BODY, MobTextureAtlas.TILE_POKEMON_BODY, ar, ag, ab)
                cube(12f * s, 19f * s + bob + flap, 0f, 15f, 2f, 8f, MobTextureAtlas.TILE_POKEMON_BODY, MobTextureAtlas.TILE_POKEMON_BODY, ar, ag, ab)
                cube(0f, 16f * s + bob, -8f * s, 6f, 2f, 8f, MobTextureAtlas.TILE_POKEMON_ENDER_TRIM, MobTextureAtlas.TILE_POKEMON_ENDER_TRIM, 1f, 1f, 1f)
            }
            PokemonShape.SPHERE -> {
                // Spherical / Floating Orb Pokemon (Voltorb, Jigglypuff, Snorlax-orb, Rowlet, Spheal)
                cube(0f, 10f * s + bob, 0f, 12f, 12f, 12f, faceTile = MobTextureAtlas.TILE_POKEMON_FACE)
                cube(-4f * s, 17f * s + bob, 0f, 3f, 3f, 2f, r = ar, g = ag, b = ab)
                cube(4f * s, 17f * s + bob, 0f, 3f, 3f, 2f, r = ar, g = ag, b = ab)
                cube(-7f * s, 9f * s + bob, 0f, 3f, 5f, 3f, r = ar, g = ag, b = ab)
                cube(7f * s, 9f * s + bob, 0f, 3f, 5f, 3f, r = ar, g = ag, b = ab)
            }
            PokemonShape.TITAN -> {
                // Armored Titan / Golem (Tyranitar, Metagross, Groudon, Aggron, Golurk, Regigigas)
                cube(0f, 19f * s, 0f, 14f, 14f, 9f)
                cube(0f, 20f * s, 5f * s, 5f, 5f, 1.5f, MobTextureAtlas.TILE_POKEMON_ENDER_TRIM, MobTextureAtlas.TILE_POKEMON_ENDER_TRIM, 1f, 1f, 1f, unlit = !hurt)
                cube(0f, 30f * s, 1f * s, 9f, 9f, 9f, faceTile = MobTextureAtlas.TILE_POKEMON_FACE)
                cube(-4f * s, 6f * s, swing, 5f, 12f, 5f)
                cube(4f * s, 6f * s, -swing, 5f, 12f, 5f)
                cube(-10f * s, 19f * s, -swing, 5f, 14f, 5f, r = ar, g = ag, b = ab)
                cube(10f * s, 19f * s, swing, 5f, 14f, 5f, r = ar, g = ag, b = ab)
            }
            PokemonShape.SPIRIT -> {
                // Mystic Floating Spirit / Deity (Mew, Gastly, Darkrai, Arceus, Pecharunt)
                cube(0f, 18f * s + bob, 0f, 9f, 10f, 9f, faceTile = MobTextureAtlas.TILE_POKEMON_FACE)
                val orbit = e.walkPhase * 1.4f
                for (i in 0 until 4) {
                    val ang = orbit + i * 1.5708f
                    drawer.drawCube(
                        e.x + cos(ang) * 0.72f * scale, e.y + 18f * s + bob, e.z + sin(ang) * 0.72f * scale,
                        2.5f * s, 2.5f * s, 2.5f * s, ang,
                        MobTextureAtlas.TILE_POKEMON_ENDER_TRIM, MobTextureAtlas.TILE_POKEMON_ENDER_TRIM, ar, ag, ab, true
                    )
                }
            }
            PokemonShape.BIPED -> {
                // Agile Biped Champion (Pikachu, Mewtwo, Gengar, Lucario, Greninja, Cinderace)
                cube(0f, 15f * s, 0f, 8f, 10f, 5f)
                cube(0f, 24.5f * s, 0f, 8f, 8f, 8f, faceTile = MobTextureAtlas.TILE_POKEMON_FACE)
                // Signature ears/crest + Ender tail
                cube(-3f * s, 30.5f * s, 0f, 2f, 5f, 2f, r = ar, g = ag, b = ab)
                cube(3f * s, 30.5f * s, 0f, 2f, 5f, 2f, r = ar, g = ag, b = ab)
                cube(0f, 14f * s, -6f * s, 2.5f, 2.5f, 8f, -1, -1, ar, ag, ab, unlit = !hurt)
                cube(-2.5f * s, 5f * s, swing, 3.5f, 10f, 3.5f)
                cube(2.5f * s, 5f * s, -swing, 3.5f, 10f, 3.5f)
                cube(-6f * s, 16f * s, -swing, 3f, 10f, 3f)
                cube(6f * s, 16f * s, swing, 3f, 10f, 3f)
            }
        }
    }
}
