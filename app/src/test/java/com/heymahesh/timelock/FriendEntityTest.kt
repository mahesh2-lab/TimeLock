package com.heymahesh.timelock

import com.heymahesh.timelock.data.local.entity.FriendEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class FriendEntityTest {

    @Test
    fun testFriendEntityCreation() {
        val friend = FriendEntity(
            id = "primary",
            name = "Alex",
            code = "123456",
            deviceId = "dev_123",
            status = "active",
            role = "approver",
            partnerPushTokenInvalid = false
        )

        assertEquals("primary", friend.id)
        assertEquals("Alex", friend.name)
        assertEquals("123456", friend.code)
        assertEquals("dev_123", friend.deviceId)
        assertEquals("active", friend.status)
        assertEquals("approver", friend.role)
        assertFalse(friend.partnerPushTokenInvalid)
    }
}
