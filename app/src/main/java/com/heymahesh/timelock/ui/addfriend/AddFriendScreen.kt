package com.heymahesh.timelock.ui.addfriend

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.heymahesh.timelock.ui.components.MaxContentWidthContainer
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
        onFriendNameChange = { viewModel.updateFriendNameInput(it) },
        onSubmitCode = { viewModel.submitCode() },
        onQrScanned = { viewModel.onQrScanned(it) },
        onImageSelected = { bitmap -> viewModel.onBitmapSelected(bitmap) },
        onRefreshCode = { viewModel.generatePairingCode() },
        onEditPartner = { viewModel.setEditingPartner(true) },
        onCancelEdit = { viewModel.setEditingPartner(false) },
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
    onFriendNameChange: (String) -> Unit = {},
    onSubmitCode: () -> Unit = {},
    onQrScanned: (String) -> Unit = {},
    onImageSelected: (android.graphics.Bitmap) -> Unit = {},
    onRefreshCode: () -> Unit = {},
    onEditPartner: () -> Unit = {},
    onCancelEdit: () -> Unit = {},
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
                onBackClick()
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
        }
    ) { paddingValues ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            color = MaterialTheme.colorScheme.background
        ) {
            MaxContentWidthContainer(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .padding(horizontal = TimeLockTheme.spacing.pageMargin),
                maxWidth = 640.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = TimeLockTheme.spacing.gutterMd),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (uiState.hasConnectedPartner && !uiState.isEditingPartner) {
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
                            onDisconnectPartner = onDisconnectPartner
                        )
                    } else {
                        SingleChoiceSegmentedButtonRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = TimeLockTheme.spacing.gutterLg)
                        ) {
                            SegmentedButton(
                                selected = uiState.mode == AddFriendMode.SHARE,
                                onClick = { onModeChange(AddFriendMode.SHARE) },
                                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                            ) {
                                Text("Share My Code & QR", style = TimeLockTheme.typography.labelLg)
                            }
                            SegmentedButton(
                                selected = uiState.mode == AddFriendMode.CONNECT,
                                onClick = { onModeChange(AddFriendMode.CONNECT) },
                                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                            ) {
                                Text("Scan / Enter Code", style = TimeLockTheme.typography.labelLg)
                            }
                        }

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
                                onFriendNameChange = onFriendNameChange,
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
}

@Composable
private fun ShareCodeView(
    uiState: AddFriendUiState,
    onCopyCode: (String) -> Unit,
    onShareCode: (String, String) -> Unit,
    onRefreshCode: () -> Unit
) {
    val activeCode = uiState.generatedPairingCode.ifBlank { uiState.savedFriendCode }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterLg)
    ) {
        TimeLockCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Your QR Code",
                    style = TimeLockTheme.typography.titleLg,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(4.dp))

                val displayName = uiState.userName.ifBlank { "you" }
                Text(
                    text = if (uiState.userName.isNotBlank()) "Ask your friend to scan this QR code to connect with $displayName" else "Ask your friend to scan this QR code to connect",
                    style = TimeLockTheme.typography.bodyMd,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterMd))

                Box(
                    modifier = Modifier
                        .size(220.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.isBusy) {
                        CircularProgressIndicator()
                    } else {
                        val qrBitmap = remember(uiState.qrPayload) {
                            if (uiState.qrPayload.isNotBlank()) {
                                QrCodeUtil.generateQrBitmap(content = uiState.qrPayload, sizePx = 512)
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
                    text = "Your 6-Digit Code",
                    style = TimeLockTheme.typography.titleLg,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterMd))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val code = activeCode.ifBlank { "123456" }
                    code.forEach { digit ->
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(TimeLockTheme.shapes.md)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = digit.toString(),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                ),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterSm)
                ) {
                    TimeLockButtonWithIcon(
                        text = "Copy Code",
                        onClick = { onCopyCode(activeCode) },
                        icon = { Icon(Icons.Default.ContentCopy, contentDescription = null) },
                        modifier = Modifier.weight(1f)
                    )
                    TimeLockButtonWithIcon(
                        text = "Share",
                        onClick = { onShareCode(uiState.qrPayload, activeCode) },
                        icon = { Icon(Icons.Default.Share, contentDescription = null) },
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
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Generate New Code", style = TimeLockTheme.typography.labelLg)
                }
            }
        }
    }
}

