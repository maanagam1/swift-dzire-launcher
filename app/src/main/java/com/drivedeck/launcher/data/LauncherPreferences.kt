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
    CHAMPAGNE("Champagne Gold", 0xFFECD8A4),
    CRIMSON("Ruby Red", 0xFFF24B50),
    CYAN("Ice Cyan", 0xFF38BDF8),
    EMERALD("Mint Emerald", 0xFF4ADE80),
    AMBER("Warm Amber", 0xFFF59E0B),
    SILVER("Titanium Silver", 0xFFE2E8F0)
}

enum class CarColorPreset(val label: String, val swatchHex: Long) {
    SILKY_SILVER("Silky Silver", 0xFFD0D5DC),
    PEARL_WHITE("Pearl White", 0xFFF4F5F7),
    GALLANT_RED("Gallant Red", 0xFFC63238),
    OXFORD_BLUE("Oxford Blue", 0xFF28558F),
    MAGMA_GREY("Magma Grey", 0xFF6B7280),
    MIDNIGHT_BLACK("Midnight Black", 0xFF23252B)
}

enum class WallpaperPreset(val label: String, val topHex: Long, val bottomHex: Long, val glowHex: Long) {
    OBSIDIAN("Obsidian Luxury", 0xFF0E0A0A, 0xFF1A1212, 0xFF4B2424),
    MIDNIGHT("Midnight Carbon", 0xFF09101C, 0xFF132038, 0xFF26497A),
    CRIMSON("Ruby Cockpit", 0xFF18080B, 0xFF271014, 0xFF6E1E28),
    AMOLED("Pure Black", 0xFF000000, 0xFF0D0A0A, 0xFF2A1D1D),
    CUSTOM("Custom Photo", 0xFF0E0A0A, 0xFF1A1212, 0xFF4B2424)
}

enum class SpeedUnit(val label: String, val factor: Float) {
    KMH("km/h", 3.6f),
    MPH("mph", 2.23694f)
}

enum class VoiceTriggerMode(val label: String, val description: String) {
    SCREEN_OFF_THEN_ON(
        "Screen Off → On (Recommended)",
        "Plays ONLY when screen turns OFF and back ON again (never repeats on Home/Maps)"
    ),
    BOOT_ONLY(
        "Car Ignition / Boot Only",
        "Plays once when the Android head unit powers on"
    ),
    EVERY_OPEN(
        "Every Launcher Open",
        "Plays every time you return to the home screen"
    )
}

enum class VoiceCooldown(val label: String, val cooldownMs: Long) {
    NO_COOLDOWN("Instant (0s)", 0L),
    ONCE_20_MIN("20 min", 20 * 60_000L),
    ONCE_1_HOUR("1 Hour", 60 * 60_000L),
    ONCE_PER_BOOT("Once per Boot", Long.MAX_VALUE / 4)
}

