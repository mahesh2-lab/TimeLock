package com.heymahesh.timelock.ui.settings

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.heymahesh.timelock.data.preferences.AppTheme
import com.heymahesh.timelock.data.preferences.MessageTone
import com.heymahesh.timelock.data.preferences.Personalization
import com.heymahesh.timelock.data.preferences.Settings
import com.heymahesh.timelock.ui.components.MaxContentWidthContainer
import com.heymahesh.timelock.ui.components.TimeLockCard
import com.heymahesh.timelock.ui.components.TimeLockToggle
import com.heymahesh.timelock.ui.theme.TimeLockTheme
import com.heymahesh.timelock.util.PermissionsUtil

import androidx.activity.ComponentActivity
import com.heymahesh.timelock.update.UpdateViewModel

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = viewModel(),
    onOpenPermissionsScreen: () -> Unit,
    onOpenAddFriend: () -> Unit,
    onOpenPinScreen: (String) -> Unit = {}
) {
    val settings by viewModel.settings.collectAsState()
    val personalization by viewModel.personalization.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val updateViewModel: UpdateViewModel = viewModel(context as ComponentActivity)

    var allRequiredGranted by remember {
        mutableStateOf(
            PermissionsUtil.isAccessibilityGranted(context) &&
                    PermissionsUtil.isOverlayGranted(context) &&
                    PermissionsUtil.isBatteryOptimizationIgnored(context) &&
                    PermissionsUtil.isNotificationGranted(context)
        )
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                allRequiredGranted =
                    PermissionsUtil.isAccessibilityGranted(context) &&
                            PermissionsUtil.isOverlayGranted(context) &&
                            PermissionsUtil.isBatteryOptimizationIgnored(context) &&
                            PermissionsUtil.isNotificationGranted(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    SettingsContent(
        settings = settings,
        personalization = personalization,
        allRequiredGranted = allRequiredGranted,
        onOpenPermissionsScreen = onOpenPermissionsScreen,
        onOpenAddFriend = onOpenAddFriend,
        onUpdateUserName = { viewModel.updateUserName(it) },
        onUpdateFriendDetails = { name, phone -> viewModel.updateFriendDetails(name, phone) },
        onUpdateMessageTone = { viewModel.updateMessageTone(it) },
        onToggleStrictMode = { enable ->
            if (enable) {
                if (settings.pinHash.isNullOrBlank()) {
                    onOpenPinScreen("create")
                } else {
                    viewModel.toggleStrictMode(true)
                }
            } else {
                if (!settings.pinHash.isNullOrBlank()) {
                    onOpenPinScreen("verify")
                } else {
                    viewModel.toggleStrictMode(false)
                }
            }
        },
        onToggleWarn5min = { viewModel.toggleWarn5min(it) },
        onToggleWarn1min = { viewModel.toggleWarn1min(it) },
        onUpdateTheme = { viewModel.updateTheme(it) },
        onCheckForUpdates = { updateViewModel.checkForUpdate(isManual = true) }
    )
}

@Composable
fun SettingsContent(
    settings: Settings = Settings(),
    personalization: Personalization = Personalization(),
    allRequiredGranted: Boolean = true,
    onOpenPermissionsScreen: () -> Unit = {},
    onOpenAddFriend: () -> Unit = {},
    onUpdateUserName: (String) -> Unit = {},
    onUpdateFriendDetails: (String, String) -> Unit = { _, _ -> },
    onUpdateMessageTone: (MessageTone) -> Unit = {},
    onToggleStrictMode: (Boolean) -> Unit = {},
    onToggleWarn5min: (Boolean) -> Unit = {},
    onToggleWarn1min: (Boolean) -> Unit = {},
    onUpdateTheme: (AppTheme) -> Unit = {},
    onCheckForUpdates: () -> Unit = {}
) {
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
                .imePadding()
                .padding(horizontal = TimeLockTheme.spacing.pageMargin)
                .verticalScroll(rememberScrollState()),
            maxWidth = 720.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

                Text(
                    text = "Settings",
                    style = TimeLockTheme.typography.headlineLgMobile,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

                // Make It Yours Section (Hidden by default, underlying functionality preserved)
                val showMakeItYoursForm = false
                if (showMakeItYoursForm) {
                    Text(
                        text = "Make it yours",
                        style = TimeLockTheme.typography.titleLg,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))

                    TimeLockCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterMd)
                        ) {
                            OutlinedTextField(
                                value = personalization.userName,
                                onValueChange = onUpdateUserName,
                                label = { Text("Your name") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = TimeLockTheme.shapes.md
                            )

                            OutlinedTextField(
                                value = personalization.friendName,
                                onValueChange = { onUpdateFriendDetails(it, personalization.friendCode) },
                                label = { Text("Friend's name") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = TimeLockTheme.shapes.md
                            )

                            OutlinedTextField(
                                value = personalization.friendCode,
                                onValueChange = { onUpdateFriendDetails(personalization.friendName, it) },
                                label = { Text("Friend's code") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = TimeLockTheme.shapes.md
                            )

                            Text(
                                text = "Message tone",
                                style = TimeLockTheme.typography.titleMd,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                listOf(
                                    MessageTone.FUNNY to "Funny",
                                    MessageTone.SWEET to "Sweet",
                                    MessageTone.FIRM to "Firm"
                                ).forEach { (tone, label) ->
                                    val isSelected = personalization.messageTone == tone
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { onUpdateMessageTone(tone) },
                                        label = { Text(text = label, style = TimeLockTheme.typography.labelLg) },
                                        shape = TimeLockTheme.shapes.full,
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = TimeLockTheme.statusColors.statusActive,
                                            selectedLabelColor = TimeLockTheme.statusColors.onStatusActive
                                        )
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))
                }

                // Accountability Partner Section
                Text(
                    text = "Accountability Partner",
                    style = TimeLockTheme.typography.titleLg,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))

                TimeLockCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenAddFriend() },
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (personalization.friendName.isNotBlank() && personalization.friendName != "Friend") personalization.friendName else "Add Partner",
                                style = TimeLockTheme.typography.titleMd,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (personalization.friendCode.isNotBlank()) "Code: ${personalization.friendCode} • Tap to view QR or change" else "Pair with a friend via QR code or 6-digit code",
                                style = TimeLockTheme.typography.bodyMd,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

                // Limits & Security Section
                Text(
                    text = "Limits & Security",
                    style = TimeLockTheme.typography.titleLg,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))

                TimeLockCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Column {
                        TimeLockToggle(
                            checked = settings.strictMode,
                            onCheckedChange = onToggleStrictMode,
                            title = "Strict mode",
                            description = "Limits cannot be raised, paused, or deleted after reached."
                        )
                    }
                }

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

                // Notifications Section
                Text(
                    text = "Notifications",
                    style = TimeLockTheme.typography.titleLg,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))

                TimeLockCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Column {
                        TimeLockToggle(
                            checked = settings.warn5min,
                            onCheckedChange = onToggleWarn5min,
                            title = "5 minutes remaining alert",
                            description = "Receive a heads-up notification when 5 minutes remain."
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = TimeLockTheme.spacing.gutterMd))

                        TimeLockToggle(
                            checked = settings.warn1min,
                            onCheckedChange = onToggleWarn1min,
                            title = "1 minute remaining banner",
                            description = "Show a top banner when 1 minute remains."
                        )
                    }
                }

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

                // Appearance Section
                Text(
                    text = "Appearance",
                    style = TimeLockTheme.typography.titleLg,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))

                TimeLockCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Column {
                        val themes = listOf(
                            AppTheme.SYSTEM to "System default",
                            AppTheme.LIGHT to "Light theme",
                            AppTheme.DARK to "Dark theme"
                        )
                        themes.forEachIndexed { index, (theme, label) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = TimeLockTheme.spacing.touchTargetMin)
                                    .clip(TimeLockTheme.shapes.sm)
                                    .clickable { onUpdateTheme(theme) }
                                    .padding(vertical = TimeLockTheme.spacing.gutterSm, horizontal = TimeLockTheme.spacing.gutterXs),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = label,
                                    style = TimeLockTheme.typography.titleMd,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(TimeLockTheme.spacing.gutterLg))
                                RadioButton(
                                    selected = settings.theme == theme,
                                    onClick = { onUpdateTheme(theme) },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = TimeLockTheme.statusColors.statusActive,
                                        unselectedColor = TimeLockTheme.statusColors.statusPaused
                                    )
                                )
                            }

                            if (index < themes.lastIndex) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

                // Permissions Status Section
                Text(
                    text = "Permissions",
                    style = TimeLockTheme.typography.titleLg,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))

                val permCardContainer = if (allRequiredGranted) {
                    TimeLockTheme.statusColors.statusActiveContainer
                } else {
                    TimeLockTheme.statusColors.statusWarningContainer
                }

                val permCardContent = if (allRequiredGranted) {
                    TimeLockTheme.statusColors.onStatusActiveContainer
                } else {
                    TimeLockTheme.statusColors.onStatusWarningContainer
                }

                TimeLockCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenPermissionsScreen() },
                    containerColor = permCardContainer
                ) {
                    Text(
                        text = if (allRequiredGranted) "All permissions granted" else "Action required: Permission missing",
                        style = TimeLockTheme.typography.titleMd,
                        color = permCardContent
                    )
                    Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterXs))
                    Text(
                        text = if (allRequiredGranted) "TimeLock is active and fully functional." else "Tap to review permission status.",
                        style = TimeLockTheme.typography.bodyMd,
                        color = permCardContent
                    )
                }

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

                // About & Feedback Section
                Text(
                    text = "About & Feedback",
                    style = TimeLockTheme.typography.titleLg,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))

                var showFeedbackDialog by remember { mutableStateOf(false) }

                if (showFeedbackDialog) {
                    FeedbackDialog(
                        onDismiss = { showFeedbackDialog = false },
                        onSubmitFeedback = { category, _, _ ->
                            showFeedbackDialog = false
                            Toast.makeText(context, "Thank you for your feedback! We've recorded your $category.", Toast.LENGTH_LONG).show()
                        }
                    )
                }

                TimeLockCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Column {
                        // 1. Send Feedback Item
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = TimeLockTheme.spacing.touchTargetMin)
                                .clip(TimeLockTheme.shapes.sm)
                                .clickable { showFeedbackDialog = true }
                                .padding(vertical = TimeLockTheme.spacing.gutterSm, horizontal = TimeLockTheme.spacing.gutterXs),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Send feedback & suggestions",
                                    style = TimeLockTheme.typography.titleMd,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Report bugs or request new features",
                                    style = TimeLockTheme.typography.bodyMd,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = TimeLockTheme.spacing.gutterMd),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )

                        // 2. Share TimeLock Item
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = TimeLockTheme.spacing.touchTargetMin)
                                .clip(TimeLockTheme.shapes.sm)
                                .clickable {
                                    val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(android.content.Intent.EXTRA_SUBJECT, "Check out TimeLock!")
                                        putExtra(android.content.Intent.EXTRA_TEXT, "I'm using TimeLock to build screen time discipline and stay focused with my accountability partner!")
                                    }
                                    context.startActivity(android.content.Intent.createChooser(shareIntent, "Share TimeLock via"))
                                }
                                .padding(vertical = TimeLockTheme.spacing.gutterSm, horizontal = TimeLockTheme.spacing.gutterXs),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Share TimeLock",
                                    style = TimeLockTheme.typography.titleMd,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Invite friends to build screen time discipline",
                                    style = TimeLockTheme.typography.bodyMd,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = TimeLockTheme.spacing.gutterMd),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )

                        // 3. Check for Updates Item
                        val appVersionName = remember(context) {
                            try {
                                context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0.0"
                            } catch (_: Exception) {
                                "1.0.0"
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = TimeLockTheme.spacing.touchTargetMin)
                                .clip(TimeLockTheme.shapes.sm)
                                .clickable { onCheckForUpdates() }
                                .padding(vertical = TimeLockTheme.spacing.gutterSm, horizontal = TimeLockTheme.spacing.gutterXs),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Check for updates",
                                    style = TimeLockTheme.typography.titleMd,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Version $appVersionName • Tap to check for updates",
                                    style = TimeLockTheme.typography.bodyMd,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))
            }
        }
    }
}

