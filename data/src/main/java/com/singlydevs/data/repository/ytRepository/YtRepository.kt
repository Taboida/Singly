package com.singlydevs.data.repository.ytRepository

import org.schabi.newpipe.extractor.stream.StreamInfoItem

interface YtRepository {
    suspend fun getBestAudioUrl(youtubeUrl: String): String?
    suspend fun getSuggestions(query: String): List<String>
    suspend fun searchVideos(query: String): List<StreamInfoItem>
}