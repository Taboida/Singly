package com.singlydevs.singly.ui.common

import android.graphics.Bitmap
import androidx.annotation.OptIn
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
    bitmap: Bitmap?,
    onBitmapChange: (Bitmap) -> Unit,
    averageColor: Color?,
    onAverageColorChange: (Color, Color, Color, Color) -> Unit,
    modifier: Modifier = Modifier
) {
    // Вычисляем цвет в фоновом потоке при получении Bitmap
    LaunchedEffect(bitmap) {
        bitmap?.let { bitmap ->
            fun darkenColor(color: Color, factor: Float): Color = Color(
                red = color.red * factor,
                green = color.green * factor,
                blue = color.blue * factor,
                alpha = color.alpha
            )

            var averageDarkenColor = Color.Unspecified
            var titleColor = Color.Unspecified
            var bodyColor = Color.Unspecified
            val averageColor = withContext(Dispatchers.Default) {
                // Уменьшаем масштаб до 112px (по умолчанию в Palette) для скорости
                val palette = Palette.from(bitmap).generate()

                // Приоритет для мини-плеера:
                // 1. DarkMuted -> 2. Muted -> 3. DarkVibrant -> 4. Dominant -> дефолт
                val swatch = palette.dominantSwatch
                    ?: palette.mutedSwatch
                    ?: palette.darkVibrantSwatch
                    ?: palette.dominantSwatch

                // Готовый контрастный цвет для заголовка (с учётом прозрачности для читаемости):
                titleColor = Color(swatch!!.titleTextColor)
                bodyColor = Color(swatch.bodyTextColor)

                swatch.rgb.let { rgb ->
                    averageDarkenColor = darkenColor(Color(rgb), factor = 0.7f)
                    // Приглушаем слишком яркий цвет (уменьшаем яркость на 35%)
                    Color(rgb)
                }
            }

            onAverageColorChange(averageColor, averageDarkenColor, titleColor, bodyColor)
        }
    }

    // Автоматически обновляется при смене трека!
    val mediaItemState = rememberCurrentMediaItemState(player)
    val metadata = mediaItemState.mediaMetadata

//    var averageColorDarken: Color? by remember { mutableStateOf(null) }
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
//                            .size(160)
                            .allowHardware(false) // Обязательно для чтения пикселей!
                            .build(),
                        onSuccess = { state ->
                            // Сохраняем Bitmap при успешной загрузке
                            onBitmapChange(state.result.image.toBitmap())
                            Log.d("TEST","${bitmap?.width} x ${bitmap?.height}")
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
