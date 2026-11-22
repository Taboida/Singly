package com.singlydevs.data.repository

interface YtRepository {
    suspend fun getBestAudioUrl(youtubeUrl: String): String?
}