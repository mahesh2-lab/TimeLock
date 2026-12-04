package com.heymahesh.timelock.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.heymahesh.timelock.TimeLockApplication
import com.heymahesh.timelock.data.preferences.AppTheme
import com.heymahesh.timelock.data.preferences.MessageTone
import com.heymahesh.timelock.data.preferences.Personalization
import com.heymahesh.timelock.data.preferences.Settings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import com.heymahesh.timelock.data.local.entity.FriendEntity

class SettingsViewModel : ViewModel() {

    private val settingsRepo = TimeLockApplication.instance.settingsRepository
    private val personalizationDataStore = TimeLockApplication.instance.personalizationDataStore

    val settings: StateFlow<Settings> = settingsRepo.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = Settings()
    )

    val personalization: StateFlow<Personalization> = personalizationDataStore.personalizationFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = Personalization()
    )

    fun toggleStrictMode(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.updateStrictMode(enabled)
        }
    }

    fun updateResetHour(hour: Int) {
        viewModelScope.launch {
            settingsRepo.updateResetHour(hour)
        }
    }

    fun toggleWarn5min(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.updateWarn5min(enabled)
        }
    }

    fun toggleWarn1min(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.updateWarn1min(enabled)
        }
    }

    fun updateTheme(theme: AppTheme) {
        viewModelScope.launch {
            settingsRepo.updateTheme(theme)
        }
    }

    fun updatePersonalization(updated: Personalization) {
        viewModelScope.launch {
            personalizationDataStore.updatePersonalization(updated)
        }
    }

    fun updateUserName(name: String) {
        viewModelScope.launch {
            personalizationDataStore.updatePersonalization(personalization.value.copy(userName = name))
            com.heymahesh.timelock.data.network.TimeLockApiClient.updateDeviceMe(
                TimeLockApplication.instance,
                name = name
            )
        }
    }

    fun updateFriendDetails(name: String, code: String) {
        viewModelScope.launch {
            personalizationDataStore.updatePersonalization(
                personalization.value.copy(friendName = name, friendCode = code)
            )
            if (name.isNotBlank() || code.isNotBlank()) {
                TimeLockApplication.instance.friendRepository.saveFriend(
                    FriendEntity(
                        id = "primary",
                        name = name,
                        code = code
                    )
                )
            } else {
                TimeLockApplication.instance.friendRepository.clearFriends()
            }
        }
    }

    fun updateMessageTone(tone: MessageTone) {
        viewModelScope.launch {
            personalizationDataStore.updatePersonalization(personalization.value.copy(messageTone = tone))
        }
    }
}
