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

enum class StatsTimeFrame {
    TODAY, WEEK, MONTH
}

data class AppUsageStatItem(
    val packageName: String,
    val appName: String,
    val usedMs: Long,
    val limitMin: Int
)

data class DailyBarData(
    val dayLabel: String,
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
    val maxBarMs: Long = 60 * 60 * 1000L,
    val isLoading: Boolean = false
)

class StatsViewModel : ViewModel() {

    private val appLimitRepo = TimeLockApplication.instance.appLimitRepository
    private val usageRepo = TimeLockApplication.instance.dailyUsageRepository

    private val selectedTimeFrame = MutableStateFlow(StatsTimeFrame.WEEK)

    val uiState: StateFlow<StatsUiState> = combine(
        selectedTimeFrame,
        appLimitRepo.getAllLimits(),
        usageRepo.getAllUsages()
    ) { timeFrame, limits, allUsages ->
        val limitMap = limits.associateBy { it.packageName }
        val today = LocalDate.now()

        // Compute 7 days bar chart data (Mon to Sun of current week)
        val startOfWeek = today.minusDays(today.dayOfWeek.ordinal.toLong())
        val weekDays = (0..6).map { startOfWeek.plusDays(it.toLong()) }

        val usagesByDate = allUsages.groupBy { it.date }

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
                date = date,
                totalUsedMs = totalMs,
                isOverLimit = overLimit,
                isToday = date == today
            )
        }

        // Compute dynamic streak
        val streakDays = calculateStreak(allUsages, limits)

        // Compute current app items for selected time frame
        val relevantUsages = when (timeFrame) {
            StatsTimeFrame.TODAY -> usagesByDate[today] ?: emptyList()
            StatsTimeFrame.WEEK -> allUsages.filter { !it.date.isBefore(startOfWeek) }
            StatsTimeFrame.MONTH -> allUsages.filter { !it.date.isBefore(today.minusDays(30)) }
        }

        val appUsageTotals = relevantUsages.groupBy { it.packageName }.mapValues { entry ->
            entry.value.sumOf { it.usedMs }
        }

        val multiplier = when (timeFrame) {
            StatsTimeFrame.TODAY -> 1
            StatsTimeFrame.WEEK -> 7
            StatsTimeFrame.MONTH -> 30
        }

        val items = appUsageTotals.map { (pkg, totalMs) ->
            val limit = limitMap[pkg]
            AppUsageStatItem(
                packageName = pkg,
                appName = limit?.appName ?: pkg.substringAfterLast('.'),
                usedMs = totalMs,
                limitMin = (limit?.dailyLimitMin ?: 0) * multiplier
            )
        }.sortedByDescending { it.usedMs }

        val maxBarMs = (weeklyBarData.maxOfOrNull { it.totalUsedMs } ?: 0L).coerceAtLeast(30 * 60 * 1000L)

        StatsUiState(
            timeFrame = timeFrame,
            items = items,
            weeklyBarData = weeklyBarData,
            streakDays = streakDays,
            totalTimeUsedMs = items.sumOf { it.usedMs },
            maxBarMs = maxBarMs,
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

    private fun calculateStreak(allUsages: List<DailyUsage>, limits: List<AppLimit>): Int {
        if (limits.isEmpty() || allUsages.isEmpty()) return 0
        val limitMap = limits.associateBy { it.packageName }
        val usagesByDate = allUsages.groupBy { it.date }
        val today = LocalDate.now()

        // Check if today is over limit
        val todayUsages = usagesByDate[today] ?: emptyList()
        val todayOverLimit = todayUsages.any { usage ->
            val limit = limitMap[usage.packageName]
            limit != null && limit.enabled && usage.usedMs >= (limit.dailyLimitMin * 60 * 1000L)
        }

        if (todayOverLimit) return 0

        var streak = 0
        val sortedDates = usagesByDate.keys.filter { !it.isAfter(today) }.sortedDescending()

        for (date in sortedDates) {
            val dayUsages = usagesByDate[date] ?: emptyList()
            val isOver = dayUsages.any { usage ->
                val limit = limitMap[usage.packageName]
                limit != null && limit.enabled && usage.usedMs >= (limit.dailyLimitMin * 60 * 1000L)
            }
            if (isOver) {
                break
            } else if (dayUsages.any { it.usedMs > 0 }) {
                streak++
            }
        }

        return streak
    }
}