enum class BuiltInVoicePack(val label: String, val subtitle: String, val rawResName: String) {
    SCORPIO_VMS(
        "Scorpio VMS Style (Swift Dream)",
        "Classic Scorpio-style calm authoritative voice + OEM 3-note chime",
        "welcome_swift_dzire_vms_classic"
    ),
    SCORPIO_ROYAL(
        "Scorpio Bass Royal (Swift Dream)",
        "Dramatic bass drop + deep studio voice + royal turbine sweep",
        "welcome_swift_dzire_scorpio_royal"
    ),
    ERTIGA_VMS(
        "Ertiga — VMS Style (Dream Car)",
        "Same studio voice + OEM 3-note chime saying 'Welcome to Ertiga'",
        "welcome_ertiga_vms_classic"
    ),
    AURA_VMS(
        "Aura — VMS Style (Dream Car)",
        "Same studio voice + OEM 3-note chime saying 'Welcome to Aura'",
        "welcome_aura_vms_classic"
    ),
    VICKY_VMS(
        "Vicky",
        "Same studio voice + OEM 3-note chime saying 'Welcome to Vicky Yadav ji'",
        "welcome_vicky_vms_classic"
    ),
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

enum class StudioVoiceProvider(val shortLabel: String, val subtitle: String, val defaultVoice: String) {
    AZURE(
        "Azure",
        "Exact same en-IN-PrabhatNeural VMS voice (500k chars/mo free)",
        "en-IN-PrabhatNeural"
    ),
    GEMINI(
        "Gemini 3.8",
        "Natural expressive studio human voice (Google AI Studio key)",
        "Charon"
    )
}

enum class VoiceLanguage(val label: String, val tag: String) {
    DEFAULT("System Default", ""),
    EN_IN("English (India)", "en-IN"),
    EN_US("English (US)", "en-US"),
    HI_IN("Hindi (हिन्दी)", "hi-IN")
}

enum class QuickTileAction(val label: String) {
    VIDEOS("Videos"),
    MUSIC("Music"),
    PHONE("Phone"),
    BLUETOOTH("Bluetooth"),
    LIGHT("Light / Night"),
    ALL_APPS("All apps"),
    MAPS("Maps"),
    VOICE("Welcome Voice"),
    SETTINGS("Settings"),
    CUSTOM_APP("Custom App")
}

data class QuickTileConfig(
    val slot: Int,
    val label: String,
    val action: QuickTileAction,
    val packageName: String? = null
)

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
    val customHeroPhotoUri: String? = null,
    val customHeroPhotoUpdatedMs: Long = 0L,
    val carBrand: String = "SWIFT DZIRE",
    val speedUnit: SpeedUnit = SpeedUnit.KMH,
    val overspeedThreshold: Int = 78,
    val speedAutoVolumeEnabled: Boolean = true,
    val use24HourClock: Boolean = false,
    val pinnedApps: List<String> = emptyList(),
    // Editable 6-tile quick menu grid
    val quickTiles: List<QuickTileConfig> = defaultQuickTiles(),
    // Brightness & Night Dimmer (full 100% brightness ON by default, auto-dim OFF!)
    val forceFullBrightness: Boolean = true,
    val autoDimNight: Boolean = false,
    val nightDimmerLevel: Float = 0.0f,
    // Live Weather & AQI (Open-Meteo)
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
    // Demo Drive mode (inside Settings -> Speed & Dash)
    val demoDriveActive: Boolean = false,
    // Studio Voice Pack settings (default: ONLY play after Screen Off -> On!)
    val voiceEnabled: Boolean = true,
    val voiceVolume: Float = 0.92f,
    val autoWelcomeStereoVolumeEnabled: Boolean = true,
    val welcomeStereoVolumePercent: Int = 50,
    val useTimeBasedGreeting: Boolean = true,
    val startupIntroEnabled: Boolean = true,
    val uiClickSfxEnabled: Boolean = true,
    val btAlertEnabled: Boolean = true,
    val overspeedAlertEnabled: Boolean = true,
    val reminderAlertEnabled: Boolean = true,
    val voicePack: BuiltInVoicePack = BuiltInVoicePack.SCORPIO_VMS,
    val voiceMessage: String = "Welcome to Swift Dzire, your dream car. Your car is powerful and elegant, so please drive carefully. Fasten your seat belt and enjoy your journey!",
    val voiceTriggerMode: VoiceTriggerMode = VoiceTriggerMode.SCREEN_OFF_THEN_ON,
    val voiceCooldown: VoiceCooldown = VoiceCooldown.NO_COOLDOWN,
    val voiceLanguage: VoiceLanguage = VoiceLanguage.EN_IN,
    val voiceRate: Float = 0.95f,
    val voicePitch: Float = 0.95f,
    val voiceDelaySeconds: Int = 0,
    val voiceAudioDucking: Boolean = true,
    val voiceCustomAudioUri: String? = null,
    val voiceCustomAudioName: String? = null,
    val voiceWakeServiceEnabled: Boolean = true,
    val voicePresets: List<VoicePreset> = defaultPresets(),
    // Online Studio Voice Generator (BYO API key — internet used only once to generate offline WAV!)
    val studioVoiceProvider: StudioVoiceProvider = StudioVoiceProvider.AZURE,
    val studioApiKey: String = "",
    val studioAzureRegion: String = "centralindia",
    val studioVoiceName: String = "en-IN-PrabhatNeural",
    val studioAddVmsChime: Boolean = true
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
        fun defaultQuickTiles(): List<QuickTileConfig> = listOf(
            QuickTileConfig(0, "Videos", QuickTileAction.VIDEOS),
            QuickTileConfig(1, "Music", QuickTileAction.MUSIC),
            QuickTileConfig(2, "Phone", QuickTileAction.PHONE),
            QuickTileConfig(3, "Bluetooth", QuickTileAction.BLUETOOTH),
            QuickTileConfig(4, "Light", QuickTileAction.LIGHT),
            QuickTileConfig(5, "All apps", QuickTileAction.ALL_APPS)
        )

