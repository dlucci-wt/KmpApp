package com.example.kmpapp

import androidx.compose.ui.window.ComposeUIViewController
import com.example.kmpapp.di.initKoin

fun MainViewController() = ComposeUIViewController( configure = { initKoin() } ) {
    App()
}