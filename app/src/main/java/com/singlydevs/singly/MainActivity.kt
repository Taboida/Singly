package com.singlydevs.singly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.singlydevs.singly.ui.navigation.BottomNavBar
import com.singlydevs.singly.ui.screeens.Screen
import com.singlydevs.singly.ui.screeens.home.HomeScreen
import com.singlydevs.singly.ui.screeens.library.LibraryScreen
import com.singlydevs.singly.ui.screeens.profile.ProfileScreen
import com.singlydevs.singly.ui.screeens.search.SearchScreen
import com.singlydevs.singly.ui.theme.SinglyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SinglyTheme {
                val navController = rememberNavController()
                Scaffold(
                    bottomBar = { BottomNavBar(navController) },
                ) { padding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Search.route,
                        modifier = Modifier.padding(padding)
                    ) {
                        composable(Screen.Home.route) { HomeScreen() }
                        composable(Screen.Search.route) { SearchScreen() }
                        composable(Screen.Library.route) { LibraryScreen() }
                        composable(Screen.Profile.route) { ProfileScreen() }
                    }
                }
            }
        }
    }
}
