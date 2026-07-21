package com.example.kmpapp

import com.example.kmpapp.di.appModule
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration

expect val platformModule: Module

fun initKoin(config : KoinAppDeclaration) {
    startKoin {
        config?.invoke(this)
        modules(appModule, platformModule)
    }
}