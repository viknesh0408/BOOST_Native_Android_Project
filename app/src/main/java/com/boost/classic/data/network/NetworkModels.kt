package com.boost.classic.data.network

import com.google.gson.annotations.SerializedName

data class CreateRoomRequest(
    @SerializedName("displayName") val displayName: String,
    @SerializedName("customActors") val customActors: List<String>? = null,
    @SerializedName("clientId") val clientId: String? = null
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
    @SerializedName("hostPlayerId") val hostPlayerId: String,
    @SerializedName("status") val status: String,
    @SerializedName("roundNumber") val roundNumber: Int,
    @SerializedName("boostTokenHolderIndex") val boostTokenHolderIndex: Int,
    @SerializedName("boostTokenReceivedRound") val boostTokenReceivedRound: Int = 1,
    @SerializedName("currentTurnPlayerIndex") val currentTurnPlayerIndex: Int,
    @SerializedName("passesCompletedInCurrentRound") val passesCompletedInCurrentRound: Int,
    @SerializedName("totalPlayers") val totalPlayers: Int,
    @SerializedName("winnerPlayerId") val winnerPlayerId: String?,
    @SerializedName("winningActorName") val winningActorName: String?,
    @SerializedName("handStackOrder") val handStackOrder: List<String>,
    @SerializedName("players") val players: List<PublicPlayer>
) {
    fun isBoostTokenLocked(): Boolean = roundNumber <= boostTokenReceivedRound
}

data class PublicPlayer(
    @SerializedName("id") val id: String,
    @SerializedName("displayName") val displayName: String,
    @SerializedName("seatPosition") val seatPosition: Int,
    @SerializedName("isReady") val isReady: Boolean,
    @SerializedName("isConnected") val isConnected: Boolean,
    @SerializedName("cardCount") val cardCount: Int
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

data class AppUpdateInfo(
    @SerializedName("latestVersionCode") val latestVersionCode: Int,
    @SerializedName("latestVersionName") val latestVersionName: String,
    @SerializedName("downloadUrl") val downloadUrl: String,
    @SerializedName("releaseNotes") val releaseNotes: String,
    @SerializedName("forceUpdate") val forceUpdate: Boolean = false
)
