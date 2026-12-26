package com.drivedeck.launcher

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import com.drivedeck.launcher.data.AppInfo
import com.drivedeck.launcher.data.BuiltInVoicePack
import com.drivedeck.launcher.data.ThemeMode
import com.drivedeck.launcher.data.WallpaperPreset
import com.drivedeck.launcher.service.MediaControllerBridge
import com.drivedeck.launcher.service.ScreenWakeService
import com.drivedeck.launcher.service.VoicePackManager
import com.drivedeck.launcher.ui.screens.HomeScreen
import com.drivedeck.launcher.ui.screens.SettingsTab
import com.drivedeck.launcher.ui.theme.DriveDeckTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var app: DriveDeckApp
    private val installedAppsFlow = MutableStateFlow<List<AppInfo>>(emptyList())
    private val showDrawerState = mutableStateOf(false)
    private val showSettingsState = mutableStateOf(false)
    private val showLogFuelState = mutableStateOf(false)
    private val showEditStatsState = mutableStateOf(false)
    private val isMutedState = mutableStateOf(false)
    private val settingsTabState = mutableStateOf(SettingsTab.VOICE_PACK)

    private var screenReceiverRegistered = false
    private var previousMusicVolume: Int = 8

    private val screenOnReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == Intent.ACTION_SCREEN_ON) {
                app.voicePackManager.triggerGreeting(VoicePackManager.TriggerReason.SCREEN_ON)
            }
        }
    }

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        app.gpsSpeedManager.start(granted)
    }

    private val customAudioPickerLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val displayName = resolveFileName(uri) ?: "Custom voice audio"
            app.preferences.update {
                it.copy(
                    voicePack = BuiltInVoicePack.CUSTOM_AUDIO,
                    voiceCustomAudioUri = uri.toString(),
                    voiceCustomAudioName = displayName
                )
            }
        }
    }

    private val customWallpaperPickerLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            app.preferences.update {
                it.copy(
                    wallpaperPreset = WallpaperPreset.CUSTOM,
                    customWallpaperUri = uri.toString()
                )
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        app = application as DriveDeckApp
        enableImmersiveFullscreen()
        syncMuteState()

        val s = app.preferences.settings.value
        if (s.voiceEnabled && s.voiceWakeServiceEnabled) {
            ScreenWakeService.start(this)
        }

        registerReceiver(screenOnReceiver, IntentFilter(Intent.ACTION_SCREEN_ON))
        screenReceiverRegistered = true

        loadApps(force = false)
        startGpsIfPermitted()

        // Play studio Swift Dzire welcome voice + SFX on car start / first open
        app.voicePackManager.triggerGreeting(VoicePackManager.TriggerReason.SCREEN_ON)

        setContent {
            val settings by app.preferences.settings.collectAsState()
            val gpsState by app.gpsSpeedManager.state.collectAsState()
            val mediaState by MediaControllerBridge.state.collectAsState()
            val installedApps by installedAppsFlow.collectAsState()
            val ttsStatus by app.voicePackManager.status.collectAsState()
            val isSpeaking by app.voicePackManager.isSpeaking.collectAsState()
            val voiceLastError by app.voicePackManager.lastError.collectAsState()

            val showDrawer by showDrawerState
            val showSettings by showSettingsState
            val showLogFuel by showLogFuelState
            val showEditStats by showEditStatsState
            val isMuted by isMutedState
            val initialTab by settingsTabState

            val previewText = remember(settings.voiceMessage) {
                app.voicePackManager.resolveTemplate(settings.voiceMessage)
            }

            BackHandler(enabled = showDrawer || showSettings || showLogFuel || showEditStats) {
                showDrawerState.value = false
                showSettingsState.value = false
                showLogFuelState.value = false
                showEditStatsState.value = false
            }

            DriveDeckTheme(settings = settings) {
                HomeScreen(
                    settings = settings,
                    gpsState = gpsState,
                    mediaState = mediaState,
                    isMuted = isMuted,
                    installedApps = installedApps,
                    ttsStatus = ttsStatus,
                    isSpeaking = isSpeaking,
                    voiceLastError = voiceLastError,
                    previewResolvedText = previewText,
                    showDrawer = showDrawer,
                    showSettings = showSettings,
                    showLogFuel = showLogFuel,
                    showEditStats = showEditStats,
                    initialSettingsTab = initialTab,
                    onSetShowDrawer = { showDrawerState.value = it },
                    onOpenSettings = { tab ->
                        settingsTabState.value = tab
                        showSettingsState.value = true
                    },
                    onCloseSettings = { showSettingsState.value = false },
                    onSetShowLogFuel = { showLogFuelState.value = it },
                    onSetShowEditStats = { showEditStatsState.value = it },
                    onLogFuelFill = { litres, amount, odo, dateLabel ->
                        app.preferences.logFuelFill(litres, amount, odo, dateLabel)
                    },
                    onSaveVehicleStats = { range, mileage, cost, service, insurance, work, home ->
                        app.preferences.update {
                            it.copy(
                                fuelRangeKm = range,
                                fuelPercent = (range / 620f).coerceIn(0.08f, 1.0f),
                                mileageKmpl = mileage,
                                fuelCostMonth = cost,
                                serviceDueKm = service,
                                insuranceLabel = insurance,
                                workDestination = work,
                                homeDestination = home
                            )
                        }
                    },
                    onUpdateSettings = { transform ->
                        app.preferences.update(transform)
                        app.voicePackManager.applyVoiceSettings(app.preferences.settings.value)
                    },
                    onLaunchApp = { info -> app.appRepository.launchApp(info) },
                    onTogglePin = { pkg -> app.preferences.togglePinnedApp(pkg) },
                    onRefreshApps = { loadApps(force = true) },
                    onOpenNavigation = {
                        if (!app.appRepository.launchNavigationApp()) {
                            showDrawerState.value = true
                        }
                    },
                    onNavigateToDestination = { query -> openGoogleMapsQuery(query) },
                    onOpenVideos = { openVideosApp() },
                    onOpenMusicApp = { openMusicApp() },
                    onOpenBluetooth = { openBluetoothSettings() },
                    onToggleLightMode = {
                        app.preferences.update { sNow ->
                            val next = if (sNow.resolveDarkTheme()) ThemeMode.LIGHT else ThemeMode.DARK
                            sNow.copy(themeMode = next)
                        }
                    },
                    onToggleMute = { toggleMuteMedia() },
                    onPlayVoicePack = {
                        if (isSpeaking) app.voicePackManager.stopSpeaking()
                        else app.voicePackManager.speakNow()
                    },
                    onPreviewBuiltInPack = { pack -> app.voicePackManager.previewBuiltInPack(pack) },
                    onTestVoice = { override -> app.voicePackManager.speakNow(override) },
                    onStopVoice = { app.voicePackManager.stopSpeaking() },
                    onPickCustomAudio = {
                        runCatching { customAudioPickerLauncher.launch(arrayOf("audio/*")) }
                    },
                    onClearCustomAudio = {
                        app.preferences.update {
                            it.copy(
                                voicePack = BuiltInVoicePack.EXECUTIVE,
                                voiceCustomAudioUri = null,
                                voiceCustomAudioName = null
                            )
                        }
                    },
                    onPickCustomWallpaper = {
                        runCatching { customWallpaperPickerLauncher.launch(arrayOf("image/*")) }
                    },
                    onResetTrip = { app.preferences.resetTripStats() },
                    onRequestLocation = { requestLocationPermissions() },
                    onOpenHomePicker = { openHomeLauncherPicker() },
                    onOpenMediaAccess = { openNotificationListenerSettings() },
                    onOpenTtsSettings = { openTtsSystemSettings() },
                    onToggleWakeService = { enabled ->
                        if (enabled) ScreenWakeService.start(this)
                        else ScreenWakeService.stop(this)
                    },
                    onMediaPrev = { MediaControllerBridge.previous(this) },
                    onMediaPlayPause = { MediaControllerBridge.playPause(this) },
                    onMediaNext = { MediaControllerBridge.next(this) }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        showDrawerState.value = false
        showSettingsState.value = false
        showLogFuelState.value = false
        showEditStatsState.value = false
    }

    override fun onResume() {
        super.onResume()
        enableImmersiveFullscreen()
        syncMuteState()
        MediaControllerBridge.syncAccessStatus(this)
        startGpsIfPermitted()
        app.voicePackManager.triggerGreeting(VoicePackManager.TriggerReason.LAUNCHER_OPEN)
    }

    override fun onDestroy() {
        if (screenReceiverRegistered) {
            runCatching { unregisterReceiver(screenOnReceiver) }
            screenReceiverRegistered = false
        }
        app.gpsSpeedManager.stop()
        super.onDestroy()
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

    private fun startGpsIfPermitted() {
        app.gpsSpeedManager.start(hasLocationPermission())
    }

    private fun requestLocationPermissions() {
        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    private fun openGoogleMapsQuery(query: String) {
        val encoded = Uri.encode(query)
        val mapsIntent = Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=$encoded")).apply {
            setPackage("com.google.android.apps.maps")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val opened = runCatching {
            startActivity(mapsIntent)
            true
        }.getOrDefault(false)
        if (!opened) {
            if (!app.appRepository.launchNavigationApp()) {
                showDrawerState.value = true
            }
        }
    }

    private fun openVideosApp() {
        val candidates = listOf(
            "com.google.android.youtube",
            "com.mxtech.videoplayer.ad",
            "org.videolan.vlc"
        )
        if (candidates.none { app.appRepository.launchByPackage(it) }) {
            showDrawerState.value = true
        }
    }

    private fun openMusicApp() {
        val activePkg = MediaControllerBridge.activeSourcePackage()
        if (activePkg != null && app.appRepository.launchByPackage(activePkg)) return
        val candidates = listOf(
            "com.spotify.music",
            "com.google.android.apps.youtube.music",
            "com.jio.media.jiobeats",
            "com.maxmpz.audioplayer"
        )
        if (candidates.none { app.appRepository.launchByPackage(it) }) {
            showDrawerState.value = true
        }
    }

    private fun openBluetoothSettings() {
        runCatching {
            startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    private fun syncMuteState() {
        val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val vol = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        isMutedState.value = vol == 0
        if (vol > 0) previousMusicVolume = vol
    }

    private fun toggleMuteMedia() {
        val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val current = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        if (current > 0) {
            previousMusicVolume = current
            am.setStreamVolume(AudioManager.STREAM_MUSIC, 0, AudioManager.FLAG_SHOW_UI)
            isMutedState.value = true
        } else {
            val target = previousMusicVolume.coerceAtLeast(
                (am.getStreamMaxVolume(AudioManager.STREAM_MUSIC) * 0.45f).toInt().coerceAtLeast(1)
            )
            am.setStreamVolume(AudioManager.STREAM_MUSIC, target, AudioManager.FLAG_SHOW_UI)
            isMutedState.value = false
        }
    }

    private fun openHomeLauncherPicker() {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Intent(Settings.ACTION_HOME_SETTINGS)
        } else {
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        }
        runCatching { startActivity(intent) }
    }

    private fun openNotificationListenerSettings() {
        runCatching {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
    }

    private fun openTtsSystemSettings() {
        runCatching {
            startActivity(Intent("com.android.settings.TTS_SETTINGS"))
        }.onFailure {
            runCatching { startActivity(Intent(Settings.ACTION_SETTINGS)) }
        }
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
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}
