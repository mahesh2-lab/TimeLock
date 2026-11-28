package com.heymahesh.timelock.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.heymahesh.timelock.data.local.dao.AppLimitDao
import com.heymahesh.timelock.data.local.dao.DailyUsageDao
import com.heymahesh.timelock.data.local.entity.AppLimitEntity
import com.heymahesh.timelock.data.local.entity.DailyUsageEntity

@Database(
    entities = [AppLimitEntity::class, DailyUsageEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class TimeLockDatabase : RoomDatabase() {
    abstract fun appLimitDao(): AppLimitDao
    abstract fun dailyUsageDao(): DailyUsageDao
}
