package com.mindbend.optical.game.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.exp
import kotlin.math.sin

/**
 * Real-time Audio Synthesizer generating harmonic tap-to-tone frequencies,
 * sub-bass tactile pulses, and stage-warp arpeggios.
 */
class ToneSynthesizer {

    private val sampleRate = 44100
    private var isMuted = false

    private val scaleFrequencies = floatArrayOf(
        261.63f, 293.66f, 329.63f, 392.00f, 440.00f,
        523.25f, 587.33f, 659.25f, 783.99f, 880.00f
    )

    fun toggleMute(): Boolean {
        isMuted = !isMuted
        return isMuted
    }

    fun isMuted(): Boolean = isMuted

    fun playTapTone(tapCount: Int, toneMultiplier: Float = 1.0f, isPerfect: Boolean = false) {
        if (isMuted) return

        CoroutineScope(Dispatchers.Default).launch {
            try {
                val freq = scaleFrequencies[tapCount % scaleFrequencies.size] * toneMultiplier
                val durationMs = if (isPerfect) 240 else 180
                val numSamples = durationMs * sampleRate / 1000
                val buffer = ShortArray(numSamples)

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val env = exp(-5.5 * t / (durationMs / 1000.0))
                    val subEnv = exp(-14.0 * t / (durationMs / 1000.0))
                    val fundamental = sin(2.0 * Math.PI * freq * t)
                    val harmonic = if (isPerfect) 0.45 * sin(3.0 * Math.PI * freq * t) else 0.25 * sin(4.0 * Math.PI * freq * t)
                    val sub = 0.35 * sin(2.0 * Math.PI * 82.0 * t) * subEnv
                    val sample = (((fundamental + harmonic) * env + sub) * Short.MAX_VALUE * 0.36).toInt()
                    buffer[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }

                playPcmBuffer(buffer, durationMs)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun playStageWarpTone() {
        if (isMuted) return
        CoroutineScope(Dispatchers.Default).launch {
            val chord = floatArrayOf(329.63f, 440.00f, 523.25f, 659.25f)
            for (freq in chord) {
                try {
                    val durationMs = 95
                    val numSamples = durationMs * sampleRate / 1000
                    val buffer = ShortArray(numSamples)
                    for (i in 0 until numSamples) {
                        val t = i.toDouble() / sampleRate
                        val env = exp(-4.0 * t / (durationMs / 1000.0))
                        val wave = sin(2.0 * Math.PI * freq * t) + 0.35 * sin(4.0 * Math.PI * freq * t)
                        buffer[i] = (wave * env * Short.MAX_VALUE * 0.28).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    }
                    playPcmBuffer(buffer, durationMs)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    fun playGameOverTone() {
        if (isMuted) return
        CoroutineScope(Dispatchers.Default).launch {
            val freqs = floatArrayOf(329.63f, 246.94f, 196.00f)
            for (freq in freqs) {
                try {
                    val durationMs = 110
                    val numSamples = durationMs * sampleRate / 1000
                    val buffer = ShortArray(numSamples)
                    for (i in 0 until numSamples) {
                        val t = i.toDouble() / sampleRate
                        val env = exp(-4.5 * t / (durationMs / 1000.0))
                        val wave = sin(2.0 * Math.PI * freq * t)
                        buffer[i] = (wave * env * Short.MAX_VALUE * 0.32).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    }
                    playPcmBuffer(buffer, durationMs)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    private fun playPcmBuffer(buffer: ShortArray, durationMs: Int) {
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
            .setBufferSizeInBytes(buffer.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(buffer, 0, buffer.size)
        track.play()
        Thread.sleep(durationMs.toLong() + 20)
        track.stop()
        track.release()
    }
}
