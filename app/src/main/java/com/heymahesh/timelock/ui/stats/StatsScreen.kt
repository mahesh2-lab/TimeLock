package com.heymahesh.timelock.ui.stats

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.viewmodel.compose.viewModel
import com.heymahesh.timelock.ui.components.MaxContentWidthContainer
import com.heymahesh.timelock.ui.components.TimeLockBadge
import com.heymahesh.timelock.ui.components.TimeLockCard
import com.heymahesh.timelock.ui.theme.TimeLockTheme
import java.time.LocalDate

@Composable
fun StatsScreen(
    viewModel: StatsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    StatsContent(
        uiState = uiState,
        context = context,
        onTimeFrameSelected = { viewModel.setTimeFrame(it) },
        onBarSelected = { viewModel.selectBarDate(it) }
    )
}

@Composable
fun StatsContent(
    uiState: StatsUiState,
    context: Context = LocalContext.current,
    onTimeFrameSelected: (StatsTimeFrame) -> Unit = {},
    onBarSelected: (LocalDate) -> Unit = {}
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        MaxContentWidthContainer(
            modifier = Modifier.fillMaxSize(),
            maxWidth = 840.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(TimeLockTheme.spacing.pageMargin)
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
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
                            onClick = { onTimeFrameSelected(frame) },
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

                // Weekly Activity Chart Card
                val chartTitle = when (uiState.timeFrame) {
                    StatsTimeFrame.TODAY -> "Today's Activity"
                    StatsTimeFrame.WEEK -> "Weekly Activity"
                    StatsTimeFrame.MONTH -> "Monthly Activity"
                }

                val selectedBar = uiState.weeklyBarData.find { it.date == uiState.selectedBarDate }
                    ?: uiState.weeklyBarData.find { it.isToday }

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

                        Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))

                        // Selected Bar Tooltip
                        AnimatedVisibility(
                            visible = selectedBar != null,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            if (selectedBar != null) {
                                Surface(
                                    shape = TimeLockTheme.shapes.md,
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = TimeLockTheme.spacing.gutterSm)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(
                                                text = selectedBar.fullDateLabel,
                                                style = TimeLockTheme.typography.titleMd,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            val usedMin = (selectedBar.totalUsedMs / (1000 * 60)).toInt()
                                            Text(
                                                text = if (usedMin > 0) "${formatMin(usedMin)} screen time" else "No screen time recorded",
                                                style = TimeLockTheme.typography.bodyMd,
                                                color = TimeLockTheme.statusColors.statusPaused
                                            )
                                        }

                                        if (selectedBar.isOverLimit) {
                                            TimeLockBadge(
                                                text = "Limit exceeded",
                                                containerColor = TimeLockTheme.statusColors.statusBlockedContainer,
                                                contentColor = TimeLockTheme.statusColors.onStatusBlockedContainer
                                            )
                                        } else {
                                            TimeLockBadge(
                                                text = "Under limit",
                                                containerColor = TimeLockTheme.statusColors.statusActiveContainer,
                                                contentColor = TimeLockTheme.statusColors.onStatusActiveContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterXs))

                        // Bars
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            uiState.weeklyBarData.forEach { bar ->
                                val fraction = if (uiState.maxBarMs > 0) {
                                    (bar.totalUsedMs.toFloat() / uiState.maxBarMs.toFloat()).coerceIn(0.08f, 1f)
                                } else 0.08f

                                val isSelected = bar.date == selectedBar?.date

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
                                        .clickable { onBarSelected(bar.date) }
                                ) {
                                    if (bar.totalUsedMs > 0) {
                                        val usedMin = (bar.totalUsedMs / (1000 * 60)).toInt()
                                        Text(
                                            text = "${usedMin}m",
                                            style = TimeLockTheme.typography.labelSm,
                                            color = if (isSelected) TimeLockTheme.statusColors.statusActive else TimeLockTheme.statusColors.statusPaused
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                    }

                                    Box(
                                        modifier = Modifier
                                            .width(22.dp)
                                            .fillMaxHeight(fraction)
                                            .clip(TimeLockTheme.shapes.sm)
                                            .background(barColor)
                                            .then(
                                                if (isSelected) {
                                                    Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, TimeLockTheme.shapes.sm)
                                                } else Modifier
                                            )
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = bar.dayLabel,
                                        style = TimeLockTheme.typography.labelLg,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (bar.isToday || isSelected) TimeLockTheme.statusColors.statusActive else TimeLockTheme.statusColors.statusPaused
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

                // Streak Card
                val streakTitle = if (uiState.streakDays == 1) "1 day streak" else "${uiState.streakDays} days streak"
                val badgeText = when {
                    uiState.streakDays >= 7 -> "Phone Ninja"
                    uiState.streakDays >= 3 -> "Scroll Survivor"
                    uiState.streakDays >= 1 -> "Focus Starter"
                    else -> null
                }

                val streakDesc = if (uiState.streakDays > 0) {
                    "Great job! Stayed under all daily app limits."
                } else {
                    "App limit reached today! Streak reset. Stay under limit tomorrow to start a new streak."
                }

                TimeLockCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = if (uiState.streakDays > 0) TimeLockTheme.statusColors.statusActiveContainer else TimeLockTheme.statusColors.statusWarningContainer
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(if (uiState.streakDays > 0) TimeLockTheme.statusColors.statusActive else TimeLockTheme.statusColors.statusWarning),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = "Streak",
                                tint = if (uiState.streakDays > 0) TimeLockTheme.statusColors.onStatusActive else TimeLockTheme.statusColors.onStatusWarning,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(TimeLockTheme.spacing.gutterLg))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = streakTitle,
                                    style = TimeLockTheme.typography.titleLg,
                                    color = if (uiState.streakDays > 0) TimeLockTheme.statusColors.onStatusActiveContainer else TimeLockTheme.statusColors.onStatusWarningContainer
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
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = streakDesc,
                                style = TimeLockTheme.typography.bodyMd,
                                color = if (uiState.streakDays > 0) TimeLockTheme.statusColors.onStatusActiveContainer else TimeLockTheme.statusColors.onStatusWarningContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

                // Saved Focus Time Card
                val timeSavedMin = (uiState.totalTimeSavedMs / (1000 * 60)).toInt()
                val equivalencyMessage = remember(timeSavedMin) {
                    getEquivalencyMessage(timeSavedMin)
                }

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
                            text = equivalencyMessage,
                            style = TimeLockTheme.typography.titleMd,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

                // App Breakdown Section
                Text(
                    text = "App breakdown",
                    style = TimeLockTheme.typography.titleLg,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))

                if (uiState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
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
                            .padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.BarChart,
                            contentDescription = null,
                            modifier = Modifier.size(56.dp),
                            tint = TimeLockTheme.statusColors.statusPaused
                        )
                        Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterMd))
                        Text(
                            text = "No apps configured",
                            style = TimeLockTheme.typography.titleLg,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterXs))
                        Text(
                            text = "Set limits for your apps to view detailed breakdown stats here.",
                            style = TimeLockTheme.typography.bodyMd,
                            color = TimeLockTheme.statusColors.statusPaused
                        )
                    }
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterMd)
                    ) {
                        uiState.items.forEach { item ->
                            AppStatRow(item = item, context = context)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))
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
    val usedMin = (item.usedMs / (1000 * 60)).toInt()
    val savedMin = (item.savedMs / (1000 * 60)).toInt()
    val limitMs = item.limitMin * 60 * 1000L

    val progress = if (limitMs > 0) {
        (item.usedMs.toFloat() / limitMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    TimeLockCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (appIcon != null) {
                Image(
                    bitmap = appIcon.toBitmap(96, 96).asImageBitmap(),
                    contentDescription = item.appName,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(TimeLockTheme.shapes.md)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(TimeLockTheme.shapes.md)
                        .background(TimeLockTheme.statusColors.statusActiveContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.appName.take(1).uppercase(),
                        style = TimeLockTheme.typography.titleLg,
                        color = TimeLockTheme.statusColors.onStatusActiveContainer
                    )
                }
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
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    when {
                        item.isOverLimit -> {
                            TimeLockBadge(
                                text = "Limit reached",
                                containerColor = TimeLockTheme.statusColors.statusBlockedContainer,
                                contentColor = TimeLockTheme.statusColors.onStatusBlockedContainer
                            )
                        }
                        item.hasLimit && progress >= 0.8f -> {
                            TimeLockBadge(
                                text = "Near limit",
                                containerColor = TimeLockTheme.statusColors.statusWarningContainer,
                                contentColor = TimeLockTheme.statusColors.onStatusWarningContainer
                            )
                        }
                        item.hasLimit -> {
                            TimeLockBadge(
                                text = "On track",
                                containerColor = TimeLockTheme.statusColors.statusActiveContainer,
                                contentColor = TimeLockTheme.statusColors.onStatusActiveContainer
                            )
                        }
                        else -> {
                            TimeLockBadge(
                                text = "No limit",
                                containerColor = TimeLockTheme.statusColors.statusPausedContainer,
                                contentColor = TimeLockTheme.statusColors.onStatusPausedContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterXs))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(TimeLockTheme.shapes.full),
                    color = when {
                        item.isOverLimit -> TimeLockTheme.statusColors.statusBlocked
                        progress >= 0.8f -> TimeLockTheme.statusColors.statusWarning
                        else -> TimeLockTheme.statusColors.statusActive
                    }
                )

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterXs))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (item.limitMin > 0) {
                            "${formatMin(usedMin)} used / ${formatMin(item.limitMin)} limit"
                        } else {
                            "${formatMin(usedMin)} used"
                        },
                        style = TimeLockTheme.typography.labelSm,
                        color = TimeLockTheme.statusColors.statusPaused
                    )

                    if (item.hasLimit && savedMin > 0) {
                        Text(
                            text = "${formatMin(savedMin)} saved",
                            style = TimeLockTheme.typography.labelSm,
                            color = TimeLockTheme.statusColors.statusActive
                        )
                    }
                }
            }
        }
    }
}

