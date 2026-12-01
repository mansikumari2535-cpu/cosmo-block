package com.example.engine

import android.graphics.Bitmap
import android.graphics.Color
import android.opengl.GLES20
import android.opengl.GLUtils
import kotlin.random.Random

/**
 * Generates crisp 16x16 pixel-art Minecraft-style mob textures packed into a 256x256
 * RGBA atlas (16x16 grid of 16px tiles) with GL_NEAREST nearest-neighbor sampling.
 */
object MobTextureAtlas {
    const val GRID_SIZE = 16
    const val TILE_PX = 16
    const val ATLAS_PX = GRID_SIZE * TILE_PX // 256x256

    const val TILE_CREEPER_SKIN = 0
    const val TILE_CREEPER_FACE = 1
    const val TILE_ZOMBIE_SKIN = 2
    const val TILE_ZOMBIE_FACE = 3
    const val TILE_ZOMBIE_TORSO = 4
    const val TILE_ZOMBIE_LEGS = 5
    const val TILE_SKELETON_BONE = 6
    const val TILE_SKELETON_FACE = 7
    const val TILE_SKELETON_TORSO = 8
    const val TILE_SPIDER_BODY = 9
    const val TILE_SPIDER_FACE = 10
    const val TILE_ENDERMAN_BODY = 11
    const val TILE_ENDERMAN_FACE = 12
    const val TILE_PIG_BODY = 13
    const val TILE_PIG_FACE = 14
    const val TILE_PIG_SNOUT = 15
    const val TILE_COW_BODY = 16
    const val TILE_COW_FACE = 17
    const val TILE_SHEEP_WOOL = 18
    const val TILE_SHEEP_FACE = 19
    const val TILE_CHICKEN_BODY = 20
    const val TILE_CHICKEN_FACE = 21
    const val TILE_STEVE_FACE = 22
    const val TILE_STEVE_SKIN = 23

    // Planetary villains (Nether, End, Moon, Mars, Sun)
    const val TILE_BLAZE_BODY = 24
    const val TILE_BLAZE_FACE = 25
    const val TILE_NETHER_BRUTE_BODY = 26
    const val TILE_NETHER_BRUTE_FACE = 27
    const val TILE_NETHER_BRUTE_ARMOR = 28
    const val TILE_SHULKER_SHELL = 29
    const val TILE_SHULKER_HEAD = 30
    const val TILE_REAVER_BODY = 31
    const val TILE_REAVER_FACE = 32
    const val TILE_LUNAR_DRONE_SHELL = 33
    const val TILE_LUNAR_DRONE_EYE = 34
    const val TILE_SELENITE_BODY = 35
    const val TILE_SELENITE_FACE = 36
    const val TILE_MARTIAN_BODY = 37
    const val TILE_MARTIAN_FACE = 38
    const val TILE_SCORCHER_BODY = 39
    const val TILE_SCORCHER_FACE = 40
    const val TILE_SOLAR_SERAPH_BODY = 41
    const val TILE_SOLAR_SERAPH_FACE = 42
    const val TILE_FLARE_TITAN_BODY = 43
    const val TILE_FLARE_TITAN_FACE = 44

    // Verity Warden & Ender Pokemon Team
    const val TILE_VERITY_WARDEN_BODY = 45
    const val TILE_VERITY_WARDEN_FACE = 46
    const val TILE_VERITY_WARDEN_HEART = 47
    const val TILE_POKEMON_BODY = 48
    const val TILE_POKEMON_FACE = 49
    const val TILE_POKEMON_ENDER_TRIM = 50

    const val MAX_TILE_ID = TILE_POKEMON_ENDER_TRIM

    data class TileRect(val u0: Float, val v0: Float, val uSize: Float, val vSize: Float)

    fun tileRect(tileId: Int): TileRect {
        val col = tileId % GRID_SIZE
        val row = tileId / GRID_SIZE
        val inv = 1f / GRID_SIZE.toFloat()
        val pad = 0.0012f
        return TileRect(
            u0 = col * inv + pad,
            v0 = row * inv + pad,
            uSize = inv - pad * 2f,
            vSize = inv - pad * 2f
        )
    }

