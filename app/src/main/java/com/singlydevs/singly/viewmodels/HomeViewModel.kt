package com.singlydevs.singly.viewmodels

import androidx.lifecycle.ViewModel
import com.singlydevs.singly.models.Track
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class RecommendationFilter {
    ALL,
    ONLY_NEW_ARTISTS,
    ONLY_NEW_TRACKS
}

class HomeViewModel : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _tracks = MutableStateFlow<List<Track>>(emptyList())
    val tracks: StateFlow<List<Track>> = _tracks.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun onSearchQueryChanged(query: String) {
        // обновляем query и запускаем поиск
        _searchQuery.value = query
        search(query)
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
        _searchQuery.value = ""
        // TODO: хз надо ли в таком случае менять результаты последнего поиска
    }

    private val _showFilterSheet = MutableStateFlow(false)
    val showFilterSheet: StateFlow<Boolean> = _showFilterSheet.asStateFlow()

    private val _selectedFilter = MutableStateFlow(RecommendationFilter.ALL)
    val selectedFilter: StateFlow<RecommendationFilter> = _selectedFilter.asStateFlow()

    fun openFilterSheet() {
        _showFilterSheet.value = true
    }

    fun closeFilterSheet() {
        _showFilterSheet.value = false
    }

    fun selectFilter(filter: RecommendationFilter) {
        _selectedFilter.value = filter
        // здесь потом можно перезагрузить рекомендации
        closeFilterSheet()
    }
}