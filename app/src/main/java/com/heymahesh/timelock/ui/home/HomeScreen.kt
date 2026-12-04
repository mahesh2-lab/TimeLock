package com.heymahesh.timelock.ui.home

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import com.heymahesh.timelock.ui.theme.fadeSlideIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.viewmodel.compose.viewModel
import com.heymahesh.timelock.domain.model.AppLimit
import com.heymahesh.timelock.ui.block.BlockActivity
import com.heymahesh.timelock.ui.components.MaxContentWidthContainer
import com.heymahesh.timelock.ui.components.TimeLockBadge
import com.heymahesh.timelock.ui.components.TimeLockCard
import com.heymahesh.timelock.ui.components.TimeLockPrimaryButton
import com.heymahesh.timelock.ui.theme.TimeLockTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel(),
    onAddAppLimit: () -> Unit,
    onEditAppLimit: (String) -> Unit,
    onOpenNotifications: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    HomeContent(
        uiState = uiState,
        context = context,
        onAddAppLimit = onAddAppLimit,
        onEditAppLimit = onEditAppLimit,
        onOpenNotifications = onOpenNotifications,
        onToggleLimitEnabled = { limit, enabled -> viewModel.toggleLimitEnabled(limit, enabled) },
        onDeleteLimit = { pkg -> viewModel.deleteLimit(pkg) }
    )
}

