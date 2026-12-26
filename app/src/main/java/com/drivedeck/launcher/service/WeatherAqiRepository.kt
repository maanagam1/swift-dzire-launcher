package com.drivedeck.launcher.service

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.roundToInt

data class LiveWeatherAqi(
    val tempC: Int,
    val condition: String,
    val weatherCode: Int,
    val aqiValue: Int,
    val aqiLabel: String,
    val fetchedAtMs: Long
)

object WeatherAqiRepository {

    suspend fun fetchLive(lat: Double, lon: Double): LiveWeatherAqi? = withContext(Dispatchers.IO) {
        val weatherJson = httpGet(
            "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,weather_code&timezone=auto"
        )
        val aqiJson = httpGet(
            "https://air-quality-api.open-meteo.com/v1/air-quality?latitude=$lat&longitude=$lon&current=us_aqi"
        )

        if (weatherJson == null && aqiJson == null) return@withContext null

        val weatherCurrent = weatherJson?.let { runCatching { JSONObject(it).optJSONObject("current") }.getOrNull() }
        val aqiCurrent = aqiJson?.let { runCatching { JSONObject(it).optJSONObject("current") }.getOrNull() }

        val temp = weatherCurrent?.optDouble("temperature_2m", Double.NaN)
            ?.takeIf { !it.isNaN() }?.roundToInt() ?: 21
        val wCode = weatherCurrent?.optInt("weather_code", 0) ?: 0
        val condition = mapWeatherCode(wCode)

        val aqiVal = aqiCurrent?.optDouble("us_aqi", Double.NaN)
            ?.takeIf { !it.isNaN() }?.roundToInt() ?: 62
        val aqiLbl = mapAqiLabel(aqiVal)

        LiveWeatherAqi(
            tempC = temp,
            condition = condition,
            weatherCode = wCode,
            aqiValue = aqiVal,
            aqiLabel = aqiLbl,
            fetchedAtMs = System.currentTimeMillis()
        )
    }

    private fun httpGet(urlStr: String): String? {
        return runCatching {
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = 6000
                readTimeout = 6000
                requestMethod = "GET"
                setRequestProperty("User-Agent", "SwiftDzireLauncher/1.2")
            }
            try {
                if (conn.responseCode in 200..299) {
                    conn.inputStream.bufferedReader().use { it.readText() }
                } else null
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }

    fun mapWeatherCode(code: Int): String = when (code) {
        0 -> "Clear"
        1, 2 -> "Partly Cloudy"
        3 -> "Cloudy"
        45, 48 -> "Foggy"
        51, 53, 55, 56, 57 -> "Drizzle"
        61, 63, 65, 66, 67, 80, 81, 82 -> "Rain"
        71, 73, 75, 77, 85, 86 -> "Snow"
        95, 96, 99 -> "Storm"
        else -> "Clear"
    }

    fun mapAqiLabel(aqi: Int): String = when {
        aqi <= 50 -> "AQI Good"
        aqi <= 100 -> "AQI Moderate"
        aqi <= 150 -> "AQI Sensitive"
        aqi <= 200 -> "AQI Poor"
        aqi <= 300 -> "AQI Very Poor"
        else -> "AQI Severe"
    }
}