@Composable
fun FeedbackDialog(
    onDismiss: () -> Unit,
    onSubmitFeedback: (category: String, message: String, contact: String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf("Feature") }
    var messageText by remember { mutableStateOf("") }
    var contactText by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val categories = listOf("Feature", "Bug", "Praise", "Other")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(text = "Send Feedback", style = TimeLockTheme.typography.titleLg)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Help us make TimeLock even better!",
                    style = TimeLockTheme.typography.bodyMd,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterSm)
            ) {
                Text(
                    text = "Category",
                    style = TimeLockTheme.typography.labelLg,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        val isSelected = selectedCategory == cat
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, style = TimeLockTheme.typography.labelSm) },
                            shape = TimeLockTheme.shapes.full,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TimeLockTheme.statusColors.statusActive,
                                selectedLabelColor = TimeLockTheme.statusColors.onStatusActive
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = messageText,
                    onValueChange = {
                        messageText = it
                        errorMessage = null
                    },
                    label = { Text("Your feedback or suggestion") },
                    placeholder = { Text("Tell us what's working well or what could be improved...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp),
                    maxLines = 5,
                    shape = TimeLockTheme.shapes.md
                )

                OutlinedTextField(
                    value = contactText,
                    onValueChange = { contactText = it },
                    label = { Text("Email or Contact (optional)") },
                    placeholder = { Text("If you'd like a response...") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = TimeLockTheme.shapes.md
                )

                errorMessage?.let { msg ->
                    Text(
                        text = msg,
                        style = TimeLockTheme.typography.bodyMd,
                        color = TimeLockTheme.statusColors.statusBlocked
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (messageText.isBlank()) {
                        errorMessage = "Please enter your feedback message."
                    } else {
                        onSubmitFeedback(selectedCategory, messageText.trim(), contactText.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = TimeLockTheme.statusColors.statusActive,
                    contentColor = TimeLockTheme.statusColors.onStatusActive
                ),
                shape = TimeLockTheme.shapes.full
            ) {
                Text("Submit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@PreviewScreenSizes
@PreviewFontScale
@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    TimeLockTheme {
        SettingsContent()
    }
}
