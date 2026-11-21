package com.singlydevs.singly.ui.navigation

sealed class Screen(
    val route: String,
    val position: Byte
) {
    object Home : Screen("home", 1)
    object Search : Screen("search", 2)
    object Library : Screen("library", 3)
    object Profile : Screen("profile", 4)
}