package com.example.kmpapp.android

import android.app.Application
import com.example.kmpapp.di.androidModule
import com.example.kmpapp.di.appModule
import com.example.kmpapp.di.initKoin
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger

class KmpApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@KmpApplication)
            androidLogger()
            modules(appModule, androidModule)
        }
    }
}