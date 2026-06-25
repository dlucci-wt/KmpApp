package com.example.kmpapp.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowCircleLeft
import androidx.compose.material.icons.filled.ArrowCircleRight
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CalendarViewDay
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.unit.dp
import com.example.kmpapp.base.*
import com.example.kmpapp.design.LocalWeatherColors
import com.example.kmpapp.design.LocalWeatherDimensions
import com.example.kmpapp.design.LocalWeatherTypography
import com.example.kmpapp.models.WeatherForecastModel
import com.example.kmpapp.viewmodel.WeatherState
import com.example.kmpapp.viewmodel.WeatherViewModel
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import kotlin.math.roundToInt
import kotlin.time.ExperimentalTime


@Composable
fun HomeScreen(
    viewModel: WeatherViewModel = koinViewModel(),
    modifier: Modifier = Modifier
) {

    val permissionGranted = remember { mutableStateOf(false) }
    val locationServices: LocationService = koinInject()
    locationServices.requestPermission {
        permissionGranted.value = it
    }

    if (permissionGranted.value) {
        PermissionGrantedHome(viewModel, locationServices)
    }
}

@Composable
fun PermissionGrantedHome(viewModel: WeatherViewModel, locationServices: LocationService) {
    val snackbarHostState = remember { SnackbarHostState() }
    val weatherData by viewModel.uiState.collectAsState()

    Scaffold(snackbarHost = { SnackbarHost(hostState = snackbarHostState) }) { _ ->
        LaunchedEffect(Unit) {
            viewModel.getWeather()
        }
        when (weatherData) {
            is WeatherState.Error -> LaunchedEffect(weatherData) { snackbarHostState.showSnackbar((weatherData as WeatherState.Error).message) }
            WeatherState.Loading -> LoadingWeather()
            is WeatherState.Success -> HomeWeather(
                weather = weatherData as WeatherState.Success,
                onRefresh = { viewModel.getWeather() })
        }
    }
}

@Composable
fun HomeWeather(
    modifier: Modifier = Modifier,
    weather: WeatherState.Success,
    onRefresh: () -> Unit
) {
    val dimens = LocalWeatherDimensions.current
    val colors = LocalWeatherColors.current
    Scaffold(
        modifier = Modifier.fillMaxSize().background(color = colors.navy)
    )
    { innerPadding ->
        Box(
            modifier = modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = dimens.spacing4).background(color = colors.navy)
                    .verticalScroll(
                        rememberScrollState()
                    )
            ) {
                TopSection(weather = weather, onRefresh = { onRefresh() })
                MainSection(weather = weather)
            }
        }
    }
}

@Composable
fun MainSection(weather: WeatherState.Success, modifier: Modifier = Modifier) {
    val hourlyForecast = weather.weather.hourlyForecast.combine()
    ScrollableForecast(forecast = hourlyForecast)

    Spacer(modifier = Modifier.height(10.dp))

    val dailyForecast = weather.weather.sevenDayForecast.combine()
    ScrollableForecast(forecast = dailyForecast)
}

