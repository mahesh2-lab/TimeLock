package com.heymahesh.timelock.ui.addfriend

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.viewmodel.compose.viewModel
import com.heymahesh.timelock.ui.components.MaxContentWidthContainer
import com.heymahesh.timelock.ui.components.TimeLockBadge
import com.heymahesh.timelock.ui.components.TimeLockButtonWithIcon
import com.heymahesh.timelock.ui.components.TimeLockCard
import com.heymahesh.timelock.ui.components.TimeLockPrimaryButton
import com.heymahesh.timelock.ui.theme.TimeLockTheme
import com.heymahesh.timelock.util.FriendQrData
import com.heymahesh.timelock.util.PermissionsUtil
import com.heymahesh.timelock.util.QrCodeUtil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFriendScreen(
    viewModel: AddFriendViewModel = viewModel(),
    onBackClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    AddFriendContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onModeChange = { viewModel.setMode(it) },
        onFriendCodeChange = { viewModel.updateFriendCodeInput(it) },
        onSubmitCode = { viewModel.submitCode() },
        onQrScanned = { viewModel.onQrScanned(it) },
        onImageSelected = { bitmap -> viewModel.onBitmapSelected(bitmap) },
        onRefreshCode = { viewModel.generatePairingCode() },
        onEditPartner = { viewModel.setEditingPartner(true) },
        onCancelEdit = { viewModel.setEditingPartner(false) },
        onPingPartner = { viewModel.pingPartner() },
        onPingWithMessage = { message -> viewModel.pingPartnerWithMessage(message) },
        onToggleNotifyOnPing = { enabled -> viewModel.toggleNotifyOnPing(enabled) },
        onApproveRequest = { requestId -> viewModel.approveTimeRequest(requestId) },
        onDenyRequest = { requestId -> viewModel.denyTimeRequest(requestId) },
        onDisconnectPartner = { viewModel.disconnectPartner() },
        onResetSuccess = { viewModel.resetSuccessState() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFriendContent(
    uiState: AddFriendUiState,
    onBackClick: () -> Unit = {},
    onModeChange: (AddFriendMode) -> Unit = {},
    onFriendCodeChange: (String) -> Unit = {},
    onSubmitCode: () -> Unit = {},
    onQrScanned: (String) -> Unit = {},
    onImageSelected: (android.graphics.Bitmap) -> Unit = {},
    onRefreshCode: () -> Unit = {},
    onEditPartner: () -> Unit = {},
    onCancelEdit: () -> Unit = {},
    onPingPartner: () -> Unit = {},
    onPingWithMessage: (String) -> Unit = {},
    onToggleNotifyOnPing: (Boolean) -> Unit = {},
    onApproveRequest: (String) -> Unit = {},
    onDenyRequest: (String) -> Unit = {},
    onDisconnectPartner: () -> Unit = {},
    onResetSuccess: () -> Unit = {}
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                context.contentResolver.openInputStream(it)?.use { stream ->
                    val bitmap = BitmapFactory.decodeStream(stream)
                    if (bitmap != null) {
                        onImageSelected(bitmap)
                    } else {
                        Toast.makeText(context, "Could not load image", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (_: Exception) {
                Toast.makeText(context, "Failed to read QR image", Toast.LENGTH_SHORT).show()
            }
        }
    }

    if (uiState.isSuccess && uiState.connectedFriend != null) {
        FriendSuccessDialog(
            friend = uiState.connectedFriend,
            onDismiss = {
                onResetSuccess()
                onCancelEdit()
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Friend", style = TimeLockTheme.typography.titleLg) },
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
            maxWidth = 480.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = TimeLockTheme.spacing.gutterLg),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (uiState.isInitializing) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = TimeLockTheme.statusColors.statusActive,
                            strokeWidth = 3.dp
                        )
                    }
                } else if (uiState.hasConnectedPartner && !uiState.isEditingPartner) {
                    ConnectedPartnerCard(
                        uiState = uiState,
                        onViewMyCode = {
                            onModeChange(AddFriendMode.SHARE)
                            onEditPartner()
                        },
                        onEditPartner = {
                            onModeChange(AddFriendMode.CONNECT)
                            onEditPartner()
                        },
                        onPingPartner = onPingPartner,
                        onPingWithMessage = onPingWithMessage,
                        onToggleNotifyOnPing = onToggleNotifyOnPing,
                        onApproveRequest = onApproveRequest,
                        onDenyRequest = onDenyRequest,
                        onDisconnectPartner = onDisconnectPartner
                    )
                } else {
                    // Custom Pill Tab Switcher
                    ModeTabSwitcher(
                        selectedMode = uiState.mode,
                        onModeChange = onModeChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = TimeLockTheme.spacing.gutterLg)
                    )

                    if (uiState.mode == AddFriendMode.SHARE) {
                        ShareCodeView(
                            uiState = uiState,
                            onCopyCode = { code ->
                                clipboardManager.setText(AnnotatedString(code))
                                Toast.makeText(context, "Code copied!", Toast.LENGTH_SHORT).show()
                            },
                            onShareCode = { payload, code ->
                                val nameText = if (uiState.userName.isNotBlank()) " (${uiState.userName})" else ""
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "Add me$nameText on TimeLock as your accountability partner! My 6-digit code is: $code. Link: $payload"
                                    )
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share TimeLock Code"))
                            },
                            onRefreshCode = onRefreshCode
                        )
                    } else {
                        ConnectPartnerView(
                            uiState = uiState,
                            onFriendCodeChange = onFriendCodeChange,
                            onSubmitCode = onSubmitCode,
                            onQrScanned = onQrScanned,
                            onPickImage = { imagePickerLauncher.launch("image/*") },
                            onCancelEdit = onCancelEdit
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeTabSwitcher(
    selectedMode: AddFriendMode,
    onModeChange: (AddFriendMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clip(TimeLockTheme.shapes.full),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = TimeLockTheme.shapes.full
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(TimeLockTheme.spacing.gutterXs),
            horizontalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterXs)
        ) {
            val shareBg by animateColorAsState(
                if (selectedMode == AddFriendMode.SHARE) TimeLockTheme.statusColors.statusActiveContainer else Color.Transparent,
                label = "shareBg"
            )
            val shareFg = if (selectedMode == AddFriendMode.SHARE) TimeLockTheme.statusColors.onStatusActiveContainer else MaterialTheme.colorScheme.onSurfaceVariant

            val connectBg by animateColorAsState(
                if (selectedMode == AddFriendMode.CONNECT) TimeLockTheme.statusColors.statusActiveContainer else Color.Transparent,
                label = "connectBg"
            )
            val connectFg = if (selectedMode == AddFriendMode.CONNECT) TimeLockTheme.statusColors.onStatusActiveContainer else MaterialTheme.colorScheme.onSurfaceVariant

            Box(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 40.dp)
                    .clip(TimeLockTheme.shapes.full)
                    .background(shareBg)
                    .clickable { onModeChange(AddFriendMode.SHARE) }
                    .padding(vertical = TimeLockTheme.spacing.gutterSm, horizontal = TimeLockTheme.spacing.gutterSm),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Share My Code",
                    style = TimeLockTheme.typography.titleMd,
                    color = shareFg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 40.dp)
                    .clip(TimeLockTheme.shapes.full)
                    .background(connectBg)
                    .clickable { onModeChange(AddFriendMode.CONNECT) }
                    .padding(vertical = TimeLockTheme.spacing.gutterSm, horizontal = TimeLockTheme.spacing.gutterSm),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Scan / Enter Code",
                    style = TimeLockTheme.typography.titleMd,
                    color = connectFg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ShareCodeView(
    uiState: AddFriendUiState,
    onCopyCode: (String) -> Unit,
    onShareCode: (String, String) -> Unit,
    onRefreshCode: () -> Unit
) {
    val activeCode = uiState.generatedPairingCode.ifBlank { uiState.savedFriendCode }
    val density = LocalDensity.current
    val qrSizePx = remember(density) { with(density) { 220.dp.roundToPx() } }

    TimeLockCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = TimeLockTheme.spacing.gutterXs),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Your QR Code",
                style = TimeLockTheme.typography.titleLg,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterXs))

            val displayName = uiState.userName.ifBlank { "you" }
            Text(
                text = if (uiState.userName.isNotBlank()) "Ask your friend to scan this QR code to connect with $displayName" else "Ask your friend to scan this QR code to connect",
                style = TimeLockTheme.typography.bodyMd,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

            // QR Code Box
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .clip(RoundedCornerShape(TimeLockTheme.spacing.gutterLg))
                    .background(Color.White)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(TimeLockTheme.spacing.gutterLg))
                    .padding(TimeLockTheme.spacing.gutterLg),
                contentAlignment = Alignment.Center
            ) {
                if (uiState.isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(36.dp), color = TimeLockTheme.statusColors.statusActive)
                } else {
                    val qrBitmap = remember(uiState.qrPayload, qrSizePx) {
                        if (uiState.qrPayload.isNotBlank()) {
                            QrCodeUtil.generateQrBitmap(content = uiState.qrPayload, sizePx = qrSizePx)
                        } else {
                            null
                        }
                    }
                    if (qrBitmap != null) {
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = "Your QR Code",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            if (uiState.shareError != null) {
                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))
                Text(
                    text = uiState.shareError,
                    style = TimeLockTheme.typography.bodyMd,
                    color = TimeLockTheme.statusColors.statusBlocked,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                modifier = Modifier.padding(horizontal = TimeLockTheme.spacing.gutterSm)
            )
            Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

            Text(
                text = "Your 6-Digit Code",
                style = TimeLockTheme.typography.titleLg,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))

            // Display 6-digit code using the unified digit box layout or a loader
            if (uiState.isBusy || activeCode.isBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(28.dp),
                        color = TimeLockTheme.statusColors.statusActive
                    )
                }
            } else {
                DigitCodeDisplayRow(code = activeCode)
            }

            Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterSm)
            ) {
                OutlinedButton(
                    onClick = { onCopyCode(activeCode) },
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = TimeLockTheme.spacing.touchTargetMin),
                    shape = TimeLockTheme.shapes.full,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(TimeLockTheme.spacing.gutterSm))
                        Text("Copy Code", style = TimeLockTheme.typography.labelLg)
                    }
                }

                TimeLockButtonWithIcon(
                    text = "Share",
                    onClick = { onShareCode(uiState.qrPayload, activeCode) },
                    icon = { Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterXs))

            TextButton(
                onClick = onRefreshCode,
                enabled = !uiState.isBusy
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = TimeLockTheme.statusColors.statusActive
                )
                Spacer(modifier = Modifier.width(TimeLockTheme.spacing.gutterXs))
                Text(
                    text = "Generate New Code",
                    style = TimeLockTheme.typography.labelLg,
                    color = TimeLockTheme.statusColors.statusActive
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ConnectedPartnerCard(
    uiState: AddFriendUiState,
    onViewMyCode: () -> Unit,
    onEditPartner: () -> Unit,
    onPingPartner: () -> Unit,
    onPingWithMessage: (String) -> Unit,
    onToggleNotifyOnPing: (Boolean) -> Unit,
    onApproveRequest: (String) -> Unit,
    onDenyRequest: (String) -> Unit,
    onDisconnectPartner: () -> Unit
) {
    val rawName = uiState.savedFriendName.trim()
    val name = if (rawName.isBlank() || rawName == "null" || rawName == "Friend") "user1" else rawName
    val initial = name.take(1).uppercase()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Hero Profile Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(TimeLockTheme.statusColors.statusActiveContainer.copy(alpha = 0.4f))
                .padding(vertical = TimeLockTheme.spacing.gutterLg, horizontal = TimeLockTheme.spacing.gutterMd),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Avatar Badge Graphic with Initial
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(80.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                    )
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(TimeLockTheme.statusColors.statusActive),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initial,
                            style = TimeLockTheme.typography.headlineLgMobile,
                            color = TimeLockTheme.statusColors.onStatusActive,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))

                // Connection Status Pill
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(TimeLockTheme.statusColors.statusActive)
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Partner Connected",
                            style = TimeLockTheme.typography.labelLg,
                            color = TimeLockTheme.statusColors.onStatusActive,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))

                // Hero Name
                Text(
                    text = name,
                    style = TimeLockTheme.typography.headlineLgMobile,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterMd))

        // 2. Primary Action: Ping Partner Button
        Button(
            onClick = onPingPartner,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 56.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = TimeLockTheme.statusColors.statusActive,
                contentColor = TimeLockTheme.statusColors.onStatusActive
            )
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Ping Partner",
                    style = TimeLockTheme.typography.titleMd,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))

        // 3. Secondary Actions Grid (View Code / Change Partner)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterSm)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                    .clickable { onViewMyCode() }
                    .padding(vertical = TimeLockTheme.spacing.gutterLg, horizontal = TimeLockTheme.spacing.gutterSm),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))
                    Text(
                        text = "View My QR & Share",
                        style = TimeLockTheme.typography.labelLg,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                    .clickable { onEditPartner() }
                    .padding(vertical = TimeLockTheme.spacing.gutterLg, horizontal = TimeLockTheme.spacing.gutterSm),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.QrCodeScanner,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))
                    Text(
                        text = "Change Partner",
                        style = TimeLockTheme.typography.labelLg,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

        // 4. Quick Ping Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterSm)
        ) {
            val quickPings = listOf("Thinking of you", "Call me", "Miss you")
            quickPings.forEach { preset ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .clickable { onPingWithMessage(preset) }
                        .padding(vertical = 12.dp, horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = preset,
                        style = TimeLockTheme.typography.labelLg,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

        // 5. Notification Preferences Row
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                .padding(horizontal = TimeLockTheme.spacing.gutterMd, vertical = TimeLockTheme.spacing.gutterSm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Notify me when $name pings",
                        style = TimeLockTheme.typography.titleMd,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Switch(
                    checked = uiState.notifyOnPing,
                    onCheckedChange = onToggleNotifyOnPing,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = TimeLockTheme.statusColors.statusActive
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

        // 6. Partner Request Summation Bento Grid Card
        TimeLockCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(TimeLockTheme.spacing.gutterSm)) {
                Text(
                    text = "Request Activity Summary",
                    style = TimeLockTheme.typography.titleLg,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Overview of all extra time requests between you and $name",
                    style = TimeLockTheme.typography.bodyMd,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterMd))

                // Bento 2x2 Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterSm)
                ) {
                    // Box 1: Requested
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .padding(14.dp)
                    ) {
                        Column {
                            Text(
                                text = "REQUESTED",
                                style = TimeLockTheme.typography.labelSm,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${uiState.totalMinutesRequested}m",
                                style = TimeLockTheme.typography.titleLg,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${uiState.totalRequestsCount} total requests",
                                style = TimeLockTheme.typography.labelSm,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Box 2: Granted
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .padding(14.dp)
                    ) {
                        Column {
                            Text(
                                text = "GRANTED",
                                style = TimeLockTheme.typography.labelSm,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${uiState.totalMinutesGranted}m",
                                style = TimeLockTheme.typography.titleLg,
                                color = TimeLockTheme.statusColors.statusActive,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${uiState.timesHelped} approved",
                                style = TimeLockTheme.typography.labelSm,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterSm)
                ) {
                    // Box 3: Approved
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(TimeLockTheme.statusColors.statusActiveContainer)
                            .padding(14.dp)
                    ) {
                        Column {
                            Text(
                                text = "APPROVED",
                                style = TimeLockTheme.typography.labelSm,
                                color = TimeLockTheme.statusColors.onStatusActiveContainer,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = TimeLockTheme.statusColors.onStatusActiveContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = uiState.timesHelped.toString(),
                                    style = TimeLockTheme.typography.titleLg,
                                    color = TimeLockTheme.statusColors.onStatusActiveContainer,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp
                                )
                            }
                        }
                    }

                    // Box 4: Denied
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(TimeLockTheme.statusColors.statusBlockedContainer)
                            .padding(14.dp)
                    ) {
                        Column {
                            Text(
                                text = "DENIED",
                                style = TimeLockTheme.typography.labelSm,
                                color = TimeLockTheme.statusColors.onStatusBlockedContainer,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = null,
                                    tint = TimeLockTheme.statusColors.onStatusBlockedContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = uiState.requestsDenied.toString(),
                                    style = TimeLockTheme.typography.titleLg,
                                    color = TimeLockTheme.statusColors.onStatusBlockedContainer,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Pending Requests Card Section if present
        if (uiState.pendingRequests.isNotEmpty()) {
            Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))
            TimeLockCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Pending Time Requests",
                        style = TimeLockTheme.typography.titleLg,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))

                    uiState.pendingRequests.forEach { req ->
                        val appName = remember(req.appPackage) {
                            try {
                                val pm = context.packageManager
                                val appInfo = pm.getApplicationInfo(req.appPackage, 0)
                                pm.getApplicationLabel(appInfo).toString()
                            } catch (_: Exception) {
                                when {
                                    req.appPackage.contains("googlequicksearchbox", ignoreCase = true) -> "Google"
                                    req.appPackage.contains("whatsapp", ignoreCase = true) -> "WhatsApp"
                                    req.appPackage.contains("youtube", ignoreCase = true) -> "YouTube"
                                    req.appPackage.contains("instagram", ignoreCase = true) -> "Instagram"
                                    req.appPackage.contains("chrome", ignoreCase = true) -> "Chrome"
                                    else -> req.appPackage.split(".").lastOrNull()?.replaceFirstChar { it.uppercase() } ?: req.appPackage
                                }
                            }
                        }
                        val appIconDrawable = remember(req.appPackage) {
                            com.heymahesh.timelock.util.AppIconCache.getIcon(context, req.appPackage)
                        }

                        TimeLockCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = TimeLockTheme.spacing.gutterXs),
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Column(modifier = Modifier.padding(TimeLockTheme.spacing.gutterSm)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(TimeLockTheme.shapes.md)
                                            .background(TimeLockTheme.statusColors.statusActiveContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (appIconDrawable != null) {
                                            Image(
                                                bitmap = appIconDrawable.toBitmap().asImageBitmap(),
                                                contentDescription = appName,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Default.HourglassTop,
                                                contentDescription = null,
                                                tint = TimeLockTheme.statusColors.onStatusActiveContainer,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(TimeLockTheme.spacing.gutterSm))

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
                                            text = "+${req.minutes}m requested",
                                            style = TimeLockTheme.typography.labelLg,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }

                                val cleanReason = req.reason?.trim()
                                if (!cleanReason.isNullOrBlank() && cleanReason != "null") {
                                    Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterXs))
                                    Text(
                                        text = "Reason: \"$cleanReason\"",
                                        style = TimeLockTheme.typography.bodyMd,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterSm)
                                ) {
                                    TimeLockPrimaryButton(
                                        text = "Approve ${req.minutes}m",
                                        onClick = { onApproveRequest(req.id) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedButton(
                                        onClick = { onDenyRequest(req.id) },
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
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // 7. Press and Hold to Remove Section with Generous Padding & Loading State
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 24.dp)
        ) {
            Text(
                text = "Press and hold to remove partner",
                style = TimeLockTheme.typography.labelSm,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            var isHolding by remember { mutableStateOf(false) }
            val holdProgress = remember { Animatable(0f) }

            LaunchedEffect(isHolding, uiState.isBusy) {
                if (isHolding && !uiState.isBusy) {
                    holdProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 1500, easing = LinearEasing)
                    )
                    if (holdProgress.value >= 1f) {
                        onDisconnectPartner()
                    }
                } else {
                    holdProgress.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 150)
                    )
                }
            }

            val currentProgress = holdProgress.value

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(CircleShape)
                    .background(TimeLockTheme.statusColors.statusBlockedContainer)
                    .then(
                        if (!uiState.isBusy) {
                            Modifier.pointerInput(Unit) {
                                detectTapGestures(
                                    onPress = {
                                        isHolding = true
                                        tryAwaitRelease()
                                        isHolding = false
                                    }
                                )
                            }
                        } else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Progressive background fill from left to right
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(if (uiState.isBusy) 1f else currentProgress)
                        .align(Alignment.CenterStart)
                        .background(TimeLockTheme.statusColors.statusBlocked.copy(alpha = 0.25f))
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (uiState.isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = TimeLockTheme.statusColors.onStatusBlockedContainer,
                            strokeWidth = 2.5.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Removing Partner...",
                            style = TimeLockTheme.typography.titleMd,
                            color = TimeLockTheme.statusColors.onStatusBlockedContainer,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        if (currentProgress > 0f) {
                            CircularProgressIndicator(
                                progress = { currentProgress },
                                modifier = Modifier.size(20.dp),
                                color = TimeLockTheme.statusColors.onStatusBlockedContainer,
                                trackColor = TimeLockTheme.statusColors.statusBlockedContainer,
                                strokeWidth = 2.5.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        } else {
                            Icon(
                                imageVector = Icons.Default.PersonRemove,
                                contentDescription = "Remove Partner",
                                tint = TimeLockTheme.statusColors.onStatusBlockedContainer,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }

                        Text(
                            text = "Remove Partner",
                            style = TimeLockTheme.typography.titleMd,
                            color = TimeLockTheme.statusColors.onStatusBlockedContainer,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (uiState.shareError != null) {
                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))
                Text(
                    text = uiState.shareError,
                    style = TimeLockTheme.typography.bodyMd,
                    color = TimeLockTheme.statusColors.statusBlocked,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun ConnectPartnerView(
    uiState: AddFriendUiState,
    onFriendCodeChange: (String) -> Unit,
    onSubmitCode: () -> Unit,
    onQrScanned: (String) -> Unit,
    onPickImage: () -> Unit,
    onCancelEdit: () -> Unit = {}
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(PermissionsUtil.isCameraPermissionGranted(context))
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
    }

    val infiniteTransition = rememberInfiniteTransition(label = "scan_line")
    val scanLineY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "y_anim"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterMd)
    ) {
        if (uiState.hasConnectedPartner) {
            TimeLockCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = TimeLockTheme.statusColors.statusWarningContainer
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Connecting a new partner will replace your current partner (${uiState.savedFriendName.ifBlank { "Partner" }}).",
                        style = TimeLockTheme.typography.bodyMd,
                        color = TimeLockTheme.statusColors.onStatusWarningContainer,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterXs))
                    TextButton(onClick = onCancelEdit) {
                        Text(
                            text = "Cancel & Keep Current Partner",
                            style = TimeLockTheme.typography.labelLg,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        TimeLockCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Scan Partner's QR Code",
                    style = TimeLockTheme.typography.titleLg,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterXs))

                Text(
                    text = "Point camera at QR code or pick image from gallery",
                    style = TimeLockTheme.typography.bodyMd,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))

                Box(
                    modifier = Modifier
                        .size(190.dp)
                        .clip(RoundedCornerShape(TimeLockTheme.spacing.gutterLg))
                        .background(Color.Black.copy(alpha = 0.85f))
                        .border(1.5.dp, TimeLockTheme.statusColors.statusActive, RoundedCornerShape(TimeLockTheme.spacing.gutterLg)),
                    contentAlignment = Alignment.Center
                ) {
                    if (hasCameraPermission) {
                        CameraQrScannerView(
                            onQrScanned = onQrScanned,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.85f)
                                .height(2.dp)
                                .padding(horizontal = TimeLockTheme.spacing.gutterSm)
                                .align(Alignment.TopCenter)
                                .padding(top = (scanLineY * 170).dp)
                                .background(TimeLockTheme.statusColors.statusActive)
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(TimeLockTheme.spacing.gutterMd)
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.5f),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterXs))
                            TextButton(onClick = { cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA) }) {
                                Text(
                                    text = "Enable Camera",
                                    style = TimeLockTheme.typography.labelLg,
                                    color = TimeLockTheme.statusColors.statusActive
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))

                TimeLockButtonWithIcon(
                    text = "Pick Image from Gallery",
                    onClick = onPickImage,
                    icon = { Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterMd))
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                    modifier = Modifier.padding(horizontal = TimeLockTheme.spacing.gutterSm)
                )
                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterMd))

                Text(
                    text = "Or Enter 6-Digit Code",
                    style = TimeLockTheme.typography.titleLg,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))

                SixDigitInputBox(
                    code = uiState.friendCodeInput,
                    onCodeChange = onFriendCodeChange
                )

                if (uiState.friendCodeError != null) {
                    Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterXs))
                    Text(
                        text = uiState.friendCodeError,
                        style = TimeLockTheme.typography.bodyMd,
                        color = TimeLockTheme.statusColors.statusBlocked
                    )
                }

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterMd))

                TimeLockPrimaryButton(
                    text = "Connect Partner",
                    onClick = onSubmitCode,
                    enabled = uiState.friendCodeInput.length == 6 && !uiState.isBusy,
                    isLoading = uiState.isBusy,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun DigitCodeDisplayRow(
    code: String
) {
    Row(
        modifier = Modifier
            .widthIn(max = 340.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterSm, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(6) { index ->
            val char = code.getOrNull(index)?.toString() ?: ""
            Box(
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
                    .clip(TimeLockTheme.shapes.md)
                    .background(TimeLockTheme.statusColors.statusActiveContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = char,
                    style = TimeLockTheme.typography.monoLg,
                    color = TimeLockTheme.statusColors.onStatusActiveContainer
                )
            }
        }
    }
}

@Composable
private fun SixDigitInputBox(
    code: String,
    onCodeChange: (String) -> Unit
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        BasicTextField(
            value = code,
            onValueChange = {
                if (it.length <= 6 && it.all { char -> char.isDigit() }) {
                    onCodeChange(it)
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = TextStyle(color = Color.Transparent),
            modifier = Modifier
                .matchParentSize()
                .background(Color.Transparent),
            cursorBrush = androidx.compose.ui.graphics.SolidColor(Color.Transparent),
            decorationBox = { innerTextField ->
                Box(modifier = Modifier.size(0.dp)) {
                    innerTextField()
                }
            }
        )

        Row(
            modifier = Modifier
                .widthIn(max = 340.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterSm, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(6) { index ->
                val char = code.getOrNull(index)?.toString() ?: ""
                val isFocused = code.length == index || (code.length == 6 && index == 5)
                val borderColor = if (isFocused) {
                    TimeLockTheme.statusColors.statusActive
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .clip(TimeLockTheme.shapes.md)
                        .background(
                            if (char.isNotEmpty()) TimeLockTheme.statusColors.statusActiveContainer
                            else MaterialTheme.colorScheme.surface
                        )
                        .border(1.5.dp, borderColor, TimeLockTheme.shapes.md),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = char,
                        style = TimeLockTheme.typography.monoLg,
                        color = if (char.isNotEmpty()) TimeLockTheme.statusColors.onStatusActiveContainer else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun FriendSuccessDialog(
    friend: FriendQrData,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(TimeLockTheme.statusColors.statusActiveContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Success",
                        tint = TimeLockTheme.statusColors.statusActive,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))
                Text(
                    text = "Friend Added!",
                    style = TimeLockTheme.typography.titleLg,
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "You are now connected with ${friend.name.ifBlank { "your friend" }} as your accountability partner.",
                    style = TimeLockTheme.typography.bodyMd,
                    textAlign = TextAlign.Center
                )

                if (friend.code.isNotBlank()) {
                    Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterXs))
                    Text(
                        text = "Code: ${friend.code}",
                        style = TimeLockTheme.typography.titleMd,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        confirmButton = {
            TimeLockPrimaryButton(
                text = "Done",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
        }
    )
}

@Preview(showBackground = true)
@Composable
fun AddFriendScreenPreview() {
    TimeLockTheme {
        AddFriendContent(
            uiState = AddFriendUiState(
                generatedPairingCode = "482915",
                userName = "Alex"
            )
        )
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
