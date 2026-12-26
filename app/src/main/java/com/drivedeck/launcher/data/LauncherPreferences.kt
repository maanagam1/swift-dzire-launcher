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
import java.util.concurrent.TimeUnit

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

enum class CarColorPreset(val label: String, val swatchHex: Long) {
    SILKY_SILVER("Silky Silver", 0xFFD0D5DC),
    PEARL_WHITE("Pearl White", 0xFFF4F5F7),
    GALLANT_RED("Gallant Red", 0xFFB82E35),
    OXFORD_BLUE("Oxford Blue", 0xFF284B7A),
    MAGMA_GREY("Magma Grey", 0xFF6B7280),
    MIDNIGHT_BLACK("Midnight Black", 0xFF23252B)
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

enum class VoiceCooldown(val label: String, val cooldownMs: Long) {
    ONCE_20_MIN("Smart (20 min)", 20 * 60_000L),
    ONCE_1_HOUR("1 Hour", 60 * 60_000L),
    ONCE_PER_BOOT("Once per Boot", Long.MAX_VALUE / 4),
    ALWAYS_12S("Always (12 sec)", 12_000L)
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

data class LauncherSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val accentPreset: AccentPreset = AccentPreset.CHAMPAGNE,
    val carColor: CarColorPreset = CarColorPreset.SILKY_SILVER,
    val wallpaperPreset: WallpaperPreset = WallpaperPreset.OBSIDIAN,
    val customWallpaperUri: String? = null,
    val carBrand: String = "SWIFT DZIRE",
    val speedUnit: SpeedUnit = SpeedUnit.KMH,
    val overspeedThreshold: Int = 100,
    val use24HourClock: Boolean = false,
    val pinnedApps: List<String> = emptyList(),
    // Night dimmer overlay for comfortable night highway driving
    val autoDimNight: Boolean = true,
    val nightDimmerLevel: Float = 0.0f, // 0f..0.65f manual override or active dim
    // Live Weather & AQI (auto-fetched via Open-Meteo, cached offline)
    val aqiValue: Int = 62,
    val aqiLabel: String = "AQI Moderate",
    val weatherTempC: Int = 21,
    val weatherCondition: String = "Clear",
    val weatherCode: Int = 0,
    val weatherIsLive: Boolean = false,
    val weatherLastUpdatedMs: Long = 0L,
    // Date-based reminders (Insurance + PUC countdown)
    val insuranceExpiryMs: Long = defaultFutureMs(42),
    val pucExpiryMs: Long = defaultFutureMs(18),
    val workDestination: String = "Work",
    val homeDestination: String = "Home",
    // Demo Drive mode (moved inside Settings -> Speed & Dash!)
    val demoDriveActive: Boolean = false,
    // Studio Voice Pack settings
    val voiceEnabled: Boolean = true,
    val voicePack: BuiltInVoicePack = BuiltInVoicePack.EXECUTIVE,
    val voiceMessage: String = "Welcome to Swift Dzire. Please fasten your seat belt and drive safely. Have a wonderful journey!",
    val voiceTriggerMode: VoiceTriggerMode = VoiceTriggerMode.SCREEN_ON,
    val voiceCooldown: VoiceCooldown = VoiceCooldown.ONCE_20_MIN,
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

    fun effectiveDimAlpha(): Float {
        if (nightDimmerLevel > 0.01f) return nightDimmerLevel.coerceIn(0f, 0.65f)
        if (autoDimNight && resolveDarkTheme()) {
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            if (hour >= 19 || hour < 6) return 0.22f
        }
        return 0f
    }

