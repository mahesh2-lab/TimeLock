package com.heymahesh.timelock.data.repository

import com.heymahesh.timelock.data.local.dao.FriendDao
import com.heymahesh.timelock.data.local.entity.FriendEntity
import kotlinx.coroutines.flow.Flow

class FriendRepository(private val friendDao: FriendDao) {

    fun getPrimaryFriend(): Flow<FriendEntity?> = friendDao.getPrimaryFriend()

    suspend fun getPrimaryFriendSync(): FriendEntity? = friendDao.getPrimaryFriendSync()

    fun getAllFriends(): Flow<List<FriendEntity>> = friendDao.getAllFriends()

    suspend fun getAllFriendsSync(): List<FriendEntity> = friendDao.getAllFriendsSync()

    suspend fun saveFriend(friend: FriendEntity) {
        friendDao.upsertFriend(friend)
    }

    suspend fun deleteFriend(friend: FriendEntity) {
        friendDao.deleteFriend(friend)
    }

    suspend fun clearFriends() {
        friendDao.deleteAllFriends()
    }
}
