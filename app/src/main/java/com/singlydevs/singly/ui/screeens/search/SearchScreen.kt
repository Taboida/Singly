package com.singlydevs.singly.ui.screeens.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.singlydevs.singly.R
import com.singlydevs.singly.models.Track
import com.singlydevs.singly.ui.common.fadingEdges
import com.singlydevs.singly.viewmodels.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(viewModel: HomeViewModel = viewModel()) {
    val query by viewModel.searchQuery.collectAsStateWithLifecycle()
    val tracks by viewModel.tracks.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    // Временные моковые данные, чтобы сразу было видно как выглядит
    val mockTracks = remember {
//        emptyList<Track>()
        listOf(
            Track("1", "Indila - Love Story (Official Music Video)", "Indila", "4:44"),
            Track("2", "Indila - Love Story (Lyrics)", "7clouds", "5:17"),
            Track("3", "Taylor Swift - Love Story", "Taylor Swift", "3:57"),
            Track("4", "Love Story  Originally sung by Andy Wil...", "Ali Alshafay", "3:26"),
            Track("5", "Taylor Swift - Love Story (Lyrics)", "Lost Panda", "3:55"),
            Track("6", "Taylor Swift - Love Story (Lyrics)", "Are U Happy", "8:16"),
            Track("7", "Indila - Love Story (Lyrics)", "DopeMusic and Audio Music", "5:17"),
            Track("8", "Taylor Swift - Love Story (Lyrics)", "7clouds", "3:55"),
            Track("9", "Indila - Love Story (Piano Cover)", "Atlantic Lights", "4:13"),
            Track("10", "Where Do I Begin - Love Story 1971", "OLD TAPES", "3:01"),
            Track("11", "LOVE STORY (Where Do I Begin?) - And...", "where do I", "3:01")
        )
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Search Bar
        SearchBar(
            query = query,
            onQueryChange = viewModel::onSearchQueryChanged,
            onSearch = { viewModel.search(it) },
            onClear = viewModel::onClearSearch,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.recomendations),
                style = TextStyle(fontWeight = FontWeight.Bold),
                fontSize = 24.sp
            )

            IconButton(
                onClick = { viewModel.openFilterSheet() },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer // фон бургера
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Filters",
                )
            }
        }

        val showFilterSheet by viewModel.showFilterSheet.collectAsState()
        val selectedFilter by viewModel.selectedFilter.collectAsState()

        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        if (showFilterSheet) {
            ModalBottomSheet(
                onDismissRequest = { viewModel.closeFilterSheet() },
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
                    onFilterSelected = { viewModel.selectFilter(it) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (mockTracks.isNotEmpty()) {
            // Список треков
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .fadingEdges(),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(mockTracks, key = { it.id }) { track ->
                    TrackItem(
                        track = track,
                        onClick = { viewModel.onTrackClick(track) },
                        onMoreClick = { viewModel.onMoreClick(track) }
                    )
                }
            }
        } else {
            // если нету лайкнутых
            Spacer(modifier = Modifier.height(36.dp))
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(0.6f),
                text = stringResource(R.string.noLiked),
                textAlign = TextAlign.Center,
                fontSize = 15.sp
            )
        }
    }
}