    companion object {
        fun defaultFutureMs(days: Int): Long {
            return System.currentTimeMillis() + TimeUnit.DAYS.toMillis(days.toLong())
        }

        fun daysRemaining(expiryMs: Long): Long {
            val diff = expiryMs - System.currentTimeMillis()
            return TimeUnit.MILLISECONDS.toDays(diff) + if (diff > 0) 1 else 0
        }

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

    // In-memory session flag for ONCE_PER_BOOT cooldown
    @Volatile
    var spokenThisProcess: Boolean = false

    fun update(transform: (LauncherSettings) -> LauncherSettings) {
        val next = transform(_settings.value)
        _settings.value = next
        save(next)
    }

    fun saveLastCoords(lat: Double, lon: Double) {
        prefs.edit()
            .putString(KEY_LAST_LAT, lat.toString())
            .putString(KEY_LAST_LON, lon.toString())
            .apply()
    }

    fun getLastCoords(): Pair<Double, Double> {
        val lat = prefs.getString(KEY_LAST_LAT, null)?.toDoubleOrNull() ?: 28.6139
        val lon = prefs.getString(KEY_LAST_LON, null)?.toDoubleOrNull() ?: 77.2090
        return lat to lon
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
        spokenThisProcess = true
        prefs.edit().putLong(KEY_LAST_SPOKEN, timestampMs).apply()
    }

    fun getLastSpoken(): Long = prefs.getLong(KEY_LAST_SPOKEN, 0L)

    fun togglePinnedApp(packageName: String, maxPinned: Int = 6) {
        update { current ->
            val list = current.pinnedApps.toMutableList()
            if (list.contains(packageName)) list.remove(packageName)
            else {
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

        val defaultIns = LauncherSettings.defaultFutureMs(42)
        val defaultPuc = LauncherSettings.defaultFutureMs(18)

        return LauncherSettings(
            themeMode = enumOrDefault(prefs.getString(KEY_THEME_MODE, null), ThemeMode.DARK),
            accentPreset = enumOrDefault(prefs.getString(KEY_ACCENT, null), AccentPreset.CHAMPAGNE),
            carColor = enumOrDefault(prefs.getString(KEY_CAR_COLOR, null), CarColorPreset.SILKY_SILVER),
            wallpaperPreset = enumOrDefault(prefs.getString(KEY_WALLPAPER, null), WallpaperPreset.OBSIDIAN),
            customWallpaperUri = prefs.getString(KEY_CUSTOM_WALLPAPER_URI, null),
            carBrand = prefs.getString(KEY_CAR_BRAND, "SWIFT DZIRE") ?: "SWIFT DZIRE",
            speedUnit = enumOrDefault(prefs.getString(KEY_SPEED_UNIT, null), SpeedUnit.KMH),
            overspeedThreshold = prefs.getInt(KEY_OVERSPEED, 100),
            use24HourClock = prefs.getBoolean(KEY_24H_CLOCK, false),
            pinnedApps = pinned,
            autoDimNight = prefs.getBoolean(KEY_AUTO_DIM, true),
            nightDimmerLevel = prefs.getFloat(KEY_DIM_LEVEL, 0f),
            aqiValue = prefs.getInt(KEY_AQI_VAL, 62),
            aqiLabel = prefs.getString(KEY_AQI_LBL, "AQI Moderate") ?: "AQI Moderate",
            weatherTempC = prefs.getInt(KEY_WEATHER_TEMP, 21),
            weatherCondition = prefs.getString(KEY_WEATHER_COND, "Clear") ?: "Clear",
            weatherCode = prefs.getInt(KEY_WEATHER_CODE, 0),
            weatherIsLive = prefs.getBoolean(KEY_WEATHER_LIVE, false),
            weatherLastUpdatedMs = prefs.getLong(KEY_WEATHER_UPDATED, 0L),
            insuranceExpiryMs = prefs.getLong(KEY_INSURANCE_MS, defaultIns),
            pucExpiryMs = prefs.getLong(KEY_PUC_MS, defaultPuc),
            workDestination = prefs.getString(KEY_WORK_DEST, "Work") ?: "Work",
            homeDestination = prefs.getString(KEY_HOME_DEST, "Home") ?: "Home",
            demoDriveActive = false,
            voiceEnabled = prefs.getBoolean(KEY_VOICE_ENABLED, true),
            voicePack = enumOrDefault(prefs.getString(KEY_VOICE_PACK, null), BuiltInVoicePack.EXECUTIVE),
            voiceMessage = prefs.getString(
                KEY_VOICE_MESSAGE,
                "Welcome to Swift Dzire. Please fasten your seat belt and drive safely. Have a wonderful journey!"
            ) ?: "Welcome to Swift Dzire. Please fasten your seat belt and drive safely. Have a wonderful journey!",
            voiceTriggerMode = enumOrDefault(prefs.getString(KEY_VOICE_TRIGGER, null), VoiceTriggerMode.SCREEN_ON),
            voiceCooldown = enumOrDefault(prefs.getString(KEY_VOICE_COOLDOWN, null), VoiceCooldown.ONCE_20_MIN),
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
            .putString(KEY_CAR_COLOR, s.carColor.name)
            .putString(KEY_WALLPAPER, s.wallpaperPreset.name)
            .putString(KEY_CUSTOM_WALLPAPER_URI, s.customWallpaperUri)
            .putString(KEY_CAR_BRAND, s.carBrand)
            .putString(KEY_SPEED_UNIT, s.speedUnit.name)
            .putInt(KEY_OVERSPEED, s.overspeedThreshold)
            .putBoolean(KEY_24H_CLOCK, s.use24HourClock)
            .putString(KEY_PINNED_APPS, s.pinnedApps.joinToString(","))
            .putBoolean(KEY_AUTO_DIM, s.autoDimNight)
            .putFloat(KEY_DIM_LEVEL, s.nightDimmerLevel)
            .putInt(KEY_AQI_VAL, s.aqiValue)
            .putString(KEY_AQI_LBL, s.aqiLabel)
            .putInt(KEY_WEATHER_TEMP, s.weatherTempC)
            .putString(KEY_WEATHER_COND, s.weatherCondition)
            .putInt(KEY_WEATHER_CODE, s.weatherCode)
            .putBoolean(KEY_WEATHER_LIVE, s.weatherIsLive)
            .putLong(KEY_WEATHER_UPDATED, s.weatherLastUpdatedMs)
            .putLong(KEY_INSURANCE_MS, s.insuranceExpiryMs)
            .putLong(KEY_PUC_MS, s.pucExpiryMs)
            .putString(KEY_WORK_DEST, s.workDestination)
            .putString(KEY_HOME_DEST, s.homeDestination)
            .putBoolean(KEY_VOICE_ENABLED, s.voiceEnabled)
            .putString(KEY_VOICE_PACK, s.voicePack.name)
            .putString(KEY_VOICE_MESSAGE, s.voiceMessage)
            .putString(KEY_VOICE_TRIGGER, s.voiceTriggerMode.name)
            .putString(KEY_VOICE_COOLDOWN, s.voiceCooldown.name)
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

    private inline fun <reified T : Enum<T>> enumOrDefault(value: String?, default: T): T {
        if (value == null) return default
        return runCatching { enumValueOf<T>(value) }.getOrDefault(default)
    }

    companion object {
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_ACCENT = "accent"
        private const val KEY_CAR_COLOR = "car_color"
        private const val KEY_WALLPAPER = "wallpaper"
        private const val KEY_CUSTOM_WALLPAPER_URI = "custom_wallpaper_uri"
        private const val KEY_CAR_BRAND = "car_brand"
        private const val KEY_SPEED_UNIT = "speed_unit"
        private const val KEY_OVERSPEED = "overspeed"
        private const val KEY_24H_CLOCK = "clock_24h"
        private const val KEY_PINNED_APPS = "pinned_apps"
        private const val KEY_AUTO_DIM = "auto_dim"
        private const val KEY_DIM_LEVEL = "dim_level"
        private const val KEY_TRIP_METERS = "trip_meters"
        private const val KEY_MAX_SPEED_KMH = "max_speed_kmh"
        private const val KEY_LAST_SPOKEN = "last_spoken"
        private const val KEY_LAST_LAT = "last_lat"
        private const val KEY_LAST_LON = "last_lon"

        private const val KEY_AQI_VAL = "aqi_val"
        private const val KEY_AQI_LBL = "aqi_lbl"
        private const val KEY_WEATHER_TEMP = "weather_temp"
        private const val KEY_WEATHER_COND = "weather_cond"
        private const val KEY_WEATHER_CODE = "weather_code"
        private const val KEY_WEATHER_LIVE = "weather_live"
        private const val KEY_WEATHER_UPDATED = "weather_updated"
        private const val KEY_INSURANCE_MS = "insurance_ms"
        private const val KEY_PUC_MS = "puc_ms"
        private const val KEY_WORK_DEST = "work_dest"
        private const val KEY_HOME_DEST = "home_dest"

        private const val KEY_VOICE_ENABLED = "voice_enabled"
        private const val KEY_VOICE_PACK = "voice_pack"
        private const val KEY_VOICE_MESSAGE = "voice_message"
        private const val KEY_VOICE_TRIGGER = "voice_trigger"
        private const val KEY_VOICE_COOLDOWN = "voice_cooldown"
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
