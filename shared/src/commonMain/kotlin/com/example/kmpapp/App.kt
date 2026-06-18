package com.example.kmpapp

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.kmpapp.design.WeatherTheme
import com.example.kmpapp.navigation.WeatherNavHost

@Composable
fun App() {
    val navController: NavHostController = rememberNavController()
    WeatherTheme {
        WeatherNavHost(navController = navController)
    }

}