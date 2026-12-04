package com.heymahesh.timelock.ui.notifications

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.heymahesh.timelock.TimeLockApplication
import com.heymahesh.timelock.data.local.entity.TimeRequestEntity
import com.heymahesh.timelock.data.network.RequestRecord
import com.heymahesh.timelock.data.network.TimeLockApiClient
import com.heymahesh.timelock.domain.model.AppLimit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NotificationUiState(
    val requests: List<RequestRecord> = emptyList(),
    val selectedFilter: String = "ALL", // "ALL", "PENDING", "APPROVED", "DENIED"
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class NotificationViewModel(application: Application) : AndroidViewModel(application) {

    private val timeRequestRepo = TimeLockApplication.instance.timeRequestRepository
    private val appLimitRepo = TimeLockApplication.instance.appLimitRepository

    private val _uiState = MutableStateFlow(NotificationUiState())
    val uiState: StateFlow<NotificationUiState> = _uiState.asStateFlow()

    init {
        // Collect persistent requests from local Room database
        viewModelScope.launch {
            timeRequestRepo.allRequestsFlow.collectLatest { entities ->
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
                _uiState.update { it.copy(requests = records) }
            }
        }

        loadRequests()
    }

    fun setFilter(filter: String) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun loadRequests() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val context = getApplication<Application>()
            val res = TimeLockApiClient.getRequests(context)
            res.fold(
                onSuccess = { list ->
                    val entities = list.map { req ->
                        TimeRequestEntity(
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
                    timeRequestRepo.saveRequests(entities)
                    _uiState.update { it.copy(isLoading = false) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message ?: "Failed to sync remote requests.") }
                }
            )
        }
    }

    fun approveRequest(requestId: String, minutes: Int? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val context = getApplication<Application>()
            val res = TimeLockApiClient.approveRequest(context, requestId = requestId, minutes = minutes)
            res.fold(
                onSuccess = { (reqRecord, _) ->
                    val approvedMin = minutes ?: reqRecord.minutes
                    val entity = TimeRequestEntity(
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
                    timeRequestRepo.saveRequest(entity)

                    // Grant extra minutes to app limit if present
                    val existingLimit = appLimitRepo.getLimitForPackageSync(reqRecord.appPackage)
                    if (existingLimit != null) {
                        val updatedLimit = AppLimit(
                            packageName = existingLimit.packageName,
                            appName = existingLimit.appName,
                            dailyLimitMin = existingLimit.dailyLimitMin + approvedMin,
                            activeDays = existingLimit.activeDays,
                            enabled = true,
                            warnEnabled = existingLimit.warnEnabled
                        )
                        appLimitRepo.saveLimit(updatedLimit)
                    }

                    _uiState.update { it.copy(isLoading = false, successMessage = "Request approved!") }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message ?: "Could not approve request.") }
                }
            )
        }
    }

    fun denyRequest(requestId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val context = getApplication<Application>()
            val res = TimeLockApiClient.denyRequest(context, requestId = requestId)
            res.fold(
                onSuccess = { reqRecord ->
                    val entity = TimeRequestEntity(
                        id = reqRecord.id,
                        pairId = reqRecord.pairId,
                        appPackage = reqRecord.appPackage,
                        minutes = reqRecord.minutes,
                        reason = reqRecord.reason,
                        status = "denied",
                        createdAt = reqRecord.createdAt,
                        decidedAt = reqRecord.decidedAt ?: java.time.Instant.now().toString()
                    )
                    timeRequestRepo.saveRequest(entity)
                    _uiState.update { it.copy(isLoading = false, successMessage = "Request denied.") }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message ?: "Could not deny request.") }
                }
            )
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
