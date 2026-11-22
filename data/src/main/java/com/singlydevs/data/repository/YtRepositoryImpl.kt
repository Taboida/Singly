package com.singlydevs.data.repository

import android.text.Html
import android.util.Log
import android.view.inputmethod.InlineSuggestion
import androidx.core.text.HtmlCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.downloader.Downloader
import org.schabi.newpipe.extractor.stream.StreamInfoItem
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

    private fun decodeSuggestion(rawSuggestion: String): String {
        return HtmlCompat.fromHtml(rawSuggestion, HtmlCompat.FROM_HTML_MODE_LEGACY)
            .toString()
    }

    override suspend fun getSuggestions(query: String): List<String> = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext emptyList()

        return@withContext try {
            val extractor = ServiceList.YouTube.suggestionExtractor
            val suggestions = extractor.suggestionList(query).map { decodeSuggestion(it) }
            Log.d("TEST", "Suggestions search")
            suggestions.take(10) // берем 10 подсказок, приходит 14, но это как по мне много
        } catch (e: Exception) {
            Log.w("TEST", e.localizedMessage ?: "")
            e.printStackTrace()
            emptyList() // При сбое сети просто не показываем подсказки
        }
    }

    override suspend fun searchVideos(query: String): List<StreamInfoItem> = withContext(Dispatchers.IO) {
        val searchExtractor = ServiceList.YouTube.getSearchExtractor(query)
        searchExtractor.fetchPage()

        // Фильтруем только видео (поиск также возвращает каналы и плейлисты)
        searchExtractor.initialPage.items.filterIsInstance<StreamInfoItem>()
    }
}