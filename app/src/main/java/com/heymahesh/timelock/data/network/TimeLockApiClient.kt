package com.heymahesh.timelock.data.network

import android.content.Context
import com.heymahesh.timelock.data.security.ApprovalVerifier
import com.heymahesh.timelock.data.security.SecureCredentialsManager
import com.heymahesh.timelock.data.security.SignedApprovalData
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class DeviceRegisterResponse(
    val deviceId: String,
    val deviceSecret: String,
    val platform: String,
    val name: String? = null,
    val createdAt: String
)

data class PairingCodeResponse(
    val code: String,
    val role: String,
    val expiresAt: String
)

data class PairRecord(
    val id: String,
    val status: String,
    val role: String,
    val limitedDevice: String,
    val approverDevice: String,
    val partnerDeviceId: String,
    val partnerName: String? = null,
    val partnerPushTokenInvalid: Boolean,
    val createdAt: String,
    val unpairedBy: String?,
    val unpairedAt: String?
)

data class PairEvent(
    val id: String,
    val pairId: String,
    val event: String,
    val actorDeviceId: String?,
    val createdAt: String
)

data class PairStatusResponse(
    val status: String,
    val pair: PairRecord?,
    val events: List<PairEvent>
)

data class UnpairResponse(
    val status: String,
    val pairId: String?,
    val unpairedAt: String?
)

data class RequestRecord(
    val id: String,
    val pairId: String,
    val appPackage: String,
    val minutes: Int,
    val approvedMinutes: Int?,
    val reason: String?,
    val status: String,
    val createdAt: String,
    val decidedAt: String?,
    val expiresAt: String,
    val approval: SignedApprovalData? = null
)

class ApiException(
    val statusCode: Int,
    val errorCode: String,
    val retryAfterSeconds: Int? = null,
    val cooldownUntil: String? = null,
    message: String = "HTTP $statusCode ($errorCode)"
) : Exception(message)

class ServerOfflineException(
    val url: String,
    message: String = "Server is offline or unreachable at $url"
) : Exception(message)

object TimeLockApiClient {

    var baseUrl: String = "https://timelockapi.vercel.app"

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .callTimeout(15, TimeUnit.SECONDS)
        .build()

    private val fastPingClient = OkHttpClient.Builder()
        .connectTimeout(3, TimeUnit.SECONDS)
        .readTimeout(3, TimeUnit.SECONDS)
        .writeTimeout(3, TimeUnit.SECONDS)
        .callTimeout(5, TimeUnit.SECONDS)
        .build()

    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

