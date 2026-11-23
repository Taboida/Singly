package com.singlydevs.singly.ui.common

import java.util.Locale

fun Long.formatDuration(): String {
    if (this < 0) return "LIVE" // Для прямых трансляций NewPipe возвращает -1

    val hours = this / 3600
    val minutes = (this % 3600) / 60
    val seconds = this % 60

    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%d:%02d", minutes, seconds)
    }
}
