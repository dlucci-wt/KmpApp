package com.example.kmpapp.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowCircleLeft
import androidx.compose.material.icons.filled.ArrowCircleRight
import androidx.compose.material.icons.filled.PunchClock
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.PunchClock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.Role.Companion.Button
import androidx.compose.ui.unit.dp
import com.example.kmpapp.base.*
import com.example.kmpapp.design.*
import com.example.kmpapp.viewmodel.WeatherState
import com.example.kmpapp.viewmodel.WeatherViewModel
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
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

                /**
                 * TODO on top section:
                 * 1. Add hourly forecast (scrollable so LazyRow)
                 * 2. Add 10 day forecast (scrollable so LazyRow)
                 * 3. Add precipitation
                 * 4. Add Wind (including direction)
                 * 5. Add sunrise/sunset
                 * 6. Add air pressure
                 * 7. Add air quality
                 * 8. Add UV index reading
                 * **Stretch**
                 * 9. Add humidity
                 * 10. Add visibility
                 * 11. Add pollen forecast
                 */
                TopSection(weather = weather, onRefresh = { onRefresh() })
                MainSection(weather = weather)
            }
        }
    }
}

@Composable
fun MainSection(weather: WeatherState.Success, modifier: Modifier = Modifier) {

    HourlyForecast(weather)
}

@Composable
fun HourlyForecast(weather: WeatherState.Success, modifier: Modifier = Modifier) {
    val colors = LocalWeatherColors.current
    val dimens = LocalWeatherDimensions.current
    val typography = LocalWeatherTypography.current

    val hourlyForecast = weather.weather.hourlyForecast.combine()

    var currentHour by remember {
        mutableStateOf(0)
    }
    Row(modifier = Modifier.fillMaxHeight()) {

        Image(
            imageVector = Icons.Rounded.AccessTime,
            contentDescription = "clock",
            colorFilter = ColorFilter.tint(color = colors.white),
            modifier = Modifier.align(Alignment.CenterVertically).padding(end = 5.dp)
        )
        Text(
            text = "Hourly Forecast",
            style = typography.conditionLabel,
            color = colors.white,
            modifier = Modifier.align(Alignment.CenterVertically)
        )

        Spacer(modifier = Modifier.weight(1f))


        Button(
            onClick = {
                currentHour -= 6
            },
            enabled = currentHour > 0,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = Color.Transparent,
                disabledContainerColor = Color.Transparent
            )
        ) {
            Image(
                imageVector = Icons.Filled.ArrowCircleLeft,
                contentDescription = "back",
                colorFilter = if(currentHour == 0) ColorFilter.tint(color = Color.Gray) else ColorFilter.tint(color = colors.white),
                modifier = Modifier.padding(end = 8.dp)
            )
        }

        Button(
            onClick = {
                currentHour += 6
            },
            enabled = currentHour < hourlyForecast.size,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = Color.Transparent,
                disabledContentColor = Color.Transparent
            )
        ) {
            Image(
                imageVector = Icons.Filled.ArrowCircleRight,
                contentDescription = "forward",
                colorFilter = if(currentHour == hourlyForecast.size) ColorFilter.tint(color = Color.Gray) else ColorFilter.tint(color = colors.white),
            )
        }
    }
    Column(modifier = modifier.fillMaxSize().padding(top = 10.dp)) {
        val listState = rememberLazyListState()

        LaunchedEffect(currentHour) {
            listState.animateScrollToItem(currentHour)
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(dimens.spacing2),
            state = listState
        ) {
            items(hourlyForecast) { hourly ->
                val precipitationLabel =
                    if (hourly.precipitationProbability != 0) "${hourly.precipitationProbability}%" else ""
                val temperature = hourly.temperature.roundToInt().tempToF().toString()
                val timeLabel = if (hourlyForecast.first().time == hourly.time) "Now" else hourly.time
                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Text(
                        text = temperature,
                        style = typography.statLabel,
                        color = colors.white
                    )
                    Image(
                        painter = painterResource(hourly.weatherCode.weatherCodeIcon(true)),
                        modifier = Modifier.height(30.dp).width(30.dp),
                        contentDescription = "weather"
                    )

                    Text(
                        text = precipitationLabel,
                        style = typography.statLabel,
                        color = colors.white
                    )
                    Text(
                        text = timeLabel,
                        style = typography.statLabel,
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
