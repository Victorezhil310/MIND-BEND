package com.mindbend.optical.game.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.Collections
import java.util.concurrent.Executors
import kotlin.math.exp
import kotlin.math.sin

/**
 * Low-latency Audio Synthesizer using a single bounded audio executor
 * and clean track tracking so rapid taps never leak threads or lag frames.
 */
class ToneSynthesizer {

    private val sampleRate = 44100
    @Volatile
    private var isMuted = false
    private val audioExecutor = Executors.newSingleThreadExecutor()
    private val activeTracks = Collections.synchronizedList(mutableListOf<AudioTrack>())

    private val scaleFrequencies = floatArrayOf(
        261.63f, 293.66f, 329.63f, 392.00f, 440.00f,
        523.25f, 587.33f, 659.25f, 783.99f, 880.00f
    )

    private val audioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    private val audioFormat = AudioFormat.Builder()
        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
        .setSampleRate(sampleRate)
        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
        .build()

    fun setMuted(muted: Boolean) {
        isMuted = muted
    }

    fun toggleMute(): Boolean {
        isMuted = !isMuted
        return isMuted
    }

    fun isMuted(): Boolean = isMuted

    fun playTapTone(tapCount: Int, toneMultiplier: Float = 1.0f, isPerfect: Boolean = false) {
        if (isMuted || audioExecutor.isShutdown) return

        audioExecutor.execute {
            try {
                val freq = scaleFrequencies[tapCount % scaleFrequencies.size] * toneMultiplier
                val durationMs = if (isPerfect) 210 else 160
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

                playPcmNonBlocking(buffer, numSamples)
            } catch (_: Throwable) {
            }
        }
    }

    fun playStageWarpTone() {
        if (isMuted || audioExecutor.isShutdown) return
        audioExecutor.execute {
            val chord = floatArrayOf(329.63f, 440.00f, 523.25f, 659.25f)
            val stepMs = 75
            val stepSamples = stepMs * sampleRate / 1000
            val totalSamples = stepSamples * chord.size
            val buffer = ShortArray(totalSamples)

            for ((idx, freq) in chord.withIndex()) {
                val offset = idx * stepSamples
                for (i in 0 until stepSamples) {
                    val t = i.toDouble() / sampleRate
                    val env = exp(-3.8 * t / (stepMs / 1000.0))
                    val wave = sin(2.0 * Math.PI * freq * t) + 0.35 * sin(4.0 * Math.PI * freq * t)
                    buffer[offset + i] = (wave * env * Short.MAX_VALUE * 0.28).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
            }
            playPcmNonBlocking(buffer, totalSamples)
        }
    }

    fun playGameOverTone() {
        if (isMuted || audioExecutor.isShutdown) return
        audioExecutor.execute {
            val freqs = floatArrayOf(329.63f, 246.94f, 196.00f)
            val stepMs = 95
            val stepSamples = stepMs * sampleRate / 1000
            val totalSamples = stepSamples * freqs.size
            val buffer = ShortArray(totalSamples)

            for ((idx, freq) in freqs.withIndex()) {
                val offset = idx * stepSamples
                for (i in 0 until stepSamples) {
                    val t = i.toDouble() / sampleRate
                    val env = exp(-4.2 * t / (stepMs / 1000.0))
                    val wave = sin(2.0 * Math.PI * freq * t)
                    buffer[offset + i] = (wave * env * Short.MAX_VALUE * 0.30).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
            }
            playPcmNonBlocking(buffer, totalSamples)
        }
    }

    private fun playPcmNonBlocking(buffer: ShortArray, numSamples: Int) {
        try {
            // Cap concurrent static AudioTracks to 3 to prevent AudioFlinger exhaustion
            synchronized(activeTracks) {
                while (activeTracks.size >= 3) {
                    val oldest = activeTracks.removeAt(0)
                    runCatching {
                        oldest.stop()
                        oldest.release()
                    }
                }
            }

            val track = AudioTrack.Builder()
                .setAudioAttributes(audioAttributes)
                .setAudioFormat(audioFormat)
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.notificationMarkerPosition = numSamples
            track.setPlaybackPositionUpdateListener(object : AudioTrack.OnPlaybackPositionUpdateListener {
                override fun onMarkerReached(t: AudioTrack) {
                    activeTracks.remove(t)
                    runCatching {
                        t.stop()
                        t.release()
                    }
                }

                override fun onPeriodicNotification(t: AudioTrack) {}
            })

            activeTracks.add(track)
            track.write(buffer, 0, buffer.size)
            track.play()
        } catch (_: Throwable) {
        }
    }

    fun release() {
        synchronized(activeTracks) {
            activeTracks.forEach { track ->
                runCatching {
                    track.stop()
                    track.release()
                }
            }
            activeTracks.clear()
        }
        audioExecutor.shutdownNow()
    }
}
