package com.singlydevs.singly.ui.screeens.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.runtime.remember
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
import kotlinx.coroutines.flow.flowOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    searchViewModel: SearchViewModel,
    playerViewModel: PlayerViewModel
) {
    val query by searchViewModel.searchQuery.collectAsStateWithLifecycle()
    val tracks by searchViewModel.tracks.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 4.dp)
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
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(suggestions) { suggestion ->
                    // Подсказка
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable {
                            searchViewModel.onQueryChanged(suggestion)
                            searchViewModel.clearSearchTxtFldFocus?.invoke()
                            searchViewModel.search(suggestion)
                        },
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            modifier = Modifier.fillMaxWidth(0.9f),
                            text = suggestion,
                            color = Color.Gray,
                            fontSize = 18.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
//                            modifier = Modifier.weight(1f),
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = Color.Gray
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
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

                    TracksList(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 6.dp)
                            .fadingEdges(),
                        tracks = tracks,
                        onItemClick = { track -> playerViewModel.playAudio(track) },
                        onMoreClick = { track -> searchViewModel.onMoreClick(track) },
                        currentTrack = currentTrack,
                        controller = mediaController,
                        onFavoriteClick = { track -> playerViewModel.changeFavoriteStatus(track) },
                        isCurrentTrackLiked = isCurrentTrackLiked
                    )
                }
            } else {
                // если запрос пуст
                Spacer(modifier = Modifier.fillMaxHeight(0.1f))
                Icon(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .size(64.dp)
                        .align(Alignment.CenterHorizontally),
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = Color.Gray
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
        }
    }
}