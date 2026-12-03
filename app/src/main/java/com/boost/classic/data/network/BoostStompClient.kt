package com.boost.classic.data.network

import com.google.gson.Gson
import okhttp3.*
import java.util.concurrent.atomic.AtomicInteger

class BoostStompClient(
    private val okHttpClient: OkHttpClient = BoostHttpClientProvider.sharedClient
) {
    private var webSocket: WebSocket? = null
    private val gson = Gson()
    private val subIdGenerator = AtomicInteger(1)

    var onConnected: (() -> Unit)? = null
    var onDisconnected: (() -> Unit)? = null
    var onPublicStateReceived: ((PublicRoomState) -> Unit)? = null
    var onPrivateStateReceived: ((PrivatePlayerState) -> Unit)? = null
    var onVoicePacketReceived: ((VoicePacket) -> Unit)? = null
    var onReactionReceived: ((QuickReaction) -> Unit)? = null
    var onError: ((String) -> Unit)? = null

    fun connect(wsUrl: String) {
        webSocket?.close(1000, "Reconnecting")
        webSocket = null
        val request = Request.Builder().url(wsUrl).build()
        webSocket = okHttpClient.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                // Send STOMP CONNECT frame
                val connectFrame = "CONNECT\naccept-version:1.1,1.2\nheart-beat:10000,10000\n\n\u0000"
                webSocket.send(connectFrame)
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                handleStompMessage(text)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                onDisconnected?.invoke()
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                onError?.invoke("Connection interrupted. Please check your internet and try again.")
                onDisconnected?.invoke()
            }
        })
    }

    private fun handleStompMessage(message: String) {
        val lines = message.split("\n")
        if (lines.isEmpty()) return
        val command = lines[0].trim()

        when (command) {
            "CONNECTED" -> {
                onConnected?.invoke()
            }
            "MESSAGE" -> {
                val destLine = lines.find { it.startsWith("destination:") }
                val destination = destLine?.substringAfter("destination:")?.trim() ?: ""

                // Extract body after empty line and before null byte '\u0000'
                val bodyIndex = message.indexOf("\n\n")
                if (bodyIndex != -1) {
                    val rawBody = message.substring(bodyIndex + 2).trimEnd('\u0000', '\n', '\r', ' ')
                    try {
                        if (destination.contains("/voice")) {
                            val packet = gson.fromJson(rawBody, VoicePacket::class.java)
                            onVoicePacketReceived?.invoke(packet)
                        } else if (destination.contains("/reaction")) {
                            val reaction = gson.fromJson(rawBody, QuickReaction::class.java)
                            onReactionReceived?.invoke(reaction)
                        } else if (destination.contains("/public")) {
                            val state = gson.fromJson(rawBody, PublicRoomState::class.java)
                            onPublicStateReceived?.invoke(state)
                        } else if (destination.contains("/private")) {
                            val state = gson.fromJson(rawBody, PrivatePlayerState::class.java)
                            onPrivateStateReceived?.invoke(state)
                        }
                    } catch (e: Exception) {
                        onError?.invoke("Unable to read live room update. Please try again.")
                    }
                }
            }
            "ERROR" -> {
                val msgLine = lines.find { it.startsWith("message:") }
                val errorMsg = msgLine?.substringAfter("message:")?.trim()?.takeIf { it.isNotBlank() }
                    ?: "Could not sync with the room. Please try again."
                onError?.invoke(errorMsg)
            }
        }
    }

    fun subscribe(destination: String) {
        val subId = "sub-" + subIdGenerator.getAndIncrement()
        val frame = "SUBSCRIBE\nid:$subId\ndestination:$destination\nack:auto\n\n\u0000"
        webSocket?.send(frame)
    }

    fun sendAction(
        destination: String,
        sessionToken: String,
        cardId: String? = null,
        passBoostToken: Boolean = false
    ) {
        val payload = gson.toJson(WebSocketActionMessage(sessionToken = sessionToken, cardId = cardId, passBoostToken = passBoostToken))
        val frame = "SEND\ndestination:$destination\ncontent-type:application/json\n\n$payload\u0000"
        webSocket?.send(frame)
    }

    fun sendVoicePacket(
        destination: String,
        sessionToken: String,
        audioBase64: String
    ) {
        val payload = gson.toJson(WebSocketVoiceMessage(sessionToken = sessionToken, audioBase64 = audioBase64))
        val frame = "SEND\ndestination:$destination\ncontent-type:application/json\n\n$payload\u0000"
        webSocket?.send(frame)
    }

    fun sendReaction(
        destination: String,
        sessionToken: String,
        emoji: String,
        label: String? = null
    ) {
        val payload = gson.toJson(WebSocketReactionMessage(sessionToken = sessionToken, emoji = emoji, label = label))
        val frame = "SEND\ndestination:$destination\ncontent-type:application/json\n\n$payload\u0000"
        webSocket?.send(frame)
    }

    fun disconnect() {
        val frame = "DISCONNECT\n\n\u0000"
        webSocket?.send(frame)
        webSocket?.close(1000, "Normal closure")
        webSocket = null
    }
}
