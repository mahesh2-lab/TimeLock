package com.heymahesh.timelock.ui.notifications

import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.viewmodel.compose.viewModel
import com.heymahesh.timelock.data.network.RequestRecord
import com.heymahesh.timelock.ui.components.MaxContentWidthContainer
import com.heymahesh.timelock.ui.components.TimeLockBadge
import com.heymahesh.timelock.ui.components.TimeLockCard
import com.heymahesh.timelock.ui.components.TimeLockPrimaryButton
import com.heymahesh.timelock.ui.theme.TimeLockTheme
import com.heymahesh.timelock.util.AppIconCache

@Composable
fun NotificationScreen(
    viewModel: NotificationViewModel = viewModel(),
    onBackClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    NotificationContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onFilterChange = { filter -> viewModel.setFilter(filter) },
        onApprove = { id -> viewModel.approveRequest(id) },
        onDeny = { id -> viewModel.denyRequest(id) },
        onRefresh = { viewModel.loadRequests() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationContent(
    uiState: NotificationUiState,
    onBackClick: () -> Unit = {},
    onFilterChange: (String) -> Unit = {},
    onApprove: (String) -> Unit = {},
    onDeny: (String) -> Unit = {},
    onRefresh: () -> Unit = {}
) {
    val filteredRequests = remember(uiState.requests, uiState.selectedFilter) {
        when (uiState.selectedFilter) {
            "PENDING" -> uiState.requests.filter { it.status == "pending" }
            "APPROVED" -> uiState.requests.filter { it.status == "approved" }
            "DENIED" -> uiState.requests.filter { it.status == "denied" }
            else -> uiState.requests
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Notifications", style = TimeLockTheme.typography.titleLg) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { paddingValues ->
        MaxContentWidthContainer(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .imePadding()
                .padding(horizontal = TimeLockTheme.spacing.pageMargin),
            maxWidth = 600.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Filter Pills Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = TimeLockTheme.spacing.gutterSm),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val filters = listOf("ALL" to "All", "PENDING" to "Pending", "APPROVED" to "Approved", "DENIED" to "Denied")
                    filters.forEach { (key, label) ->
                        val isSelected = uiState.selectedFilter == key
                        androidx.compose.material3.FilterChip(
                            selected = isSelected,
                            onClick = { onFilterChange(key) },
                            label = { Text(label, style = TimeLockTheme.typography.labelSm) },
                            shape = TimeLockTheme.shapes.full
                        )
                    }
                }

                if (uiState.isLoading && uiState.requests.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = TimeLockTheme.statusColors.statusActive)
                    }
                } else if (filteredRequests.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = TimeLockTheme.statusColors.statusPaused
                            )
                            Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))
                            Text(
                                text = "No records found",
                                style = TimeLockTheme.typography.titleLg,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Time requests and records from both partners appear here.",
                                style = TimeLockTheme.typography.bodyMd,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterMd)
                    ) {
                        items(
                            items = filteredRequests,
                            key = { it.id }
                        ) { req ->
                            RequestCardItem(
                                request = req,
                                onApprove = { onApprove(req.id) },
                                onDeny = { onDeny(req.id) }
                            )
                        }

                        item {
                            Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RequestCardItem(
    request: RequestRecord,
    onApprove: () -> Unit,
    onDeny: () -> Unit
) {
    val context = LocalContext.current
    val appName = remember(request.appPackage) {
        getAppName(context, request.appPackage)
    }
    val appIconDrawable = remember(request.appPackage) {
        AppIconCache.getIcon(context, request.appPackage)
    }

    TimeLockCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Header Row: App Icon + App Name + Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // App Icon Box
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(TimeLockTheme.shapes.md)
                        .background(TimeLockTheme.statusColors.statusActiveContainer),
                    contentAlignment = Alignment.Center
                ) {
                    if (appIconDrawable != null) {
                        Image(
                            bitmap = appIconDrawable.toBitmap().asImageBitmap(),
                            contentDescription = appName,
                            modifier = Modifier.size(32.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.HourglassTop,
                            contentDescription = null,
                            tint = TimeLockTheme.statusColors.onStatusActiveContainer,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(TimeLockTheme.spacing.gutterSm))

                // App Name & Minutes requested
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = appName,
                        style = TimeLockTheme.typography.titleLg,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "+${request.minutes} minutes requested",
                        style = TimeLockTheme.typography.labelLg,
                        color = MaterialTheme.colorScheme.primary
                    )
                    val formattedTime = remember(request.createdAt) {
                        formatRequestDateTime(request.createdAt)
                    }
                    if (formattedTime.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = formattedTime,
                            style = TimeLockTheme.typography.bodyMd,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.width(TimeLockTheme.spacing.gutterXs))

                // Status Badge (Non-wrapping single line)
                when (request.status) {
                    "pending" -> TimeLockBadge(
                        text = "Pending",
                        containerColor = TimeLockTheme.statusColors.statusWarningContainer,
                        contentColor = TimeLockTheme.statusColors.onStatusWarningContainer
                    )
                    "approved" -> TimeLockBadge(
                        text = "Approved",
                        containerColor = TimeLockTheme.statusColors.statusActiveContainer,
                        contentColor = TimeLockTheme.statusColors.onStatusActiveContainer
                    )
                    "denied" -> TimeLockBadge(
                        text = "Denied",
                        containerColor = TimeLockTheme.statusColors.statusBlockedContainer,
                        contentColor = TimeLockTheme.statusColors.onStatusBlockedContainer
                    )
                    else -> TimeLockBadge(
                        text = "Expired",
                        containerColor = TimeLockTheme.statusColors.statusPausedContainer,
                        contentColor = TimeLockTheme.statusColors.statusPaused
                    )
                }
            }

            // Reason Text (if present and not "null")
            val cleanReason = request.reason?.trim()
            if (!cleanReason.isNullOrBlank() && cleanReason != "null") {
                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))
                Text(
                    text = "Reason: \"$cleanReason\"",
                    style = TimeLockTheme.typography.bodyMd,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Pending Action Buttons
            if (request.status == "pending") {
                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterMd))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterSm)
                ) {
                    TimeLockPrimaryButton(
                        text = "Approve ${request.minutes}m",
                        onClick = onApprove,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = onDeny,
                        modifier = Modifier.weight(1f),
                        shape = TimeLockTheme.shapes.full
                    ) {
                        Text("Deny", style = TimeLockTheme.typography.labelLg, color = TimeLockTheme.statusColors.statusBlocked)
                    }
                }
            }
        }
    }
}

