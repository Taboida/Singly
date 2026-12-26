package com.singlydevs.data.repository.local.trackRepository

import com.singlydevs.data.datasource.room.entity.Track
import kotlinx.coroutines.flow.Flow

interface TrackRepository {
    fun getLikedTracks(): Flow<List<Track>>
    suspend fun addOrDeleteFromFavoritesTrack(track: Track)
    fun isTrackLiked(track: Track): Flow<Boolean>
}