package com.example.kmpapp

import com.example.kmpapp.di.androidModule
import org.koin.core.module.Module

actual val platformModule: Module
    get() = androidModule