package com.singlydevs.data.repository.local.trackRepository

import com.singlydevs.data.common.DefaultPlayLists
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
        return trackDao.getLiked()
    }

    override suspend fun addOrDeleteFromFavoritesTrack(track: Track) = withContext(Dispatchers.IO) {
        val trackInDB = trackDao.loadByUrl(track.ytVideoUrl)
        val isTrackLiked = trackInDB?.playlists?.contains(DefaultPlayLists.LIKED.name) ?: false

        if (isTrackLiked) {
            val playlists = trackInDB.playlists.toMutableList()
            playlists.remove(DefaultPlayLists.LIKED.name)

            if (playlists.isEmpty())
                trackDao.delete(trackInDB)
            else
                trackDao.upsertAll(trackInDB.copy(playlists = playlists))
        } else {
            val playlists = trackInDB?.playlists?.toMutableList() ?: mutableListOf()
            playlists.add(DefaultPlayLists.LIKED.name)
            trackDao.upsertAll(track.copy(playlists = playlists))
        }
    }

    override fun isTrackLiked(track: Track) = trackDao.observeIsLiked(track.ytVideoUrl)

}