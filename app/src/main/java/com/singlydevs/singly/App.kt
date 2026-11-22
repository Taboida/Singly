package com.singlydevs.singly

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.downloader.Downloader
import org.schabi.newpipe.extractor.localization.Localization
import javax.inject.Inject

@HiltAndroidApp
class App : Application() {
    @Inject
    lateinit var downloader: Downloader

    override fun onCreate() {
        super.onCreate()
        // TODO: определять что за язык в системе и его передавать
        NewPipe.init(downloader, Localization("ru", "RU"))
    }
}