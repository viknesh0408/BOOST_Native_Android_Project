package com.boost.classic.ui.components

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import com.boost.classic.R
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

data class BoostVoiceOption(
    val id: String,
    val labelEn: String,
    val labelTa: String,
    val rawResId: Int
)

/**
 * Minimal, clean, apt sound effects with smooth fade-in/fade-out envelopes (no harsh noise).
 */
object SoundEffects {
    private const val SAMPLE_RATE = 22050
    private val executor = Executors.newFixedThreadPool(2)
    private val mediaPlayerLock = Any()

    @Volatile
    private var activeMediaPlayer: MediaPlayer? = null

    val boostVoices = listOf(
        BoostVoiceOption("voice_1", "Voice 1", "குரல் 1", R.raw.boost_voice_1),
        BoostVoiceOption("voice_2", "Voice 2", "குரல் 2", R.raw.boost_voice_2),
        BoostVoiceOption("voice_3", "Voice 3", "குரல் 3", R.raw.boost_voice_3),
        BoostVoiceOption("voice_4", "Voice 4", "குரல் 4", R.raw.boost_voice_4)
    )

    private fun playRawVoice(context: Context, rawResId: Int): Boolean {
        val appCtx = context.applicationContext
        executor.execute {
            try {
                synchronized(mediaPlayerLock) {
                    try {
                        activeMediaPlayer?.stop()
                    } catch (_: Exception) {
                    }
                    try {
                        activeMediaPlayer?.release()
                    } catch (_: Exception) {
                    }
                    activeMediaPlayer = null

                    val player = MediaPlayer.create(
                        appCtx,
                        rawResId,
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build(),
                        0
                    ) ?: return@execute

                    activeMediaPlayer = player
                    player.setOnCompletionListener { mp ->
                        synchronized(mediaPlayerLock) {
                            if (activeMediaPlayer === mp) activeMediaPlayer = null
                        }
                        try {
                            mp.release()
                        } catch (_: Exception) {
                        }
                    }
                    player.setOnErrorListener { mp, _, _ ->
                        synchronized(mediaPlayerLock) {
                            if (activeMediaPlayer === mp) activeMediaPlayer = null
                        }
                        try {
                            mp.release()
                        } catch (_: Exception) {
                        }
                        true
                    }
                    player.start()
                }
            } catch (_: Exception) {
            }
        }
        return true
    }

    /** Ultra-light soft tap for menu & action buttons. */
    fun playButtonTap(context: Context) {
        if (!SettingsPrefs.isSoundEnabled(context)) return
        playNotes(listOf(Note(freq = 520.0, durationMs = 22, volume = 0.12)))
    }

    /** Crisp rising heartbeat tick while waiting to stack hand. */
    fun playStackUrgencyTick(context: Context, step: Int) {
        if (!SettingsPrefs.isSoundEnabled(context)) return
        val freq = (620.0 + (step.coerceIn(0, 8) * 55.0))
        playNotes(listOf(Note(freq = freq, durationMs = 24, volume = 0.14)))
    }

    /** Cheerful 2-note pop for quick emoji reactions. */
    fun playReactionPop(context: Context) {
        if (!SettingsPrefs.isSoundEnabled(context) || SettingsPrefs.isReactionsMuted(context)) return
        playNotes(
            listOf(
                Note(freq = 740.0, durationMs = 26, volume = 0.13),
                Note(freq = 987.77, durationMs = 45, volume = 0.15)
            )
        )
    }

    /** Crisp minimal tick when selecting a paper slip or BOOST token. */
    fun playCardSelect(context: Context) {
        if (!SettingsPrefs.isSoundEnabled(context)) return
        playNotes(listOf(Note(freq = 680.0, durationMs = 28, volume = 0.15)))
    }

    /** Gentle 2-step soft pluck when passing a paper clockwise. */
    fun playPassCard(context: Context) {
        if (!SettingsPrefs.isSoundEnabled(context)) return
        playNotes(
            listOf(
                Note(freq = 520.0, durationMs = 35, volume = 0.13),
                Note(freq = 660.0, durationMs = 50, volume = 0.15)
            )
        )
    }

