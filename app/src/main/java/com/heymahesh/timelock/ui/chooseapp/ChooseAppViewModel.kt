package com.heymahesh.timelock.ui.chooseapp

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.heymahesh.timelock.TimeLockApplication
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class InstalledAppItem(
    val packageName: String,
    val appName: String,
    val isSystemApp: Boolean,
    val hasLimitSet: Boolean
)

data class ChooseAppUiState(
    val apps: List<InstalledAppItem> = emptyList(),
    val searchQuery: String = "",
    val showSystemApps: Boolean = false,
    val isLoading: Boolean = true
)

class ChooseAppViewModel : ViewModel() {

    private val appLimitRepo = TimeLockApplication.instance.appLimitRepository

    private val searchQuery = MutableStateFlow("")
    private val showSystemApps = MutableStateFlow(false)
    private val installedApps = MutableStateFlow<List<InstalledAppItem>>(emptyList())
    private val isFetchingApps = MutableStateFlow(true)

    val uiState: StateFlow<ChooseAppUiState> = combine(
        installedApps,
        searchQuery,
        showSystemApps,
        appLimitRepo.getAllLimits(),
        isFetchingApps
    ) { apps, query, showSystem, existingLimits, fetching ->
        val limitedPackages = existingLimits.map { it.packageName }.toSet()
        val trimmedQuery = query.trim()

        val updatedApps = apps.map { app ->
            if (app.hasLimitSet != limitedPackages.contains(app.packageName)) {
                app.copy(hasLimitSet = limitedPackages.contains(app.packageName))
            } else {
                app
            }
        }

        val filteredApps = updatedApps.filter { app ->
            val matchesType = showSystem || !app.isSystemApp
            if (!matchesType) return@filter false

            if (trimmedQuery.isEmpty()) true else {
                app.appName.contains(trimmedQuery, ignoreCase = true) ||
                        app.packageName.contains(trimmedQuery, ignoreCase = true)
            }
        }

        ChooseAppUiState(
            apps = filteredApps,
            searchQuery = query,
            showSystemApps = showSystem,
            isLoading = fetching
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ChooseAppUiState(isLoading = true)
    )

    fun loadInstalledApps(context: Context) {
        if (installedApps.value.isNotEmpty()) {
            isFetchingApps.value = false
            return
        }

        viewModelScope.launch {
            isFetchingApps.value = true
            val rawApps = withContext(Dispatchers.IO) {
                val pm = context.packageManager

                val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                }
                val launcherActivities = pm.queryIntentActivities(mainIntent, 0)
                val launcherPackageNames = launcherActivities.map { it.activityInfo.packageName }.toSet()

                val allApps = pm.getInstalledApplications(PackageManager.GET_META_DATA)

                allApps.asSequence()
                    .filter { app -> app.packageName != context.packageName }
                    .map { app ->
                        val isLauncherApp = launcherPackageNames.contains(app.packageName)
                        val isPureSystem = ((app.flags and ApplicationInfo.FLAG_SYSTEM) != 0) && !isLauncherApp
                        val name = pm.getApplicationLabel(app).toString()

                        InstalledAppItem(
                            packageName = app.packageName,
                            appName = if (name.isNotBlank()) name else app.packageName,
                            isSystemApp = isPureSystem,
                            hasLimitSet = false
                        )
                    }
                    .sortedBy { it.appName.lowercase() }
                    .toList()
            }
            installedApps.value = rawApps
            isFetchingApps.value = false
        }
    }

    fun onSearchQueryChanged(query: String) {
        searchQuery.value = query
    }

    fun onToggleShowSystemApps(show: Boolean) {
        showSystemApps.value = show
    }
}
