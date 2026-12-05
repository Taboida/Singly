package com.singlydevs.singly.ui.common

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

fun Modifier.fadingEdges(
    top: Dp = 24.dp,
    bottom: Dp = 24.dp
): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()

        val topPx = top.toPx()
        val bottomPx = bottom.toPx()

        if (size.height > topPx + bottomPx && size.height > 0f) {
            val topFraction = (topPx / size.height).coerceIn(0f, 1f)
            val bottomFraction = (1f - bottomPx / size.height).coerceIn(0f, 1f)

            drawRect(
                brush = Brush.verticalGradient(
                    0f to Color.Transparent,
                    topFraction to Color.Black,
                    bottomFraction to Color.Black,
                    1f to Color.Transparent,
                    startY = 0f,
                    endY = size.height
                ),
                blendMode = BlendMode.DstIn
            )
        }
    }
