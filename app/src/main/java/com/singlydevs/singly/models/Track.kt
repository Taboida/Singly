package com.singlydevs.singly.models

import com.singlydevs.data.datasource.room.entity.Track

data class Track(
    val title: String,
    val artist: String,
    val duration: String,
    val smallestThumbnailUrl: String?,
    val bestThumbnailUrl: String?,
    val ytVideoUrl: String,
    val playlist: String? = null
) {
    fun toDatabaseEntity() = Track(
        ytVideoUrl = ytVideoUrl,
        title = title,
        artist = artist,
        duration = duration,
        smallestThumbnailUrl = smallestThumbnailUrl,
        bestThumbnailUrl = bestThumbnailUrl
    )
}
