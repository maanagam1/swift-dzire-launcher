package com.drivedeck.launcher.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.UUID

enum class ThemeMode(val label: String) {
    DARK("Obsidian Night"),
    LIGHT("Warm Day"),
    AUTO("Auto Day/Night")
}

enum class AccentPreset(val label: String, val hex: Long) {
    CHAMPAGNE("Champagne Gold", 0xFFDFCC9B),
    CRIMSON("Ruby Red", 0xFFE0484D),
    CYAN("Ice Cyan", 0xFF38BDF8),
    EMERALD("Mint Emerald", 0xFF4ADE80),
    AMBER("Warm Amber", 0xFFF59E0B),
    SILVER("Titanium Silver", 0xFFD6DCE5)
}

enum class WallpaperPreset(val label: String, val topHex: Long, val bottomHex: Long, val glowHex: Long) {
    OBSIDIAN("Obsidian Luxury", 0xFF0A0606, 0xFF140D0D, 0xFF3A1A1A),
    MIDNIGHT("Midnight Carbon", 0xFF060A12, 0xFF0E1729, 0xFF1E3A5F),
    CRIMSON("Ruby Cockpit", 0xFF120608, 0xFF1D0B0E, 0xFF5A161E),
    AMOLED("Pure Black", 0xFF000000, 0xFF080606, 0xFF1B1212),
    CUSTOM("Custom Photo", 0xFF0A0606, 0xFF140D0D, 0xFF3A1A1A)
}

enum class SpeedUnit(val label: String, val factor: Float) {
    KMH("km/h", 3.6f),
    MPH("mph", 2.23694f)
}

enum class VoiceTriggerMode(val label: String, val description: String) {
    SCREEN_ON("Car Start / Screen On", "Plays when the car screen wakes up or launcher starts"),
    EVERY_OPEN("Every Launcher Open", "Plays every time you return to the home screen"),
    BOOT_ONLY("Car Ignition / Boot Only", "Plays once when the Android head unit powers on")
}

enum class BuiltInVoicePack(val label: String, val subtitle: String, val rawResName: String) {
    EXECUTIVE(
        "Executive Male + SFX",
        "Warm luxury studio voice + ignition chime & seatbelt ping",
        "welcome_swift_dzire_executive"
    ),
    INDIAN(
        "Indian Studio Male + SFX",
        "Deep Indian English voice (natural Swift Dzire accent) + SFX",
        "welcome_swift_dzire_indian"
    ),
    DEEP(
        "Deep Baritone + SFX",
        "Rich deep cinematic male voice + full luxury cabin SFX",
        "welcome_swift_dzire_deep"
    ),
    CUSTOM_AUDIO(
        "Custom Audio File",
        "Play your own MP3 / WAV clip from storage",
        ""
    ),
    CUSTOM_TTS(
        "Custom Text (TTS)",
        "Speak any custom text you type using Android TTS",
        ""
    )
}

enum class VoiceLanguage(val label: String, val tag: String) {
    DEFAULT("System Default", ""),
    EN_IN("English (India)", "en-IN"),
    EN_US("English (US)", "en-US"),
    HI_IN("Hindi (हिन्दी)", "hi-IN")
}

data class VoicePreset(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val message: String,
    val languageTag: String = "en-IN"
)

data class FuelLogEntry(
    val id: String = UUID.randomUUID().toString(),
    val dateLabel: String,
    val litres: Float,
    val amountInr: Int,
    val odometerKm: Int
)

