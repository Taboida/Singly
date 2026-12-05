package com.singlydevs.singly.ui.common

import android.graphics.Bitmap
import androidx.annotation.OptIn
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.compose.material3.buttons.NextButton
import androidx.media3.ui.compose.material3.buttons.PlayPauseButton
import androidx.media3.ui.compose.material3.buttons.PreviousButton
import androidx.media3.ui.compose.material3.buttons.SeekBackButton
import androidx.media3.ui.compose.material3.buttons.SeekForwardButton
import androidx.media3.ui.compose.state.rememberCurrentMediaItemState
import androidx.palette.graphics.Palette
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.toBitmap
import com.singlydevs.singly.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(UnstableApi::class)
@Composable
fun CustomMiniPlayer(
    player: Player,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Автоматически обновляется при смене трека!
    val mediaItemState = rememberCurrentMediaItemState(player)
    val metadata = mediaItemState.mediaMetadata

    var averageColor: Color? by remember { mutableStateOf(null) }
    val backgroundColor by animateColorAsState(
        targetValue = averageColor ?: MaterialTheme.colorScheme.surfaceContainerHigh,
        animationSpec = tween(durationMillis = 500),
        label = "colorAnimation"
    )

        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(12.dp),
            color = backgroundColor,
            tonalElevation = 4.dp,
            modifier = modifier
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(8.dp)
            ) {
                var loadedBitmap by remember { mutableStateOf<Bitmap?>(null) }

                // Вычисляем цвет в фоновом потоке при получении Bitmap
                LaunchedEffect(loadedBitmap) {
                    loadedBitmap?.let { bitmap ->
                        val palette = withContext(Dispatchers.Default) {
                            Palette.from(bitmap).generate()
                        }

//                    val intColor = palette.getDominantColor(android.graphics.Color.GRAY)
                        val intColor = palette.getDarkVibrantColor(
                            palette.getDarkMutedColor(
                                ColorUtils.blendARGB(
                                    palette.getDominantColor(android.graphics.Color.DKGRAY),
                                    android.graphics.Color.BLACK,
                                    0.3f
                                )
                            )
                        )
                        averageColor = Color(intColor)
                    }
                }

                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(metadata.artworkUri)
                        .allowHardware(false) // Обязательно для чтения пикселей!
                        .build(),
                    onSuccess = { state ->
                        // Сохраняем Bitmap при успешной загрузке
                        loadedBitmap = state.result.image.toBitmap()
                    },
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                ) {
                    Text(
                        text = metadata.title?.toString().orEmpty(),
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = metadata.artist?.toString().orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Icon(
                    modifier = Modifier.clickable { /* TODO */ },
                    painter = painterResource(R.drawable.outline_favorite),
                    contentDescription = null
                )

                // Готовая кнопка Play/Pause из media3-ui-compose-material3
                PlayPauseButton(player = player)
            }
        }
}
