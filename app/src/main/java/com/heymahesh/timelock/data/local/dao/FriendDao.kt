package com.heymahesh.timelock.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.heymahesh.timelock.data.local.entity.FriendEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FriendDao {

    @Query("SELECT * FROM friends")
    fun getAllFriends(): Flow<List<FriendEntity>>

    @Query("SELECT * FROM friends")
    suspend fun getAllFriendsSync(): List<FriendEntity>

    @Query("SELECT * FROM friends WHERE id = 'primary' LIMIT 1")
    fun getPrimaryFriend(): Flow<FriendEntity?>

    @Query("SELECT * FROM friends WHERE id = 'primary' LIMIT 1")
    suspend fun getPrimaryFriendSync(): FriendEntity?

    @Query("SELECT * FROM friends WHERE id = :id LIMIT 1")
    suspend fun getFriendByIdSync(id: String): FriendEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFriend(friend: FriendEntity): Long

    @Delete
    suspend fun deleteFriend(friend: FriendEntity): Int

    @Query("DELETE FROM friends")
    suspend fun deleteAllFriends(): Int
}
