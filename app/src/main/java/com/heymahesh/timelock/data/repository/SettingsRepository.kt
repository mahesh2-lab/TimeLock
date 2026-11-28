package com.heymahesh.timelock.data.repository

import com.heymahesh.timelock.data.preferences.AppTheme
import com.heymahesh.timelock.data.preferences.Settings
import com.heymahesh.timelock.data.preferences.SettingsDataStore
import kotlinx.coroutines.flow.Flow

class SettingsRepository(
    private val settingsDataStore: SettingsDataStore
) {
    val settingsFlow: Flow<Settings> = settingsDataStore.settingsFlow

    suspend fun updateStrictMode(enabled: Boolean) {
        settingsDataStore.updateStrictMode(enabled)
    }

    suspend fun updatePinHash(pinHash: String?) {
        settingsDataStore.updatePinHash(pinHash)
    }

    suspend fun updateResetHour(hour: Int) {
        settingsDataStore.updateResetHour(hour)
    }

    suspend fun updateWarn5min(enabled: Boolean) {
        settingsDataStore.updateWarn5min(enabled)
    }

    suspend fun updateWarn1min(enabled: Boolean) {
        settingsDataStore.updateWarn1min(enabled)
    }

    suspend fun updateTheme(theme: AppTheme) {
        settingsDataStore.updateTheme(theme)
    }

    suspend fun setOnboardingDone(done: Boolean) {
        settingsDataStore.setOnboardingDone(done)
    }
}
