package com.heymahesh.timelock.ui.pin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.heymahesh.timelock.ui.components.MaxContentWidthContainer
import com.heymahesh.timelock.ui.theme.TimeLockTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PinScreen(
    mode: String = "verify",
    viewModel: PinViewModel = viewModel(),
    onBackClick: () -> Unit,
    onSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(mode) {
        viewModel.initMode(mode)
    }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onSuccess()
        }
    }

    PinContent(
        uiState = uiState,
        mode = mode,
        onBackClick = onBackClick,
        onDigitPress = { viewModel.onDigitPress(it, mode) },
        onDeletePress = { viewModel.onDeletePress() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PinContent(
    uiState: PinUiState,
    mode: String = "verify",
    onBackClick: () -> Unit = {},
    onDigitPress: (String) -> Unit = {},
    onDeletePress: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "", style = TimeLockTheme.typography.titleLg) },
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
                    .padding(TimeLockTheme.spacing.pageMargin),
                maxWidth = 720.dp
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    val isShort = maxHeight < 560.dp
                    val currentMaxHeight = maxHeight

                    if (isShort) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                PinTitleAndDots(uiState = uiState)
                            }
                            Spacer(modifier = Modifier.width(TimeLockTheme.spacing.gutterLg))
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                PinKeypad(
                                    keySize = (currentMaxHeight / 5).coerceIn(48.dp, 56.dp),
                                    onDigitPress = { onDigitPress(it) },
                                    onDeletePress = { onDeletePress() }
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))
                            PinTitleAndDots(uiState = uiState)
                            Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterXl))
                            PinKeypad(
                                keySize = (currentMaxHeight / 8).coerceIn(48.dp, 68.dp),
                                onDigitPress = { onDigitPress(it) },
                                onDeletePress = { onDeletePress() }
                            )
                            Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PinTitleAndDots(uiState: PinUiState) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = uiState.title,
            style = TimeLockTheme.typography.headlineLgMobile,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))

        Row(horizontalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterLg)) {
            repeat(4) { index ->
                val filled = index < uiState.pinDigits.length
                val color = if (filled) TimeLockTheme.statusColors.statusActive else TimeLockTheme.statusColors.statusPausedContainer
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(color)
                )
            }
        }

        if (uiState.errorMessage != null) {
            Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterMd))
            Text(
                text = uiState.errorMessage!!,
                style = TimeLockTheme.typography.bodyMd,
                color = TimeLockTheme.statusColors.statusBlocked,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun PinKeypad(
    keySize: Dp,
    onDigitPress: (String) -> Unit,
    onDeletePress: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterSm)
    ) {
        val keyRows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("", "0", "back")
        )

        keyRows.forEach { rowKeys ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                rowKeys.forEach { key ->
                    if (key.isEmpty()) {
                        Spacer(modifier = Modifier.size(keySize))
                    } else if (key == "back") {
                        Box(
                            modifier = Modifier
                                .size(keySize)
                                .clip(CircleShape)
                                .clickable { onDeletePress() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Backspace,
                                contentDescription = "Delete",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(keySize)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                .clickable { onDigitPress(key) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = key,
                                style = TimeLockTheme.typography.titleLg,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@PreviewScreenSizes
@PreviewFontScale
@Preview(showBackground = true)
@Composable
fun PinScreenPreview() {
    TimeLockTheme {
        PinContent(
            uiState = PinUiState(
                title = "Enter PIN to unlock",
                pinDigits = "12"
            )
        )
    }
}
