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
        val salt = "test_salt_123"
        val hash1 = SecurityUtil.hashPin(pin = pin, customSalt = salt)
        val hash2 = SecurityUtil.hashPin(pin = pin, customSalt = salt)

        assertEquals(hash1, hash2)
        assertNotEquals(pin, hash1)

        assertTrue(SecurityUtil.verifyPin(pin = "1234", storedHash = hash1, customSalt = salt))
        assertFalse(SecurityUtil.verifyPin(pin = "4321", storedHash = hash1, customSalt = salt))
    }

    @Test
    fun testFailClosedWhenEmptyHash() {
        assertFalse(SecurityUtil.verifyPin(pin = "1234", storedHash = ""))
        assertFalse(SecurityUtil.verifyPin(pin = "1234", storedHash = null))
    }
}
