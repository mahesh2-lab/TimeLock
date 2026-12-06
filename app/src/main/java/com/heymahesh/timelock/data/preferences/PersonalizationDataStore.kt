package com.heymahesh.timelock.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.personalizationDataStore by preferencesDataStore(name = "personalization_settings")

class PersonalizationDataStore(private val context: Context) {

    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val ACCENT_COLOR_HEX = stringPreferencesKey("accent_color_hex")
        val PHOTO_URI = stringPreferencesKey("photo_uri")
        val FRIEND_NAME = stringPreferencesKey("friend_name")
        val FRIEND_CODE = stringPreferencesKey("friend_code")
        val MY_CODE = stringPreferencesKey("my_code")
        val MESSAGE_TONE = stringPreferencesKey("message_tone")
        val NOTIFY_ON_PING = booleanPreferencesKey("notify_on_ping")
    }

    val personalizationFlow: Flow<Personalization> = context.personalizationDataStore.data.map { prefs ->
        val existingMyCode = prefs[Keys.MY_CODE]
        val myCode = if (!existingMyCode.isNullOrBlank()) existingMyCode else generate6DigitCode()
        val rawFriendName = prefs[Keys.FRIEND_NAME] ?: "Your Partner"
        val cleanFriendName = if (rawFriendName.isBlank() || rawFriendName == "null" || rawFriendName == "Friend") "Your Partner" else rawFriendName
        Personalization(
            userName = prefs[Keys.USER_NAME] ?: "",
            accentColorHex = prefs[Keys.ACCENT_COLOR_HEX] ?: "#8AD5B7",
            photoUri = prefs[Keys.PHOTO_URI] ?: "",
            friendName = cleanFriendName,
            friendCode = prefs[Keys.FRIEND_CODE] ?: "",
            myCode = myCode,
            messageTone = try {
                MessageTone.valueOf(prefs[Keys.MESSAGE_TONE] ?: MessageTone.FUNNY.name)
            } catch (_: IllegalArgumentException) {
                MessageTone.FUNNY
            },
            notifyOnPing = prefs[Keys.NOTIFY_ON_PING] ?: true
        )
    }

    suspend fun updatePersonalization(personalization: Personalization) {
        context.personalizationDataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = personalization.userName
            prefs[Keys.ACCENT_COLOR_HEX] = personalization.accentColorHex
            prefs[Keys.PHOTO_URI] = personalization.photoUri
            prefs[Keys.FRIEND_NAME] = personalization.friendName
            prefs[Keys.FRIEND_CODE] = personalization.friendCode
            prefs[Keys.MY_CODE] = personalization.myCode.ifBlank { generate6DigitCode() }
            prefs[Keys.MESSAGE_TONE] = personalization.messageTone.name
            prefs[Keys.NOTIFY_ON_PING] = personalization.notifyOnPing
        }
    }

    private fun generate6DigitCode(): String {
        return (100000..999999).random().toString()
    }
}
