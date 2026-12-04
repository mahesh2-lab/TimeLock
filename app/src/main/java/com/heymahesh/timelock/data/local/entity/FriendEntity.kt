package com.heymahesh.timelock.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "friends")
data class FriendEntity(
    @PrimaryKey val id: String = "primary",
    val name: String,
    val code: String,
    val deviceId: String = "",
    val status: String = "active",
    val role: String = "limited",
    val partnerPushTokenInvalid: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
