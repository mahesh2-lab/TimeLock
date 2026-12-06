package com.heymahesh.timelock.update

import android.app.Application
import android.content.Context
import androidx.core.content.pm.PackageInfoCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

sealed class UpdateState {
    object Idle : UpdateState()
    object Checking : UpdateState()
    data class UpToDate(val versionName: String) : UpdateState()
    data class Available(val info: UpdateInfo) : UpdateState()
    data class Downloading(val info: UpdateInfo, val progress: Float) : UpdateState()
    data class Verifying(val info: UpdateInfo) : UpdateState()
    data class Installing(val info: UpdateInfo) : UpdateState()
    data class Error(val message: String, val info: UpdateInfo? = null) : UpdateState()
}

class UpdateViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = UpdateRepository()
    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val state: StateFlow<UpdateState> = _state.asStateFlow()

    private val context: Context
        get() = getApplication()

    private fun getUpdatesDir(): File {
        val dir = File(context.getExternalFilesDir(null), "updates")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    init {
        cleanupOldApks()
        checkForUpdate(isManual = false)
    }

    private fun cleanupOldApks() {
        viewModelScope.launch(Dispatchers.IO) {
            val dir = getUpdatesDir()
            if (dir.exists()) {
                dir.listFiles()?.forEach { if (it.extension == "apk") it.delete() }
            }
        }
    }

    fun checkForUpdate(isManual: Boolean = false) {
        val currentState = _state.value
        if (currentState is UpdateState.Downloading || currentState is UpdateState.Installing) {
            return
        }

        if (isManual) {
            _state.value = UpdateState.Checking
        }

        viewModelScope.launch {
            val result = repository.checkForUpdate()
            result.onSuccess { info ->
                try {
                    val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
                    val currentVersionCode = PackageInfoCompat.getLongVersionCode(packageInfo)
                    val currentVersionName = packageInfo.versionName ?: "1.0.0"

                    if (VersionComparator.isUpdateAvailable(currentVersionCode, currentVersionName, info.versionCode, info.versionName)) {
                        _state.value = UpdateState.Available(info)
                    } else {
                        if (isManual) {
                            _state.value = UpdateState.UpToDate(currentVersionName)
                        } else {
                            _state.value = UpdateState.Idle
                        }
                    }
                } catch (e: Exception) {
                    if (isManual) {
                        _state.value = UpdateState.Error("Could not read app package info: ${e.message}")
                    } else {
                        _state.value = UpdateState.Idle
                    }
                }
            }.onFailure { err ->
                if (isManual) {
                    _state.value = UpdateState.Error(err.message ?: "Failed to check for updates")
                } else {
                    _state.value = UpdateState.Idle
                }
            }
        }
    }

    fun startUpdate(info: UpdateInfo) {
        viewModelScope.launch {
            val apkFile = File(getUpdatesDir(), "update_${info.versionCode}_${System.currentTimeMillis()}.apk")
            _state.value = UpdateState.Downloading(info, 0f)

            val downloadResult = repository.downloadApk(info, apkFile) { progress ->
                _state.value = UpdateState.Downloading(info, progress)
            }

            downloadResult.onSuccess { file ->
                _state.value = UpdateState.Verifying(info)
                val isHashValid = repository.verifySha256(file, info.sha256)

                if (isHashValid) {
                    _state.value = UpdateState.Installing(info)
                    val installInitiated = ApkInstaller.install(context, file)
                    if (!installInitiated) {
                        _state.value = UpdateState.Error("Failed to start installation package installer.", info)
                    }
                } else {
                    file.delete()
                    _state.value = UpdateState.Error("Checksum mismatch. Download corrupted.", info)
                }
            }.onFailure { err ->
                _state.value = UpdateState.Error("Download failed: ${err.message}", info)
            }
        }
    }

    fun resetState() {
        _state.value = UpdateState.Idle
    }
}
