package com.heymahesh.timelock.ui.addfriend

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.heymahesh.timelock.TimeLockApplication
import com.heymahesh.timelock.data.local.entity.FriendEntity
import com.heymahesh.timelock.data.network.ApiException
import com.heymahesh.timelock.data.network.PairRecord
import com.heymahesh.timelock.data.network.RequestRecord
import com.heymahesh.timelock.data.network.ServerOfflineException
import com.heymahesh.timelock.data.network.TimeLockApiClient
import com.heymahesh.timelock.data.preferences.Personalization
import com.heymahesh.timelock.data.preferences.PersonalizationDataStore
import com.heymahesh.timelock.data.security.SecureCredentialsManager
import com.heymahesh.timelock.util.FriendQrData
import com.heymahesh.timelock.util.QrCodeUtil
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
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
    val isInitializing: Boolean = true,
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
    val friendCodeError: String? = null,
    val shareError: String? = null,
    val isBusy: Boolean = false,
    val isSuccess: Boolean = false,
    val connectedFriend: FriendQrData? = null,
    val pendingRequests: List<RequestRecord> = emptyList(),
    val totalRequestsCount: Int = 0,
    val totalMinutesRequested: Int = 0,
    val timesHelped: Int = 0,
    val totalMinutesGranted: Int = 0,
    val requestsHandled: Int = 0,
    val requestsDenied: Int = 0,
    val notifyOnPing: Boolean = true
) {
    val hasConnectedPartner: Boolean
        get() = isServerPaired || savedFriendCode.isNotBlank()
}

class AddFriendViewModel(application: Application) : AndroidViewModel(application) {

    private val dataStore = PersonalizationDataStore(application)
    private val friendRepository = TimeLockApplication.instance.friendRepository
    private val timeRequestRepository = TimeLockApplication.instance.timeRequestRepository

    private val _uiState = MutableStateFlow(AddFriendUiState())
    val uiState: StateFlow<AddFriendUiState> = _uiState.asStateFlow()

    private var currentPersonalization = Personalization()
    private var lastScannedRaw: String? = null
    private var pollJob: Job? = null

