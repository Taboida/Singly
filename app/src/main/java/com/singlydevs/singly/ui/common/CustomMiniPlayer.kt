package com.singlydevs.singly.ui.common

import android.graphics.Bitmap
import androidx.annotation.OptIn
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import androidx.media3.common.Player
import androidx.media3.common.util.Log
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.compose.material3.buttons.PlayPauseButton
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
    onFavoriteClick: () -> Unit,
    isTrackLiked: Boolean,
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
                        fun darkenColor(color: Color, factor: Float): Color = Color(
                            red = color.red * factor,
                            green = color.green * factor,
                            blue = color.blue * factor,
                            alpha = color.alpha
                        )

                        val extractedColor = withContext(Dispatchers.Default) {
                            // Уменьшаем масштаб до 112px (по умолчанию в Palette) для скорости
                            val palette = Palette.from(bitmap).generate()

                            // Приоритет для мини-плеера:
                            // 1. DarkMuted -> 2. Muted -> 3. DarkVibrant -> 4. Dominant -> дефолт
                            val swatch = palette.dominantSwatch
                                ?: palette.mutedSwatch
                                ?: palette.darkVibrantSwatch
                                ?: palette.dominantSwatch

                            swatch?.rgb?.let { rgb ->
                                // Приглушаем слишком яркий цвет (уменьшаем яркость на 35%)
                                darkenColor(Color(rgb), factor = 0.7f)
                            }
                        }

                        averageColor = extractedColor

//                        val intColor = palette.getDarkVibrantColor(
//                            palette.getDarkMutedColor(
//                                ColorUtils.blendARGB(
//                                    palette.getDominantColor(android.graphics.Color.DKGRAY),
//                                    android.graphics.Color.BLACK,
//                                    0.6f
//                                )
//                            )
//                        )
//                        averageColor = Color(intColor)
                    }
                }

                Card(
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
//                        .border(border = BorderStroke(
//                            width = 1.dp,
//                            color = MaterialTheme.colorScheme.surfaceContainerHigh),
//                            shape = RoundedCornerShape(8.dp)
//                        )
                        .size(44.dp),
                    elevation = CardDefaults.cardElevation(6.dp)
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(metadata.artworkUri)
                            .size(160)
                            .allowHardware(false) // Обязательно для чтения пикселей!
                            .build(),
                        onSuccess = { state ->
                            // Сохраняем Bitmap при успешной загрузке
                            loadedBitmap = state.result.image.toBitmap()
                            Log.d("TEST","${loadedBitmap?.width} x ${loadedBitmap?.height}")
                        },
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                    )
                }


                val contentColor = if (backgroundColor.luminance() > 0.5f) Color.Black else Color.White
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                ) {
                    Text(
                        text = metadata.title?.toString().orEmpty(),
                        style = MaterialTheme.typography.titleSmall,
                        color = contentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = metadata.artist?.toString().orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = contentColor.copy(alpha = 0.6f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onFavoriteClick,
                ) {
                    Icon(
                        painter = painterResource(if (!isTrackLiked) R.drawable.outline_favorite else R.drawable.baseline_favorite),
                        tint = contentColor,
                        contentDescription = null
                    )
                }

                // Готовая кнопка Play/Pause из media3-ui-compose-material3
                PlayPauseButton(player = player, tint = contentColor)
            }
        }
}