    suspend fun isServerRunning(): Boolean = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("$baseUrl/health")
                .get()
                .build()
            fastPingClient.newCall(request).execute().use { response ->
                response.isSuccessful || response.code < 500
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            false
        }
    }

    suspend fun getApprovalPublicKey(): Result<String> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("$baseUrl/.well-known/approval-public-key")
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                val responseBody = response.body?.string() ?: ""
                if (response.isSuccessful) {
                    val json = JSONObject(responseBody)
                    val pubKey = json.getString("public_key")
                    Result.success(pubKey)
                } else {
                    Result.failure(parseApiException(response.code, responseBody, response.header("Retry-After")))
                }
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(wrapNetworkException(e))
        }
    }

    suspend fun registerDevice(
        context: Context,
        pushToken: String? = null,
        name: String? = null
    ): Result<DeviceRegisterResponse> = withContext(Dispatchers.IO) {
        try {
            val existingId = SecureCredentialsManager.getDeviceId(context)
            val existingSecret = SecureCredentialsManager.getDeviceSecret(context)

            if (existingId.isNotBlank() && existingSecret.isNotBlank()) {
                val updateRes = updateDeviceMe(context, name = name, pushToken = pushToken)
                if (updateRes.isSuccess) {
                    return@withContext updateRes
                }
            }

            registerDeviceDirectly(context, pushToken, name)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(wrapNetworkException(e))
        }
    }

    private fun registerDeviceDirectly(
        context: Context,
        pushToken: String? = null,
        name: String? = null
    ): Result<DeviceRegisterResponse> {
        return try {
            val storedToken = pushToken ?: SecureCredentialsManager.getPushToken(context)

            val bodyJson = JSONObject().apply {
                if (!storedToken.isNullOrBlank()) {
                    put("push_token", storedToken)
                }
                put("platform", "android")
                if (!name.isNullOrBlank()) {
                    put("name", name.take(100))
                }
            }.toString()

            val request = Request.Builder()
                .url("$baseUrl/devices")
                .post(bodyJson.toRequestBody(JSON_MEDIA_TYPE))
                .build()

            client.newCall(request).execute().use { response ->
                val responseBody = response.body?.string() ?: ""
                if (response.isSuccessful || response.code == 201) {
                    val json = JSONObject(responseBody)
                    val regResponse = DeviceRegisterResponse(
                        deviceId = json.getString("device_id"),
                        deviceSecret = json.getString("device_secret"),
                        platform = json.optString("platform", "android"),
                        name = json.optString("name", "").takeIf { it.isNotBlank() && it != "null" },
                        createdAt = json.optString("created_at", "")
                    )
                    SecureCredentialsManager.saveCredentials(context, regResponse.deviceId, regResponse.deviceSecret)
                    Result.success(regResponse)
                } else {
                    Result.failure(parseApiException(response.code, responseBody, response.header("Retry-After")))
                }
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(wrapNetworkException(e))
        }
    }

    suspend fun updateDeviceMe(
        context: Context,
        name: String? = null,
        pushToken: String? = null
    ): Result<DeviceRegisterResponse> {
        val bodyJson = JSONObject().apply {
            if (!name.isNullOrBlank()) put("name", name.take(100))
            if (!pushToken.isNullOrBlank()) put("push_token", pushToken)
        }.toString()

        return executeAuthenticated(context, "PATCH", "/devices/me", bodyJson) { _, body ->
            val json = JSONObject(body)
            val rawName = if (json.isNull("name")) null else json.optString("name", "").trim()
            val cleanName = if (rawName.isNullOrBlank() || rawName == "null") null else rawName
            DeviceRegisterResponse(
                deviceId = json.getString("device_id"),
                deviceSecret = SecureCredentialsManager.getDeviceSecret(context),
                platform = json.optString("platform", "android"),
                name = cleanName,
                createdAt = json.optString("created_at", "")
            )
        }
    }

    suspend fun createPairingCode(
        context: Context,
        role: String = "limited",
        name: String? = null
    ): Result<PairingCodeResponse> {
        val bodyJson = JSONObject().apply {
            put("role", role)
            if (!name.isNullOrBlank()) put("name", name.take(100))
        }.toString()

        return executeAuthenticated(context, "POST", "/pairing/codes", bodyJson) { _, body ->
            val json = JSONObject(body)
            PairingCodeResponse(
                code = json.getString("code"),
                role = json.getString("role"),
                expiresAt = json.getString("expires_at")
            )
        }
    }

    suspend fun claimPairingCode(
        context: Context,
        code: String,
        name: String? = null
    ): Result<PairRecord> {
        val bodyJson = JSONObject().apply {
            put("code", code.trim())
            if (!name.isNullOrBlank()) put("name", name.take(100))
        }.toString()

        return executeAuthenticated(context, "POST", "/pairing/claim", bodyJson) { _, body ->
            val json = JSONObject(body)
            parsePairRecord(json.getJSONObject("pair"))
        }
    }

    suspend fun getPairStatus(context: Context): Result<PairStatusResponse> {
        return executeAuthenticated(context, "GET", "/pair", null) { _, body ->
            val json = JSONObject(body)
            val status = json.getString("status")
            val pairObj = json.optJSONObject("pair")
            val eventsArr = json.optJSONArray("events") ?: JSONArray()

            val pairRecord = pairObj?.let { parsePairRecord(it) }
            val eventsList = mutableListOf<PairEvent>()
            for (i in 0 until eventsArr.length()) {
                val ev = eventsArr.getJSONObject(i)
                eventsList.add(
                    PairEvent(
                        id = ev.getString("id"),
                        pairId = ev.getString("pair_id"),
                        event = ev.getString("event"),
                        actorDeviceId = ev.optString("actor_device_id", "").ifBlank { null },
                        createdAt = ev.getString("created_at")
                    )
                )
            }

            PairStatusResponse(
                status = status,
                pair = pairRecord,
                events = eventsList
            )
        }
    }

    suspend fun unpair(context: Context): Result<UnpairResponse> {
        return executeAuthenticated(context, "DELETE", "/pair", null) { _, body ->
            val json = JSONObject(body)
            UnpairResponse(
                status = json.getString("status"),
                pairId = json.optString("pair_id", "").ifBlank { null },
                unpairedAt = json.optString("unpaired_at", "").ifBlank { null }
            )
        }
    }

    suspend fun pingPartner(
        context: Context,
        message: String? = null
    ): Result<Boolean> {
        val bodyJson = JSONObject().apply {
            put("type", "ping")
            if (!message.isNullOrBlank()) put("message", message)
        }.toString()

        return executeAuthenticated(context, "POST", "/ping", bodyJson) { _, _ -> true }
    }

    suspend fun createTimeRequest(
        context: Context,
        appPackage: String,
        minutes: Int,
        reason: String? = null
    ): Result<RequestRecord> {
        val bodyJson = JSONObject().apply {
            put("app_package", appPackage.trim())
            put("minutes", minutes)
            if (!reason.isNullOrBlank()) {
                put("reason", reason.trim())
            }
        }.toString()

        return executeAuthenticated(context, "POST", "/requests", bodyJson) { _, body ->
            val json = JSONObject(body)
            parseRequestRecord(json.getJSONObject("request"))
        }
    }

    suspend fun getRequests(
        context: Context,
        statusFilter: String? = null
    ): Result<List<RequestRecord>> {
        val path = if (!statusFilter.isNullOrBlank()) "/requests?status=$statusFilter" else "/requests"
        return executeAuthenticated(context, "GET", path, null) { _, body ->
            val json = JSONObject(body)
            val reqArr = json.getJSONArray("requests")
            val list = mutableListOf<RequestRecord>()
            for (i in 0 until reqArr.length()) {
                list.add(parseRequestRecord(reqArr.getJSONObject(i)))
            }
            list
        }
    }

    suspend fun approveRequest(
        context: Context,
        requestId: String,
        minutes: Int? = null
    ): Result<Pair<RequestRecord, SignedApprovalData?>> {
        val bodyJson = JSONObject().apply {
            if (minutes != null) put("minutes", minutes)
        }.toString()

        return executeAuthenticated(context, "POST", "/requests/$requestId/approve", bodyJson) { _, body ->
            val json = JSONObject(body)
            val reqRecord = parseRequestRecord(json.getJSONObject("request"))
            val approvalObj = json.optJSONObject("approval")
            val approvalData = approvalObj?.let { ApprovalVerifier.parseApprovalData(it) }
            Pair(reqRecord, approvalData)
        }
    }

    suspend fun denyRequest(
        context: Context,
        requestId: String
    ): Result<RequestRecord> {
        val bodyJson = "{}"
        return executeAuthenticated(context, "POST", "/requests/$requestId/deny", bodyJson) { _, body ->
            val json = JSONObject(body)
            parseRequestRecord(json.getJSONObject("request"))
        }
    }

    private suspend fun <T> executeAuthenticated(
        context: Context,
        method: String,
        pathWithQuery: String,
        bodyJson: String? = null,
        mapper: (Int, String) -> T
    ): Result<T> = withContext(Dispatchers.IO) {
        val rawResult = executeAuthenticatedRaw(context, method, pathWithQuery, bodyJson, isRetry = false)
        rawResult.mapCatching { (code, body) -> mapper(code, body) }
    }

    private suspend fun executeAuthenticatedRaw(
        context: Context,
        method: String,
        pathWithQuery: String,
        bodyJson: String?,
        isRetry: Boolean = false
    ): Result<Pair<Int, String>> = withContext(Dispatchers.IO) {
        try {
            var deviceSecret = SecureCredentialsManager.getDeviceSecret(context)
            if (deviceSecret.isBlank()) {
                val regResult = registerDeviceDirectly(context)
                if (regResult.isFailure) {
                    return@withContext Result.failure(regResult.exceptionOrNull() ?: Exception("Device registration failed"))
                }
                deviceSecret = SecureCredentialsManager.getDeviceSecret(context)
            }

            val requestBody: RequestBody? = when {
                bodyJson != null -> bodyJson.toRequestBody(JSON_MEDIA_TYPE)
                method.equals("POST", ignoreCase = true) || method.equals("PUT", ignoreCase = true) ->
                    ByteArray(0).toRequestBody(null)
                else -> null
            }

            val request = Request.Builder()
                .url("$baseUrl$pathWithQuery")
                .method(method.uppercase(), requestBody)
                .addHeader("Authorization", "Bearer $deviceSecret")
                .build()

            client.newCall(request).execute().use { response ->
                val responseBody = response.body?.string() ?: ""

                if (response.code == 401 && !isRetry) {
                    // Clear invalid credentials and attempt one registration retry cleanly
                    SecureCredentialsManager.clearCredentials(context)
                    val storedToken = SecureCredentialsManager.getPushToken(context)
                    val regResult = registerDeviceDirectly(context, pushToken = storedToken)

                    if (regResult.isSuccess) {
                        val newSecret = SecureCredentialsManager.getDeviceSecret(context)
                        val retryRequest = Request.Builder()
                            .url("$baseUrl$pathWithQuery")
                            .method(method.uppercase(), requestBody)
                            .addHeader("Authorization", "Bearer $newSecret")
                            .build()

                        client.newCall(retryRequest).execute().use { retryResp ->
                            val retryBody = retryResp.body?.string() ?: ""
                            return@withContext if (retryResp.isSuccessful) {
                                Result.success(retryResp.code to retryBody)
                            } else {
                                Result.failure(
                                    parseApiException(retryResp.code, retryBody, retryResp.header("Retry-After"))
                                )
                            }
                        }
                    } else {
                        return@withContext Result.failure(
                            parseApiException(response.code, responseBody, response.header("Retry-After"))
                        )
                    }
                }

                if (response.isSuccessful || response.code == 201) {
                    Result.success(response.code to responseBody)
                } else {
                    Result.failure(parseApiException(response.code, responseBody, response.header("Retry-After")))
                }
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(wrapNetworkException(e))
        }
    }

    private fun parsePairRecord(json: JSONObject): PairRecord {
        val rawPartnerName = if (json.isNull("partner_name")) null else json.optString("partner_name", "").trim()
        val cleanPartnerName = if (rawPartnerName.isNullOrBlank() || rawPartnerName == "null" || rawPartnerName == "Friend") null else rawPartnerName

        return PairRecord(
            id = json.getString("id"),
            status = json.getString("status"),
            role = json.optString("role", "limited"),
            limitedDevice = json.optString("limited_device", ""),
            approverDevice = json.optString("approver_device", ""),
            partnerDeviceId = json.optString("partner_device_id", ""),
            partnerName = cleanPartnerName,
            partnerPushTokenInvalid = json.optBoolean("partner_push_token_invalid", false),
            createdAt = json.optString("created_at", ""),
            unpairedBy = json.optString("unpaired_by", "").ifBlank { null },
            unpairedAt = json.optString("unpaired_at", "").ifBlank { null }
        )
    }

    private fun parseRequestRecord(json: JSONObject): RequestRecord {
        val approvalObj = json.optJSONObject("approval")
        val approvalData = approvalObj?.let { ApprovalVerifier.parseApprovalData(it) }

        return RequestRecord(
            id = json.getString("id"),
            pairId = json.getString("pair_id"),
            appPackage = json.getString("app_package"),
            minutes = json.getInt("minutes"),
            approvedMinutes = if (json.has("approved_minutes") && !json.isNull("approved_minutes")) json.getInt("approved_minutes") else null,
            reason = json.optString("reason", "").ifBlank { null },
            status = json.getString("status"),
            createdAt = json.getString("created_at"),
            decidedAt = json.optString("decided_at", "").ifBlank { null },
            expiresAt = json.getString("expires_at"),
            approval = approvalData
        )
    }

    private fun parseApiException(statusCode: Int, responseBody: String, retryAfterHeader: String?): ApiException {
        var errorCode = "http_$statusCode"
        var retryAfterSec: Int? = retryAfterHeader?.toIntOrNull()
        var cooldownUntil: String? = null
        var errorMessage = "HTTP $statusCode ($errorCode)"

        try {
            val json = JSONObject(responseBody)
            if (json.has("error")) errorMessage = json.getString("error")
            if (json.has("code")) errorCode = json.getString("code")
            if (json.has("retry_after_seconds")) retryAfterSec = json.getInt("retry_after_seconds")
            if (json.has("cooldown_until")) cooldownUntil = json.getString("cooldown_until")
        } catch (_: Exception) {
        }

        return ApiException(
            statusCode = statusCode,
            errorCode = errorCode,
            retryAfterSeconds = retryAfterSec,
            cooldownUntil = cooldownUntil,
            message = errorMessage
        )
    }

    private fun wrapNetworkException(e: Exception): Exception {
        return if (e is java.net.ConnectException || e is java.net.SocketTimeoutException || e is java.net.UnknownHostException) {
            ServerOfflineException(baseUrl, "Server is offline or unreachable at $baseUrl")
        } else {
            e
        }
    }
}
