package com.heymahesh.timelock.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.heymahesh.timelock.TimeLockApplication
import com.heymahesh.timelock.domain.model.AppLimit
import com.heymahesh.timelock.domain.model.DailyUsage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter

enum class StatsTimeFrame {
    TODAY, WEEK, MONTH
}

data class AppUsageStatItem(
    val packageName: String,
    val appName: String,
    val usedMs: Long,
    val limitMin: Int,
    val savedMs: Long,
    val hasLimit: Boolean,
    val isOverLimit: Boolean
)

data class DailyBarData(
    val dayLabel: String,
    val fullDateLabel: String,
    val date: LocalDate,
    val totalUsedMs: Long,
    val isOverLimit: Boolean,
    val isToday: Boolean
)

data class StatsUiState(
    val timeFrame: StatsTimeFrame = StatsTimeFrame.WEEK,
    val items: List<AppUsageStatItem> = emptyList(),
    val weeklyBarData: List<DailyBarData> = emptyList(),
    val streakDays: Int = 0,
    val totalTimeUsedMs: Long = 0L,
    val totalTimeSavedMs: Long = 0L,
    val maxBarMs: Long = 60 * 60 * 1000L,
    val selectedBarDate: LocalDate? = null,
    val isLoading: Boolean = false
)

class StatsViewModel : ViewModel() {

    private val appLimitRepo = TimeLockApplication.instance.appLimitRepository
    private val usageRepo = TimeLockApplication.instance.dailyUsageRepository

    private val selectedTimeFrame = MutableStateFlow(StatsTimeFrame.WEEK)
    private val selectedBarDateState = MutableStateFlow<LocalDate?>(null)

