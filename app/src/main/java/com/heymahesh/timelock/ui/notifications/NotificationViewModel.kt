package com.heymahesh.timelock.ui.notifications

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.heymahesh.timelock.data.network.RequestRecord
import com.heymahesh.timelock.data.network.TimeLockApiClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NotificationUiState(
    val requests: List<RequestRecord> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class NotificationViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(NotificationUiState())
    val uiState: StateFlow<NotificationUiState> = _uiState.asStateFlow()

    init {
        loadRequests()
    }

    fun loadRequests() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val context = getApplication<Application>()
            val res = TimeLockApiClient.getRequests(context)
            res.fold(
                onSuccess = { list ->
                    _uiState.update { it.copy(isLoading = false, requests = list) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message ?: "Failed to load requests.") }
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
                onSuccess = {
                    loadRequests()
                    _uiState.update { it.copy(successMessage = "Request approved!") }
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
                onSuccess = {
                    loadRequests()
                    _uiState.update { it.copy(successMessage = "Request denied.") }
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
