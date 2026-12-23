package com.singlydevs.singly.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.media3.common.Player
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun TrackProgressSlider(
    player: Player,
    modifier: Modifier = Modifier,
    colorForTime: Color,
    colors: SliderColors = SliderDefaults.colors()
) {
    // Текущая позиция и общая длительность в миллисекундах
    var currentPosition by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }

    // Следим, играет ли трек сейчас
    var isPlaying by remember { mutableStateOf(player?.isPlaying == true) }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onEvents(player: Player, events: Player.Events) {
                // Обновляем длительность и позицию при смене трека или перемотке (seekTo)
                duration = player.duration.coerceAtLeast(0L)
                currentPosition = player.currentPosition.coerceAtLeast(0L)
            }
        }
        player.addListener(listener)

        onDispose {
            player.removeListener(listener)
        }
    }

    // Запускаем цикл опроса ТОЛЬКО когда трек реально играет
    LaunchedEffect(player, isPlaying) {
        while (isPlaying) {
            currentPosition = player.currentPosition.coerceAtLeast(0L)
            // Обновляем раз в 200–500 мс (для плавного слайдера) или 1000 мс (только для секунд)
            delay(250.milliseconds)
        }
    }

    Column(modifier = modifier) {
        Slider(
            value = if (duration > 0) currentPosition.toFloat() / duration else 0f,
            onValueChange = { fraction ->
                val newPosition = (fraction * duration).toLong()
                currentPosition = newPosition
                player.seekTo(newPosition)
            },
            colors = colors
        )
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = (currentPosition / 1000).formatDuration(),
                color = colorForTime
            )

            Text(
                text = (duration / 1000).formatDuration(),
                color = colorForTime
            )
        }

    }
}