    val uiState: StateFlow<StatsUiState> = combine(
        selectedTimeFrame,
        selectedBarDateState,
        appLimitRepo.getAllLimits(),
        usageRepo.getAllUsages()
    ) { timeFrame, selectedBar, limits, allUsages ->
        val limitMap = limits.associateBy { it.packageName }
        val today = LocalDate.now()

        // Compute 7 days bar chart data (Mon to Sun of current week)
        val startOfWeek = today.minusDays(today.dayOfWeek.ordinal.toLong())
        val weekDays = (0..6).map { startOfWeek.plusDays(it.toLong()) }

        val usagesByDate = allUsages.groupBy { it.date }
        val dateFormatter = DateTimeFormatter.ofPattern("EEEE, MMM d")

        val weeklyBarData = weekDays.map { date ->
            val dayUsages = usagesByDate[date] ?: emptyList()
            val totalMs = dayUsages.sumOf { it.usedMs }
            val overLimit = dayUsages.any { usage ->
                val limit = limitMap[usage.packageName]
                limit != null && limit.enabled && usage.usedMs >= (limit.dailyLimitMin * 60 * 1000L)
            }
            val dayLabel = when (date.dayOfWeek) {
                DayOfWeek.MONDAY -> "M"
                DayOfWeek.TUESDAY -> "T"
                DayOfWeek.WEDNESDAY -> "W"
                DayOfWeek.THURSDAY -> "T"
                DayOfWeek.FRIDAY -> "F"
                DayOfWeek.SATURDAY -> "S"
                DayOfWeek.SUNDAY -> "S"
            }
            DailyBarData(
                dayLabel = dayLabel,
                fullDateLabel = date.format(dateFormatter) + if (date == today) " (Today)" else "",
                date = date,
                totalUsedMs = totalMs,
                isOverLimit = overLimit,
                isToday = date == today
            )
        }

        // Default selected bar to today if none selected
        val activeSelectedBar = selectedBar ?: today

        // Compute streak logic
        val streakDays = calculateStreak(allUsages, limits)

        // Determine active date range for the selected timeframe
        val relevantDates = when (timeFrame) {
            StatsTimeFrame.TODAY -> listOf(today)
            StatsTimeFrame.WEEK -> (0..6).map { startOfWeek.plusDays(it.toLong()) }.filter { !it.isAfter(today) }
            StatsTimeFrame.MONTH -> (0..30).map { today.minusDays(it.toLong()) }
        }

        val relevantUsages = allUsages.filter { it.date in relevantDates }

        val appUsageTotals = relevantUsages.groupBy { it.packageName }.mapValues { entry ->
            entry.value.sumOf { it.usedMs }
        }

        // Calculate actual time saved across active dates in the timeframe
        val activeDatesWithHistory = relevantDates.filter { date ->
            date == today || usagesByDate.containsKey(date)
        }
        val activeDaysCount = activeDatesWithHistory.size.coerceAtLeast(1)

        val enabledLimits = limits.filter { it.enabled }

        val totalTimeSavedMs = enabledLimits.sumOf { limit ->
            val limitMsDaily = limit.dailyLimitMin * 60 * 1000L
            activeDatesWithHistory.sumOf { date ->
                val dayUsage = usagesByDate[date]?.find { it.packageName == limit.packageName }?.usedMs ?: 0L
                (limitMsDaily - dayUsage).coerceAtLeast(0L)
            }
        }

        val allPackageNames = (limits.map { it.packageName } + appUsageTotals.keys).toSet()

        val items = allPackageNames.map { pkg ->
            val limit = limitMap[pkg]
            val totalMs = appUsageTotals[pkg] ?: 0L
            val isEnabled = limit != null && limit.enabled
            val totalLimitMin = if (isEnabled) limit.dailyLimitMin * activeDaysCount else 0
            val totalLimitMs = totalLimitMin * 60 * 1000L

            val savedMs = if (isEnabled && totalLimitMs > 0) {
                (totalLimitMs - totalMs).coerceAtLeast(0L)
            } else 0L

            val isOver = isEnabled && totalLimitMs > 0 && totalMs >= totalLimitMs

            AppUsageStatItem(
                packageName = pkg,
                appName = limit?.appName ?: pkg.substringAfterLast('.'),
                usedMs = totalMs,
                limitMin = totalLimitMin,
                savedMs = savedMs,
                hasLimit = isEnabled,
                isOverLimit = isOver
            )
        }.sortedWith(
            compareByDescending<AppUsageStatItem> { it.hasLimit }
                .thenByDescending { it.usedMs }
                .thenBy { it.appName.lowercase() }
        )

        val totalTimeUsedMs = items.sumOf { it.usedMs }
        val maxBarMs = (weeklyBarData.maxOfOrNull { it.totalUsedMs } ?: 0L).coerceAtLeast(30 * 60 * 1000L)

        StatsUiState(
            timeFrame = timeFrame,
            items = items,
            weeklyBarData = weeklyBarData,
            streakDays = streakDays,
            totalTimeUsedMs = totalTimeUsedMs,
            totalTimeSavedMs = totalTimeSavedMs,
            maxBarMs = maxBarMs,
            selectedBarDate = activeSelectedBar,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StatsUiState(isLoading = true)
    )

    fun setTimeFrame(timeFrame: StatsTimeFrame) {
        selectedTimeFrame.value = timeFrame
    }

    fun selectBarDate(date: LocalDate) {
        selectedBarDateState.value = date
    }

    private fun calculateStreak(allUsages: List<DailyUsage>, limits: List<AppLimit>): Int {
        val enabledLimits = limits.filter { it.enabled }
        if (enabledLimits.isEmpty()) return 0

        val limitMap = enabledLimits.associateBy { it.packageName }
        val usagesByDate = allUsages.groupBy { it.date }
        val today = LocalDate.now()

        // 1. Check today's status
        val todayUsages = usagesByDate[today] ?: emptyList()
        val todayBreached = todayUsages.any { usage ->
            val limit = limitMap[usage.packageName]
            limit != null && usage.usedMs >= (limit.dailyLimitMin * 60 * 1000L)
        }

        // If today breached an app limit, streak is 0 immediately
        if (todayBreached) return 0

        var streak = 1 // Today is clean and active
        var checkDate = today.minusDays(1)

        // 2. Check past days backwards
        while (true) {
            val dayUsages = usagesByDate[checkDate]
            // If no usage data exists for a past date, there was no active tracking on that day -> streak stops
            if (dayUsages.isNullOrEmpty()) {
                break
            }

            val dayBreached = dayUsages.any { usage ->
                val limit = limitMap[usage.packageName]
                limit != null && usage.usedMs >= (limit.dailyLimitMin * 60 * 1000L)
            }

            if (dayBreached) {
                break
            } else {
                streak++
            }

            checkDate = checkDate.minusDays(1)
        }

        return streak
    }
}
