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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import com.heymahesh.timelock.TimeLockApplication
import com.heymahesh.timelock.data.network.TimeLockApiClient
import com.heymahesh.timelock.ui.components.MaxContentWidthContainer
import com.heymahesh.timelock.ui.components.TimeLockPrimaryButton
import com.heymahesh.timelock.ui.theme.TimeLockTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class OnboardingPageData(
    val icon: ImageVector,
    val title: String,
    val description: String,
    val isNameInputPage: Boolean = false
)

@Composable
fun OnboardingScreen(
    onFinishOnboarding: () -> Unit
) {
    val context = LocalContext.current
    val pages = listOf(
        OnboardingPageData(
            icon = Icons.Default.HourglassTop,
            title = "Set a daily limit",
            description = "Choose any app and decide how long you can use it each day."
        ),
        OnboardingPageData(
            icon = Icons.Default.LockClock,
            title = "We close it for you",
            description = "When time is up, the app is blocked until tomorrow."
        ),
        OnboardingPageData(
            icon = Icons.Default.Shield,
            title = "A few permissions needed",
            description = "TimeLock needs access to see which app is open. Nothing leaves your phone."
        ),
        OnboardingPageData(
            icon = Icons.Default.Person,
            title = "What's your name?",
            description = "Your accountability partner will see this name when you connect.",
            isNameInputPage = true
        )
    )

    var nameInput by remember { mutableStateOf("") }
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val coroutineScope = rememberCoroutineScope()
    val app = TimeLockApplication.instance
    val settingsRepo = app.settingsRepository
    val personalizationDataStore = app.personalizationDataStore

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        MaxContentWidthContainer(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(TimeLockTheme.spacing.pageMargin),
            maxWidth = 600.dp
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Top Bar with Skip (navigates to name input page)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    if (pagerState.currentPage < pages.size - 1) {
                        TextButton(onClick = {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(pages.size - 1)
                            }
                        }) {
                            Text(
                                text = "Skip",
                                style = TimeLockTheme.typography.labelLg,
                                color = TimeLockTheme.statusColors.statusPaused
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.height(48.dp))
                    }
                }

                // Pager Content
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.weight(1f)
                ) { pageIndex ->
                    val page = pages[pageIndex]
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
                                .size(120.dp)
                                .background(TimeLockTheme.statusColors.statusActiveContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = page.icon,
                                contentDescription = page.title,
                                tint = TimeLockTheme.statusColors.onStatusActiveContainer,
                                modifier = Modifier.size(64.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(TimeLockTheme.spacing.section))

                        Text(
                            text = page.title,
                            style = TimeLockTheme.typography.headlineLgMobile,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))

                        Text(
                            text = page.description,
                            style = TimeLockTheme.typography.bodyLg,
                            color = TimeLockTheme.statusColors.statusPaused,
                            textAlign = TextAlign.Center,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (page.isNameInputPage) {
                            Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterLg))
                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = { nameInput = it },
                                label = { Text("Your Name") },
                                placeholder = { Text("e.g. Alex or Mahesh") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = TimeLockTheme.shapes.md
                            )
                            if (nameInput.trim().isBlank()) {
                                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterXs))
                                Text(
                                    text = "Name is required to get started",
                                    style = TimeLockTheme.typography.bodyMd,
                                    color = TimeLockTheme.statusColors.statusBlocked
                                )
                            }
                        }
                    }
                }

                // Page Dots & Actions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = TimeLockTheme.spacing.gutterLg),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(pages.size) { index ->
                        val color = if (pagerState.currentPage == index) {
                            TimeLockTheme.statusColors.statusActive
                        } else {
                            TimeLockTheme.statusColors.statusPausedContainer
                        }
                        Box(
                            modifier = Modifier
                                .padding(horizontal = TimeLockTheme.spacing.gutterXs)
                                .size(if (pagerState.currentPage == index) 12.dp else 8.dp)
                                .background(color, CircleShape)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterMd))

                val isLastPage = pagerState.currentPage == pages.size - 1
                val canProceed = !isLastPage || nameInput.trim().isNotBlank()

                TimeLockPrimaryButton(
                    text = if (isLastPage) "Get started" else "Next",
                    enabled = canProceed,
                    onClick = {
                        if (isLastPage) {
                            val finalName = nameInput.trim()
                            if (finalName.isBlank()) return@TimeLockPrimaryButton

                            coroutineScope.launch {
                                val current = personalizationDataStore.personalizationFlow.first()
                                personalizationDataStore.updatePersonalization(current.copy(userName = finalName))
                                TimeLockApiClient.updateDeviceMe(context, name = finalName)

                                settingsRepo.setOnboardingDone(true)
                                onFinishOnboarding()
                            }
                        } else {
                            coroutineScope.launch {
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
        OnboardingScreen(onFinishOnboarding = {})
    }
}
