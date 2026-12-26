package com.boost.classic.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boost.classic.data.network.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class OnlineGameViewModel(
    private val apiClient: BoostApiClient = BoostApiClient(),
    private val stompClient: BoostStompClient = BoostStompClient()
) : ViewModel() {

    private val _publicRoomState = MutableStateFlow<PublicRoomState?>(null)
    val publicRoomState: StateFlow<PublicRoomState?> = _publicRoomState.asStateFlow()

    private val _privatePlayerState = MutableStateFlow<PrivatePlayerState?>(null)
    val privatePlayerState: StateFlow<PrivatePlayerState?> = _privatePlayerState.asStateFlow()

    private val _sessionToken = MutableStateFlow<String?>(null)
    val sessionToken: StateFlow<String?> = _sessionToken.asStateFlow()

    private val _myPlayerId = MutableStateFlow<String?>(null)
    val myPlayerId: StateFlow<String?> = _myPlayerId.asStateFlow()

    private val _roomCode = MutableStateFlow<String?>(null)
    val roomCode: StateFlow<String?> = _roomCode.asStateFlow()

    private val _isHost = MutableStateFlow(false)
    val isHost: StateFlow<Boolean> = _isHost.asStateFlow()

    private val _connectionStatus = MutableStateFlow("Disconnected")
    val connectionStatus: StateFlow<String> = _connectionStatus.asStateFlow()

    private val _selectedCardId = MutableStateFlow<String?>(null)
    val selectedCardId: StateFlow<String?> = _selectedCardId.asStateFlow()

    private val _isBoostTokenSelected = MutableStateFlow(false)
    val isBoostTokenSelected: StateFlow<Boolean> = _isBoostTokenSelected.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isQuickMatching = MutableStateFlow(false)
    val isQuickMatching: StateFlow<Boolean> = _isQuickMatching.asStateFlow()

    private val _availableUpdate = MutableStateFlow<AppUpdateInfo?>(null)
    val availableUpdate: StateFlow<AppUpdateInfo?> = _availableUpdate.asStateFlow()

    private val _updateCheckStatus = MutableStateFlow<String?>(null)
    val updateCheckStatus: StateFlow<String?> = _updateCheckStatus.asStateFlow()

    private val _updateDownloadProgress = MutableStateFlow<Int?>(null)
    val updateDownloadProgress: StateFlow<Int?> = _updateDownloadProgress.asStateFlow()

    private val _latestReaction = MutableStateFlow<QuickReaction?>(null)
    val latestReaction: StateFlow<QuickReaction?> = _latestReaction.asStateFlow()

    private val _publicRooms = MutableStateFlow<List<PublicRoomSummary>>(emptyList())
    val publicRooms: StateFlow<List<PublicRoomSummary>> = _publicRooms.asStateFlow()

    private val _kickedToMenuReason = MutableStateFlow<String?>(null)
    val kickedToMenuReason: StateFlow<String?> = _kickedToMenuReason.asStateFlow()

    fun clearKickedToMenuReason() {
        _kickedToMenuReason.value = null
    }

    private val voiceChatManager = VoiceChatManager()
    private var heartbeatJob: Job? = null
    private var quickMatchJob: Job? = null
    @Volatile
    private var isLeavingRoom: Boolean = false
    @Volatile
    private var isAppInForeground: Boolean = true
    private var clientId: String = java.util.UUID.randomUUID().toString()

    fun setClientId(id: String) {
        if (id.isNotBlank()) {
            clientId = id
        }
    }

    private val _isMicEnabled = MutableStateFlow(false)
    val isMicEnabled: StateFlow<Boolean> = _isMicEnabled.asStateFlow()

    private val _isSpeakerEnabled = MutableStateFlow(true)
    val isSpeakerEnabled: StateFlow<Boolean> = _isSpeakerEnabled.asStateFlow()

    val activeSpeakers: StateFlow<Map<String, String>> = voiceChatManager.activeSpeakers

    init {
        stompClient.onConnected = {
            _connectionStatus.value = "Connected"
            if (_errorMessage.value?.contains("Connection interrupted", ignoreCase = true) == true) {
                _errorMessage.value = null
            }
            val code = _roomCode.value
            val pId = _myPlayerId.value
            val token = _sessionToken.value
            if (code != null) {
                // Subscribe to public room broadcasts
                stompClient.subscribe("/topic/room/$code/public")
                // Subscribe to voice chat channel
                stompClient.subscribe("/topic/room/$code/voice")
                // Subscribe to quick reactions channel
                stompClient.subscribe("/topic/room/$code/reaction")
                // Subscribe to private player secret cards
                if (pId != null) {
                    stompClient.subscribe("/topic/room/$code/private/$pId")
                }
                if (token != null) {
                    stompClient.sendAction("/app/room/$code/heartbeat", token)
                    startHeartbeatLoop()
                }
            }
        }

        stompClient.onDisconnected = {
            heartbeatJob?.cancel()
            heartbeatJob = null
            _connectionStatus.value = "Disconnected"
            val code = _roomCode.value
            val token = _sessionToken.value
            if (code != null && token != null && isAppInForeground) {
                viewModelScope.launch {
                    delay(1500L)
                    if (_roomCode.value == code && isAppInForeground && _connectionStatus.value == "Disconnected") {
                        connectWebSocket(code)
                        fetchRoomStatus(code)
                    }
                }
            }
        }

        stompClient.onPublicStateReceived = { state ->
            val myId = _myPlayerId.value
            if (myId != null && state.players.none { it.id == myId }) {
                val reason = state.closeReason?.takeIf { it.isNotBlank() }
                    ?: "You were removed from the room due to inactivity."
                handleKickedFromRoom(reason)
            } else {
                val prevMatch = _publicRoomState.value?.matchNumber
                _publicRoomState.value = state
                if (myId != null) {
                    _isHost.value = (state.hostPlayerId == myId)
                }
                if (prevMatch != null && state.matchNumber != prevMatch) {
                    _latestReaction.value = null
                }
            }
        }

        stompClient.onPrivateStateReceived = { state ->
            _privatePlayerState.value = state
        }

        stompClient.onVoicePacketReceived = { packet ->
            voiceChatManager.playRemotePacket(packet, _myPlayerId.value)
        }

        stompClient.onReactionReceived = { reaction ->
            _latestReaction.value = reaction
        }

        stompClient.onError = { error ->
            val code = _roomCode.value
            val lower = error.lowercase()
            // Ignore errors triggered by intentional leave/cancel (e.g. "Session closed.")
            if (!isLeavingRoom && code != null && !lower.contains("session closed")) {
                val isSocketDrop = lower.contains("connection") || lower.contains("websocket") || lower.contains("socket") || lower.contains("eof")
                if (isSocketDrop) {
                    viewModelScope.launch {
                        val result = apiClient.getRoomStatus(code)
                        result.onSuccess { state ->
                            val myId = _myPlayerId.value
                            if (myId != null && state.players.none { it.id == myId }) {
                                val reason = state.closeReason?.takeIf { it.isNotBlank() }
                                    ?: "You were removed from the room due to inactivity."
                                handleKickedFromRoom(reason)
                            } else {
                                // Room is still active and player is still seated — silently reconnect instead of showing an error
                                _publicRoomState.value = state
                                if (_errorMessage.value?.contains("Connection interrupted", ignoreCase = true) == true) {
                                    _errorMessage.value = null
                                }
                                if (isAppInForeground && _connectionStatus.value != "Connected") {
                                    connectWebSocket(code)
                                }
                            }
                        }.onFailure { err ->
                            val msg = err.message?.lowercase().orEmpty()
                            if (msg.contains("404") || msg.contains("410") || msg.contains("not found") || msg.contains("expired") || msg.contains("closed")) {
                                handleKickedFromRoom("You were removed from the room due to inactivity.")
                            } else if (isAppInForeground) {
                                _errorMessage.value = friendlyErrorMessage(error)
                            }
                        }
                    }
                } else {
                    _errorMessage.value = friendlyErrorMessage(error)
                }
            }
        }
    }

    fun setServerUrl(url: String) {
        apiClient.setBaseUrl(url)
    }

    fun getServerUrl(): String = apiClient.getBaseUrl()

    fun checkConnection(url: String, onResult: (Boolean, String) -> Unit) {
        setServerUrl(url)
        viewModelScope.launch {
            val result = apiClient.checkHealth()
            result.onSuccess {
                onResult(true, "Server Connected (Online)")
            }.onFailure { err ->
                onResult(false, err.message ?: "Could not reach server")
            }
        }
    }

    fun checkForAppUpdate(currentVersionCode: Int, manual: Boolean = false) {
        viewModelScope.launch {
            if (manual) _updateCheckStatus.value = "Checking..."
            val result = apiClient.checkAppUpdate()
            result.onSuccess { info ->
                if (info.latestVersionCode > currentVersionCode) {
                    _availableUpdate.value = info
                    _updateCheckStatus.value = "Update v${info.latestVersionName} available!"
                } else if (manual) {
                    _updateCheckStatus.value = "You're on the latest version!"
                }
            }.onFailure {
                if (manual) {
                    _updateCheckStatus.value = "Unable to check right now"
                }
            }
        }
    }

    fun dismissAppUpdate() {
        _availableUpdate.value = null
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun createRoom(displayName: String, customActors: List<String>? = null, isPublic: Boolean = false, roomName: String? = null, totalMatches: Int = 5) {
        if (_isLoading.value) return
        isLeavingRoom = false
        viewModelScope.launch {
            _errorMessage.value = null
            _isLoading.value = true
            _connectionStatus.value = "Waking up server, please wait..."
            var result = apiClient.createRoom(displayName, customActors, clientId, isPublic, roomName, totalMatches)
            if (result.isFailure && isTransientWakeupError(result.exceptionOrNull())) {
                kotlinx.coroutines.delay(2500L)
                result = apiClient.createRoom(displayName, customActors, clientId, isPublic, roomName, totalMatches)
            }
            _isLoading.value = false
            result.onSuccess { resp ->
                _roomCode.value = resp.roomCode
                _sessionToken.value = resp.sessionToken
                _myPlayerId.value = resp.playerId
                _isHost.value = true

                // Connect WebSocket
                connectWebSocket(resp.roomCode)
                // Fetch initial status
                fetchRoomStatus(resp.roomCode)
            }.onFailure { err ->
                _errorMessage.value = friendlyErrorMessage(err)
                _connectionStatus.value = "Please wait..."
            }
        }
    }

    fun quickMatch(displayName: String) {
        if (_isLoading.value) return
        if (_roomCode.value != null) {
            leaveRoom()
        }

        quickMatchJob?.cancel()
        isLeavingRoom = false
        _isQuickMatching.value = true
        quickMatchJob = viewModelScope.launch {
            _errorMessage.value = null
            _kickedToMenuReason.value = null
            _isLoading.value = true
            _connectionStatus.value = "Finding 5 players, please wait..."
            var result = apiClient.quickMatch(displayName, clientId)
            if (!isLeavingRoom && result.isFailure && isTransientWakeupError(result.exceptionOrNull())) {
                kotlinx.coroutines.delay(2500L)
                if (!isLeavingRoom) {
                    result = apiClient.quickMatch(displayName, clientId)
                }
            }
            _isLoading.value = false
            result.onSuccess { resp ->
                if (isLeavingRoom || !isActive) {
                    CoroutineScope(Dispatchers.IO).launch {
                        apiClient.leaveRoom(resp.roomCode, resp.sessionToken)
                    }
                    return@onSuccess
                }
                _roomCode.value = resp.roomCode
                _sessionToken.value = resp.sessionToken
                _myPlayerId.value = resp.playerId
                _isHost.value = resp.seatPosition == 0

                connectWebSocket(resp.roomCode)
                fetchRoomStatus(resp.roomCode)
            }.onFailure { err ->
                if (isLeavingRoom) return@onFailure
                // Keep _isQuickMatching = true so OnlineLobbyScreen stays on Quick Match with a Retry UI
                _errorMessage.value = friendlyErrorMessage(err)
                _connectionStatus.value = "Quick Match failed"
            }
        }
    }

    fun joinRoom(code: String, displayName: String) {
        val normalizedCode = code.trim().uppercase()
        if (normalizedCode.isBlank()) return
        // Already in this room — ignore duplicate tap/deep-link
        if (_roomCode.value.equals(normalizedCode, ignoreCase = true) && _sessionToken.value != null) {
            return
        }
        // Prevent concurrent duplicate join requests from rapid taps
        if (_isLoading.value) return
        // If already in a different room, leave it cleanly first
        if (_roomCode.value != null) {
            leaveRoom()
        }
        isLeavingRoom = false

        viewModelScope.launch {
            _errorMessage.value = null
            _isLoading.value = true
            _connectionStatus.value = "Connecting to room, please wait..."
            var result = apiClient.joinRoom(normalizedCode, displayName, clientId)
            if (result.isFailure && isTransientWakeupError(result.exceptionOrNull())) {
                kotlinx.coroutines.delay(2500L)
                result = apiClient.joinRoom(normalizedCode, displayName, clientId)
            }
            _isLoading.value = false
            result.onSuccess { resp ->
                _roomCode.value = resp.roomCode
                _sessionToken.value = resp.sessionToken
                _myPlayerId.value = resp.playerId
                _isHost.value = false

                // Connect WebSocket
                connectWebSocket(resp.roomCode)
                // Fetch initial status
                fetchRoomStatus(resp.roomCode)
            }.onFailure { err ->
                _errorMessage.value = friendlyErrorMessage(err)
                _connectionStatus.value = "Please wait..."
            }
        }
    }

    private fun isTransientWakeupError(err: Throwable?): Boolean {
        val msg = err?.message?.lowercase() ?: ""
        return err is java.net.SocketTimeoutException ||
            err is java.net.ConnectException ||
            msg.contains("timeout") ||
            msg.contains("timed out") ||
            msg.contains("502") ||
            msg.contains("503") ||
            msg.contains("504")
    }

    private fun friendlyErrorMessage(err: Throwable): String {
        if (isTransientWakeupError(err)) {
            return "Server is waking up. Please wait a few seconds and try again."
        }
        return friendlyErrorMessage(err.message ?: "")
    }

    private fun friendlyErrorMessage(rawMsg: String): String {
        val lower = rawMsg.lowercase()
        return when {
            lower.contains("timeout") || lower.contains("timed out") ||
                lower.contains("502") || lower.contains("503") || lower.contains("504") ->
                "Server is waking up. Please wait a few seconds and try again."
            lower.contains("404") || lower.contains("410") || lower.contains("expired") || lower.contains("not found") ->
                "Room not found or expired. Please check the room code or create a new room."
            lower.contains("full") ->
                "This room is already full (max 10 players)."
            lower.contains("in progress") ->
                "This match has already started."
            lower.contains("only the host") || lower.contains("403") ->
                "Only the room host can do this."
            lower.contains("unable to resolve host") || lower.contains("failed to connect") ||
                lower.contains("websocket") || lower.contains("connection") || lower.contains("socket") || lower.contains("eof") ->
                "Connection interrupted. Please check your internet and try again."
            lower.contains("server error") || lower.contains("http ") || lower.contains("stomp") ->
                "Something went wrong on the server. Please try again in a moment."
            rawMsg.isBlank() ->
                "Something went wrong. Please wait a moment and try again."
            else -> rawMsg
        }
    }

    private fun connectWebSocket(code: String) {
        val base = apiClient.getBaseUrl()
        val wsUrl = base.replace("http://", "ws://").replace("https://", "wss://") + "/ws-boost"
        stompClient.connect(wsUrl)
    }

    fun fetchRoomStatus(code: String) {
        viewModelScope.launch {
            apiClient.getRoomStatus(code).onSuccess { state ->
                val myId = _myPlayerId.value
                if (myId != null && state.players.none { it.id == myId }) {
                    val reason = state.closeReason?.takeIf { it.isNotBlank() }
                        ?: "You were removed from the room due to inactivity."
                    handleKickedFromRoom(reason)
                } else {
                    _publicRoomState.value = state
                }
            }.onFailure { err ->
                val msg = err.message?.lowercase().orEmpty()
                if (_roomCode.value == code && (msg.contains("404") || msg.contains("410") || msg.contains("not found") || msg.contains("expired") || msg.contains("closed"))) {
                    handleKickedFromRoom("You were removed from the room due to inactivity.")
                }
            }
        }
    }

    fun toggleReady(ready: Boolean) {
        val code = _roomCode.value ?: return
        val token = _sessionToken.value ?: return
        viewModelScope.launch {
            apiClient.toggleReady(code, token, ready)
                .onSuccess { fetchRoomStatus(code) }
                .onFailure { err -> _errorMessage.value = friendlyErrorMessage(err) }
        }
    }

    fun startMatch() {
        val code = _roomCode.value ?: return
        val token = _sessionToken.value ?: return
        viewModelScope.launch {
            apiClient.startMatch(code, token).onFailure { err ->
                _errorMessage.value = friendlyErrorMessage(err)
            }
        }
    }

    private val seriesBreakdowns = mutableMapOf<Int, com.boost.classic.ui.components.MatchRoundBreakdown>()

    fun recordSeriesMatchBreakdown(breakdown: com.boost.classic.ui.components.MatchRoundBreakdown) {
        if (breakdown.matchNumber == 1 && seriesBreakdowns.keys.any { it > 1 }) {
            seriesBreakdowns.clear()
        }
        seriesBreakdowns[breakdown.matchNumber] = breakdown
    }

    fun getSeriesMatchBreakdowns(): List<com.boost.classic.ui.components.MatchRoundBreakdown> =
        seriesBreakdowns.values.sortedBy { it.matchNumber }

    fun startNextMatch() {
        val code = _roomCode.value ?: return
        val token = _sessionToken.value ?: return
        viewModelScope.launch {
            apiClient.startNextMatch(code, token).onFailure { err ->
                _errorMessage.value = friendlyErrorMessage(err)
            }
        }
    }

    fun addBot() {
        val code = _roomCode.value ?: return
        val token = _sessionToken.value ?: return
        viewModelScope.launch {
            apiClient.addBot(code, token).onFailure { err ->
                _errorMessage.value = friendlyErrorMessage(err)
            }
        }
    }

    fun removeBot(botId: String) {
        val code = _roomCode.value ?: return
        val token = _sessionToken.value ?: return
        viewModelScope.launch {
            apiClient.removeBot(code, token, botId).onFailure { err ->
                _errorMessage.value = friendlyErrorMessage(err)
            }
        }
    }

    fun kickPlayer(playerId: String) {
        val code = _roomCode.value ?: return
        val token = _sessionToken.value ?: return
        viewModelScope.launch {
            apiClient.kickPlayer(code, token, playerId).onFailure { err ->
                _errorMessage.value = friendlyErrorMessage(err)
            }
        }
    }

    fun refreshPublicRooms() {
        viewModelScope.launch {
            apiClient.getPublicRooms().onSuccess { rooms ->
                _publicRooms.value = rooms
            }
        }
    }

    fun sendReaction(emoji: String, label: String? = null) {
        val code = _roomCode.value ?: return
        val token = _sessionToken.value ?: return
        stompClient.sendReaction("/app/room/$code/reaction", token, emoji, label)
    }

    fun clearLatestReaction() {
        _latestReaction.value = null
    }

    fun downloadAndInstallUpdate(context: android.content.Context, downloadUrl: String) {
        if (_updateDownloadProgress.value != null) return
        viewModelScope.launch {
            _updateDownloadProgress.value = 0
            val apkFile = java.io.File(context.cacheDir, "updates/boost-latest.apk")
            val result = apiClient.downloadApk(downloadUrl, apkFile) { pct ->
                _updateDownloadProgress.value = pct
            }
            _updateDownloadProgress.value = null
            result.onSuccess { file ->
                try {
                    val uri = androidx.core.content.FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        file
                    )
                    val installIntent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                        setDataAndType(uri, "application/vnd.android.package-archive")
                        addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(installIntent)
                } catch (_: Exception) {
                    val fallback = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(downloadUrl)).apply {
                        addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(fallback)
                }
            }.onFailure {
                val fallback = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(downloadUrl)).apply {
                    addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
            }
        }
    }

    fun toggleBoostTokenSelection() {
        val pubState = _publicRoomState.value ?: return
        if (pubState.isBoostTokenLocked()) return // Locked for 1st round
        val newValue = !_isBoostTokenSelected.value
        _isBoostTokenSelected.value = newValue
        if (newValue) {
            _selectedCardId.value = null // Only 1 paper can be passed per turn
        }
    }

    fun selectCard(cardId: String) {
        if (_selectedCardId.value == cardId) {
            _selectedCardId.value = null
        } else {
            _selectedCardId.value = cardId
            _isBoostTokenSelected.value = false // Only 1 paper can be passed per turn
        }
    }

    fun passCard(cardId: String) {
        val code = _roomCode.value ?: return
        val token = _sessionToken.value ?: return
        stompClient.sendAction(
            destination = "/app/room/$code/pass-card",
            sessionToken = token,
            cardId = cardId,
            passBoostToken = false
        )
        _selectedCardId.value = null
        _isBoostTokenSelected.value = false
    }

    fun passSelectedCard() {
        val code = _roomCode.value ?: return
        val token = _sessionToken.value ?: return
        val cardId = _selectedCardId.value
        val passToken = _isBoostTokenSelected.value

        if (cardId == null && !passToken) return

        stompClient.sendAction(
            destination = "/app/room/$code/pass-card",
            sessionToken = token,
            cardId = cardId,
            passBoostToken = passToken
        )
        _selectedCardId.value = null
        _isBoostTokenSelected.value = false
    }

    fun declareBoost() {
        val code = _roomCode.value ?: return
        val token = _sessionToken.value ?: return
        stompClient.sendAction("/app/room/$code/boost", token)
    }

    fun submitHandStack() {
        val code = _roomCode.value ?: return
        val token = _sessionToken.value ?: return
        stompClient.sendAction("/app/room/$code/stack-hand", token)
    }

    fun setMicEnabled(enabled: Boolean) {
        if (enabled) {
            val code = _roomCode.value ?: return
            val token = _sessionToken.value ?: return
            val myId = _myPlayerId.value
            val myName = _publicRoomState.value?.players?.find { it.id == myId }?.displayName ?: "You"
            val started = voiceChatManager.startCapture(myId, myName) { encodedFrame ->
                val activeCode = _roomCode.value ?: return@startCapture
                val activeToken = _sessionToken.value ?: return@startCapture
                stompClient.sendVoicePacket("/app/room/$activeCode/voice", activeToken, encodedFrame)
            }
            _isMicEnabled.value = started
            if (!started) {
                _errorMessage.value = "Microphone is busy or unavailable on this device."
            }
        } else {
            _isMicEnabled.value = false
            voiceChatManager.stopCapture()
        }
    }

    fun toggleSpeaker() {
        val next = !_isSpeakerEnabled.value
        _isSpeakerEnabled.value = next
        voiceChatManager.setSpeakerEnabled(next)
    }

    fun setAppForeground(inForeground: Boolean) {
        isAppInForeground = inForeground
        if (inForeground) {
            if (_errorMessage.value?.contains("Connection interrupted", ignoreCase = true) == true) {
                _errorMessage.value = null
            }
            val code = _roomCode.value ?: return
            val token = _sessionToken.value ?: return
            fetchRoomStatus(code)
            if (_connectionStatus.value == "Connected") {
                stompClient.sendAction("/app/room/$code/heartbeat", token)
            } else {
                connectWebSocket(code)
            }
        }
    }

    private fun startHeartbeatLoop() {
        heartbeatJob?.cancel()
        heartbeatJob = viewModelScope.launch {
            while (isActive) {
                delay(15_000L)
                if (isAppInForeground && _connectionStatus.value == "Connected") {
                    val code = _roomCode.value
                    val token = _sessionToken.value
                    if (code != null && token != null) {
                        stompClient.sendAction("/app/room/$code/heartbeat", token)
                    }
                }
            }
        }
    }

    suspend fun isRoomStillOpen(code: String): Boolean {
        val result = apiClient.getRoomStatus(code)
        val state = result.getOrNull() ?: return false
        return state.closeReason.isNullOrBlank() && state.players.isNotEmpty()
    }

    private fun handleKickedFromRoom(reason: String) {
        heartbeatJob?.cancel()
        heartbeatJob = null
        _isMicEnabled.value = false
        _isQuickMatching.value = false
        voiceChatManager.releaseAll()
        stompClient.disconnect()
        _publicRoomState.value = null
        _privatePlayerState.value = null
        _sessionToken.value = null
        _myPlayerId.value = null
        _roomCode.value = null
        _isHost.value = false
        _connectionStatus.value = "Disconnected"
        _errorMessage.value = null
        _kickedToMenuReason.value = reason
    }

    fun leaveRoom() {
        isLeavingRoom = true
        quickMatchJob?.cancel()
        quickMatchJob = null
        val code = _roomCode.value
        val token = _sessionToken.value
        heartbeatJob?.cancel()
        heartbeatJob = null
        _isLoading.value = false
        _isMicEnabled.value = false
        _isQuickMatching.value = false
        _errorMessage.value = null
        _kickedToMenuReason.value = null
        voiceChatManager.releaseAll()
        stompClient.disconnect()
        _publicRoomState.value = null
        _privatePlayerState.value = null
        _sessionToken.value = null
        _myPlayerId.value = null
        _roomCode.value = null
        _isHost.value = false
        _connectionStatus.value = "Disconnected"

        if (code != null && token != null) {
            CoroutineScope(Dispatchers.IO).launch {
                apiClient.leaveRoom(code, token)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        leaveRoom()
    }
}
