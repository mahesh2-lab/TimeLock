package com.heymahesh.timelock.data.preferences

import android.content.Context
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
        val FRIEND_PHONE = stringPreferencesKey("friend_phone")
        val MESSAGE_TONE = stringPreferencesKey("message_tone")
    }

    val personalizationFlow: Flow<Personalization> = context.personalizationDataStore.data.map { prefs ->
        Personalization(
            userName = prefs[Keys.USER_NAME] ?: "",
            accentColorHex = prefs[Keys.ACCENT_COLOR_HEX] ?: "#8AD5B7",
            photoUri = prefs[Keys.PHOTO_URI] ?: "",
            friendName = prefs[Keys.FRIEND_NAME] ?: "Friend",
            friendPhone = prefs[Keys.FRIEND_PHONE] ?: "",
            messageTone = try {
                MessageTone.valueOf(prefs[Keys.MESSAGE_TONE] ?: MessageTone.FUNNY.name)
            } catch (_: Exception) {
                MessageTone.FUNNY
            }
        )
    }

    suspend fun updatePersonalization(personalization: Personalization) {
        context.personalizationDataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = personalization.userName
            prefs[Keys.ACCENT_COLOR_HEX] = personalization.accentColorHex
            prefs[Keys.PHOTO_URI] = personalization.photoUri
            prefs[Keys.FRIEND_NAME] = personalization.friendName
            prefs[Keys.FRIEND_PHONE] = personalization.friendPhone
            prefs[Keys.MESSAGE_TONE] = personalization.messageTone.name
        }
    }
}
