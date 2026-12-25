package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight procedural sound synthesizer so the game has 100% original,
 * copyright-free tactile sound effects without shipping external audio files.
 */
class SoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050
    @Volatile var enabled: Boolean = true
    @Volatile private var lastScrubTimeMs: Long = 0L

    fun playScrub() {
        if (!enabled) return
        val now = System.currentTimeMillis()
        if (now - lastScrubTimeMs < 95L) return
        lastScrubTimeMs = now
        playNoiseBurst(durationMs = 55, amplitude = 0.08f, lowPassFactor = 0.35f)
    }

    fun playBubble() {
        if (!enabled) return
        val now = System.currentTimeMillis()
        if (now - lastScrubTimeMs < 110L) return
        lastScrubTimeMs = now
        val startFreq = 460f + Random.nextFloat() * 260f
        playSweep(startFreq = startFreq, endFreq = startFreq * 1.9f, durationMs = 65, amplitude = 0.14f)
    }

    fun playSpray() {
        if (!enabled) return
        val now = System.currentTimeMillis()
        if (now - lastScrubTimeMs < 90L) return
        lastScrubTimeMs = now
        playNoiseBurst(durationMs = 70, amplitude = 0.06f, lowPassFactor = 0.72f)
    }

    fun playPump() {
        if (!enabled) return
        playSweep(startFreq = 180f, endFreq = 340f, durationMs = 110, amplitude = 0.18f)
    }

    fun playWrench() {
        if (!enabled) return
        playSweep(startFreq = 680f, endFreq = 420f, durationMs = 70, amplitude = 0.14f)
    }

    fun playSparkle() {
        if (!enabled) return
        scope.launch {
            playToneSync(880f, 80, 0.16f)
            playToneSync(1174f, 80, 0.16f)
            playToneSync(1568f, 150, 0.18f)
        }
    }

    fun playStepComplete() {
        if (!enabled) return
        scope.launch {
            playToneSync(523.25f, 90, 0.18f)
            playToneSync(659.25f, 90, 0.18f)
            playToneSync(783.99f, 170, 0.22f)
        }
    }

    fun playLevelComplete() {
        if (!enabled) return
        scope.launch {
            playToneSync(523.25f, 110, 0.2f)
            playToneSync(659.25f, 110, 0.2f)
            playToneSync(783.99f, 110, 0.2f)
            playToneSync(1046.5f, 300, 0.24f)
        }
    }

    fun playCoin() {
        if (!enabled) return
        scope.launch {
            playToneSync(987.77f, 65, 0.16f)
            playToneSync(1318.51f, 140, 0.18f)
        }
    }

    private fun playSweep(startFreq: Float, endFreq: Float, durationMs: Int, amplitude: Float) {
        scope.launch {
            val count = (sampleRate * durationMs) / 1000
            val pcm = ShortArray(count)
            var phase = 0.0
            for (i in 0 until count) {
                val t = i.toFloat() / count
                val freq = startFreq + (endFreq - startFreq) * t
                val env = (1f - t) * exp(-2.2f * t)
                phase += 2.0 * PI * freq / sampleRate
                pcm[i] = (sin(phase) * env * amplitude * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            writePcm(pcm)
        }
    }

    private fun playNoiseBurst(durationMs: Int, amplitude: Float, lowPassFactor: Float) {
        scope.launch {
            val count = (sampleRate * durationMs) / 1000
            val pcm = ShortArray(count)
            var prev = 0f
            for (i in 0 until count) {
                val t = i.toFloat() / count
                val env = sin(PI * t).toFloat()
                val raw = Random.nextFloat() * 2f - 1f
                prev += lowPassFactor * (raw - prev)
                pcm[i] = (prev * env * amplitude * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            writePcm(pcm)
        }
    }

    private fun playToneSync(freq: Float, durationMs: Int, amplitude: Float) {
        val count = (sampleRate * durationMs) / 1000
        val pcm = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val env = sin(PI * t.coerceAtMost(0.15f) / 0.15f).toFloat() * (1f - t * 0.7f)
            val s = sin(2.0 * PI * freq * i / sampleRate)
            pcm[i] = (s * env * amplitude * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writePcm(pcm)
    }

    private fun writePcm(pcm: ShortArray) {
        runCatching {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            ).coerceAtLeast(pcm.size * 2)
            val track = AudioTrack.Builder()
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
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            val sleepMs = (pcm.size * 1000L) / sampleRate + 40L
            Thread.sleep(sleepMs)
            track.stop()
            track.release()
        }
    }
}
