package com.singlydevs.singly.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import com.singlydevs.singly.viewmodels.PlayerViewModel
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun TrackProgressSlider(
    player: Player,
    modifier: Modifier = Modifier,
    colorForTime: Color,
    playerViewModel: PlayerViewModel = hiltViewModel(),
    colors: SliderColors = SliderDefaults.colors()
) {
    // Текущая позиция и общая длительность в миллисекундах
    val currentPosition by playerViewModel.currentTrackPosition.collectAsStateWithLifecycle()
    val duration by playerViewModel.currentTrackDuration.collectAsStateWithLifecycle()

    // Следим, играет ли трек сейчас
    val isPlaying by playerViewModel.isPlaying.collectAsStateWithLifecycle()

    // Запускаем цикл опроса ТОЛЬКО когда трек реально играет
    LaunchedEffect(player, isPlaying) {
        while (isPlaying) {
            playerViewModel.currentTrackPosition.value = player.currentPosition.coerceAtLeast(0L)
            // Обновляем раз в 200–500 мс (для плавного слайдера) или 1000 мс (только для секунд)
            delay(250.milliseconds)
        }
    }

    Column(modifier = modifier) {
        var isDragging by remember { mutableStateOf(false) }
        var dragPosition by remember { mutableLongStateOf(0L) }

        val displayedPosition = if (isDragging) dragPosition else currentPosition

        Slider(
            value = if (duration > 0) (displayedPosition.toFloat() / duration).coerceIn(0f, 1f) else 0f,
            onValueChange = { fraction ->
                isDragging = true
                dragPosition = (fraction * duration).toLong()
            },
            onValueChangeFinished = {
                player.seekTo(dragPosition)
                playerViewModel.currentTrackPosition.value = dragPosition // чтобы не было скачка обратно на долю секунды до следующего тика плеера
                isDragging = false
            },
            colors = colors
        )

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row {
                Text(
                    text = (currentPosition / 1000).formatDuration(),
                    color = colorForTime
                )
                if (isDragging) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Default.ArrowForward,
                        contentDescription = null,
                        tint = colors.activeTrackColor
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = (dragPosition / 1000).formatDuration(),
                        color = colors.activeTrackColor
                    )
                }
            }

            Text(
                text = (duration / 1000).formatDuration(),
                color = colorForTime
            )
        }

    }
}

