package com.heymahesh.timelock.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.heymahesh.timelock.data.local.dao.AppLimitDao
import com.heymahesh.timelock.data.local.dao.DailyUsageDao
import com.heymahesh.timelock.data.local.dao.FriendDao
import com.heymahesh.timelock.data.local.dao.TimeRequestDao
import com.heymahesh.timelock.data.local.entity.AppLimitEntity
import com.heymahesh.timelock.data.local.entity.DailyUsageEntity
import com.heymahesh.timelock.data.local.entity.FriendEntity
import com.heymahesh.timelock.data.local.entity.TimeRequestEntity

@Database(
    entities = [AppLimitEntity::class, DailyUsageEntity::class, FriendEntity::class, TimeRequestEntity::class],
    version = 3,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class TimeLockDatabase : RoomDatabase() {
    abstract fun appLimitDao(): AppLimitDao
    abstract fun dailyUsageDao(): DailyUsageDao
    abstract fun friendDao(): FriendDao
    abstract fun timeRequestDao(): TimeRequestDao
}
