package com.singlydevs.singly.ui.screeens.home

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
import com.singlydevs.singly.R
import com.singlydevs.singly.models.Track
import com.singlydevs.singly.ui.common.TracksList
import com.singlydevs.singly.ui.common.fadingEdges
import com.singlydevs.singly.viewmodels.PlayerViewModel
import com.singlydevs.singly.viewmodels.SearchViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    searchViewModel: SearchViewModel,
    playerViewModel: PlayerViewModel
) {
    val likedTracks by searchViewModel.likedTracks.collectAsStateWithLifecycle()
    val isLoading by searchViewModel.isLoading.collectAsStateWithLifecycle() // можно в будущем обрабатывать

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 4.dp, vertical = 24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp, top = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.recomendations),
                style = TextStyle(fontWeight = FontWeight.Bold),
                fontSize = 24.sp
            )

            IconButton(
                onClick = { searchViewModel.openFilterSheet() },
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

        if (likedTracks.isNotEmpty()) {
            // Список треков
            val currentTrack by playerViewModel.currentTrack.collectAsStateWithLifecycle()
            val mediaController by playerViewModel.mediaController.collectAsStateWithLifecycle()
            val isCurrentTrackLiked by playerViewModel.isCurrentTrackLiked.collectAsStateWithLifecycle(initialValue = false)

            TracksList(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(end = 6.dp)
                    .fadingEdges(),
                tracks = likedTracks.map { with(it) { Track(title, artist, duration, thumbnailUrl, ytVideoUrl) } },
                onItemClick = { track -> playerViewModel.playAudio(track) },
                onMoreClick = { track -> searchViewModel.onMoreClick(track) },
                currentTrack = currentTrack,
                controller = mediaController,
                onFavoriteClick = { track -> playerViewModel.changeFavoriteStatus(track) },
                isCurrentTrackLiked = isCurrentTrackLiked,
                padding = PaddingValues(top = 5.dp, bottom = 100.dp)
            )
        } else {
            // если нету лайкнутых
            Spacer(modifier = Modifier.height(48.dp))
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