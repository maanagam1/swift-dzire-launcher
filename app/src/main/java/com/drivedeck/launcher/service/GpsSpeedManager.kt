package com.drivedeck.launcher.service

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import com.drivedeck.launcher.data.LauncherPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class GpsState(
    val speedMs: Float = 0f,
    val bearingDeg: Float = 0f,
    val hasFix: Boolean = false,
    val accuracyMeters: Float = 0f,
    val permissionGranted: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null
) {
    val speedKmh: Float get() = speedMs * 3.6f

    val cardinalDirection: String
        get() {
            if (!hasFix) return "--"
            val dirs = arrayOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
            val index = (((bearingDeg % 360f) + 360f) % 360f / 45f + 0.5f).toInt() % 8
            return dirs[index]
        }
}

class GpsSpeedManager(
    context: Context,
    private val preferences: LauncherPreferences
) {
    private val locationManager =
        context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    private val _state = MutableStateFlow(GpsState())
    val state: StateFlow<GpsState> = _state.asStateFlow()

    private var lastLocation: Location? = null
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

            lastLocation?.let { prev ->
                val delta = prev.distanceTo(location)
                if (delta in 2f..500f && filteredSpeedMs > 0.8f) {
                    preferences.addTripDistance(delta, filteredSpeedMs * 3.6f)
                }
            }
            lastLocation = location
            preferences.saveLastCoords(location.latitude, location.longitude)

            _state.value = GpsState(
                speedMs = filteredSpeedMs,
                bearingDeg = bearing,
                hasFix = true,
                accuracyMeters = if (location.hasAccuracy()) location.accuracy else 0f,
                permissionGranted = true,
                latitude = location.latitude,
                longitude = location.longitude
            )
        }

        override fun onProviderEnabled(provider: String) = Unit

        override fun onProviderDisabled(provider: String) {
            _state.value = _state.value.copy(hasFix = false, speedMs = 0f)
        }

        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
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
                    longitude = lastKnown.longitude
                )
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
