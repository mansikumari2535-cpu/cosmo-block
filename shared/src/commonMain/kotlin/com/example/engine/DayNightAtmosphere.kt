package com.example.engine

import com.example.data.PlanetDef
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

enum class DayPhase(val label: String, val isNight: Boolean) {
    DAWN("Dawn", false),
    DAY("Day", false),
    DUSK("Dusk", false),
    NIGHT("Night", true)
}

data class AtmosphereState(
    val phase: DayPhase,
    val dayTimeNormalized: Float,
    val skyTopR: Float,
    val skyTopG: Float,
    val skyTopB: Float,
    val skyHorizonR: Float,
    val skyHorizonG: Float,
    val skyHorizonB: Float,
    val fogR: Float,
    val fogG: Float,
    val fogB: Float,
    val ambientR: Float,
    val ambientG: Float,
    val ambientB: Float,
    val glowR: Float,
    val glowG: Float,
    val glowB: Float,
    val glowStrength: Float,
    val sunColorR: Float,
    val sunColorG: Float,
    val sunColorB: Float,
    val starAlpha: Float,
    val sunDirX: Float,
    val sunDirY: Float,
    val sunDirZ: Float,
    val lightDirX: Float,
    val lightDirY: Float,
    val lightDirZ: Float
)

object DayNightAtmosphere {
    fun computePhase(dayTimeNormalized: Float): DayPhase {
        val t = ((dayTimeNormalized % 1f) + 1f) % 1f
        return when {
            t >= 0.93f || t < 0.10f -> DayPhase.DAWN
            t < 0.42f -> DayPhase.DAY
            t < 0.57f -> DayPhase.DUSK
            else -> DayPhase.NIGHT
        }
    }

