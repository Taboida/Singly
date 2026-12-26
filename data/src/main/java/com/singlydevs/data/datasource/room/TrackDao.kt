package com.singlydevs.data.datasource.room

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Query
import androidx.room3.Upsert
import com.singlydevs.data.datasource.room.entity.TRACKS_TABLE_NAME
import com.singlydevs.data.datasource.room.entity.Track
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackDao {
    @Query("""
    SELECT EXISTS(
        SELECT 1 FROM $TRACKS_TABLE_NAME 
        WHERE ytVideoUrl = :url 
        AND playlists LIKE '%"LIKED"%'
    )
    """)
    fun observeIsLiked(url: String): Flow<Boolean>

    @Query("SELECT * FROM $TRACKS_TABLE_NAME")
    fun getAll(): Flow<List<Track>>

    @Query(
        """
            SELECT * FROM $TRACKS_TABLE_NAME 
        WHERE playlists LIKE '%"LIKED"%'
        """
    )
    fun getLiked(): Flow<List<Track>>

    @Query("SELECT * FROM $TRACKS_TABLE_NAME WHERE ytVideoUrl = :url LIMIT 1")
    suspend fun loadByUrl(url: String): Track?

    @Query("SELECT * FROM $TRACKS_TABLE_NAME WHERE playlists = :playlists LIMIT 1")
    suspend fun loadByPlaylists(playlists: String): Track?

    @Upsert
    suspend fun upsertAll(vararg tracks: Track)

    @Delete
    suspend fun delete(track: Track)
}