    /** Minimal, pleasant 2-note chime when a player's turn arrives. */
    fun playTurnAlert(context: Context) {
        if (!SettingsPrefs.isSoundEnabled(context)) return
        playNotes(
            listOf(
                Note(freq = 659.25, durationMs = 48, volume = 0.15), // E5
                Note(freq = 880.00, durationMs = 85, volume = 0.17)  // A5
            )
        )
    }

    /** Plays the player's chosen ElevenLabs "Boost!" voice when BOOST! is shouted. */
    fun playBoostShout(context: Context, voiceId: String? = null) {
        if (!SettingsPrefs.isSoundEnabled(context)) return
        val targetId = voiceId ?: SettingsPrefs.getBoostVoiceId(context)
        val option = boostVoices.find { it.id == targetId } ?: boostVoices.first()
        if (!playRawVoice(context, option.rawResId)) {
            playNotes(
                listOf(
                    Note(freq = 523.25, durationMs = 55, volume = 0.24), // C5
                    Note(freq = 659.25, durationMs = 55, volume = 0.26), // E5
                    Note(freq = 783.99, durationMs = 150, volume = 0.28) // G5
                )
            )
        }
    }

    /** Previews an ElevenLabs "Boost!" voice in Settings. */
    fun previewBoostVoice(context: Context, voiceId: String) {
        val option = boostVoices.find { it.id == voiceId } ?: boostVoices.first()
        playRawVoice(context, option.rawResId)
    }

    /** Soft muted thud when stacking a hand. */
    fun playHandStack(context: Context) {
        if (!SettingsPrefs.isSoundEnabled(context)) return
        executor.execute {
            val total = (SAMPLE_RATE * 42) / 1000
            val buffer = ShortArray(total)
            for (i in 0 until total) {
                val t = i.toDouble() / SAMPLE_RATE
                val p = i.toDouble() / total
                val attack = (i.toDouble() / (SAMPLE_RATE * 0.004)).coerceIn(0.0, 1.0)
                val env = attack * exp(-8.0 * p)
                val freq = 240.0 - 100.0 * p
                val sample = (sin(2.0 * PI * freq * t) * env * 0.20 * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                buffer[i] = sample.toShort()
            }
            playPcmBuffer(buffer)
        }
    }

    private data class Note(val freq: Double, val durationMs: Int, val volume: Double)

    private fun playNotes(notes: List<Note>) {
        executor.execute {
            val totalSamples = notes.sumOf { (SAMPLE_RATE * it.durationMs) / 1000 }
            if (totalSamples <= 0) return@execute
            val buffer = ShortArray(totalSamples)
            val attackSamples = (SAMPLE_RATE * 0.005).toInt().coerceAtLeast(1)
            var offset = 0

            for (note in notes) {
                val count = (SAMPLE_RATE * note.durationMs) / 1000
                for (i in 0 until count) {
                    val t = i.toDouble() / SAMPLE_RATE
                    val p = i.toDouble() / count
                    val attack = (i.toDouble() / attackSamples).coerceIn(0.0, 1.0)
                    val env = attack * exp(-5.5 * p)
                    // Pure soft tone with subtle warm octave overtone
                    val wave = sin(2.0 * PI * note.freq * t) * 0.85 +
                        sin(2.0 * PI * (note.freq * 2.0) * t) * 0.15
                    val sample = (wave * env * note.volume * Short.MAX_VALUE).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    buffer[offset + i] = sample.toShort()
                }
                offset += count
            }
            playPcmBuffer(buffer)
        }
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
            val durationMs = (buffer.size * 1000L) / SAMPLE_RATE + 30L
            Thread.sleep(durationMs)
            track.stop()
            track.release()
        } catch (_: Exception) {
            // Ignore audio hardware issues
        }
    }
}
