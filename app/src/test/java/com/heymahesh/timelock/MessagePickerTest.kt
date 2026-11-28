package com.heymahesh.timelock

import com.heymahesh.timelock.data.messages.MessagePicker
import com.heymahesh.timelock.data.preferences.MessageTone
import com.heymahesh.timelock.data.preferences.Personalization
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class MessagePickerTest {

    private lateinit var picker: MessagePicker
    private lateinit var personalization: Personalization

    @Before
    fun setUp() {
        picker = MessagePicker()
        personalization = Personalization(
            userName = "Alex",
            friendName = "Mahesh",
            messageTone = MessageTone.FUNNY
        )
    }

    @Test
    fun testPlaceholderReplacement() {
        val raw = "Hey {name}, {time} left on {app}! Contact {friend}."
        val formatted = picker.formatPlaceholders(raw, personalization, appName = "Instagram", timeRemainingText = "5m")

        assertEquals("Hey Alex, 5m left on Instagram! Contact Mahesh.", formatted)
        assertFalse(formatted.contains("{name}"))
        assertFalse(formatted.contains("{app}"))
        assertFalse(formatted.contains("{time}"))
        assertFalse(formatted.contains("{friend}"))
    }

    @Test
    fun testNoConsecutiveRepeatsForWarningMessages() {
        val first = picker.pickWarningMessage(personalization, "TikTok", "5m")
        val second = picker.pickWarningMessage(personalization, "TikTok", "5m")
        val third = picker.pickWarningMessage(personalization, "TikTok", "5m")

        assertNotEquals(first, second)
        assertNotEquals(second, third)
    }

    @Test
    fun testNoConsecutiveRepeatsForBlockMessages() {
        val first = picker.pickBlockMessage(personalization, "YouTube")
        val second = picker.pickBlockMessage(personalization, "YouTube")

        assertNotEquals(first, second)
    }

    @Test
    fun testMemeJokeFormatting() {
        val joke = picker.pickMemeJoke(personalization, "Chrome")
        assertTrue(joke.isNotEmpty())
    }
}
