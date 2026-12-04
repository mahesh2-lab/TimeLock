package com.heymahesh.timelock.ui.chooseapp

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.viewmodel.compose.viewModel
import com.heymahesh.timelock.ui.components.MaxContentWidthContainer
import com.heymahesh.timelock.ui.components.TimeLockBadge
import com.heymahesh.timelock.ui.theme.TimeLockTheme
import com.heymahesh.timelock.util.AppIconCache

@SuppressLint("UnusedBoxWithConstraintsScope")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChooseAppScreen(
    viewModel: ChooseAppViewModel = viewModel(),
    onBackClick: () -> Unit,
    onAppSelected: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.loadInstalledApps(context)
    }

    ChooseAppContent(
        uiState = uiState,
        context = context,
        onBackClick = onBackClick,
        onAppSelected = onAppSelected,
        onSearchQueryChanged = { viewModel.onSearchQueryChanged(it) },
        onToggleShowSystemApps = { viewModel.onToggleShowSystemApps(it) }
    )
}

@SuppressLint("UnusedBoxWithConstraintsScope")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChooseAppContent(
    uiState: ChooseAppUiState,
    context: Context = LocalContext.current,
    onBackClick: () -> Unit = {},
    onAppSelected: (String) -> Unit = {},
    onSearchQueryChanged: (String) -> Unit = {},
    onToggleShowSystemApps: (Boolean) -> Unit = {}
) {
    var isSelectingApp by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Choose an app", style = TimeLockTheme.typography.titleLg) },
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
        MaxContentWidthContainer(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .imePadding()
                .padding(horizontal = TimeLockTheme.spacing.pageMargin),
            maxWidth = 840.dp
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Search Input with Clear Button
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChanged,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search apps...") },
                    leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChanged("") }) {
                                Icon(imageVector = Icons.Default.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = TimeLockTheme.shapes.md
                )

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterMd))

                // Show System Apps Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Show system apps",
                        style = TimeLockTheme.typography.titleMd,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Switch(
                        checked = uiState.showSystemApps,
                        onCheckedChange = onToggleShowSystemApps
                    )
                }

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterMd))

                if (uiState.isLoading || isSelectingApp) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                color = TimeLockTheme.statusColors.statusActive,
                                strokeWidth = 3.dp
                            )
                            Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))
                            Text(
                                text = if (isSelectingApp) "Opening app limit picker..." else "Fetching installed applications...",
                                style = TimeLockTheme.typography.titleMd,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterXs))
                            Text(
                                text = if (isSelectingApp) "Preparing limit settings" else "Scanning launchable applications",
                                style = TimeLockTheme.typography.labelSm,
                                color = TimeLockTheme.statusColors.statusPaused
                            )
                        }
                    }
                } else if (uiState.apps.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "No apps found",
                                style = TimeLockTheme.typography.titleLg,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (uiState.searchQuery.isNotEmpty()) "No matching apps for \"${uiState.searchQuery}\"" else "No applications available",
                                style = TimeLockTheme.typography.bodyMd,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    BoxWithConstraints(modifier = Modifier.weight(1f)) {
                        val isWide = maxWidth >= 600.dp
                        if (isWide) {
                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(minSize = 320.dp),
                                horizontalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterMd),
                                verticalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterSm)
                            ) {
                                items(
                                    items = uiState.apps,
                                    key = { it.packageName },
                                    contentType = { "app_row" }
                                ) { app ->
                                    AppItemRow(
                                        app = app,
                                        context = context,
                                        onSelect = {
                                            if (!app.hasLimitSet) {
                                                isSelectingApp = true
                                                onAppSelected(app.packageName)
                                            }
                                        }
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                items(
                                    items = uiState.apps,
                                    key = { it.packageName },
                                    contentType = { "app_row" }
                                ) { app ->
                                    AppItemRow(
                                        app = app,
                                        context = context,
                                        onSelect = {
                                            if (!app.hasLimitSet) {
                                                isSelectingApp = true
                                                onAppSelected(app.packageName)
                                            }
                                        }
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

@Composable
fun AppItemRow(
    app: InstalledAppItem,
    context: Context,
    onSelect: () -> Unit
) {
    val appIcon = remember(app.packageName) { AppIconCache.getIcon(context, app.packageName) }
    val density = LocalDensity.current
    val iconSizePx = remember(density) { with(density) { 48.dp.roundToPx() } }
    val iconBitmap = remember(appIcon, iconSizePx) { appIcon?.toBitmap(iconSizePx, iconSizePx)?.asImageBitmap() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = TimeLockTheme.spacing.touchTargetMin)
            .clip(TimeLockTheme.shapes.md)
            .clickable(enabled = !app.hasLimitSet, onClick = onSelect)
            .padding(vertical = TimeLockTheme.spacing.gutterXs, horizontal = TimeLockTheme.spacing.gutterXs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (iconBitmap != null) {
            Image(
                bitmap = iconBitmap,
                contentDescription = app.appName,
                modifier = Modifier
                    .size(48.dp)
                    .clip(TimeLockTheme.shapes.sm)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(TimeLockTheme.shapes.sm),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = app.appName.take(1).uppercase(),
                    style = TimeLockTheme.typography.titleLg
                )
            }
        }

        Spacer(modifier = Modifier.width(TimeLockTheme.spacing.gutterMd))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = app.appName,
                style = TimeLockTheme.typography.titleMd,
                color = if (app.hasLimitSet) TimeLockTheme.statusColors.statusPaused else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = app.packageName,
                style = TimeLockTheme.typography.labelSm,
                color = TimeLockTheme.statusColors.statusPaused,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (app.hasLimitSet) {
            TimeLockBadge(
                text = "Limit set",
                containerColor = TimeLockTheme.statusColors.statusPausedContainer,
                contentColor = TimeLockTheme.statusColors.onStatusPausedContainer
            )
        }
    }
}

@PreviewScreenSizes
@PreviewFontScale
@Preview(showBackground = true)
@Composable
fun ChooseAppScreenPreview() {
    TimeLockTheme {
        ChooseAppContent(
            uiState = ChooseAppUiState(
                isLoading = false,
                apps = listOf(
                    InstalledAppItem("com.instagram.android", "Instagram", isSystemApp = false, hasLimitSet = false),
                    InstalledAppItem("com.google.android.youtube", "YouTube", isSystemApp = false, hasLimitSet = true)
                )
            )
        )
    }
}
