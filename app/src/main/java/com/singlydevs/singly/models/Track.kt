package com.singlydevs.singly.models

import com.singlydevs.data.datasource.room.entity.Track

data class Track(
    val title: String,
    val artist: String,
    val duration: String,
    val thumbnailUrl: String?,
    val ytVideoUrl: String
) {
    fun toDatabaseEntity() = Track(ytVideoUrl, title, artist, duration, thumbnailUrl)
}