@Composable
fun ScrollableForecast(forecast: List<WeatherForecastModel>, modifier: Modifier = Modifier) {
    val colors = LocalWeatherColors.current
    val dimens = LocalWeatherDimensions.current
    val typography = LocalWeatherTypography.current

    var currentlySelected by remember {
        mutableStateOf(0)
    }

    val is7Day = forecast.first().dayString.isNotBlank()

    val adjustedIndex = if (is7Day) {
        4
    } else {
        6
    }
    val forecastLabel = if (is7Day) {
        "7-Day Forecast"
    } else {
        "Hourly Forecast"
    }

    val forecastImage = if (is7Day) {
        Icons.Rounded.CalendarMonth
    } else {
        Icons.Rounded.AccessTime
    }

    val defaultButtonColors =
        ButtonDefaults.buttonColors(
            contentColor = Color.Transparent,
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent
        )

    Row(modifier = Modifier.fillMaxHeight()) {
        Image(
            imageVector = forecastImage,
            contentDescription = forecastLabel,
            colorFilter = ColorFilter.tint(color = colors.white),
            modifier = Modifier.align(Alignment.CenterVertically).padding(end = 5.dp)
        )

        Text(
            text = forecastLabel,
            style = typography.conditionLabel,
            color = colors.white,
            modifier = Modifier.align(Alignment.CenterVertically)
        )

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                currentlySelected -= adjustedIndex
            },
            enabled = currentlySelected > 0,
            colors = defaultButtonColors
        ) {
            Image(
                imageVector = Icons.Filled.ArrowCircleLeft,
                contentDescription = "back",
                colorFilter = if (currentlySelected == 0) ColorFilter.tint(color = Color.Gray) else ColorFilter.tint(
                    color = colors.white
                )
            )
        }

        Button(
            onClick = {
                currentlySelected += adjustedIndex
            },
            enabled = currentlySelected < forecast.size,
            colors = defaultButtonColors,
        ) {
            Image(
                imageVector = Icons.Filled.ArrowCircleRight,
                contentDescription = "forward",
                colorFilter = if (currentlySelected == forecast.size) ColorFilter.tint(color = Color.Gray) else ColorFilter.tint(
                    color = colors.white
                )
            )
        }
    }

    Column(modifier = modifier.fillMaxSize().padding(top = 10.dp)) {
        val listState = rememberLazyListState()

        LaunchedEffect(currentlySelected) {
            listState.animateScrollToItem(currentlySelected)
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(if(is7Day) dimens.spacing3 else dimens.spacing2),
            state = listState
        ) {
            items(forecast) { current ->
                val precipitationLabel = if (current.precipitationProbability > 0) {
                    "${current.precipitationProbability}%"
                } else ""
                val highTempLabel = if (is7Day) {
                    current.highTemperature
                } else current.temperature
                val lowTempLabel = if (is7Day) {
                    current.lowTemperature.toString()
                } else ""
                val dayLabel = current.dateTime //check time for now vs today
                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Text(
                        text = highTempLabel.toString(),
                        style = typography.screenTitle,
                        color = colors.white
                    )
                    if(is7Day) {
                        Text(
                            text = lowTempLabel,
                            style = typography.screenTitle,
                            color = Color.Gray
                        )
                    }
                    Image(
                        painter = painterResource(current.weatherCode.weatherCodeIcon(true)),
                        modifier = Modifier.height(30.dp).width(30.dp),
                        contentDescription = current.weatherCode.weatherCodeString()
                    )
                    Text(
                        text = precipitationLabel,
                        style = typography.screenTitle,
                        color = colors.white
                    )
                    if(is7Day) {
                        Text(
                            text = current.dayString,
                            style = typography.screenTitle,
                            color = colors.white
                        )
                    }
                    Text(
                        text = dayLabel,
                        style = typography.screenTitle,
                        color = colors.white
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalTime::class)
@Composable
fun TopSection(
    weather: WeatherState.Success,
    modifier: Modifier = Modifier,
    onRefresh: () -> Unit
) {
    val colors = LocalWeatherColors.current
    val typography = LocalWeatherTypography.current
    val dimens = LocalWeatherDimensions.current

    val temperatureUnit = weather.weather.currentUnits.temperatureUnit.first()
    val highTempLabel =
        "${weather.weather.sevenDayForecast.highTempEachDay.first().roundToInt().tempToF()}$temperatureUnit"
    val lowTempLabel =
        "${weather.weather.sevenDayForecast.lowTempEachDay.first().roundToInt().tempToF()}$temperatureUnit"
    val temperatureLabel = "${weather.weather.currentWeather.temperature.roundToInt().tempToF()}${temperatureUnit}"
    val feelsLikeLabel =
        "Feels like ${
            weather.weather.currentWeather.feelsLike.roundToInt().tempToF()
        }${temperatureUnit}"

    val highLow = "High $highTempLabel · Low $lowTempLabel\""

    Column(
        modifier = modifier.fillMaxSize().padding(dimens.spacing4),
        verticalArrangement = Arrangement.spacedBy(dimens.spacing1)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = dimens.spacing1),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(weather.locationInformation.cityName, style = typography.appTitle, color = colors.white)
                Row(
                    modifier = Modifier.padding(top = dimens.spacing12)
                ) {
                    Image(
                        painter = painterResource(weather.weather.currentWeather.weatherCode.weatherCodeIcon(true)),
                        contentDescription = "Weather",
                        modifier = Modifier.height(20.dp).width(20.dp)
                    )
                    Text(
                        style = typography.conditionLabel,
                        text = weather.weather.currentWeather.weatherCode.weatherCodeString(),
                        color = colors.white,
                    )
                }
                Text(text = temperatureLabel, style = typography.temperatureDisplay, color = colors.white)
                Column(
                    modifier = Modifier.padding(top = dimens.spacing8)
                ) {
                    Text(text = feelsLikeLabel, style = typography.conditionLabel, color = colors.white)
                    Text(text = highLow, style = typography.conditionLabel, color = colors.white)
                }

            }
        }
    }
}

@Composable
fun LoadingWeather() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}
