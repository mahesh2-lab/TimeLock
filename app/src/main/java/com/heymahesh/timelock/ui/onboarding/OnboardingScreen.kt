package com.heymahesh.timelock.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import com.heymahesh.timelock.TimeLockApplication
import com.heymahesh.timelock.data.preferences.MessageTone
import com.heymahesh.timelock.data.preferences.Personalization
import com.heymahesh.timelock.ui.components.MaxContentWidthContainer
import com.heymahesh.timelock.ui.components.TimeLockCard
import com.heymahesh.timelock.ui.components.TimeLockPrimaryButton
import com.heymahesh.timelock.ui.theme.TimeLockTheme
import kotlinx.coroutines.launch

private data class FeaturePage(
    val icon: ImageVector,
    val title: String,
    val subtitle: String
)

@Composable
fun OnboardingScreen(
    onFinishOnboarding: () -> Unit
) {
    val settingsRepo = TimeLockApplication.instance.settingsRepository
    val personalizationDataStore = TimeLockApplication.instance.personalizationDataStore
    val currentPersonalization by personalizationDataStore.personalizationFlow.collectAsState(initial = Personalization())
    val coroutineScope = rememberCoroutineScope()

    OnboardingContent(
        initialPersonalization = currentPersonalization,
        onSavePersonalization = { updated ->
            coroutineScope.launch {
                personalizationDataStore.updatePersonalization(updated)
                settingsRepo.setOnboardingDone(true)
                onFinishOnboarding()
            }
        }
    )
}

