package com.heymahesh.timelock.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.DayOfWeek

@Entity(tableName = "app_limits")
data class AppLimitEntity(
    @PrimaryKey val packageName: String,
    val appName: String,
    val dailyLimitMin: Int,
    val activeDays: Set<DayOfWeek>,
    val enabled: Boolean,
    val warnEnabled: Boolean
)
