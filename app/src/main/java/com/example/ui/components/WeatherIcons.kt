package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.FilterDrama
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.network.WeatherCodeMapper
import com.example.model.WeatherVisualType
import com.example.ui.theme.NightMoonSilver
import com.example.ui.theme.SkyAzureLight
import com.example.ui.theme.SunAmberAccent

data class WeatherIconSpec(
    val icon: ImageVector,
    val tint: Color
)

fun weatherIconSpecFor(weatherCode: Int, isDay: Boolean): WeatherIconSpec {
    return when (WeatherCodeMapper.getVisualType(weatherCode, isDay)) {
        WeatherVisualType.CLEAR_DAY -> WeatherIconSpec(Icons.Rounded.WbSunny, SunAmberAccent)
        WeatherVisualType.CLEAR_NIGHT -> WeatherIconSpec(Icons.Rounded.NightsStay, NightMoonSilver)
        WeatherVisualType.PARTLY_CLOUDY_DAY -> WeatherIconSpec(Icons.Rounded.FilterDrama, Color(0xFFFFD166))
        WeatherVisualType.PARTLY_CLOUDY_NIGHT -> WeatherIconSpec(Icons.Rounded.FilterDrama, NightMoonSilver)
        WeatherVisualType.CLOUDY -> WeatherIconSpec(Icons.Rounded.Cloud, Color(0xFFE2E8F0))
        WeatherVisualType.FOG -> WeatherIconSpec(Icons.Rounded.Grain, Color(0xFFCBD5E1))
        WeatherVisualType.RAIN -> WeatherIconSpec(Icons.Rounded.WaterDrop, SkyAzureLight)
        WeatherVisualType.STORM -> WeatherIconSpec(Icons.Rounded.Thunderstorm, Color(0xFFFBBF24))
        WeatherVisualType.SNOW -> WeatherIconSpec(Icons.Rounded.AcUnit, Color(0xFFE0F2FE))
    }
}
