package com.singlydevs.singly.models

data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val duration: String,
    val thumbnailUrl: String? = null, // можно использовать Coil
)
