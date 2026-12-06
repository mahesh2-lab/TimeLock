package com.heymahesh.timelock.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class TimeLockDatabase : RoomDatabase() {
    abstract fun appLimitDao(): AppLimitDao
    abstract fun dailyUsageDao(): DailyUsageDao
    abstract fun friendDao(): FriendDao
    abstract fun timeRequestDao(): TimeRequestDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Preserves database tables during schema updates
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Preserves database tables during schema updates
            }
        }
    }
}
