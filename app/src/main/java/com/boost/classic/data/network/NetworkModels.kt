package com.boost.classic.data.network

import com.google.gson.annotations.SerializedName

data class CreateRoomRequest(
    @SerializedName("displayName") val displayName: String,
    @SerializedName("customActors") val customActors: List<String>? = null,
    @SerializedName("clientId") val clientId: String? = null,
    @SerializedName("isPublic") val isPublic: Boolean = false,
    @SerializedName("roomName") val roomName: String? = null,
    @SerializedName("totalMatches") val totalMatches: Int = 5
)

data class PublicRoomSummary(
    @SerializedName("roomCode") val roomCode: String,
    @SerializedName("roomName") val roomName: String? = null,
    @SerializedName("hostName") val hostName: String,
    @SerializedName("playerCount") val playerCount: Int,
    @SerializedName("maxPlayers") val maxPlayers: Int
)

data class CreateRoomResponse(
    @SerializedName("roomId") val roomId: String,
    @SerializedName("roomCode") val roomCode: String,
    @SerializedName("playerId") val playerId: String,
    @SerializedName("sessionToken") val sessionToken: String
)

data class JoinRoomRequest(
    @SerializedName("roomCode") val roomCode: String,
    @SerializedName("displayName") val displayName: String,
    @SerializedName("clientId") val clientId: String? = null
)

data class JoinRoomResponse(
    @SerializedName("roomId") val roomId: String,
    @SerializedName("roomCode") val roomCode: String,
    @SerializedName("playerId") val playerId: String,
    @SerializedName("sessionToken") val sessionToken: String,
    @SerializedName("seatPosition") val seatPosition: Int
)

data class PublicRoomState(
    @SerializedName("roomCode") val roomCode: String,
    @SerializedName("roomName") val roomName: String? = null,
    @SerializedName("hostPlayerId") val hostPlayerId: String,
    @SerializedName(value = "isQuickMatch", alternate = ["quickMatch"]) val isQuickMatch: Boolean = false,
    @SerializedName("targetPlayers") val targetPlayers: Int = 10,
    @SerializedName("quickMatchSecondsRemaining") val quickMatchSecondsRemaining: Int = 0,
    @SerializedName("status") val status: String,
    @SerializedName("matchNumber") val matchNumber: Int = 1,
    @SerializedName("totalMatches") val totalMatches: Int = 5,
    @SerializedName("roundNumber") val roundNumber: Int,
    @SerializedName("boostTokenHolderIndex") val boostTokenHolderIndex: Int,
    @SerializedName("boostTokenReceivedRound") val boostTokenReceivedRound: Int = 1,
    @SerializedName("currentTurnPlayerIndex") val currentTurnPlayerIndex: Int,
    @SerializedName("passesCompletedInCurrentRound") val passesCompletedInCurrentRound: Int,
    @SerializedName("totalPlayers") val totalPlayers: Int,
    @SerializedName("turnSecondsRemaining") val turnSecondsRemaining: Int = 60,
    @SerializedName("winnerPlayerId") val winnerPlayerId: String?,
    @SerializedName("winningActorName") val winningActorName: String?,
    @SerializedName("closeReason") val closeReason: String? = null,
    @SerializedName("handStackOrder") val handStackOrder: List<String>,
    @SerializedName("players") val players: List<PublicPlayer>
) {
    fun isBoostTokenLocked(): Boolean = roundNumber <= boostTokenReceivedRound
    fun isBoostShoutLocked(): Boolean = roundNumber <= 1
}

data class PublicPlayer(
    @SerializedName("id") val id: String,
    @SerializedName("displayName") val displayName: String,
    @SerializedName("seatPosition") val seatPosition: Int,
    @SerializedName(value = "isReady", alternate = ["ready"]) val isReady: Boolean,
    @SerializedName(value = "isConnected", alternate = ["connected"]) val isConnected: Boolean,
    @SerializedName(value = "isBot", alternate = ["bot"]) val isBot: Boolean = false,
    @SerializedName("cardCount") val cardCount: Int,
    @SerializedName("totalScore") val totalScore: Int = 0
)

data class PrivatePlayerState(
    @SerializedName("playerId") val playerId: String,
    @SerializedName("secretCards") val secretCards: List<NetworkCard>,
    @SerializedName("hasThreeMatchingCards") val hasThreeMatchingCards: Boolean,
    @SerializedName("winningActorName") val winningActorName: String?
)

data class NetworkCard(
    @SerializedName("id") val id: String,
    @SerializedName("actorName") val actorName: String
)

data class WebSocketActionMessage(
    @SerializedName("sessionToken") val sessionToken: String,
    @SerializedName("cardId") val cardId: String? = null,
    @SerializedName("passBoostToken") val passBoostToken: Boolean = false
)

data class VoicePacket(
    @SerializedName("senderPlayerId") val senderPlayerId: String,
    @SerializedName("senderName") val senderName: String,
    @SerializedName("audioBase64") val audioBase64: String,
    @SerializedName("timestamp") val timestamp: Long
)

data class WebSocketVoiceMessage(
    @SerializedName("sessionToken") val sessionToken: String,
    @SerializedName("audioBase64") val audioBase64: String
)

data class QuickReaction(
    @SerializedName("senderId") val senderId: String,
    @SerializedName("senderName") val senderName: String,
    @SerializedName("emoji") val emoji: String,
    @SerializedName("label") val label: String?,
    @SerializedName("timestamp") val timestamp: Long
)

data class WebSocketReactionMessage(
    @SerializedName("sessionToken") val sessionToken: String,
    @SerializedName("emoji") val emoji: String,
    @SerializedName("label") val label: String?
)

data class AppUpdateInfo(
    @SerializedName("latestVersionCode") val latestVersionCode: Int,
    @SerializedName("latestVersionName") val latestVersionName: String,
    @SerializedName("downloadUrl") val downloadUrl: String,
    @SerializedName("releaseNotes") val releaseNotes: String,
    @SerializedName("forceUpdate") val forceUpdate: Boolean = false
)
