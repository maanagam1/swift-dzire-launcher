package com.drivedeck.launcher.service

import android.annotation.SuppressLint
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import com.drivedeck.launcher.data.LauncherPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

data class GpsState(
    val speedMs: Float = 0f,
    val bearingDeg: Float = 0f,
    val hasFix: Boolean = false,
    val accuracyMeters: Float = 0f,
    val permissionGranted: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val altitudeMeters: Int? = null,
    val areaLabel: String = ""
) {
    val speedKmh: Float get() = speedMs * 3.6f

    val cardinalDirection: String
        get() {
            if (!hasFix) return "--"
            val dirs = arrayOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
            val index = (((bearingDeg % 360f) + 360f) % 360f / 45f + 0.5f).toInt() % 8
            return dirs[index]
        }

    val locationSummary: String
        get() {
            val parts = mutableListOf<String>()
            if (areaLabel.isNotBlank()) parts.add(areaLabel)
            if (altitudeMeters != null && hasFix) parts.add("${altitudeMeters}m")
            return parts.joinToString(" • ")
        }
}

class GpsSpeedManager(
    context: Context,
    private val preferences: LauncherPreferences
) {
    private val appContext = context.applicationContext
    private val locationManager =
        appContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = MutableStateFlow(GpsState())
    val state: StateFlow<GpsState> = _state.asStateFlow()

    private var lastLocation: Location? = null
    private var lastGeocodeLocation: Location? = null
    private var lastGeocodeMs: Long = 0L
    private var isListening = false

    private val listener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            val rawSpeed = if (location.hasSpeed()) {
                location.speed.coerceAtLeast(0f)
            } else {
                lastLocation?.let { prev ->
                    val dt = (location.time - prev.time) / 1000f
                    if (dt > 0.5f) (prev.distanceTo(location) / dt).coerceAtLeast(0f) else 0f
                } ?: 0f
            }

            // Filter tiny GPS drift under ~1.8 km/h when parked
            val filteredSpeedMs = if (rawSpeed < 0.5f) 0f else rawSpeed
            val bearing = if (location.hasBearing()) location.bearing else _state.value.bearingDeg
            val altitude = if (location.hasAltitude()) location.altitude.roundToInt() else _state.value.altitudeMeters

            lastLocation?.let { prev ->
                val delta = prev.distanceTo(location)
                if (delta in 2f..500f && filteredSpeedMs > 0.8f) {
                    preferences.addTripDistance(delta, filteredSpeedMs * 3.6f)
                }
            }
            lastLocation = location
            preferences.saveLastCoords(location.latitude, location.longitude)

            _state.value = _state.value.copy(
                speedMs = filteredSpeedMs,
                bearingDeg = bearing,
                hasFix = true,
                accuracyMeters = if (location.hasAccuracy()) location.accuracy else 0f,
                permissionGranted = true,
                latitude = location.latitude,
                longitude = location.longitude,
                altitudeMeters = altitude
            )

            maybeReverseGeocode(location)
        }

        override fun onProviderEnabled(provider: String) = Unit

        override fun onProviderDisabled(provider: String) {
            _state.value = _state.value.copy(hasFix = false, speedMs = 0f)
        }

        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
    }

    private fun maybeReverseGeocode(location: Location) {
        if (!Geocoder.isPresent()) return
        val now = System.currentTimeMillis()
        val prev = lastGeocodeLocation
        val movedEnough = prev == null || prev.distanceTo(location) >= 300f
        val timeEnough = (now - lastGeocodeMs) >= 25_000L
        if (!movedEnough && !timeEnough) return

        lastGeocodeLocation = location
        lastGeocodeMs = now

        val geocoder = Geocoder(appContext, Locale.getDefault())
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching {
                geocoder.getFromLocation(
                    location.latitude,
                    location.longitude,
                    1,
                    object : Geocoder.GeocodeListener {
                        override fun onGeocode(addresses: MutableList<Address>) {
                            formatAddress(addresses.firstOrNull())?.let { label ->
                                _state.value = _state.value.copy(areaLabel = label)
                            }
                        }

                        override fun onError(errorMessage: String?) = Unit
                    }
                )
            }
        } else {
            scope.launch {
                runCatching {
                    @Suppress("DEPRECATION")
                    val list = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                    formatAddress(list?.firstOrNull())?.let { label ->
                        _state.value = _state.value.copy(areaLabel = label)
                    }
                }
            }
        }
    }

    private fun formatAddress(addr: Address?): String? {
        if (addr == null) return null
        val city = addr.locality ?: addr.subAdminArea ?: addr.adminArea
        val area = addr.subLocality ?: addr.thoroughfare ?: addr.featureName
        val cleanCity = city?.trim()?.takeIf { it.isNotEmpty() && !it.all { ch -> ch.isDigit() } }
        val cleanArea = area?.trim()?.takeIf {
            it.isNotEmpty() &&
                !it.equals(cleanCity, ignoreCase = true) &&
                !it.contains("+") && // Skip Plus Codes like "7JWV+2X"
                it.length <= 24
        }
        return when {
            cleanCity != null && cleanArea != null -> "$cleanCity • $cleanArea"
            cleanCity != null -> cleanCity
            cleanArea != null -> cleanArea
            else -> null
        }
    }

    @SuppressLint("MissingPermission")
    fun start(hasPermission: Boolean) {
        if (!hasPermission) {
            _state.value = _state.value.copy(permissionGranted = false, hasFix = false)
            return
        }
        _state.value = _state.value.copy(permissionGranted = true)
        if (isListening) return

        runCatching {
            val lastKnown = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            if (lastKnown != null) {
                preferences.saveLastCoords(lastKnown.latitude, lastKnown.longitude)
                _state.value = _state.value.copy(
                    latitude = lastKnown.latitude,
                    longitude = lastKnown.longitude,
                    altitudeMeters = if (lastKnown.hasAltitude()) lastKnown.altitude.roundToInt() else null
                )
                maybeReverseGeocode(lastKnown)
            }

            val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            var startedAny = false
            providers.forEach { provider ->
                if (locationManager.isProviderEnabled(provider)) {
                    locationManager.requestLocationUpdates(
                        provider,
                        500L,
                        0.5f,
                        listener,
                        Looper.getMainLooper()
                    )
                    startedAny = true
                }
            }
            isListening = startedAny
        }
    }

    fun stop() {
        if (!isListening) return
        runCatching { locationManager.removeUpdates(listener) }
        isListening = false
    }
}
