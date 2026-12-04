package com.heymahesh.timelock.ui.permissions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.heymahesh.timelock.ui.components.MaxContentWidthContainer
import com.heymahesh.timelock.ui.components.TimeLockCard
import com.heymahesh.timelock.ui.components.TimeLockPrimaryButton
import com.heymahesh.timelock.ui.theme.TimeLockTheme
import com.heymahesh.timelock.util.PermissionsUtil

data class PermissionItem(
    val id: String,
    val icon: ImageVector,
    val title: String,
    val reason: String,
    val isRequired: Boolean,
    val isGranted: Boolean,
    val onGrant: () -> Unit
)

@Composable
fun PermissionsScreen(
    onContinue: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var isAccessibilityGranted by remember { mutableStateOf(PermissionsUtil.isAccessibilityGranted(context)) }
    var isOverlayGranted by remember { mutableStateOf(PermissionsUtil.isOverlayGranted(context)) }
    var isBatteryGranted by remember { mutableStateOf(PermissionsUtil.isBatteryOptimizationIgnored(context)) }
    var isNotificationGranted by remember { mutableStateOf(PermissionsUtil.isNotificationGranted(context)) }
    var isUsageGranted by remember { mutableStateOf(PermissionsUtil.isUsageAccessGranted(context)) }

    var showAccessibilityExplainer by remember { mutableStateOf(false) }

    fun refreshPermissions() {
        isAccessibilityGranted = PermissionsUtil.isAccessibilityGranted(context)
        isOverlayGranted = PermissionsUtil.isOverlayGranted(context)
        isBatteryGranted = PermissionsUtil.isBatteryOptimizationIgnored(context)
        isNotificationGranted = PermissionsUtil.isNotificationGranted(context)
        isUsageGranted = PermissionsUtil.isUsageAccessGranted(context)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshPermissions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val permissionItems = listOf(
        PermissionItem(
            id = "accessibility",
            icon = Icons.Default.AccessibilityNew,
            title = "Accessibility service",
            reason = "Detects which app is open so TimeLock can step in on time.",
            isRequired = true,
            isGranted = isAccessibilityGranted,
            onGrant = { showAccessibilityExplainer = true }
        ),
        PermissionItem(
            id = "overlay",
            icon = Icons.Default.Layers,
            title = "Display over other apps",
            reason = "Shows the block screen seamlessly when your limit is reached.",
            isRequired = true,
            isGranted = isOverlayGranted,
            onGrant = { PermissionsUtil.openOverlaySettings(context) }
        ),
        PermissionItem(
            id = "battery",
            icon = Icons.Default.BatteryAlert,
            title = "Battery optimization off",
            reason = "Keeps limits working accurately in the background.",
            isRequired = true,
            isGranted = isBatteryGranted,
            onGrant = { PermissionsUtil.openBatteryOptimizationSettings(context) }
        ),
        PermissionItem(
            id = "notification",
            icon = Icons.Default.Notifications,
            title = "Notifications",
            reason = "Sends gentle warnings before your limit runs out.",
            isRequired = true,
            isGranted = isNotificationGranted,
            onGrant = { PermissionsUtil.openNotificationSettings(context) }
        ),
        PermissionItem(
            id = "usage",
            icon = Icons.Default.QueryStats,
            title = "Usage access",
            reason = "Provides enhanced app usage stats and insights.",
            isRequired = false,
            isGranted = isUsageGranted,
            onGrant = { PermissionsUtil.openUsageAccessSettings(context) }
        )
    )

    PermissionsContent(
        permissionItems = permissionItems,
        showAccessibilityExplainer = showAccessibilityExplainer,
        onDismissExplainer = { showAccessibilityExplainer = false },
        onConfirmExplainer = {
            showAccessibilityExplainer = false
            PermissionsUtil.openAccessibilitySettings(context)
        },
        onContinue = onContinue
    )
}

@Composable
fun PermissionsContent(
    permissionItems: List<PermissionItem>,
    showAccessibilityExplainer: Boolean = false,
    onDismissExplainer: () -> Unit = {},
    onConfirmExplainer: () -> Unit = {},
    onContinue: () -> Unit = {}
) {
    val requiredCount = permissionItems.count { it.isRequired }
    val requiredGrantedCount = permissionItems.count { it.isRequired && it.isGranted }
    val allRequiredGranted = requiredGrantedCount == requiredCount

    if (showAccessibilityExplainer) {
        AlertDialog(
            onDismissRequest = onDismissExplainer,
            icon = { Icon(imageVector = Icons.Default.AccessibilityNew, contentDescription = null) },
            title = { Text(text = "Accessibility Service Notice", style = TimeLockTheme.typography.titleLg) },
            text = {
                Text(
                    text = "TimeLock uses Accessibility Service solely to detect when a limited app comes to the foreground so it can close it when time expires.\n\nTimeLock does NOT read, collect, or share any personal data, keystrokes, or screen content.",
                    style = TimeLockTheme.typography.bodyMd
                )
            },
            confirmButton = {
                TextButton(onClick = onConfirmExplainer) {
                    Text("Grant", style = TimeLockTheme.typography.labelLg)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissExplainer) {
                    Text("Cancel", style = TimeLockTheme.typography.labelLg)
                }
            }
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        MaxContentWidthContainer(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(TimeLockTheme.spacing.pageMargin),
            maxWidth = 720.dp
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

                Text(
                    text = "Permissions setup",
                    style = TimeLockTheme.typography.headlineLgMobile,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterXs))

                Text(
                    text = "$requiredGrantedCount of $requiredCount required granted",
                    style = TimeLockTheme.typography.titleMd,
                    color = if (allRequiredGranted) TimeLockTheme.statusColors.statusActive else TimeLockTheme.statusColors.statusWarning
                )

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterMd)
                ) {
                    items(permissionItems, key = { it.id }) { item ->
                        TimeLockCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = if (item.isGranted) TimeLockTheme.statusColors.statusActiveContainer else MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title,
                                    tint = if (item.isGranted) TimeLockTheme.statusColors.onStatusActiveContainer else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(end = TimeLockTheme.spacing.gutterMd)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title + if (item.isRequired) "" else " (Optional)",
                                        style = TimeLockTheme.typography.titleMd,
                                        color = if (item.isGranted) TimeLockTheme.statusColors.onStatusActiveContainer else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterXs))
                                    Text(
                                        text = item.reason,
                                        style = TimeLockTheme.typography.bodyMd,
                                        color = if (item.isGranted) TimeLockTheme.statusColors.onStatusActiveContainer else TimeLockTheme.statusColors.statusPaused
                                    )
                                }
                                if (item.isGranted) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Granted",
                                        tint = TimeLockTheme.statusColors.statusActive
                                    )
                                } else {
                                    TextButton(onClick = item.onGrant) {
                                        Text(
                                            text = "Grant",
                                            style = TimeLockTheme.typography.labelLg,
                                            color = TimeLockTheme.statusColors.statusActive
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterMd))

                TimeLockPrimaryButton(
                    text = "Continue",
                    onClick = onContinue,
                    enabled = allRequiredGranted,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@PreviewScreenSizes
@PreviewFontScale
@Preview(showBackground = true)
@Composable
fun PermissionsScreenPreview() {
    TimeLockTheme {
        PermissionsContent(
            permissionItems = listOf(
                PermissionItem("1", Icons.Default.AccessibilityNew, "Accessibility service", "Detects open apps.", true, true, {}),
                PermissionItem("2", Icons.Default.Layers, "Display over other apps", "Shows block screen.", true, false, {})
            )
        )
    }
}