    init {
        viewModelScope.launch {
            timeRequestRepository.allRequestsFlow.collectLatest { entities ->
                val records = entities.map { entity ->
                    RequestRecord(
                        id = entity.id,
                        pairId = entity.pairId,
                        appPackage = entity.appPackage,
                        minutes = entity.minutes,
                        approvedMinutes = entity.approvedMinutes,
                        reason = entity.reason,
                        status = entity.status,
                        createdAt = entity.createdAt,
                        decidedAt = entity.decidedAt,
                        expiresAt = ""
                    )
                }
                val pending = records.filter { it.status == "pending" }
                val totalCount = records.size
                val totalMinReq = records.sumOf { it.minutes }
                val helped = records.count { it.status == "approved" }
                val minutesGranted = records.filter { it.status == "approved" }.sumOf { it.approvedMinutes ?: it.minutes }
                val deniedCount = records.count { it.status == "denied" }
                val handled = records.count { it.status == "approved" || it.status == "denied" }

                _uiState.update {
                    it.copy(
                        pendingRequests = pending,
                        totalRequestsCount = totalCount,
                        totalMinutesRequested = totalMinReq,
                        timesHelped = helped,
                        totalMinutesGranted = minutesGranted,
                        requestsDenied = deniedCount,
                        requestsHandled = handled
                    )
                }
            }
        }
        viewModelScope.launch {
            friendRepository.getPrimaryFriend().collectLatest { localFriend ->
                if (localFriend != null && localFriend.status == "active") {
                    _uiState.update { state ->
                        state.copy(
                            savedFriendName = localFriend.name,
                            savedFriendCode = localFriend.code,
                            isServerPaired = true,
                            isEditingPartner = false,
                            partnerPushTokenInvalid = localFriend.partnerPushTokenInvalid,
                            isInitializing = false
                        )
                    }
                } else {
                    val wasPaired = _uiState.value.isServerPaired
                    _uiState.update { state ->
                        state.copy(
                            savedFriendName = "",
                            savedFriendCode = "",
                            isServerPaired = false,
                            isEditingPartner = false,
                            isInitializing = false
                        )
                    }
                    if (wasPaired) {
                        if (_uiState.value.mode == AddFriendMode.SHARE) {
                            generatePairingCode()
                        }
                        startPairStatusPolling()
                    }
                }
            }
        }

        viewModelScope.launch {
            checkServerStatus()
            val deviceId = SecureCredentialsManager.getDeviceId(getApplication())
            if (deviceId.isBlank() && _uiState.value.isServerOnline) {
                TimeLockApiClient.registerDevice(getApplication())
            }
            if (_uiState.value.isServerOnline) {
                syncPairStatusFromServer()
                if (!_uiState.value.isServerPaired) {
                    startPairStatusPolling()
                }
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
                        notifyOnPing = personalization.notifyOnPing,
                        friendCodeInput = if (state.isEditingPartner) state.friendCodeInput else ""
                    )
                }
            }
        }
    }

    private fun startPairStatusPolling() {
        if (pollJob?.isActive == true) return
        pollJob = viewModelScope.launch {
            while (isActive) {
                delay(2000)
                if (_uiState.value.isServerOnline && !_uiState.value.isServerPaired) {
                    syncPairStatusFromServer()
                } else if (_uiState.value.isServerPaired) {
                    break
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
            val wasPaired = _uiState.value.isServerPaired
            if (pairStatus.status == "active" && pairStatus.pair != null) {
                val pair = pairStatus.pair
                val rawPartnerName = pair.partnerName?.trim()
                val partnerName = if (rawPartnerName.isNullOrBlank() || rawPartnerName == "null" || rawPartnerName == "Friend") {
                    if (currentPersonalization.friendName.isNotBlank() && currentPersonalization.friendName != "null" && currentPersonalization.friendName != "Friend") {
                        currentPersonalization.friendName
                    } else {
                        "Your Partner"
                    }
                } else {
                    rawPartnerName
                }
                val partnerCode = pair.partnerDeviceId.take(6)
                dataStore.updatePersonalization(
                    currentPersonalization.copy(
                        friendName = partnerName,
                        friendCode = partnerCode
                    )
                )
                friendRepository.saveFriend(
                    FriendEntity(
                        id = "primary",
                        name = partnerName,
                        code = partnerCode,
                        deviceId = pair.partnerDeviceId,
                        status = pair.status,
                        role = pair.role,
                        partnerPushTokenInvalid = pair.partnerPushTokenInvalid
                    )
                )
                pollJob?.cancel()
                pollJob = null
                _uiState.update {
                    it.copy(
                        isServerPaired = true,
                        isEditingPartner = false,
                        partnerPushTokenInvalid = pair.partnerPushTokenInvalid,
                        savedFriendName = partnerName,
                        savedFriendCode = partnerCode,
                        isSuccess = if (!wasPaired) true else it.isSuccess,
                        connectedFriend = if (!wasPaired) FriendQrData(name = partnerName, code = partnerCode, deviceId = pair.partnerDeviceId) else it.connectedFriend,
                        generatedPairingCode = ""
                    )
                }
                fetchPendingRequests()
            } else {
                dataStore.updatePersonalization(
                    currentPersonalization.copy(
                        friendName = "",
                        friendCode = ""
                    )
                )
                friendRepository.clearFriends()
                _uiState.update {
                    it.copy(
                        isServerPaired = false,
                        savedFriendName = "",
                        savedFriendCode = "",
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
        if (!state.isServerPaired && state.isServerOnline) {
            startPairStatusPolling()
        }
    }

    fun setEditingPartner(editing: Boolean) {
        lastScannedRaw = null
        _uiState.update {
            it.copy(
                isEditingPartner = editing,
                friendCodeInput = "",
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

    fun pingPartner() {
        pingPartnerWithMessage(null)
    }

    fun pingPartnerWithMessage(customMessage: String? = null) {
        val partnerName = _uiState.value.savedFriendName.ifBlank { "Partner" }
        viewModelScope.launch {
            val context = getApplication<Application>()
            val textToSend = customMessage ?: "Ping from ${currentPersonalization.userName.ifBlank { "your friend" }}!"
            val res = TimeLockApiClient.pingPartner(context, message = textToSend)
            val msg = if (res.isSuccess) {
                if (!customMessage.isNullOrBlank()) "Sent \"$customMessage\" to $partnerName!" else "Ping sent to $partnerName!"
            } else {
                "Could not send ping to server."
            }
            _uiState.update {
                it.copy(shareError = msg)
            }
        }
    }

    fun toggleNotifyOnPing(enabled: Boolean) {
        viewModelScope.launch {
            dataStore.updatePersonalization(currentPersonalization.copy(notifyOnPing = enabled))
        }
    }

    fun fetchPendingRequests() {
        viewModelScope.launch {
            if (!_uiState.value.isServerOnline) return@launch
            val context = getApplication<Application>()
            val res = TimeLockApiClient.getRequests(context)
            res.onSuccess { list ->
                val entities = list.map { req ->
                    com.heymahesh.timelock.data.local.entity.TimeRequestEntity(
                        id = req.id,
                        pairId = req.pairId,
                        appPackage = req.appPackage,
                        appName = "",
                        minutes = req.minutes,
                        approvedMinutes = req.approvedMinutes,
                        reason = req.reason,
                        status = req.status,
                        isSentByMe = false,
                        createdAt = req.createdAt,
                        decidedAt = req.decidedAt
                    )
                }
                timeRequestRepository.saveRequests(entities)
            }
        }
    }

    fun approveTimeRequest(requestId: String, minutes: Int? = null) {
        viewModelScope.launch {
            val context = getApplication<Application>()
            val res = TimeLockApiClient.approveRequest(context, requestId = requestId, minutes = minutes)
            res.fold(
                onSuccess = { (reqRecord, _) ->
                    val approvedMin = minutes ?: reqRecord.minutes
                    val entity = com.heymahesh.timelock.data.local.entity.TimeRequestEntity(
                        id = reqRecord.id,
                        pairId = reqRecord.pairId,
                        appPackage = reqRecord.appPackage,
                        minutes = reqRecord.minutes,
                        approvedMinutes = approvedMin,
                        reason = reqRecord.reason,
                        status = "approved",
                        createdAt = reqRecord.createdAt,
                        decidedAt = reqRecord.decidedAt ?: java.time.Instant.now().toString()
                    )
                    timeRequestRepository.saveRequest(entity)

                    // Apply extra time to app limit
                    val appLimitRepo = TimeLockApplication.instance.appLimitRepository
                    val existingLimit = appLimitRepo.getLimitForPackageSync(reqRecord.appPackage)
                    if (existingLimit != null) {
                        val updatedLimit = com.heymahesh.timelock.domain.model.AppLimit(
                            packageName = existingLimit.packageName,
                            appName = existingLimit.appName,
                            dailyLimitMin = existingLimit.dailyLimitMin + approvedMin,
                            activeDays = existingLimit.activeDays,
                            enabled = true,
                            warnEnabled = existingLimit.warnEnabled
                        )
                        appLimitRepo.saveLimit(updatedLimit)
                    }

                    fetchPendingRequests()
                    _uiState.update { it.copy(shareError = "Request approved!") }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(shareError = err.message ?: "Could not approve request.") }
                }
            )
        }
    }

    fun denyTimeRequest(requestId: String) {
        viewModelScope.launch {
            val context = getApplication<Application>()
            val res = TimeLockApiClient.denyRequest(context, requestId = requestId)
            res.fold(
                onSuccess = { reqRecord ->
                    val entity = com.heymahesh.timelock.data.local.entity.TimeRequestEntity(
                        id = reqRecord.id,
                        pairId = reqRecord.pairId,
                        appPackage = reqRecord.appPackage,
                        minutes = reqRecord.minutes,
                        reason = reqRecord.reason,
                        status = "denied",
                        createdAt = reqRecord.createdAt,
                        decidedAt = reqRecord.decidedAt ?: java.time.Instant.now().toString()
                    )
                    timeRequestRepository.saveRequest(entity)
                    fetchPendingRequests()
                    _uiState.update { it.copy(shareError = "Request denied.") }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(shareError = err.message ?: "Could not deny request.") }
                }
            )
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

            val result = TimeLockApiClient.createPairingCode(
                context = context,
                role = "limited",
                name = currentPersonalization.userName.ifBlank { null }
            )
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
                    startPairStatusPolling()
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

        val friendName = parsed.name.ifBlank { "Friend" }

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

        claimCode(code, "Friend")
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
                    friendCodeError = null
                )
            }

            val claimResult = TimeLockApiClient.claimPairingCode(
                context = context,
                code = code,
                name = currentPersonalization.userName.ifBlank { null }
            )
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
            friendRepository.saveFriend(
                FriendEntity(
                    id = "primary",
                    name = friendName,
                    code = code,
                    status = "local"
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
        val rawPartnerName = pairRecord.partnerName?.trim()
        val cleanName = if (rawPartnerName.isNullOrBlank() || rawPartnerName == "null" || rawPartnerName == "Friend") {
            if (friendName.isNotBlank() && friendName != "null" && friendName != "Friend") friendName else "Your Partner"
        } else {
            rawPartnerName
        }
        val code = pairRecord.partnerDeviceId.take(6)

        dataStore.updatePersonalization(
            currentPersonalization.copy(
                friendName = cleanName,
                friendCode = code
            )
        )
        friendRepository.saveFriend(
            FriendEntity(
                id = "primary",
                name = cleanName,
                code = code,
                deviceId = pairRecord.partnerDeviceId,
                status = pairRecord.status,
                role = pairRecord.role,
                partnerPushTokenInvalid = pairRecord.partnerPushTokenInvalid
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
            _uiState.update { it.copy(isBusy = true, shareError = null, friendCodeError = null) }

            // 1. Cancel active poll job to prevent race conditions during unpair
            pollJob?.cancel()
            pollJob = null

            val context = getApplication<Application>()
            var unpairFailed = false
            var errorMessage: String? = null

            if (_uiState.value.isServerOnline) {
                val result = TimeLockApiClient.unpair(context)
                result.onFailure { err ->
                    if (err is ApiException && err.errorCode == "UNPAIR_COOLDOWN") {
                        unpairFailed = true
                        errorMessage = friendlyErrorMessage(err, "Unpair cooldown in effect.")
                    }
                }
            }

            if (unpairFailed) {
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        shareError = errorMessage
                    )
                }
                return@launch
            }

            // 2. Update UI state FIRST so Room flow collector in init sees isServerPaired = false
            _uiState.update {
                it.copy(
                    isBusy = false,
                    isServerPaired = false,
                    savedFriendName = "",
                    savedFriendCode = "",
                    partnerPushTokenInvalid = false,
                    friendCodeInput = "",
                    isEditingPartner = false,
                    friendCodeError = null,
                    shareError = null,
                    mode = AddFriendMode.SHARE
                )
            }

            // 3. Clear DataStore & local DB
            dataStore.updatePersonalization(
                currentPersonalization.copy(
                    friendName = "",
                    friendCode = ""
                )
            )
            friendRepository.clearFriends()

            // 4. Generate new pairing code and restart pair status polling
            generatePairingCode()
            startPairStatusPolling()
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