    fun compute(planet: PlanetDef, dayTimeNormalized: Float): AtmosphereState {
        val t = ((dayTimeNormalized % 1f) + 1f) % 1f
        val baseTopR = red(planet.skyTopColor)
        val baseTopG = green(planet.skyTopColor)
        val baseTopB = blue(planet.skyTopColor)
        val baseHorR = red(planet.skyHorizonColor)
        val baseHorG = green(planet.skyHorizonColor)
        val baseHorB = blue(planet.skyHorizonColor)
        val baseFogR = red(planet.fogColor)
        val baseFogG = green(planet.fogColor)
        val baseFogB = blue(planet.fogColor)

        if (!planet.hasDayNight) {
            val stars = when (planet.id) {
                "nether", "sun" -> 0.22f
                "uranus", "neptune" -> 0.58f
                else -> 0.96f
            }
            val glowStr = when (planet.id) {
                "sun" -> 0.78f
                "nether" -> 0.48f
                "uranus" -> 0.40f
                "neptune" -> 0.34f
                "end" -> 0.36f
                else -> 0.24f
            }
            val (ambR, ambG, ambB) = when (planet.id) {
                "sun" -> Triple(1.06f, 0.96f, 0.80f)
                "nether" -> Triple(1.02f, 0.86f, 0.82f)
                "end" -> Triple(0.92f, 0.86f, 1.04f)
                "uranus" -> Triple(0.84f, 1.00f, 1.04f)
                "neptune" -> Triple(0.76f, 0.88f, 1.08f)
                else -> Triple(0.96f, 0.98f, 1.04f)
            }
            val (sR, sG, sB) = when (planet.id) {
                "sun" -> Triple(1.0f, 0.95f, 0.62f)
                "end" -> Triple(0.82f, 0.38f, 1.0f)
                "nether" -> Triple(1.0f, 0.42f, 0.14f)
                "uranus" -> Triple(0.74f, 0.96f, 1.0f)
                "neptune" -> Triple(0.80f, 0.90f, 1.0f)
                else -> Triple(0.98f, 0.95f, 0.80f)
            }
            return AtmosphereState(
                phase = DayPhase.DAY,
                dayTimeNormalized = 0.25f,
                skyTopR = baseTopR,
                skyTopG = baseTopG,
                skyTopB = baseTopB,
                skyHorizonR = baseHorR,
                skyHorizonG = baseHorG,
                skyHorizonB = baseHorB,
                fogR = baseFogR,
                fogG = baseFogG,
                fogB = baseFogB,
                ambientR = ambR,
                ambientG = ambG,
                ambientB = ambB,
                glowR = baseHorR,
                glowG = baseHorG,
                glowB = baseHorB,
                glowStrength = glowStr,
                sunColorR = sR,
                sunColorG = sG,
                sunColorB = sB,
                starAlpha = stars,
                sunDirX = 0.45f,
                sunDirY = 0.78f,
                sunDirZ = -0.42f,
                lightDirX = 0.50f,
                lightDirY = 0.82f,
                lightDirZ = 0.28f
            )
        }

        val angle = t * 2f * PI.toFloat()
        val sunCos = cos(angle)
        val sunSin = sin(angle)
        val sunLen = sqrt(sunCos * sunCos + sunSin * sunSin + 0.32f * 0.32f).coerceAtLeast(0.001f)
        val sunDirX = sunCos / sunLen
        val sunDirY = sunSin / sunLen
        val sunDirZ = -0.32f / sunLen

        val dayW = smoothstep(-0.14f, 0.34f, sunSin)
        val nightW = 1f - dayW
        val twiRaw = (1f - (abs(sunSin) / 0.38f)).coerceIn(0f, 1f)
        val twiW = twiRaw * twiRaw * (3f - 2f * twiRaw)

        val isWarmWorld = planet.id in setOf("mars", "mercury", "venus", "jupiter", "saturn")
        val isEarth = planet.id == "earth"

        val nightTopR = if (isEarth) 0.025f else 0.05f
        val nightTopG = if (isEarth) 0.045f else 0.03f
        val nightTopB = if (isEarth) 0.115f else 0.06f

        val nightHorR = if (isEarth) 0.07f else 0.14f
        val nightHorG = if (isEarth) 0.11f else 0.07f
        val nightHorB = if (isEarth) 0.23f else 0.09f

        val nightFogR = if (isEarth) 0.055f else 0.11f
        val nightFogG = if (isEarth) 0.09f else 0.06f
        val nightFogB = if (isEarth) 0.19f else 0.08f

        val nightAmbR = if (isEarth) 0.27f else 0.32f
        val nightAmbG = if (isEarth) 0.34f else 0.26f
        val nightAmbB = if (isEarth) 0.54f else 0.30f

        val isDawn = t < 0.25f || t > 0.75f
        val twiTopR = if (isWarmWorld) 0.16f else 0.18f
        val twiTopG = if (isWarmWorld) 0.08f else 0.15f
        val twiTopB = if (isWarmWorld) 0.09f else 0.36f

        val twiHorR = if (isWarmWorld) 0.86f else if (isDawn) 0.98f else 0.96f
        val twiHorG = if (isWarmWorld) 0.42f else if (isDawn) 0.56f else 0.42f
        val twiHorB = if (isWarmWorld) 0.18f else if (isDawn) 0.38f else 0.24f

        val twiFogR = if (isWarmWorld) 0.68f else 0.86f
        val twiFogG = if (isWarmWorld) 0.34f else 0.48f
        val twiFogB = if (isWarmWorld) 0.18f else 0.36f

        val twiAmbR = if (isWarmWorld) 0.90f else 0.94f
        val twiAmbG = if (isWarmWorld) 0.64f else 0.72f
        val twiAmbB = if (isWarmWorld) 0.46f else 0.58f

        val dayAmbR = 1.0f
        val dayAmbG = when (planet.id) {
            "venus", "saturn" -> 0.96f
            "mars", "jupiter" -> 0.90f
            else -> 0.99f
        }
        val dayAmbB = when (planet.id) {
            "mars", "jupiter", "venus" -> 0.78f
            "saturn" -> 0.84f
            else -> 0.96f
        }

        val dnTopR = lerp(nightTopR, baseTopR, dayW)
        val dnTopG = lerp(nightTopG, baseTopG, dayW)
        val dnTopB = lerp(nightTopB, baseTopB, dayW)

        val dnHorR = lerp(nightHorR, baseHorR, dayW)
        val dnHorG = lerp(nightHorG, baseHorG, dayW)
        val dnHorB = lerp(nightHorB, baseHorB, dayW)

        val dnFogR = lerp(nightFogR, baseFogR, dayW)
        val dnFogG = lerp(nightFogG, baseFogG, dayW)
        val dnFogB = lerp(nightFogB, baseFogB, dayW)

        val dnAmbR = lerp(nightAmbR, dayAmbR, dayW)
        val dnAmbG = lerp(nightAmbG, dayAmbG, dayW)
        val dnAmbB = lerp(nightAmbB, dayAmbB, dayW)

        val skyTopR = lerp(dnTopR, twiTopR, twiW * 0.85f)
        val skyTopG = lerp(dnTopG, twiTopG, twiW * 0.85f)
        val skyTopB = lerp(dnTopB, twiTopB, twiW * 0.85f)

        val skyHorR = lerp(dnHorR, twiHorR, twiW * 0.90f)
        val skyHorG = lerp(dnHorG, twiHorG, twiW * 0.90f)
        val skyHorB = lerp(dnHorB, twiHorB, twiW * 0.90f)

        val fogR = lerp(dnFogR, twiFogR, twiW * 0.82f)
        val fogG = lerp(dnFogG, twiFogG, twiW * 0.82f)
        val fogB = lerp(dnFogB, twiFogB, twiW * 0.82f)

        val ambR = lerp(dnAmbR, twiAmbR, twiW * 0.72f)
        val ambG = lerp(dnAmbG, twiAmbG, twiW * 0.72f)
        val ambB = lerp(dnAmbB, twiAmbB, twiW * 0.72f)

        val starAlpha = if (planet.id == "mercury") {
            0.85f
        } else {
            (1f - smoothstep(-0.18f, 0.24f, sunSin)).coerceIn(0f, 1f)
        }

        val rawLx = if (sunSin >= -0.05f) sunCos else -sunCos
        val rawLy = if (sunSin >= -0.05f) sunSin.coerceAtLeast(0.16f) else (-sunSin).coerceAtLeast(0.22f)
        val rawLz = -0.30f
        val lLen = sqrt(rawLx * rawLx + rawLy * rawLy + rawLz * rawLz).coerceAtLeast(0.001f)

        val sunColorR = 1.0f
        val sunColorG = lerp(0.94f, 0.56f, twiW)
        val sunColorB = lerp(0.68f, 0.22f, twiW)

        return AtmosphereState(
            phase = computePhase(t),
            dayTimeNormalized = t,
            skyTopR = skyTopR,
            skyTopG = skyTopG,
            skyTopB = skyTopB,
            skyHorizonR = skyHorR,
            skyHorizonG = skyHorG,
            skyHorizonB = skyHorB,
            fogR = fogR,
            fogG = fogG,
            fogB = fogB,
            ambientR = ambR,
            ambientG = ambG,
            ambientB = ambB,
            glowR = twiHorR,
            glowG = lerp(0.82f, twiHorG, twiW),
            glowB = lerp(0.55f, twiHorB, twiW),
            glowStrength = (0.18f + twiW * 0.55f) * (1f - nightW * 0.85f),
            sunColorR = sunColorR,
            sunColorG = sunColorG,
            sunColorB = sunColorB,
            starAlpha = starAlpha,
            sunDirX = sunDirX,
            sunDirY = sunDirY,
            sunDirZ = sunDirZ,
            lightDirX = rawLx / lLen,
            lightDirY = rawLy / lLen,
            lightDirZ = rawLz / lLen
        )
    }

    private fun red(argb: Int): Float = ((argb ushr 16) and 0xFF) / 255f
    private fun green(argb: Int): Float = ((argb ushr 8) and 0xFF) / 255f
    private fun blue(argb: Int): Float = (argb and 0xFF) / 255f

    private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t.coerceIn(0f, 1f)

    private fun smoothstep(edge0: Float, edge1: Float, x: Float): Float {
        val u = ((x - edge0) / (edge1 - edge0)).coerceIn(0f, 1f)
        return u * u * (3f - 2f * u)
    }
}