private fun getEquivalencyMessage(timeSavedMin: Int): String {
    return when {
        timeSavedMin >= 120 -> "You saved ${formatMin(timeSavedMin)} focus time! That's equal to a full feature movie!"
        timeSavedMin >= 60 -> "You saved ${formatMin(timeSavedMin)} focus time! That's equal to a full podcast episode!"
        timeSavedMin >= 30 -> "You saved ${formatMin(timeSavedMin)} focus time! That's equal to a TV show episode!"
        timeSavedMin >= 10 -> "You saved ${formatMin(timeSavedMin)} focus time! That's equal to a brisk power walk!"
        timeSavedMin > 0 -> "You saved ${formatMin(timeSavedMin)} focus time today! Every focus minute adds up."
        else -> "Keep your screen time under control to save focus time today!"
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
fun StatsScreenPreview() {
    TimeLockTheme {
        StatsContent(
            uiState = StatsUiState(
                timeFrame = StatsTimeFrame.TODAY,
                totalTimeUsedMs = 45 * 60 * 1000L,
                totalTimeSavedMs = 60 * 60 * 1000L,
                streakDays = 3,
                isLoading = false,
                weeklyBarData = listOf(
                    DailyBarData("M", "Monday, Nov 30", java.time.LocalDate.now().minusDays(1), 30 * 60 * 1000L, isOverLimit = false, isToday = false),
                    DailyBarData("T", "Tuesday, Dec 1 (Today)", java.time.LocalDate.now(), 45 * 60 * 1000L, isOverLimit = false, isToday = true)
                ),
                items = listOf(
                    AppUsageStatItem("com.instagram.android", "Instagram", 15 * 60 * 1000L, 30, savedMs = 15 * 60 * 1000L, hasLimit = true, isOverLimit = false),
                    AppUsageStatItem("com.google.android.youtube", "YouTube", 0L, 60, savedMs = 60 * 60 * 1000L, hasLimit = true, isOverLimit = false)
                )
            )
        )
    }
}
