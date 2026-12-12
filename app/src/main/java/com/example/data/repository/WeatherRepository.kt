package com.example.data.repository

import com.example.data.network.OpenMeteoForecastApi
import com.example.data.network.OpenMeteoGeocodingApi
import com.example.data.network.WeatherCodeMapper
import com.example.model.CitySearchResult
import com.example.model.DailyForecast
import com.example.model.HourlyForecast
import com.example.model.WeatherUiData
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

class WeatherRepository(
    private val forecastApi: OpenMeteoForecastApi,
    private val geocodingApi: OpenMeteoGeocodingApi
) {
    suspend fun fetchWeather(
        latitude: Double,
        longitude: Double,
        locationName: String,
        regionCountry: String
    ): WeatherUiData {
        val response = forecastApi.getForecast(
            latitude = latitude,
            longitude = longitude
        )

        val current = response.current ?: error("Respuesta meteorológica incompleta")
        val isDay = current.isDay == 1

        val hourlyList = buildHourlyForecast(
            times = response.hourly?.time.orEmpty(),
            temps = response.hourly?.temperature2m.orEmpty(),
            codes = response.hourly?.weatherCode.orEmpty(),
            precipProbs = response.hourly?.precipitationProbability.orEmpty(),
            isDays = response.hourly?.isDay.orEmpty(),
            currentIsoTime = current.time
        )

        val dailyList = buildDailyForecast(
            dates = response.daily?.time.orEmpty(),
            codes = response.daily?.weatherCode.orEmpty(),
            maxTemps = response.daily?.temperature2mMax.orEmpty(),
            minTemps = response.daily?.temperature2mMin.orEmpty(),
            uvMax = response.daily?.uvIndexMax.orEmpty(),
            precipMax = response.daily?.precipitationProbabilityMax.orEmpty()
        )

        val todayDaily = dailyList.firstOrNull()

        return WeatherUiData(
            locationName = locationName,
            regionCountry = regionCountry,
            isDay = isDay,
            weatherCode = current.weatherCode,
            conditionLabel = WeatherCodeMapper.getConditionLabel(current.weatherCode, isDay),
            visualType = WeatherCodeMapper.getVisualType(current.weatherCode, isDay),
            temperatureCelsius = current.temperature2m,
            feelsLikeCelsius = current.apparentTemperature,
            tempMaxCelsius = todayDaily?.tempMaxCelsius ?: current.temperature2m,
            tempMinCelsius = todayDaily?.tempMinCelsius ?: current.temperature2m,
            humidityPercent = current.relativeHumidity2m,
            windSpeedKmh = current.windSpeed10m,
            windDirectionDeg = current.windDirection10m,
            pressureHpa = current.surfacePressure,
            uvIndex = todayDaily?.uvIndexMax ?: 0.0,
            precipitationMm = current.precipitation,
            hourly = hourlyList,
            daily = dailyList,
            fetchedAtMillis = System.currentTimeMillis()
        )
    }

    suspend fun searchCities(query: String): List<CitySearchResult> {
        val trimmed = query.trim()
        if (trimmed.length < 2) return emptyList()
        val response = geocodingApi.searchCities(query = trimmed)
        return response.results.orEmpty().map { dto ->
            CitySearchResult(
                id = dto.id,
                name = dto.name,
                admin1 = dto.admin1,
                country = dto.country,
                latitude = dto.latitude,
                longitude = dto.longitude
            )
        }
    }

    private fun buildHourlyForecast(
        times: List<String>,
        temps: List<Double>,
        codes: List<Int>,
        precipProbs: List<Int?>,
        isDays: List<Int>,
        currentIsoTime: String?
    ): List<HourlyForecast> {
        if (times.isEmpty()) return emptyList()
        val currentHourPrefix = currentIsoTime?.take(13) // "yyyy-MM-ddTHH"
        val startIndex = if (currentHourPrefix != null) {
            val idx = times.indexOfFirst { it.startsWith(currentHourPrefix) }
            if (idx >= 0) idx else 0
        } else {
            0
        }

        val endIndex = (startIndex + 24).coerceAtMost(times.size)
        val result = mutableListOf<HourlyForecast>()
        for (i in startIndex until endIndex) {
            val timeStr = times[i]
            val hourLabel = if (i == startIndex) {
                "Ahora"
            } else {
                timeStr.substringAfter("T", timeStr).take(5)
            }
            result.add(
                HourlyForecast(
                    timeLabel = hourLabel,
                    temperatureCelsius = temps.getOrElse(i) { 0.0 },
                    weatherCode = codes.getOrElse(i) { 0 },
                    isDay = isDays.getOrElse(i) { 1 } == 1,
                    precipitationProbability = precipProbs.getOrNull(i) ?: 0
                )
            )
        }
        return result
    }

    private fun buildDailyForecast(
        dates: List<String>,
        codes: List<Int>,
        maxTemps: List<Double>,
        minTemps: List<Double>,
        uvMax: List<Double?>,
        precipMax: List<Int?>
    ): List<DailyForecast> {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayNameFormat = SimpleDateFormat("EEE", Locale("es", "ES"))
        val shortDateFormat = SimpleDateFormat("d MMM", Locale("es", "ES"))

        return dates.mapIndexed { index, dateStr ->
            val parsedDate = runCatching { inputFormat.parse(dateStr) }.getOrNull()
            val dayLabel = when (index) {
                0 -> "Hoy"
                1 -> "Mañana"
                else -> parsedDate?.let {
                    dayNameFormat.format(it).replaceFirstChar { ch -> ch.uppercase() }.trimEnd('.')
                } ?: dateStr
            }
            val dateLabel = parsedDate?.let { shortDateFormat.format(it) } ?: ""

            DailyForecast(
                dayLabel = dayLabel,
                dateLabel = dateLabel,
                weatherCode = codes.getOrElse(index) { 0 },
                tempMinCelsius = minTemps.getOrElse(index) { 0.0 },
                tempMaxCelsius = maxTemps.getOrElse(index) { 0.0 },
                precipitationProbabilityMax = precipMax.getOrNull(index) ?: 0,
                uvIndexMax = uvMax.getOrNull(index) ?: 0.0
            )
        }
    }
}

fun formatTemperature(celsius: Double, useFahrenheit: Boolean): String {
    val value = if (useFahrenheit) (celsius * 9.0 / 5.0) + 32.0 else celsius
    return "${value.roundToInt()}°"
}

fun formatWindDirection(degrees: Int): String {
    val dirs = listOf("N", "NE", "E", "SE", "S", "SO", "O", "NO")
    val index = (((degrees % 360) + 360) % 360 / 45.0).roundToInt() % 8
    return dirs[index]
}
