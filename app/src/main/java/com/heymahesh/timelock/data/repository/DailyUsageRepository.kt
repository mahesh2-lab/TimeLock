package com.heymahesh.timelock.data.repository

import com.heymahesh.timelock.data.local.dao.DailyUsageDao
import com.heymahesh.timelock.data.local.entity.DailyUsageEntity
import com.heymahesh.timelock.domain.model.DailyUsage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class DailyUsageRepository(
    private val dailyUsageDao: DailyUsageDao
) {
    fun getUsageForPackageAndDate(packageName: String, date: LocalDate): Flow<DailyUsage?> {
        return dailyUsageDao.getUsageForPackageAndDate(packageName, date.toString()).map { entity ->
            entity?.toDomain()
        }
    }

    suspend fun getUsageForPackageAndDateSync(packageName: String, date: LocalDate): DailyUsage? {
        return dailyUsageDao.getUsageForPackageAndDateSync(packageName, date.toString())?.toDomain()
    }

    fun getAllUsagesForDate(date: LocalDate): Flow<List<DailyUsage>> {
        return dailyUsageDao.getAllUsagesForDate(date.toString()).map { list ->
            list.map { it.toDomain() }
        }
    }

    suspend fun getAllUsagesForDateSync(date: LocalDate): List<DailyUsage> {
        return dailyUsageDao.getAllUsagesForDateSync(date.toString()).map { it.toDomain() }
    }

    fun getAllUsages(): Flow<List<DailyUsage>> {
        return dailyUsageDao.getAllUsages().map { list ->
            list.map { it.toDomain() }
        }
    }

    suspend fun saveUsage(usage: DailyUsage) {
        dailyUsageDao.upsertUsage(usage.toEntity())
    }

    suspend fun addUsageMs(packageName: String, date: LocalDate, addMs: Long) {
        dailyUsageDao.addUsage(packageName, date.toString(), addMs)
    }

    suspend fun deleteUsagesForPackage(packageName: String) {
        dailyUsageDao.deleteUsagesByPackage(packageName)
    }

    suspend fun pruneOldUsages(daysToKeep: Long = 30L) {
        val cutoff = LocalDate.now().minusDays(daysToKeep).toString()
        dailyUsageDao.deleteUsagesOlderThan(cutoff)
    }

    private fun DailyUsageEntity.toDomain() = DailyUsage(
        packageName = packageName,
        date = try { LocalDate.parse(dateString) } catch (_: Exception) { LocalDate.now() },
        usedMs = usedMs
    )

    private fun DailyUsage.toEntity() = DailyUsageEntity(
        packageName = packageName,
        dateString = date.toString(),
        usedMs = usedMs
    )
}
