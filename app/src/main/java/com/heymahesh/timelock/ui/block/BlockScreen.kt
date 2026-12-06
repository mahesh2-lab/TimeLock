package com.heymahesh.timelock.ui.block

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.heymahesh.timelock.data.messages.MessagePicker
import com.heymahesh.timelock.data.preferences.Personalization
import com.heymahesh.timelock.ui.components.MaxContentWidthContainer
import com.heymahesh.timelock.ui.components.TimeLockPrimaryButton
import com.heymahesh.timelock.ui.theme.TimeLockTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun BlockScreen(
    packageName: String,
    appName: String,
    usedMs: Long,
    limitMs: Long,
    resetHour: Int,
    strictMode: Boolean,
    personalization: Personalization = Personalization(),
    onGoHome: () -> Unit,
    onNeedMoreTime: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()
    val messagePicker = remember { MessagePicker() }
    var showRequestDialog by remember { mutableStateOf(false) }

    val blockMessage = remember(packageName) {
        messagePicker.pickBlockMessage(personalization, appName)
    }

    var timeRemainingMs by remember {
        mutableLongStateOf(calculateRemainingMsToReset(resetHour))
    }

    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isVisible = true
    }

    LaunchedEffect(resetHour) {
        while (true) {
            timeRemainingMs = calculateRemainingMsToReset(resetHour)
            delay(1000)
        }
    }

    // Breathing pulse animation for circular ring icon
    val infiniteTransition = rememberInfiniteTransition(label = "pulseTransition")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Scaffold(
        contentWindowInsets = WindowInsets.statusBars
    ) { paddingValues ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                MaxContentWidthContainer(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = TimeLockTheme.spacing.pageMargin),
                    maxWidth = 480.dp
                ) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        val currentMaxHeight = maxHeight
                        val timerSize = (currentMaxHeight * 0.30f).coerceIn(140.dp, 210.dp)

                        AnimatedVisibility(
                            visible = isVisible,
                            enter = fadeIn(animationSpec = tween(500)) + scaleIn(initialScale = 0.92f, animationSpec = tween(500, easing = FastOutSlowInEasing)),
                            exit = fadeOut() + scaleOut()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = TimeLockTheme.spacing.gutterLg),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))

                                // Top Badge Pill
                                Surface(
                                    shape = TimeLockTheme.shapes.full,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier.clip(TimeLockTheme.shapes.full)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.onSurface),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Lock,
                                                contentDescription = "Locked",
                                                tint = MaterialTheme.colorScheme.surface,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "$appName · Daily limit reached",
                                            style = TimeLockTheme.typography.labelLg,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

                                // Headline
                                val userName = personalization.userName.ifBlank { "Alex" }
                                Text(
                                    text = "Nice work today, $userName.\nThat's your limit.",
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 34.sp,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onBackground
                                )

                                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

                                // Animated Circular Countdown Ring
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(timerSize)
                                        .scale(pulseScale)
                                ) {
                                    // Background ring
                                    CircularProgressIndicator(
                                        progress = { 1f },
                                        modifier = Modifier.size(timerSize),
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        strokeWidth = 12.dp
                                    )

                                    val resetDurationMs = 24 * 60 * 60 * 1000L
                                    val targetProgress = (timeRemainingMs.toFloat() / resetDurationMs.toFloat()).coerceIn(0.05f, 1f)
                                    val animatedProgress by animateFloatAsState(
                                        targetValue = targetProgress,
                                        animationSpec = tween(durationMillis = 1000, easing = LinearEasing),
                                        label = "animatedProgress"
                                    )

                                    CircularProgressIndicator(
                                        progress = { animatedProgress },
                                        modifier = Modifier.size(timerSize),
                                        color = TimeLockTheme.statusColors.statusActive,
                                        strokeWidth = 12.dp
                                    )

                                    // Center text with Animated Content for timer digits
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = "UNLOCKS IN",
                                            style = TimeLockTheme.typography.labelSm,
                                            color = TimeLockTheme.statusColors.statusPaused,
                                            letterSpacing = 1.5.sp
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))

                                        AnimatedContent(
                                            targetState = formatCountdown(timeRemainingMs),
                                            transitionSpec = {
                                                fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
                                            },
                                            label = "countdownAnimation"
                                        ) { countdownText ->
                                            Text(
                                                text = countdownText,
                                                fontSize = 32.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(2.dp))

                                        val amPm = if (resetHour >= 12) "PM" else "AM"
                                        val displayHour = when {
                                            resetHour == 0 -> 12
                                            resetHour > 12 -> resetHour - 12
                                            else -> resetHour
                                        }
                                        val formattedResetTime = String.format("%02d:00 %s", displayHour, amPm)
                                        Text(
                                            text = "Tomorrow at $formattedResetTime",
                                            style = TimeLockTheme.typography.labelSm,
                                            color = TimeLockTheme.statusColors.statusPaused
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

                                // Supportive Message Quote
                                Text(
                                    text = blockMessage,
                                    style = TimeLockTheme.typography.bodyLg,
                                    textAlign = TextAlign.Center,
                                    color = TimeLockTheme.statusColors.statusPaused,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = TimeLockTheme.spacing.gutterMd)
                                )

                                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

                                // Action Buttons Column
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterMd)
                                ) {
                                    // Primary Close App Button
                                    TimeLockPrimaryButton(
                                        text = "Close $appName",
                                        onClick = onGoHome,
                                        modifier = Modifier.fillMaxWidth(),
                                        containerColor = TimeLockTheme.statusColors.statusActive,
                                        contentColor = TimeLockTheme.statusColors.onStatusActive
                                    )

                                    if (personalization.friendName.isNotBlank() && personalization.friendName != "Friend") {
                                        Text(
                                            text = "Accountability Partner: ${personalization.friendName}",
                                            style = TimeLockTheme.typography.labelLg,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }

                                    // Need more time link if not in strict mode
                                    // Need more time link if not in strict mode
                                    if (!strictMode) {
                                        TextButton(
                                            onClick = {
                                                if (personalization.friendName.isNotBlank()) {
                                                    showRequestDialog = true
                                                } else {
                                                    onNeedMoreTime()
                                                }
                                            },
                                            modifier = Modifier.align(Alignment.CenterHorizontally)
                                        ) {
                                            Text(
                                                text = "Need more time?",
                                                style = TimeLockTheme.typography.labelLg,
                                                color = TimeLockTheme.statusColors.statusActive,
                                                textDecoration = TextDecoration.Underline
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRequestDialog) {
        RequestExtraTimeDialog(
            appName = appName,
            friendName = personalization.friendName,
            onDismiss = { showRequestDialog = false },
            onRequestSent = { minutes, reason ->
                coroutineScope.launch {
                    val app = com.heymahesh.timelock.TimeLockApplication.instance
                    val res = com.heymahesh.timelock.data.network.TimeLockApiClient.createTimeRequest(
                        context = context,
                        appPackage = packageName,
                        minutes = minutes,
                        reason = reason
                    )
                    res.fold(
                        onSuccess = { req ->
                            val entity = com.heymahesh.timelock.data.local.entity.TimeRequestEntity(
                                id = req.id,
                                pairId = req.pairId,
                                appPackage = req.appPackage,
                                appName = appName,
                                minutes = req.minutes,
                                approvedMinutes = req.approvedMinutes,
                                reason = req.reason,
                                status = req.status,
                                isSentByMe = true,
                                createdAt = req.createdAt,
                                decidedAt = req.decidedAt
                            )
                            app.timeRequestRepository.saveRequest(entity)
                            Toast.makeText(context, "Request sent to ${personalization.friendName.ifBlank { "your partner" }}!", Toast.LENGTH_LONG).show()
                        },
                        onFailure = { err ->
                            val localEntity = com.heymahesh.timelock.data.local.entity.TimeRequestEntity(
                                id = java.util.UUID.randomUUID().toString(),
                                appPackage = packageName,
                                appName = appName,
                                minutes = minutes,
                                reason = reason,
                                status = "pending",
                                isSentByMe = true,
                                createdAt = java.time.Instant.now().toString()
                            )
                            app.timeRequestRepository.saveRequest(localEntity)
                            Toast.makeText(context, "Request recorded locally (${err.message ?: "Server offline"})", Toast.LENGTH_LONG).show()
                        }
                    )
                }
            }
        )
    }
}

@Composable
private fun RequestExtraTimeDialog(
    appName: String,
    friendName: String,
    onDismiss: () -> Unit,
    onRequestSent: (minutes: Int, reason: String?) -> Unit
) {
    var selectedMinutes by remember { mutableStateOf(15) }
    var reasonText by remember { mutableStateOf("") }
    val options = listOf(5, 10, 15, 30)

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Request Extra Time",
                style = TimeLockTheme.typography.titleLg
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterSm)
            ) {
                Text(
                    text = "Ask ${friendName.ifBlank { "your partner" }} for more time on $appName.",
                    style = TimeLockTheme.typography.bodyMd,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "Select minutes:",
                    style = TimeLockTheme.typography.labelLg
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterXs)
                ) {
                    options.forEach { min ->
                        val isSelected = selectedMinutes == min
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(TimeLockTheme.shapes.md)
                                .background(
                                    if (isSelected) TimeLockTheme.statusColors.statusActiveContainer
                                    else MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                                .clickable { selectedMinutes = min }
                                .padding(vertical = TimeLockTheme.spacing.gutterSm),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${min}m",
                                style = TimeLockTheme.typography.labelLg,
                                color = if (isSelected) TimeLockTheme.statusColors.onStatusActiveContainer
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                androidx.compose.material3.OutlinedTextField(
                    value = reasonText,
                    onValueChange = { reasonText = it },
                    label = { Text("Reason (optional)") },
                    placeholder = { Text("e.g. Need to finish work message") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = TimeLockTheme.shapes.md
                )
            }
        },
        confirmButton = {
            TimeLockPrimaryButton(
                text = "Send Request",
                onClick = {
                    onRequestSent(selectedMinutes, reasonText.trim().ifBlank { null })
                    onDismiss()
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", style = TimeLockTheme.typography.labelLg)
            }
        }
    )
}

private fun calculateRemainingMsToReset(resetHour: Int): Long {
    val now = LocalDateTime.now()
    var target = LocalDate.now().atTime(LocalTime.of(resetHour, 0))
    if (!now.isBefore(target)) {
        target = target.plusDays(1)
    }
    return Duration.between(now, target).toMillis().coerceAtLeast(0L)
}

private fun formatCountdown(ms: Long): String {
    val seconds = (ms / 1000) % 60
    val minutes = (ms / (1000 * 60)) % 60
    val hours = (ms / (1000 * 60 * 60))
    return String.format("%02d:%02d:%02d", hours, minutes, seconds)
}

@PreviewScreenSizes
@PreviewFontScale
@Preview(showBackground = true)
@Composable
fun BlockScreenPreview() {
    TimeLockTheme {
        BlockScreen(
            packageName = "com.instagram.android",
            appName = "Instagram",
            usedMs = 7_200_000L,
            limitMs = 7_200_000L,
            resetHour = 0,
            strictMode = false,
            personalization = Personalization(
                userName = "Alex",
                friendName = "Sam",
                friendCode = "482915"
            ),
            onGoHome = {},
            onNeedMoreTime = {}
        )
    }
}
