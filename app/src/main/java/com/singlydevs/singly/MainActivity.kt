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
import com.singlydevs.singly.ui.screeens.MainScreen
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
            MainScreen()
        }
    }
}
