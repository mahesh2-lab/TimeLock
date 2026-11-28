package com.heymahesh.timelock.domain.model

import java.time.DayOfWeek

data class AppLimit(
    val packageName: String,
    val appName: String,
    val dailyLimitMin: Int,
    val activeDays: Set<DayOfWeek> = DayOfWeek.entries.toSet(),
    val enabled: Boolean = true,
    val warnEnabled: Boolean = true
)
