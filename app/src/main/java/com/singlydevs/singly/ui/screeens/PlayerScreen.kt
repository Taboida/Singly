package com.singlydevs.singly.ui.screeens

import androidx.annotation.OptIn
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.compose.material3.buttons.NextButton
import androidx.media3.ui.compose.material3.buttons.PlayPauseButton
import androidx.media3.ui.compose.material3.buttons.PreviousButton
import androidx.media3.ui.compose.state.rememberCurrentMediaItemState
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.allowHardware
import com.singlydevs.singly.R
import com.singlydevs.singly.models.Track
import com.singlydevs.singly.ui.common.TrackProgressSlider

@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    track: Track,
    player: Player,
    averageColor: Color?,
    titleColor: Color?,
    bodyColor: Color?,
    onCollapse: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize()
    ) {
        val backgroundColor by animateColorAsState(
            targetValue = averageColor ?: if (isSystemInDarkTheme()) Color.Black else Color.Transparent,
            animationSpec = tween(durationMillis = 500),
            label = "colorAnimation"
        )

        Box(modifier = Modifier.fillMaxSize().background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    backgroundColor,
                    if (isSystemInDarkTheme()) Color.Black else Color.Transparent
                )
            )
        )) {
            Column(
                modifier = Modifier.fillMaxSize().padding(12.dp)
            ) {
                val spaceBetween = 24.dp
                val contentColor = averageColor?.let {
                    getContrastingContentColor(it)
                } ?: MaterialTheme.colorScheme.onSurface

                Row(
                    modifier = Modifier.fillMaxWidth().statusBarsPadding(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Стрелочка вниз чтоб закрыть экран плеера
                    IconButton(
                        onClick = onCollapse
                    ) {
                        Icon(
                            tint = contentColor,
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Close",
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    // Надпись откуда трек (плейлист, лайкнутые, либо из поиска)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = stringResource(
                                if (track.playlist != null) R.string.from_playlist
                                else R.string.from_search
                            ),
                            fontSize = if (track.playlist != null) 12.sp else 16.sp,
                            color = contentColor,
                        )

                        if (track.playlist != null) {
                            Text(
                                text = track.playlist,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Три точки для доп. действий с треком
                    IconButton(
                        onClick = { /* TODO: открывать меню для доп. действий с треком */ },
                    ) {
                        Icon(
                            tint = contentColor,
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Additional" ,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(spaceBetween))

                val mediaItemState = rememberCurrentMediaItemState(player)
                val metadata = mediaItemState.mediaMetadata
                Card(
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().aspectRatio(1f).padding(12.dp) ,
                    elevation = CardDefaults.cardElevation(6.dp)
                ) {
                    AsyncImage(
                        modifier = Modifier.fillMaxSize(),
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(metadata.description)
                            .allowHardware(false) // Обязательно для чтения пикселей!
                            .build(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                    )
                }

                Spacer(modifier = Modifier.height(spaceBetween + 12.dp))

                Text(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    text = track.title,
                    color = contentColor,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    text = track.artist,
                    color = contentColor.copy(alpha = 0.6f),
                    fontSize = 16.sp,
                )

                TrackProgressSlider(
                    modifier = Modifier.padding(12.dp),
                    colors = SliderDefaults.colors(
                        thumbColor = contentColor,
                        activeTrackColor = contentColor,
                        inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                    ),
                    player = player,
                    colorForTime = contentColor.copy(alpha = 0.6f)
                )

                val iconSize = 36.dp
                Row(
                    modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PreviousButton(player, iconSize = iconSize)
                    PlayPauseButton(player, iconSize = iconSize * 2)
                    NextButton(player, iconSize = iconSize)
                }
            }
        }
    }
}

private fun getContrastingContentColor(backgroundColor: Color): Color {
    return if (backgroundColor.luminance() > 0.5f) {
        Color.Black
    } else {
        Color.White
    }
}
