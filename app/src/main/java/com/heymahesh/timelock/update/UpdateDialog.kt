package com.heymahesh.timelock.update

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun UpdateDialog(
    viewModel: UpdateViewModel = viewModel()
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
        is UpdateState.Available -> {
            AlertDialog(
                onDismissRequest = {
                    if (!s.info.force) viewModel.resetState()
                },
                title = { Text("Update available (${s.info.versionName})") },
                text = { Text(s.info.notes.ifEmpty { "A new version of the app is available." }) },
                confirmButton = {
                    Button(onClick = {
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
                                val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES)
                                intent.data = Uri.parse("package:${context.packageName}")
                                context.startActivity(intent)
                            }
                        }
                    }) {
                        Text("Update")
                    }
                },
                dismissButton = {
                    if (!s.info.force) {
                        TextButton(onClick = { viewModel.resetState() }) {
                            Text("Later")
                        }
                    }
                },
                properties = androidx.compose.ui.window.DialogProperties(
                    dismissOnBackPress = !s.info.force,
                    dismissOnClickOutside = !s.info.force
                )
            )
        }
        is UpdateState.Downloading -> {
            AlertDialog(
                onDismissRequest = {},
                title = { Text("Downloading Update") },
                text = {
                    Column {
                        Text("Downloading version ${s.info.versionName}...")
                        Spacer(modifier = Modifier.height(16.dp))
                        LinearProgressIndicator(
                            progress = { s.progress },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {},
                properties = androidx.compose.ui.window.DialogProperties(
                    dismissOnBackPress = false,
                    dismissOnClickOutside = false
                )
            )
        }
        is UpdateState.Verifying -> {
            AlertDialog(
                onDismissRequest = {},
                title = { Text("Verifying Update") },
                text = {
                    Column {
                        Text("Checking integrity...")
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
        is UpdateState.Installing -> {
            AlertDialog(
                onDismissRequest = {},
                title = { Text("Installing Update") },
                text = {
                    Column {
                        Text("Please wait...")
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
        is UpdateState.Error -> {
            AlertDialog(
                onDismissRequest = {
                    if (s.info?.force != true) viewModel.resetState()
                },
                title = { Text("Update Failed") },
                text = { Text(s.message) },
                confirmButton = {
                    Button(onClick = {
                        s.info?.let { viewModel.startUpdate(it) } ?: viewModel.checkForUpdate()
                    }) {
                        Text("Retry")
                    }
                },
                dismissButton = {
                    if (s.info?.force != true) {
                        TextButton(onClick = { viewModel.resetState() }) {
                            Text("Later")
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
