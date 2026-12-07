package com.example.engine

import com.example.argbColor
import com.example.colorAlpha
import com.example.colorBlue
import com.example.colorGreen
import com.example.colorRed

object MobTextureAtlas {
    const val ATLAS_SIZE = 256
    const val TILE_SIZE = 32
    const val MAX_TILE_ID = 59

    data class TileRect(val u0: Float, val v0: Float, val u1: Float, val v1: Float) {
        val uSize: Float get() = u1 - u0
        val vSize: Float get() = v1 - v0
    }

    fun tileRect(tileIndex: Int): TileRect {
        val clamped = tileIndex.coerceIn(0, MAX_TILE_ID)
        val col = clamped % 8
        val row = clamped / 8
        val u0 = (col * TILE_SIZE).toFloat() / ATLAS_SIZE
        val v0 = (row * TILE_SIZE).toFloat() / ATLAS_SIZE
        val u1 = ((col + 1) * TILE_SIZE).toFloat() / ATLAS_SIZE
        val v1 = ((row + 1) * TILE_SIZE).toFloat() / ATLAS_SIZE
        val eps = 0.0005f
        return TileRect(u0 + eps, v0 + eps, u1 - eps, v1 - eps)
    }

    fun buildMobAtlasArgbPixels(): IntArray {
        val pixels = IntArray(ATLAS_SIZE * ATLAS_SIZE) { 0x00000000 }
        for (tileId in 0..MAX_TILE_ID) {
            val col = tileId % 8
            val row = tileId / 8
            val startX = col * TILE_SIZE
            val startY = row * TILE_SIZE

            for (y in 0 until TILE_SIZE) {
                for (x in 0 until TILE_SIZE) {
                    val color = sampleMobPixel(tileId, x, y)
                    pixels[(startY + y) * ATLAS_SIZE + (startX + x)] = color
                }
            }
        }
        return pixels
    }

    fun buildMobAtlasRgbaBytes(): ByteArray {
        val argb = buildMobAtlasArgbPixels()
        val bytes = ByteArray(argb.size * 4)
        for (i in argb.indices) {
            val c = argb[i]
            val off = i * 4
            bytes[off + 0] = colorRed(c).toByte()
            bytes[off + 1] = colorGreen(c).toByte()
            bytes[off + 2] = colorBlue(c).toByte()
            bytes[off + 3] = colorAlpha(c).toByte()
        }
        return bytes
    }

