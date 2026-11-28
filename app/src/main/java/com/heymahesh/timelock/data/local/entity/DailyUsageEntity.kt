package com.heymahesh.timelock.data.local.entity

import androidx.room.Entity

@Entity(
    tableName = "daily_usages",
    primaryKeys = ["packageName", "dateString"]
)
data class DailyUsageEntity(
    val packageName: String,
    val dateString: String,
    val usedMs: Long
)
