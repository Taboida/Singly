package com.singlydevs.singly.ui.common

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun EqualizerIndicator(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary, // Зелёный как в Spotify
    barCount: Int = 4,
    size: Dp = 16.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "equalizer")

    // Разная длительность и задержка для каждой полоски создают эффект хаотичного ритма
    val durations = listOf(450, 600, 380, 520)
    val delays = listOf(0, 150, 80, 220)

    val animatedHeights = List(barCount) { index ->
        if (isPlaying) {
            val heightFraction by infiniteTransition.animateFloat(
                initialValue = 0.2f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = durations[index % durations.size],
                        delayMillis = delays[index % delays.size],
                        easing = FastOutSlowInEasing
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "bar_$index"
            )
            heightFraction
        } else {
            0.25f // Статичная низкая высота, когда трек на паузе
        }
    }

    Canvas(modifier = modifier.size(size)) {
        val spacing = this.size.width * 0.14f
        val barWidth = (this.size.width - spacing * (barCount - 1)) / barCount
        val cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)

        animatedHeights.forEachIndexed { index, fraction ->
            val barHeight = this.size.height * fraction
            val left = index * (barWidth + spacing)
            val top = this.size.height - barHeight // Выравнивание по нижнему краю

            drawRoundRect(
                color = color,
                topLeft = Offset(left, top),
                size = Size(barWidth, barHeight),
                cornerRadius = cornerRadius
            )
        }
    }
}
