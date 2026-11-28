package com.heymahesh.timelock

import com.heymahesh.timelock.util.SecurityUtil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SecurityUtilTest {

    @Test
    fun testPinHashingAndVerification() {
        val pin = "1234"
        val hash1 = SecurityUtil.hashPin(pin)
        val hash2 = SecurityUtil.hashPin(pin)

        assertEquals(hash1, hash2)
        assertNotEquals(pin, hash1)

        assertTrue(SecurityUtil.verifyPin("1234", hash1))
        assertFalse(SecurityUtil.verifyPin("4321", hash1))
    }
}
