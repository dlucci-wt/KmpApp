package com.example.kmpapp

import com.example.kmpapp.di.webModule
import org.koin.core.module.Module

actual val platformModule: Module
    get() = webModule