package com.heymahesh.timelock.data.repository

import com.heymahesh.timelock.data.local.dao.TimeRequestDao
import com.heymahesh.timelock.data.local.entity.TimeRequestEntity
import kotlinx.coroutines.flow.Flow

class TimeRequestRepository(private val dao: TimeRequestDao) {
    val allRequestsFlow: Flow<List<TimeRequestEntity>> = dao.getAllRequests()

    fun getRequestsByStatusFlow(status: String): Flow<List<TimeRequestEntity>> = dao.getRequestsByStatus(status)

    suspend fun saveRequest(request: TimeRequestEntity) {
        dao.insertOrUpdate(request)
    }

    suspend fun saveRequests(requests: List<TimeRequestEntity>) {
        dao.insertAll(requests)
    }

    suspend fun clearRequests() {
        dao.deleteAll()
    }
}
