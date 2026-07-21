package com.example.kmpapp.di

import com.example.kmpapp.base.LocationService
import com.example.kmpapp.services.WebLocationServices
import org.koin.dsl.module

val webModule = module {
    single<LocationService> { WebLocationServices(get()) }
}