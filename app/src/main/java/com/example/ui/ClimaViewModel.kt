package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.location.LocationTracker
import com.example.data.network.NetworkModule
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.WeatherRepository
import com.example.model.CitySearchResult
import com.example.model.LocationAccessStatus
import com.example.model.LocationDiagnostics
import com.example.model.WeatherUiData
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface WeatherContentState {
    data object NeedsLocationPermission : WeatherContentState
    data object Loading : WeatherContentState
    data class Success(val data: WeatherUiData) : WeatherContentState
    data class Error(val message: String) : WeatherContentState
}

data class ClimaUiState(
    val locationDiagnostics: LocationDiagnostics = LocationDiagnostics(),
    val weatherState: WeatherContentState = WeatherContentState.Loading,
    val useFahrenheit: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLocationSheetVisible: Boolean = false,
    val isSearchSheetVisible: Boolean = false,
    val searchQuery: String = "",
    val searchResults: List<CitySearchResult> = emptyList(),
    val isSearching: Boolean = false,
    val searchError: String? = null,
    val hasRequestedPermissionOnce: Boolean = false
)

class ClimaViewModel(application: Application) : AndroidViewModel(application) {

    private val locationTracker = LocationTracker(
        context = application.applicationContext,
        nominatimApi = NetworkModule.nominatimApi
    )
    private val weatherRepository = WeatherRepository(
        forecastApi = NetworkModule.forecastApi,
        geocodingApi = NetworkModule.geocodingApi
    )
    private val preferencesRepository = UserPreferencesRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(ClimaUiState())
    val uiState: StateFlow<ClimaUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            preferencesRepository.useFahrenheitFlow.collect { useF ->
                _uiState.update { it.copy(useFahrenheit = useF) }
            }
        }
        initializeLocationAndWeather()
    }

    private fun initializeLocationAndWeather() {
        viewModelScope.launch {
            val hasPrompted = preferencesRepository.hasPromptedLocationFlow.first()
            val diagnostics = inspectDiagnostics(hasPrompted)
            _uiState.update {
                it.copy(
                    locationDiagnostics = diagnostics,
                    hasRequestedPermissionOnce = hasPrompted
                )
            }

            if (diagnostics.hasAnyPermission && diagnostics.isLocationServiceEnabled) {
                loadWeatherFromCurrentGpsLocation(showFullLoader = true)
            } else {
                val savedCity = preferencesRepository.savedManualCityFlow.first()
                if (savedCity != null) {
                    loadWeatherForCoordinates(
                        latitude = savedCity.latitude,
                        longitude = savedCity.longitude,
                        placeName = savedCity.name,
                        regionCountry = savedCity.region,
                        isManualCity = true,
                        showFullLoader = true
                    )
                } else {
                    _uiState.update {
                        it.copy(weatherState = WeatherContentState.NeedsLocationPermission)
                    }
                }
            }
        }
    }

    fun onPermissionResult(grantedFine: Boolean, grantedCoarse: Boolean) {
        viewModelScope.launch {
            preferencesRepository.markLocationPrompted()
            val diagnostics = inspectDiagnostics(hasPrompted = true)
            _uiState.update {
                it.copy(
                    locationDiagnostics = diagnostics,
                    hasRequestedPermissionOnce = true
                )
            }

            if (grantedFine || grantedCoarse) {
                if (diagnostics.isLocationServiceEnabled) {
                    loadWeatherFromCurrentGpsLocation(showFullLoader = true)
                } else if (_uiState.value.weatherState !is WeatherContentState.Success) {
                    _uiState.update {
                        it.copy(weatherState = WeatherContentState.NeedsLocationPermission)
                    }
                }
            } else if (_uiState.value.weatherState !is WeatherContentState.Success) {
                _uiState.update {
                    it.copy(weatherState = WeatherContentState.NeedsLocationPermission)
                }
            }
        }
    }

    fun onAppResumed() {
        viewModelScope.launch {
            val previous = _uiState.value.locationDiagnostics
            val updated = inspectDiagnostics(_uiState.value.hasRequestedPermissionOnce)
            val preserved = updated.copy(
                latitude = if (updated.hasAnyPermission || previous.isUsingManualCity) previous.latitude else null,
                longitude = if (updated.hasAnyPermission || previous.isUsingManualCity) previous.longitude else null,
                accuracyMeters = if (updated.hasAnyPermission) previous.accuracyMeters else null,
                provider = if (updated.hasAnyPermission) previous.provider else null,
                altitudeMeters = if (updated.hasAnyPermission) previous.altitudeMeters else null,
                timestampMillis = if (updated.hasAnyPermission || previous.isUsingManualCity) previous.timestampMillis else null,
                resolvedPlaceName = previous.resolvedPlaceName,
                resolvedRegionCountry = previous.resolvedRegionCountry,
                isUsingManualCity = previous.isUsingManualCity
            )
            _uiState.update { it.copy(locationDiagnostics = preserved) }

            val becameUsable = (!previous.hasAnyPermission || !previous.isLocationServiceEnabled) &&
                updated.hasAnyPermission && updated.isLocationServiceEnabled

            if (becameUsable && !previous.isUsingManualCity) {
                loadWeatherFromCurrentGpsLocation(
                    showFullLoader = _uiState.value.weatherState !is WeatherContentState.Success
                )
            }
        }
    }

    fun refreshWeather() {
        val currentDiag = _uiState.value.locationDiagnostics
        if (currentDiag.isUsingManualCity && currentDiag.latitude != null && currentDiag.longitude != null) {
            loadWeatherForCoordinates(
                latitude = currentDiag.latitude,
                longitude = currentDiag.longitude,
                placeName = currentDiag.resolvedPlaceName ?: "Ciudad seleccionada",
                regionCountry = currentDiag.resolvedRegionCountry.orEmpty(),
                isManualCity = true,
                showFullLoader = false
            )
        } else {
            loadWeatherFromCurrentGpsLocation(showFullLoader = false)
        }
    }

    fun useCurrentGpsLocation() {
        val currentDiag = inspectDiagnostics(_uiState.value.hasRequestedPermissionOnce)
        _uiState.update { it.copy(locationDiagnostics = currentDiag) }
        if (currentDiag.hasAnyPermission && currentDiag.isLocationServiceEnabled) {
            loadWeatherFromCurrentGpsLocation(
                showFullLoader = _uiState.value.weatherState !is WeatherContentState.Success
            )
        }
    }

    private fun loadWeatherFromCurrentGpsLocation(showFullLoader: Boolean) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isRefreshing = !showFullLoader,
                    weatherState = if (showFullLoader) WeatherContentState.Loading else it.weatherState
                )
            }

            val (diag, location) = locationTracker.fetchCurrentLocation()
            _uiState.update { it.copy(locationDiagnostics = diag) }

            if (location == null) {
                val message = when (diag.status) {
                    LocationAccessStatus.DENIED, LocationAccessStatus.NOT_REQUESTED ->
                        "No hay permiso de ubicación activo."
                    LocationAccessStatus.GPS_DISABLED ->
                        "El servicio de ubicación (GPS) del dispositivo está desactivado."
                    else ->
                        "No se pudo obtener una lectura GPS reciente. Verifica que la señal esté activa o selecciona una ciudad."
                }
                _uiState.update {
                    it.copy(
                        isRefreshing = false,
                        weatherState = if (it.weatherState is WeatherContentState.Success) {
                            it.weatherState
                        } else {
                            WeatherContentState.Error(message)
                        }
                    )
                }
                return@launch
            }

            val placeName = diag.resolvedPlaceName ?: "Mi ubicación"
            val regionCountry = diag.resolvedRegionCountry.orEmpty()

            runCatching {
                weatherRepository.fetchWeather(
                    latitude = location.latitude,
                    longitude = location.longitude,
                    locationName = placeName,
                    regionCountry = regionCountry
                )
            }.onSuccess { weather ->
                _uiState.update {
                    it.copy(
                        isRefreshing = false,
                        weatherState = WeatherContentState.Success(weather)
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isRefreshing = false,
                        weatherState = WeatherContentState.Error(
                            err.localizedMessage ?: "Error al consultar el servicio meteorológico."
                        )
                    )
                }
            }
        }
    }

    fun selectManualCity(city: CitySearchResult) {
        val regionCountry = listOfNotNull(
            city.admin1?.takeIf { it.isNotBlank() && it != city.name },
            city.country?.takeIf { it.isNotBlank() }
        ).joinToString(", ")

        viewModelScope.launch {
            preferencesRepository.saveManualCity(
                name = city.name,
                region = regionCountry,
                latitude = city.latitude,
                longitude = city.longitude
            )
            _uiState.update {
                it.copy(
                    isSearchSheetVisible = false,
                    searchQuery = "",
                    searchResults = emptyList()
                )
            }
            loadWeatherForCoordinates(
                latitude = city.latitude,
                longitude = city.longitude,
                placeName = city.name,
                regionCountry = regionCountry,
                isManualCity = true,
                showFullLoader = true
            )
        }
    }

    private fun loadWeatherForCoordinates(
        latitude: Double,
        longitude: Double,
        placeName: String,
        regionCountry: String,
        isManualCity: Boolean,
        showFullLoader: Boolean
    ) {
        viewModelScope.launch {
            val baseDiag = inspectDiagnostics(_uiState.value.hasRequestedPermissionOnce).copy(
                latitude = latitude,
                longitude = longitude,
                resolvedPlaceName = placeName,
                resolvedRegionCountry = regionCountry,
                isUsingManualCity = isManualCity,
                provider = if (isManualCity) "Búsqueda manual" else null,
                timestampMillis = System.currentTimeMillis()
            )
            _uiState.update {
                it.copy(
                    locationDiagnostics = baseDiag,
                    isRefreshing = !showFullLoader,
                    weatherState = if (showFullLoader) WeatherContentState.Loading else it.weatherState
                )
            }

            runCatching {
                weatherRepository.fetchWeather(
                    latitude = latitude,
                    longitude = longitude,
                    locationName = placeName,
                    regionCountry = regionCountry
                )
            }.onSuccess { weather ->
                _uiState.update {
                    it.copy(
                        isRefreshing = false,
                        weatherState = WeatherContentState.Success(weather)
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isRefreshing = false,
                        weatherState = WeatherContentState.Error(
                            err.localizedMessage ?: "No fue posible obtener el pronóstico."
                        )
                    )
                }
            }
        }
    }

    fun toggleTemperatureUnit() {
        val next = !_uiState.value.useFahrenheit
        viewModelScope.launch {
            preferencesRepository.setUseFahrenheit(next)
        }
    }

    fun setLocationSheetVisible(visible: Boolean) {
        if (visible) {
            val updated = inspectDiagnostics(_uiState.value.hasRequestedPermissionOnce)
            _uiState.update { state ->
                state.copy(
                    isLocationSheetVisible = true,
                    locationDiagnostics = state.locationDiagnostics.copy(
                        status = updated.status,
                        hasFinePermission = updated.hasFinePermission,
                        hasCoarsePermission = updated.hasCoarsePermission,
                        isLocationServiceEnabled = updated.isLocationServiceEnabled
                    )
                )
            }
        } else {
            _uiState.update { it.copy(isLocationSheetVisible = false) }
        }
    }

    fun setSearchSheetVisible(visible: Boolean) {
        _uiState.update {
            it.copy(
                isSearchSheetVisible = visible,
                searchError = null
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query, searchError = null) }
        searchJob?.cancel()
        if (query.trim().length < 2) {
            _uiState.update { it.copy(searchResults = emptyList(), isSearching = false) }
            return
        }
        searchJob = viewModelScope.launch {
            delay(300L)
            _uiState.update { it.copy(isSearching = true) }
            runCatching {
                weatherRepository.searchCities(query)
            }.onSuccess { results ->
                _uiState.update {
                    it.copy(
                        isSearching = false,
                        searchResults = results,
                        searchError = null
                    )
                }
            }.onFailure {
                _uiState.update {
                    it.copy(
                        isSearching = false,
                        searchError = "Error al buscar ciudades. Revisa tu conexión."
                    )
                }
            }
        }
    }

    private fun inspectDiagnostics(hasPrompted: Boolean): LocationDiagnostics {
        val base = locationTracker.inspectCurrentAccess()
        val effectiveStatus = if (!base.hasAnyPermission && !hasPrompted) {
            LocationAccessStatus.NOT_REQUESTED
        } else {
            base.status
        }
        return base.copy(status = effectiveStatus)
    }
}
