package com.heymahesh.timelock

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LimitReachedTest {

    private fun isLimitExceeded(usedMs: Long, limitMin: Int): Boolean {
        val limitMs = limitMin * 60 * 1000L
        return usedMs >= limitMs
    }

    @Test
    fun testLimitReachedLogic() {
        val limitMin = 60 // 1 hour

        assertFalse(isLimitExceeded(usedMs = 59 * 60 * 1000L, limitMin = limitMin))
        assertTrue(isLimitExceeded(usedMs = 60 * 60 * 1000L, limitMin = limitMin))
        assertTrue(isLimitExceeded(usedMs = 61 * 60 * 1000L, limitMin = limitMin))
    }

    @Test
    fun testOneMinuteLimit() {
        val limitMin = 1

        assertFalse(isLimitExceeded(usedMs = 59 * 1000L, limitMin = limitMin))
        assertTrue(isLimitExceeded(usedMs = 60 * 1000L, limitMin = limitMin))
    }
}
