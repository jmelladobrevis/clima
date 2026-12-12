package com.example.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.GpsOff
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Umbrella
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.repository.formatTemperature
import com.example.data.repository.formatWindDirection
import com.example.model.DailyForecast
import com.example.model.HourlyForecast
import com.example.model.LocationAccessStatus
import com.example.model.LocationDiagnostics
import com.example.model.WeatherUiData
import com.example.ui.ClimaUiState
import com.example.ui.WeatherContentState
import java.util.Locale
import com.example.ui.components.CitySearchBottomSheet
import com.example.ui.components.LocationAccessBannerCard
import com.example.ui.components.LocationAccessBottomSheet
import com.example.ui.components.LocationAccessPill
import com.example.ui.components.weatherIconSpecFor
import com.example.ui.theme.SkyAzureLight
import com.example.ui.theme.SkyCobaltPrimary
import com.example.ui.theme.StatusWarningAmber
import kotlin.math.roundToInt

@Composable
fun ClimaScreen(
    uiState: ClimaUiState,
    onRequestLocationPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onOpenGpsSettings: () -> Unit,
    onRefresh: () -> Unit,
    onUseGpsLocation: () -> Unit,
    onToggleUnit: () -> Unit,
    onOpenLocationSheet: () -> Unit,
    onDismissLocationSheet: () -> Unit,
    onOpenSearchSheet: () -> Unit,
    onDismissSearchSheet: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCitySelected: (com.example.model.CitySearchResult) -> Unit
) {
    val isDay = (uiState.weatherState as? WeatherContentState.Success)?.data?.isDay ?: true

    Box(modifier = Modifier.fillMaxSize()) {
        // Atmospheric illustrated background with smooth day/night transition
        Crossfade(targetState = isDay, label = "sky_backdrop") { dayMode ->
            Image(
                painter = painterResource(
                    id = if (dayMode) R.drawable.img_weather_day_sky else R.drawable.img_weather_night_sky
                ),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        // Scrim gradient ensuring legible typography across all weather conditions
        val scrimColors = if (isDay) {
            listOf(
                Color(0xFF0A2E52).copy(alpha = 0.58f),
                Color(0xFF0B2340).copy(alpha = 0.44f),
                Color(0xFF08162B).copy(alpha = 0.78f)
            )
        } else {
            listOf(
                Color(0xFF050B18).copy(alpha = 0.68f),
                Color(0xFF0A1428).copy(alpha = 0.58f),
                Color(0xFF060C1A).copy(alpha = 0.85f)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(scrimColors))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                ClimaTopBar(
                    diagnostics = uiState.locationDiagnostics,
                    useFahrenheit = uiState.useFahrenheit,
                    isRefreshing = uiState.isRefreshing,
                    onOpenLocationSheet = onOpenLocationSheet,
                    onToggleUnit = onToggleUnit,
                    onOpenSearchSheet = onOpenSearchSheet,
                    onRefresh = onRefresh
                )

                if (uiState.isRefreshing) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp),
                        color = SkyAzureLight,
                        trackColor = Color.White.copy(alpha = 0.15f)
                    )
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    when (val content = uiState.weatherState) {
                        is WeatherContentState.NeedsLocationPermission -> {
                            LocationPermissionOnboardingView(
                                diagnostics = uiState.locationDiagnostics,
                                onRequestPermission = onRequestLocationPermission,
                                onOpenAppSettings = onOpenAppSettings,
                                onOpenGpsSettings = onOpenGpsSettings,
                                onOpenSearchSheet = onOpenSearchSheet,
                                onOpenLocationDetails = onOpenLocationSheet,
                                onUseGpsLocation = onUseGpsLocation
                            )
                        }
                        is WeatherContentState.Loading -> {
                            LoadingWeatherView(
                                diagnostics = uiState.locationDiagnostics,
                                onOpenLocationDetails = onOpenLocationSheet,
                                onRequestPermission = onRequestLocationPermission,
                                onOpenGpsSettings = onOpenGpsSettings,
                                onUseGpsLocation = onUseGpsLocation
                            )
                        }
                        is WeatherContentState.Error -> {
                            ErrorWeatherView(
                                message = content.message,
                                diagnostics = uiState.locationDiagnostics,
                                onRetry = onRefresh,
                                onRequestPermission = onRequestLocationPermission,
                                onOpenGpsSettings = onOpenGpsSettings,
                                onOpenSearchSheet = onOpenSearchSheet,
                                onOpenLocationDetails = onOpenLocationSheet,
                                onUseGpsLocation = onUseGpsLocation
                            )
                        }
                        is WeatherContentState.Success -> {
                            WeatherDashboardContent(
                                weather = content.data,
                                diagnostics = uiState.locationDiagnostics,
                                useFahrenheit = uiState.useFahrenheit,
                                onOpenLocationDetails = onOpenLocationSheet,
                                onRequestPermission = onRequestLocationPermission,
                                onOpenGpsSettings = onOpenGpsSettings,
                                onUseGpsLocation = onUseGpsLocation
                            )
                        }
                    }
                }
            }
        }
    }

    if (uiState.isLocationSheetVisible) {
        LocationAccessBottomSheet(
            diagnostics = uiState.locationDiagnostics,
            onDismiss = onDismissLocationSheet,
            onRequestPermission = onRequestLocationPermission,
            onOpenAppSettings = onOpenAppSettings,
            onOpenGpsSettings = onOpenGpsSettings,
            onUseGpsLocation = onUseGpsLocation
        )
    }

    if (uiState.isSearchSheetVisible) {
        CitySearchBottomSheet(
            query = uiState.searchQuery,
            results = uiState.searchResults,
            isSearching = uiState.isSearching,
            searchError = uiState.searchError,
            canUseGpsLocation = uiState.locationDiagnostics.hasAnyPermission &&
                uiState.locationDiagnostics.isLocationServiceEnabled,
            onQueryChange = onSearchQueryChange,
            onCitySelected = onCitySelected,
            onUseGpsLocation = onUseGpsLocation,
            onDismiss = onDismissSearchSheet
        )
    }
}

