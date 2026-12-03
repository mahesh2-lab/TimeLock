package com.heymahesh.timelock.ui.addfriend

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.heymahesh.timelock.data.network.ApiException
import com.heymahesh.timelock.data.network.PairRecord
import com.heymahesh.timelock.data.network.ServerOfflineException
import com.heymahesh.timelock.data.network.TimeLockApiClient
import com.heymahesh.timelock.data.preferences.Personalization
import com.heymahesh.timelock.data.preferences.PersonalizationDataStore
import com.heymahesh.timelock.data.security.SecureCredentialsManager
import com.heymahesh.timelock.util.FriendQrData
import com.heymahesh.timelock.util.QrCodeUtil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AddFriendMode {
    SHARE, CONNECT
}

data class AddFriendUiState(
    val mode: AddFriendMode = AddFriendMode.SHARE,
    val userName: String = "",
    val deviceId: String = "",
    val isServerOnline: Boolean = true,
    val serverErrorMessage: String? = null,
    val generatedPairingCode: String = "",
    val pairingCodeExpiresAt: String = "",
    val qrPayload: String = "",
    val savedFriendName: String = "",
    val savedFriendCode: String = "",
    val isServerPaired: Boolean = false,
    val partnerPushTokenInvalid: Boolean = false,
    val isEditingPartner: Boolean = false,
    val friendCodeInput: String = "",
    val friendNameInput: String = "",
    val friendCodeError: String? = null,
    val shareError: String? = null,
    val isBusy: Boolean = false,
    val isSuccess: Boolean = false,
    val connectedFriend: FriendQrData? = null
) {
    val hasConnectedPartner: Boolean
        get() = isServerPaired || savedFriendCode.isNotBlank() ||
            (savedFriendName.isNotBlank() && savedFriendName != "Friend")
}

class AddFriendViewModel(application: Application) : AndroidViewModel(application) {

    private val dataStore = PersonalizationDataStore(application)

    private val _uiState = MutableStateFlow(AddFriendUiState())
    val uiState: StateFlow<AddFriendUiState> = _uiState.asStateFlow()

    private var currentPersonalization = Personalization()
    private var lastScannedRaw: String? = null

    init {
        viewModelScope.launch {
            checkServerStatus()
            val deviceId = SecureCredentialsManager.getDeviceId(getApplication())
            if (deviceId.isBlank() && _uiState.value.isServerOnline) {
                TimeLockApiClient.registerDevice(getApplication())
            }
            if (_uiState.value.isServerOnline) {
                syncPairStatusFromServer()
            }
        }

        viewModelScope.launch {
            dataStore.personalizationFlow.collectLatest { personalization ->
                currentPersonalization = personalization
                val deviceId = SecureCredentialsManager.getDeviceId(getApplication())
                _uiState.update { state ->
                    val activeCode = state.generatedPairingCode.ifBlank { personalization.myCode }
                    val payload = QrCodeUtil.createFriendPayload(
                        name = personalization.userName,
                        code = activeCode,
                        deviceId = deviceId
                    )
                    state.copy(
                        userName = personalization.userName,
                        deviceId = deviceId,
                        qrPayload = payload,
                        savedFriendName = personalization.friendName,
                        savedFriendCode = personalization.friendCode,
                        friendCodeInput = if (state.isEditingPartner) state.friendCodeInput else "",
                        friendNameInput = if (state.isEditingPartner) state.friendNameInput else ""
                    )
                }
            }
        }
    }

    suspend fun checkServerStatus(): Boolean {
        val running = TimeLockApiClient.isServerRunning()
        _uiState.update {
            it.copy(
                isServerOnline = running,
                serverErrorMessage = if (!running) "Server offline (${TimeLockApiClient.baseUrl}). Using local pairing mode." else null
            )
        }
        return running
    }

