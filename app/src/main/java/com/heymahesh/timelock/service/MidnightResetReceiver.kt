package com.heymahesh.timelock.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.heymahesh.timelock.TimeLockApplication
import com.heymahesh.timelock.util.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

class MidnightResetReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val settingsRepo = TimeLockApplication.instance.settingsRepository

        CoroutineScope(Dispatchers.Default).launch {
            val settings = settingsRepo.settingsFlow.first()

            // Notify user that limits have reset
            NotificationHelper.showMidnightResetNotification(context)

            // Schedule next reset alarm
            scheduleNextResetAlarm(context, settings.resetHour)
        }
    }

    companion object {
        fun scheduleNextResetAlarm(context: Context, resetHour: Int) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val intent = Intent(context, MidnightResetReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                1001,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val now = LocalDateTime.now()
            var nextReset = LocalDate.now().atTime(resetHour, 0, 0)
            if (!now.isBefore(nextReset)) {
                nextReset = nextReset.plusDays(1)
            }

            val epochMs = nextReset.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

            try {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    epochMs,
                    pendingIntent
                )
            } catch (_: Exception) {
            }
        }
    }
}
