package com.singlydevs.data.datasource.room

import androidx.room3.ColumnTypeConverter
import kotlinx.serialization.json.Json

class RoomConverters {
    private val json = Json { ignoreUnknownKeys = true }

    @ColumnTypeConverter
    fun fromStringList(list: List<String>): String {
        return json.encodeToString(list)
    }

    @ColumnTypeConverter
    fun toStringList(jsonString: String): List<String> {
        if (jsonString.isBlank()) return listOf()
        return json.decodeFromString(jsonString)
    }
}

