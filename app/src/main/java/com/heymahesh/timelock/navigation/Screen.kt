package com.heymahesh.timelock.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Onboarding : Screen("onboarding")
    data object Permissions : Screen("permissions")
    data object Home : Screen("home")
    data object ChooseApp : Screen("choose_app")
    data object SetLimit : Screen("set_limit/{packageName}") {
        fun createRoute(packageName: String): String = "set_limit/$packageName"
    }
    data object Stats : Screen("stats")
    data object Settings : Screen("settings")
    data object AddFriend : Screen("add_friend")
    data object Notifications : Screen("notifications")
    data object Pin : Screen("pin/{mode}") {
        fun createRoute(mode: String): String = "pin/$mode"
    }
}
