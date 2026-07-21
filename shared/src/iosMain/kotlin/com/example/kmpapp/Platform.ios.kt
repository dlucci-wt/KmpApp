package com.example.kmpapp

import com.example.kmpapp.di.iosModule
import org.koin.core.module.Module

actual val platformModule: Module
    get() = iosModule