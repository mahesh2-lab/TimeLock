package com.heymahesh.timelock.domain.model

import java.time.LocalDate

data class DailyUsage(
    val packageName: String,
    val date: LocalDate,
    val usedMs: Long
)
