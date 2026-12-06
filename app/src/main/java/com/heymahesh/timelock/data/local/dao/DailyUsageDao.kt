package com.heymahesh.timelock.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.heymahesh.timelock.data.local.entity.DailyUsageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyUsageDao {

    @Query("SELECT * FROM daily_usages WHERE packageName = :packageName AND dateString = :dateString LIMIT 1")
    fun getUsageForPackageAndDate(packageName: String, dateString: String): Flow<DailyUsageEntity?>

    @Query("SELECT * FROM daily_usages WHERE packageName = :packageName AND dateString = :dateString LIMIT 1")
    suspend fun getUsageForPackageAndDateSync(packageName: String, dateString: String): DailyUsageEntity?

    @Query("SELECT * FROM daily_usages WHERE dateString = :dateString")
    fun getAllUsagesForDate(dateString: String): Flow<List<DailyUsageEntity>>

    @Query("SELECT * FROM daily_usages WHERE dateString = :dateString")
    suspend fun getAllUsagesForDateSync(dateString: String): List<DailyUsageEntity>

    @Query("SELECT * FROM daily_usages")
    fun getAllUsages(): Flow<List<DailyUsageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUsage(usage: DailyUsageEntity): Long

    @Transaction
    suspend fun addUsage(packageName: String, dateString: String, addMs: Long): Long {
        val existing = getUsageForPackageAndDateSync(packageName, dateString)
        val currentMs = existing?.usedMs ?: 0L
        return upsertUsage(DailyUsageEntity(packageName, dateString, currentMs + addMs))
    }

    @Query("DELETE FROM daily_usages WHERE packageName = :packageName")
    suspend fun deleteUsagesByPackage(packageName: String): Int

    @Query("DELETE FROM daily_usages WHERE dateString < :cutoffDateString")
    suspend fun deleteUsagesOlderThan(cutoffDateString: String): Int
}
