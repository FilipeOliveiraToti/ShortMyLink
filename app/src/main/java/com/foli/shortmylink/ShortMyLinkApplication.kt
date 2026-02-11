package com.foli.shortmylink

import android.app.Application
import com.foli.shortmylink.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.GlobalContext.startKoin

class ShortMyLinkApplication: Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@ShortMyLinkApplication)
            modules(appModule)
        }
    }
}