@Composable
fun HomeContent(
    uiState: HomeUiState,
    context: Context = LocalContext.current,
    onAddAppLimit: () -> Unit = {},
    onEditAppLimit: (String) -> Unit = {},
    onOpenNotifications: () -> Unit = {},
    onToggleLimitEnabled: (AppLimit, Boolean) -> Unit = { _, _ -> },
    onDeleteLimit: (String) -> Unit = {}
) {
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddAppLimit,
                containerColor = TimeLockTheme.statusColors.statusActive,
                contentColor = TimeLockTheme.statusColors.onStatusActive,
                shape = CircleShape
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Limit")
            }
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { paddingValues ->
        MaxContentWidthContainer(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .statusBarsPadding()
                .padding(horizontal = TimeLockTheme.spacing.pageMargin),
            maxWidth = 840.dp
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

                // Greeting & Summary Header
                val todayStr = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d"))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.greetingText,
                            style = TimeLockTheme.typography.headlineLgMobile,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = todayStr,
                            style = TimeLockTheme.typography.labelLg,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(onClick = onOpenNotifications) {
                        Box {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notifications",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(28.dp)
                            )
                            if (uiState.hasPendingRequests) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .align(Alignment.TopEnd)
                                        .clip(CircleShape)
                                        .background(TimeLockTheme.statusColors.statusBlocked)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.section))

                // Summary Card
                val timeSavedMin = (uiState.timeSavedMs / (1000 * 60)).toInt()
                TimeLockCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${uiState.limitedAppCount} limits active",
                                style = TimeLockTheme.typography.titleLg,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${formatMin(timeSavedMin)} saved today",
                                style = TimeLockTheme.typography.bodyMd,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.section))

                // Loading State, Empty State, or List Content
                if (uiState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = TimeLockTheme.statusColors.statusActive)
                            Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterMd))
                            Text(
                                text = "Loading dashboard...",
                                style = TimeLockTheme.typography.bodyMd,
                                color = TimeLockTheme.statusColors.statusPaused
                            )
                        }
                    }
                } else if (uiState.items.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(TimeLockTheme.statusColors.statusActive.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(40.dp),
                                tint = TimeLockTheme.statusColors.statusActive
                            )
                        }
                        Spacer(modifier = Modifier.height(TimeLockTheme.spacing.section))
                        Text(
                            text = "Add your first limit",
                            style = TimeLockTheme.typography.titleLg,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))
                        Text(
                            text = "Take control of your screen time.",
                            style = TimeLockTheme.typography.bodyLg,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(TimeLockTheme.spacing.section))
                        TimeLockPrimaryButton(
                            text = "Get Started",
                            onClick = onAddAppLimit
                        )
                    }
                } else {
                    BoxWithConstraints(modifier = Modifier.weight(1f)) {
                        val isWide = this.maxWidth >= 600.dp
                        if (isWide) {
                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(minSize = 340.dp),
                                horizontalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterLg),
                                verticalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterLg)
                            ) {
                                itemsIndexed(uiState.items, key = { _, item -> item.limit.packageName }) { index, item ->
                                    AppLimitCard(
                                        item = item,
                                        context = context,
                                        isStrictMode = uiState.isStrictMode,
                                        onCardClick = { onEditAppLimit(item.limit.packageName) },
                                        onToggleEnabled = { enabled -> onToggleLimitEnabled(item.limit, enabled) },
                                        onDelete = { onDeleteLimit(item.limit.packageName) },
                                        modifier = Modifier.fadeSlideIn(index)
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterLg)
                            ) {
                                itemsIndexed(uiState.items, key = { _, item -> item.limit.packageName }) { index, item ->
                                    AppLimitCard(
                                        item = item,
                                        context = context,
                                        isStrictMode = uiState.isStrictMode,
                                        onCardClick = { onEditAppLimit(item.limit.packageName) },
                                        onToggleEnabled = { enabled -> onToggleLimitEnabled(item.limit, enabled) },
                                        onDelete = { onDeleteLimit(item.limit.packageName) },
                                        modifier = Modifier.fadeSlideIn(index)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppLimitCard(
    item: AppLimitCardItem,
    context: Context,
    isStrictMode: Boolean,
    onCardClick: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showMenu by remember { mutableStateOf(false) }
    val appIcon = remember(item.limit.packageName) { getAppIcon(context, item.limit.packageName) }
    val density = LocalDensity.current
    val iconSizePx = remember(density) { with(density) { 48.dp.roundToPx() } }
    val iconBitmap = remember(appIcon, iconSizePx) { appIcon?.toBitmap(iconSizePx, iconSizePx)?.asImageBitmap() }

    val containerColor = when (item.state) {
        CardState.NORMAL -> MaterialTheme.colorScheme.surfaceContainerLow
        CardState.WARNING -> TimeLockTheme.statusColors.statusWarningContainer
        CardState.BLOCKED -> TimeLockTheme.statusColors.statusBlockedContainer
        CardState.PAUSED -> TimeLockTheme.statusColors.statusPausedContainer
    }

    val animatedContainerColor by animateColorAsState(
        targetValue = containerColor,
        animationSpec = tween(durationMillis = TimeLockTheme.motion.stateChangeDurationMs),
        label = "cardContainerColor"
    )

    val contentColor = when (item.state) {
        CardState.NORMAL -> MaterialTheme.colorScheme.onSurface
        CardState.WARNING -> TimeLockTheme.statusColors.onStatusWarningContainer
        CardState.BLOCKED -> TimeLockTheme.statusColors.onStatusBlockedContainer
        CardState.PAUSED -> TimeLockTheme.statusColors.onStatusPausedContainer
    }

    val limitMs = item.limit.dailyLimitMin * 60 * 1000L
    val remainingMs = (limitMs - item.usedMs).coerceAtLeast(0L)
    val targetProgress = if (limitMs > 0) {
        (item.usedMs.toFloat() / limitMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "cardProgress"
    )

    val usedMin = (item.usedMs / (1000 * 60)).toInt()
    val remainingMin = (remainingMs / (1000 * 60)).toInt()

    val remainingBadgeText = if (remainingMs == 0L) {
        "0m left"
    } else if (remainingMin > 0) {
        "${formatMin(remainingMin)} left"
    } else {
        "<1m left"
    }

    val handleCardClick: () -> Unit = {
        if (item.state == CardState.BLOCKED) {
            val intent = Intent(context, BlockActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                putExtra(BlockActivity.EXTRA_PACKAGE_NAME, item.limit.packageName)
                putExtra(BlockActivity.EXTRA_APP_NAME, item.limit.appName)
                putExtra(BlockActivity.EXTRA_USED_MS, item.usedMs)
                putExtra(BlockActivity.EXTRA_LIMIT_MS, limitMs)
            }
            context.startActivity(intent)
        } else {
            onCardClick()
        }
    }

    Box(modifier = modifier) {
        TimeLockCard(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = handleCardClick,
                    onLongClick = { showMenu = true }
                ),
            containerColor = animatedContainerColor,
            contentColor = contentColor
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (iconBitmap != null) {
                    Image(
                        bitmap = iconBitmap,
                        contentDescription = item.limit.appName,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(TimeLockTheme.shapes.md)
                    )
                }
                Spacer(modifier = Modifier.width(TimeLockTheme.spacing.gutterLg))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.limit.appName,
                            style = TimeLockTheme.typography.titleLg,
                            color = contentColor,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(TimeLockTheme.spacing.gutterXs))
                        when (item.state) {
                            CardState.BLOCKED -> Icon(imageVector = Icons.Default.Lock, contentDescription = "Blocked", tint = TimeLockTheme.statusColors.statusBlocked)
                            CardState.WARNING -> TimeLockBadge(text = remainingBadgeText, containerColor = TimeLockTheme.statusColors.statusWarning, contentColor = TimeLockTheme.statusColors.onStatusWarning)
                            CardState.PAUSED -> TimeLockBadge(text = "Paused", containerColor = TimeLockTheme.statusColors.statusPaused, contentColor = TimeLockTheme.statusColors.onStatusPaused)
                            CardState.NORMAL -> TimeLockBadge(text = remainingBadgeText, containerColor = TimeLockTheme.statusColors.statusActiveContainer, contentColor = TimeLockTheme.statusColors.onStatusActiveContainer)
                        }
                    }

                    Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))

                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(TimeLockTheme.shapes.full),
                        color = when (item.state) {
                            CardState.BLOCKED -> TimeLockTheme.statusColors.statusBlocked
                            CardState.WARNING -> TimeLockTheme.statusColors.statusWarning
                            CardState.PAUSED -> TimeLockTheme.statusColors.statusPaused
                            CardState.NORMAL -> TimeLockTheme.statusColors.statusActive
                        }
                    )

                    Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterXs))

                    Text(
                        text = "${formatMin(usedMin)} used / ${formatMin(item.limit.dailyLimitMin)} limit",
                        style = TimeLockTheme.typography.labelSm,
                        color = TimeLockTheme.statusColors.statusPaused,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(TimeLockTheme.spacing.gutterSm))

                Switch(
                    checked = item.limit.enabled,
                    onCheckedChange = onToggleEnabled,
                    enabled = !isStrictMode,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = TimeLockTheme.statusColors.onStatusActive,
                        checkedTrackColor = TimeLockTheme.statusColors.statusActive
                    )
                )
            }
        }

        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false }
        ) {
            DropdownMenuItem(
                text = { Text(if (item.state == CardState.BLOCKED) "View Block Screen" else "Edit limit") },
                onClick = {
                    showMenu = false
                    handleCardClick()
                },
                enabled = !isStrictMode || item.state == CardState.BLOCKED
            )
            DropdownMenuItem(
                text = { Text(if (item.limit.enabled) "Pause" else "Resume") },
                onClick = {
                    showMenu = false
                    onToggleEnabled(!item.limit.enabled)
                },
                enabled = !isStrictMode
            )
            DropdownMenuItem(
                text = { Text("Delete", color = TimeLockTheme.statusColors.statusBlocked) },
                onClick = {
                    showMenu = false
                    onDelete()
                },
                enabled = !isStrictMode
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

private fun formatMin(min: Int): String {
    val h = min / 60
    val m = min % 60
    return if (h > 0) "${h}h ${m}m" else "${m}m"
}

@PreviewScreenSizes
@PreviewFontScale
@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    TimeLockTheme {
        HomeContent(
            uiState = HomeUiState(
                greetingText = "Good afternoon!",
                limitedAppCount = 3,
                timeSavedMs = 45 * 60 * 1000L,
                isLoading = false,
                items = listOf(
                    AppLimitCardItem(
                        limit = AppLimit(packageName = "com.instagram.android", appName = "Instagram", dailyLimitMin = 30),
                        usedMs = 15 * 60 * 1000L,
                        state = CardState.NORMAL
                    )
                )
            )
        )
    }
}
