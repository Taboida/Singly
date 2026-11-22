package com.singlydevs.data.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.downloader.Downloader
import javax.inject.Inject

internal class YtRepositoryImpl @Inject constructor(
    private val downloader: Downloader
) : YtRepository {
    override suspend fun getBestAudioUrl(youtubeUrl: String): String? = withContext(Dispatchers.IO) {
        // Получаем экстрактор для YouTube и парсим страницу
        val extractor = ServiceList.YouTube.getStreamExtractor(youtubeUrl)
        extractor.fetchPage()

        // Берем список аудиопотоков и выбираем с лучшим битрейтом
        val bestAudio = extractor.audioStreams.maxByOrNull { it.averageBitrate }

        return@withContext bestAudio?.content // Прямая ссылка на аудиофайл
    }
}