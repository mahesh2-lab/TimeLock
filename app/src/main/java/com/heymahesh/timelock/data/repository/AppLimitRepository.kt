package com.heymahesh.timelock.data.repository

import com.heymahesh.timelock.data.local.dao.AppLimitDao
import com.heymahesh.timelock.data.local.entity.AppLimitEntity
import com.heymahesh.timelock.domain.model.AppLimit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AppLimitRepository(
    private val appLimitDao: AppLimitDao
) {
    fun getAllLimits(): Flow<List<AppLimit>> {
        return appLimitDao.getAllLimits().map { list ->
            list.map { it.toDomain() }
        }
    }

    suspend fun getAllLimitsSync(): List<AppLimit> {
        return appLimitDao.getAllLimitsSync().map { it.toDomain() }
    }

    fun getLimitForPackage(packageName: String): Flow<AppLimit?> {
        return appLimitDao.getLimitForPackage(packageName).map { it?.toDomain() }
    }

    suspend fun getLimitForPackageSync(packageName: String): AppLimit? {
        return appLimitDao.getLimitForPackageSync(packageName)?.toDomain()
    }

    suspend fun saveLimit(limit: AppLimit) {
        appLimitDao.upsertLimit(limit.toEntity())
    }

    suspend fun deleteLimit(packageName: String) {
        appLimitDao.deleteLimitByPackage(packageName)
    }

    private fun AppLimitEntity.toDomain() = AppLimit(
        packageName = packageName,
        appName = appName,
        dailyLimitMin = dailyLimitMin,
        activeDays = activeDays,
        enabled = enabled,
        warnEnabled = warnEnabled
    )

    private fun AppLimit.toEntity() = AppLimitEntity(
        packageName = packageName,
        appName = appName,
        dailyLimitMin = dailyLimitMin,
        activeDays = activeDays,
        enabled = enabled,
        warnEnabled = warnEnabled
    )
}
