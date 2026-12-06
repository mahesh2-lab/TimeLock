package com.heymahesh.timelock.update

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.heymahesh.timelock.ui.theme.TimeLockTheme

@Composable
fun UpdateDialog(
    viewModel: UpdateViewModel = viewModel(LocalContext.current as ComponentActivity)
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var pendingInstallAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                pendingInstallAction?.invoke()
                pendingInstallAction = null
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    when (val s = state) {
        is UpdateState.Idle -> {}

        is UpdateState.Checking -> {
            AlertDialog(
                onDismissRequest = {},
                title = { Text("Checking for Updates") },
                text = {
                    Column {
                        Text("Checking for the latest TimeLock release...")
                        Spacer(modifier = Modifier.height(16.dp))
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                },
                confirmButton = {},
                properties = androidx.compose.ui.window.DialogProperties(
                    dismissOnBackPress = false,
                    dismissOnClickOutside = false
                )
            )
        }

        is UpdateState.UpToDate -> {
            AlertDialog(
                onDismissRequest = { viewModel.resetState() },
                title = { Text("You're Up to Date!") },
                text = {
                    Text("TimeLock version ${s.versionName} is currently the latest version available.")
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.resetState() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TimeLockTheme.statusColors.statusActive,
                            contentColor = TimeLockTheme.statusColors.onStatusActive
                        )
                    ) {
                        Text("OK")
                    }
                }
            )
        }

        is UpdateState.Available -> {
            UpdateAvailableDialogContent(
                info = s.info,
                onUpdateClick = {
                    val canInstall = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        context.packageManager.canRequestPackageInstalls()
                    } else true

                    if (canInstall) {
                        viewModel.startUpdate(s.info)
                    } else {
                        pendingInstallAction = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && context.packageManager.canRequestPackageInstalls()) {
                                viewModel.startUpdate(s.info)
                            }
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                                data = Uri.parse("package:${context.packageName}")
                            }
                            context.startActivity(intent)
                        }
                    }
                },
                onLaterClick = {
                    viewModel.resetState()
                }
            )
        }

        is UpdateState.Downloading -> {
            val percentageInt = (s.progress * 100).toInt()
            AlertDialog(
                onDismissRequest = {
                    if (!s.info.force) viewModel.resetState()
                },
                title = { Text("Downloading Update") },
                text = {
                    Column {
                        Text("Downloading TimeLock version ${s.info.versionName} ($percentageInt%)...")
                        Spacer(modifier = Modifier.height(16.dp))
                        LinearProgressIndicator(
                            progress = { s.progress },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    if (!s.info.force) {
                        TextButton(onClick = { viewModel.resetState() }) {
                            Text("Cancel")
                        }
                    }
                },
                properties = androidx.compose.ui.window.DialogProperties(
                    dismissOnBackPress = !s.info.force,
                    dismissOnClickOutside = !s.info.force
                )
            )
        }

        is UpdateState.Verifying -> {
            AlertDialog(
                onDismissRequest = {
                    if (!s.info.force) viewModel.resetState()
                },
                title = { Text("Verifying Update") },
                text = {
                    Column {
                        Text("Checking file integrity...")
                        Spacer(modifier = Modifier.height(16.dp))
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                },
                confirmButton = {
                    if (!s.info.force) {
                        TextButton(onClick = { viewModel.resetState() }) {
                            Text("Cancel")
                        }
                    }
                },
                properties = androidx.compose.ui.window.DialogProperties(
                    dismissOnBackPress = !s.info.force,
                    dismissOnClickOutside = !s.info.force
                )
            )
        }

        is UpdateState.Installing -> {
            AlertDialog(
                onDismissRequest = {
                    if (!s.info.force) viewModel.resetState()
                },
                title = { Text("Installing Update") },
                text = {
                    Column {
                        Text("Initiating installation... Please confirm any system prompts if shown.")
                        Spacer(modifier = Modifier.height(16.dp))
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                },
                confirmButton = {
                    if (!s.info.force) {
                        TextButton(onClick = { viewModel.resetState() }) {
                            Text("Dismiss")
                        }
                    }
                },
                properties = androidx.compose.ui.window.DialogProperties(
                    dismissOnBackPress = !s.info.force,
                    dismissOnClickOutside = !s.info.force
                )
            )
        }

        is UpdateState.Error -> {
            AlertDialog(
                onDismissRequest = {
                    if (s.info?.force != true) viewModel.resetState()
                },
                title = { Text("Update Failed") },
                text = { Text(s.message) },
                confirmButton = {
                    Button(
                        onClick = {
                            s.info?.let { viewModel.startUpdate(it) } ?: viewModel.checkForUpdate(isManual = true)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TimeLockTheme.statusColors.statusActive,
                            contentColor = TimeLockTheme.statusColors.onStatusActive
                        )
                    ) {
                        Text("Retry")
                    }
                },
                dismissButton = {
                    if (s.info?.force != true) {
                        TextButton(onClick = { viewModel.resetState() }) {
                            Text("Dismiss")
                        }
                    }
                },
                properties = androidx.compose.ui.window.DialogProperties(
                    dismissOnBackPress = s.info?.force != true,
                    dismissOnClickOutside = s.info?.force != true
                )
            )
        }
    }
}

@Composable
fun UpdateAvailableDialogContent(
    info: UpdateInfo,
    onUpdateClick: () -> Unit,
    onLaterClick: () -> Unit
) {
    val notesList = remember(info.notes, info.versionName) {
        val rawNotes = info.notes.trim()
        if (rawNotes.isNotBlank() && !rawNotes.equals("Update to ${info.versionName}", ignoreCase = true)) {
            rawNotes.lines()
                .map { line ->
                    line.trim()
                        .removePrefix("#").removePrefix("#").removePrefix("#").removePrefix("#")
                        .removePrefix("*").removePrefix("-").removePrefix("•").removePrefix(">")
                        .trim()
                }
                .filter { line ->
                    line.isNotBlank() &&
                            !line.startsWith("What's Changed", ignoreCase = true) &&
                            !line.startsWith("Full Changelog", ignoreCase = true)
                }
        } else {
            emptyList()
        }
    }

    AlertDialog(
        onDismissRequest = {
            if (!info.force) onLaterClick()
        },
        title = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(TimeLockTheme.statusColors.statusActiveContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SystemUpdate,
                                contentDescription = null,
                                tint = TimeLockTheme.statusColors.onStatusActiveContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "New Update Available",
                            style = TimeLockTheme.typography.titleLg,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(TimeLockTheme.statusColors.statusActiveContainer)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Version ${info.versionName}",
                        style = TimeLockTheme.typography.labelSm,
                        color = TimeLockTheme.statusColors.onStatusActiveContainer,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (notesList.isNotEmpty()) {
                    Text(
                        text = "WHAT'S NEW IN THIS VERSION",
                        style = TimeLockTheme.typography.labelSm,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    notesList.forEach { note ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = TimeLockTheme.statusColors.statusActive,
                                modifier = Modifier
                                    .size(16.dp)
                                    .padding(top = 2.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = note,
                                style = TimeLockTheme.typography.bodyMd,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                } else {
                    Text(
                        text = "A new version of TimeLock (${info.versionName}) is ready to install.",
                        style = TimeLockTheme.typography.bodyMd,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onUpdateClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = TimeLockTheme.statusColors.statusActive,
                    contentColor = TimeLockTheme.statusColors.onStatusActive
                ),
                shape = TimeLockTheme.shapes.full
            ) {
                Text("Update Now", style = TimeLockTheme.typography.labelLg, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            if (!info.force) {
                TextButton(
                    onClick = onLaterClick,
                    shape = TimeLockTheme.shapes.full
                ) {
                    Text("Later", style = TimeLockTheme.typography.labelLg, color = TimeLockTheme.statusColors.statusPaused)
                }
            }
        },
        properties = androidx.compose.ui.window.DialogProperties(
            dismissOnBackPress = !info.force,
            dismissOnClickOutside = !info.force
        )
    )
}
