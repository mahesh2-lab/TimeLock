package com.heymahesh.timelock.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.heymahesh.timelock.BuildConfig
import com.heymahesh.timelock.TimeLockApplication
import com.heymahesh.timelock.data.messages.MessagePicker
import com.heymahesh.timelock.domain.model.AppLimit
import com.heymahesh.timelock.ui.block.BlockActivity
import com.heymahesh.timelock.util.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.time.LocalDate
import java.time.LocalTime

class TimeLockAccessibilityService : AccessibilityService() {

    @OptIn(ExperimentalCoroutinesApi::class)
    private val serviceDispatcher = Dispatchers.Default.limitedParallelism(1)
    private val serviceScope = CoroutineScope(serviceDispatcher + SupervisorJob())
    private var trackingJob: Job? = null

    private var activePackageName: String? = null
    private var activeLimit: AppLimit? = null
    private var startTimeRealtimeMs: Long = 0L
    private var lastAccruedMs: Long = 0L
    private var sessionUncommittedMs: Long = 0L

    private var warned5minPackage: String? = null
    private var warned1minPackage: String? = null

    private val messagePicker = MessagePicker()

    private val appLimitRepo get() = TimeLockApplication.instance.appLimitRepository
    private val usageRepo get() = TimeLockApplication.instance.dailyUsageRepository
    private val settingsRepo get() = TimeLockApplication.instance.settingsRepository
    private val personalizationDataStore get() = TimeLockApplication.instance.personalizationDataStore

    private val ignoredSystemPackages = setOf(
        "com.android.systemui",
        "com.google.android.inputmethod.latin",
        "android",
        "com.android.inputmethod.latin"
    )

