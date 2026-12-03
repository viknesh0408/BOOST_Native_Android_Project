package com.boost.classic.data.network

import android.annotation.SuppressLint
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.media.audiofx.AcousticEchoCanceler
import android.media.audiofx.NoiseSuppressor
import android.util.Base64
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.sqrt

/**
 * Full-duplex, low-bandwidth voice chat manager for Online Multiplayer.
 * - Captures 8kHz mono PCM via VOICE_COMMUNICATION with hardware AEC & NoiseSuppressor
 * - Compresses 2:1 using G.711 u-law (~8 KB/s)
 * - Uses Voice Activity Detection (VAD) with hangover so silence uses 0 bandwidth
 * - Plays remote speakers via per-player AudioTracks and exposes activeSpeakers for UI
 */
class VoiceChatManager {
    companion object {
        private const val SAMPLE_RATE = 8000
        private const val FRAME_SAMPLES = 320 // 40ms frames
        private const val VAD_RMS_THRESHOLD = 260.0
        private const val VAD_HANGOVER_FRAMES = 6 // 240ms tail
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var isCapturing = false
    @Volatile
    private var isSpeakerEnabled = true

    private var audioRecord: AudioRecord? = null
    private var echoCanceler: AcousticEchoCanceler? = null
    private var noiseSuppressor: NoiseSuppressor? = null

    private val speakerTracks = ConcurrentHashMap<String, AudioTrack>()
    private val speakerNames = ConcurrentHashMap<String, String>()
    private val lastSpokeAt = ConcurrentHashMap<String, Long>()

    private val _activeSpeakers = MutableStateFlow<Map<String, String>>(emptyMap())
    val activeSpeakers: StateFlow<Map<String, String>> = _activeSpeakers.asStateFlow()

    init {
        // Periodically expire speaking indicators only when voice chat is active
        scope.launch {
            while (isActive) {
                if (isCapturing || speakerTracks.isNotEmpty() || _activeSpeakers.value.isNotEmpty()) {
                    val now = System.currentTimeMillis()
                    val active = mutableMapOf<String, String>()
                    lastSpokeAt.forEach { (playerId, ts) ->
                        if (now - ts < 650L) {
                            speakerNames[playerId]?.let { name -> active[playerId] = name }
                        }
                    }
                    if (_activeSpeakers.value != active) {
                        _activeSpeakers.value = active
                    }
                    delay(180L)
                } else {
                    delay(1000L)
                }
            }
        }
    }

    fun setSpeakerEnabled(enabled: Boolean) {
        isSpeakerEnabled = enabled
    }

    @SuppressLint("MissingPermission")
    fun startCapture(
        localPlayerId: String?,
        localPlayerName: String,
        onFrameReady: (String) -> Unit
    ) {
        if (isCapturing) return
        val minBufBytes = AudioRecord.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(FRAME_SAMPLES * 4)

        val record = try {
            AudioRecord(
                MediaRecorder.AudioSource.VOICE_COMMUNICATION,
                SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                minBufBytes * 2
            )
        } catch (_: Exception) {
            return
        }

        if (record.state != AudioRecord.STATE_INITIALIZED) {
            record.release()
            return
        }

        audioRecord = record
        try {
            if (AcousticEchoCanceler.isAvailable()) {
                echoCanceler = AcousticEchoCanceler.create(record.audioSessionId)?.apply { enabled = true }
            }
            if (NoiseSuppressor.isAvailable()) {
                noiseSuppressor = NoiseSuppressor.create(record.audioSessionId)?.apply { enabled = true }
            }
        } catch (_: Exception) {
            // Audio effects optional
        }

        isCapturing = true
        record.startRecording()

        scope.launch {
            val pcmFrame = ShortArray(FRAME_SAMPLES)
            val ulawFrame = ByteArray(FRAME_SAMPLES)
            var hangover = 0

            while (isCapturing && isActive) {
                val read = record.read(pcmFrame, 0, FRAME_SAMPLES)
                if (read > 0) {
                    val rms = computeRms(pcmFrame, read)
                    if (rms >= VAD_RMS_THRESHOLD) {
                        hangover = VAD_HANGOVER_FRAMES
                    }
                    if (hangover > 0) {
                        hangover--
                        if (localPlayerId != null) {
                            speakerNames[localPlayerId] = localPlayerName
                            lastSpokeAt[localPlayerId] = System.currentTimeMillis()
                        }
                        for (i in 0 until read) {
                            ulawFrame[i] = linearToMuLaw(pcmFrame[i])
                        }
                        val encoded = Base64.encodeToString(ulawFrame, 0, read, Base64.NO_WRAP)
                        onFrameReady(encoded)
                    }
                } else {
                    delay(10L)
                }
            }
        }
    }

    fun stopCapture() {
        isCapturing = false
        try {
            audioRecord?.stop()
        } catch (_: Exception) {}
        try {
            echoCanceler?.release()
            noiseSuppressor?.release()
            audioRecord?.release()
        } catch (_: Exception) {}
        echoCanceler = null
        noiseSuppressor = null
        audioRecord = null
    }

    fun playRemotePacket(packet: VoicePacket, myPlayerId: String?) {
        if (packet.senderPlayerId == myPlayerId) return
        speakerNames[packet.senderPlayerId] = packet.senderName
        lastSpokeAt[packet.senderPlayerId] = System.currentTimeMillis()

        if (!isSpeakerEnabled) return

        scope.launch {
            try {
                val ulawBytes = Base64.decode(packet.audioBase64, Base64.DEFAULT)
                if (ulawBytes.isEmpty()) return@launch
                val pcmSamples = ShortArray(ulawBytes.size)
                for (i in ulawBytes.indices) {
                    val decoded = muLawToLinear(ulawBytes[i]).toInt()
                    // Apply 1.8x voice clarity gain with safe 16-bit clamping
                    val boosted = (decoded * 1.8).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    pcmSamples[i] = boosted.toShort()
                }
                val track = getOrCreateTrack(packet.senderPlayerId) ?: return@launch
                track.write(pcmSamples, 0, pcmSamples.size)
            } catch (_: Exception) {
                // Ignore malformed packet
            }
        }
    }

    fun releaseAll() {
        stopCapture()
        speakerTracks.values.forEach { track ->
            try {
                track.stop()
                track.release()
            } catch (_: Exception) {}
        }
        speakerTracks.clear()
        speakerNames.clear()
        lastSpokeAt.clear()
        _activeSpeakers.value = emptyMap()
    }

    private fun getOrCreateTrack(senderId: String): AudioTrack? {
        speakerTracks[senderId]?.let { existing ->
            if (existing.state == AudioTrack.STATE_INITIALIZED) return existing
        }
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(FRAME_SAMPLES * 4)

        return try {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        // USAGE_MEDIA routes to the main loudspeaker (or headset/BT) at full volume instead of the earpiece
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
            track.setVolume(AudioTrack.getMaxVolume())
            track.play()
            speakerTracks[senderId] = track
            track
        } catch (_: Exception) {
            null
        }
    }

    private fun computeRms(samples: ShortArray, count: Int): Double {
        var sum = 0.0
        for (i in 0 until count) {
            val v = samples[i].toDouble()
            sum += v * v
        }
        return sqrt(sum / count)
    }

    // Standard ITU-T G.711 u-law compression
    private fun linearToMuLaw(sample: Short): Byte {
        val bias = 0x84
        val clip = 32635
        var pcm = sample.toInt()
        val sign = if (pcm < 0) {
            pcm = -pcm
            0x80
        } else {
            0x00
        }
        if (pcm > clip) pcm = clip
        pcm += bias

        var exponent = 7
        var expMask = 0x4000
        while (exponent > 0 && (pcm and expMask) == 0) {
            exponent--
            expMask = expMask shr 1
        }
        val mantissa = (pcm shr (exponent + 3)) and 0x0F
        return (sign or (exponent shl 4) or mantissa).inv().toByte()
    }

    private fun muLawToLinear(ulawByte: Byte): Short {
        val u = ulawByte.toInt().inv() and 0xFF
        val sign = u and 0x80
        val exponent = (u shr 4) and 0x07
        val mantissa = u and 0x0F
        var sample = ((mantissa shl 3) + 0x84) shl exponent
        sample -= 0x84
        return (if (sign != 0) -sample else sample).toShort()
    }
}
