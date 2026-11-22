package com.singlydevs.singly.viewmodels

import android.util.Log
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.singlydevs.data.repository.YtRepository
import com.singlydevs.singly.models.Track
import com.singlydevs.singly.ui.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.measureTimedValue

enum class RecommendationFilter {
    ALL,
    ONLY_NEW_ARTISTS,
    ONLY_NEW_TRACKS
}

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val ytRepository: YtRepository
) : ViewModel() {

    val currentDestination: MutableStateFlow<Screen> = MutableStateFlow(Screen.Search)
    val searchQuery = MutableStateFlow("")
    private val _tracks = MutableStateFlow<List<Track>>(emptyList())
    val tracks: StateFlow<List<Track>> = _tracks.asStateFlow()
    private val _likedTracks = MutableStateFlow<List<Track>>(emptyList())
    val likedTracks: StateFlow<List<Track>> = _tracks.asStateFlow()
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    val transitionDirection = MutableStateFlow(AnimatedContentTransitionScope.SlideDirection.Left)

    fun updateTransitionDirection(newDestination: Screen) {
        transitionDirection.value = if (newDestination.position > currentDestination.value.position)
            AnimatedContentTransitionScope.SlideDirection.Left
        else
            AnimatedContentTransitionScope.SlideDirection.Right
    }

    fun onSearchQueryChanged(query: String) {
        // обновляем query и запускаем поиск
        searchQuery.value = query
        search(query)
    }

    fun getBestAudioUrl(youtubeUrl: String) {
        viewModelScope.launch {
            try {
                val timedResult = measureTimedValue {
                    ytRepository.getBestAudioUrl(youtubeUrl) ?: "null"
                }
                Log.d("TEST", "Скорость выполнения метода: ${timedResult.duration}, Ссылка на аудио: ${timedResult.value}")
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun search(query: String) {
        // TODO: сетевой запрос / поиск
    }

    fun onTrackClick(track: Track) {
        // TODO: открыть плеер / детали
    }

    fun onMoreClick(track: Track) {
        // TODO: показать меню (добавить в плейлист, скачать и т.д.)
    }

    fun onClearSearch() {
        searchQuery.value = ""
        // TODO: хз надо ли в таком случае менять результаты последнего поиска
    }

    private val _showFilterSheet = MutableStateFlow(false)
    val showFilterSheet: StateFlow<Boolean> = _showFilterSheet.asStateFlow()

    private val _selectedFilter = MutableStateFlow(RecommendationFilter.ALL)
    val selectedFilter: StateFlow<RecommendationFilter> = _selectedFilter.asStateFlow()

    fun openFilterSheet() { _showFilterSheet.value = true }
    fun closeFilterSheet() { _showFilterSheet.value = false }

    fun selectFilter(filter: RecommendationFilter) {
        _selectedFilter.value = filter
        // здесь потом можно перезагрузить рекомендации
        closeFilterSheet()
    }
}