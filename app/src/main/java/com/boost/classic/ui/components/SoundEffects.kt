package com.boost.classic.ui.components

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Traditional classic sound-effect synthesizer (paper rustles, wooden table slaps,
 * warm brass chimes, and celebratory fanfare) using AudioTrack.
 */
object SoundEffects {
    private const val SAMPLE_RATE = 22050
    private val executor = Executors.newSingleThreadExecutor()

    /** Crisp paper-chit crinkle + soft wooden finger tap when selecting a folded slip. */
    fun playCardSelect(context: Context) {
        if (!SettingsPrefs.isSoundEnabled(context)) return
        playGenerated(durationMs = 65) { i, total ->
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / total
            // Paper rustle transient (high-passed random texture)
            val noise = (Random.nextDouble() * 2.0 - 1.0) * exp(-10.0 * progress) * 0.28
            // Soft warm wooden tap
            val tapFreq = 260.0 - 110.0 * progress
            val tap = sin(2.0 * PI * tapFreq * t) * exp(-14.0 * progress) * 0.35
            (noise + tap) * 0.8
        }
    }

    /** Smooth folded-paper slide across a wooden bench + soft landing tap. */
    fun playPassCard(context: Context) {
        if (!SettingsPrefs.isSoundEnabled(context)) return
        playGenerated(durationMs = 150) { i, total ->
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / total
            // Paper whoosh envelope (rises then fades)
            val whooshEnv = sin(PI * progress) * exp(-1.5 * progress)
            val paperSlide = (Random.nextDouble() * 2.0 - 1.0) * whooshEnv * 0.32
            // Gentle wooden landing thud near the end
            val landProgress = ((progress - 0.65) / 0.35).coerceIn(0.0, 1.0)
            val land = if (progress >= 0.65) {
                sin(2.0 * PI * (190.0 - 70.0 * landProgress) * t) * exp(-10.0 * landProgress) * 0.32
            } else 0.0
            paperSlide + land
        }
    }

    /** Warm traditional brass bell chime when a player's turn arrives. */
    fun playTurnAlert(context: Context) {
        if (!SettingsPrefs.isSoundEnabled(context)) return
        playHarmonicNotes(
            listOf(
                HarmonicNote(freq = 587.33, durationMs = 95, volume = 0.28), // D5
                HarmonicNote(freq = 880.00, durationMs = 170, volume = 0.32) // A5
            )
        )
    }

    /** Punchy hand-slap followed by a rich celebratory traditional fanfare on BOOST! */
    fun playBoostShout(context: Context) {
        if (!SettingsPrefs.isSoundEnabled(context)) return
        executor.execute {
            val slap = synthesize(durationMs = 95) { i, total ->
                val t = i.toDouble() / SAMPLE_RATE
                val p = i.toDouble() / total
                val thump = sin(2.0 * PI * (160.0 - 95.0 * p) * t) * exp(-8.0 * p) * 0.55
                val snap = (Random.nextDouble() * 2.0 - 1.0) * exp(-16.0 * p) * 0.35
                thump + snap
            }
            val fanfare = synthesizeHarmonicNotes(
                listOf(
                    HarmonicNote(freq = 523.25, durationMs = 85, volume = 0.36),  // C5
                    HarmonicNote(freq = 659.25, durationMs = 85, volume = 0.36),  // E5
                    HarmonicNote(freq = 783.99, durationMs = 95, volume = 0.40),  // G5
                    HarmonicNote(freq = 1046.50, durationMs = 280, volume = 0.45) // C6
                )
            )
            playPcmBuffer(slap + fanfare)
        }
    }

    /** Authentic palm-slap on the hand stack / table. */
    fun playHandStack(context: Context) {
        if (!SettingsPrefs.isSoundEnabled(context)) return
        playGenerated(durationMs = 85) { i, total ->
            val t = i.toDouble() / SAMPLE_RATE
            val p = i.toDouble() / total
            val thump = sin(2.0 * PI * (155.0 - 95.0 * p) * t) * exp(-9.0 * p) * 0.60
            val palmSnap = (Random.nextDouble() * 2.0 - 1.0) * exp(-18.0 * p) * 0.36
            thump + palmSnap
        }
    }

    /** Subtle warm wooden click for classic menu buttons. */
    fun playButtonTap(context: Context) {
        if (!SettingsPrefs.isSoundEnabled(context)) return
        playGenerated(durationMs = 35) { i, total ->
            val t = i.toDouble() / SAMPLE_RATE
            val p = i.toDouble() / total
            sin(2.0 * PI * (320.0 - 140.0 * p) * t) * exp(-12.0 * p) * 0.25
        }
    }

    private data class HarmonicNote(val freq: Double, val durationMs: Int, val volume: Double)

    private inline fun playGenerated(durationMs: Int, crossinline generator: (Int, Int) -> Double) {
        executor.execute {
            val buffer = synthesize(durationMs, generator)
            playPcmBuffer(buffer)
        }
    }

    private inline fun synthesize(durationMs: Int, generator: (Int, Int) -> Double): ShortArray {
        val total = (SAMPLE_RATE * durationMs) / 1000
        if (total <= 0) return ShortArray(0)
        val buffer = ShortArray(total)
        for (i in 0 until total) {
            val sample = (generator(i, total) * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            buffer[i] = sample.toShort()
        }
        return buffer
    }

    private fun playHarmonicNotes(notes: List<HarmonicNote>) {
        executor.execute {
            playPcmBuffer(synthesizeHarmonicNotes(notes))
        }
    }

    private fun synthesizeHarmonicNotes(notes: List<HarmonicNote>): ShortArray {
        val totalSamples = notes.sumOf { (SAMPLE_RATE * it.durationMs) / 1000 }
        if (totalSamples <= 0) return ShortArray(0)
        val buffer = ShortArray(totalSamples)
        var offset = 0
        for (note in notes) {
            val count = (SAMPLE_RATE * note.durationMs) / 1000
            for (i in 0 until count) {
                val t = i.toDouble() / SAMPLE_RATE
                val p = i.toDouble() / count
                val env = exp(-4.2 * p)
                // Fundamental + 2nd + 3rd harmonics for warm traditional brass/bell timbre
                val wave = (
                    sin(2.0 * PI * note.freq * t) * 0.65 +
                        sin(2.0 * PI * (note.freq * 2.0) * t) * 0.24 +
                        sin(2.0 * PI * (note.freq * 3.0) * t) * 0.11
                    )
                val sample = (wave * env * note.volume * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                buffer[offset + i] = sample.toShort()
            }
            offset += count
        }
        return buffer
    }

    private fun playPcmBuffer(buffer: ShortArray) {
        if (buffer.isEmpty()) return
        try {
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
            val durationMs = (buffer.size * 1000L) / SAMPLE_RATE + 35L
            Thread.sleep(durationMs)
            track.stop()
            track.release()
        } catch (_: Exception) {
            // Ignore audio hardware issues
        }
    }
}
