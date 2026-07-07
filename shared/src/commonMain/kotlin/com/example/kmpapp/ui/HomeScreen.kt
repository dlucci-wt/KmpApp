package com.example.kmpapp.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowCircleLeft
import androidx.compose.material.icons.filled.ArrowCircleRight
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material.icons.filled.WindPower
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CalendarViewDay
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.room.util.TableInfo
import com.example.kmpapp.base.*
import com.example.kmpapp.design.LocalWeatherColors
import com.example.kmpapp.design.LocalWeatherDimensions
import com.example.kmpapp.design.LocalWeatherTypography
import com.example.kmpapp.models.LocationInformation
import com.example.kmpapp.models.WeatherForecastModel
import com.example.kmpapp.models.WeatherResponse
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeWeather(
    modifier: Modifier = Modifier,
    weather: WeatherState.Success,
    onRefresh: () -> Unit
) {
    val dimens = LocalWeatherDimensions.current
    val colors = LocalWeatherColors.current

    val isRefreshing by remember { mutableStateOf(false) }

    val weatherBackground = weather.weather.currentWeather.weatherCode.weatherCodeColor(colors)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = weatherBackground
    )
    { innerPadding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
        ) {
            LazyVerticalGrid(
                modifier = Modifier.fillMaxSize(),
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(
                    start = dimens.spacing4,
                    end = dimens.spacing4,
                    top = innerPadding.calculateTopPadding()
                )
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    /**
                     * TODO:
                     * Confirm styling
                     */
                    TopSection(
                        weather = weather.weather,
                        modifier = Modifier.fillMaxWidth(),
                        locationInformation = weather.locationInformation
                    )
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    MainSection(weather = weather.weather)
                }
                item(span = { GridItemSpan(maxLineSpan) })
                {
                    Column {
                        Spacer(
                            modifier = Modifier.height(20.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            /**
                             * Todo
                             * Add boarder
                             * Add margin
                             * Look at font
                             */
                            Precipitation(weather.weather)
                            /**
                             * TODO
                             * add compass arrow
                             */
                            Wind(weather.weather)
                        }
                    }
                }
                item(span = { GridItemSpan(maxLineSpan) })
                {
                    Column {
                        Spacer(
                            modifier = Modifier.height(20.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            /**
                             * ToDo:
                             * Add graph for daylight times
                             * Make it look better
                             */
                            SunriseSunset(weather.weather)
                            /**
                             * ToDo
                             * Add color coded graph to determine intensity
                             * Fix margins/make it look better
                             */
                            Uv(weather.weather)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Uv(weather : WeatherResponse) {
    val dimens = LocalWeatherDimensions.current
    val colors = LocalWeatherColors.current
    val typography = LocalWeatherTypography.current

    val uvIndex = weather.hourlyForecast.uvIndex.first().roundToInt()
    val uvIndexInformation = uvIndex.parseColor(colors)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.height(200.dp).background(color = Color.Black, shape = RoundedCornerShape(12.dp))
    ) {
        Row {
            Icon(
                imageVector = Icons.Filled.WbSunny,
                tint = colors.white,
                contentDescription = "UV Index"
            )
            Text(
                text = "UV index",
                color = colors.white,
                style = typography.screenTitle.copy(fontSize = 20.sp)
            )
        }
        Text(
            text = uvIndex.toString(),
            color = colors.white,
            style = typography.appTitle
        )
        Text(
            text = uvIndexInformation.first,
            style = typography.screenTitle,
            color = uvIndexInformation.second
        )
    }
}

@Composable
fun SunriseSunset(weather: WeatherResponse) {
    val dimens = LocalWeatherDimensions.current
    val colors = LocalWeatherColors.current
    val typography = LocalWeatherTypography.current

    val sunrise = LocalDateTime.parse(weather.sevenDayForecast.sunriseEachDay.first()).toInstant(TimeZone.UTC).toLocalDateTime(TimeZone.currentSystemDefault()).parseReadable()
    val sunset = LocalDateTime.parse(weather.sevenDayForecast.sunsetEachDay.first()).toInstant(TimeZone.UTC).toLocalDateTime(
        TimeZone.currentSystemDefault()).parseReadable()
    Column(
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.background(color = Color.Black, shape = RoundedCornerShape(12.dp))
    ) {
        Row {
            Icon(
                imageVector = Icons.Filled.WbTwilight,
                contentDescription = "Sunrise & Sunset times",
                tint = colors.white
            )
            Text(
                text = "Sunrise & sunset",
                color = colors.white,
                style = typography.appTitle.copy(fontSize = 20.sp)
            )
        }
        Column {
            Row {
                Icon(
                    imageVector = Icons.Filled.WbSunny,
                    contentDescription = "Sunrise time",
                    tint = colors.white
                )
                Text(
                    text = sunrise,
                    style = typography.dayLabels.copy(fontSize = 14.sp),
                    color = colors.white
                )
            }
            Row {
                Icon(
                    imageVector = Icons.Filled.WbTwilight,
                    contentDescription = "Sunset time",
                    tint = colors.white
                )
                Text(
                    text = sunset,
                    style = typography.dayLabels.copy(fontSize = 14.sp),
                    color = colors.white
                )
            }
        }
    }
}

@Composable
fun Wind(weather: WeatherResponse) {
    val dimens = LocalWeatherDimensions.current
    val colors = LocalWeatherColors.current
    val typography = LocalWeatherTypography.current

    val windText = "${weather.currentWeather.windspeed.toDouble().kphToMph().roundToInt()} mph"
    val windDirection = "From ${weather.currentWeather.windDirection.toInt().toCardinalDirection()}"

    Box(contentAlignment = Alignment.TopCenter) {
        Canvas(modifier = Modifier.size(175.dp)) {
            drawCircle(
                color = Color.Black
            )
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.wrapContentWidth().padding(top = 20.dp)) {
                Icon(
                    imageVector = Icons.Filled.WindPower,
                    contentDescription = "wind",
                    tint = Color.White
                )
                Text(
                    text = " Wind",
                    style = typography.appTitle.copy(fontSize = 20.sp),
                    color = colors.white
                )
            }
            Text(
                text = windText,
                style = typography.appTitle,
                color = colors.white
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = windDirection,
                style = typography.screenTitle,
                color = colors.white
            )
        }

    }
}

@Composable
fun Precipitation(weather : WeatherResponse) {
    val colors = LocalWeatherColors.current
    val dimens = LocalWeatherDimensions.current
    val typography = LocalWeatherTypography.current

    val precipitationLabel = weather.currentWeather.precipitation.roundToInt().mmToIn()
    val precipitationUnitLabel = "in"
    val bottomText = if(precipitationLabel > 0) {
        ""
    } else {
        "No precipitation expected today"
    }
    Box(
        modifier = Modifier.background(color = Color.Black, shape = RoundedCornerShape(12.dp)).height(100.dp)
    ) {
        Column() {
            Row(
                modifier = Modifier.wrapContentSize(),
                horizontalArrangement = Arrangement.Center
            ) {
                Image(
                    imageVector = Icons.Filled.WaterDrop,
                    contentDescription = "Precipitation",
                    colorFilter = ColorFilter.tint(colors.white)
                )
                Text(
                    text = "Precipitation",
                    style = typography.appTitle.copy(fontSize = 20.sp),
                    color = colors.white
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "$precipitationLabel $precipitationUnitLabel",
                color = colors.white,
                style = typography.appTitle
            )
            if(bottomText.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = bottomText,
                    color = colors.white,
                    style = typography.dayLabels
                )
            }
        }
    }
}


@Composable
fun MainSection(weather: WeatherResponse, modifier: Modifier = Modifier) {
    val hourlyForecast = weather.hourlyForecast.combine(weather.sevenDayForecast.sunriseEachDay.first(), weather.sevenDayForecast.sunsetEachDay.first())
    val dailyForecast = weather.sevenDayForecast.combine()
    Column{
        ScrollableForecast(forecast = hourlyForecast, modifier = modifier)
        Spacer(modifier = Modifier.height(30.dp))
        ScrollableForecast(forecast = dailyForecast)
    }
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
    Column(modifier = Modifier.background(color = Color.Black, shape = RoundedCornerShape(12.dp)).padding(horizontal = 10.dp, vertical = 10.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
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
        Column(modifier = modifier.fillMaxWidth().padding(top = 10.dp)) {
            val listState = rememberLazyListState()

            LaunchedEffect(currentlySelected) {
                listState.animateScrollToItem(currentlySelected)
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(if (is7Day) dimens.spacing3 else dimens.spacing2),
                state = listState,
                modifier = Modifier.fillMaxHeight()
            ) {
                itemsIndexed(forecast) { index, current ->
                    val precipitationLabel = if (current.precipitationProbability > 0) {
                        "${current.precipitationProbability}%"
                    } else ""
                    val highTempLabel = if (is7Day) {
                        current.highTemperature
                    } else current.temperature
                    val lowTempLabel = if (is7Day) {
                        current.lowTemperature.toString()
                    } else ""
                    val dayLabel = if(index == 0 && !is7Day){
                            "Now"
                    } else current.dateTime
                    val modifier = modifier.fillMaxHeight().then(if(is7Day) Modifier.border(width = 1.dp, shape = CircleShape, color = colors.lightGrey).padding(10.dp) else Modifier)
                    Column(
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = modifier
                    ) {
                        Text(
                            text = highTempLabel.toString(),
                            style = typography.screenTitle,
                            color = colors.white
                        )
                        if (is7Day) {
                            Text(
                                text = lowTempLabel,
                                style = typography.screenTitle,
                                color = Color.Gray
                            )
                        }

                        Image(
                            painter = painterResource(current.weatherCode.weatherCodeIcon(current.isDay)),
                            modifier = Modifier.height(30.dp).width(30.dp),
                            contentDescription = current.weatherCode.weatherCodeString()
                        )
                        Text(
                            text = precipitationLabel,
                            style = typography.screenTitle,
                            color = colors.white
                        )
                        if (is7Day) {
                            Text(
                                text = if(index == 0) "Today" else current.dayString,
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
}

@OptIn(ExperimentalTime::class)
@Composable
fun TopSection(
    weather: WeatherResponse,
    locationInformation: LocationInformation,
    modifier: Modifier = Modifier
) {
    val colors = LocalWeatherColors.current
    val typography = LocalWeatherTypography.current
    val dimens = LocalWeatherDimensions.current

    val temperatureUnit = weather.currentUnits.temperatureUnit.first()
    val highTempLabel =
        "${weather.sevenDayForecast.highTempEachDay.first().roundToInt().tempToF()}$temperatureUnit"
    val lowTempLabel =
        "${weather.sevenDayForecast.lowTempEachDay.first().roundToInt().tempToF()}$temperatureUnit"
    val temperatureLabel = "${weather.currentWeather.temperature.roundToInt().tempToF()}${temperatureUnit}"
    val feelsLikeLabel =
        "Feels like ${
            weather.currentWeather.feelsLike.roundToInt().tempToF()
        }${temperatureUnit}"

    val highLow = "High $highTempLabel · Low $lowTempLabel"
    val isDay = if(weather.currentWeather.isDay == 1) true else false
    Column(
        modifier = modifier.fillMaxWidth().padding(dimens.spacing4),
        verticalArrangement = Arrangement.spacedBy(dimens.spacing1),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = dimens.spacing1),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(locationInformation.cityName, style = typography.appTitle, color = colors.white)
                Row(
                    modifier = Modifier.padding(top = dimens.spacing12)
                ) {
                    Image(
                        painter = painterResource(weather.currentWeather.weatherCode.weatherCodeIcon(isDay)),
                        contentDescription = "Weather",
                        modifier = Modifier.height(20.dp).width(20.dp)
                    )
                    Text(
                        style = typography.conditionLabel,
                        text = weather.currentWeather.weatherCode.weatherCodeString(),
                        color = colors.white,
                    )
                }
                Text(text = temperatureLabel, style = typography.temperatureDisplay, color = colors.white)
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = dimens.spacing8),
                    horizontalAlignment = Alignment.CenterHorizontally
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
