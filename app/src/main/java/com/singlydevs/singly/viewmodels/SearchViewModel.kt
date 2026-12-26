package com.singlydevs.singly.viewmodels

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.singlydevs.data.common.DefaultPlayLists
import com.singlydevs.data.repository.local.trackRepository.TrackRepository
import com.singlydevs.data.repository.remote.ytRepository.YtRepository
import com.singlydevs.singly.models.Track
import com.singlydevs.singly.ui.common.formatDuration
import com.singlydevs.singly.ui.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

enum class RecommendationFilter {
    ALL,
    ONLY_NEW_ARTISTS,
    ONLY_NEW_TRACKS
}

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val ytRepository: YtRepository,
    private val trackRepository: TrackRepository
) : ViewModel() {
    val currentDestination: MutableStateFlow<Screen> = MutableStateFlow(Screen.Search)
    val transitionDirection = MutableStateFlow(AnimatedContentTransitionScope.SlideDirection.Left)
    val isSearching = MutableStateFlow(false) // Ищет ли сейчас пользователь, типо смотрит треки или вбивает запрос

    private val _tracks = MutableStateFlow<List<Track>>(emptyList())
    val tracks: StateFlow<List<Track>> = _tracks.asStateFlow()

//    private val _likedTracks = trackRepository.getLikedTracks()
//    val likedTracks: StateFlow<List<Track>> = _likedTracks

    val myTracks: StateFlow<List<com.singlydevs.data.datasource.room.entity.Track>> = trackRepository.getLikedTracks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()



    fun updateTransitionDirection(newDestination: Screen) {
        transitionDirection.value = if (newDestination.position > currentDestination.value.position)
            AnimatedContentTransitionScope.SlideDirection.Left
        else
            AnimatedContentTransitionScope.SlideDirection.Right
    }

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val suggestions: StateFlow<List<String>> = _searchQuery
        .debounce(300L.milliseconds) // Ждем 300 мс после последнего нажатия клавиши
        .map { it.trim() }
        .distinctUntilChanged() // Не делаем запрос, если текст не изменился (например, добавили пробел)
        .flatMapLatest { query ->
            // flatMapLatest автоматически отменит старый запрос в сеть, если пришел новый текст
            if (query.length < 2) {
                flowOf(emptyList())
            } else {
                flow { emit(ytRepository.getSuggestions(query)) }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun onQueryChanged(newQuery: String) {
        _searchQuery.value = newQuery
    }

    var clearSearchTxtFldFocus: (() -> Unit)? = null

    fun search(query: String) {
        viewModelScope.launch {
            isSearching.value = false
            _isLoading.value = true
            val videos = ytRepository.searchVideos(query)
            _isLoading.value = false
            _tracks.value = videos.map {
                Track(
                    title = it.name,
                    artist = it.uploaderName,
                    duration = it.duration.formatDuration(),
                    ytVideoUrl = it.url,
                    playlists = emptyList(),
                    smallestThumbnailUrl = it.thumbnails.firstOrNull()?.url,
                    bestThumbnailUrl = it.thumbnails.lastOrNull()?.url
                )
            }
        }
    }

    fun onMoreClick(track: Track) {
        // TODO: показать меню (добавить в плейлист, скачать и т.д.)
    }

    fun onClearSearch() {
        _searchQuery.value = ""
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