    private suspend fun syncPairStatusFromServer() {
        val context = getApplication<Application>()
        val pairResult = TimeLockApiClient.getPairStatus(context)
        pairResult.onSuccess { pairStatus ->
            if (pairStatus.status == "active" && pairStatus.pair != null) {
                val pair = pairStatus.pair
                val partnerName = if (currentPersonalization.friendName != "Friend") currentPersonalization.friendName else "Accountability Partner"
                dataStore.updatePersonalization(
                    currentPersonalization.copy(
                        friendName = partnerName,
                        friendCode = pair.partnerDeviceId.take(6)
                    )
                )
                _uiState.update {
                    it.copy(
                        isServerPaired = true,
                        partnerPushTokenInvalid = pair.partnerPushTokenInvalid,
                        savedFriendName = partnerName,
                        savedFriendCode = pair.partnerDeviceId.take(6)
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isServerPaired = false,
                        partnerPushTokenInvalid = false
                    )
                }
                if (_uiState.value.mode == AddFriendMode.SHARE &&
                    _uiState.value.generatedPairingCode.isBlank()
                ) {
                    generatePairingCode()
                }
            }
        }.onFailure { err ->
            if (err is ServerOfflineException) {
                _uiState.update {
                    it.copy(
                        isServerOnline = false,
                        serverErrorMessage = "Server offline. Using local pairing."
                    )
                }
            }
        }
    }

    fun setMode(mode: AddFriendMode) {
        _uiState.update { it.copy(mode = mode, friendCodeError = null, shareError = null) }
        val state = _uiState.value
        if (mode == AddFriendMode.SHARE &&
            !state.hasConnectedPartner &&
            state.generatedPairingCode.isBlank()
        ) {
            generatePairingCode()
        }
    }

    fun setEditingPartner(editing: Boolean) {
        lastScannedRaw = null
        _uiState.update {
            it.copy(
                isEditingPartner = editing,
                friendCodeInput = "",
                friendNameInput = "",
                friendCodeError = null,
                shareError = null,
                generatedPairingCode = ""
            )
        }
        if (editing && _uiState.value.mode == AddFriendMode.SHARE) {
            generatePairingCode()
        }
    }

    fun updateFriendCodeInput(code: String) {
        val filtered = code.filter { it.isDigit() }.take(6)
        _uiState.update {
            it.copy(
                friendCodeInput = filtered,
                friendCodeError = null
            )
        }
    }

    fun updateFriendNameInput(name: String) {
        _uiState.update { it.copy(friendNameInput = name) }
    }

    fun updateUserData(name: String) {
        viewModelScope.launch {
            dataStore.updatePersonalization(currentPersonalization.copy(userName = name))
        }
    }

    fun generatePairingCode() {
        val currentState = _uiState.value
        if (currentState.isBusy) return

        viewModelScope.launch {
            val serverRunning = checkServerStatus()
            val context = getApplication<Application>()
            val deviceId = SecureCredentialsManager.getDeviceId(context)

            if (!serverRunning) {
                val localCode = currentPersonalization.myCode.ifBlank { (100000..999999).random().toString() }
                val localPayload = QrCodeUtil.createFriendPayload(
                    name = currentPersonalization.userName,
                    code = localCode,
                    deviceId = deviceId
                )
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        generatedPairingCode = localCode,
                        qrPayload = localPayload,
                        shareError = "Server offline (${TimeLockApiClient.baseUrl}). Showing local code."
                    )
                }
                return@launch
            }

            _uiState.update {
                it.copy(
                    isBusy = true,
                    shareError = null
                )
            }

