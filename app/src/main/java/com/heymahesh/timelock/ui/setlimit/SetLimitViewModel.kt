package com.heymahesh.timelock.ui.setlimit

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.heymahesh.timelock.TimeLockApplication
import com.heymahesh.timelock.domain.model.AppLimit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.DayOfWeek

data class SetLimitUiState(
    val packageName: String = "",
    val appName: String = "",
    val hours: Int = 1,
    val minutes: Int = 0,
    val activeDays: Set<DayOfWeek> = DayOfWeek.entries.toSet(),
    val warnEnabled: Boolean = true,
    val isEditMode: Boolean = false,
    val isBlockedInStrictMode: Boolean = false,
    val errorMessage: String? = null,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val isLoading: Boolean = true
)

class SetLimitViewModel : ViewModel() {

    private val appLimitRepo = TimeLockApplication.instance.appLimitRepository
    private val usageRepo = TimeLockApplication.instance.dailyUsageRepository
    private val settingsRepo = TimeLockApplication.instance.settingsRepository

    private val _uiState = MutableStateFlow(SetLimitUiState())
    val uiState: StateFlow<SetLimitUiState> = _uiState

    fun initForPackage(packageName: String, context: Context) {
        viewModelScope.launch {
            val appName = try {
                val appInfo = context.packageManager.getApplicationInfo(packageName, 0)
                context.packageManager.getApplicationLabel(appInfo).toString()
            } catch (_: Exception) {
                packageName
            }

            val existingLimit = appLimitRepo.getLimitForPackageSync(packageName)
            val settings = settingsRepo.settingsFlow.first()

            if (existingLimit != null) {
                val totalMin = existingLimit.dailyLimitMin
                val hours = totalMin / 60
                val minutes = totalMin % 60

                // Strict mode locks editing/deleting existing limits
                val isBlocked = settings.strictMode

                _uiState.value = SetLimitUiState(
                    packageName = packageName,
                    appName = appName,
                    hours = hours,
                    minutes = minutes,
                    activeDays = existingLimit.activeDays,
                    warnEnabled = existingLimit.warnEnabled,
                    isEditMode = true,
                    isBlockedInStrictMode = isBlocked,
                    isLoading = false
                )
            } else {
                _uiState.value = SetLimitUiState(
                    packageName = packageName,
                    appName = appName,
                    hours = 1,
                    minutes = 0,
                    isEditMode = false,
                    isBlockedInStrictMode = false,
                    isLoading = false
                )
            }
        }
    }

    fun addMinutes(delta: Int) {
        if (_uiState.value.isBlockedInStrictMode) return
        val currentState = _uiState.value
        val currentTotal = currentState.hours * 60 + currentState.minutes
        val newTotal = (currentTotal + delta).coerceIn(1, 23 * 60 + 59)
        _uiState.value = currentState.copy(
            hours = newTotal / 60,
            minutes = newTotal % 60,
            errorMessage = null
        )
    }

    fun addHours(delta: Int) {
        if (_uiState.value.isBlockedInStrictMode) return
        val currentState = _uiState.value
        val newHours = (currentState.hours + delta).coerceIn(0, 23)
        _uiState.value = currentState.copy(
            hours = newHours,
            errorMessage = null
        )
    }

    fun setPreset(minTotal: Int) {
        if (_uiState.value.isBlockedInStrictMode) return
        _uiState.value = _uiState.value.copy(
            hours = minTotal / 60,
            minutes = minTotal % 60,
            errorMessage = null
        )
    }

    fun toggleDay(day: DayOfWeek) {
        if (_uiState.value.isBlockedInStrictMode) return
        val currentDays = _uiState.value.activeDays.toMutableSet()
        if (currentDays.contains(day)) {
            if (currentDays.size > 1) currentDays.remove(day)
        } else {
            currentDays.add(day)
        }
        _uiState.value = _uiState.value.copy(activeDays = currentDays)
    }

    fun toggleWarnEnabled(enabled: Boolean) {
        if (_uiState.value.isBlockedInStrictMode) return
        _uiState.value = _uiState.value.copy(warnEnabled = enabled)
    }

    fun saveLimit() {
        val currentState = _uiState.value
        if (currentState.isBlockedInStrictMode) return
        val totalMinutes = currentState.hours * 60 + currentState.minutes

        if (totalMinutes < 1) {
            _uiState.value = currentState.copy(errorMessage = "Limit must be at least 1 minute.")
            return
        }

        _uiState.value = currentState.copy(isSaving = true)
        viewModelScope.launch {
            val limit = AppLimit(
                packageName = currentState.packageName,
                appName = currentState.appName,
                dailyLimitMin = totalMinutes,
                activeDays = currentState.activeDays,
                enabled = true,
                warnEnabled = currentState.warnEnabled
            )
            appLimitRepo.saveLimit(limit)
            _uiState.value = currentState.copy(isSaving = false, isSaved = true)
        }
    }

    fun deleteLimit() {
        val currentState = _uiState.value
        if (currentState.isBlockedInStrictMode) return
        val pkg = currentState.packageName
        _uiState.value = currentState.copy(isSaving = true)
        viewModelScope.launch {
            appLimitRepo.deleteLimit(pkg)
            usageRepo.deleteUsagesForPackage(pkg)
            _uiState.value = currentState.copy(isSaving = false, isSaved = true)
        }
    }
}
