package com.heymahesh.timelock.service

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.heymahesh.timelock.TimeLockApplication
import com.heymahesh.timelock.data.local.entity.FriendEntity
import com.heymahesh.timelock.data.network.TimeLockApiClient
import com.heymahesh.timelock.data.security.SecureCredentialsManager
import com.heymahesh.timelock.util.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class TimeLockFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        SecureCredentialsManager.savePushToken(this, token)
        CoroutineScope(Dispatchers.IO).launch {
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
            val current = kotlinx.coroutines.runBlocking { app.personalizationDataStore.personalizationFlow.first() }
            if (!current.notifyOnPing) return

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
                CoroutineScope(Dispatchers.IO).launch {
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
                CoroutineScope(Dispatchers.IO).launch {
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
                val appPkg = data["app_package"] ?: ""
                val minutesStr = data["approved_minutes"] ?: data["minutes"] ?: "15"
                val minutes = minutesStr.toIntOrNull() ?: 15
                if (appPkg.isNotBlank()) {
                    CoroutineScope(Dispatchers.IO).launch {
                        val app = TimeLockApplication.instance
                        val existingLimit = app.appLimitRepository.getLimitForPackageSync(appPkg)
                        if (existingLimit != null) {
                            app.appLimitRepository.saveLimit(
                                existingLimit.copy(dailyLimitMin = existingLimit.dailyLimitMin + minutes)
                            )
                        }
                    }
                }
                NotificationHelper.showCustomWarningNotification(
                    context = applicationContext,
                    title = notificationObj?.title ?: "Request Approved! 🎉",
                    message = notificationObj?.body ?: "$partnerName approved $minutes extra minutes for $appPkg.",
                    notificationId = 3005
                )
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