            val result = TimeLockApiClient.createPairingCode(context, role = "limited")
            result.fold(
                onSuccess = { res ->
                    val payload = QrCodeUtil.createFriendPayload(
                        name = currentPersonalization.userName,
                        code = res.code,
                        deviceId = deviceId
                    )
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            generatedPairingCode = res.code,
                            pairingCodeExpiresAt = res.expiresAt,
                            qrPayload = payload
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            shareError = friendlyErrorMessage(err, "Could not generate pairing code.")
                        )
                    }
                }
            )
        }
    }

    fun onQrScanned(qrContent: String) {
        val state = _uiState.value
        if (state.isBusy) return

        val trimmed = qrContent.trim()
        if (trimmed == lastScannedRaw) return
        lastScannedRaw = trimmed

        val parsed = QrCodeUtil.parseFriendQrContent(trimmed)
        if (parsed == null || parsed.code.isBlank()) {
            _uiState.update { it.copy(friendCodeError = "Invalid QR code format.") }
            return
        }

        val friendName = parsed.name.ifBlank {
            state.friendNameInput.trim().ifBlank { "Friend" }
        }

        claimCode(parsed.code, friendName)
    }

    fun onBitmapSelected(bitmap: Bitmap) {
        val decoded = QrCodeUtil.decodeQrBitmap(bitmap)
        if (decoded != null) {
            lastScannedRaw = null
            onQrScanned(decoded)
        } else {
            _uiState.update { it.copy(friendCodeError = "No QR code found in selected image.") }
        }
    }

    fun submitCode() {
        val code = _uiState.value.friendCodeInput.trim()
        if (code.length != 6) {
            _uiState.update { it.copy(friendCodeError = "Please enter a valid 6-digit code.") }
            return
        }

        val friendName = _uiState.value.friendNameInput.trim().ifBlank { "Friend" }
        claimCode(code, friendName)
    }

    private fun claimCode(code: String, friendName: String) {
        viewModelScope.launch {
            val serverRunning = checkServerStatus()
            val context = getApplication<Application>()

            if (!serverRunning) {
                connectLocalFriend(friendName, code)
                return@launch
            }

            _uiState.update {
                it.copy(
                    isBusy = true,
                    friendCodeError = null,
                    friendNameInput = friendName
                )
            }

            val claimResult = TimeLockApiClient.claimPairingCode(context, code)
            claimResult.fold(
                onSuccess = { pairRecord ->
                    completePairing(pairRecord, friendName)
                },
                onFailure = { err ->
                    lastScannedRaw = null
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            friendCodeError = friendlyErrorMessage(err, "Invalid or expired pairing code.")
                        )
                    }
                }
            )
        }
    }

    private fun connectLocalFriend(friendName: String, code: String) {
        viewModelScope.launch {
            dataStore.updatePersonalization(
                currentPersonalization.copy(
                    friendName = friendName,
                    friendCode = code
                )
            )
            _uiState.update {
                it.copy(
                    isSuccess = true,
                    connectedFriend = FriendQrData(name = friendName, code = code),
                    isEditingPartner = false,
                    friendCodeError = null
                )
            }
        }
    }

    private suspend fun completePairing(pairRecord: PairRecord, friendName: String) {
        val cleanName = friendName.ifBlank { "Friend" }
        val code = pairRecord.partnerDeviceId.take(6)

        dataStore.updatePersonalization(
            currentPersonalization.copy(
                friendName = cleanName,
                friendCode = code
            )
        )
        _uiState.update {
            it.copy(
                isBusy = false,
                isServerPaired = true,
                partnerPushTokenInvalid = pairRecord.partnerPushTokenInvalid,
                isSuccess = true,
                connectedFriend = FriendQrData(name = cleanName, code = code),
                isEditingPartner = false,
                generatedPairingCode = "",
                friendCodeError = null,
                shareError = null
            )
        }
    }

    fun disconnectPartner() {
        lastScannedRaw = null
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val context = getApplication<Application>()
            if (_uiState.value.isServerOnline) {
                TimeLockApiClient.unpair(context)
            }
            dataStore.updatePersonalization(
                currentPersonalization.copy(
                    friendName = "Friend",
                    friendCode = ""
                )
            )
            _uiState.update {
                it.copy(
                    isBusy = false,
                    isServerPaired = false,
                    partnerPushTokenInvalid = false,
                    friendCodeInput = "",
                    friendNameInput = "",
                    isEditingPartner = false,
                    friendCodeError = null,
                    shareError = null
                )
            }
            if (_uiState.value.mode == AddFriendMode.SHARE) {
                generatePairingCode()
            }
        }
    }

    fun resetSuccessState() {
        _uiState.update { it.copy(isSuccess = false) }
    }

    private fun friendlyErrorMessage(err: Throwable, fallback: String): String {
        if (err is ServerOfflineException) {
            return "Server is offline. Local pairing mode enabled."
        }
        if (err is ApiException) {
            return when (err.errorCode) {
                "INVALID_PAIRING_CODE" -> "Invalid or expired 6-digit pairing code."
                "ALREADY_PAIRED" -> "One of the devices already belongs to an active pair."
                "RATE_LIMITED" -> {
                    val retrySec = err.retryAfterSeconds ?: 60
                    "Too many attempts. Retry in $retrySec seconds."
                }
                "UNPAIR_COOLDOWN" -> {
                    val retrySec = err.retryAfterSeconds ?: 900
                    "Unpair cooldown in effect. Retry in ${retrySec / 60} minutes."
                }
                else -> err.message ?: fallback
            }
        }
        return err.message ?: fallback
    }
}
