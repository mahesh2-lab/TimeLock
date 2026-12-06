package com.heymahesh.timelock.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.heymahesh.timelock.TimeLockApplication
import com.heymahesh.timelock.data.local.entity.TimeRequestEntity
import com.heymahesh.timelock.data.messages.MessagePicker
import com.heymahesh.timelock.data.preferences.Personalization
import com.heymahesh.timelock.domain.model.AppLimit
import com.heymahesh.timelock.domain.model.DailyUsage
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

enum class CardState {
    NORMAL, WARNING, BLOCKED, PAUSED
}

data class AppLimitCardItem(
    val limit: AppLimit,
    val usedMs: Long,
    val state: CardState,
    val warningLine: String? = null
)

data class HomeUiState(
    val greetingText: String = "Hello",
    val personalization: Personalization = Personalization(),
    val items: List<AppLimitCardItem> = emptyList(),
    val limitedAppCount: Int = 0,
    val timeSavedMs: Long = 0L,
    val isStrictMode: Boolean = false,
    val isLoading: Boolean = false,
    val hasPendingRequests: Boolean = false
)

class HomeViewModel : ViewModel() {

    private val appLimitRepo = TimeLockApplication.instance.appLimitRepository
    private val usageRepo = TimeLockApplication.instance.dailyUsageRepository
    private val settingsRepo = TimeLockApplication.instance.settingsRepository
    private val personalizationDataStore = TimeLockApplication.instance.personalizationDataStore

    private val messagePicker = MessagePicker()

    private fun getEffectiveDate(resetHour: Int): LocalDate {
        val now = LocalTime.now()
        val today = LocalDate.now()
        return if (now.hour < resetHour) {
            today.minusDays(1)
        } else {
            today
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<HomeUiState> = combine(
        personalizationDataStore.personalizationFlow,
        settingsRepo.settingsFlow,
        appLimitRepo.getAllLimits()
    ) { personalization, settings, limits ->
        Triple(personalization, settings, limits)
    }.flatMapLatest { (personalization, settings, limits) ->
        val effectiveDate = getEffectiveDate(settings.resetHour)
        val usageFlow = usageRepo.getAllUsagesForDate(effectiveDate)
        val requestFlow = TimeLockApplication.instance.timeRequestRepository.allRequestsFlow

        combine(
            usageFlow,
            requestFlow
        ) { usages: List<DailyUsage>, requests: List<TimeRequestEntity> ->
            val usageMap = usages.associateBy { it.packageName }
            var totalSavedMs = 0L

            val cardItems = limits.map { limit ->
                val usedMs = usageMap[limit.packageName]?.usedMs ?: 0L
                val limitMs = limit.dailyLimitMin * 60 * 1000L
                val remainingMs = (limitMs - usedMs).coerceAtLeast(0L)

                if (limitMs > usedMs) {
                    totalSavedMs += (limitMs - usedMs)
                }

                val warningThresholdMs = (limitMs / 5).coerceAtMost(10 * 60 * 1000L)

                val state = when {
                    !limit.enabled -> CardState.PAUSED
                    usedMs >= limitMs -> CardState.BLOCKED
                    usedMs > 0 && remainingMs <= warningThresholdMs -> CardState.WARNING
                    else -> CardState.NORMAL
                }

                val remainingMin = (remainingMs / (1000 * 60)).toInt()
                val timeText = if (remainingMin > 0) "${remainingMin}m" else "<1m"

                val warningLine = if (state == CardState.WARNING) {
                    messagePicker.pickWarningMessage(personalization, limit.appName, timeText)
                } else null

                AppLimitCardItem(limit, usedMs, state, warningLine)
            }

            val hour = LocalTime.now().hour
            val timeOfDay = when {
                hour < 12 -> "Good morning"
                hour < 17 -> "Good afternoon"
                else -> "Good evening"
            }
            val trimmedName = personalization.userName.trim()
            val greeting = if (trimmedName.isNotBlank()) "$timeOfDay, $trimmedName" else timeOfDay

            val hasPending = requests.any { it.status == "pending" && !it.isSentByMe }

            HomeUiState(
                greetingText = greeting,
                personalization = personalization,
                items = cardItems,
                limitedAppCount = limits.count { it.enabled },
                timeSavedMs = totalSavedMs,
                isStrictMode = settings.strictMode,
                isLoading = false,
                hasPendingRequests = hasPending
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState(isLoading = true)
    )

    fun toggleLimitEnabled(limit: AppLimit, enabled: Boolean) {
        viewModelScope.launch {
            val settings = settingsRepo.settingsFlow.first()
            if (settings.strictMode) return@launch
            appLimitRepo.saveLimit(limit.copy(enabled = enabled))
        }
    }

    fun deleteLimit(packageName: String) {
        viewModelScope.launch {
            val settings = settingsRepo.settingsFlow.first()
            if (settings.strictMode) return@launch
            appLimitRepo.deleteLimit(packageName)
            usageRepo.deleteUsagesForPackage(packageName)
        }
    }
}
