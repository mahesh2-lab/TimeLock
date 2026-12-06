package com.heymahesh.timelock.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.heymahesh.timelock.ui.addfriend.AddFriendScreen
import com.heymahesh.timelock.ui.chooseapp.ChooseAppScreen
import com.heymahesh.timelock.ui.home.HomeScreen
import com.heymahesh.timelock.ui.notifications.NotificationScreen
import com.heymahesh.timelock.ui.onboarding.OnboardingScreen
import com.heymahesh.timelock.ui.permissions.PermissionsScreen
import com.heymahesh.timelock.ui.setlimit.SetLimitScreen
import com.heymahesh.timelock.ui.settings.SettingsScreen
import com.heymahesh.timelock.ui.splash.SplashScreen
import com.heymahesh.timelock.ui.stats.StatsScreen

@Composable
fun TimeLockNavHost(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Screen.Splash.route
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val navRoutes = setOf(
        Screen.Home.route,
        Screen.Stats.route,
        Screen.Settings.route
    )
    val showNav = currentRoute in navRoutes

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = this.maxWidth >= 600.dp

        if (isWide && showNav) {
            Row(modifier = Modifier.fillMaxSize()) {
                TimeLockNavigationRail(
                    currentRoute = currentRoute,
                    onNavigateToRoute = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
                Box(modifier = Modifier.weight(1f)) {
                    NavHostContent(navController = navController, startDestination = startDestination)
                }
            }
        } else {
            Scaffold(
                bottomBar = {
                    if (showNav) {
                        BottomNavBar(
                            currentRoute = currentRoute,
                            onNavigateToRoute = { route ->
                                navController.navigate(route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                },
                contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0.dp)
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = paddingValues.calculateBottomPadding())
                ) {
                    NavHostContent(navController = navController, startDestination = startDestination)
                }
            }
        }
    }
}

@Composable
private fun NavHostContent(
    navController: NavHostController,
    startDestination: String
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = Modifier.fillMaxSize(),
        enterTransition = com.heymahesh.timelock.ui.theme.navEnterTransition(),
        exitTransition = com.heymahesh.timelock.ui.theme.navExitTransition(),
        popEnterTransition = com.heymahesh.timelock.ui.theme.navPopEnterTransition(),
        popExitTransition = com.heymahesh.timelock.ui.theme.navPopExitTransition()
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToOnboarding = {
                    navController.navigate(Screen.Onboarding.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToPermissions = {
                    navController.navigate(Screen.Permissions.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onFinishOnboarding = {
                    navController.navigate(Screen.Permissions.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Permissions.route) {
            PermissionsScreen(
                onContinue = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Permissions.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                onAddAppLimit = {
                    navController.navigate(Screen.ChooseApp.route)
                },
                onEditAppLimit = { pkg ->
                    navController.navigate(Screen.SetLimit.createRoute(pkg))
                },
                onOpenNotifications = {
                    navController.navigate(Screen.Notifications.route)
                }
            )
        }

        composable(Screen.ChooseApp.route) {
            ChooseAppScreen(
                onBackClick = { navController.popBackStack() },
                onAppSelected = { pkg ->
                    navController.navigate(Screen.SetLimit.createRoute(pkg))
                }
            )
        }

        composable(
            route = Screen.SetLimit.route,
            arguments = listOf(navArgument("packageName") { type = NavType.StringType })
        ) { backStackEntry ->
            val pkg = backStackEntry.arguments?.getString("packageName") ?: ""
            SetLimitScreen(
                packageName = pkg,
                onBackClick = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }

        composable(Screen.Stats.route) {
            StatsScreen()
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onOpenPermissionsScreen = {
                    navController.navigate(Screen.Permissions.route)
                },
                onOpenAddFriend = {
                    navController.navigate(Screen.AddFriend.route)
                },
                onOpenPinScreen = { mode ->
                    navController.navigate(Screen.Pin.createRoute(mode))
                }
            )
        }

        composable(
            route = Screen.Pin.route,
            arguments = listOf(navArgument("mode") { type = NavType.StringType })
        ) { backStackEntry ->
            val mode = backStackEntry.arguments?.getString("mode") ?: "verify"
            com.heymahesh.timelock.ui.pin.PinScreen(
                mode = mode,
                onBackClick = { navController.popBackStack() },
                onSuccess = { navController.popBackStack() }
            )
        }

        composable(Screen.AddFriend.route) {
            AddFriendScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.Notifications.route) {
            NotificationScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
