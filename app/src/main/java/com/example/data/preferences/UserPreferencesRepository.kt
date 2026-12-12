package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.climaDataStore: DataStore<Preferences> by preferencesDataStore(name = "clima_prefs")

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val USE_FAHRENHEIT = booleanPreferencesKey("use_fahrenheit")
        val HAS_PROMPTED_LOCATION = booleanPreferencesKey("has_prompted_location")
        val LAST_CITY_NAME = stringPreferencesKey("last_city_name")
        val LAST_CITY_REGION = stringPreferencesKey("last_city_region")
        val LAST_CITY_LAT = stringPreferencesKey("last_city_lat")
        val LAST_CITY_LON = stringPreferencesKey("last_city_lon")
    }

    val useFahrenheitFlow: Flow<Boolean> = context.climaDataStore.data.map { prefs ->
        prefs[Keys.USE_FAHRENHEIT] ?: false
    }

    val hasPromptedLocationFlow: Flow<Boolean> = context.climaDataStore.data.map { prefs ->
        prefs[Keys.HAS_PROMPTED_LOCATION] ?: false
    }

    val savedManualCityFlow: Flow<SavedCity?> = context.climaDataStore.data.map { prefs ->
        val name = prefs[Keys.LAST_CITY_NAME]
        val region = prefs[Keys.LAST_CITY_REGION]
        val lat = prefs[Keys.LAST_CITY_LAT]?.toDoubleOrNull()
        val lon = prefs[Keys.LAST_CITY_LON]?.toDoubleOrNull()
        if (name != null && lat != null && lon != null) {
            SavedCity(name = name, region = region.orEmpty(), latitude = lat, longitude = lon)
        } else {
            null
        }
    }

    suspend fun setUseFahrenheit(useFahrenheit: Boolean) {
        context.climaDataStore.edit { prefs ->
            prefs[Keys.USE_FAHRENHEIT] = useFahrenheit
        }
    }

    suspend fun markLocationPrompted() {
        context.climaDataStore.edit { prefs ->
            prefs[Keys.HAS_PROMPTED_LOCATION] = true
        }
    }

    suspend fun saveManualCity(name: String, region: String, latitude: Double, longitude: Double) {
        context.climaDataStore.edit { prefs ->
            prefs[Keys.LAST_CITY_NAME] = name
            prefs[Keys.LAST_CITY_REGION] = region
            prefs[Keys.LAST_CITY_LAT] = latitude.toString()
            prefs[Keys.LAST_CITY_LON] = longitude.toString()
        }
    }
}

data class SavedCity(
    val name: String,
    val region: String,
    val latitude: Double,
    val longitude: Double
)
