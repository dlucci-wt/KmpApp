package com.example.kmpapp.di

import com.example.kmpapp.base.LocationService
import com.example.kmpapp.services.AndroidLocationService
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val androidModule = module {
    single<LocationService> { AndroidLocationService(androidContext()) }
}