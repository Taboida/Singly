package com.singlydevs.singly.ui.screeens.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.singlydevs.singly.R
import com.singlydevs.singly.ui.common.TracksList
import com.singlydevs.singly.ui.common.fadingEdges
import com.singlydevs.singly.ui.screeens.home.FilterBottomSheetContent
import com.singlydevs.singly.viewmodels.PlayerViewModel
import com.singlydevs.singly.viewmodels.SearchViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    searchViewModel: SearchViewModel,
    playerViewModel: PlayerViewModel,
    onMiniPlayerClick: () -> Unit
) {
    val query by searchViewModel.searchQuery.collectAsStateWithLifecycle()
    val tracks by searchViewModel.tracks.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 4.dp, vertical = 12.dp)
    ) {
        val showFilterSheet by searchViewModel.showFilterSheet.collectAsState()
        val selectedFilter by searchViewModel.selectedFilter.collectAsState()
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        if (showFilterSheet) {
            ModalBottomSheet(
                onDismissRequest = { searchViewModel.closeFilterSheet() },
                sheetState = sheetState,
                dragHandle = {
                    Box(
                        modifier = Modifier
                            .padding(vertical = 12.dp)
                            .width(36.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color.Gray.copy(alpha = 0.6f))
                    )
                }
            ) {
                FilterBottomSheetContent(
                    selectedFilter = selectedFilter,
                    onFilterSelected = { searchViewModel.selectFilter(it) }
                )
            }
        }

//        Spacer(modifier = Modifier.height(8.dp))

        val isSearching by searchViewModel.isSearching.collectAsStateWithLifecycle()
        val suggestions by searchViewModel.suggestions.collectAsStateWithLifecycle()
        if (isSearching) {
            Spacer(modifier = Modifier.height(16.dp))
            // Список подсказок при поиске
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
            ) {
                if (suggestions.isEmpty()) {
                    item {
                        Column(Modifier.fillMaxHeight()) {
                            Spacer(modifier = Modifier.padding(70.dp))
                            LetsSearch()
                        }
                    }
                } else {
                    items(suggestions) { suggestion ->
                        // Подсказка
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    searchViewModel.onQueryChanged(suggestion)
                                    searchViewModel.clearSearchTxtFldFocus?.invoke()
                                    searchViewModel.search(suggestion)
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text(
                                modifier = Modifier.weight(1f),
                                text = suggestion,
                                color = Color.Gray,
                                fontSize = 18.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = Color.Gray,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        } else {
            if (query.isNotBlank() && query.isNotEmpty()) {
                val isLoading by searchViewModel.isLoading.collectAsStateWithLifecycle()
                if (isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.fillMaxHeight(0.1f))
                    }
                } else {
                    // Список треков
                    val currentTrack by playerViewModel.currentTrack.collectAsStateWithLifecycle()
                    val mediaController by playerViewModel.mediaController.collectAsStateWithLifecycle()
                    val isCurrentTrackLiked by playerViewModel.isCurrentTrackLiked.collectAsStateWithLifecycle(initialValue = false)
                    val averageColor by playerViewModel.averageColorDarken.collectAsStateWithLifecycle()
                    val currentTrackBitmap by playerViewModel.currentTrackBitmap.collectAsStateWithLifecycle()

                    TracksList(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(end = 6.dp)
                            .fadingEdges(),
                        tracks = tracks,
                        onItemClick = { track -> playerViewModel.playAudio(track) },
                        onMoreClick = { track -> searchViewModel.onMoreClick(track) },
                        onFavoriteClick = { track -> playerViewModel.changeFavoriteStatus(track) },
                        isCurrentTrackLiked = isCurrentTrackLiked,
                        currentTrack = currentTrack,
                        controller = mediaController,
                        onMiniPlayerClick = onMiniPlayerClick,
                        averageColor = averageColor,
                        onAverageColorChange = { averageColor, darkenColor ->
                            playerViewModel.averageColor.value = averageColor
                            playerViewModel.averageColorDarken.value = darkenColor
                        },
                        currentTrackBitmap = currentTrackBitmap,
                        onCurrentTrackBitmapChange = { playerViewModel.currentTrackBitmap.value = it }
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(16.dp))
                // если запрос пуст
                Spacer(modifier = Modifier.height(140.dp))
                LetsSearch()
            }
        }
    }
}

@Composable
fun ColumnScope.LetsSearch() {
    Icon(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .size(64.dp)
            .align(Alignment.CenterHorizontally),
        imageVector = Icons.Default.Search,
        contentDescription = null,
    )
    Spacer(modifier = Modifier.height(36.dp))
    Text(
        modifier = Modifier.fillMaxWidth(),
        text = stringResource(R.string.findYourMusic),
        textAlign = TextAlign.Center,
        fontSize = 20.sp
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        modifier = Modifier.fillMaxWidth(),
        color = Color.Gray,
        text = stringResource(R.string.inputTrackOrAuthor),
        textAlign = TextAlign.Center,
        fontSize = 15.sp
    )
}