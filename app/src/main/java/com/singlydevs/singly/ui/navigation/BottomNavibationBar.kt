package com.singlydevs.singly.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.singlydevs.singly.viewmodels.SearchViewModel

fun NavHostController.navigateTo(screen: Screen, viewModel: SearchViewModel) {
    viewModel.updateTransitionDirection(screen)
    navigate(screen.route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
    viewModel.currentDestination.value = screen
}

@Composable
fun BottomNavBar(navController: NavHostController, viewModel: SearchViewModel) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
//        containerColor = Color(0xFF121212),
//        contentColor = Color.White
    ) {
        // Home
        NavigationBarItem(
            selected = currentRoute == Screen.Home.route,
            onClick = { navController.navigateTo(Screen.Home, viewModel) },
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Home,
                    contentDescription = "Home"
                )
            }
        )

        // Search
        NavigationBarItem(
            selected = currentRoute == Screen.Search.route,
            onClick = { navController.navigateTo(Screen.Search, viewModel) },
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = "Search"
                )
            }
        )

        // Library
        NavigationBarItem(
            selected = currentRoute == Screen.Library.route,
            onClick = { navController.navigateTo(Screen.Library, viewModel) },
            icon = {
                Icon(
                    imageVector = Icons.Outlined.LibraryMusic,
                    contentDescription = "Library"
                )
            }
        )

        // Profile
        NavigationBarItem(
            selected = currentRoute == Screen.Profile.route,
            onClick = { navController.navigateTo(Screen.Profile, viewModel) },
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = "Profile"
                )
            }
        )
    }
}