package com.singlydevs.singly.ui.screeens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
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
import kotlinx.coroutines.flow.update

@Composable
fun MainScreen() {
    SinglyTheme {
        var isPlayerExpanded by rememberSaveable { mutableStateOf(false) }

        Box(modifier = Modifier.fillMaxSize()) {
            val navController = rememberNavController()
            val searchViewModel: SearchViewModel = hiltViewModel()
            val currentDestination by searchViewModel.currentDestination.collectAsStateWithLifecycle()
            val playerViewModel: PlayerViewModel = hiltViewModel()
            playerViewModel.connect(LocalContext.current)
            Scaffold(
                topBar = {
                    if (currentDestination == Screen.Home || currentDestination == Screen.Search) {
                        val query by searchViewModel.searchQuery.collectAsStateWithLifecycle()
                        val isSearching by searchViewModel.isSearching.collectAsStateWithLifecycle()
                        SearchBar(
                            query = query,
                            onQueryChange = { searchViewModel.onQueryChanged(it) },
                            onSearch = { searchViewModel.search(it) },
                            onClear = searchViewModel::onClearSearch,
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 12.dp, vertical = 12.dp)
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
                NavHost(
                    navController = navController,
                    startDestination = Screen.Search.route,
                    modifier = Modifier.padding(padding),
                ) {
                    composable(Screen.Home.route) {
                        HomeScreen(
                            searchViewModel,
                            playerViewModel,
                            onMiniPlayerClick = { isPlayerExpanded = true }
                        )
                    }
                    composable(Screen.Search.route) {
                        SearchScreen(
                            searchViewModel,
                            playerViewModel,
                            onMiniPlayerClick = { isPlayerExpanded = true }
                        )
                    }
                    composable(Screen.Library.route) { LibraryScreen() }
                    composable(Screen.Profile.route) { ProfileScreen() }
                }
            }

            AnimatedVisibility(
                visible = isPlayerExpanded,
                enter = slideInVertically(
                    initialOffsetY = { fullHeight -> fullHeight }, // Выезжает снизу (с полной высоты экрана)
                    animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
                ),
                exit = slideOutVertically(
                    targetOffsetY = { fullHeight -> fullHeight }, // Уезжает обратно вниз
                    animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing)
                )
            ) {
                val currentTrack by playerViewModel.currentTrack.collectAsStateWithLifecycle()
                val averageColor by playerViewModel.averageColor.collectAsStateWithLifecycle()
                val titleColor by playerViewModel.titleColor.collectAsStateWithLifecycle()
                val bodyColor by playerViewModel.bodyColor.collectAsStateWithLifecycle()
                currentTrack?.let {
                    val controller by playerViewModel.mediaController.collectAsStateWithLifecycle()
                    PlayerScreen(
                        track = it,
                        player = controller!!,
                        averageColor = averageColor,
                        titleColor = titleColor,
                        bodyColor = bodyColor,
                    ) { isPlayerExpanded = false }

                    // Не забываем обрабатывать системную кнопку "Назад", когда плеер открыт
                    BackHandler(enabled = isPlayerExpanded) {
                        isPlayerExpanded = false
                    }
                }
            }
        }
    }
}