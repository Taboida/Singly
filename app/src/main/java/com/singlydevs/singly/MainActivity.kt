package com.singlydevs.singly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.singlydevs.singly.ui.common.SearchBar
import com.singlydevs.singly.ui.navigation.BottomNavBar
import com.singlydevs.singly.ui.navigation.Screen
import com.singlydevs.singly.ui.navigation.navigateTo
import com.singlydevs.singly.ui.screeens.home.HomeScreen
import com.singlydevs.singly.ui.screeens.library.LibraryScreen
import com.singlydevs.singly.ui.screeens.profile.ProfileScreen
import com.singlydevs.singly.ui.screeens.search.SearchScreen
import com.singlydevs.singly.ui.theme.SinglyTheme
import com.singlydevs.singly.viewmodels.PlayerViewModel
import com.singlydevs.singly.viewmodels.SearchViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.update

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SinglyTheme {
                val navController = rememberNavController()
                val searchViewModel: SearchViewModel = hiltViewModel()
                val currentDestination by searchViewModel.currentDestination.collectAsStateWithLifecycle()
                val playerViewModel: PlayerViewModel = hiltViewModel()
                playerViewModel.connect(this)
                Scaffold(
//                    floatingActionButton = {
//                        val controller = playerViewModel.mediaController.collectAsStateWithLifecycle()
//
//                        controller.value?.let { currentController ->
//                            MyMiniController(
//                                modifier = Modifier.wrapContentWidth().padding(),
//                                player = currentController,
//                                onClick = { /* TODO: открывался экран текущего трека */ }
//                            )
//                        }
//                    },
                    topBar = {
                        if (currentDestination == Screen.Home || currentDestination == Screen.Search) {
                            val query by searchViewModel.searchQuery.collectAsStateWithLifecycle()
                            val isSearching by searchViewModel.isSearching.collectAsStateWithLifecycle()
                            SearchBar(
                                query = query,
                                onQueryChange = { searchViewModel.onQueryChanged(it) },
                                onSearch = {
                                    searchViewModel.search(it)
                                },
                                onClear = searchViewModel::onClearSearch,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .statusBarsPadding()
                                    .padding(start = 12.dp, end = 12.dp, top = 12.dp)
                                    .onFocusChanged { focusState ->
                                        val nowFocused = focusState.isFocused
                                        if (nowFocused && !isSearching) {
                                            navController.navigateTo(Screen.Search, searchViewModel)
                                        }
                                        searchViewModel.isSearching.update { nowFocused }
                                    },
                                viewModel = searchViewModel
                            )
                        }
                    },
                    bottomBar = { BottomNavBar(navController, searchViewModel) },
                ) { padding ->
                    val transitionDirection by searchViewModel.transitionDirection.collectAsStateWithLifecycle()
                    val animationSpec: FiniteAnimationSpec<IntOffset> = tween(300)
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Search.route,
                        modifier = Modifier.padding(padding),
                        // Анимация перехода между экранами по нижней панели
//                        enterTransition = {
//                            slideIntoContainer(
//                                towards = transitionDirection,
//                                animationSpec = animationSpec
//                            )
//                        },
//                        // Анимация ухода текущего экрана (при navigate)
//                        exitTransition = {
//                            slideOutOfContainer(
//                                towards = transitionDirection,
//                                animationSpec = animationSpec
//                            )
//                        },
//                        // Анимация появления предыдущего экрана (при возврате назад / popBackStack)
//                        popEnterTransition = {
//                            slideIntoContainer(
//                                towards = transitionDirection,
//                                animationSpec = animationSpec
//                            )
//                        },
//                        // Анимация закрытия текущего экрана (при возврате назад / popBackStack)
//                        popExitTransition = {
//                            slideOutOfContainer(
//                                towards = transitionDirection,
//                                animationSpec = animationSpec
//                            )
//                        }
                    ) {
                        composable(Screen.Home.route) { HomeScreen(searchViewModel, playerViewModel) }
                        composable(Screen.Search.route) { SearchScreen(searchViewModel, playerViewModel) }
                        composable(Screen.Library.route) { LibraryScreen() }
                        composable(Screen.Profile.route) { ProfileScreen() }
                    }
                }
            }
        }
    }
}
