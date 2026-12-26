package com.singlydevs.singly.ui.screeens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun SwipeablePlayerSheet(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    content: @Composable (animatedCollapse: () -> Unit) -> Unit
) {
    val screenHeightPx = LocalWindowInfo.current.containerSize.height.toFloat().coerceAtLeast(1f)
    val offsetY = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    // Сбрасываем смещение в 0 при каждом новом открытии плеера
    LaunchedEffect(isVisible) {
        if (isVisible) {
            offsetY.snapTo(0f)
        }
    }

    val animateClose: () -> Unit = {
        scope.launch {
            offsetY.animateTo(
                targetValue = screenHeightPx,
                animationSpec = tween(durationMillis = 250)
            )
            onDismiss()
        }
    }

    // Системная кнопка "Назад" тоже плавно уводит плеер вниз
    BackHandler(enabled = isVisible) {
        animateClose()
    }

    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically(
            initialOffsetY = { fullHeight -> fullHeight },
            animationSpec = tween(durationMillis = 300)
        ),
        exit = slideOutVertically(
            targetOffsetY = { fullHeight -> fullHeight },
            animationSpec = tween(durationMillis = 250)
        )
    ) {
        val draggableState = rememberDraggableState { delta ->
            scope.launch {
                // Тянем только вниз (не уходим выше 0)
                val newOffset = (offsetY.value + delta).coerceAtLeast(0f)
                offsetY.snapTo(newOffset)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(x = 0, y = offsetY.value.roundToInt()) }
                .draggable(
                    state = draggableState,
                    orientation = Orientation.Vertical,
                    onDragStopped = { velocity ->
                        // Закрываем при быстром смахивании вниз или оттягивании больше чем на 25% высоты
                        val shouldDismiss = velocity > 1200f || offsetY.value > screenHeightPx * 0.25f
                        if (shouldDismiss) {
                            animateClose()
                        } else {
                            // Возвращаем обратно наверх
                            scope.launch {
                                offsetY.animateTo(0f, animationSpec = tween(200))
                            }
                        }
                    }
                )
        ) {
            content(animateClose)
        }
    }
}

