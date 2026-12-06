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
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import kotlin.math.sqrt

/**
 * Full-duplex, low-bandwidth voice chat manager for Online Multiplayer.
 * - Captures 8kHz mono PCM via VOICE_COMMUNICATION (with MIC fallback) and optional hardware AEC/NS
 * - Compresses 2:1 using G.711 u-law (~8 KB/s)
 * - Uses Voice Activity Detection (VAD) with hangover so silence uses 0 bandwidth
 * - Plays remote speakers via serialized per-player AudioTracks and exposes activeSpeakers for UI
 */
class VoiceChatManager {
    companion object {
        private const val SAMPLE_RATE = 8000
        private const val FRAME_SAMPLES = 320 // 40ms frames
        private const val VAD_RMS_THRESHOLD = 260.0
        private const val VAD_HANGOVER_FRAMES = 6 // 240ms tail
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val playbackDispatcher = Executors.newSingleThreadExecutor().asCoroutineDispatcher()
    private val captureLock = Any()
    private val trackLock = Any()

    @Volatile
    private var isCapturing = false
    @Volatile
    private var isSpeakerEnabled = true

    private var captureJob: Job? = null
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
    ): Boolean {
        if (isCapturing) return true
        val minBufBytes = AudioRecord.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(FRAME_SAMPLES * 4)
        if (minBufBytes <= 0) return false

        val record = createInitializedRecord(minBufBytes) ?: return false

        synchronized(captureLock) {
            audioRecord = record
            try {
                if (AcousticEchoCanceler.isAvailable()) {
                    echoCanceler = AcousticEchoCanceler.create(record.audioSessionId)?.apply { enabled = true }
                }
                if (NoiseSuppressor.isAvailable()) {
                    noiseSuppressor = NoiseSuppressor.create(record.audioSessionId)?.apply { enabled = true }
                }
            } catch (_: Throwable) {
                // Audio effects optional
            }

            try {
                record.startRecording()
            } catch (_: Throwable) {
                releaseCaptureResourcesLocked()
                return false
            }
            isCapturing = true
        }

        captureJob = scope.launch {
            val pcmFrame = ShortArray(FRAME_SAMPLES)
            val ulawFrame = ByteArray(FRAME_SAMPLES)
            var hangover = 0

            try {
                while (isCapturing && isActive) {
                    val read = try {
                        record.read(pcmFrame, 0, FRAME_SAMPLES)
                    } catch (_: Throwable) {
                        -1
                    }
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
                            try {
                                onFrameReady(encoded)
                            } catch (_: Throwable) {
                                // Ignore network send failure
                            }
                        }
                    } else if (read < 0) {
                        break
                    } else {
                        delay(10L)
                    }
                }
            } finally {
                isCapturing = false
                synchronized(captureLock) {
                    releaseCaptureResourcesLocked()
                }
            }
        }
        return true
    }

    @SuppressLint("MissingPermission")
    private fun createInitializedRecord(minBufBytes: Int): AudioRecord? {
        val sources = listOf(
            MediaRecorder.AudioSource.VOICE_COMMUNICATION,
            MediaRecorder.AudioSource.MIC
        )
        for (source in sources) {
            val candidate = try {
                AudioRecord(
                    source,
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    minBufBytes * 2
                )
            } catch (_: Throwable) {
                null
            }
            if (candidate != null) {
                if (candidate.state == AudioRecord.STATE_INITIALIZED) {
                    return candidate
                }
                try {
                    candidate.release()
                } catch (_: Throwable) {}
            }
        }
        return null
    }

    private fun releaseCaptureResourcesLocked() {
        try {
            audioRecord?.stop()
        } catch (_: Throwable) {}
        try {
            echoCanceler?.release()
        } catch (_: Throwable) {}
        try {
            noiseSuppressor?.release()
        } catch (_: Throwable) {}
        try {
            audioRecord?.release()
        } catch (_: Throwable) {}
        echoCanceler = null
        noiseSuppressor = null
        audioRecord = null
    }

    fun stopCapture() {
        isCapturing = false
        captureJob?.cancel()
        captureJob = null
        synchronized(captureLock) {
            releaseCaptureResourcesLocked()
        }
    }

    fun playRemotePacket(packet: VoicePacket, myPlayerId: String?) {
        val senderId = packet.senderPlayerId ?: return
        val audioB64 = packet.audioBase64 ?: return
        if (senderId == myPlayerId) return

        speakerNames[senderId] = packet.senderName ?: "Player"
        lastSpokeAt[senderId] = System.currentTimeMillis()

        if (!isSpeakerEnabled) return

        scope.launch(playbackDispatcher) {
            try {
                val ulawBytes = Base64.decode(audioB64, Base64.DEFAULT)
                if (ulawBytes.isEmpty()) return@launch
                val pcmSamples = ShortArray(ulawBytes.size)
                for (i in ulawBytes.indices) {
                    val decoded = muLawToLinear(ulawBytes[i]).toInt()
                    // Apply 1.8x voice clarity gain with safe 16-bit clamping
                    val boosted = (decoded * 1.8).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    pcmSamples[i] = boosted.toShort()
                }
                synchronized(trackLock) {
                    val track = getOrCreateTrackLocked(senderId) ?: return@synchronized
                    if (track.state == AudioTrack.STATE_INITIALIZED) {
                        track.write(pcmSamples, 0, pcmSamples.size)
                    }
                }
            } catch (_: Throwable) {
                // Ignore malformed packet or audio hardware error
            }
        }
    }

    fun releaseAll() {
        stopCapture()
        synchronized(trackLock) {
            speakerTracks.values.forEach { track ->
                try {
                    track.stop()
                } catch (_: Throwable) {}
                try {
                    track.release()
                } catch (_: Throwable) {}
            }
            speakerTracks.clear()
        }
        speakerNames.clear()
        lastSpokeAt.clear()
        _activeSpeakers.value = emptyMap()
    }

    private fun getOrCreateTrackLocked(senderId: String): AudioTrack? {
        speakerTracks[senderId]?.let { existing ->
            if (existing.state == AudioTrack.STATE_INITIALIZED) return existing
            speakerTracks.remove(senderId)
            try {
                existing.release()
            } catch (_: Throwable) {}
        }
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(FRAME_SAMPLES * 4)
        if (minBuf <= 0) return null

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
            if (track.state != AudioTrack.STATE_INITIALIZED) {
                track.release()
                return null
            }
            track.setVolume(AudioTrack.getMaxVolume())
            track.play()
            speakerTracks[senderId] = track
            track
        } catch (_: Throwable) {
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
