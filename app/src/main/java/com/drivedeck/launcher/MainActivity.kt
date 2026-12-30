package com.drivedeck.launcher

import android.Manifest
import android.app.role.RoleManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.OpenableColumns
import android.provider.Settings
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import com.drivedeck.launcher.data.AppInfo
import com.drivedeck.launcher.data.BuiltInVoicePack
import com.drivedeck.launcher.data.LauncherSettings
import com.drivedeck.launcher.data.QuickTileAction
import com.drivedeck.launcher.data.QuickTileConfig
import com.drivedeck.launcher.data.ThemeMode
import com.drivedeck.launcher.data.WallpaperPreset
import com.drivedeck.launcher.service.MediaControllerBridge
import com.drivedeck.launcher.service.ScreenWakeService
import com.drivedeck.launcher.service.SpeedVolumeController
import com.drivedeck.launcher.service.SystemStatusMonitor
import com.drivedeck.launcher.service.VoicePackManager
import com.drivedeck.launcher.service.WeatherAqiRepository
import com.drivedeck.launcher.ui.screens.HomeScreen
import com.drivedeck.launcher.ui.screens.SettingsTab
import com.drivedeck.launcher.ui.theme.DriveDeckTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {

    private lateinit var app: DriveDeckApp
    private lateinit var statusMonitor: SystemStatusMonitor
    private lateinit var speedVolumeController: SpeedVolumeController
    private val installedAppsFlow = MutableStateFlow<List<AppInfo>>(emptyList())
    private val showDrawerState = mutableStateOf(false)
    private val showSettingsState = mutableStateOf(false)
    private val showEditStatsState = mutableStateOf(false)
    private val showStandbyState = mutableStateOf(false)
    private val showStartupIntroState = mutableStateOf(false)
    private val isMutedState = mutableStateOf(false)
    private val isRefreshingWeatherState = mutableStateOf(false)
    private val settingsTabState = mutableStateOf(SettingsTab.VOICE_PACK)

    private var screenReceiverRegistered = false
    private var previousMusicVolume: Int = 8

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF -> app.voicePackManager.onScreenTurnedOff()
                Intent.ACTION_SCREEN_ON,
                Intent.ACTION_USER_PRESENT -> app.voicePackManager.triggerGreeting(VoicePackManager.TriggerReason.SCREEN_ON)
            }
        }
    }

    private val roleHomeLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { /* handled by system */ }

    private val btPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { statusMonitor.refreshAll() }

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        app.gpsSpeedManager.start(granted)
        if (granted) refreshWeatherAqi(force = true)
    }

    private val voiceSearchLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!spoken.isNullOrBlank()) openGoogleMapsQuery(spoken)
    }

    private val customAudioPickerLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            val displayName = resolveFileName(uri) ?: "Custom voice audio"
            app.preferences.update {
                it.copy(voicePack = BuiltInVoicePack.CUSTOM_AUDIO, voiceCustomAudioUri = uri.toString(), voiceCustomAudioName = displayName)
            }
        }
    }

    private val customWallpaperPickerLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            app.preferences.update {
                it.copy(wallpaperPreset = WallpaperPreset.CUSTOM, customWallpaperUri = uri.toString())
            }
        }
    }

    private val customHeroPhotoPickerLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            lifecycleScope.launch {
                val res = com.drivedeck.launcher.service.HeroPhotoProcessor.importAndStyleHeroPhoto(this@MainActivity, uri)
                res.onSuccess { outFile ->
                    app.preferences.update {
                        it.copy(
                            customHeroPhotoUri = Uri.fromFile(outFile).toString(),
                            customHeroPhotoUpdatedMs = System.currentTimeMillis()
                        )
                    }
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        app = application as DriveDeckApp
        enableImmersiveFullscreen()
        applyBrightnessPreference()
        syncMuteState()

        statusMonitor = SystemStatusMonitor(this) {
            // Fires when a phone connects over Bluetooth!
            if (app.preferences.settings.value.btAlertEnabled) {
                app.voicePackManager.playEventAlert("alert_bt_connected")
            }
        }
        statusMonitor.start()
        speedVolumeController = SpeedVolumeController(this)
        requestBtPermissionIfNeeded()

        // Sync Cinematic Startup Intro with the welcome voice pack!
        app.voicePackManager.onWelcomeStarted = {
            runOnUiThread {
                if (app.preferences.settings.value.startupIntroEnabled) {
                    showStartupIntroState.value = true
                }
            }
        }
        // Speak daily Insurance / PUC expiry reminder right after welcome finishes (once per day max!)
        app.voicePackManager.onWelcomeFinished = {
            runOnUiThread { checkDailyReminderVoiceAlert() }
        }

        val s = app.preferences.settings.value
        if (s.voiceEnabled && s.voiceWakeServiceEnabled) {
            ScreenWakeService.start(this)
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        registerReceiver(screenReceiver, filter)
        screenReceiverRegistered = true

        loadApps(force = false)
        startGpsIfPermitted()
        startPeriodicWeatherRefresh()

        // Trigger welcome voice + cinematic startup intro on fresh launch/boot
        app.voicePackManager.triggerGreeting(VoicePackManager.TriggerReason.SCREEN_ON)

        setContent {
            val settings by app.preferences.settings.collectAsState()
            val gpsState by app.gpsSpeedManager.state.collectAsState()
            val connectivity by statusMonitor.state.collectAsState()
            val scvBoost by speedVolumeController.currentBoost.collectAsState()
            val tripMeters by app.preferences.tripMeters.collectAsState()
            val maxSpeedKmh by app.preferences.maxSpeedKmh.collectAsState()
            val mediaState by MediaControllerBridge.state.collectAsState()
            val installedApps by installedAppsFlow.collectAsState()
            val ttsStatus by app.voicePackManager.status.collectAsState()
            val isSpeaking by app.voicePackManager.isSpeaking.collectAsState()
            val voiceLastError by app.voicePackManager.lastError.collectAsState()

            // Drive Speed-Based Auto Volume (SCV) cleanly without fighting voice alerts/50% welcome!
            LaunchedEffect(gpsState.speedKmh, settings.speedAutoVolumeEnabled, isSpeaking) {
                speedVolumeController.onSpeedUpdated(
                    speedKmh = gpsState.speedKmh,
                    enabled = settings.speedAutoVolumeEnabled,
                    isVoicePlaying = isSpeaking
                )
            }

            val showDrawer by showDrawerState
            val showSettings by showSettingsState
            val showEditStats by showEditStatsState
            val showStandby by showStandbyState
            val showStartupIntro by showStartupIntroState
            val isMuted by isMutedState
            val isRefreshingWeather by isRefreshingWeatherState
            val initialTab by settingsTabState

            val previewText = remember(settings.voiceMessage) {
                app.voicePackManager.resolveTemplate(settings.voiceMessage)
            }

            BackHandler(enabled = showStandby || showDrawer || showSettings || showEditStats) {
                showStandbyState.value = false
                showDrawerState.value = false
                showSettingsState.value = false
                showEditStatsState.value = false
            }

            DriveDeckTheme(settings = settings) {
                HomeScreen(
                    settings = settings,
                    gpsState = gpsState,
                    connectivity = connectivity,
                    scvBoost = scvBoost,
                    tripMeters = tripMeters,
                    maxSpeedKmh = maxSpeedKmh,
                    mediaState = mediaState,
                    isMuted = isMuted,
                    isRefreshingWeather = isRefreshingWeather,
                    installedApps = installedApps,
                    ttsStatus = ttsStatus,
                    isSpeaking = isSpeaking,
                    voiceLastError = voiceLastError,
                    previewResolvedText = previewText,
                    showDrawer = showDrawer,
                    showSettings = showSettings,
                    showEditStats = showEditStats,
                    showStandby = showStandby,
                    showStartupIntro = showStartupIntro,
                    initialSettingsTab = initialTab,
                    onSetShowDrawer = { app.soundFxManager.playUiTick(); showDrawerState.value = it },
                    onOpenSettings = { tab ->
                        app.soundFxManager.playUiTick()
                        settingsTabState.value = tab
                        showSettingsState.value = true
                    },
                    onCloseSettings = { app.soundFxManager.playUiTick(); showSettingsState.value = false },
                    onSetShowEditStats = { app.soundFxManager.playUiTick(); showEditStatsState.value = it },
                    onEnterStandby = { app.soundFxManager.playUiTick(); showStandbyState.value = true },
                    onExitStandby = { app.soundFxManager.playUiTick(); showStandbyState.value = false },
                    onIntroFinished = { showStartupIntroState.value = false },
                    onPreviewIntro = {
                        app.soundFxManager.playUiTick()
                        showSettingsState.value = false
                        showStartupIntroState.value = true
                        app.voicePackManager.speakNow()
                    },
                    onOverspeedCrossed = {
                        app.voicePackManager.playEventAlert("alert_overspeed")
                    },
                    onSaveVehicleStats = { insMs, pucMs, work, home ->
                        app.soundFxManager.playUiTick()
                        app.preferences.update {
                            it.copy(insuranceExpiryMs = insMs, pucExpiryMs = pucMs, workDestination = work, homeDestination = home)
                        }
                    },
                    onRefreshWeatherNow = { app.soundFxManager.playUiTick(); refreshWeatherAqi(force = true) },
                    onUpdateSettings = { transform ->
                        app.preferences.update(transform)
                        app.voicePackManager.applyVoiceSettings(app.preferences.settings.value)
                        applyBrightnessPreference()
                    },
                    onSaveQuickTile = { config ->
                        app.soundFxManager.playUiTick()
                        app.preferences.updateQuickTile(config.slot, config)
                    },
                    onExecuteQuickTile = { tile ->
                        app.soundFxManager.playUiTick()
                        executeQuickTile(tile)
                    },
                    onLaunchApp = { info -> app.soundFxManager.playUiTick(); app.appRepository.launchApp(info) },
                    onTogglePin = { pkg -> app.soundFxManager.playUiTick(); app.preferences.togglePinnedApp(pkg) },
                    onRefreshApps = { app.soundFxManager.playUiTick(); loadApps(force = true) },
                    onOpenNavigation = {
                        app.soundFxManager.playUiTick()
                        if (!app.appRepository.launchNavigationApp()) showDrawerState.value = true
                    },
                    onNavigateToDestination = { query -> app.soundFxManager.playUiTick(); openGoogleMapsQuery(query) },
                    onVoiceSearch = { app.soundFxManager.playUiTick(); startVoiceNavigationSearch() },
                    onToggleMute = { app.soundFxManager.playUiTick(); speedVolumeController.resetBaseline(); toggleMuteMedia() },
                    onVolumeDown = { app.soundFxManager.playUiTick(); speedVolumeController.resetBaseline(); adjustMediaVolume(AudioManager.ADJUST_LOWER) },
                    onVolumeUp = { app.soundFxManager.playUiTick(); speedVolumeController.resetBaseline(); adjustMediaVolume(AudioManager.ADJUST_RAISE) },
                    onPlayVoicePack = {
                        app.soundFxManager.playUiTick()
                        if (isSpeaking) app.voicePackManager.stopSpeaking() else app.voicePackManager.speakNow()
                    },
                    onPreviewBuiltInPack = { pack -> app.soundFxManager.playUiTick(); app.voicePackManager.previewBuiltInPack(pack) },
                    onTestVoice = { override -> app.soundFxManager.playUiTick(); app.voicePackManager.speakNow(override) },
                    onStopVoice = { app.voicePackManager.stopSpeaking() },
                    onPickCustomAudio = { runCatching { customAudioPickerLauncher.launch(arrayOf("audio/*")) } },
                    onClearCustomAudio = {
                        app.preferences.update {
                            it.copy(voicePack = BuiltInVoicePack.EXECUTIVE, voiceCustomAudioUri = null, voiceCustomAudioName = null)
                        }
                    },
                    onPickCustomWallpaper = { runCatching { customWallpaperPickerLauncher.launch(arrayOf("image/*")) } },
                    onPickHeroPhoto = {
                        app.soundFxManager.playUiTick()
                        runCatching { customHeroPhotoPickerLauncher.launch(arrayOf("image/*")) }
                    },
                    onResetHeroPhoto = {
                        app.soundFxManager.playUiTick()
                        com.drivedeck.launcher.service.HeroPhotoProcessor.deleteCustomHeroPhoto(this)
                        app.preferences.update {
                            it.copy(customHeroPhotoUri = null, customHeroPhotoUpdatedMs = System.currentTimeMillis())
                        }
                    },
                    onResetTrip = { app.soundFxManager.playUiTick(); app.preferences.resetTripStats() },
                    onRequestLocation = { requestLocationPermissions() },
                    onOpenHomePicker = { app.soundFxManager.playUiTick(); openHomeLauncherPicker() },
                    onOpenMediaAccess = { openNotificationListenerSettings() },
                    onOpenTtsSettings = { openTtsSystemSettings() },
                    onToggleWakeService = { enabled ->
                        if (enabled) ScreenWakeService.start(this) else ScreenWakeService.stop(this)
                    },
                    onMediaPrev = { app.soundFxManager.playUiTick(); MediaControllerBridge.previous(this) },
                    onMediaPlayPause = { app.soundFxManager.playUiTick(); MediaControllerBridge.playPause(this) },
                    onMediaNext = { app.soundFxManager.playUiTick(); MediaControllerBridge.next(this) }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        showDrawerState.value = false
        showSettingsState.value = false
        showEditStatsState.value = false
        showStandbyState.value = false
    }

    override fun onStop() {
        super.onStop()
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        if (!pm.isInteractive) app.voicePackManager.onScreenTurnedOff()
    }

    override fun onResume() {
        super.onResume()
        enableImmersiveFullscreen()
        applyBrightnessPreference()
        syncMuteState()
        statusMonitor.refreshAll()
        MediaControllerBridge.syncAccessStatus(this)
        startGpsIfPermitted()
        refreshWeatherAqi(force = false)
        app.voicePackManager.triggerGreeting(VoicePackManager.TriggerReason.LAUNCHER_OPEN)
        if (app.preferences.isPendingScreenOnVoice()) {
            app.voicePackManager.triggerGreeting(VoicePackManager.TriggerReason.SCREEN_ON)
        }
    }

    override fun onDestroy() {
        if (screenReceiverRegistered) {
            runCatching { unregisterReceiver(screenReceiver) }
            screenReceiverRegistered = false
        }
        statusMonitor.stop()
        speedVolumeController.restore()
        app.gpsSpeedManager.stop()
        super.onDestroy()
    }

    private fun checkDailyReminderVoiceAlert() {
        val s = app.preferences.settings.value
        if (!s.reminderAlertEnabled || !s.voiceEnabled) return
        val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        if (app.preferences.getLastReminderAlertDay() == todayKey) return

        val insDays = LauncherSettings.daysRemaining(s.insuranceExpiryMs)
        val pucDays = LauncherSettings.daysRemaining(s.pucExpiryMs)
        when {
            insDays <= 10 -> {
                app.preferences.markReminderAlertDay(todayKey)
                app.voicePackManager.playEventAlert("alert_insurance_due")
            }
            pucDays <= 10 -> {
                app.preferences.markReminderAlertDay(todayKey)
                app.voicePackManager.playEventAlert("alert_puc_due")
            }
        }
    }

    private fun requestBtPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val granted = ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                runCatching { btPermissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT) }
            }
        }
    }

    private fun applyBrightnessPreference() {
        val lp = window.attributes
        lp.screenBrightness = if (app.preferences.settings.value.forceFullBrightness) 1.0f else -1.0f
        window.attributes = lp
    }

    private fun executeQuickTile(tile: QuickTileConfig) {
        when (tile.action) {
            QuickTileAction.VIDEOS -> openVideosApp()
            QuickTileAction.MUSIC -> openMusicApp()
            QuickTileAction.PHONE -> openPhoneDialer()
            QuickTileAction.BLUETOOTH -> openBluetoothSettings()
            QuickTileAction.LIGHT -> cycleLightAndDimMode()
            QuickTileAction.ALL_APPS -> showDrawerState.value = true
            QuickTileAction.MAPS -> if (!app.appRepository.launchNavigationApp()) showDrawerState.value = true
            QuickTileAction.VOICE -> app.voicePackManager.speakNow()
            QuickTileAction.SETTINGS -> {
                settingsTabState.value = SettingsTab.APPEARANCE
                showSettingsState.value = true
            }
            QuickTileAction.CUSTOM_APP -> {
                val pkg = tile.packageName
                if (pkg.isNullOrBlank() || !app.appRepository.launchByPackage(pkg)) showDrawerState.value = true
            }
        }
    }

    private fun startPeriodicWeatherRefresh() {
        lifecycleScope.launch {
            while (true) {
                refreshWeatherAqi(force = false)
                delay(15 * 60_000L)
            }
        }
    }

    private fun refreshWeatherAqi(force: Boolean) {
        val current = app.preferences.settings.value
        val ageMs = System.currentTimeMillis() - current.weatherLastUpdatedMs
        if (!force && current.weatherIsLive && ageMs < 14 * 60_000L) return
        if (isRefreshingWeatherState.value) return
        val gps = app.gpsSpeedManager.state.value
        val (lat, lon) = if (gps.latitude != null && gps.longitude != null) gps.latitude to gps.longitude else app.preferences.getLastCoords()
        lifecycleScope.launch {
            isRefreshingWeatherState.value = true
            val result = WeatherAqiRepository.fetchLive(lat, lon)
            if (result != null) {
                app.preferences.update {
                    it.copy(
                        weatherTempC = result.tempC, weatherCondition = result.condition, weatherCode = result.weatherCode,
                        aqiValue = result.aqiValue, aqiLabel = result.aqiLabel, weatherIsLive = true, weatherLastUpdatedMs = result.fetchedAtMs
                    )
                }
            }
            isRefreshingWeatherState.value = false
        }
    }

    private fun loadApps(force: Boolean) {
        lifecycleScope.launch {
            val apps = app.appRepository.loadInstalledApps(forceRefresh = force)
            installedAppsFlow.value = apps
            app.preferences.setDefaultPinnedIfEmpty(app.appRepository.pickDefaultDockPackages(apps))
        }
    }

    private fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
        return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
    }

    private fun startGpsIfPermitted() = app.gpsSpeedManager.start(hasLocationPermission())

    private fun requestLocationPermissions() {
        locationPermissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }

    private fun startVoiceNavigationSearch() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Where do you want to drive?")
        }
        val launched = runCatching { voiceSearchLauncher.launch(intent); true }.getOrDefault(false)
        if (!launched) {
            val assistant = Intent(Intent.ACTION_VOICE_COMMAND).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { startActivity(assistant) }.onFailure { openGoogleMapsQuery("") }
        }
    }

    private fun cycleLightAndDimMode() {
        app.preferences.update { s ->
            when {
                !s.resolveDarkTheme() -> s.copy(themeMode = ThemeMode.DARK, nightDimmerLevel = 0f)
                s.effectiveDimAlpha() < 0.25f -> s.copy(themeMode = ThemeMode.DARK, nightDimmerLevel = 0.40f)
                else -> s.copy(themeMode = ThemeMode.LIGHT, nightDimmerLevel = 0f)
            }
        }
    }

    private fun openGoogleMapsQuery(query: String) {
        if (query.isBlank()) {
            if (!app.appRepository.launchNavigationApp()) showDrawerState.value = true
            return
        }
        val mapsIntent = Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=${Uri.encode(query)}")).apply {
            setPackage("com.google.android.apps.maps")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val opened = runCatching { startActivity(mapsIntent); true }.getOrDefault(false)
        if (!opened && !app.appRepository.launchNavigationApp()) showDrawerState.value = true
    }

    private fun openVideosApp() {
        val candidates = listOf("com.google.android.youtube", "com.mxtech.videoplayer.ad", "org.videolan.vlc")
        if (candidates.none { app.appRepository.launchByPackage(it) }) showDrawerState.value = true
    }

    private fun openMusicApp() {
        val activePkg = MediaControllerBridge.activeSourcePackage()
        if (activePkg != null && app.appRepository.launchByPackage(activePkg)) return
        val candidates = listOf("com.spotify.music", "com.google.android.apps.youtube.music", "com.jio.media.jiobeats", "com.maxmpz.audioplayer")
        if (candidates.none { app.appRepository.launchByPackage(it) }) showDrawerState.value = true
    }

    private fun openPhoneDialer() {
        val opened = runCatching { startActivity(Intent(Intent.ACTION_DIAL).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); true }.getOrDefault(false)
        if (!opened) showDrawerState.value = true
    }

    private fun openBluetoothSettings() {
        runCatching { startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    }

    private fun syncMuteState() {
        val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val vol = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        isMutedState.value = vol == 0
        if (vol > 0) previousMusicVolume = vol
    }

    private fun adjustMediaVolume(direction: Int) {
        val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        am.adjustStreamVolume(AudioManager.STREAM_MUSIC, direction, AudioManager.FLAG_SHOW_UI)
        syncMuteState()
    }

    private fun toggleMuteMedia() {
        val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val current = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        if (current > 0) {
            previousMusicVolume = current
            am.setStreamVolume(AudioManager.STREAM_MUSIC, 0, AudioManager.FLAG_SHOW_UI)
            isMutedState.value = true
        } else {
            val target = previousMusicVolume.coerceAtLeast((am.getStreamMaxVolume(AudioManager.STREAM_MUSIC) * 0.45f).toInt().coerceAtLeast(1))
            am.setStreamVolume(AudioManager.STREAM_MUSIC, target, AudioManager.FLAG_SHOW_UI)
            isMutedState.value = false
        }
    }

    private fun openHomeLauncherPicker() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val rm = getSystemService(RoleManager::class.java)
            if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME) && !rm.isRoleHeld(RoleManager.ROLE_HOME)) {
                val launched = runCatching { roleHomeLauncher.launch(rm.createRequestRoleIntent(RoleManager.ROLE_HOME)); true }.getOrDefault(false)
                if (launched) return
            }
        }
        val openedSettings = runCatching { startActivity(Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); true }.getOrDefault(false)
        if (!openedSettings) {
            val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            runCatching { startActivity(Intent.createChooser(homeIntent, "Select Default Home Launcher")) }
                .onFailure { runCatching { startActivity(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)) } }
        }
    }

    private fun openNotificationListenerSettings() {
        runCatching { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
    }

    private fun openTtsSystemSettings() {
        runCatching { startActivity(Intent("com.android.settings.TTS_SETTINGS")) }
            .onFailure { runCatching { startActivity(Intent(Settings.ACTION_SETTINGS)) } }
    }

    private fun resolveFileName(uri: Uri): String? {
        return runCatching {
            contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        }.getOrNull()
    }

    private fun enableImmersiveFullscreen() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}
