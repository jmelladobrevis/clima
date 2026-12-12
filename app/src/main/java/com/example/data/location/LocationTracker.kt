package com.example.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.data.network.NominatimReverseApi
import com.example.model.LocationAccessStatus
import com.example.model.LocationDiagnostics
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

data class ResolvedPlace(
    val placeName: String,
    val regionCountry: String
)

class LocationTracker(
    private val context: Context,
    private val nominatimApi: NominatimReverseApi
) {
    private val fusedClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    fun inspectCurrentAccess(): LocationDiagnostics {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val serviceEnabled = isLocationServiceEnabled()

        val status = when {
            !hasFine && !hasCoarse -> LocationAccessStatus.DENIED
            !serviceEnabled -> LocationAccessStatus.GPS_DISABLED
            hasFine -> LocationAccessStatus.GRANTED_PRECISE
            else -> LocationAccessStatus.GRANTED_APPROXIMATE
        }

        return LocationDiagnostics(
            status = status,
            hasFinePermission = hasFine,
            hasCoarsePermission = hasCoarse,
            isLocationServiceEnabled = serviceEnabled
        )
    }

    fun isLocationServiceEnabled(): Boolean {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            locationManager.isLocationEnabled
        } else {
            @Suppress("DEPRECATION")
            locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(): Pair<LocationDiagnostics, Location?> {
        val baseDiagnostics = inspectCurrentAccess()
        if (!baseDiagnostics.hasAnyPermission || !baseDiagnostics.isLocationServiceEnabled) {
            return baseDiagnostics to null
        }

        val priority = if (baseDiagnostics.hasFinePermission) {
            Priority.PRIORITY_HIGH_ACCURACY
        } else {
            Priority.PRIORITY_BALANCED_POWER_ACCURACY
        }

        val current = withTimeoutOrNull(7000L) {
            suspendCancellableCoroutine<Location?> { continuation ->
                val cancellationToken = CancellationTokenSource()
                continuation.invokeOnCancellation { cancellationToken.cancel() }

                fusedClient.getCurrentLocation(priority, cancellationToken.token)
                    .addOnSuccessListener { loc ->
                        if (continuation.isActive) continuation.resume(loc)
                    }
                    .addOnFailureListener {
                        if (continuation.isActive) continuation.resume(null)
                    }
            }
        }

        val location = current ?: getFusedLastLocation() ?: getFrameworkLastKnownLocation()

        if (location == null) {
            return baseDiagnostics to null
        }

        val resolved = reverseGeocode(location.latitude, location.longitude)

        val updated = baseDiagnostics.copy(
            latitude = location.latitude,
            longitude = location.longitude,
            accuracyMeters = if (location.hasAccuracy()) location.accuracy else null,
            provider = formatProviderName(location.provider, baseDiagnostics.hasFinePermission),
            altitudeMeters = if (location.hasAltitude()) location.altitude else null,
            timestampMillis = location.time.takeIf { it > 0L } ?: System.currentTimeMillis(),
            resolvedPlaceName = resolved.placeName,
            resolvedRegionCountry = resolved.regionCountry,
            isUsingManualCity = false
        )

        return updated to location
    }

    @SuppressLint("MissingPermission")
    private suspend fun getFusedLastLocation(): Location? {
        return withTimeoutOrNull(2500L) {
            suspendCancellableCoroutine { continuation ->
                fusedClient.lastLocation
                    .addOnSuccessListener { loc ->
                        if (continuation.isActive) continuation.resume(loc)
                    }
                    .addOnFailureListener {
                        if (continuation.isActive) continuation.resume(null)
                    }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun getFrameworkLastKnownLocation(): Location? {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return null
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        var best: Location? = null
        for (provider in providers) {
            val candidate = runCatching { lm.getLastKnownLocation(provider) }.getOrNull() ?: continue
            if (best == null || candidate.time > best.time) {
                best = candidate
            }
        }
        return best
    }

    suspend fun reverseGeocode(latitude: Double, longitude: Double): ResolvedPlace {
        val androidAddress = tryAndroidGeocoder(latitude, longitude)
        if (androidAddress != null) {
            val place = androidAddress.locality
                ?: androidAddress.subAdminArea
                ?: androidAddress.adminArea
            val region = listOfNotNull(
                androidAddress.adminArea?.takeIf { it != place },
                androidAddress.countryName
            ).joinToString(", ")

            if (!place.isNullOrBlank()) {
                return ResolvedPlace(
                    placeName = place,
                    regionCountry = region.ifBlank { formatCoordinatesFallback(latitude, longitude) }
                )
            }
        }

        // HTTP fallback via Nominatim so emulators without Geocoder backend still show real city names
        val nominatimPlace = runCatching {
            val res = nominatimApi.reverseGeocode(latitude, longitude)
            val addr = res.address
            val city = addr?.city ?: addr?.town ?: addr?.village ?: addr?.municipality ?: addr?.suburb
            val region = listOfNotNull(
                addr?.state?.takeIf { it != city },
                addr?.country
            ).joinToString(", ")
            if (!city.isNullOrBlank()) {
                ResolvedPlace(city, region)
            } else {
                null
            }
        }.getOrNull()

        return nominatimPlace ?: ResolvedPlace(
            placeName = "Mi ubicación",
            regionCountry = formatCoordinatesFallback(latitude, longitude)
        )
    }

    private suspend fun tryAndroidGeocoder(latitude: Double, longitude: Double): Address? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(context, Locale("es"))
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            withTimeoutOrNull(3000L) {
                suspendCancellableCoroutine { cont ->
                    runCatching {
                        geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
                            if (cont.isActive) cont.resume(addresses.firstOrNull())
                        }
                    }.onFailure {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            }
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()
                }.getOrNull()
            }
        }
    }

    private fun formatProviderName(rawProvider: String?, hasFine: Boolean): String {
        return when (rawProvider?.lowercase(Locale.ROOT)) {
            "fused" -> if (hasFine) "Fused GPS + Red" else "Fused Red"
            "gps" -> "Satélite GPS"
            "network" -> "Red Wi-Fi / Celular"
            "passive" -> "Proveedor pasivo"
            else -> if (hasFine) "GPS de alta precisión" else "Red aproximada"
        }
    }

    private fun formatCoordinatesFallback(lat: Double, lon: Double): String {
        return String.format(Locale.US, "%.4f°, %.4f°", lat, lon)
    }
}