        fun defaultFutureMs(days: Int): Long {
            return System.currentTimeMillis() + TimeUnit.DAYS.toMillis(days.toLong())
        }

        fun daysRemaining(expiryMs: Long): Long {
            val diff = expiryMs - System.currentTimeMillis()
            return TimeUnit.MILLISECONDS.toDays(diff) + if (diff > 0) 1 else 0
        }

        fun defaultPresets(): List<VoicePreset> = listOf(
            VoicePreset(
                id = "swift_dzire_dream",
                name = "Swift Dzire Dream (Scorpio Style)",
                message = "Welcome to Swift Dzire, your dream car. Your car is powerful and elegant, so please drive carefully. Fasten your seat belt and enjoy your journey!",
                languageTag = "en-IN"
            ),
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

    @Volatile
    var spokenThisProcess: Boolean = false

    /**
     * Exact Screen-Off → Screen-On state flag!
     * Set TRUE on ACTION_SCREEN_OFF (or fresh boot).
     * Consumed (reset FALSE) the moment the welcome voice plays on ACTION_SCREEN_ON.
     */
    fun isPendingScreenOnVoice(): Boolean = prefs.getBoolean(KEY_PENDING_SCREEN_ON_VOICE, true)

    fun setPendingScreenOnVoice(pending: Boolean) {
        prefs.edit().putBoolean(KEY_PENDING_SCREEN_ON_VOICE, pending).apply()
    }

    fun update(transform: (LauncherSettings) -> LauncherSettings) {
        val next = transform(_settings.value)
        _settings.value = next
        save(next)
    }

    fun updateQuickTile(slot: Int, newConfig: QuickTileConfig) {
        update { s ->
            val updated = s.quickTiles.toMutableList()
            val idx = updated.indexOfFirst { it.slot == slot }
            if (idx >= 0) updated[idx] = newConfig else updated.add(newConfig)
            updated.sortBy { it.slot }
            s.copy(quickTiles = updated.take(6))
        }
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

        return LauncherSettings(
            themeMode = enumOrDefault(prefs.getString(KEY_THEME_MODE, null), ThemeMode.DARK),
            accentPreset = enumOrDefault(prefs.getString(KEY_ACCENT, null), AccentPreset.CHAMPAGNE),
            carColor = enumOrDefault(prefs.getString(KEY_CAR_COLOR, null), CarColorPreset.SILKY_SILVER),
            wallpaperPreset = enumOrDefault(prefs.getString(KEY_WALLPAPER, null), WallpaperPreset.OBSIDIAN),
            customWallpaperUri = prefs.getString(KEY_CUSTOM_WALLPAPER_URI, null),
            customHeroPhotoUri = prefs.getString(KEY_CUSTOM_HERO_PHOTO_URI, null),
            customHeroPhotoUpdatedMs = prefs.getLong(KEY_CUSTOM_HERO_PHOTO_TS, 0L),
            carBrand = prefs.getString(KEY_CAR_BRAND, "SWIFT DZIRE") ?: "SWIFT DZIRE",
            speedUnit = enumOrDefault(prefs.getString(KEY_SPEED_UNIT, null), SpeedUnit.KMH),
            overspeedThreshold = if (!prefs.getBoolean(KEY_MIGRATED_V160_SPEED80, false)) {
                prefs.edit()
                    .putBoolean(KEY_MIGRATED_V160_SPEED80, true)
                    .putInt(KEY_OVERSPEED, 78)
                    .apply()
                78
            } else {
                prefs.getInt(KEY_OVERSPEED, 78)
            },
            speedAutoVolumeEnabled = prefs.getBoolean(KEY_SPEED_AUTO_VOL, true),
            use24HourClock = prefs.getBoolean(KEY_24H_CLOCK, false),
            pinnedApps = pinned,
            quickTiles = decodeQuickTiles(prefs.getString(KEY_QUICK_TILES, null)) ?: LauncherSettings.defaultQuickTiles(),
            forceFullBrightness = prefs.getBoolean(KEY_FULL_BRIGHTNESS, true),
            autoDimNight = prefs.getBoolean(KEY_AUTO_DIM, false),
            nightDimmerLevel = prefs.getFloat(KEY_DIM_LEVEL, 0f),
            aqiValue = prefs.getInt(KEY_AQI_VAL, 62),
            aqiLabel = prefs.getString(KEY_AQI_LBL, "AQI Moderate") ?: "AQI Moderate",
            weatherTempC = prefs.getInt(KEY_WEATHER_TEMP, 21),
            weatherCondition = prefs.getString(KEY_WEATHER_COND, "Clear") ?: "Clear",
            weatherCode = prefs.getInt(KEY_WEATHER_CODE, 0),
            weatherIsLive = prefs.getBoolean(KEY_WEATHER_LIVE, false),
            weatherLastUpdatedMs = prefs.getLong(KEY_WEATHER_UPDATED, 0L),
            insuranceExpiryMs = prefs.getLong(KEY_INSURANCE_MS, LauncherSettings.defaultFutureMs(42)),
            pucExpiryMs = prefs.getLong(KEY_PUC_MS, LauncherSettings.defaultFutureMs(18)),
            workDestination = prefs.getString(KEY_WORK_DEST, "Work") ?: "Work",
            homeDestination = prefs.getString(KEY_HOME_DEST, "Home") ?: "Home",
            demoDriveActive = false,
            voiceEnabled = prefs.getBoolean(KEY_VOICE_ENABLED, true),
            voiceVolume = prefs.getFloat(KEY_VOICE_VOLUME, 0.92f),
            autoWelcomeStereoVolumeEnabled = prefs.getBoolean(KEY_AUTO_WELCOME_VOL, true),
            welcomeStereoVolumePercent = prefs.getInt(KEY_WELCOME_VOL_PCT, 50),
            useTimeBasedGreeting = prefs.getBoolean(KEY_TIME_GREETING, true),
            startupIntroEnabled = prefs.getBoolean(KEY_STARTUP_INTRO, true),
            uiClickSfxEnabled = prefs.getBoolean(KEY_UI_SFX, true),
            btAlertEnabled = prefs.getBoolean(KEY_BT_ALERT, true),
            overspeedAlertEnabled = prefs.getBoolean(KEY_OVERSPEED_ALERT, true),
            reminderAlertEnabled = prefs.getBoolean(KEY_REMINDER_ALERT, true),
            voicePack = if (!prefs.getBoolean(KEY_MIGRATED_V150_VMS, false)) {
                prefs.edit()
                    .putBoolean(KEY_MIGRATED_V150_VMS, true)
                    .putString(KEY_VOICE_PACK, BuiltInVoicePack.SCORPIO_VMS.name)
                    .putString(
                        KEY_VOICE_MESSAGE,
                        "Welcome to Swift Dzire, your dream car. Your car is powerful and elegant, so please drive carefully. Fasten your seat belt and enjoy your journey!"
                    )
                    .apply()
                BuiltInVoicePack.SCORPIO_VMS
            } else {
                enumOrDefault(prefs.getString(KEY_VOICE_PACK, null), BuiltInVoicePack.SCORPIO_VMS)
            },
            voiceMessage = prefs.getString(
                KEY_VOICE_MESSAGE,
                "Welcome to Swift Dzire, your dream car. Your car is powerful and elegant, so please drive carefully. Fasten your seat belt and enjoy your journey!"
            ) ?: "Welcome to Swift Dzire, your dream car. Your car is powerful and elegant, so please drive carefully. Fasten your seat belt and enjoy your journey!",
            voiceTriggerMode = enumOrDefault(prefs.getString(KEY_VOICE_TRIGGER, null), VoiceTriggerMode.SCREEN_OFF_THEN_ON),
            voiceCooldown = enumOrDefault(prefs.getString(KEY_VOICE_COOLDOWN, null), VoiceCooldown.NO_COOLDOWN),
            voiceLanguage = enumOrDefault(prefs.getString(KEY_VOICE_LANG, null), VoiceLanguage.EN_IN),
            voiceRate = prefs.getFloat(KEY_VOICE_RATE, 0.95f),
            voicePitch = prefs.getFloat(KEY_VOICE_PITCH, 0.95f),
            voiceDelaySeconds = prefs.getInt(KEY_VOICE_DELAY, 0),
            voiceAudioDucking = prefs.getBoolean(KEY_VOICE_DUCKING, true),
            voiceCustomAudioUri = prefs.getString(KEY_VOICE_AUDIO_URI, null),
            voiceCustomAudioName = prefs.getString(KEY_VOICE_AUDIO_NAME, null),
            voiceWakeServiceEnabled = prefs.getBoolean(KEY_VOICE_WAKE_SERVICE, true),
            voicePresets = decodePresets(prefs.getString(KEY_VOICE_PRESETS, null)) ?: LauncherSettings.defaultPresets(),
            studioVoiceProvider = enumOrDefault(prefs.getString(KEY_STUDIO_PROVIDER, null), StudioVoiceProvider.AZURE),
            studioApiKey = prefs.getString(KEY_STUDIO_API_KEY, "") ?: "",
            studioAzureRegion = prefs.getString(KEY_STUDIO_AZURE_REGION, "centralindia") ?: "centralindia",
            studioVoiceName = prefs.getString(KEY_STUDIO_VOICE_NAME, "en-IN-PrabhatNeural") ?: "en-IN-PrabhatNeural",
            studioAddVmsChime = prefs.getBoolean(KEY_STUDIO_ADD_CHIME, true)
        )
    }

    fun getLastReminderAlertDay(): String = prefs.getString(KEY_LAST_REMINDER_DAY, "") ?: ""
    fun markReminderAlertDay(dayKey: String) {
        prefs.edit().putString(KEY_LAST_REMINDER_DAY, dayKey).apply()
    }

    private fun save(s: LauncherSettings) {
        prefs.edit()
            .putString(KEY_THEME_MODE, s.themeMode.name)
            .putString(KEY_ACCENT, s.accentPreset.name)
            .putString(KEY_CAR_COLOR, s.carColor.name)
            .putString(KEY_WALLPAPER, s.wallpaperPreset.name)
            .putString(KEY_CUSTOM_WALLPAPER_URI, s.customWallpaperUri)
            .putString(KEY_CUSTOM_HERO_PHOTO_URI, s.customHeroPhotoUri)
            .putLong(KEY_CUSTOM_HERO_PHOTO_TS, s.customHeroPhotoUpdatedMs)
            .putString(KEY_CAR_BRAND, s.carBrand)
            .putString(KEY_SPEED_UNIT, s.speedUnit.name)
            .putInt(KEY_OVERSPEED, s.overspeedThreshold)
            .putBoolean(KEY_SPEED_AUTO_VOL, s.speedAutoVolumeEnabled)
            .putBoolean(KEY_24H_CLOCK, s.use24HourClock)
            .putString(KEY_PINNED_APPS, s.pinnedApps.joinToString(","))
            .putString(KEY_QUICK_TILES, encodeQuickTiles(s.quickTiles))
            .putBoolean(KEY_FULL_BRIGHTNESS, s.forceFullBrightness)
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
            .putFloat(KEY_VOICE_VOLUME, s.voiceVolume)
            .putBoolean(KEY_AUTO_WELCOME_VOL, s.autoWelcomeStereoVolumeEnabled)
            .putInt(KEY_WELCOME_VOL_PCT, s.welcomeStereoVolumePercent)
            .putBoolean(KEY_TIME_GREETING, s.useTimeBasedGreeting)
            .putBoolean(KEY_STARTUP_INTRO, s.startupIntroEnabled)
            .putBoolean(KEY_UI_SFX, s.uiClickSfxEnabled)
            .putBoolean(KEY_BT_ALERT, s.btAlertEnabled)
            .putBoolean(KEY_OVERSPEED_ALERT, s.overspeedAlertEnabled)
            .putBoolean(KEY_REMINDER_ALERT, s.reminderAlertEnabled)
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
            .putString(KEY_STUDIO_PROVIDER, s.studioVoiceProvider.name)
            .putString(KEY_STUDIO_API_KEY, s.studioApiKey)
            .putString(KEY_STUDIO_AZURE_REGION, s.studioAzureRegion)
            .putString(KEY_STUDIO_VOICE_NAME, s.studioVoiceName)
            .putBoolean(KEY_STUDIO_ADD_CHIME, s.studioAddVmsChime)
            .apply()
    }

    private fun encodeQuickTiles(tiles: List<QuickTileConfig>): String {
        val arr = JSONArray()
        tiles.forEach { t ->
            arr.put(
                JSONObject()
                    .put("slot", t.slot)
                    .put("label", t.label)
                    .put("action", t.action.name)
                    .put("packageName", t.packageName ?: "")
            )
        }
        return arr.toString()
    }

    private fun decodeQuickTiles(raw: String?): List<QuickTileConfig>? {
        if (raw.isNullOrBlank()) return null
        return runCatching {
            val arr = JSONArray(raw)
            val list = buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val pkg = obj.optString("packageName", "").ifBlank { null }
                    add(
                        QuickTileConfig(
                            slot = obj.optInt("slot", i),
                            label = obj.optString("label", "App"),
                            action = enumOrDefault(obj.optString("action", ""), QuickTileAction.ALL_APPS),
                            packageName = pkg
                        )
                    )
                }
            }.sortedBy { it.slot }
            if (list.size == 6) list else null
        }.getOrNull()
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
        private const val KEY_CUSTOM_HERO_PHOTO_URI = "custom_hero_photo_uri"
        private const val KEY_CUSTOM_HERO_PHOTO_TS = "custom_hero_photo_ts"
        private const val KEY_CAR_BRAND = "car_brand"
        private const val KEY_SPEED_UNIT = "speed_unit"
        private const val KEY_OVERSPEED = "overspeed"
        private const val KEY_SPEED_AUTO_VOL = "speed_auto_vol"
        private const val KEY_MIGRATED_V160_SPEED80 = "migrated_v160_speed80"
        private const val KEY_24H_CLOCK = "clock_24h"
        private const val KEY_PINNED_APPS = "pinned_apps"
        private const val KEY_QUICK_TILES = "quick_tiles"
        private const val KEY_FULL_BRIGHTNESS = "full_brightness"
        private const val KEY_AUTO_DIM = "auto_dim"
        private const val KEY_DIM_LEVEL = "dim_level"
        private const val KEY_TRIP_METERS = "trip_meters"
        private const val KEY_MAX_SPEED_KMH = "max_speed_kmh"
        private const val KEY_LAST_SPOKEN = "last_spoken"
        private const val KEY_PENDING_SCREEN_ON_VOICE = "pending_screen_on_voice"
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
        private const val KEY_VOICE_VOLUME = "voice_volume"
        private const val KEY_AUTO_WELCOME_VOL = "auto_welcome_vol"
        private const val KEY_WELCOME_VOL_PCT = "welcome_vol_pct"
        private const val KEY_TIME_GREETING = "time_greeting"
        private const val KEY_STARTUP_INTRO = "startup_intro"
        private const val KEY_UI_SFX = "ui_sfx"
        private const val KEY_BT_ALERT = "bt_alert"
        private const val KEY_OVERSPEED_ALERT = "overspeed_alert"
        private const val KEY_REMINDER_ALERT = "reminder_alert"
        private const val KEY_LAST_REMINDER_DAY = "last_reminder_day"
        private const val KEY_VOICE_PACK = "voice_pack"
        private const val KEY_MIGRATED_V150_VMS = "migrated_v150_vms"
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
        private const val KEY_STUDIO_PROVIDER = "studio_voice_provider"
        private const val KEY_STUDIO_API_KEY = "studio_api_key"
        private const val KEY_STUDIO_AZURE_REGION = "studio_azure_region"
        private const val KEY_STUDIO_VOICE_NAME = "studio_voice_name"
        private const val KEY_STUDIO_ADD_CHIME = "studio_add_chime"

        val CAR_BRAND_OPTIONS = listOf(
            "SWIFT DZIRE",
            "ERTIGA",
            "AURA",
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