@Composable
private fun ClimaTopBar(
    diagnostics: LocationDiagnostics,
    useFahrenheit: Boolean,
    isRefreshing: Boolean,
    onOpenLocationSheet: () -> Unit,
    onToggleUnit: () -> Unit,
    onOpenSearchSheet: () -> Unit,
    onRefresh: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        LocationAccessPill(
            diagnostics = diagnostics,
            onClick = onOpenLocationSheet,
            modifier = Modifier.weight(1f, fill = false)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                onClick = onToggleUnit,
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.28f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("unit_toggle_button")
            ) {
                Text(
                    text = if (useFahrenheit) "°F" else "°C",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            IconButton(
                onClick = onOpenSearchSheet,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("search_city_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = stringResource(R.string.action_search_city),
                    tint = Color.White
                )
            }

            IconButton(
                onClick = onRefresh,
                enabled = !isRefreshing,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("refresh_weather_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = stringResource(R.string.action_refresh),
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
private fun LocationPermissionOnboardingView(
    diagnostics: LocationDiagnostics,
    onRequestPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onOpenGpsSettings: () -> Unit,
    onOpenSearchSheet: () -> Unit,
    onOpenLocationDetails: () -> Unit,
    onUseGpsLocation: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (diagnostics.status == LocationAccessStatus.GPS_DISABLED) {
                    Icons.Rounded.GpsOff
                } else {
                    Icons.Rounded.LocationOn
                },
                contentDescription = stringResource(R.string.location_access_title),
                tint = Color.White,
                modifier = Modifier.size(44.dp)
            )
        }

        Text(
            text = stringResource(R.string.location_prompt_title),
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            textAlign = TextAlign.Center
        )

        Text(
            text = when (diagnostics.status) {
                LocationAccessStatus.DENIED -> stringResource(R.string.location_denied_rationale)
                LocationAccessStatus.GPS_DISABLED -> stringResource(R.string.location_gps_disabled_hint)
                else -> stringResource(R.string.location_prompt_body)
            },
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.85f),
            textAlign = TextAlign.Center
        )

        LocationAccessBannerCard(
            diagnostics = diagnostics,
            onOpenDetails = onOpenLocationDetails,
            onRequestPermission = onRequestPermission,
            onOpenGpsSettings = onOpenGpsSettings,
            onUseGpsLocation = onUseGpsLocation
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (diagnostics.status) {
                LocationAccessStatus.GPS_DISABLED -> {
                    Button(
                        onClick = onOpenGpsSettings,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("onboarding_enable_gps_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StatusWarningAmber,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = stringResource(R.string.action_enable_gps))
                    }
                }
                else -> {
                    Button(
                        onClick = onRequestPermission,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("grant_location_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SkyAzureLight,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = stringResource(R.string.action_grant_location))
                    }
                }
            }

            if (diagnostics.status == LocationAccessStatus.DENIED) {
                OutlinedButton(
                    onClick = onOpenAppSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("onboarding_open_settings_button"),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = stringResource(R.string.action_open_settings))
                }
            }

            OutlinedButton(
                onClick = onOpenSearchSheet,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("onboarding_search_button"),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = stringResource(R.string.action_search_city))
            }
        }
    }
}

@Composable
private fun LoadingWeatherView(
    diagnostics: LocationDiagnostics,
    onOpenLocationDetails: () -> Unit,
    onRequestPermission: () -> Unit,
    onOpenGpsSettings: () -> Unit,
    onUseGpsLocation: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = Color.White)
        Text(
            text = stringResource(R.string.weather_loading),
            style = MaterialTheme.typography.titleMedium,
            color = Color.White
        )
        LocationAccessBannerCard(
            diagnostics = diagnostics,
            onOpenDetails = onOpenLocationDetails,
            onRequestPermission = onRequestPermission,
            onOpenGpsSettings = onOpenGpsSettings,
            onUseGpsLocation = onUseGpsLocation
        )
    }
}

