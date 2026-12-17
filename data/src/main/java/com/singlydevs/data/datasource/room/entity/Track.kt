package com.singlydevs.data.datasource.room.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "liked")
data class Track(
    @PrimaryKey val ytVideoUrl: String,
    @ColumnInfo(name = "title") val title: String,
    @ColumnInfo(name = "artist") val artist: String,
    @ColumnInfo(name = "duration") val duration: String,
    @ColumnInfo(name = "thumbnailUrl") val thumbnailUrl: String?
)
