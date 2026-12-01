package com.boost.classic.ui.components

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Lightweight synthesized sound-effect engine using AudioTrack (no external audio assets required).
 */
object SoundEffects {
    private const val SAMPLE_RATE = 22050
    private val executor = Executors.newSingleThreadExecutor()

    fun playCardSelect(context: Context) {
        if (!SettingsPrefs.isSoundEnabled(context)) return
        playTones(listOf(Tone(freq = 560.0, durationMs = 45, volume = 0.25)))
    }

    fun playPassCard(context: Context) {
        if (!SettingsPrefs.isSoundEnabled(context)) return
        playTones(
            listOf(
                Tone(freq = 440.0, durationMs = 55, volume = 0.24),
                Tone(freq = 660.0, durationMs = 75, volume = 0.28)
            )
        )
    }

    fun playTurnAlert(context: Context) {
        if (!SettingsPrefs.isSoundEnabled(context)) return
        playTones(
            listOf(
                Tone(freq = 523.25, durationMs = 70, volume = 0.26), // C5
                Tone(freq = 783.99, durationMs = 110, volume = 0.30) // G5
            )
        )
    }

    fun playBoostShout(context: Context) {
        if (!SettingsPrefs.isSoundEnabled(context)) return
        playTones(
            listOf(
                Tone(freq = 523.25, durationMs = 80, volume = 0.35),  // C5
                Tone(freq = 659.25, durationMs = 80, volume = 0.35),  // E5
                Tone(freq = 783.99, durationMs = 90, volume = 0.38),  // G5
                Tone(freq = 1046.50, durationMs = 220, volume = 0.42) // C6
            )
        )
    }

    fun playHandStack(context: Context) {
        if (!SettingsPrefs.isSoundEnabled(context)) return
        playTones(listOf(Tone(freq = 330.0, durationMs = 65, volume = 0.32)))
    }

    private data class Tone(val freq: Double, val durationMs: Int, val volume: Double)

    private fun playTones(tones: List<Tone>) {
        executor.execute {
            try {
                val totalSamples = tones.sumOf { (SAMPLE_RATE * it.durationMs) / 1000 }
                if (totalSamples <= 0) return@execute
                val buffer = ShortArray(totalSamples)
                var offset = 0

                for (tone in tones) {
                    val count = (SAMPLE_RATE * tone.durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / SAMPLE_RATE
                        val envelope = exp(-4.5 * i / count)
                        val wave = sin(2.0 * PI * tone.freq * t)
                        val sample = (wave * envelope * tone.volume * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        buffer[offset + i] = sample.toShort()
                    }
                    offset += count
                }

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
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(buffer, 0, buffer.size)
                track.play()
                val totalMs = tones.sumOf { it.durationMs }.toLong() + 40L
                Thread.sleep(totalMs)
                track.stop()
                track.release()
            } catch (_: Exception) {
                // Ignore audio hardware issues
            }
        }
    }
}
