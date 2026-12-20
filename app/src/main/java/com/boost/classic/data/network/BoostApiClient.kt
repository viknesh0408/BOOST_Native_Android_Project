package com.boost.classic.data.network

import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

object BoostHttpClientProvider {
    val sharedClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(45, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(45, TimeUnit.SECONDS)
            .pingInterval(25, TimeUnit.SECONDS)
            .build()
    }
}

class BoostApiClient(
    private var baseUrl: String = "https://boost-native-android-project.onrender.com"
) {
    private val client = BoostHttpClientProvider.sharedClient
    private val gson = Gson()
    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    fun setBaseUrl(url: String) {
        var formatted = url.trim().trimEnd('/')
        if (!formatted.startsWith("http://") && !formatted.startsWith("https://")) {
            formatted = if (formatted.startsWith("192.") || formatted.startsWith("10.") ||
                formatted.startsWith("127.") || formatted.startsWith("localhost") ||
                formatted.contains(":8085") || formatted.contains(":8080")
            ) {
                "http://$formatted"
            } else {
                "https://$formatted"
            }
        }
        this.baseUrl = formatted
    }

    fun getBaseUrl(): String = baseUrl

    suspend fun checkHealth(): Result<Boolean> =
        withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url("$baseUrl/api/health")
                .get()
                .build()
            try {
                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    Result.success(true)
                } else {
                    Result.failure(IOException("Server error HTTP ${response.code}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun checkAppUpdate(): Result<AppUpdateInfo> =
        withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url("$baseUrl/api/app-version")
                .get()
                .build()
            executeRequest(request, AppUpdateInfo::class.java)
        }

    suspend fun createRoom(displayName: String, customActors: List<String>? = null, clientId: String? = null, isPublic: Boolean = false, roomName: String? = null, totalMatches: Int = 5): Result<CreateRoomResponse> =
        withContext(Dispatchers.IO) {
            val reqBody = gson.toJson(CreateRoomRequest(displayName, customActors, clientId, isPublic, roomName, totalMatches)).toRequestBody(jsonMedia)
            val request = Request.Builder()
                .url("$baseUrl/api/rooms")
                .post(reqBody)
                .build()

            executeRequest(request, CreateRoomResponse::class.java)
        }

    suspend fun quickMatch(displayName: String, clientId: String? = null): Result<JoinRoomResponse> =
        withContext(Dispatchers.IO) {
            val reqBody = gson.toJson(JoinRoomRequest("", displayName, clientId)).toRequestBody(jsonMedia)
            val request = Request.Builder()
                .url("$baseUrl/api/rooms/quick-match")
                .post(reqBody)
                .build()

            executeRequest(request, JoinRoomResponse::class.java)
        }

    suspend fun joinRoom(roomCode: String, displayName: String, clientId: String? = null): Result<JoinRoomResponse> =
        withContext(Dispatchers.IO) {
            val reqBody = gson.toJson(JoinRoomRequest(roomCode, displayName, clientId)).toRequestBody(jsonMedia)
            val request = Request.Builder()
                .url("$baseUrl/api/rooms/join")
                .post(reqBody)
                .build()

            executeRequest(request, JoinRoomResponse::class.java)
        }

    suspend fun getRoomStatus(roomCode: String): Result<PublicRoomState> =
        withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url("$baseUrl/api/rooms/$roomCode")
                .get()
                .build()

            executeRequest(request, PublicRoomState::class.java)
        }

    suspend fun toggleReady(roomCode: String, sessionToken: String, ready: Boolean): Result<Unit> =
        withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url("$baseUrl/api/rooms/$roomCode/ready?ready=$ready")
                .header("X-Session-Token", sessionToken)
                .post("".toRequestBody(null))
                .build()

            try {
                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        Result.success(Unit)
                    } else {
                        Result.failure(IOException("Server error: ${response.code}"))
                    }
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun startMatch(roomCode: String, sessionToken: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url("$baseUrl/api/rooms/$roomCode/start")
                .header("X-Session-Token", sessionToken)
                .post("[]".toRequestBody(jsonMedia))
                .build()

            try {
                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        Result.success(Unit)
                    } else {
                        Result.failure(IOException("Server error: ${response.code}"))
                    }
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun leaveRoom(roomCode: String, sessionToken: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url("$baseUrl/api/rooms/$roomCode/leave")
                .header("X-Session-Token", sessionToken)
                .post("".toRequestBody(null))
                .build()

            try {
                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        Result.success(Unit)
                    } else {
                        Result.failure(IOException("Server error: ${response.code}"))
                    }
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun startNextMatch(roomCode: String, sessionToken: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url("$baseUrl/api/rooms/$roomCode/next-match")
                .header("X-Session-Token", sessionToken)
                .post("".toRequestBody(null))
                .build()
            try {
                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) Result.success(Unit)
                    else Result.failure(IOException("Server error: ${response.code}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun addBot(roomCode: String, sessionToken: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url("$baseUrl/api/rooms/$roomCode/add-bot")
                .header("X-Session-Token", sessionToken)
                .post("".toRequestBody(null))
                .build()
            try {
                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) Result.success(Unit)
                    else Result.failure(IOException("Server error: ${response.code}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun removeBot(roomCode: String, sessionToken: String, botId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url("$baseUrl/api/rooms/$roomCode/remove-bot?botId=$botId")
                .header("X-Session-Token", sessionToken)
                .post("".toRequestBody(null))
                .build()
            try {
                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) Result.success(Unit)
                    else Result.failure(IOException("Server error: ${response.code}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun kickPlayer(roomCode: String, sessionToken: String, playerId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url("$baseUrl/api/rooms/$roomCode/kick?playerId=$playerId")
                .header("X-Session-Token", sessionToken)
                .post("".toRequestBody(null))
                .build()
            try {
                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) Result.success(Unit)
                    else Result.failure(IOException("Server error: ${response.code}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun getPublicRooms(): Result<List<PublicRoomSummary>> =
        withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url("$baseUrl/api/rooms/public")
                .get()
                .build()
            try {
                client.newCall(request).execute().use { response ->
                    val body = response.body?.string()
                    if (response.isSuccessful && body != null) {
                        val arr = gson.fromJson(body, Array<PublicRoomSummary>::class.java)
                        Result.success(arr.toList())
                    } else {
                        Result.failure(IOException("HTTP ${response.code}"))
                    }
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun downloadApk(
        downloadUrl: String,
        targetFile: java.io.File,
        onProgress: (Int) -> Unit
    ): Result<java.io.File> = withContext(Dispatchers.IO) {
        val request = Request.Builder().url(downloadUrl).get().build()
        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(IOException("HTTP ${response.code}"))
                }
                val body = response.body ?: return@withContext Result.failure(IOException("Empty response"))
                val total = body.contentLength()
                targetFile.parentFile?.mkdirs()
                body.byteStream().use { input ->
                    targetFile.outputStream().use { output ->
                        val buffer = ByteArray(8192)
                        var downloaded = 0L
                        var read: Int
                        while (input.read(buffer).also { read = it } != -1) {
                            output.write(buffer, 0, read)
                            downloaded += read
                            if (total > 0) {
                                onProgress(((downloaded * 100) / total).toInt().coerceIn(0, 100))
                            }
                        }
                    }
                }
                onProgress(100)
                Result.success(targetFile)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun <T> executeRequest(request: Request, clazz: Class<T>): Result<T> {
        return try {
            val response = client.newCall(request).execute()
            val body = response.body?.string()
            if (response.isSuccessful && body != null) {
                Result.success(gson.fromJson(body, clazz))
            } else {
                Result.failure(IOException("HTTP ${response.code}: $body"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