@Composable
private fun ConnectedPartnerCard(
    uiState: AddFriendUiState,
    onViewMyCode: () -> Unit,
    onEditPartner: () -> Unit,
    onDisconnectPartner: () -> Unit
) {
    val name = uiState.savedFriendName.ifBlank { "Your Partner" }

    TimeLockCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(TimeLockTheme.statusColors.statusActiveContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = TimeLockTheme.statusColors.statusActive,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterMd))

            Text(
                text = "Partner Connected",
                style = TimeLockTheme.typography.titleLg,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = name,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )

            if (uiState.savedFriendCode.isNotBlank()) {
                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterXs))
                Text(
                    text = "Code: ${uiState.savedFriendCode}",
                    style = TimeLockTheme.typography.titleMd,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (uiState.partnerPushTokenInvalid) {
                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))
                Text(
                    text = "Your friend may have removed the app or invalidated their push token. Disconnect and reconnect?",
                    style = TimeLockTheme.typography.bodyMd,
                    color = TimeLockTheme.statusColors.statusBlocked,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

            TimeLockButtonWithIcon(
                text = "View My QR & Share",
                onClick = onViewMyCode,
                icon = { Icon(Icons.Default.Share, contentDescription = null) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))

            TimeLockButtonWithIcon(
                text = "Change Partner",
                onClick = onEditPartner,
                icon = { Icon(Icons.Default.QrCodeScanner, contentDescription = null) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterXs))

            TextButton(onClick = onDisconnectPartner) {
                Text(
                    text = "Remove Partner",
                    style = TimeLockTheme.typography.labelLg,
                    color = TimeLockTheme.statusColors.statusBlocked
                )
            }
        }
    }
}

@Composable
private fun ConnectPartnerView(
    uiState: AddFriendUiState,
    onFriendCodeChange: (String) -> Unit,
    onFriendNameChange: (String) -> Unit,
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
        verticalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterLg)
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

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Point camera at QR code or pick image from gallery",
                    style = TimeLockTheme.typography.bodyMd,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterMd))

                Box(
                    modifier = Modifier
                        .size(240.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black.copy(alpha = 0.85f))
                        .border(2.dp, TimeLockTheme.statusColors.statusActive, RoundedCornerShape(20.dp)),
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
                                .padding(horizontal = 8.dp)
                                .align(Alignment.TopCenter)
                                .padding(top = (scanLineY * 220).dp)
                                .background(TimeLockTheme.statusColors.statusActive)
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.5f),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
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

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterMd))

                TimeLockButtonWithIcon(
                    text = "Pick Image from Gallery",
                    onClick = onPickImage,
                    icon = { Icon(Icons.Default.Image, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth()
                )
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
                    text = "Or Enter 6-Digit Code",
                    style = TimeLockTheme.typography.titleLg,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterMd))

                SixDigitInputBox(
                    code = uiState.friendCodeInput,
                    onCodeChange = onFriendCodeChange
                )

                if (uiState.friendCodeError != null) {
                    Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))
                    Text(
                        text = uiState.friendCodeError,
                        style = TimeLockTheme.typography.bodyMd,
                        color = TimeLockTheme.statusColors.statusBlocked
                    )
                }

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

                OutlinedTextField(
                    value = uiState.friendNameInput,
                    onValueChange = onFriendNameChange,
                    label = { Text("Friend's Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = TimeLockTheme.shapes.md
                )

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

                TimeLockPrimaryButton(
                    text = "Connect Partner",
                    onClick = onSubmitCode,
                    enabled = uiState.friendCodeInput.length == 6 && !uiState.isBusy,
                    modifier = Modifier.fillMaxWidth()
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
            onValueChange = onCodeChange,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = TextStyle(color = Color.Transparent),
            modifier = Modifier
                .matchParentSize()
                .background(Color.Transparent),
            decorationBox = { innerTextField ->
                Box(modifier = Modifier.size(0.dp)) {
                    innerTextField()
                }
            }
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                        .size(46.dp)
                        .clip(TimeLockTheme.shapes.md)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.5.dp, borderColor, TimeLockTheme.shapes.md),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = char,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        ),
                        color = MaterialTheme.colorScheme.onSurface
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
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(TimeLockTheme.statusColors.statusActiveContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Success",
                        tint = TimeLockTheme.statusColors.statusActive,
                        modifier = Modifier.size(36.dp)
                    )
                }
                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterMd))
                Text(
                    text = "Friend Added!",
                    style = TimeLockTheme.typography.headlineLgMobile,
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
                    style = TimeLockTheme.typography.bodyLg,
                    textAlign = TextAlign.Center
                )

                if (friend.code.isNotBlank()) {
                    Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))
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
