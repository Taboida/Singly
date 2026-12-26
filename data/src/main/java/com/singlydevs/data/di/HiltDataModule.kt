package com.singlydevs.data.di

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.singlydevs.data.datasource.net.OkHttpDownloader
import com.singlydevs.data.datasource.room.AppDatabase
import com.singlydevs.data.datasource.room.TrackDao
import com.singlydevs.data.repository.local.trackRepository.TrackRepository
import com.singlydevs.data.repository.local.trackRepository.TrackRepositoryImpl
import com.singlydevs.data.repository.remote.ytRepository.YtRepository
import com.singlydevs.data.repository.remote.ytRepository.YtRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import org.schabi.newpipe.extractor.downloader.Downloader
import javax.inject.Singleton

private const val ROOM_DB_NAME = "singly-database"

@Module
@InstallIn(SingletonComponent::class)
object HiltDataModule {
    @Provides
    @Singleton
    fun provideTrackRepository(trackDao: TrackDao): TrackRepository = TrackRepositoryImpl(trackDao)

    @Provides
    @Singleton
    fun provideTrackDao(db: AppDatabase) = db.trackDao()

    @Provides
    @Singleton
    fun provideRoomDB(@ApplicationContext applicationContext: Context): AppDatabase {
        return Room.databaseBuilder<AppDatabase>(applicationContext, ROOM_DB_NAME)
            .setDriver(AndroidSQLiteDriver())
            .build()
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
//        .addInterceptor(BrotliInterceptor) - Почему-то с Brotli скорость ниже
        .build()

    @Provides
    @Singleton
    fun provideOkHttpDownloader(okHttpClient: OkHttpClient): Downloader = OkHttpDownloader(okHttpClient)

    @Provides
    @Singleton
    fun provideYtRepository(downloader: Downloader): YtRepository = YtRepositoryImpl(downloader)
}