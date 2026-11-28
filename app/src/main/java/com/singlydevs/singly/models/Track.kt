package com.singlydevs.singly.models

data class Track(
    val title: String,
    val artist: String,
    val duration: String,
    val thumbnailUrl: String?,
    val ytVideoUrl: String
)