data class LauncherSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val accentPreset: AccentPreset = AccentPreset.CHAMPAGNE,
    val wallpaperPreset: WallpaperPreset = WallpaperPreset.OBSIDIAN,
    val customWallpaperUri: String? = null,
    val carBrand: String = "SWIFT DZIRE",
    val speedUnit: SpeedUnit = SpeedUnit.KMH,
    val overspeedThreshold: Int = 100,
    val use24HourClock: Boolean = false,
    val pinnedApps: List<String> = emptyList(),
    // Luxury dashboard telemetry (Swift Dzire defaults, editable in-app)
    val gaugeShowSpeed: Boolean = false,
    val fuelRangeKm: Int = 387,
    val fuelPercent: Float = 0.68f,
    val mileageKmpl: Float = 18.4f,
    val fuelCostMonth: Int = 4250,
    val serviceDueKm: Int = 2400,
    val lastFuelLabel: String = "Last filled 3 days ago",
    val insuranceLabel: String = "Expires in 12 days",
    val aqiValue: Int = 62,
    val aqiLabel: String = "AQI moderate",
    val weatherTempC: Int = 21,
    val weatherCondition: String = "Clear",
    val workDestination: String = "Work",
    val homeDestination: String = "Home",
    val fuelLogs: List<FuelLogEntry> = defaultFuelLogs(),
    // Studio Voice Pack settings (default: real pre-rendered male studio voice + SFX!)
    val voiceEnabled: Boolean = true,
    val voicePack: BuiltInVoicePack = BuiltInVoicePack.EXECUTIVE,
    val voiceMessage: String = "Welcome to Swift Dzire. Please fasten your seat belt and drive safely. Have a wonderful journey!",
    val voiceTriggerMode: VoiceTriggerMode = VoiceTriggerMode.SCREEN_ON,
    val voiceLanguage: VoiceLanguage = VoiceLanguage.EN_IN,
    val voiceRate: Float = 0.95f,
    val voicePitch: Float = 0.95f,
    val voiceDelaySeconds: Int = 1,
    val voiceAudioDucking: Boolean = true,
    val voiceCustomAudioUri: String? = null,
    val voiceCustomAudioName: String? = null,
    val voiceWakeServiceEnabled: Boolean = true,
    val voicePresets: List<VoicePreset> = defaultPresets()
) {
    fun resolveDarkTheme(): Boolean {
        return when (themeMode) {
            ThemeMode.DARK -> true
            ThemeMode.LIGHT -> false
            ThemeMode.AUTO -> {
                val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                hour < 6 || hour >= 18
            }
        }
    }

    companion object {
        fun defaultFuelLogs(): List<FuelLogEntry> = listOf(
            FuelLogEntry(id = "log_1", dateLabel = "23 Dec", litres = 22.5f, amountInr = 2200, odometerKm = 28410),
            FuelLogEntry(id = "log_2", dateLabel = "11 Dec", litres = 21.0f, amountInr = 2050, odometerKm = 27996)
        )

        fun defaultPresets(): List<VoicePreset> = listOf(
            VoicePreset(
                id = "swift_dzire",
                name = "Swift Dzire Welcome",
                message = "Welcome to Swift Dzire. Please fasten your seat belt and drive safely. Have a wonderful journey!",
                languageTag = "en-IN"
            ),
            VoicePreset(
                id = "hinglish_boss",
                name = "Hinglish Boss",
                message = "Namaste! Swift Dzire me aapka swagat hai. Seatbelt laga lijiye, aapka safar shubh ho.",
                languageTag = "hi-IN"
            ),
            VoicePreset(
                id = "night_cruise",
                name = "Cockpit Ready",
                message = "All systems online. Time is {time}. Drive safely.",
                languageTag = "en-US"
            )
        )
    }
}

class LauncherPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("drivedeck_prefs", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<LauncherSettings> = _settings.asStateFlow()

    private val _tripMeters = MutableStateFlow(prefs.getFloat(KEY_TRIP_METERS, 0f))
    val tripMeters: StateFlow<Float> = _tripMeters.asStateFlow()

    private val _maxSpeedKmh = MutableStateFlow(prefs.getFloat(KEY_MAX_SPEED_KMH, 0f))
    val maxSpeedKmh: StateFlow<Float> = _maxSpeedKmh.asStateFlow()

    fun update(transform: (LauncherSettings) -> LauncherSettings) {
        val next = transform(_settings.value)
        _settings.value = next
        save(next)
    }

    fun logFuelFill(litres: Float, amountInr: Int, odometerKm: Int, dateLabel: String) {
        val entry = FuelLogEntry(
            dateLabel = dateLabel,
            litres = litres,
            amountInr = amountInr,
            odometerKm = odometerKm
        )
        update { s ->
            val updatedLogs = listOf(entry) + s.fuelLogs
            val estRange = (litres * s.mileageKmpl).toInt().coerceIn(80, 680)
            s.copy(
                fuelLogs = updatedLogs.take(20),
                fuelCostMonth = s.fuelCostMonth + amountInr,
                fuelRangeKm = estRange,
                fuelPercent = (estRange / 620f).coerceIn(0.15f, 1.0f),
                lastFuelLabel = "Filled today ($litres L)"
            )
        }
    }

    fun addTripDistance(deltaMeters: Float, speedKmh: Float) {
        val newTrip = _tripMeters.value + deltaMeters
        _tripMeters.value = newTrip
        val editor = prefs.edit().putFloat(KEY_TRIP_METERS, newTrip)
        if (speedKmh > _maxSpeedKmh.value) {
            _maxSpeedKmh.value = speedKmh
            editor.putFloat(KEY_MAX_SPEED_KMH, speedKmh)
        }
        editor.apply()
    }

    fun resetTripStats() {
        _tripMeters.value = 0f
        _maxSpeedKmh.value = 0f
        prefs.edit()
            .putFloat(KEY_TRIP_METERS, 0f)
            .putFloat(KEY_MAX_SPEED_KMH, 0f)
            .apply()
    }

    fun markLastSpoken(timestampMs: Long) {
        prefs.edit().putLong(KEY_LAST_SPOKEN, timestampMs).apply()
    }

    fun getLastSpoken(): Long = prefs.getLong(KEY_LAST_SPOKEN, 0L)

    fun togglePinnedApp(packageName: String, maxPinned: Int = 6) {
        update { current ->
            val list = current.pinnedApps.toMutableList()
            if (list.contains(packageName)) {
                list.remove(packageName)
            } else {
                if (list.size >= maxPinned) list.removeAt(0)
                list.add(packageName)
            }
            current.copy(pinnedApps = list)
        }
    }

    fun setDefaultPinnedIfEmpty(defaults: List<String>) {
        if (_settings.value.pinnedApps.isEmpty() && defaults.isNotEmpty()) {
            update { it.copy(pinnedApps = defaults.take(6)) }
        }
    }

    private fun load(): LauncherSettings {
        val pinnedRaw = prefs.getString(KEY_PINNED_APPS, "") ?: ""
        val pinned = pinnedRaw.split(",").filter { it.isNotBlank() }

        return LauncherSettings(
            themeMode = enumOrDefault(prefs.getString(KEY_THEME_MODE, null), ThemeMode.DARK),
            accentPreset = enumOrDefault(prefs.getString(KEY_ACCENT, null), AccentPreset.CHAMPAGNE),
            wallpaperPreset = enumOrDefault(prefs.getString(KEY_WALLPAPER, null), WallpaperPreset.OBSIDIAN),
            customWallpaperUri = prefs.getString(KEY_CUSTOM_WALLPAPER_URI, null),
            carBrand = prefs.getString(KEY_CAR_BRAND, "SWIFT DZIRE") ?: "SWIFT DZIRE",
            speedUnit = enumOrDefault(prefs.getString(KEY_SPEED_UNIT, null), SpeedUnit.KMH),
            overspeedThreshold = prefs.getInt(KEY_OVERSPEED, 100),
            use24HourClock = prefs.getBoolean(KEY_24H_CLOCK, false),
            pinnedApps = pinned,
            gaugeShowSpeed = prefs.getBoolean(KEY_GAUGE_SPEED, false),
            fuelRangeKm = prefs.getInt(KEY_FUEL_RANGE, 387),
            fuelPercent = prefs.getFloat(KEY_FUEL_PCT, 0.68f),
            mileageKmpl = prefs.getFloat(KEY_MILEAGE, 18.4f),
            fuelCostMonth = prefs.getInt(KEY_FUEL_MONTH, 4250),
            serviceDueKm = prefs.getInt(KEY_SERVICE_DUE, 2400),
            lastFuelLabel = prefs.getString(KEY_LAST_FUEL, "Last filled 3 days ago") ?: "Last filled 3 days ago",
            insuranceLabel = prefs.getString(KEY_INSURANCE, "Expires in 12 days") ?: "Expires in 12 days",
            aqiValue = prefs.getInt(KEY_AQI_VAL, 62),
            aqiLabel = prefs.getString(KEY_AQI_LBL, "AQI moderate") ?: "AQI moderate",
            weatherTempC = prefs.getInt(KEY_WEATHER_TEMP, 21),
            weatherCondition = prefs.getString(KEY_WEATHER_COND, "Clear") ?: "Clear",
            workDestination = prefs.getString(KEY_WORK_DEST, "Work") ?: "Work",
            homeDestination = prefs.getString(KEY_HOME_DEST, "Home") ?: "Home",
            fuelLogs = decodeFuelLogs(prefs.getString(KEY_FUEL_LOGS, null)) ?: LauncherSettings.defaultFuelLogs(),
            voiceEnabled = prefs.getBoolean(KEY_VOICE_ENABLED, true),
            voicePack = enumOrDefault(prefs.getString(KEY_VOICE_PACK, null), BuiltInVoicePack.EXECUTIVE),
            voiceMessage = prefs.getString(
                KEY_VOICE_MESSAGE,
                "Welcome to Swift Dzire. Please fasten your seat belt and drive safely. Have a wonderful journey!"
            ) ?: "Welcome to Swift Dzire. Please fasten your seat belt and drive safely. Have a wonderful journey!",
            voiceTriggerMode = enumOrDefault(prefs.getString(KEY_VOICE_TRIGGER, null), VoiceTriggerMode.SCREEN_ON),
            voiceLanguage = enumOrDefault(prefs.getString(KEY_VOICE_LANG, null), VoiceLanguage.EN_IN),
            voiceRate = prefs.getFloat(KEY_VOICE_RATE, 0.95f),
            voicePitch = prefs.getFloat(KEY_VOICE_PITCH, 0.95f),
            voiceDelaySeconds = prefs.getInt(KEY_VOICE_DELAY, 1),
            voiceAudioDucking = prefs.getBoolean(KEY_VOICE_DUCKING, true),
            voiceCustomAudioUri = prefs.getString(KEY_VOICE_AUDIO_URI, null),
            voiceCustomAudioName = prefs.getString(KEY_VOICE_AUDIO_NAME, null),
            voiceWakeServiceEnabled = prefs.getBoolean(KEY_VOICE_WAKE_SERVICE, true),
            voicePresets = decodePresets(prefs.getString(KEY_VOICE_PRESETS, null)) ?: LauncherSettings.defaultPresets()
        )
    }

    private fun save(s: LauncherSettings) {
        prefs.edit()
            .putString(KEY_THEME_MODE, s.themeMode.name)
            .putString(KEY_ACCENT, s.accentPreset.name)
            .putString(KEY_WALLPAPER, s.wallpaperPreset.name)
            .putString(KEY_CUSTOM_WALLPAPER_URI, s.customWallpaperUri)
            .putString(KEY_CAR_BRAND, s.carBrand)
            .putString(KEY_SPEED_UNIT, s.speedUnit.name)
            .putInt(KEY_OVERSPEED, s.overspeedThreshold)
            .putBoolean(KEY_24H_CLOCK, s.use24HourClock)
            .putString(KEY_PINNED_APPS, s.pinnedApps.joinToString(","))
            .putBoolean(KEY_GAUGE_SPEED, s.gaugeShowSpeed)
            .putInt(KEY_FUEL_RANGE, s.fuelRangeKm)
            .putFloat(KEY_FUEL_PCT, s.fuelPercent)
            .putFloat(KEY_MILEAGE, s.mileageKmpl)
            .putInt(KEY_FUEL_MONTH, s.fuelCostMonth)
            .putInt(KEY_SERVICE_DUE, s.serviceDueKm)
            .putString(KEY_LAST_FUEL, s.lastFuelLabel)
            .putString(KEY_INSURANCE, s.insuranceLabel)
            .putInt(KEY_AQI_VAL, s.aqiValue)
            .putString(KEY_AQI_LBL, s.aqiLabel)
            .putInt(KEY_WEATHER_TEMP, s.weatherTempC)
            .putString(KEY_WEATHER_COND, s.weatherCondition)
            .putString(KEY_WORK_DEST, s.workDestination)
            .putString(KEY_HOME_DEST, s.homeDestination)
            .putString(KEY_FUEL_LOGS, encodeFuelLogs(s.fuelLogs))
            .putBoolean(KEY_VOICE_ENABLED, s.voiceEnabled)
            .putString(KEY_VOICE_PACK, s.voicePack.name)
            .putString(KEY_VOICE_MESSAGE, s.voiceMessage)
            .putString(KEY_VOICE_TRIGGER, s.voiceTriggerMode.name)
            .putString(KEY_VOICE_LANG, s.voiceLanguage.name)
            .putFloat(KEY_VOICE_RATE, s.voiceRate)
            .putFloat(KEY_VOICE_PITCH, s.voicePitch)
            .putInt(KEY_VOICE_DELAY, s.voiceDelaySeconds)
            .putBoolean(KEY_VOICE_DUCKING, s.voiceAudioDucking)
            .putString(KEY_VOICE_AUDIO_URI, s.voiceCustomAudioUri)
            .putString(KEY_VOICE_AUDIO_NAME, s.voiceCustomAudioName)
            .putBoolean(KEY_VOICE_WAKE_SERVICE, s.voiceWakeServiceEnabled)
            .putString(KEY_VOICE_PRESETS, encodePresets(s.voicePresets))
            .apply()
    }

    private fun encodePresets(presets: List<VoicePreset>): String {
        val arr = JSONArray()
        presets.forEach { preset ->
            arr.put(
                JSONObject()
                    .put("id", preset.id)
                    .put("name", preset.name)
                    .put("message", preset.message)
                    .put("languageTag", preset.languageTag)
            )
        }
        return arr.toString()
    }

    private fun decodePresets(raw: String?): List<VoicePreset>? {
        if (raw.isNullOrBlank()) return null
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        VoicePreset(
                            id = obj.optString("id", UUID.randomUUID().toString()),
                            name = obj.optString("name", "Preset"),
                            message = obj.optString("message", ""),
                            languageTag = obj.optString("languageTag", "en-IN")
                        )
                    )
                }
            }.ifEmpty { null }
        }.getOrNull()
    }

    private fun encodeFuelLogs(logs: List<FuelLogEntry>): String {
        val arr = JSONArray()
        logs.forEach { e ->
            arr.put(
                JSONObject()
                    .put("id", e.id)
                    .put("dateLabel", e.dateLabel)
                    .put("litres", e.litres.toDouble())
                    .put("amountInr", e.amountInr)
                    .put("odometerKm", e.odometerKm)
            )
        }
        return arr.toString()
    }

    private fun decodeFuelLogs(raw: String?): List<FuelLogEntry>? {
        if (raw.isNullOrBlank()) return null
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        FuelLogEntry(
                            id = obj.optString("id", UUID.randomUUID().toString()),
                            dateLabel = obj.optString("dateLabel", "Today"),
                            litres = obj.optDouble("litres", 0.0).toFloat(),
                            amountInr = obj.optInt("amountInr", 0),
                            odometerKm = obj.optInt("odometerKm", 0)
                        )
                    )
                }
            }.ifEmpty { null }
        }.getOrNull()
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(value: String?, default: T): T {
        if (value == null) return default
        return runCatching { enumValueOf<T>(value) }.getOrDefault(default)
    }

    companion object {
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_ACCENT = "accent"
        private const val KEY_WALLPAPER = "wallpaper"
        private const val KEY_CUSTOM_WALLPAPER_URI = "custom_wallpaper_uri"
        private const val KEY_CAR_BRAND = "car_brand"
        private const val KEY_SPEED_UNIT = "speed_unit"
        private const val KEY_OVERSPEED = "overspeed"
        private const val KEY_24H_CLOCK = "clock_24h"
        private const val KEY_PINNED_APPS = "pinned_apps"
        private const val KEY_TRIP_METERS = "trip_meters"
        private const val KEY_MAX_SPEED_KMH = "max_speed_kmh"
        private const val KEY_LAST_SPOKEN = "last_spoken"

        private const val KEY_GAUGE_SPEED = "gauge_speed"
        private const val KEY_FUEL_RANGE = "fuel_range"
        private const val KEY_FUEL_PCT = "fuel_pct"
        private const val KEY_MILEAGE = "mileage"
        private const val KEY_FUEL_MONTH = "fuel_month"
        private const val KEY_SERVICE_DUE = "service_due"
        private const val KEY_LAST_FUEL = "last_fuel"
        private const val KEY_INSURANCE = "insurance"
        private const val KEY_AQI_VAL = "aqi_val"
        private const val KEY_AQI_LBL = "aqi_lbl"
        private const val KEY_WEATHER_TEMP = "weather_temp"
        private const val KEY_WEATHER_COND = "weather_cond"
        private const val KEY_WORK_DEST = "work_dest"
        private const val KEY_HOME_DEST = "home_dest"
        private const val KEY_FUEL_LOGS = "fuel_logs"

        private const val KEY_VOICE_ENABLED = "voice_enabled"
        private const val KEY_VOICE_PACK = "voice_pack"
        private const val KEY_VOICE_MESSAGE = "voice_message"
        private const val KEY_VOICE_TRIGGER = "voice_trigger"
        private const val KEY_VOICE_LANG = "voice_lang"
        private const val KEY_VOICE_RATE = "voice_rate"
        private const val KEY_VOICE_PITCH = "voice_pitch"
        private const val KEY_VOICE_DELAY = "voice_delay"
        private const val KEY_VOICE_DUCKING = "voice_ducking"
        private const val KEY_VOICE_AUDIO_URI = "voice_audio_uri"
        private const val KEY_VOICE_AUDIO_NAME = "voice_audio_name"
        private const val KEY_VOICE_WAKE_SERVICE = "voice_wake_service"
        private const val KEY_VOICE_PRESETS = "voice_presets"

        val CAR_BRAND_OPTIONS = listOf(
            "SWIFT DZIRE",
            "MARUTI SUZUKI",
            "HYUNDAI",
            "TATA",
            "MAHINDRA",
            "TOYOTA",
            "KIA",
            "HONDA",
            "SKODA",
            "VOLKSWAGEN",
            "MG",
            "BMW",
            "AUDI",
            "MERCEDES"
        )
    }
}
