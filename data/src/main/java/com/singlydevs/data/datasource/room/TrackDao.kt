package com.singlydevs.data.datasource.room

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import com.singlydevs.data.datasource.room.entity.Track
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackDao {
    @Query("SELECT EXISTS(SELECT 1 FROM liked WHERE ytVideoUrl = :url)")
    fun observeIsLiked(url: String): Flow<Boolean>

    @Query("SELECT * FROM liked")
    fun getAll(): Flow<List<Track>>

    @Query("SELECT * FROM liked WHERE ytVideoUrl = :url LIMIT 1")
    suspend fun loadByUrl(url: String): Track?

    @Insert
    suspend fun insertAll(vararg tracks: Track)

    @Delete
    suspend fun delete(track: Track)
}