package com.heymahesh.timelock.ui.setlimit

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.viewmodel.compose.viewModel
import com.heymahesh.timelock.ui.components.MaxContentWidthContainer
import com.heymahesh.timelock.ui.components.TimeLockBadge
import com.heymahesh.timelock.ui.components.TimeLockCard
import com.heymahesh.timelock.ui.components.TimeLockPrimaryButton
import com.heymahesh.timelock.ui.components.TimeLockToggle
import com.heymahesh.timelock.ui.theme.TimeLockTheme
import java.time.DayOfWeek
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetLimitScreen(
    packageName: String,
    viewModel: SetLimitViewModel = viewModel(),
    onBackClick: () -> Unit,
    onSaved: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(packageName) {
        viewModel.initForPackage(packageName, context)
    }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            onSaved()
        }
    }

    SetLimitContent(
        uiState = uiState,
        packageName = packageName,
        context = context,
        onBackClick = onBackClick,
        onSaveClick = { viewModel.saveLimit() },
        onDeleteLimit = { viewModel.deleteLimit() },
        onAddHours = { viewModel.addHours(it) },
        onAddMinutes = { viewModel.addMinutes(it) },
        onSetPreset = { viewModel.setPreset(it) },
        onToggleDay = { viewModel.toggleDay(it) },
        onToggleWarnEnabled = { viewModel.toggleWarnEnabled(it) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetLimitContent(
    uiState: SetLimitUiState,
    packageName: String,
    context: Context = LocalContext.current,
    onBackClick: () -> Unit = {},
    onSaveClick: () -> Unit = {},
    onDeleteLimit: () -> Unit = {},
    onAddHours: (Int) -> Unit = {},
    onAddMinutes: (Int) -> Unit = {},
    onSetPreset: (Int) -> Unit = {},
    onToggleDay: (DayOfWeek) -> Unit = {},
    onToggleWarnEnabled: (Boolean) -> Unit = {}
) {
    val appIcon = remember(packageName) { getAppIcon(context, packageName) }
    val density = LocalDensity.current
    val iconSizePx = remember(density) { with(density) { 56.dp.roundToPx() } }
    val iconBitmap = remember(appIcon, iconSizePx) { appIcon?.toBitmap(iconSizePx, iconSizePx)?.asImageBitmap() }

    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showRequestExtraTime by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(text = "Remove limit?", style = TimeLockTheme.typography.titleLg) },
            text = { Text(text = "Are you sure you want to remove the daily limit for ${uiState.appName}?", style = TimeLockTheme.typography.bodyMd) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    onDeleteLimit()
                }) {
                    Text("Remove", color = TimeLockTheme.statusColors.statusBlocked)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showRequestExtraTime) {
        val coroutineScope = rememberCoroutineScope()
        AlertDialog(
            onDismissRequest = { showRequestExtraTime = false },
            title = { Text("Request Extra Time", style = TimeLockTheme.typography.titleLg) },
            text = {
                Text("Send a request to your partner for extra time on ${uiState.appName}.", style = TimeLockTheme.typography.bodyMd)
            },
            confirmButton = {
                TextButton(onClick = {
                    showRequestExtraTime = false
                    coroutineScope.launch {
                        val app = com.heymahesh.timelock.TimeLockApplication.instance
                        val res = com.heymahesh.timelock.data.network.TimeLockApiClient.createTimeRequest(
                            context = context,
                            appPackage = packageName,
                            minutes = 15
                        )
                        res.fold(
                            onSuccess = { req ->
                                val entity = com.heymahesh.timelock.data.local.entity.TimeRequestEntity(
                                    id = req.id,
                                    pairId = req.pairId,
                                    appPackage = req.appPackage,
                                    appName = uiState.appName,
                                    minutes = req.minutes,
                                    status = req.status,
                                    isSentByMe = true,
                                    createdAt = req.createdAt
                                )
                                app.timeRequestRepository.saveRequest(entity)
                                Toast.makeText(context, "15m extra time requested from partner!", Toast.LENGTH_LONG).show()
                            },
                            onFailure = { err ->
                                val entity = com.heymahesh.timelock.data.local.entity.TimeRequestEntity(
                                    id = java.util.UUID.randomUUID().toString(),
                                    appPackage = packageName,
                                    appName = uiState.appName,
                                    minutes = 15,
                                    status = "pending",
                                    isSentByMe = true,
                                    createdAt = java.time.Instant.now().toString()
                                )
                                app.timeRequestRepository.saveRequest(entity)
                                Toast.makeText(context, "15m request recorded locally!", Toast.LENGTH_LONG).show()
                            }
                        )
                    }
                }) {
                    Text("Request 15m")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRequestExtraTime = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (uiState.isEditMode) "Edit limit" else "Set limit",
                        style = TimeLockTheme.typography.titleLg
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TimeLockPrimaryButton(
                        text = "Save",
                        onClick = onSaveClick,
                        enabled = !uiState.isBlockedInStrictMode && !uiState.isLoading,
                        isLoading = uiState.isSaving,
                        modifier = Modifier.padding(end = TimeLockTheme.spacing.gutterSm)
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { paddingValues ->
        MaxContentWidthContainer(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .imePadding()
                .padding(TimeLockTheme.spacing.pageMargin),
            maxWidth = 720.dp
        ) {
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = TimeLockTheme.statusColors.statusActive)
                        Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterMd))
                        Text(
                            text = "Loading limit settings...",
                            style = TimeLockTheme.typography.bodyMd,
                            color = TimeLockTheme.statusColors.statusPaused
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    // App Header Card
                    TimeLockCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (iconBitmap != null) {
                                Image(
                                    bitmap = iconBitmap,
                                    contentDescription = uiState.appName,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(TimeLockTheme.shapes.lg)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(TimeLockTheme.shapes.lg)
                                        .background(TimeLockTheme.statusColors.statusActiveContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = uiState.appName.take(1).uppercase(),
                                        style = TimeLockTheme.typography.titleLg,
                                        color = TimeLockTheme.statusColors.onStatusActiveContainer
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(TimeLockTheme.spacing.gutterLg))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = uiState.appName,
                                    style = TimeLockTheme.typography.headlineMd,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = uiState.packageName,
                                    style = TimeLockTheme.typography.labelSm,
                                    color = TimeLockTheme.statusColors.statusPaused,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(TimeLockTheme.spacing.gutterXs))
                            TimeLockBadge(
                                text = if (uiState.isEditMode) "Active" else "New",
                                containerColor = TimeLockTheme.statusColors.statusActiveContainer,
                                contentColor = TimeLockTheme.statusColors.onStatusActiveContainer
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

                    if (uiState.isBlockedInStrictMode) {
                        TimeLockCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = TimeLockTheme.statusColors.statusBlockedContainer
                        ) {
                            Text(
                                text = "Strict mode active",
                                style = TimeLockTheme.typography.titleMd,
                                color = TimeLockTheme.statusColors.onStatusBlockedContainer
                            )
                            Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterXs))
                            Text(
                                text = "This app's limit has been reached and cannot be raised while strict mode is enabled.",
                                style = TimeLockTheme.typography.bodyMd,
                                color = TimeLockTheme.statusColors.onStatusBlockedContainer
                            )
                        }
                        Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))
                    }

                    // Simple, Elegant Time Picker Card
                    Text(
                        text = "Daily time limit",
                        style = TimeLockTheme.typography.titleLg,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))

                    TimeLockCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = TimeLockTheme.spacing.gutterMd),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TimePickerColumn(
                                label = "Hours",
                                value = uiState.hours,
                                onIncrement = { onAddHours(1) },
                                onDecrement = { onAddHours(-1) },
                                enabled = !uiState.isBlockedInStrictMode
                            )

                            Text(
                                text = ":",
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Bold,
                                color = TimeLockTheme.statusColors.statusActive,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            TimePickerColumn(
                                label = "Minutes",
                                value = uiState.minutes,
                                onIncrement = { onAddMinutes(1) },
                                onDecrement = { onAddMinutes(-1) },
                                enabled = !uiState.isBlockedInStrictMode
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

                    // Presets
                    Text(
                        text = "Quick presets",
                        style = TimeLockTheme.typography.titleLg,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterSm)
                    ) {
                        listOf(1, 5, 15, 30, 60, 120, 180).forEach { presetMin ->
                            val isSelected = (uiState.hours * 60 + uiState.minutes) == presetMin
                            FilterChip(
                                selected = isSelected,
                                onClick = { if (!uiState.isBlockedInStrictMode) onSetPreset(presetMin) },
                                label = {
                                    Text(
                                        text = if (presetMin >= 60) "${presetMin / 60}h" else "${presetMin}m",
                                        style = TimeLockTheme.typography.labelLg
                                    )
                                },
                                enabled = !uiState.isBlockedInStrictMode,
                                shape = TimeLockTheme.shapes.full,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TimeLockTheme.statusColors.statusActive,
                                    selectedLabelColor = TimeLockTheme.statusColors.onStatusActive
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

                    // Active Days
                    Text(
                        text = "Active days",
                        style = TimeLockTheme.typography.titleLg,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val days = listOf(
                            DayOfWeek.MONDAY to "M",
                            DayOfWeek.TUESDAY to "T",
                            DayOfWeek.WEDNESDAY to "W",
                            DayOfWeek.THURSDAY to "T",
                            DayOfWeek.FRIDAY to "F",
                            DayOfWeek.SATURDAY to "S",
                            DayOfWeek.SUNDAY to "S"
                        )
                        days.forEach { (day, label) ->
                            val isSelected = uiState.activeDays.contains(day)
                            val bg by animateColorAsState(
                                if (isSelected) TimeLockTheme.statusColors.statusActive else TimeLockTheme.statusColors.statusPausedContainer,
                                label = "dayBg"
                            )
                            val fg = if (isSelected) TimeLockTheme.statusColors.onStatusActive else TimeLockTheme.statusColors.onStatusPausedContainer

                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(bg)
                                    .clickable { onToggleDay(day) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = TimeLockTheme.typography.titleMd,
                                    color = fg
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

                    // Warnings switch card
                    TimeLockCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(TimeLockTheme.statusColors.statusWarningContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = null,
                                    tint = TimeLockTheme.statusColors.onStatusWarningContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(TimeLockTheme.spacing.gutterMd))
                            Column(modifier = Modifier.weight(1f)) {
                                TimeLockToggle(
                                    checked = uiState.warnEnabled,
                                    onCheckedChange = onToggleWarnEnabled,
                                    title = "Warn me before time is up",
                                    description = "Get notifications at 5 minutes and 1 minute remaining."
                                )
                            }
                        }
                    }

                    if (uiState.errorMessage != null) {
                        Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterMd))
                        Text(
                            text = uiState.errorMessage!!,
                            style = TimeLockTheme.typography.bodyMd,
                            color = TimeLockTheme.statusColors.statusBlocked
                        )
                    }

                    Spacer(modifier = Modifier.height(TimeLockTheme.spacing.section))

                    // Extra Time & Delete Buttons if editing
                    if (uiState.isEditMode) {
                        Button(
                            onClick = { showRequestExtraTime = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = TimeLockTheme.spacing.touchTargetMin),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TimeLockTheme.statusColors.statusActiveContainer,
                                contentColor = TimeLockTheme.statusColors.onStatusActiveContainer
                            ),
                            shape = TimeLockTheme.shapes.full
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Request Extra Time",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(TimeLockTheme.spacing.gutterSm))
                            Text(text = "Request extra time from partner", style = TimeLockTheme.typography.labelLg)
                        }

                        Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterMd))

                        OutlinedButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = TimeLockTheme.spacing.touchTargetMin),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = TimeLockTheme.statusColors.statusBlocked
                            ),
                            shape = TimeLockTheme.shapes.full
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(TimeLockTheme.spacing.gutterSm))
                            Text(text = "Delete limit", style = TimeLockTheme.typography.labelLg)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TimePickerColumn(
    label: String,
    value: Int,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    enabled: Boolean
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = label,
            style = TimeLockTheme.typography.labelMd,
            color = TimeLockTheme.statusColors.statusPaused
        )

        Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))

        IconButton(
            onClick = onIncrement,
            enabled = enabled,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(TimeLockTheme.statusColors.statusActiveContainer)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Increase $label",
                tint = TimeLockTheme.statusColors.onStatusActiveContainer
            )
        }

        Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))

        Text(
            text = String.format(Locale.getDefault(), "%02d", value),
            fontSize = 38.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))

        IconButton(
            onClick = onDecrement,
            enabled = enabled,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(TimeLockTheme.statusColors.statusPausedContainer)
        ) {
            Icon(
                imageVector = Icons.Default.Remove,
                contentDescription = "Decrease $label",
                tint = TimeLockTheme.statusColors.onStatusPausedContainer
            )
        }
    }
}

private fun getAppIcon(context: Context, packageName: String): Drawable? {
    return try {
        context.packageManager.getApplicationIcon(packageName)
    } catch (_: PackageManager.NameNotFoundException) {
        null
    }
}

@PreviewScreenSizes
@PreviewFontScale
@Preview(showBackground = true)
@Composable
fun SetLimitScreenPreview() {
    TimeLockTheme {
        SetLimitContent(
            uiState = SetLimitUiState(
                appName = "Instagram",
                packageName = "com.instagram.android",
                hours = 0,
                minutes = 30,
                isLoading = false
            ),
            packageName = "com.instagram.android"
        )
    }
}
