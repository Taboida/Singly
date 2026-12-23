package com.singlydevs.data.datasource.room.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "liked")
data class Track(
    @PrimaryKey val ytVideoUrl: String,
    @ColumnInfo val title: String,
    @ColumnInfo val artist: String,
    @ColumnInfo val duration: String,
    @ColumnInfo val smallestThumbnailUrl: String?,
    @ColumnInfo val bestThumbnailUrl: String?
)
