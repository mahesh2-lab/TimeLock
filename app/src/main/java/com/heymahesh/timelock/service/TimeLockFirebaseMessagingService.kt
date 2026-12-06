package com.heymahesh.timelock.service

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.heymahesh.timelock.TimeLockApplication
import com.heymahesh.timelock.data.local.entity.FriendEntity
import com.heymahesh.timelock.data.network.TimeLockApiClient
import com.heymahesh.timelock.data.security.ApprovalVerifier
import com.heymahesh.timelock.data.security.SecureCredentialsManager
import com.heymahesh.timelock.util.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

class TimeLockFirebaseMessagingService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        SecureCredentialsManager.savePushToken(this, token)
        serviceScope.launch {
            TimeLockApiClient.updateDeviceMe(applicationContext, pushToken = token)
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val data = message.data
        val notificationObj = message.notification

        val event = data["event"] ?: data["type"] ?: ""
        val partnerName = data["partner_name"]?.takeIf { it.isNotBlank() && it != "null" } ?: "Friend"
        val partnerDeviceId = data["partner_device_id"] ?: ""

        if (event == "ping" || data["type"] == "ping") {
            val app = applicationContext as? TimeLockApplication ?: TimeLockApplication.instance
            serviceScope.launch {
                val current = app.personalizationDataStore.personalizationFlow.first()
                if (!current.notifyOnPing) return@launch

                val pingMessage = data["message"]?.ifBlank { null }
                    ?: notificationObj?.body
                    ?: "$partnerName sent you a ping 👋"
                val title = notificationObj?.title ?: "Ping from $partnerName"

                NotificationHelper.showCustomWarningNotification(
                    context = applicationContext,
                    title = title,
                    message = pingMessage,
                    notificationId = 3004
                )
            }
            return
        }

        if (notificationObj != null && event.isBlank() && data.isEmpty()) {
            NotificationHelper.showCustomWarningNotification(
                context = applicationContext,
                title = notificationObj.title ?: "TimeLock Alert",
                message = notificationObj.body ?: "",
                notificationId = 3000
            )
            return
        }

        when (event) {
            "pair_paired" -> {
                serviceScope.launch {
                    val app = TimeLockApplication.instance
                    val code = partnerDeviceId.take(6)
                    val friendEntity = FriendEntity(
                        id = "primary",
                        name = partnerName,
                        code = code,
                        deviceId = partnerDeviceId,
                        status = "active"
                    )
                    app.friendRepository.saveFriend(friendEntity)
                    val current = app.personalizationDataStore.personalizationFlow.first()
                    app.personalizationDataStore.updatePersonalization(
                        current.copy(friendName = partnerName, friendCode = code)
                    )
                }
                NotificationHelper.showCustomWarningNotification(
                    context = applicationContext,
                    title = notificationObj?.title ?: "Partner Connected!",
                    message = notificationObj?.body ?: "$partnerName is now connected as your accountability partner.",
                    notificationId = 3001
                )
            }
            "pair_unpaired" -> {
                serviceScope.launch {
                    val app = TimeLockApplication.instance
                    app.friendRepository.clearFriends()
                    val current = app.personalizationDataStore.personalizationFlow.first()
                    app.personalizationDataStore.updatePersonalization(
                        current.copy(friendName = "", friendCode = "")
                    )
                }
                NotificationHelper.showCustomWarningNotification(
                    context = applicationContext,
                    title = notificationObj?.title ?: "Partner Disconnected",
                    message = notificationObj?.body ?: "$partnerName has unpaired from TimeLock.",
                    notificationId = 3002
                )
            }
            "request_created" -> {
                val appPackage = data["app_package"] ?: "an app"
                val minutes = data["minutes"] ?: "extra time"
                NotificationHelper.showCustomWarningNotification(
                    context = applicationContext,
                    title = notificationObj?.title ?: "Time Request Received",
                    message = notificationObj?.body ?: "$partnerName requested $minutes min for $appPackage.",
                    notificationId = 3003
                )
            }
            "request_approved" -> {
                serviceScope.launch {
                    try {
                        val appPkg = data["app_package"] ?: ""
                        val minutesStr = data["approved_minutes"] ?: data["minutes"] ?: "15"
                        val minutes = minutesStr.toIntOrNull() ?: 15
                        val context = applicationContext
                        val localDeviceId = SecureCredentialsManager.getDeviceId(context)

                        var pubKey = SecureCredentialsManager.getCachedApprovalPublicKey(context)
                        if (pubKey.isNullOrBlank()) {
                            val keyRes = TimeLockApiClient.getApprovalPublicKey()
                            if (keyRes.isSuccess) {
                                pubKey = keyRes.getOrNull()
                                if (!pubKey.isNullOrBlank()) {
                                    SecureCredentialsManager.saveApprovalPublicKey(context, pubKey)
                                }
                            }
                        }

                        var isVerified = false
                        val payloadJsonStr = data["approval_payload"] ?: data["approval"]
                        if (!payloadJsonStr.isNullOrBlank() && !pubKey.isNullOrBlank()) {
                            try {
                                val jsonObj = org.json.JSONObject(payloadJsonStr)
                                val approvalData = ApprovalVerifier.parseApprovalData(jsonObj)
                                isVerified = ApprovalVerifier.verifyAndConsumeApproval(
                                    context = context,
                                    pemPublicKey = pubKey,
                                    approvalData = approvalData,
                                    localDeviceId = localDeviceId
                                )
                            } catch (e: Exception) {
                                Log.e("FCM", "Failed parsing/verifying push approval payload", e)
                            }
                        } else {
                            // Fetch request from backend to verify signed approval
                            val reqRes = TimeLockApiClient.getRequests(context, statusFilter = "approved")
                            if (reqRes.isSuccess) {
                                val requests = reqRes.getOrDefault(emptyList())
                                val matchedReq = requests.firstOrNull { it.appPackage == appPkg && it.approval != null }
                                if (matchedReq?.approval != null && !pubKey.isNullOrBlank()) {
                                    isVerified = ApprovalVerifier.verifyAndConsumeApproval(
                                        context = context,
                                        pemPublicKey = pubKey,
                                        approvalData = matchedReq.approval,
                                        localDeviceId = localDeviceId
                                    )
                                }
                            }
                        }

                        if (isVerified && appPkg.isNotBlank()) {
                            val app = TimeLockApplication.instance
                            // Store a one-time grant by reducing usedMs for today, rather than permanently mutating dailyLimitMin
                            val deductionMs = minutes * 60 * 1000L
                            val today = LocalDate.now()
                            val currentUsage = app.dailyUsageRepository.getUsageForPackageAndDateSync(appPkg, today)
                            val currentMs = currentUsage?.usedMs ?: 0L
                            val newMs = (currentMs - deductionMs).coerceAtLeast(0L)
                            app.dailyUsageRepository.saveUsage(
                                com.heymahesh.timelock.domain.model.DailyUsage(
                                    packageName = appPkg,
                                    date = today,
                                    usedMs = newMs
                                )
                            )

                            NotificationHelper.showCustomWarningNotification(
                                context = context,
                                title = notificationObj?.title ?: "Request Approved! 🎉",
                                message = notificationObj?.body ?: "$partnerName approved $minutes extra minutes for $appPkg.",
                                notificationId = 3005
                            )
                        } else {
                            Log.w("FCM", "Unverified or replay request_approved push ignored for $appPkg")
                        }
                    } catch (e: Exception) {
                        Log.e("FCM", "Error processing request_approved push", e)
                    }
                }
            }
            "request_denied" -> {
                NotificationHelper.showCustomWarningNotification(
                    context = applicationContext,
                    title = notificationObj?.title ?: "Request Denied",
                    message = notificationObj?.body ?: "$partnerName denied your time request.",
                    notificationId = 3006
                )
            }
        }
    }
}
