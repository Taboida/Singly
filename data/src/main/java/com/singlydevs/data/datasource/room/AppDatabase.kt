package com.singlydevs.data.datasource.room

import androidx.room3.ColumnTypeConverters
import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.singlydevs.data.datasource.room.entity.Track

@Database(
    entities = [Track::class],
    version = 2,
    exportSchema = true
)
@ColumnTypeConverters(RoomConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun trackDao(): TrackDao
}