package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class CosmoAudioEngine : CosmoAudioSink {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null
    private var sfxEnabled = true
    private var musicEnabled = true
    @Volatile private var musicVolume = 0.70f
    @Volatile private var sfxVolume = 0.85f
    private var bossMode = false
    private var planetPitchFactor = 1.0f

    override fun setSettings(music: Boolean, sfx: Boolean) {
        musicEnabled = music
        sfxEnabled = sfx
        if (!music || musicVolume <= 0.01f) {
            stopAmbientMusic()
        } else if (musicJob == null || musicJob?.isActive != true) {
            startAmbientMusic()
        }
    }

    fun setVolumes(musicVol: Float, sfxVol: Float, musicOn: Boolean, sfxOn: Boolean) {
        musicVolume = musicVol.coerceIn(0f, 1f)
        sfxVolume = sfxVol.coerceIn(0f, 1f)
        setSettings(musicOn && musicVolume > 0.01f, sfxOn && sfxVolume > 0.01f)
    }

    override fun setEnvironment(planetOrder: Int, isBossActive: Boolean) {
        bossMode = isBossActive
        planetPitchFactor = 0.85f + (planetOrder % 5) * 0.08f
    }

    override fun startAmbientMusic() {
        if (!musicEnabled) return
        if (musicJob?.isActive == true) return
        musicJob = scope.launch {
            val sampleRate = 22050
            val chunkSamples = sampleRate / 2 // 0.5s chunks
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(maxOf(minBuf, chunkSamples * 2))
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            try {
                track.play()
                val buf = ShortArray(chunkSamples)
                var phase1 = 0.0
                var phase2 = 0.0
                var pulsePhase = 0.0
                var step = 0
                val pentatonic = doubleArrayOf(110.0, 130.81, 146.83, 164.81, 196.0, 220.0)
                val bossScale = doubleArrayOf(98.0, 103.83, 130.81, 146.83, 155.56)

                while (isActive && musicEnabled) {
                    val scale = if (bossMode) bossScale else pentatonic
                    val baseFreq = scale[step % scale.size] * planetPitchFactor
                    val subFreq = baseFreq * 0.5
                    val tempoHz = if (bossMode) 3.2 else 0.7
                    val baseAmp = if (bossMode) 1900.0 else 1200.0
                    val amp = baseAmp * musicVolume.toDouble().coerceIn(0.0, 1.0)

                    for (i in 0 until chunkSamples) {
                        phase1 += 2.0 * PI * baseFreq / sampleRate
                        phase2 += 2.0 * PI * subFreq / sampleRate
                        pulsePhase += 2.0 * PI * tempoHz / sampleRate
                        val env = 0.55 + 0.45 * sin(pulsePhase)
                        val wave = (sin(phase1) * 0.55 + sin(phase2) * 0.45) * env
                        buf[i] = (wave * amp).toInt().coerceIn(-32767, 32767).toShort()
                    }
                    track.write(buf, 0, chunkSamples)
                    step++
                }
            } catch (_: Throwable) {
                // Ignore audio hardware issues on headless/virtual devices
            } finally {
                runCatching {
                    track.stop()
                    track.release()
                }
            }
        }
    }

    override fun stopAmbientMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    override fun playMineHit() = playTone(freqStart = 240f, freqEnd = 160f, durationMs = 55, volume = 0.25f)
    override fun playBlockBreak() = playTone(freqStart = 320f, freqEnd = 90f, durationMs = 110, volume = 0.35f, noiseMix = 0.35f)
    override fun playBlockPlace() = playTone(freqStart = 180f, freqEnd = 280f, durationMs = 75, volume = 0.3f)
    override fun playAttack() = playTone(freqStart = 580f, freqEnd = 210f, durationMs = 120, volume = 0.35f)
    override fun playCraft() = playChord(floatArrayOf(523.25f, 659.25f, 783.99f), durationMs = 220, volume = 0.32f)
    override fun playDamage() = playTone(freqStart = 140f, freqEnd = 65f, durationMs = 160, volume = 0.4f, noiseMix = 0.4f)
    override fun playBossRoar() = playTone(freqStart = 130f, freqEnd = 52f, durationMs = 380, volume = 0.45f, noiseMix = 0.3f)
    override fun playRocketLaunch() = playTone(freqStart = 95f, freqEnd = 420f, durationMs = 450, volume = 0.4f, noiseMix = 0.5f)
    override fun playLevelUp() = playChord(floatArrayOf(440f, 554.37f, 659.25f, 880f), durationMs = 320, volume = 0.35f)
    override fun playBlaster() = playTone(freqStart = 960f, freqEnd = 220f, durationMs = 110, volume = 0.34f, noiseMix = 0.08f)
    override fun playReload() = playChord(floatArrayOf(330f, 495f, 660f), durationMs = 150, volume = 0.26f)
    override fun playThrow() = playTone(freqStart = 280f, freqEnd = 520f, durationMs = 95, volume = 0.28f, noiseMix = 0.12f)
    override fun playBottleBreak() = playTone(freqStart = 1280f, freqEnd = 420f, durationMs = 160, volume = 0.36f, noiseMix = 0.65f)
    override fun playCartoonBonk() = playTone(freqStart = 420f, freqEnd = 150f, durationMs = 140, volume = 0.38f)

    private fun playTone(
        freqStart: Float,
        freqEnd: Float,
        durationMs: Int,
        volume: Float,
        noiseMix: Float = 0f
    ) {
        if (!sfxEnabled) return
        scope.launch {
            val sampleRate = 22050
            val count = (sampleRate * durationMs) / 1000
            if (count <= 0) return@launch
            val buf = ShortArray(count)
            var phase = 0.0
            var seed = System.nanoTime().toInt()
            val volScale = volume * sfxVolume.coerceIn(0f, 1f)
            for (i in 0 until count) {
                val t = i.toFloat() / count
                val freq = freqStart + (freqEnd - freqStart) * t
                phase += 2.0 * PI * freq / sampleRate
                val env = exp(-3.5 * t)
                seed = seed * 1664525 + 1013904223
                val noise = ((seed shr 16) and 0xFFFF) / 32768.0 - 1.0
                val signal = sin(phase) * (1.0 - noiseMix) + noise * noiseMix
                buf[i] = (signal * env * volScale * 32000.0).toInt().coerceIn(-32767, 32767).toShort()
            }
            playBuffer(sampleRate, buf, durationMs)
        }
    }

    private fun playChord(freqs: FloatArray, durationMs: Int, volume: Float) {
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        scope.launch {
            val sampleRate = 22050
            val count = (sampleRate * durationMs) / 1000
            val buf = ShortArray(count)
            val volScale = volume * sfxVolume.coerceIn(0f, 1f)
            for (i in 0 until count) {
                val t = i.toFloat() / count
                val env = exp(-2.5 * t)
                var sum = 0.0
                for (f in freqs) {
                    sum += sin(2.0 * PI * f * i / sampleRate)
                }
                val avg = sum / freqs.size
                buf[i] = (avg * env * volScale * 32000.0).toInt().coerceIn(-32767, 32767).toShort()
            }
            playBuffer(sampleRate, buf, durationMs)
        }
    }

    private suspend fun playBuffer(sampleRate: Int, buf: ShortArray, durationMs: Int) {
        val track = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(buf.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
        }.getOrNull() ?: return

        try {
            track.write(buf, 0, buf.size)
            track.play()
            delay(durationMs.toLong() + 40L)
        } catch (_: Throwable) {
        } finally {
            runCatching {
                track.stop()
                track.release()
            }
        }
    }
}