    private fun sampleMobPixel(tileId: Int, x: Int, y: Int): Int {
        // 8x8 coarse pixel grid scaled 4x to 32x32 for crisp classic Minecraft proportions
        val px = x / 4
        val py = y / 4
        val noise = ((px * 31 + py * 17 + tileId * 13) % 5) - 2
        fun shade(c: Int, delta: Int): Int {
            val r = (colorRed(c) + delta * 6).coerceIn(0, 255)
            val g = (colorGreen(c) + delta * 6).coerceIn(0, 255)
            val b = (colorBlue(c) + delta * 6).coerceIn(0, 255)
            return argbColor(255, r, g, b)
        }

        return when (tileId) {
            0 -> shade(0xFF00AFAF.toInt(), noise) // Steve classic cyan shirt
            1 -> when {
                py <= 1 -> shade(0xFF3E2723.toInt(), noise) // Steve dark brown hair
                py == 3 && (px == 1 || px == 2) -> if (px == 1) 0xFFFFFFFF.toInt() else 0xFF4F46E5.toInt()
                py == 3 && (px == 5 || px == 6) -> if (px == 6) 0xFFFFFFFF.toInt() else 0xFF4F46E5.toInt()
                py == 4 && px in 3..4 -> 0xFFAA7E58.toInt() // Nose
                py == 6 && px in 2..5 -> 0xFF6D4C41.toInt() // Smile
                else -> shade(0xFFE0B490.toInt(), noise)
            }
            2 -> if (py == 3 && (px == 1 || px == 2 || px == 5 || px == 6)) 0xFFEF4444.toInt()
                 else shade(0xFF2B2323.toInt(), noise) // Spider eyes / Steve jeans
            3 -> if (py == 3 && (px == 1 || px == 2 || px == 5 || px == 6)) 0xFF1B3A1E.toInt()
                 else shade(0xFF4C8E4B.toInt(), noise) // Classic Minecraft Zombie green
            4 -> {
                // Iconic Minecraft Creeper face in center
                val eyeL = (px in 1..2 && py in 2..3)
                val eyeR = (px in 5..6 && py in 2..3)
                val nose = (px in 3..4 && py in 4..5)
                val mouth = (px in 2..5 && py == 5) || ((px == 2 || px == 5) && py == 6)
                if (eyeL || eyeR || nose || mouth) 0xFF111811.toInt()
                else shade(0xFF3BA843.toInt(), noise)
            }
            5 -> if (py == 3 && (px == 1 || px == 2 || px == 5 || px == 6)) 0xFFFF3DF0.toInt()
                 else shade(0xFF16131C.toInt(), noise) // Wither Imp / Enderman violet eyes
            6 -> {
                // Verity Warden Deep Dark Sculk + glowing cyan core
                val sonicEyes = py == 2 && (px == 1 || px == 6)
                val ribCore = px in 2..5 && py in 4..6 && (px + py) % 2 == 0
                when {
                    sonicEyes || ribCore -> 0xFF00F5D4.toInt()
                    py <= 1 && (px == 0 || px == 7) -> 0xFF00B4D8.toInt()
                    else -> shade(0xFF0D2B36.toInt(), noise)
                }
            }
            7 -> {
                // Lumifox - glowing gold & sky-cyan cosmic fox fur and bright starlight eyes
                val earTip = py <= 1 && (px <= 1 || px >= 6)
                val eye = py == 3 && (px == 1 || px == 6)
                val blaze = py in 4..6 && px in 3..4
                when {
                    eye -> 0xFF38BDF8.toInt()
                    earTip -> 0xFFE0F2FE.toInt()
                    blaze -> 0xFFFEF08A.toInt()
                    else -> shade(0xFFF59E0B.toInt(), noise)
                }
            }
            8 -> {
                // Skeleton classic skull
                val eyes = py == 3 && (px in 1..2 || px in 5..6)
                val mouth = py == 5 && px in 2..5
                if (eyes) 0xFF1F2937.toInt() else if (mouth) 0xFF4B5563.toInt() else shade(0xFFDCDCDC.toInt(), noise)
            }
            9 -> when {
                py == 3 && (px == 1 || px == 6) -> 0xFF1F2937.toInt()
                py in 4..5 && px in 2..5 -> 0xFFE87A82.toInt() // Snout
                else -> shade(0xFFF49CA3.toInt(), noise)
            }
            10 -> when {
                py == 3 && (px == 1 || px == 6) -> 0xFF111827.toInt()
                py >= 5 && px in 2..5 -> 0xFFCFBFBE.toInt()
                (px + py * 2) % 7 == 0 -> 0xFFE5E7EB.toInt() // Cow white patches
                else -> shade(0xFF4B382A.toInt(), noise)
            }
            11 -> if (py in 2..5 && px in 2..5) shade(0xFFDABEA5.toInt(), noise)
                  else shade(0xFFF3F4F6.toInt(), noise) // Sheep
            12 -> when {
                py == 3 && (px == 2 || px == 5) -> 0xFF111827.toInt()
                py == 4 && px in 3..4 -> 0xFFF59E0B.toInt() // Beak
                py == 5 && px in 3..4 -> 0xFFEF4444.toInt() // Wattle
                else -> shade(0xFFFFFFFF.toInt(), noise)
            }
            13 -> if (py == 3 && (px == 1 || px == 6)) 0xFFFEF08A.toInt() else shade(0xFFFF8C00.toInt(), noise) // Blaze
            14 -> if (py in 4..5 && px in 1..6) 0xFFFF5E00.toInt() else shade(0xFF5A160C.toInt(), noise) // Magma Brute
            15 -> if (py in 2..4 && px in 1..6) 0xFF38BDF8.toInt() else shade(0xFF94A3B8.toInt(), noise) // Lunar Drone
            16 -> if (py == 3 && (px == 2 || px == 5)) 0xFF38BDF8.toInt() else shade(0xFF64748B.toInt(), noise) // Crater Golem
            17 -> if (py == 3 && (px == 1 || px == 2 || px == 5 || px == 6)) 0xFFEF4444.toInt() else shade(0xFF9A3412.toInt(), noise) // Martian Scorpion
            18 -> if (py == 3 && px in 2..5) 0xFFFDBA74.toInt() else shade(0xFFC2410C.toInt(), noise) // Dust Raider
            19 -> if (py == 3 && (px == 2 || px == 5)) 0xFFFFFFFF.toInt() else shade(0xFFF59E0B.toInt(), noise) // Solar Seraph
            20 -> if (py == 3 && px in 2..5) 0xFFFEF08A.toInt() else shade(0xFFDC2626.toInt(), noise) // Plasma Wraith
            21 -> if (py == 3 && (px == 2 || px == 5)) 0xFFFFEA00.toInt() else shade(0xFF78350F.toInt(), noise) // Solar Scarab (Mercury)
            22 -> if (py in 2..3 && px in 2..5) 0xFFFF9E00.toInt() else shade(0xFF4A3728.toInt(), noise) // Scorch Golem (Mercury)
            23 -> if (py == 3 && (px == 1 || px == 6)) 0xFFFEF08A.toInt() else shade(0xFFCA8A04.toInt(), noise) // Sulfur Wraith (Venus)
            24 -> if (py in 3..4 && px in 1..6) 0xFFEAB308.toInt() else shade(0xFF713F12.toInt(), noise) // Acid Crawler (Venus)
            25 -> if (py == 3 && (px == 1 || px == 6)) 0xFFFDBA74.toInt() else shade(0xFF9A3412.toInt(), noise) // Storm Leviathan (Jupiter)
            26 -> if (py in 2..5 && px in 2..5) 0xFF38BDF8.toInt() else shade(0xFFEA580C.toInt(), noise) // Gale Spark (Jupiter)
            27 -> if (py == 3 && (px == 2 || px == 5)) 0xFFBAE6FD.toInt() else shade(0xFFD4A359.toInt(), noise) // Ring Sentinel (Saturn)
            28 -> if (py == 3 && px in 2..5) 0xFFFFFFFF.toInt() else shade(0xFF0284C7.toInt(), noise) // Cryo Wraith (Saturn)
            29 -> if (py == 3 && (px == 1 || px == 6)) 0xFFCFFAFE.toInt() else shade(0xFF0891B2.toInt(), noise) // Frost Shade (Uranus)
            30 -> if (py in 3..4 && px in 2..5) 0xFF67E8F9.toInt() else shade(0xFF155E75.toInt(), noise) // Glacier Stalker (Uranus)
            31 -> if (py == 3 && (px == 2 || px == 5)) 0xFF00F5D4.toInt() else shade(0xFF1E3A8A.toInt(), noise) // Abyssal Drifter (Neptune)
            32 -> if (py in 2..4 && px in 2..5) 0xFF00F5D4.toInt() else shade(0xFF1D4ED8.toInt(), noise) // Trident Guard (Neptune)
            33 -> {
                // Wither Boss Ribcage Body (charred obsidian bone ribs + dark core)
                val rib = (py == 1 || py == 3 || py == 5) && px in 1..6
                val spine = px in 3..4
                when {
                    rib || spine -> shade(0xFF3F3D46.toInt(), noise)
                    else -> shade(0xFF151318.toInt(), noise)
                }
            }
            34 -> {
                // Wither Boss Skull Face (glowing cyan-white eyes + grim bone teeth)
                val eyeL = py == 3 && px in 1..2
                val eyeR = py == 3 && px in 5..6
                val teeth = py == 6 && px in 2..5 && px % 2 == 0
                when {
                    eyeL || eyeR -> 0xFFE0FFFF.toInt()
                    teeth -> 0xFF9CA3AF.toInt()
                    else -> shade(0xFF1D1A21.toInt(), noise)
                }
            }
            35 -> {
                // Voidling - sleek obsidian carapace with glowing violet-magenta eyes
                val eyeL = py == 3 && px in 1..2
                val eyeR = py == 3 && px in 5..6
                val rune = (px == 3 || px == 4) && py == 5
                when {
                    eyeL || eyeR -> 0xFFE879F9.toInt()
                    rune -> 0xFF9D4EDD.toInt()
                    else -> shade(0xFF1E132F.toInt(), noise)
                }
            }
            36 -> {
                // Magmox - cracked charcoal-obsidian hide with glowing molten magma veins & amber eyes
                val eye = py == 3 && (px in 1..2 || px in 5..6)
                val crack = (px + py * 2) % 5 == 0 || (py == 5 && px in 2..5)
                when {
                    eye -> 0xFFFFEA00.toInt()
                    crack -> 0xFFFF5E00.toInt()
                    else -> shade(0xFF3A1A14.toInt(), noise)
                }
            }
            37 -> {
                // Crysthorn - faceted prism-cyan armor & amethyst crystal facets
                val eye = py == 3 && (px == 2 || px == 5)
                val facet = (px + py) % 3 == 0
                when {
                    eye -> 0xFFFFFFFF.toInt()
                    facet -> 0xFFC084FC.toInt()
                    else -> shade(0xFF06B6D4.toInt(), noise)
                }
            }
            38 -> {
                // Florabeast - bioluminescent emerald bark with neon blossom eyes & petals
                val eye = py == 3 && (px == 2 || px == 5)
                val petal = py <= 1 && px in 2..5
                val spore = py == 6 && px in 2..5
                when {
                    eye -> 0xFFFDE047.toInt()
                    petal -> 0xFFF472B6.toInt()
                    spore -> 0xFF34D399.toInt()
                    else -> shade(0xFF15803D.toInt(), noise)
                }
            }
            39 -> {
                // Void Titan (Final Boss) - colossal obsidian crown armor, tri-optic cyan-violet gaze & core
                val triEye = (py == 3 && (px in 1..2 || px in 5..6)) || (py == 2 && px in 3..4)
                val jaw = py == 6 && px in 2..5 && px % 2 == 0
                val trim = (px == 0 || px == 7) && py <= 4
                when {
                    triEye -> 0xFF00F5D4.toInt()
                    trim -> 0xFF9D4EDD.toInt()
                    jaw -> 0xFFE0AAFF.toInt()
                    else -> shade(0xFF140D26.toInt(), noise)
                }
            }
            40 -> when { // 1. Alex Nova - Spiky brown hair, bright cyan explorer eyes, headset mic
                py <= 1 || (py == 2 && (px == 0 || px == 7)) -> shade(0xFF4A2C1D.toInt(), noise)
                py == 3 && (px == 1 || px == 2 || px == 5 || px == 6) -> if (px == 2 || px == 5) 0xFF06B6D4.toInt() else 0xFFFFFFFF.toInt()
                py == 4 && px in 3..4 -> 0xFFB88462.toInt()
                py == 6 && px in 2..5 -> 0xFF7C3AED.toInt()
                py == 5 && px == 0 -> 0xFFF59E0B.toInt()
                else -> shade(0xFFE2B592.toInt(), noise)
            }
            41 -> when { // 2. Luna Star - Violet twin bangs, starlight magenta eyes
                py <= 1 || (py <= 4 && (px == 0 || px == 7)) -> shade(0xFF6D28D9.toInt(), noise)
                py == 1 && px in 3..4 -> 0xFFFDE047.toInt()
                py == 3 && (px == 1 || px == 2 || px == 5 || px == 6) -> if (px == 2 || px == 5) 0xFFEC4899.toInt() else 0xFFFFFFFF.toInt()
                py == 6 && px in 3..4 -> 0xFFBE185D.toInt()
                else -> shade(0xFFEBC3A2.toInt(), noise)
            }
            42 -> when { // 3. Orion - Astronaut pressurized helmet + reflective amber-cyan visor
                py == 0 || py == 7 || px == 0 || px == 7 -> shade(0xFFE2E8F0.toInt(), noise)
                py in 2..4 && px in 1..6 -> if (py == 2 && px in 2..3) 0xFFE0F2FE.toInt() else shade(0xFFF59E0B.toInt(), noise)
                py in 5..6 && px in 2..5 -> shade(0xFF334155.toInt(), noise)
                else -> shade(0xFFCBD5E1.toInt(), noise)
            }
            43 -> when { // 4. Blaze - Spiked scarlet war-paint & fierce ember eyes
                py <= 1 -> shade(0xFF7F1D1D.toInt(), noise)
                py == 3 && (px == 1 || px == 2 || px == 5 || px == 6) -> 0xFFFEF08A.toInt()
                py == 4 && (px == 1 || px == 6) -> 0xFFDC2626.toInt()
                py == 6 && px in 2..5 -> 0xFFF97316.toInt()
                else -> shade(0xFFC68B64.toInt(), noise)
            }
            44 -> when { // 5. Byte - Robot brushed steel plate & glowing cyan LED visor strip
                py == 0 || py == 7 || px == 0 || px == 7 -> shade(0xFF334155.toInt(), noise)
                py == 3 && px in 1..6 -> if (px == 2 || px == 5) 0xFF00F5D4.toInt() else 0xFF0EA5E9.toInt()
                py == 5 && px in 2..5 -> if ((px + py) % 2 == 0) 0xFF00F5D4.toInt() else 0xFF1E293B.toInt()
                else -> shade(0xFF94A3B8.toInt(), noise)
            }
            45 -> when { // 6. Zorak - Green alien skin & large glossy black oval eyes
                py in 2..4 && (px in 1..2 || px in 5..6) -> if (py == 2 && (px == 1 || px == 5)) 0xFFD9F99D.toInt() else 0xFF09090B.toInt()
                py == 6 && px in 3..4 -> 0xFF14532D.toInt()
                py == 0 && (px == 2 || px == 5) -> 0xFFA3E635.toInt()
                else -> shade(0xFF4ADE80.toInt(), noise)
            }
            46 -> when { // 7. Dr. Atom - Silver hair, oversized cyan scientist goggles, mustache
                py <= 1 -> shade(0xFFE2E8F0.toInt(), noise)
                py in 2..3 && (px in 1..2 || px in 5..6) -> 0xFF38BDF8.toInt()
                py in 2..3 && px in 3..4 -> 0xFF92400E.toInt()
                py == 5 && px in 2..5 -> 0xFFCBD5E1.toInt()
                else -> shade(0xFFE5B897.toInt(), noise)
            }
            47 -> when { // 8. Nova - Amber welding helmet hairline, cyan HUD monovisor, grease mark
                py <= 1 -> shade(0xFFD97706.toInt(), noise)
                py == 3 && px in 4..6 -> 0xFF22D3EE.toInt()
                py == 3 && px in 1..2 -> if (px == 2) 0xFF0284C7.toInt() else 0xFFFFFFFF.toInt()
                py == 5 && px == 1 -> 0xFF475569.toInt()
                py == 6 && px in 2..5 -> 0xFF78350F.toInt()
                else -> shade(0xFFD9A37C.toInt(), noise)
            }
            48 -> when { // 9. Rex - Tactical olive helmet & focused green combat visor
                py <= 2 -> shade(0xFF365314.toInt(), noise)
                py == 3 && px in 1..6 -> if (px in 2..5) 0xFF84CC16.toInt() else 0xFF1E293B.toInt()
                py == 6 && px in 2..5 -> 0xFF475569.toInt()
                else -> shade(0xFFD49D76.toInt(), noise)
            }
            49 -> when { // 10. Shadow - Full midnight ninja hood with exposed intense crimson-white eyes
                py == 3 && px in 1..6 -> when (px) {
                    1, 6 -> 0xFFFFFFFF.toInt()
                    2, 5 -> 0xFFEF4444.toInt()
                    else -> 0xFFD5A98A.toInt()
                }
                py >= 5 -> shade(0xFF991B1B.toInt(), noise)
                else -> shade(0xFF0F172A.toInt(), noise)
            }
            50 -> when { // 11. Frost - Glacial ice face with glowing aurora-cyan eyes
                py <= 1 -> 0xFFE0F2FE.toInt()
                py == 3 && (px in 1..2 || px in 5..6) -> 0xFF67E8F9.toInt()
                py == 6 && px in 2..5 -> 0xFF0369A1.toInt()
                else -> shade(0xFFBAE6FD.toInt(), noise)
            }
            51 -> when { // 12. Inferno - Molten obsidian mask with blazing solar-gold eyes & magma cracks
                py == 3 && (px in 1..2 || px in 5..6) -> 0xFFFACC15.toInt()
                (px + py) % 5 == 0 -> 0xFFF97316.toInt()
                py == 6 && px in 2..5 -> 0xFFEF4444.toInt()
                else -> shade(0xFF292524.toInt(), noise)
            }
            52 -> when { // 13. Skyler - Leather aviator cap & sky-blue reflection flight goggles
                py <= 1 -> shade(0xFF78350F.toInt(), noise)
                py in 2..3 && (px in 1..2 || px in 5..6) -> if (py == 2) 0xFFBAE6FD.toInt() else 0xFF0284C7.toInt()
                py == 2 && px in 3..4 -> 0xFF451A03.toInt()
                py == 6 && px in 2..5 -> 0xFF9A3412.toInt()
                else -> shade(0xFFE6BC98.toInt(), noise)
            }
            53 -> when { // 14. Terra - Leafy emerald brow & bright forest-emerald eyes
                py <= 1 -> shade(0xFF15803D.toInt(), noise)
                py == 2 && (px == 0 || px == 7) -> 0xFF4ADE80.toInt()
                py == 3 && (px == 1 || px == 2 || px == 5 || px == 6) -> if (px == 2 || px == 5) 0xFF16A34A.toInt() else 0xFFFFFFFF.toInt()
                py == 6 && px in 3..4 -> 0xFF78350F.toInt()
                else -> shade(0xFFD9B28C.toInt(), noise)
            }
            54 -> when { // 15. Eclipse - Luminous astral hood & glowing magenta-violet arcane eyes
                py <= 1 || px == 0 || px == 7 -> shade(0xFF4C1D95.toInt(), noise)
                py == 3 && (px in 1..2 || px in 5..6) -> 0xFFE879F9.toInt()
                py == 5 && px in 3..4 -> 0xFFC084FC.toInt()
                else -> shade(0xFF1E1B4B.toInt(), noise)
            }
            55 -> when { // 16. Titan - Heavy riveted iron helmet & glowing orange battle-slit eyes
                py <= 2 -> shade(0xFF475569.toInt(), noise)
                py == 3 && px in 1..6 -> if (px == 2 || px == 5) 0xFFFB923C.toInt() else 0xFF0F172A.toInt()
                py >= 5 && px in 2..5 -> shade(0xFF334155.toInt(), noise)
                else -> shade(0xFF94A3B8.toInt(), noise)
            }
            56 -> when { // 17. Pixel - Cute retro CRT screen face with glowing yellow pixel eyes & smile
                py == 0 || py == 7 || px == 0 || px == 7 -> shade(0xFF06B6D4.toInt(), noise)
                py in 2..3 && (px == 2 || px == 5) -> 0xFFFDE047.toInt()
                py == 5 && px in 2..5 -> 0xFF22D3EE.toInt()
                else -> shade(0xFF083344.toInt(), noise)
            }
            57 -> when { // 18. Cipher - Digital green hood & neon matrix code visor
                py <= 1 || px == 0 || px == 7 -> shade(0xFF064E3B.toInt(), noise)
                py in 3..4 && px in 1..6 -> if ((px + py) % 2 == 0) 0xFF4ADE80.toInt() else 0xFF15803D.toInt()
                else -> shade(0xFF022C22.toInt(), noise)
            }
            58 -> when { // 19. Phantom - Abyssal spectral veil with twin floating lavender eyes
                py == 3 && (px in 1..2 || px in 5..6) -> 0xFFE9D5FF.toInt()
                py == 1 && px in 3..4 -> 0xFFA855F7.toInt()
                else -> shade(0xFF09090B.toInt(), noise)
            }
            59 -> when { // 20. Zenith - Golden celestial visage with radiant cyan cosmic eyes & star crest
                py == 0 -> 0xFFFDE047.toInt()
                py == 1 -> 0xFFF59E0B.toInt()
                py == 3 && (px in 1..2 || px in 5..6) -> 0xFF00F5D4.toInt()
                py == 5 && px in 3..4 -> 0xFF38BDF8.toInt()
                else -> shade(0xFF312E81.toInt(), noise)
            }
            else -> shade(0xFF64748B.toInt(), noise)
        }
    }
}
