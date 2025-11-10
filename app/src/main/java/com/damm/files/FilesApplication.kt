package com.damm.files

import android.app.Application
import com.damm.files.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class FilesApplication: Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@FilesApplication)
            modules(appModule)
        }
    }

}
