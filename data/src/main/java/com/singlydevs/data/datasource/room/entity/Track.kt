package com.singlydevs.data.datasource.room.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import java.util.Collections.emptyList

internal const val TRACKS_TABLE_NAME = "tracks"

@Entity(tableName = TRACKS_TABLE_NAME)
data class Track(
    @PrimaryKey val ytVideoUrl: String,
    @ColumnInfo val title: String,
    @ColumnInfo val artist: String,
    @ColumnInfo val duration: String,
    @ColumnInfo val playlists: List<String> = emptyList(),
    @ColumnInfo val smallestThumbnailUrl: String?,
    @ColumnInfo val bestThumbnailUrl: String?
)