    fun createAndUploadTexture(): Int {
        val bmp = Bitmap.createBitmap(ATLAS_PX, ATLAS_PX, Bitmap.Config.ARGB_8888)
        for (tileId in 0..MAX_TILE_ID) {
            val ox = (tileId % GRID_SIZE) * TILE_PX
            val oy = (tileId / GRID_SIZE) * TILE_PX
            paintMobTile(bmp, tileId, ox, oy)
        }

        val texIds = IntArray(1)
        GLES20.glGenTextures(1, texIds, 0)
        val texId = texIds[0]
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texId)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_NEAREST)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_NEAREST)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bmp, 0)
        bmp.recycle()
        return texId
    }

    private fun paintMobTile(bmp: Bitmap, tileId: Int, ox: Int, oy: Int) {
        val rng = Random(tileId * 7919 + 1337)
        when (tileId) {
            TILE_CREEPER_SKIN -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFF45A63E.toInt(), 0xFF398D32.toInt(), 0xFF5DBE53.toInt(), 0xFF2D7627.toInt(), 0xFF7AD26E.toInt()))
            }
            TILE_CREEPER_FACE -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFF45A63E.toInt(), 0xFF398D32.toInt(), 0xFF5DBE53.toInt(), 0xFF2D7627.toInt()))
                val black = 0xFF0A0D0A.toInt()
                // Minecraft Creeper 8x8 face scaled cleanly to 16x16 (2x2 blocks per texel)
                fillRect(bmp, ox, oy, 2, 4, 4, 4, black)   // Left eye
                fillRect(bmp, ox, oy, 10, 4, 4, 4, black)  // Right eye
                fillRect(bmp, ox, oy, 6, 8, 4, 2, black)   // Nose bridge
                fillRect(bmp, ox, oy, 4, 10, 8, 4, black)  // Mouth block
                fillRect(bmp, ox, oy, 4, 14, 2, 2, black)  // Left frown
                fillRect(bmp, ox, oy, 10, 14, 2, 2, black) // Right frown
            }
            TILE_ZOMBIE_SKIN -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFF4D7D3E.toInt(), 0xFF436F35.toInt(), 0xFF578B46.toInt(), 0xFF3B612F.toInt()))
            }
            TILE_ZOMBIE_FACE -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFF4D7D3E.toInt(), 0xFF436F35.toInt(), 0xFF578B46.toInt()))
                // Dark green zombie hair top
                fillRect(bmp, ox, oy, 0, 0, 16, 3, 0xFF36592B.toInt())
                // Sunken zombie eyes
                fillRect(bmp, ox, oy, 2, 7, 4, 2, 0xFF172614.toInt())
                fillRect(bmp, ox, oy, 10, 7, 4, 2, 0xFF172614.toInt())
                // Nose & mouth
                fillRect(bmp, ox, oy, 7, 9, 2, 2, 0xFF395D2D.toInt())
                fillRect(bmp, ox, oy, 5, 12, 6, 2, 0xFF2B4823.toInt())
            }
            TILE_ZOMBIE_TORSO -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFF00A8A8.toInt(), 0xFF009494.toInt(), 0xFF06BABA.toInt()))
                // Tattered collar revealing green chest
                fillRect(bmp, ox, oy, 6, 0, 4, 3, 0xFF4D7D3E.toInt())
                fillRect(bmp, ox, oy, 0, 14, 16, 2, 0xFF007D7D.toInt())
            }
            TILE_ZOMBIE_LEGS -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFF3B3FA8.toInt(), 0xFF323694.toInt(), 0xFF464AB8.toInt()))
                fillRect(bmp, ox, oy, 0, 13, 16, 3, 0xFF4E4E56.toInt())
            }
            TILE_SKELETON_BONE -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFFD5D5D5.toInt(), 0xFFC6C6C6.toInt(), 0xFFE2E2E2.toInt(), 0xFFB8B8B8.toInt()))
            }
            TILE_SKELETON_FACE -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFFDCDCDC.toInt(), 0xFFCFCFCF.toInt(), 0xFFE6E6E6.toInt()))
                fillRect(bmp, ox, oy, 2, 6, 4, 3, 0xFF222222.toInt())  // Left socket
                fillRect(bmp, ox, oy, 10, 6, 4, 3, 0xFF222222.toInt()) // Right socket
                fillRect(bmp, ox, oy, 7, 9, 2, 2, 0xFF444444.toInt())  // Nasal cavity
                fillRect(bmp, ox, oy, 3, 12, 10, 2, 0xFF333333.toInt()) // Teeth bar
                fillRect(bmp, ox, oy, 5, 12, 1, 2, 0xFFC8C8C8.toInt())
                fillRect(bmp, ox, oy, 8, 12, 1, 2, 0xFFC8C8C8.toInt())
                fillRect(bmp, ox, oy, 11, 12, 1, 2, 0xFFC8C8C8.toInt())
            }
            TILE_SKELETON_TORSO -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFF4E4E4E.toInt(), 0xFF5A5A5A.toInt()))
                val bone = 0xFFD6D6D6.toInt()
                fillRect(bmp, ox, oy, 7, 0, 2, 16, bone) // Spine
                fillRect(bmp, ox, oy, 2, 2, 12, 2, bone) // Rib 1
                fillRect(bmp, ox, oy, 2, 6, 12, 2, bone) // Rib 2
                fillRect(bmp, ox, oy, 2, 10, 12, 2, bone) // Rib 3
                fillRect(bmp, ox, oy, 3, 14, 10, 2, bone) // Pelvis
            }
            TILE_SPIDER_BODY -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFF2D2428.toInt(), 0xFF231B1F.toInt(), 0xFF382D32.toInt(), 0xFF1A1417.toInt()))
                fillRect(bmp, ox, oy, 2, 4, 12, 2, 0xFF191316.toInt())
                fillRect(bmp, ox, oy, 2, 10, 12, 2, 0xFF191316.toInt())
            }
            TILE_SPIDER_FACE -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFF292024.toInt(), 0xFF1F181B.toInt(), 0xFF33282D.toInt()))
                val red = 0xFFD91A1A.toInt()
                val glow = 0xFFFF5555.toInt()
                // 8 glowing spider eyes
                fillRect(bmp, ox, oy, 2, 5, 3, 2, red); setPx(bmp, ox + 2, oy + 5, glow)
                fillRect(bmp, ox, oy, 11, 5, 3, 2, red); setPx(bmp, ox + 12, oy + 5, glow)
                fillRect(bmp, ox, oy, 5, 7, 2, 2, red)
                fillRect(bmp, ox, oy, 9, 7, 2, 2, red)
                fillRect(bmp, ox, oy, 3, 9, 2, 2, red)
                fillRect(bmp, ox, oy, 11, 9, 2, 2, red)
                fillRect(bmp, ox, oy, 6, 11, 4, 2, 0xFF120C0E.toInt()) // Mandibles
            }
            TILE_ENDERMAN_BODY -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFF141416.toInt(), 0xFF1B1B1E.toInt(), 0xFF0E0E10.toInt()))
            }
            TILE_ENDERMAN_FACE -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFF151518.toInt(), 0xFF1C1C20.toInt(), 0xFF101012.toInt()))
                val outerEye = 0xFFCC00FA.toInt()
                val pupil = 0xFFF2B8FF.toInt()
                fillRect(bmp, ox, oy, 1, 7, 5, 2, outerEye)
                fillRect(bmp, ox, oy, 3, 7, 2, 2, pupil)
                fillRect(bmp, ox, oy, 10, 7, 5, 2, outerEye)
                fillRect(bmp, ox, oy, 11, 7, 2, 2, pupil)
            }
            TILE_PIG_BODY -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFFF0A5A2.toInt(), 0xFFE69490.toInt(), 0xFFF5B4B1.toInt()))
            }
            TILE_PIG_FACE -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFFF0A5A2.toInt(), 0xFFE69490.toInt(), 0xFFF5B4B1.toInt()))
                // Classic outer-corner derpy pig eyes
                fillRect(bmp, ox, oy, 0, 7, 2, 2, 0xFF1C1818.toInt())
                fillRect(bmp, ox, oy, 2, 7, 2, 2, 0xFFFFFFFF.toInt())
                fillRect(bmp, ox, oy, 14, 7, 2, 2, 0xFF1C1818.toInt())
                fillRect(bmp, ox, oy, 12, 7, 2, 2, 0xFFFFFFFF.toInt())
            }
            TILE_PIG_SNOUT -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFFEA9090.toInt(), 0xFFF4A8A6.toInt()))
                fillRect(bmp, ox, oy, 2, 5, 3, 5, 0xFF6B2B2D.toInt())
                fillRect(bmp, ox, oy, 11, 5, 3, 5, 0xFF6B2B2D.toInt())
            }
            TILE_COW_BODY -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFF443626.toInt(), 0xFF392D1F.toInt(), 0xFF4E3E2C.toInt()))
                // Classic white cow patches
                val patch = 0xFFDADADA.toInt()
                fillRect(bmp, ox, oy, 2, 2, 5, 4, patch)
                fillRect(bmp, ox, oy, 9, 7, 6, 5, patch)
                fillRect(bmp, ox, oy, 1, 11, 4, 3, patch)
            }
            TILE_COW_FACE -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFF443626.toInt(), 0xFF392D1F.toInt(), 0xFF4E3E2C.toInt()))
                fillRect(bmp, ox, oy, 5, 2, 6, 4, 0xFFD9D9D9.toInt()) // Forehead blaze
                fillRect(bmp, ox, oy, 1, 6, 2, 2, 0xFF1B1510.toInt())
                fillRect(bmp, ox, oy, 3, 6, 1, 2, 0xFFFFFFFF.toInt())
                fillRect(bmp, ox, oy, 13, 6, 2, 2, 0xFF1B1510.toInt())
                fillRect(bmp, ox, oy, 12, 6, 1, 2, 0xFFFFFFFF.toInt())
                fillRect(bmp, ox, oy, 3, 10, 10, 5, 0xFFBCA59B.toInt()) // Muzzle
                fillRect(bmp, ox, oy, 4, 11, 2, 2, 0xFF5D4B43.toInt())
                fillRect(bmp, ox, oy, 10, 11, 2, 2, 0xFF5D4B43.toInt())
            }
            TILE_SHEEP_WOOL -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFFEFEFEF.toInt(), 0xFFE2E2E2.toInt(), 0xFFF7F7F7.toInt(), 0xFFD6D6D6.toInt()))
            }
            TILE_SHEEP_FACE -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFFE7C5B3.toInt(), 0xFFDCB5A0.toInt()))
                val wool = 0xFFEAEAEA.toInt()
                fillRect(bmp, ox, oy, 0, 0, 16, 4, wool) // Wool crown
                fillRect(bmp, ox, oy, 0, 4, 2, 12, wool)
                fillRect(bmp, ox, oy, 14, 4, 2, 12, wool)
                fillRect(bmp, ox, oy, 2, 6, 2, 2, 0xFFFFFFFF.toInt())
                fillRect(bmp, ox, oy, 4, 6, 1, 2, 0xFF1A1A1A.toInt())
                fillRect(bmp, ox, oy, 12, 6, 2, 2, 0xFFFFFFFF.toInt())
                fillRect(bmp, ox, oy, 11, 6, 1, 2, 0xFF1A1A1A.toInt())
                fillRect(bmp, ox, oy, 5, 11, 6, 3, 0xFFF0A2A2.toInt()) // Pink nose
            }
            TILE_CHICKEN_BODY -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFFFAFAFA.toInt(), 0xFFEEEEEE.toInt(), 0xFFFFFFFF.toInt(), 0xFFE2E2E2.toInt()))
            }
            TILE_CHICKEN_FACE -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFFFAFAFA.toInt(), 0xFFEEEEEE.toInt()))
                fillRect(bmp, ox, oy, 2, 5, 2, 2, 0xFF181818.toInt())
                fillRect(bmp, ox, oy, 12, 5, 2, 2, 0xFF181818.toInt())
                fillRect(bmp, ox, oy, 4, 8, 8, 3, 0xFFE6A817.toInt()) // Beak
                fillRect(bmp, ox, oy, 6, 11, 4, 4, 0xFFC82020.toInt()) // Red wattle
            }
            TILE_STEVE_FACE -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFFC99874.toInt(), 0xFFBE8D69.toInt(), 0xFFD2A37E.toInt()))
                fillRect(bmp, ox, oy, 0, 0, 16, 4, 0xFF3E2918.toInt()) // Hair
                fillRect(bmp, ox, oy, 2, 7, 2, 2, 0xFFFFFFFF.toInt())
                fillRect(bmp, ox, oy, 4, 7, 2, 2, 0xFF3E64E8.toInt()) // Blue eye
                fillRect(bmp, ox, oy, 12, 7, 2, 2, 0xFFFFFFFF.toInt())
                fillRect(bmp, ox, oy, 10, 7, 2, 2, 0xFF3E64E8.toInt())
                fillRect(bmp, ox, oy, 6, 9, 4, 2, 0xFFB07B56.toInt()) // Nose
                fillRect(bmp, ox, oy, 4, 12, 8, 3, 0xFF563420.toInt()) // Beard/smile
            }
            TILE_STEVE_SKIN -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFFC99874.toInt(), 0xFFBE8D69.toInt(), 0xFFD2A37E.toInt()))
            }
            TILE_BLAZE_BODY -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFFFFA800.toInt(), 0xFFFF7A00.toInt(), 0xFFFFD000.toInt(), 0xFFD94A00.toInt()))
            }
            TILE_BLAZE_FACE -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFFFFB703.toInt(), 0xFFFF8C00.toInt(), 0xFFD95300.toInt()))
                fillRect(bmp, ox, oy, 0, 0, 16, 4, 0xFF7A2800.toInt())
                fillRect(bmp, ox, oy, 2, 6, 4, 3, 0xFF421200.toInt())
                fillRect(bmp, ox, oy, 3, 7, 2, 2, 0xFFFFFF88.toInt())
                fillRect(bmp, ox, oy, 10, 6, 4, 3, 0xFF421200.toInt())
                fillRect(bmp, ox, oy, 11, 7, 2, 2, 0xFFFFFF88.toInt())
                fillRect(bmp, ox, oy, 4, 12, 8, 2, 0xFF8C2D00.toInt())
            }
            TILE_NETHER_BRUTE_BODY -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFF9E4B40.toInt(), 0xFF84382F.toInt(), 0xFFB85C4E.toInt()))
            }
            TILE_NETHER_BRUTE_FACE -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFFA85448.toInt(), 0xFF8F3E33.toInt(), 0xFFBE6458.toInt()))
                // Scarred war-paint brow
                fillRect(bmp, ox, oy, 0, 2, 16, 3, 0xFF3A1414.toInt())
                fillRect(bmp, ox, oy, 2, 6, 3, 2, 0xFFFFFFFF.toInt())
                fillRect(bmp, ox, oy, 3, 6, 1, 2, 0xFF1A0909.toInt())
                fillRect(bmp, ox, oy, 11, 6, 3, 2, 0xFFFFFFFF.toInt())
                fillRect(bmp, ox, oy, 12, 6, 1, 2, 0xFF1A0909.toInt())
                // Broad piglin snout + ivory tusks
                fillRect(bmp, ox, oy, 4, 9, 8, 5, 0xFFCF7668.toInt())
                fillRect(bmp, ox, oy, 5, 10, 2, 3, 0xFF521814.toInt())
                fillRect(bmp, ox, oy, 9, 10, 2, 3, 0xFF521814.toInt())
                fillRect(bmp, ox, oy, 2, 11, 2, 4, 0xFFF5EFE0.toInt())
                fillRect(bmp, ox, oy, 12, 11, 2, 4, 0xFFF5EFE0.toInt())
            }
            TILE_NETHER_BRUTE_ARMOR -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFF282026.toInt(), 0xFF382C34.toInt(), 0xFF1E171C.toInt()))
                // Gold Netherite shoulder trim & belt
                fillRect(bmp, ox, oy, 0, 0, 16, 3, 0xFFF5B700.toInt())
                fillRect(bmp, ox, oy, 0, 12, 16, 3, 0xFFD99B00.toInt())
                fillRect(bmp, ox, oy, 6, 5, 4, 4, 0xFFFF5E00.toInt())
            }
            TILE_SHULKER_SHELL -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFF8C4994.toInt(), 0xFF74377C.toInt(), 0xFFA25CAB.toInt()))
                val rim = 0xFF56235E.toInt()
                fillRect(bmp, ox, oy, 0, 0, 16, 2, rim)
                fillRect(bmp, ox, oy, 0, 14, 16, 2, rim)
                fillRect(bmp, ox, oy, 0, 6, 16, 2, 0xFFBA78C4.toInt())
            }
            TILE_SHULKER_HEAD -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFFE6DC9C.toInt(), 0xFFD4C886.toInt(), 0xFFF2EAB4.toInt()))
                fillRect(bmp, ox, oy, 3, 6, 3, 3, 0xFF1D1024.toInt())
                fillRect(bmp, ox, oy, 10, 6, 3, 3, 0xFF1D1024.toInt())
                fillRect(bmp, ox, oy, 4, 7, 1, 1, 0xFFE879F9.toInt())
                fillRect(bmp, ox, oy, 11, 7, 1, 1, 0xFFE879F9.toInt())
                fillRect(bmp, ox, oy, 5, 11, 6, 2, 0xFF7A6D42.toInt())
            }
            TILE_REAVER_BODY -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFF1A102B.toInt(), 0xFF281940.toInt(), 0xFF120B1F.toInt()))
                fillRect(bmp, ox, oy, 0, 7, 16, 2, 0xFF7C3AED.toInt())
            }
            TILE_REAVER_FACE -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFF1A102B.toInt(), 0xFF231538.toInt()))
                fillRect(bmp, ox, oy, 1, 6, 5, 2, 0xFFE879F9.toInt())
                fillRect(bmp, ox, oy, 10, 6, 5, 2, 0xFFE879F9.toInt())
                fillRect(bmp, ox, oy, 3, 6, 2, 2, 0xFFFFFFFF.toInt())
                fillRect(bmp, ox, oy, 11, 6, 2, 2, 0xFFFFFFFF.toInt())
                fillRect(bmp, ox, oy, 5, 11, 6, 3, 0xFF4C1D95.toInt())
            }
            TILE_LUNAR_DRONE_SHELL -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFFCBD5E1.toInt(), 0xFF94A3B8.toInt(), 0xFFE2E8F0.toInt()))
                fillRect(bmp, ox, oy, 0, 0, 16, 2, 0xFF475569.toInt())
                fillRect(bmp, ox, oy, 0, 14, 16, 2, 0xFF475569.toInt())
                fillRect(bmp, ox, oy, 2, 7, 12, 2, 0xFF38BDF8.toInt())
            }
            TILE_LUNAR_DRONE_EYE -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFF94A3B8.toInt(), 0xFFCBD5E1.toInt()))
                fillRect(bmp, ox, oy, 2, 4, 12, 8, 0xFF0F172A.toInt())
                fillRect(bmp, ox, oy, 4, 6, 8, 4, 0xFF00E5FF.toInt())
                fillRect(bmp, ox, oy, 6, 7, 4, 2, 0xFFFFFFFF.toInt())
            }
            TILE_SELENITE_BODY -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFF7C8492.toInt(), 0xFF666E7C.toInt(), 0xFF969EAC.toInt()))
                fillRect(bmp, ox, oy, 5, 5, 6, 6, 0xFF9D4EDD.toInt())
                fillRect(bmp, ox, oy, 6, 6, 4, 4, 0xFF00E5FF.toInt())
            }
            TILE_SELENITE_FACE -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFF8C929E.toInt(), 0xFF727885.toInt(), 0xFFA4ACB8.toInt()))
                fillRect(bmp, ox, oy, 2, 5, 4, 3, 0xFF1E293B.toInt())
                fillRect(bmp, ox, oy, 3, 6, 2, 2, 0xFFC084FC.toInt())
                fillRect(bmp, ox, oy, 10, 5, 4, 3, 0xFF1E293B.toInt())
                fillRect(bmp, ox, oy, 11, 6, 2, 2, 0xFFC084FC.toInt())
                fillRect(bmp, ox, oy, 4, 11, 8, 3, 0xFF334155.toInt())
            }
            TILE_MARTIAN_BODY -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFF991B1B.toInt(), 0xFF7F1D1D.toInt(), 0xFFB91C1C.toInt()))
                fillRect(bmp, ox, oy, 2, 3, 12, 2, 0xFF450A0A.toInt())
                fillRect(bmp, ox, oy, 2, 9, 12, 2, 0xFF450A0A.toInt())
            }
            TILE_MARTIAN_FACE -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFFB91C1C.toInt(), 0xFF991B1B.toInt(), 0xFFDC2626.toInt()))
                // Three glowing green Martian predator eyes
                fillRect(bmp, ox, oy, 2, 6, 3, 3, 0xFF4ADE80.toInt())
                fillRect(bmp, ox, oy, 6, 3, 4, 3, 0xFF86EFAC.toInt())
                fillRect(bmp, ox, oy, 11, 6, 3, 3, 0xFF4ADE80.toInt())
                fillRect(bmp, ox, oy, 4, 11, 8, 3, 0xFF450A0A.toInt())
            }
            TILE_SCORCHER_BODY -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFFC2410C.toInt(), 0xFF9A3412.toInt(), 0xFFEA580C.toInt(), 0xFF7C2D12.toInt()))
            }
            TILE_SCORCHER_FACE -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFF9A3412.toInt(), 0xFFC2410C.toInt()))
                fillRect(bmp, ox, oy, 2, 5, 4, 3, 0xFFFFD600.toInt())
                fillRect(bmp, ox, oy, 10, 5, 4, 3, 0xFFFFD600.toInt())
                fillRect(bmp, ox, oy, 5, 10, 6, 4, 0xFFFF5722.toInt())
            }
            TILE_SOLAR_SERAPH_BODY -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFFFFF3B0.toInt(), 0xFFFFD60A.toInt(), 0xFFFFB703.toInt()))
                fillRect(bmp, ox, oy, 6, 2, 4, 12, 0xFFFFFFFF.toInt())
            }
            TILE_SOLAR_SERAPH_FACE -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFFFFEA00.toInt(), 0xFFFFD600.toInt(), 0xFFFFF8D6.toInt()))
                fillRect(bmp, ox, oy, 0, 0, 16, 3, 0xFFFF9100.toInt())
                fillRect(bmp, ox, oy, 2, 6, 4, 3, 0xFFFFFFFF.toInt())
                fillRect(bmp, ox, oy, 10, 6, 4, 3, 0xFFFFFFFF.toInt())
                fillRect(bmp, ox, oy, 5, 11, 6, 2, 0xFFFF5722.toInt())
            }
            TILE_FLARE_TITAN_BODY -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFF2B120C.toInt(), 0xFF3E180F.toInt(), 0xFF1F0A06.toInt()))
                // Molten lava cracks
                fillRect(bmp, ox, oy, 2, 3, 4, 2, 0xFFFF6D00.toInt())
                fillRect(bmp, ox, oy, 9, 5, 5, 2, 0xFFFFD600.toInt())
                fillRect(bmp, ox, oy, 4, 10, 7, 3, 0xFFFF5722.toInt())
            }
            TILE_FLARE_TITAN_FACE -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFF3B140C.toInt(), 0xFF240B06.toInt()))
                fillRect(bmp, ox, oy, 0, 0, 16, 3, 0xFFFF9100.toInt())
                fillRect(bmp, ox, oy, 2, 6, 4, 3, 0xFFFFEA00.toInt())
                fillRect(bmp, ox, oy, 10, 6, 4, 3, 0xFFFFEA00.toInt())
                fillRect(bmp, ox, oy, 4, 11, 8, 3, 0xFFFF3D00.toInt())
            }
            TILE_VERITY_WARDEN_BODY -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFF0A242E.toInt(), 0xFF0F3240.toInt(), 0xFF061922.toInt(), 0xFF134050.toInt()))
                // Sculk ribs & bioluminescent teal veins
                val bone = 0xFFD0D8DC.toInt()
                val glow = 0xFF00F5D4.toInt()
                fillRect(bmp, ox, oy, 2, 2, 12, 2, bone)
                fillRect(bmp, ox, oy, 2, 6, 12, 2, glow)
                fillRect(bmp, ox, oy, 2, 10, 12, 2, bone)
                fillRect(bmp, ox, oy, 6, 0, 4, 16, 0xFF071B24.toInt())
                fillRect(bmp, ox, oy, 7, 4, 2, 8, glow)
            }
            TILE_VERITY_WARDEN_FACE -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFF0A242E.toInt(), 0xFF0E2E3B.toInt(), 0xFF071A22.toInt()))
                // Blind sculk brow & glowing echoing mouth
                fillRect(bmp, ox, oy, 0, 0, 16, 4, 0xFF06161E.toInt())
                fillRect(bmp, ox, oy, 1, 5, 14, 3, 0xFF00B4D8.toInt())
                fillRect(bmp, ox, oy, 4, 9, 8, 5, 0xFF031016.toInt())
                fillRect(bmp, ox, oy, 5, 10, 6, 3, 0xFF00F5D4.toInt())
            }
            TILE_VERITY_WARDEN_HEART -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFF08222B.toInt(), 0xFF0C2E3A.toInt()))
                fillRect(bmp, ox, oy, 2, 2, 12, 12, 0xFF00B4D8.toInt())
                fillRect(bmp, ox, oy, 4, 4, 8, 8, 0xFF00F5D4.toInt())
                fillRect(bmp, ox, oy, 6, 6, 4, 4, 0xFFE0FFFF.toInt())
            }
            TILE_POKEMON_BODY -> {
                // High-brightness neutral textured fur/scale canvas so per-Pokemon tint renders vividly
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFFFFFFFF.toInt(), 0xFFF2F2F6.toInt(), 0xFFE4E4EC.toInt(), 0xFFFAFAFF.toInt()))
            }
            TILE_POKEMON_FACE -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFFFFFFFF.toInt(), 0xFFF2F2F8.toInt(), 0xFFEAEAF2.toInt()))
                // Expressive Ender-tinted eyes & fierce grin
                val rim = 0xFF140C24.toInt()
                val enderGlow = 0xFFE879F9.toInt()
                fillRect(bmp, ox, oy, 2, 5, 4, 4, rim)
                fillRect(bmp, ox, oy, 10, 5, 4, 4, rim)
                fillRect(bmp, ox, oy, 3, 6, 2, 2, enderGlow)
                fillRect(bmp, ox, oy, 11, 6, 2, 2, enderGlow)
                setPx(bmp, ox + 3, oy + 6, 0xFFFFFFFF.toInt())
                setPx(bmp, ox + 11, oy + 6, 0xFFFFFFFF.toInt())
                fillRect(bmp, ox, oy, 6, 11, 4, 2, 0xFF2B1845.toInt())
            }
            TILE_POKEMON_ENDER_TRIM -> {
                fillMottled(bmp, ox, oy, rng, intArrayOf(0xFF28123D.toInt(), 0xFF1A0B29.toInt(), 0xFF3E1C5E.toInt()))
                fillRect(bmp, ox, oy, 0, 7, 16, 2, 0xFFE879F9.toInt())
                fillRect(bmp, ox, oy, 7, 0, 2, 16, 0xFFA855F7.toInt())
            }
        }
    }

    private fun fillMottled(bmp: Bitmap, ox: Int, oy: Int, rng: Random, palette: IntArray) {
        for (y in 0 until TILE_PX) {
            for (x in 0 until TILE_PX) {
                bmp.setPixel(ox + x, oy + y, palette[rng.nextInt(palette.size)])
            }
        }
    }

    private fun fillRect(bmp: Bitmap, ox: Int, oy: Int, rx: Int, ry: Int, rw: Int, rh: Int, color: Int) {
        for (y in ry until (ry + rh).coerceAtMost(TILE_PX)) {
            for (x in rx until (rx + rw).coerceAtMost(TILE_PX)) {
                bmp.setPixel(ox + x, oy + y, color)
            }
        }
    }

    private fun setPx(bmp: Bitmap, x: Int, y: Int, color: Int) {
        bmp.setPixel(x, y, Color.argb(255, Color.red(color), Color.green(color), Color.blue(color)))
    }
}
