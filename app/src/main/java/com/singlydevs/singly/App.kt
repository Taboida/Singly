package com.singlydevs.singly

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.downloader.Downloader
import org.schabi.newpipe.extractor.localization.Localization
import java.util.Locale
import javax.inject.Inject

@HiltAndroidApp
class App : Application() {
    @Inject
    lateinit var downloader: Downloader

    override fun onCreate() {
        super.onCreate()
        val deviceLocale = Locale.getDefault()
        NewPipe.init(downloader, Localization.fromLocale(deviceLocale))
    }
}