package com.heymahesh.timelock.data.preferences

enum class MessageTone {
    FUNNY, SWEET, FIRM
}

data class Personalization(
    val userName: String = "",
    val accentColorHex: String = "#8AD5B7",
    val photoUri: String = "",
    val friendName: String = "Your Partner",
    val friendCode: String = "",
    val myCode: String = "",
    val messageTone: MessageTone = MessageTone.FUNNY,
    val notifyOnPing: Boolean = true
)
