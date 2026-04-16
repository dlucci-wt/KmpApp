package com.example.kmpapp.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState

import androidx.navigation.compose.rememberNavController
import com.example.kmpapp.ui.AlertsScreen
import com.example.kmpapp.ui.HomeScreen
import com.example.kmpapp.ui.HourlyScreen
import com.example.kmpapp.ui.SevenDayScreen
import kotlinx.serialization.Serializable

private enum class WeatherRoutes(val route: String) {
    HOME("home"),
    HOURLY("hourly"),
    SEVEN_DAY("7-day"),
    ALERTS("alerts")
}

@Serializable
sealed class Destinations(val route: String) {
    @Serializable
    data object HomeScreen : Destinations(route = WeatherRoutes.HOME.route)
    @Serializable
    data object HourlyScreen :
        Destinations(
            route = WeatherRoutes.HOURLY.route,
        ) //TODO:  Find a better icon for hourly

    @Serializable
    data object SevenDayScreen : Destinations(route = WeatherRoutes.SEVEN_DAY.route)
    @Serializable
    data object AlertsScreen : Destinations(route = WeatherRoutes.ALERTS.route)
}

val Destinations.icon: ImageVector
    get() =
        when (this) {
            is Destinations.HomeScreen -> Icons.Rounded.Home
            is Destinations.HourlyScreen -> Icons.Rounded.Favorite
            is Destinations.SevenDayScreen -> Icons.Rounded.DateRange
            is Destinations.AlertsScreen -> Icons.Rounded.Warning
        }

val Destinations.label: String
    get() =
        when (this) {
            is Destinations.HomeScreen -> "Home"
            is Destinations.HourlyScreen -> "Hourly"
            is Destinations.SevenDayScreen -> "7-Day"
            is Destinations.AlertsScreen -> "Alerts"
        }

@Composable
fun WeatherNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {

    Icons.Default.Home
    Scaffold(
        bottomBar = { WeatherBottomBar(navController) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Destinations.HomeScreen,
            modifier = modifier.padding(innerPadding)
        ) {
            composable<Destinations.HomeScreen> { HomeScreen() }
            composable<Destinations.HourlyScreen> { HourlyScreen() }
            composable<Destinations.SevenDayScreen> { SevenDayScreen() }
            composable<Destinations.AlertsScreen> { AlertsScreen() }
        }
    }
}

@Composable
fun WeatherBottomBar(navController: NavHostController) {
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route
    val screens = listOf(
        Destinations.HomeScreen,
        Destinations.HourlyScreen,
        Destinations.SevenDayScreen,
        Destinations.AlertsScreen
    )
    NavigationBar {
        screens.forEach { item ->
            val isSelected = currentRoute == item.route
            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label
                    )
                },
                selected = isSelected,
                onClick = { navController.navigate(item) }
            )
        }
    }
}