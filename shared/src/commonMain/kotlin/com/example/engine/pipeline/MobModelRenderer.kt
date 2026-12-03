package com.example.engine.pipeline

import com.example.colorBlue
import com.example.colorGreen
import com.example.colorRed
import com.example.engine.EnemyEntity
import com.example.engine.GameSimulation
import com.example.engine.MobKind
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object MobModelRenderer {
    fun drawPlayerSteve(simulation: GameSimulation, drawer: MobCubeDrawer) {
        val px = simulation.playerX
        val py = simulation.playerY
        val pz = simulation.playerZ
        val yaw = simulation.yaw
        val swing = sin(simulation.walkAnim) * 0.22f
        val armSwing = if (simulation.swingAnim > 0f) sin(simulation.swingAnim * PI.toFloat()) * 0.6f else -swing

        val cr = colorRed(simulation.suitColor) / 255f
        val cg = colorGreen(simulation.suitColor) / 255f
        val cb = colorBlue(simulation.suitColor) / 255f

        val cosY = cos(yaw)
        val sinY = sin(yaw)

        // Head
        drawer.drawCube(px, py + 1.62f, pz, 0.5f, 0.5f, 0.5f, yaw, 0, 1, 1f, 1f, 1f, false)
        // Torso
        drawer.drawCube(px, py + 1.0f, pz, 0.5f, 0.72f, 0.28f, yaw, 0, 0, cr, cg, cb, false)
        // Legs
        drawer.drawCube(px - cosY * 0.13f, py + 0.36f, pz - sinY * 0.13f + swing * 0.12f, 0.22f, 0.70f, 0.22f, yaw, 2, 2, 0.8f, 0.85f, 0.95f, false)
        drawer.drawCube(px + cosY * 0.13f, py + 0.36f, pz + sinY * 0.13f - swing * 0.12f, 0.22f, 0.70f, 0.22f, yaw, 2, 2, 0.8f, 0.85f, 0.95f, false)
        // Arms
        drawer.drawCube(px - cosY * 0.36f, py + 1.02f, pz - sinY * 0.36f, 0.20f, 0.68f, 0.20f, yaw, 0, 0, cr, cg, cb, false)
        drawer.drawCube(px + cosY * 0.36f + sinY * armSwing * 0.3f, py + 1.02f, pz + sinY * 0.36f - cosY * armSwing * 0.3f, 0.20f, 0.68f, 0.20f, yaw, 0, 0, cr, cg, cb, false)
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
            MobKind.ENDER_POKEMON -> {
                // Hovering articulated Ender Pokemon with flapping wings & aura crest
                val flap = sin(simulation.dayTime * 40f + enemy.pokemonDexNumber) * 0.28f * s
                val bob = sin(simulation.dayTime * 25f + enemy.pokemonDexNumber) * 0.18f * s
                drawer.drawCube(x, y + 1.0f * s + bob, z, 0.78f * s, 0.72f * s, 0.95f * s, yaw, bodyTile, frontTile, pr, pg, pb, false)
                drawer.drawCube(x + sinY * 0.55f * s, y + 1.38f * s + bob, z - cosY * 0.55f * s, 0.54f * s, 0.48f * s, 0.52f * s, yaw, frontTile, frontTile, ar, ag, ab, true)
                // Wings
                drawer.drawCube(x - cosY * 0.85f * s, y + 1.15f * s + bob + flap, z - sinY * 0.85f * s, 0.85f * s, 0.12f * s, 0.55f * s, yaw, -1, -1, ar, ag, ab, true)
                drawer.drawCube(x + cosY * 0.85f * s, y + 1.15f * s + bob + flap, z + sinY * 0.85f * s, 0.85f * s, 0.12f * s, 0.55f * s, yaw, -1, -1, ar, ag, ab, true)
                // Tail
                drawer.drawCube(x - sinY * 0.72f * s, y + 0.9f * s + bob, z + cosY * 0.72f * s, 0.24f * s, 0.24f * s, 0.7f * s, yaw, -1, -1, pr, pg, pb, false)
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
