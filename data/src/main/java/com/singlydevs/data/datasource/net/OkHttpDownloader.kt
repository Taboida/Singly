package com.singlydevs.data.datasource.net

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.schabi.newpipe.extractor.downloader.Downloader
import org.schabi.newpipe.extractor.downloader.Request as NpRequest
import org.schabi.newpipe.extractor.downloader.Response as NpResponse

// Простая реализация Downloader через OkHttp
internal class OkHttpDownloader(private val okHttpClient: OkHttpClient) : Downloader() {

    override fun execute(request: NpRequest): NpResponse {
        val requestBody = request.dataToSend()?.toRequestBody()
        val reqBuilder = Request.Builder()
            .url(request.url())
            .method(request.httpMethod(), requestBody)

        request.headers().forEach { (key, values) ->
            values.forEach { value -> reqBuilder.addHeader(key, value) }
        }

        okHttpClient.newCall(reqBuilder.build()).execute().use { response ->
            val body = response.body.string()
            return NpResponse(
                response.code,
                response.message,
                response.headers.toMultimap(),
                body,
                response.request.url.toString()
            )
        }
    }

}