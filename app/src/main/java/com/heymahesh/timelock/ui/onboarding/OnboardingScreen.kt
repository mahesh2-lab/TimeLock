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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.heymahesh.timelock.TimeLockApplication
import com.heymahesh.timelock.ui.components.TimeLockPrimaryButton
import com.heymahesh.timelock.ui.theme.TimeLockTheme
import kotlinx.coroutines.launch

data class OnboardingPageData(
    val icon: ImageVector,
    val title: String,
    val description: String
)

@Composable
fun OnboardingScreen(
    onFinishOnboarding: () -> Unit
) {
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
        )
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val coroutineScope = rememberCoroutineScope()
    val settingsRepo = TimeLockApplication.instance.settingsRepository

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(TimeLockTheme.spacing.pageMargin)
        ) {
            // Top Bar with Skip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                if (pagerState.currentPage < pages.size - 1) {
                    TextButton(onClick = {
                        coroutineScope.launch {
                            settingsRepo.setOnboardingDone(true)
                            onFinishOnboarding()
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
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))

                    Text(
                        text = page.description,
                        style = TimeLockTheme.typography.bodyLg,
                        color = TimeLockTheme.statusColors.statusPaused
                    )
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
            TimeLockPrimaryButton(
                text = if (isLastPage) "Get started" else "Next",
                onClick = {
                    if (isLastPage) {
                        coroutineScope.launch {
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
