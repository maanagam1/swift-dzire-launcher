package com.drivedeck.launcher

import android.app.Application
import com.drivedeck.launcher.data.AppRepository
import com.drivedeck.launcher.data.LauncherPreferences
import com.drivedeck.launcher.service.GpsSpeedManager
import com.drivedeck.launcher.service.SoundFxManager
import com.drivedeck.launcher.service.VoicePackManager

class DriveDeckApp : Application() {
    lateinit var preferences: LauncherPreferences
        private set
    lateinit var appRepository: AppRepository
        private set
    lateinit var gpsSpeedManager: GpsSpeedManager
        private set
    lateinit var voicePackManager: VoicePackManager
        private set
    lateinit var soundFxManager: SoundFxManager
        private set

    override fun onCreate() {
        super.onCreate()
        preferences = LauncherPreferences(this)
        appRepository = AppRepository(this)
        gpsSpeedManager = GpsSpeedManager(this, preferences)
        voicePackManager = VoicePackManager(this, preferences)
        soundFxManager = SoundFxManager(this, preferences)
    }

    override fun onTerminate() {
        gpsSpeedManager.stop()
        voicePackManager.release()
        soundFxManager.release()
        super.onTerminate()
    }
}
