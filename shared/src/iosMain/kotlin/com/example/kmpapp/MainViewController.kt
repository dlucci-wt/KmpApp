package com.example.kmpapp

import androidx.compose.ui.window.ComposeUIViewController
import com.example.kmpapp.di.appModule
import com.example.kmpapp.di.initKoin
import com.example.kmpapp.di.iosModule

fun MainViewController() = ComposeUIViewController( configure = { initKoin{ modules(appModule, iosModule)} } ) {
    App()
}