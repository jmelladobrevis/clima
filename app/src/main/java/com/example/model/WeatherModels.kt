package com.example.model

enum class WeatherVisualType {
    CLEAR_DAY,
    CLEAR_NIGHT,
    PARTLY_CLOUDY_DAY,
    PARTLY_CLOUDY_NIGHT,
    CLOUDY,
    FOG,
    RAIN,
    STORM,
    SNOW
}

data class HourlyForecast(
    val timeLabel: String,
    val temperatureCelsius: Double,
    val weatherCode: Int,
    val isDay: Boolean,
    val precipitationProbability: Int
)

data class DailyForecast(
    val dayLabel: String,
    val dateLabel: String,
    val weatherCode: Int,
    val tempMinCelsius: Double,
    val tempMaxCelsius: Double,
    val precipitationProbabilityMax: Int,
    val uvIndexMax: Double
)

data class WeatherUiData(
    val locationName: String,
    val regionCountry: String,
    val isDay: Boolean,
    val weatherCode: Int,
    val conditionLabel: String,
    val visualType: WeatherVisualType,
    val temperatureCelsius: Double,
    val feelsLikeCelsius: Double,
    val tempMaxCelsius: Double,
    val tempMinCelsius: Double,
    val humidityPercent: Int,
    val windSpeedKmh: Double,
    val windDirectionDeg: Int,
    val pressureHpa: Double,
    val uvIndex: Double,
    val precipitationMm: Double,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>,
    val fetchedAtMillis: Long
)

data class CitySearchResult(
    val id: Long,
    val name: String,
    val admin1: String?,
    val country: String?,
    val latitude: Double,
    val longitude: Double
)