@Composable
fun OnboardingContent(
    initialPersonalization: Personalization = Personalization(),
    onSavePersonalization: (Personalization) -> Unit = {}
) {
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    var userNameInput by remember(initialPersonalization.userName) {
        mutableStateOf(initialPersonalization.userName)
    }
    var selectedTone by remember(initialPersonalization.messageTone) {
        mutableStateOf(initialPersonalization.messageTone)
    }

    val featurePages = remember {
        listOf(
            FeaturePage(
                icon = Icons.Default.HourglassTop,
                title = "Set strict daily budgets",
                subtitle = "Choose distracting apps and allocate a healthy daily limit. Once reached, TimeLock steps in."
            ),
            FeaturePage(
                icon = Icons.Default.LockClock,
                title = "100% on-device enforcement",
                subtitle = "Monitored down to the second with zero background cloud sync, zero telemetry, and zero ads."
            ),
            FeaturePage(
                icon = Icons.Default.Shield,
                title = "Private & uncheatable",
                subtitle = "Strict Mode locks down edits, while PIN security keeps you focused when willpower dips."
            )
        )
    }

    val totalPages = featurePages.size + 1
    val pagerState = rememberPagerState(pageCount = { totalPages })
    val isPersonalizationPage = pagerState.currentPage == totalPages - 1

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        MaxContentWidthContainer(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            maxWidth = 640.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = TimeLockTheme.spacing.pageMargin)
                    .padding(top = 16.dp, bottom = 24.dp)
            ) {
                // Top header: Back & Skip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (pagerState.currentPage > 0) {
                        IconButton(onClick = {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage - 1)
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(48.dp))
                    }

                    if (!isPersonalizationPage) {
                        TextButton(onClick = {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(totalPages - 1)
                            }
                        }) {
                            Text(
                                text = "Skip",
                                style = TimeLockTheme.typography.labelLg,
                                color = TimeLockTheme.statusColors.statusPaused
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(48.dp))
                    }
                }

                // Pager Content
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) { pageIndex ->
                    if (pageIndex < featurePages.size) {
                        val page = featurePages[pageIndex]
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = TimeLockTheme.spacing.gutterLg),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(110.dp)
                                    .background(
                                        TimeLockTheme.statusColors.statusActiveContainer,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = page.icon,
                                    contentDescription = page.title,
                                    tint = TimeLockTheme.statusColors.onStatusActiveContainer,
                                    modifier = Modifier.size(54.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(28.dp))

                            Text(
                                text = page.title,
                                style = TimeLockTheme.typography.headlineLgMobile,
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = page.subtitle,
                                style = TimeLockTheme.typography.bodyLg,
                                color = TimeLockTheme.statusColors.statusPaused,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                        }
                    } else {
                        // Personalization Page
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .background(
                                        TimeLockTheme.statusColors.statusActiveContainer,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Personalization",
                                    tint = TimeLockTheme.statusColors.onStatusActiveContainer,
                                    modifier = Modifier.size(42.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Text(
                                text = "Make TimeLock yours",
                                style = TimeLockTheme.typography.headlineLgMobile,
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Add your name for gentle reminders and select how you want alerts delivered.",
                                style = TimeLockTheme.typography.bodyMd,
                                color = TimeLockTheme.statusColors.statusPaused,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            TimeLockCard(
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    OutlinedTextField(
                                        value = userNameInput,
                                        onValueChange = { userNameInput = it },
                                        label = { Text("What should we call you? (optional)") },
                                        placeholder = { Text("e.g. Alex") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        shape = TimeLockTheme.shapes.md,
                                        keyboardOptions = KeyboardOptions(
                                            capitalization = KeyboardCapitalization.Words,
                                            imeAction = ImeAction.Done
                                        ),
                                        keyboardActions = KeyboardActions(
                                            onDone = { focusManager.clearFocus() }
                                        ),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = TimeLockTheme.statusColors.statusActive,
                                            focusedLabelColor = TimeLockTheme.statusColors.statusActive
                                        )
                                    )

                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "Alert tone",
                                            style = TimeLockTheme.typography.titleMd,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            listOf(
                                                MessageTone.FUNNY to "Funny",
                                                MessageTone.SWEET to "Sweet",
                                                MessageTone.FIRM to "Firm"
                                            ).forEach { (tone, label) ->
                                                val isSelected = selectedTone == tone
                                                FilterChip(
                                                    selected = isSelected,
                                                    onClick = { selectedTone = tone },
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
                            }
                        }
                    }
                }

                // Page indicator dots
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val position = (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                        .coerceIn(0f, (totalPages - 1).toFloat())
                    val i = position.toInt()
                    val f = position - i

                    val spacing = 8.dp
                    val dotSize = 8.dp
                    val activeDotWidth = 20.dp
                    val step = dotSize + spacing

                    val baseLeft = (dotSize / 2) - (activeDotWidth / 2)
                    val baseRight = (dotSize / 2) + (activeDotWidth / 2)

                    val rightProgress = (f * 2f).coerceIn(0f, 1f)
                    val leftProgress = ((f - 0.5f) * 2f).coerceIn(0f, 1f)

                    val currentLeft = baseLeft + step * i
                    val nextLeft = baseLeft + step * (i + 1)
                    val leftEdge = androidx.compose.ui.unit.lerp(currentLeft, nextLeft, leftProgress)

                    val currentRight = baseRight + step * i
                    val nextRight = baseRight + step * (i + 1)
                    val rightEdge = androidx.compose.ui.unit.lerp(currentRight, nextRight, rightProgress)

                    val indicatorWidth = rightEdge - leftEdge
                    val indicatorOffset = leftEdge

                    Box {
                        // Background dots
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(spacing),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(totalPages) {
                                Box(
                                    modifier = Modifier
                                        .size(dotSize)
                                        .clip(CircleShape)
                                        .background(TimeLockTheme.statusColors.statusPausedContainer)
                                )
                            }
                        }

                        // Active liquid pill
                        Box(
                            modifier = Modifier
                                .offset(x = indicatorOffset)
                                .size(width = indicatorWidth, height = dotSize)
                                .clip(RoundedCornerShape(percent = 50))
                                .background(TimeLockTheme.statusColors.statusActive)
                        )
                    }
                }

                // Primary Action Button
                TimeLockPrimaryButton(
                    text = if (isPersonalizationPage) "Continue" else "Next",
                    onClick = {
                        coroutineScope.launch {
                            if (isPersonalizationPage) {
                                val updated = initialPersonalization.copy(
                                    userName = userNameInput.trim(),
                                    messageTone = selectedTone
                                )
                                onSavePersonalization(updated)
                            } else {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@PreviewScreenSizes
@PreviewFontScale
@Preview(showBackground = true)
@Composable
fun OnboardingScreenPreview() {
    TimeLockTheme {
        OnboardingContent()
    }
}
