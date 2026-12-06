package com.heymahesh.timelock.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.heymahesh.timelock.TimeLockApplication
import com.heymahesh.timelock.util.NotificationHelper
import com.heymahesh.timelock.util.PermissionsUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED || intent?.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val pendingResult = goAsync()
            val settingsRepo = TimeLockApplication.instance.settingsRepository

            CoroutineScope(Dispatchers.Default).launch {
                try {
                    val settings = settingsRepo.settingsFlow.first()
                    MidnightResetReceiver.scheduleNextResetAlarm(context, settings.resetHour)

                    if (!PermissionsUtil.isAccessibilityGranted(context)) {
                        NotificationHelper.showMidnightResetNotification(context)
                    }
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
