package com.example.data.network

import com.example.model.WeatherVisualType

object WeatherCodeMapper {
    fun getConditionLabel(code: Int, isDay: Boolean): String {
        return when (code) {
            0 -> if (isDay) "Despejado" else "Noche despejada"
            1 -> "Mayormente despejado"
            2 -> "Parcialmente nublado"
            3 -> "Nublado"
            45, 48 -> "Niebla"
            51 -> "Llovizna ligera"
            53 -> "Llovizna moderada"
            55 -> "Llovizna intensa"
            56, 57 -> "Llovizna helada"
            61 -> "Lluvia ligera"
            63 -> "Lluvia moderada"
            65 -> "Lluvia intensa"
            66, 67 -> "Lluvia helada"
            71 -> "Nieve ligera"
            73 -> "Nieve moderada"
            75 -> "Nevada intensa"
            77 -> "Granizo fino"
            80 -> "Chubascos ligeros"
            81 -> "Chubascos moderados"
            82 -> "Chubascos fuertes"
            85, 86 -> "Chubascos de nieve"
            95 -> "Tormenta eléctrica"
            96, 99 -> "Tormenta con granizo"
            else -> "Condición variable"
        }
    }

    fun getVisualType(code: Int, isDay: Boolean): WeatherVisualType {
        return when (code) {
            0 -> if (isDay) WeatherVisualType.CLEAR_DAY else WeatherVisualType.CLEAR_NIGHT
            1, 2 -> if (isDay) WeatherVisualType.PARTLY_CLOUDY_DAY else WeatherVisualType.PARTLY_CLOUDY_NIGHT
            3 -> WeatherVisualType.CLOUDY
            45, 48 -> WeatherVisualType.FOG
            51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> WeatherVisualType.RAIN
            71, 73, 75, 77, 85, 86 -> WeatherVisualType.SNOW
            95, 96, 99 -> WeatherVisualType.STORM
            else -> if (isDay) WeatherVisualType.PARTLY_CLOUDY_DAY else WeatherVisualType.PARTLY_CLOUDY_NIGHT
        }
    }
}