@Composable
private fun ErrorWeatherView(
    message: String,
    diagnostics: LocationDiagnostics,
    onRetry: () -> Unit,
    onRequestPermission: () -> Unit,
    onOpenGpsSettings: () -> Unit,
    onOpenSearchSheet: () -> Unit,
    onOpenLocationDetails: () -> Unit,
    onUseGpsLocation: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF0B162C).copy(alpha = 0.65f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.weather_error_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onRetry,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("error_retry_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(text = stringResource(R.string.action_retry))
                    }
                    OutlinedButton(
                        onClick = onOpenSearchSheet,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("error_search_button"),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(text = stringResource(R.string.action_search_city))
                    }
                }
            }
        }

        LocationAccessBannerCard(
            diagnostics = diagnostics,
            onOpenDetails = onOpenLocationDetails,
            onRequestPermission = onRequestPermission,
            onOpenGpsSettings = onOpenGpsSettings,
            onUseGpsLocation = onUseGpsLocation
        )
    }
}

@Composable
private fun WeatherDashboardContent(
    weather: WeatherUiData,
    diagnostics: LocationDiagnostics,
    useFahrenheit: Boolean,
    onOpenLocationDetails: () -> Unit,
    onRequestPermission: () -> Unit,
    onOpenGpsSettings: () -> Unit,
    onUseGpsLocation: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Temperature & City Header
        WeatherHeroSection(
            weather = weather,
            useFahrenheit = useFahrenheit
        )

        // Live Location Access Card right on main view
        LocationAccessBannerCard(
            diagnostics = diagnostics,
            onOpenDetails = onOpenLocationDetails,
            onRequestPermission = onRequestPermission,
            onOpenGpsSettings = onOpenGpsSettings,
            onUseGpsLocation = onUseGpsLocation
        )

        // Hourly Forecast Strip
        if (weather.hourly.isNotEmpty()) {
            HourlyForecastCard(
                hourly = weather.hourly,
                useFahrenheit = useFahrenheit
            )
        }

        // Atmospheric Metrics Grid (Responsive 2 or 3 columns)
        WeatherMetricsGrid(
            weather = weather,
            useFahrenheit = useFahrenheit
        )

        // 7-Day Forecast Card
        if (weather.daily.isNotEmpty()) {
            DailyForecastCard(
                daily = weather.daily,
                useFahrenheit = useFahrenheit
            )
        }
    }
}

