package com.singlydevs.data.di

import com.singlydevs.data.datasource.net.OkHttpDownloader
import com.singlydevs.data.repository.YtRepository
import com.singlydevs.data.repository.YtRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.brotli.BrotliInterceptor
import org.schabi.newpipe.extractor.downloader.Downloader
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object HiltDataModule {
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
//        .addInterceptor(BrotliInterceptor) - Почему то с Brotli скорость ниже
        .build()

    @Provides
    @Singleton
    fun provideOkHttpDownloader(okHttpClient: OkHttpClient): Downloader = OkHttpDownloader(okHttpClient)

    @Provides
    @Singleton
    fun provideYtRepository(downloader: Downloader): YtRepository = YtRepositoryImpl(downloader)
}