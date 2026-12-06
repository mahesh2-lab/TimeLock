package com.heymahesh.timelock.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "timelock_settings")

enum class AppTheme {
    LIGHT, DARK, SYSTEM
}

data class Settings(
    val strictMode: Boolean = false,
    val pinHash: String? = null,
    val resetHour: Int = 0,
    val warn5min: Boolean = true,
    val warn1min: Boolean = true,
    val theme: AppTheme = AppTheme.SYSTEM,
    val onboardingDone: Boolean = false
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val STRICT_MODE = booleanPreferencesKey("strict_mode")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val RESET_HOUR = intPreferencesKey("reset_hour")
        val WARN_5MIN = booleanPreferencesKey("warn_5min")
        val WARN_1MIN = booleanPreferencesKey("warn_1min")
        val THEME = stringPreferencesKey("theme")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
    }

    val settingsFlow: Flow<Settings> = context.dataStore.data.map { prefs ->
        Settings(
            strictMode = prefs[Keys.STRICT_MODE] ?: false,
            pinHash = prefs[Keys.PIN_HASH],
            resetHour = prefs[Keys.RESET_HOUR] ?: 0,
            warn5min = prefs[Keys.WARN_5MIN] ?: true,
            warn1min = prefs[Keys.WARN_1MIN] ?: true,
            theme = try {
                AppTheme.valueOf(prefs[Keys.THEME] ?: AppTheme.SYSTEM.name)
            } catch (_: IllegalArgumentException) {
                AppTheme.SYSTEM
            },
            onboardingDone = prefs[Keys.ONBOARDING_DONE] ?: false
        )
    }

    suspend fun updateStrictMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.STRICT_MODE] = enabled
        }
    }

    suspend fun updatePinHash(pinHash: String?) {
        context.dataStore.edit { prefs ->
            if (pinHash == null) {
                prefs.remove(Keys.PIN_HASH)
            } else {
                prefs[Keys.PIN_HASH] = pinHash
            }
        }
    }

    suspend fun updateResetHour(hour: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.RESET_HOUR] = hour
        }
    }

    suspend fun updateWarn5min(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.WARN_5MIN] = enabled
        }
    }

    suspend fun updateWarn1min(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.WARN_1MIN] = enabled
        }
    }

    suspend fun updateTheme(theme: AppTheme) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME] = theme.name
        }
    }

    suspend fun setOnboardingDone(done: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_DONE] = done
        }
    }
}