    override fun onServiceConnected() {
        super.onServiceConnected()
        if (BuildConfig.DEBUG) {
            Log.d(TAG, "TimeLockAccessibilityService connected successfully!")
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val packageName = event.packageName?.toString() ?: return

        // Ignore empty, self, or transient system overlays/keyboards
        if (packageName.isBlank() || packageName == applicationContext.packageName) return
        if (ignoredSystemPackages.contains(packageName) || packageName.contains("inputmethod")) {
            return
        }

        if (BuildConfig.DEBUG) {
            Log.d(TAG, "Window changed to: $packageName")
        }

        serviceScope.launch {
            handlePackageChange(packageName)
        }
    }

    private suspend fun handlePackageChange(newPackageName: String) {
        if (activePackageName == newPackageName) {
            return
        }

        flushCurrentUsage()

        // Reset per-app session warning flags
        warned5minPackage = null
        warned1minPackage = null

        val settings = settingsRepo.settingsFlow.first()
        val effectiveDate = getEffectiveDate(settings.resetHour)
        val limit = appLimitRepo.getLimitForPackageSync(newPackageName)

        if (limit != null && limit.enabled && limit.activeDays.contains(effectiveDate.dayOfWeek)) {
            val limitMs = limit.dailyLimitMin * 60 * 1000L
            val currentUsage = usageRepo.getUsageForPackageAndDateSync(newPackageName, effectiveDate)
            val usedMs = currentUsage?.usedMs ?: 0L
            val usedMin = (usedMs / (1000 * 60)).toInt()

            val isExhausted = usedMs >= limitMs || usedMin >= limit.dailyLimitMin || (limitMs - usedMs) < 2000L

            if (BuildConfig.DEBUG) {
                Log.d(TAG, "Tracking $newPackageName: limitMs=$limitMs, usedMs=$usedMs, isExhausted=$isExhausted")
            }

            if (isExhausted) {
                if (BuildConfig.DEBUG) {
                    Log.d(TAG, "Limit reached for $newPackageName! Launching BlockActivity overlay.")
                }
                triggerBlockScreen(newPackageName, limit.appName, usedMs, limitMs)
            } else {
                activePackageName = newPackageName
                activeLimit = limit
                startTimeRealtimeMs = SystemClock.elapsedRealtime()
                lastAccruedMs = 0L
                sessionUncommittedMs = 0L
                startTrackingTicker(newPackageName, limitMs)
            }
        } else {
            activePackageName = null
            activeLimit = null
        }
    }

    private fun startTrackingTicker(packageName: String, limitMs: Long) {
        trackingJob?.cancel()
        trackingJob = serviceScope.launch {
            var initialDbUsageMs = -1L

            while (isActive && activePackageName == packageName) {
                delay(1000)
                if (activePackageName != packageName) break

                val nowRealtime = SystemClock.elapsedRealtime()
                val deltaMs = nowRealtime - startTimeRealtimeMs - lastAccruedMs
                if (deltaMs > 0) {
                    lastAccruedMs += deltaMs
                    sessionUncommittedMs += deltaMs

                    val settings = settingsRepo.settingsFlow.first()
                    val effectiveDate = getEffectiveDate(settings.resetHour)

                    // Fetch base DB usage once per session start or periodic 10s commit
                    if (initialDbUsageMs < 0 || sessionUncommittedMs >= 10000L) {
                        if (sessionUncommittedMs >= 10000L) {
                            usageRepo.addUsageMs(packageName, effectiveDate, sessionUncommittedMs)
                            sessionUncommittedMs = 0L
                        }
                        val baseRecord = usageRepo.getUsageForPackageAndDateSync(packageName, effectiveDate)
                        initialDbUsageMs = baseRecord?.usedMs ?: 0L
                    }

                    val totalUsedMs = initialDbUsageMs + sessionUncommittedMs
                    val totalUsedMin = (totalUsedMs / (1000 * 60)).toInt()

                    val remainingMs = (limitMs - totalUsedMs).coerceAtLeast(0L)
                    val remainingMin = (remainingMs / (1000 * 60)).toInt()

                    val limit = activeLimit
                    if (limit != null && limit.warnEnabled) {
                        if (settings.warn5min && remainingMin <= 5 && remainingMin > 1 && warned5minPackage != packageName) {
                            warned5minPackage = packageName
                            val personalization = personalizationDataStore.personalizationFlow.first()
                            val funnyMsg = messagePicker.pickWarningMessage(personalization, limit.appName, "5m")
                            NotificationHelper.showCustomWarningNotification(applicationContext, "5 minutes remaining", funnyMsg, 2005)
                        }

                        if (settings.warn1min && remainingMs <= 60 * 1000L && remainingMs > 0 && warned1minPackage != packageName) {
                            warned1minPackage = packageName
                            val personalization = personalizationDataStore.personalizationFlow.first()
                            val funnyMsg = messagePicker.pickWarningMessage(personalization, limit.appName, "1m")
                            NotificationHelper.showCustomWarningNotification(applicationContext, "1 minute remaining!", funnyMsg, 2001)
                        }
                    }

                    val isExhausted = totalUsedMs >= limitMs || totalUsedMin >= (activeLimit?.dailyLimitMin ?: 0) || remainingMs < 2000L

                    if (isExhausted) {
                        if (sessionUncommittedMs > 0) {
                            usageRepo.addUsageMs(packageName, effectiveDate, sessionUncommittedMs)
                            sessionUncommittedMs = 0L
                        }
                        if (BuildConfig.DEBUG) {
                            Log.d(TAG, "Limit exceeded mid-session for $packageName! Blocking...")
                        }
                        triggerBlockScreen(packageName, activeLimit?.appName ?: packageName, totalUsedMs, limitMs)
                        activePackageName = null
                        activeLimit = null
                        break
                    }
                }
            }
        }
    }

    private suspend fun flushCurrentUsage() {
        trackingJob?.cancel()
        trackingJob = null

        val currentPkg = activePackageName ?: return
        val nowRealtime = SystemClock.elapsedRealtime()
        val deltaMs = (nowRealtime - startTimeRealtimeMs - lastAccruedMs).coerceAtLeast(0L) + sessionUncommittedMs

        if (deltaMs > 0) {
            val settings = settingsRepo.settingsFlow.first()
            val effectiveDate = getEffectiveDate(settings.resetHour)
            usageRepo.addUsageMs(currentPkg, effectiveDate, deltaMs)
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "Flushed $deltaMs ms for $currentPkg")
            }
        }

        activePackageName = null
        activeLimit = null
        startTimeRealtimeMs = 0L
        lastAccruedMs = 0L
        sessionUncommittedMs = 0L
    }

    private fun triggerBlockScreen(packageName: String, appName: String, usedMs: Long, limitMs: Long) {
        val intent = Intent(this, BlockActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra(BlockActivity.EXTRA_PACKAGE_NAME, packageName)
            putExtra(BlockActivity.EXTRA_APP_NAME, appName)
            putExtra(BlockActivity.EXTRA_USED_MS, usedMs)
            putExtra(BlockActivity.EXTRA_LIMIT_MS, limitMs)
        }
        startActivity(intent)
    }

    private fun getEffectiveDate(resetHour: Int): LocalDate {
        val now = LocalTime.now()
        val today = LocalDate.now()
        return if (now.hour < resetHour) {
            today.minusDays(1)
        } else {
            today
        }
    }

    override fun onInterrupt() {
        runBlocking(serviceDispatcher) {
            flushCurrentUsage()
        }
    }

    override fun onDestroy() {
        runBlocking(serviceDispatcher) {
            flushCurrentUsage()
        }
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val TAG = "TimeLockService"
    }
}
