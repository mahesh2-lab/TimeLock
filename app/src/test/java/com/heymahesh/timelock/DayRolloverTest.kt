package com.heymahesh.timelock

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class DayRolloverTest {

    private fun getEffectiveDate(nowDate: LocalDate, nowTime: LocalTime, resetHour: Int): LocalDate {
        return if (nowTime.hour < resetHour) {
            nowDate.minusDays(1)
        } else {
            nowDate
        }
    }

    @Test
    fun testMidnightResetAtDefaultHour() {
        val today = LocalDate.of(2026, 11, 25)
        val timeBeforeReset = LocalTime.of(23, 59)
        val timeAfterReset = LocalTime.of(0, 1)

        val effective1 = getEffectiveDate(today, timeBeforeReset, resetHour = 0)
        assertEquals(today, effective1)

        val effective2 = getEffectiveDate(today, timeAfterReset, resetHour = 0)
        assertEquals(today, effective2)
    }

    @Test
    fun testCustomResetHour() {
        val today = LocalDate.of(2026, 11, 25)
        val earlyMorning = LocalTime.of(3, 30) // Before 4:00 AM reset
        val lateMorning = LocalTime.of(5, 0)   // After 4:00 AM reset

        val effectiveEarly = getEffectiveDate(today, earlyMorning, resetHour = 4)
        assertEquals(today.minusDays(1), effectiveEarly)

        val effectiveLate = getEffectiveDate(today, lateMorning, resetHour = 4)
        assertEquals(today, effectiveLate)
    }
}