private fun getAppName(context: Context, packageName: String): String {
    return try {
        val pm = context.packageManager
        val appInfo = pm.getApplicationInfo(packageName, 0)
        pm.getApplicationLabel(appInfo).toString()
    } catch (_: Exception) {
        val parts = packageName.split(".")
        val lastPart = parts.lastOrNull()?.replaceFirstChar { it.uppercase() } ?: packageName
        when {
            packageName.contains("googlequicksearchbox", ignoreCase = true) -> "Google"
            packageName.contains("whatsapp", ignoreCase = true) -> "WhatsApp"
            packageName.contains("youtube", ignoreCase = true) -> "YouTube"
            packageName.contains("instagram", ignoreCase = true) -> "Instagram"
            packageName.contains("chrome", ignoreCase = true) -> "Chrome"
            else -> lastPart
        }
    }
}

private fun formatRequestDateTime(isoString: String): String {
    if (isoString.isBlank()) return ""
    return try {
        val instant = java.time.Instant.parse(isoString)
        val localDateTime = java.time.LocalDateTime.ofInstant(instant, java.time.ZoneId.systemDefault())
        val now = java.time.LocalDateTime.now()
        val duration = java.time.Duration.between(localDateTime, now)

        val minutesAgo = duration.toMinutes()
        when {
            minutesAgo < 1 -> "Just now"
            minutesAgo < 60 -> "${minutesAgo}m ago"
            localDateTime.toLocalDate().isEqual(now.toLocalDate()) -> {
                val timeFormatter = java.time.format.DateTimeFormatter.ofPattern("hh:mm a")
                "Today, ${localDateTime.format(timeFormatter)}"
            }
            localDateTime.toLocalDate().isEqual(now.toLocalDate().minusDays(1)) -> {
                val timeFormatter = java.time.format.DateTimeFormatter.ofPattern("hh:mm a")
                "Yesterday, ${localDateTime.format(timeFormatter)}"
            }
            else -> {
                val dateFormatter = java.time.format.DateTimeFormatter.ofPattern("MMM d, hh:mm a")
                localDateTime.format(dateFormatter)
            }
        }
    } catch (_: Exception) {
        isoString.take(16).replace("T", " ")
    }
}
