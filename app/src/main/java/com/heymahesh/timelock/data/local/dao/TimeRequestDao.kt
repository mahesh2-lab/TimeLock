package com.heymahesh.timelock.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.heymahesh.timelock.data.local.entity.TimeRequestEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TimeRequestDao {
    @Query("SELECT * FROM time_requests ORDER BY createdAt DESC")
    fun getAllRequests(): Flow<List<TimeRequestEntity>>

    @Query("SELECT * FROM time_requests WHERE status = :status ORDER BY createdAt DESC")
    fun getRequestsByStatus(status: String): Flow<List<TimeRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(request: TimeRequestEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(requests: List<TimeRequestEntity>)

    @Query("DELETE FROM time_requests WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM time_requests")
    suspend fun deleteAll()
}
