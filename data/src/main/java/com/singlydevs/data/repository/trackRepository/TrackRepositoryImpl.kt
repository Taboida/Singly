package com.singlydevs.data.repository.trackRepository

import com.singlydevs.data.datasource.room.TrackDao
import com.singlydevs.data.datasource.room.entity.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject

internal class TrackRepositoryImpl @Inject constructor(
    private val trackDao: TrackDao
) : TrackRepository{

    override fun getLikedTracks(): Flow<List<Track>> {
        return trackDao.getAll()
    }

    override suspend fun addOrDeleteFromFavoritesTrack(track: Track) = withContext(Dispatchers.IO) {
        val likedTrack = trackDao.loadByUrl(track.ytVideoUrl)
        likedTrack?.let { trackDao.delete(it) } ?: trackDao.insertAll(track)
    }

    override fun isTrackLiked(track: Track) = trackDao.observeIsLiked(track.ytVideoUrl)

}