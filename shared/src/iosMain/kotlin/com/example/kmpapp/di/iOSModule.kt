package com.example.kmpapp.di

import com.example.kmpapp.base.LocationService
import com.example.kmpapp.services.iOSLocationServices
import org.koin.dsl.module

val iosModule = module {
    single<LocationService> { iOSLocationServices() }
}