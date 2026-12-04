package com.heymahesh.timelock.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "time_requests")
data class TimeRequestEntity(
    @PrimaryKey val id: String,
    val pairId: String = "",
    val appPackage: String,
    val appName: String = "",
    val minutes: Int,
    val approvedMinutes: Int? = null,
    val reason: String? = null,
    val status: String = "pending", // "pending", "approved", "denied", "expired"
    val isSentByMe: Boolean = false,
    val createdAt: String = "",
    val decidedAt: String? = null
)
