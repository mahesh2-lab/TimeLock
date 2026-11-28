package com.heymahesh.timelock.data.messages

import com.heymahesh.timelock.data.preferences.Personalization

class MessagePicker {

    private var lastWarningId: String? = null
    private var lastBlockId: String? = null
    private var lastMemeIndex: Int = -1

    fun pickWarningMessage(
        personalization: Personalization,
        appName: String,
        timeRemainingText: String
    ): String {
        val pool = MessagePool.WARNING_MESSAGES.filter {
            it.tone == personalization.messageTone
        }.ifEmpty { MessagePool.WARNING_MESSAGES }

        val candidatePool = if (pool.size > 1) {
            pool.filter { it.id != lastWarningId }
        } else pool

        val selected = candidatePool.random()
        lastWarningId = selected.id

        return formatPlaceholders(selected.text, personalization, appName, timeRemainingText)
    }

    fun pickBlockMessage(
        personalization: Personalization,
        appName: String
    ): String {
        val pool = MessagePool.BLOCK_MESSAGES.filter {
            it.tone == personalization.messageTone
        }.ifEmpty { MessagePool.BLOCK_MESSAGES }

        val candidatePool = if (pool.size > 1) {
            pool.filter { it.id != lastBlockId }
        } else pool

        val selected = candidatePool.random()
        lastBlockId = selected.id

        return formatPlaceholders(selected.text, personalization, appName)
    }

    fun pickMemeJoke(
        personalization: Personalization,
        appName: String
    ): String {
        val jokes = MessagePool.MEME_JOKES
        if (jokes.isEmpty()) return "Taking a healthy break! 🌟"

        var index = (jokes.indices).random()
        if (jokes.size > 1 && index == lastMemeIndex) {
            index = (index + 1) % jokes.size
        }
        lastMemeIndex = index

        return formatPlaceholders(jokes[index], personalization, appName)
    }

    fun formatPlaceholders(
        rawText: String,
        personalization: Personalization,
        appName: String = "",
        timeRemainingText: String = ""
    ): String {
        val name = personalization.userName.trim().ifBlank { "there" }
        val friend = personalization.friendName.trim().ifBlank { "Friend" }

        return rawText
            .replace("{name}", name)
            .replace("{app}", appName)
            .replace("{time}", timeRemainingText)
            .replace("{friend}", friend)
    }
}
