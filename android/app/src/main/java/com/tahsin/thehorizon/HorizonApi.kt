package com.tahsin.thehorizon

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit

data class Profile(
    val id: String,
    val userId: String,
    val username: String,
    val displayName: String = "",
    val avatarUrl: String = "",
    val bio: String = "",
    val nickname: String = "",
    val location: String = "",
    val relationshipStatus: String = "",
    val coverUrl: String = ""
)

data class FriendRequest(
    val id: Long,
    val requesterId: String,
    val addresseeId: String,
    val status: String
)

private data class AuthSession(
    val userId: String,
    val accessToken: String,
    val refreshToken: String,
    val expiresAt: Long
)

class HorizonApi(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = context.getSharedPreferences("horizon_session", Context.MODE_PRIVATE)
    private val base = BuildConfig.SUPABASE_URL.trimEnd('/')
    private val key = BuildConfig.SUPABASE_PUBLISHABLE_KEY

    suspend fun signUp(email: String, password: String, username: String, displayName: String): Profile? =
        withContext(Dispatchers.IO) {
            require(username.matches(Regex("[A-Za-z0-9_]{3,20}"))) {
                "Username must be 3–20 letters, numbers or underscores."
            }
            val body = JSONObject()
                .put("email", email)
                .put("password", password)
                .put("data", JSONObject()
                    .put("username", username)
                    .put("display_name", displayName.ifBlank { username }))
            val result = request("POST", "/auth/v1/signup", body = body)
            val access = result.optString("access_token")
            val user = result.optJSONObject("user") ?: result
            val userId = user.optString("id")
            if (access.isBlank() || userId.isBlank()) return@withContext null
            saveSession(result)
            loadProfile(userId)
        }

    suspend fun signIn(email: String, password: String): Profile = withContext(Dispatchers.IO) {
        val result = request(
            "POST", "/auth/v1/token?grant_type=password",
            body = JSONObject().put("email", email).put("password", password)
        )
        saveSession(result)
        val userId = result.optJSONObject("user")?.optString("id").orEmpty()
        require(userId.isNotBlank()) { "Login response did not include a user ID." }
        loadProfile(userId)
    }

    suspend fun restoreProfile(): Profile? = withContext(Dispatchers.IO) {
        if (prefs.getString("access_token", null) == null || prefs.getString("refresh_token", null) == null) {
            return@withContext null
        }
        val id = prefs.getString("user_id", null) ?: return@withContext null
        loadProfile(id, currentToken())
    }

    fun signOut() {
        prefs.edit().clear().apply()
    }

    suspend fun getPeople(): List<Profile> = withContext(Dispatchers.IO) {
        val token = currentToken()
        val json = requestArray(

            "/rest/v1/profiles?select=id,user_id,username,display_name,avatar_url,bio,nickname,location,relationship_status,cover_url&order=created_at.desc&limit=100",
            token = token
        )
        buildList {
            for (i in 0 until json.length()) add(json.getJSONObject(i).toProfile())
        }
    }

    suspend fun getProfile(profileId: String): Profile = withContext(Dispatchers.IO) {
        val json = requestArray(
            "/rest/v1/profiles?select=id,user_id,username,display_name,avatar_url,bio,nickname,location,relationship_status,cover_url&id=eq.${enc(profileId)}&limit=1",
            token = currentToken()
        )
        require(json.length() > 0) { "Profile not found." }
        json.getJSONObject(0).toProfile()
    }

    suspend fun updateProfile(
        profileId: String,
        displayName: String,
        bio: String,
        nickname: String,
        location: String,
        relationshipStatus: String
    ) = withContext(Dispatchers.IO) {
        require(displayName.length <= 40) { "Display name must be 40 characters or fewer." }
        require(bio.length <= 160) { "Bio must be 160 characters or fewer." }
        require(nickname.length <= 32) { "Nickname must be 32 characters or fewer." }
        require(location.length <= 80) { "Location must be 80 characters or fewer." }
        require(relationshipStatus.length <= 40) { "Relationship status is too long." }
        request(
            "PATCH",
            "/rest/v1/profiles?id=eq.${enc(profileId)}",
            body = JSONObject()
                .put("display_name", displayName.trim())
                .put("bio", bio.trim())
                .put("nickname", nickname.trim())
                .put("location", location.trim())
                .put("relationship_status", relationshipStatus.trim())
                .put("updated_at", java.time.Instant.now().toString()),
            token = currentToken(),
            prefer = "return=minimal"
        )
    }

    suspend fun getPrivateContact(profileId: String): String = withContext(Dispatchers.IO) {
        val rows = requestArray(
            "/rest/v1/profile_private?select=contact_text&user_id=eq.${enc(profileId)}&limit=1",
            currentToken()
        )
        if (rows.length() == 0) "" else rows.getJSONObject(0).optString("contact_text")
    }

    suspend fun updatePrivateContact(profileId: String, contact: String) = withContext(Dispatchers.IO) {
        require(contact.length <= 120) { "Contact details must be 120 characters or fewer." }
        request(
            "POST",
            "/rest/v1/profile_private?on_conflict=user_id",
            body = JSONObject()
                .put("user_id", profileId)
                .put("contact_text", contact.trim())
                .put("updated_at", java.time.Instant.now().toString()),
            token = currentToken(),
            prefer = "resolution=merge-duplicates,return=minimal"
        )
    }

    suspend fun uploadProfileImage(profileId: String, storageUserId: String, uri: Uri, target: String): String = withContext(Dispatchers.IO) {
        require(target == "avatar" || target == "cover") { "Invalid image target." }
        val resolver = appContext.contentResolver
        val mime = resolver.getType(uri) ?: "image/jpeg"
        require(mime in setOf("image/jpeg", "image/png", "image/webp")) { "Choose a JPG, PNG or WebP image." }
        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IllegalStateException("Could not read the selected image.")
        require(bytes.size <= 5 * 1024 * 1024) { "Image must be 5 MB or smaller." }
        val extension = when (mime) { "image/png" -> "png"; "image/webp" -> "webp"; else -> "jpg" }
        val objectPath = "${storageUserId}/${target}_${System.currentTimeMillis()}.${extension}"
        val token = currentToken()
        val connection = (URL("$base/storage/v1/object/profile-media/$objectPath").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 20000
            readTimeout = 30000
            doOutput = true
            setRequestProperty("apikey", key)
            setRequestProperty("Authorization", "Bearer $token")
            setRequestProperty("Content-Type", mime)
            setRequestProperty("x-upsert", "false")
        }
        try {
            connection.outputStream.use { it.write(bytes) }
            val code = connection.responseCode
            val response = (if (code in 200..299) connection.inputStream else connection.errorStream)
                ?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                val detail = try { JSONObject(response).optString("message") } catch (_: Exception) { response.take(180) }
                throw IllegalStateException(detail.ifBlank { "Image upload failed (HTTP $code)." })
            }
        } finally {
            connection.disconnect()
        }
        val publicUrl = "$base/storage/v1/object/public/profile-media/$objectPath"
        val column = if (target == "avatar") "avatar_url" else "cover_url"
        request(
            "PATCH",
            "/rest/v1/profiles?id=eq.${enc(profileId)}",
            body = JSONObject().put(column, publicUrl).put("updated_at", java.time.Instant.now().toString()),
            token = token,
            prefer = "return=minimal"
        )
        publicUrl
    }

    suspend fun getIncomingRequests(myProfileId: String): List<FriendRequest> = withContext(Dispatchers.IO) {
        val token = currentToken()
        val json = requestArray(

            "/rest/v1/friendships?select=id,requester_id,addressee_id,status&addressee_id=eq.${enc(myProfileId)}&status=eq.pending&order=created_at.desc",
            token = token
        )
        buildList {
            for (i in 0 until json.length()) {
                val o = json.getJSONObject(i)
                add(FriendRequest(o.getLong("id"), o.getString("requester_id"), o.getString("addressee_id"), o.getString("status")))
            }
        }
    }

    suspend fun sendFriendRequest(myProfileId: String, targetProfileId: String) = withContext(Dispatchers.IO) {
        request(
            "POST", "/rest/v1/friendships",
            body = JSONObject()
                .put("requester_id", myProfileId)
                .put("addressee_id", targetProfileId)
                .put("status", "pending"),
            token = currentToken(),
            prefer = "return=minimal"
        )
    }

    suspend fun acceptRequest(requestId: Long, myProfileId: String) = withContext(Dispatchers.IO) {
        request(
            "PATCH",
            "/rest/v1/friendships?id=eq.$requestId&addressee_id=eq.${enc(myProfileId)}&status=eq.pending",
            body = JSONObject().put("status", "accepted").put("updated_at", java.time.Instant.now().toString()),
            token = currentToken(),
            prefer = "return=minimal"
        )
    }

    suspend fun getAcceptedFriends(): List<Profile> = withContext(Dispatchers.IO) {
        val token = currentToken()
        val json = requestArray("/rest/v1/rpc/get_accepted_friends", token)
        buildList {
            for (i in 0 until json.length()) {
                add(json.getJSONObject(i).toProfile())
            }
        }
    }

    data class ChatMessage(
        val id: Long,
        val conversationId: String,
        val senderId: String,
        val body: String,
        val createdAt: String
    )

    suspend fun openConversation(friendId: String): String = withContext(Dispatchers.IO) {
        val token = currentToken()
        val result = request(
            "POST",
            "/rest/v1/rpc/open_direct_conversation",
            body = JSONObject().put("p_other_user_id", friendId),
            token = token
        )
        result.optString("id").ifBlank {
            throw IllegalStateException("Could not open conversation.")
        }
    }

    suspend fun getMessages(conversationId: String): List<ChatMessage> = withContext(Dispatchers.IO) {
        val token = currentToken()
        val json = requestArray(
            "/rest/v1/messages?select=id,conversation_id,sender_id,body,created_at&conversation_id=eq.${enc(conversationId)}&message_type=eq.text&order=created_at.asc&limit=200",
            token
        )
        buildList {
            for (i in 0 until json.length()) {
                val o = json.getJSONObject(i)
                add(
                    ChatMessage(
                        id = o.getLong("id"),
                        conversationId = o.getString("conversation_id"),
                        senderId = o.getString("sender_id"),
                        body = o.optString("body"),
                        createdAt = o.optString("created_at")
                    )
                )
            }
        }
    }

    suspend fun sendMessage(conversationId: String, senderId: String, body: String) = withContext(Dispatchers.IO) {
        require(body.isNotBlank()) { "Message cannot be empty." }
        require(body.length <= 5000) { "Message is too long." }
        request(
            "POST",
            "/rest/v1/messages",
            body = JSONObject()
                .put("conversation_id", conversationId)
                .put("sender_id", senderId)
                .put("message_type", "text")
                .put("body", body.trim()),
            token = currentToken(),
            prefer = "return=minimal"
        )
    }

    class MessageSubscription internal constructor(
        private val socket: WebSocket,
        private val heartbeat: ScheduledExecutorService
    ) {
        fun close() {
            heartbeat.shutdownNow()
            socket.close(1000, "Chat screen closed")
        }
    }

    suspend fun subscribeToMessages(
        conversationId: String,
        onChange: () -> Unit,
        onError: (String) -> Unit
    ): MessageSubscription = withContext(Dispatchers.IO) {
        val token = currentToken()
        val topic = "realtime:conversation-$conversationId"
        val heartbeat = Executors.newSingleThreadScheduledExecutor()
        val client = OkHttpClient.Builder()
            .pingInterval(25, TimeUnit.SECONDS)
            .build()
        val socketUrl = base.replaceFirst("https://", "wss://")
            .replaceFirst("http://", "ws://") +
            "/realtime/v1/websocket?apikey=${enc(key)}&vsn=1.0.0"
        val request = Request.Builder()
            .url(socketUrl)
            .header("Authorization", "Bearer $token")
            .build()
        val socket = client.newWebSocket(request, object : WebSocketListener() {
            private var ref = 1

            override fun onOpen(webSocket: WebSocket, response: Response) {
                val config = JSONObject()
                    .put("broadcast", JSONObject().put("ack", false).put("self", false))
                    .put("presence", JSONObject().put("enabled", false))
                    .put("postgres_changes", JSONArray().put(
                        JSONObject()
                            .put("event", "INSERT")
                            .put("schema", "public")
                            .put("table", "messages")
                            .put("filter", "conversation_id=eq.$conversationId")
                    ))
                    .put("private", false)
                val payload = JSONObject()
                    .put("config", config)
                    .put("access_token", token)
                val joinRef = (ref++).toString()
                webSocket.send(
                    JSONObject()
                        .put("topic", topic)
                        .put("event", "phx_join")
                        .put("payload", payload)
                        .put("ref", joinRef)
                        .put("join_ref", joinRef)
                        .toString()
                )
                heartbeat.scheduleAtFixedRate({
                    val heartbeatRef = (ref++).toString()
                    webSocket.send(
                        JSONObject()
                            .put("topic", "phoenix")
                            .put("event", "heartbeat")
                            .put("payload", JSONObject())
                            .put("ref", heartbeatRef)
                            .toString()
                    )
                }, 20, 20, TimeUnit.SECONDS)
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                try {
                    val event = JSONObject(text)
                    when (event.optString("event")) {
                        "postgres_changes" -> onChange()
                        "phx_error", "phx_close" -> onError("Live message connection closed.")
                        "phx_reply" -> {
                            val payload = event.optJSONObject("payload")
                            if (payload?.optString("status") == "error") {
                                onError(payload.optJSONObject("response")?.toString()
                                    ?: "Realtime subscription was rejected.")
                            }
                        }
                    }
                } catch (_: Exception) {
                    // Ignore malformed frames; the REST refresh remains available.
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                heartbeat.shutdownNow()
                onError(t.message ?: "Live message connection failed.")
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                heartbeat.shutdownNow()
            }
        })
        MessageSubscription(socket, heartbeat)
    }
 private suspend fun loadProfile(id: String, token: String? = null): Profile {
        val auth = token ?: currentToken()
        val arr = requestArray(
            "/rest/v1/profiles?select=id,user_id,username,display_name,avatar_url,bio,nickname,location,relationship_status,cover_url&id=eq.${enc(id)}&limit=1",
            token = auth
        )
        require(arr.length() > 0) {
            "Your account exists, but its profile is not ready yet. Try signing in again in a moment."
        }
        return arr.getJSONObject(0).toProfile()
    }

    suspend fun registerPushToken(userId: String, fcmToken: String) =
        withContext(Dispatchers.IO) {
            require(userId.isNotBlank() && fcmToken.isNotBlank()) {
                "Invalid push token registration."
            }
            request(
                method = "POST",
                path = "/rest/v1/push_tokens?on_conflict=fcm_token",
                body = JSONObject()
                    .put("user_id", userId)
                    .put("fcm_token", fcmToken)
                    .put("platform", "android"),
                token = currentToken(),
                prefer = "resolution=merge-duplicates"
            )
        }

    private suspend fun currentToken(): String {
        val access = prefs.getString("access_token", null)
            ?: throw IllegalStateException("Please sign in again.")
        val expiry = prefs.getLong("expires_at", 0L)
        if (expiry < System.currentTimeMillis() / 1000 + 60) {
            val refresh = prefs.getString("refresh_token", null)
                ?: throw IllegalStateException("Your session expired. Please sign in again.")
            val result = request(
                "POST", "/auth/v1/token?grant_type=refresh_token",
                body = JSONObject().put("refresh_token", refresh)
            )
            saveSession(result)
            return result.optString("access_token").ifBlank {
                throw IllegalStateException("Your session expired. Please sign in again.")
            }
        }
        return access
    }

    private fun saveSession(json: JSONObject) {
        val user = json.optJSONObject("user")
        val access = json.optString("access_token")
        val refresh = json.optString("refresh_token")
        val userId = user?.optString("id").orEmpty()
        require(access.isNotBlank() && refresh.isNotBlank() && userId.isNotBlank()) {
            "No active session. If you just registered, confirm your email and then sign in."
        }
        val expiresIn = json.optLong("expires_in", 3600L)
        prefs.edit()
            .putString("access_token", access)
            .putString("refresh_token", refresh)
            .putString("user_id", userId)
            .putLong("expires_at", System.currentTimeMillis() / 1000 + expiresIn)
            .apply()
    }

    private fun JSONObject.toProfile() = Profile(
        id = getString("id"),
        userId = optString("user_id"),
        username = optString("username"),
        displayName = optString("display_name"),
        avatarUrl = optString("avatar_url"),
        bio = optString("bio"),
        nickname = optString("nickname"),
        location = optString("location"),
        relationshipStatus = optString("relationship_status"),
        coverUrl = optString("cover_url")
    )

    private fun requestArray(path: String, token: String): JSONArray =
        JSONArray(requestRaw("GET", path, null, token, null))

    private fun request(
        method: String,
        path: String,
        body: JSONObject? = null,
        token: String? = null,
        prefer: String? = null
    ): JSONObject {
        val raw = requestRaw(method, path, body, token, prefer)
        return if (raw.isBlank()) JSONObject() else JSONObject(raw)
    }

    private fun requestRaw(
        method: String,
        path: String,
        body: JSONObject?,
        token: String?,
        prefer: String?
    ): String {
        val connection = (URL(base + path).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 15000
            readTimeout = 15000
            setRequestProperty("apikey", key)
            setRequestProperty("Accept", "application/json")
            if (token != null) setRequestProperty("Authorization", "Bearer $token")
            else setRequestProperty("Authorization", "Bearer $key")
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }
            if (prefer != null) setRequestProperty("Prefer", prefer)
        }
        try {
            if (body != null) connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val response = stream?.use { input ->
                BufferedReader(InputStreamReader(input)).readText()
            }.orEmpty()
            if (code !in 200..299) {
                val detail = try {
                    val err = JSONObject(response)
                    err.optString("msg").ifBlank {
                        err.optString("message").ifBlank {
                            err.optString("error_description").ifBlank { err.optString("error") }
                        }
                    }
                } catch (_: Exception) { response.take(220) }
                throw IllegalStateException(detail.ifBlank { "Request failed (HTTP $code)." })
            }
            return response
        } finally {
            connection.disconnect()
        }
    }

    private fun enc(value: String): String = URLEncoder.encode(value, Charsets.UTF_8.name())
}
