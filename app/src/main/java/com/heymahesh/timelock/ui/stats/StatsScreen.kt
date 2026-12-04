package com.heymahesh.timelock.ui.stats

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.viewmodel.compose.viewModel
import com.heymahesh.timelock.ui.components.MaxContentWidthContainer
import com.heymahesh.timelock.ui.components.TimeLockBadge
import com.heymahesh.timelock.ui.components.TimeLockCard
import com.heymahesh.timelock.ui.theme.TimeLockTheme

@Composable
fun StatsScreen(
    viewModel: StatsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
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

                Text(
                    text = "Usage stats",
                    style = TimeLockTheme.typography.headlineLgMobile,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterMd))

                // Timeframe Segmented Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterSm)
                ) {
                    listOf(
                        StatsTimeFrame.TODAY to "Today",
                        StatsTimeFrame.WEEK to "This week",
                        StatsTimeFrame.MONTH to "This month"
                    ).forEach { (frame, label) ->
                        val isSelected = uiState.timeFrame == frame
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.setTimeFrame(frame) },
                            label = { Text(text = label, style = TimeLockTheme.typography.labelLg) },
                            shape = TimeLockTheme.shapes.full,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TimeLockTheme.statusColors.statusActive,
                                selectedLabelColor = TimeLockTheme.statusColors.onStatusActive
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

                // Bar Chart Card
                val chartTitle = when (uiState.timeFrame) {
                    StatsTimeFrame.TODAY -> "Today's Activity"
                    StatsTimeFrame.WEEK -> "Weekly Activity"
                    StatsTimeFrame.MONTH -> "Monthly Activity"
                }

                TimeLockCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = chartTitle,
                            style = TimeLockTheme.typography.titleLg,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterMd))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            uiState.weeklyBarData.forEach { bar ->
                                val fraction = if (uiState.maxBarMs > 0) {
                                    (bar.totalUsedMs.toFloat() / uiState.maxBarMs.toFloat()).coerceIn(0.06f, 1f)
                                } else 0.06f

                                val barColor = when {
                                    bar.isOverLimit -> TimeLockTheme.statusColors.statusBlocked
                                    bar.isToday -> TimeLockTheme.statusColors.statusActive
                                    else -> TimeLockTheme.statusColors.statusActiveContainer
                                }

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                ) {
                                    if (bar.totalUsedMs > 0) {
                                        val usedMin = (bar.totalUsedMs / (1000 * 60)).toInt()
                                        Text(
                                            text = "${usedMin}m",
                                            style = TimeLockTheme.typography.labelSm,
                                            color = TimeLockTheme.statusColors.statusPaused
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                    }

                                    Box(
                                        modifier = Modifier
                                            .width(20.dp)
                                            .fillMaxHeight(fraction)
                                            .clip(TimeLockTheme.shapes.sm)
                                            .background(barColor)
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = bar.dayLabel,
                                        style = TimeLockTheme.typography.labelLg,
                                        color = if (bar.isToday) TimeLockTheme.statusColors.statusActive else TimeLockTheme.statusColors.statusPaused
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

                // Streak Card with Badges
                val streakTitle = if (uiState.streakDays == 1) "1 day streak" else "${uiState.streakDays} days streak"
                val badgeText = when {
                    uiState.streakDays >= 7 -> "Phone Ninja 🥷"
                    uiState.streakDays >= 3 -> "Scroll Survivor 🛡️"
                    else -> null
                }

                val streakDesc = if (uiState.streakDays > 0) {
                    "Great job! Stayed under all daily limits."
                } else {
                    "Stay under all your daily limits today to build a streak!"
                }

                TimeLockCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = TimeLockTheme.statusColors.statusActiveContainer
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(TimeLockTheme.statusColors.statusActive),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = "Streak",
                                tint = TimeLockTheme.statusColors.onStatusActive,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(TimeLockTheme.spacing.gutterLg))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = streakTitle,
                                    style = TimeLockTheme.typography.titleLg,
                                    color = TimeLockTheme.statusColors.onStatusActiveContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (badgeText != null) {
                                    Spacer(modifier = Modifier.width(TimeLockTheme.spacing.gutterSm))
                                    TimeLockBadge(
                                        text = badgeText,
                                        containerColor = TimeLockTheme.statusColors.statusActive,
                                        contentColor = TimeLockTheme.statusColors.onStatusActive
                                    )
                                }
                            }
                            Text(
                                text = streakDesc,
                                style = TimeLockTheme.typography.bodyMd,
                                color = TimeLockTheme.statusColors.onStatusActiveContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

                // Movie Time Equivalence Card
                val timeSavedMin = (uiState.totalTimeUsedMs / (1000 * 60)).toInt()
                TimeLockCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Movie,
                            contentDescription = null,
                            tint = TimeLockTheme.statusColors.statusActive,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(TimeLockTheme.spacing.gutterMd))
                        Text(
                            text = "You got back ${formatMin(timeSavedMin)} in this view! That's a whole movie! 🎬",
                            style = TimeLockTheme.typography.titleMd,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

                // Loading State, List, or Empty State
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
                                text = "Analyzing usage stats...",
                                style = TimeLockTheme.typography.bodyMd,
                                color = TimeLockTheme.statusColors.statusPaused
                            )
                        }
                    }
                } else if (uiState.items.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))
                        Text(
                            text = "No stats yet",
                            style = TimeLockTheme.typography.titleLg,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterXs))
                        Text(
                            text = "Stats will appear after your first day of usage.",
                            style = TimeLockTheme.typography.bodyMd,
                            color = TimeLockTheme.statusColors.statusPaused
                        )
                    }
                } else {
                    Text(
                        text = "App breakdown",
                        style = TimeLockTheme.typography.titleLg,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))

                    BoxWithConstraints(modifier = Modifier.weight(1f)) {
                        val isWide = maxWidth >= 600.dp
                        if (isWide) {
                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(minSize = 340.dp),
                                horizontalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterLg),
                                verticalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterMd)
                            ) {
                                items(uiState.items, key = { it.packageName }) { item ->
                                    AppStatRow(item = item, context = context)
                                }
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterMd)
                            ) {
                                items(uiState.items, key = { it.packageName }) { item ->
                                    AppStatRow(item = item, context = context)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppStatRow(
    item: AppUsageStatItem,
    context: Context
) {
    val appIcon = remember(item.packageName) { getAppIcon(context, item.packageName) }
    val density = LocalDensity.current
    val iconSizePx = remember(density) { with(density) { 40.dp.roundToPx() } }
    val iconBitmap = remember(appIcon, iconSizePx) { appIcon?.toBitmap(iconSizePx, iconSizePx)?.asImageBitmap() }
    val usedMin = (item.usedMs / (1000 * 60)).toInt()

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
                    contentDescription = item.appName,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(TimeLockTheme.shapes.md)
                )
            }
            Spacer(modifier = Modifier.width(TimeLockTheme.spacing.gutterMd))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.appName,
                        style = TimeLockTheme.typography.titleMd,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(TimeLockTheme.spacing.gutterXs))
                    Text(
                        text = formatMin(usedMin),
                        style = TimeLockTheme.typography.labelLg,
                        color = TimeLockTheme.statusColors.statusActive
                    )
                }

                if (item.limitMin > 0) {
                    Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterXs))
                    val progress = (item.usedMs.toFloat() / (item.limitMin * 60 * 1000L)).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(TimeLockTheme.shapes.full),
                        color = if (progress >= 1f) TimeLockTheme.statusColors.statusBlocked else TimeLockTheme.statusColors.statusActive
                    )
                }
            }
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
