package com.example.kmpapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import com.example.kmpapp.ui.HomeScreen
import com.example.kmpapp.viewmodel.WeatherViewModel
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel

@Serializable
data object HomeScreen

@Serializable
data object WeatherGraph

@Composable
fun WeatherNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
        NavHost(
            navController = navController,
            startDestination = WeatherGraph,
        ) {
            navigation<WeatherGraph>(startDestination = HomeScreen) {
                composable<HomeScreen> {
                    val parentEntry = remember(it) {
                        navController.getBackStackEntry<WeatherGraph>()
                    }
                    val viewModel = koinViewModel<WeatherViewModel>(viewModelStoreOwner = parentEntry)
                    HomeScreen(viewModel)
                }
            }
        }
    }