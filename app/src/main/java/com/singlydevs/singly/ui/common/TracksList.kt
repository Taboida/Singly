package com.singlydevs.singly.ui.common

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import com.singlydevs.singly.models.Track

@Composable
fun TracksList(
    modifier: Modifier = Modifier,
    tracks: List<Track>,
    onItemClick: (Track) -> Unit,
    onMoreClick: (Track) -> Unit,
    onFavoriteClick: (Track) -> Unit,
    isCurrentTrackLiked: Boolean,
    currentTrack: Track?,
    controller: Player?,
    onMiniPlayerClick: () -> Unit,
    averageColor: Color?,
    onAverageColorChange: (Color, Color, Color, Color) -> Unit,
    padding: PaddingValues = PaddingValues(top = 20.dp, bottom = 100.dp),
    currentTrackBitmap: Bitmap?,
    onCurrentTrackBitmapChange: (Bitmap) -> Unit
) {
    Box(modifier = modifier) {
        LazyColumn(
            modifier = Modifier.matchParentSize(),
            contentPadding = padding
        ) {
            items(tracks, key = { it.ytVideoUrl }) { track ->
                TrackItem(
                    track = track,
                    onClick = { onItemClick(track) },
                    onMoreClick = { onMoreClick(track) },
                    isCurrentTrack = track.ytVideoUrl == currentTrack?.ytVideoUrl
                )
            }
        }

        if (currentTrack != null && controller != null) {
            CustomMiniPlayer(
                player = controller,
                onClick = onMiniPlayerClick,
                onFavoriteClick = { onFavoriteClick(currentTrack) },
                isTrackLiked = isCurrentTrackLiked,
                averageColor = averageColor,
                onAverageColorChange = onAverageColorChange,
                modifier = Modifier
                    .align(Alignment.BottomCenter) // Прижимаем вниз поверх списка
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                bitmap = currentTrackBitmap,
                onBitmapChange = onCurrentTrackBitmapChange
            )
        }
    }
}