package com.heymahesh.timelock.navigation

import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.heymahesh.timelock.ui.theme.TimeLockTheme

@Composable
fun TimeLockNavigationRail(
    currentRoute: String?,
    onNavigateToRoute: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Stats,
        BottomNavItem.Settings
    )

    NavigationRail(
        modifier = modifier
            .statusBarsPadding()
            .navigationBarsPadding(),
        containerColor = TimeLockTheme.statusColors.statusPausedContainer,
        contentColor = TimeLockTheme.statusColors.onStatusPausedContainer
    ) {
        items.forEach { item ->
            val selected = currentRoute == item.route
            NavigationRailItem(
                selected = selected,
                onClick = { onNavigateToRoute(item.route) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title
                    )
                },
                label = {
                    Text(
                        text = item.title,
                        style = TimeLockTheme.typography.labelSm
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    indicatorColor = TimeLockTheme.statusColors.statusActiveContainer,
                    selectedIconColor = TimeLockTheme.statusColors.onStatusActiveContainer,
                    selectedTextColor = TimeLockTheme.statusColors.statusActive
                )
            )
        }
    }
}
