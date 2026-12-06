package com.heymahesh.timelock.ui.pin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.heymahesh.timelock.TimeLockApplication
import com.heymahesh.timelock.util.SecurityUtil
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class PinUiState(
    val title: String = "Enter PIN",
    val pinDigits: String = "",
    val firstPinAttempt: String? = null,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val failedAttempts: Int = 0,
    val lockoutRemainingSec: Int = 0
)

class PinViewModel : ViewModel() {

    private val settingsRepo = TimeLockApplication.instance.settingsRepository

    private val _uiState = MutableStateFlow(PinUiState())
    val uiState: StateFlow<PinUiState> = _uiState

    fun initMode(mode: String) {
        if (mode == "create") {
            _uiState.value = PinUiState(title = "Create a 4-digit PIN")
        } else {
            _uiState.value = PinUiState(title = "Enter your PIN")
        }
    }

    fun onDigitPress(digit: String, mode: String) {
        val currentState = _uiState.value
        if (currentState.lockoutRemainingSec > 0 || currentState.pinDigits.length >= 4) return

        val newDigits = currentState.pinDigits + digit
        _uiState.value = currentState.copy(pinDigits = newDigits, errorMessage = null)

        if (newDigits.length == 4) {
            handlePinSubmitted(newDigits, mode)
        }
    }

    fun onDeletePress() {
        val currentDigits = _uiState.value.pinDigits
        if (currentDigits.isNotEmpty()) {
            _uiState.value = _uiState.value.copy(pinDigits = currentDigits.dropLast(1), errorMessage = null)
        }
    }

    private fun handlePinSubmitted(pin: String, mode: String) {
        viewModelScope.launch {
            val currentState = _uiState.value

            if (mode == "create") {
                if (currentState.firstPinAttempt == null) {
                    // Step 1: store first attempt and ask to confirm
                    _uiState.value = currentState.copy(
                        title = "Confirm your PIN",
                        pinDigits = "",
                        firstPinAttempt = pin,
                        errorMessage = null
                    )
                } else {
                    // Step 2: compare with first attempt
                    if (pin == currentState.firstPinAttempt) {
                        val hashed = SecurityUtil.hashPin(TimeLockApplication.instance, pin)
                        settingsRepo.updatePinHash(hashed)
                        settingsRepo.updateStrictMode(true)
                        _uiState.value = currentState.copy(isSuccess = true)
                    } else {
                        _uiState.value = currentState.copy(
                            title = "Create a 4-digit PIN",
                            pinDigits = "",
                            firstPinAttempt = null,
                            errorMessage = "PINs did not match. Try again."
                        )
                    }
                }
            } else {
                // Verify mode
                val context = TimeLockApplication.instance
                val settings = settingsRepo.settingsFlow.first()
                if (SecurityUtil.isLockedOut(context)) {
                    val remaining = SecurityUtil.getRemainingLockoutSeconds(context).toInt()
                    _uiState.value = currentState.copy(
                        pinDigits = "",
                        lockoutRemainingSec = remaining,
                        errorMessage = "Locked out. Try again in $remaining seconds."
                    )
                    return@launch
                }

                if (SecurityUtil.verifyPin(context, pin, settings.pinHash)) {
                    _uiState.value = currentState.copy(isSuccess = true, failedAttempts = 0)
                } else {
                    val remainingLockout = SecurityUtil.getRemainingLockoutSeconds(context).toInt()
                    if (remainingLockout > 0) {
                        startLockoutTimer(remainingLockout)
                    } else {
                        val failedCount = com.heymahesh.timelock.data.security.SecureCredentialsManager.getFailedAttempts(context)
                        _uiState.value = currentState.copy(
                            pinDigits = "",
                            failedAttempts = failedCount,
                            errorMessage = "Incorrect PIN ($failedCount/5 attempts)"
                        )
                    }
                }
            }
        }
    }

    private fun startLockoutTimer(failedAttempts: Int) {
        viewModelScope.launch {
            for (sec in 30 downTo 1) {
                _uiState.value = _uiState.value.copy(
                    pinDigits = "",
                    failedAttempts = failedAttempts,
                    lockoutRemainingSec = sec,
                    errorMessage = "Too many failed attempts. Wait $sec seconds."
                )
                delay(1000)
            }
            _uiState.value = _uiState.value.copy(
                lockoutRemainingSec = 0,
                failedAttempts = 0,
                errorMessage = null
            )
        }
    }
}
