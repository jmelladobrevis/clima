package com.example.model

enum class LocationAccessStatus {
    GRANTED_PRECISE,
    GRANTED_APPROXIMATE,
    DENIED,
    NOT_REQUESTED,
    GPS_DISABLED
}

data class LocationDiagnostics(
    val status: LocationAccessStatus = LocationAccessStatus.NOT_REQUESTED,
    val hasFinePermission: Boolean = false,
    val hasCoarsePermission: Boolean = false,
    val isLocationServiceEnabled: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val accuracyMeters: Float? = null,
    val provider: String? = null,
    val altitudeMeters: Double? = null,
    val timestampMillis: Long? = null,
    val resolvedPlaceName: String? = null,
    val resolvedRegionCountry: String? = null,
    val isUsingManualCity: Boolean = false
) {
    val hasAnyPermission: Boolean
        get() = hasFinePermission || hasCoarsePermission
}