@Composable
private fun WeatherHeroSection(
    weather: WeatherUiData,
    useFahrenheit: Boolean
) {
    val iconSpec = weatherIconSpecFor(weather.weatherCode, weather.isDay)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = weather.locationName,
            style = MaterialTheme.typography.displayMedium,
            color = Color.White,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        if (weather.regionCountry.isNotBlank()) {
            Text(
                text = weather.regionCountry,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.78f),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = iconSpec.icon,
                contentDescription = weather.conditionLabel,
                tint = iconSpec.tint,
                modifier = Modifier.size(52.dp)
            )
            Text(
                text = formatTemperature(weather.temperatureCelsius, useFahrenheit),
                style = MaterialTheme.typography.displayLarge,
                color = Color.White
            )
        }

        Text(
            text = weather.conditionLabel,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White.copy(alpha = 0.94f)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Máx ${formatTemperature(weather.tempMaxCelsius, useFahrenheit)}  ·  " +
                "Mín ${formatTemperature(weather.tempMinCelsius, useFahrenheit)}  ·  " +
                "Sensación ${formatTemperature(weather.feelsLikeCelsius, useFahrenheit)}",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.80f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun HourlyForecastCard(
    hourly: List<HourlyForecast>,
    useFahrenheit: Boolean
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF0B162C).copy(alpha = 0.50f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.weather_hourly_title),
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(hourly) { item ->
                    val iconSpec = weatherIconSpecFor(item.weatherCode, item.isDay)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (item.timeLabel == "Ahora") {
                            SkyCobaltPrimary.copy(alpha = 0.72f)
                        } else {
                            Color.White.copy(alpha = 0.08f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (item.timeLabel == "Ahora") {
                                SkyAzureLight.copy(alpha = 0.65f)
                            } else {
                                Color.White.copy(alpha = 0.10f)
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .width(68.dp)
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = item.timeLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                            Icon(
                                imageVector = iconSpec.icon,
                                contentDescription = null,
                                tint = iconSpec.tint,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = formatTemperature(item.temperatureCelsius, useFahrenheit),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                text = if (item.precipitationProbability > 0) {
                                    "${item.precipitationProbability}%"
                                } else {
                                    " "
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = SkyAzureLight
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class MetricItem(
    val title: String,
    val value: String,
    val subtitle: String,
    val icon: ImageVector
)

@Composable
private fun WeatherMetricsGrid(
    weather: WeatherUiData,
    useFahrenheit: Boolean
) {
    val metrics = listOf(
        MetricItem(
            title = stringResource(R.string.weather_feels_like),
            value = formatTemperature(weather.feelsLikeCelsius, useFahrenheit),
            subtitle = "Temperatura aparente",
            icon = Icons.Rounded.Thermostat
        ),
        MetricItem(
            title = stringResource(R.string.weather_humidity),
            value = "${weather.humidityPercent}%",
            subtitle = if (weather.humidityPercent > 70) "Ambiente húmedo" else "Humedad relativa",
            icon = Icons.Rounded.WaterDrop
        ),
        MetricItem(
            title = stringResource(R.string.weather_wind),
            value = "${weather.windSpeedKmh.roundToInt()} km/h",
            subtitle = "Dirección ${formatWindDirection(weather.windDirectionDeg)}",
            icon = Icons.Rounded.Air
        ),
        MetricItem(
            title = stringResource(R.string.weather_uv_index),
            value = String.format(Locale.US, "%.1f", weather.uvIndex),
            subtitle = when {
                weather.uvIndex >= 8 -> "Muy alto"
                weather.uvIndex >= 6 -> "Alto"
                weather.uvIndex >= 3 -> "Moderado"
                else -> "Bajo"
            },
            icon = Icons.Rounded.WbSunny
        ),
        MetricItem(
            title = stringResource(R.string.weather_pressure),
            value = "${weather.pressureHpa.roundToInt()} hPa",
            subtitle = "Presión atmosférica",
            icon = Icons.Rounded.Compress
        ),
        MetricItem(
            title = stringResource(R.string.weather_precipitation),
            value = String.format(Locale.US, "%.1f mm", weather.precipitationMm),
            subtitle = "Precipitación actual",
            icon = Icons.Rounded.Umbrella
        )
    )

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val columns = if (maxWidth >= 520.dp) 3 else 2
        val rows = metrics.chunked(columns)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { item ->
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color(0xFF0B162C).copy(alpha = 0.50f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.title,
                                        tint = Color.White.copy(alpha = 0.75f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.75f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = item.value,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = item.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.68f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    repeat(columns - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyForecastCard(
    daily: List<DailyForecast>,
    useFahrenheit: Boolean
) {
    val weekMin = daily.minOfOrNull { it.tempMinCelsius } ?: 0.0
    val weekMax = daily.maxOfOrNull { it.tempMaxCelsius } ?: 30.0
    val totalSpan = (weekMax - weekMin).coerceAtLeast(1.0)

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF0B162C).copy(alpha = 0.50f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.weather_daily_title),
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )

            daily.forEachIndexed { index, day ->
                val iconSpec = weatherIconSpecFor(day.weatherCode, isDay = true)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.width(84.dp)) {
                        Text(
                            text = day.dayLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = if (index == 0) FontWeight.Bold else FontWeight.SemiBold
                        )
                        if (day.dateLabel.isNotBlank()) {
                            Text(
                                text = day.dateLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.65f)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.width(64.dp)
                    ) {
                        Icon(
                            imageVector = iconSpec.icon,
                            contentDescription = null,
                            tint = iconSpec.tint,
                            modifier = Modifier.size(22.dp)
                        )
                        if (day.precipitationProbabilityMax > 0) {
                            Text(
                                text = "${day.precipitationProbabilityMax}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = SkyAzureLight
                            )
                        }
                    }

                    Text(
                        text = formatTemperature(day.tempMinCelsius, useFahrenheit),
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.width(38.dp),
                        textAlign = TextAlign.End
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    val startFraction = ((day.tempMinCelsius - weekMin) / totalSpan).toFloat().coerceIn(0f, 1f)
                    val endFraction = ((day.tempMaxCelsius - weekMin) / totalSpan).toFloat().coerceIn(startFraction, 1f)
                    BoxWithConstraints(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.14f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    start = maxWidth * startFraction,
                                    end = maxWidth * (1f - endFraction)
                                )
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(SkyAzureLight, StatusWarningAmber)
                                    )
                                )
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = formatTemperature(day.tempMaxCelsius, useFahrenheit),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier.width(38.dp),
                        textAlign = TextAlign.End
                    )
                }

                if (index < daily.lastIndex) {
                    HorizontalDivider(color = Color.White.copy(alpha = 0.10f))
                }
            }
        }
    }
}
