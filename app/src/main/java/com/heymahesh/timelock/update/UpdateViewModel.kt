package com.heymahesh.timelock.update

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

sealed class UpdateState {
    object Idle : UpdateState()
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
        checkForUpdate()
    }

    private fun cleanupOldApks() {
        val dir = getUpdatesDir()
        if (dir.exists()) {
            dir.listFiles()?.forEach { if (it.extension == "apk") it.delete() }
        }
    }

    fun checkForUpdate() {
        viewModelScope.launch {
            val result = repository.checkForUpdate()
            result.onSuccess { info ->
                val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
                val currentVersion = androidx.core.content.pm.PackageInfoCompat.getLongVersionCode(packageInfo)
                if (info.versionCode > currentVersion) {
                    _state.value = UpdateState.Available(info)
                }
            }.onFailure {
                // Silently ignore or set error if forced
            }
        }
    }

    fun startUpdate(info: UpdateInfo) {
        viewModelScope.launch {
            val apkFile = File(getUpdatesDir(), "update_${info.versionCode}.apk")
            _state.value = UpdateState.Downloading(info, 0f)

            val downloadResult = repository.downloadApk(info, apkFile) { progress ->
                _state.value = UpdateState.Downloading(info, progress)
            }

            downloadResult.onSuccess { file ->
                _state.value = UpdateState.Verifying(info)
                val isHashValid = repository.verifySha256(file, info.sha256)
                
                if (isHashValid) {
                    _state.value = UpdateState.Installing(info)
                    ApkInstaller.install(context, file)
                } else {
                    file.delete()
                    _state.value = UpdateState.Error("Checksum mismatch. Download corrupted.", info)
                }
            }.onFailure {
                _state.value = UpdateState.Error("Download failed: ${it.message}", info)
            }
        }
    }

    fun resetState() {
        _state.value = UpdateState.Idle
    }
}
