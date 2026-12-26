package com.drivedeck.launcher.service

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.drivedeck.launcher.R
import com.drivedeck.launcher.data.LauncherPreferences

class SoundFxManager(
    context: Context,
    private val preferences: LauncherPreferences
) {
    private val soundPool: SoundPool
    private var tickId: Int = 0
    private var btChimeId: Int = 0
    private var overspeedChimeId: Int = 0

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        soundPool = SoundPool.Builder()
            .setMaxStreams(3)
            .setAudioAttributes(attrs)
            .build()

        runCatching { tickId = soundPool.load(context, R.raw.sfx_ui_tick, 1) }
        runCatching { btChimeId = soundPool.load(context, R.raw.sfx_bt_chime, 1) }
        runCatching { overspeedChimeId = soundPool.load(context, R.raw.sfx_overspeed_chime, 1) }
    }

    fun playUiTick() {
        val s = preferences.settings.value
        if (!s.uiClickSfxEnabled || tickId == 0) return
        val vol = (s.voiceVolume * 0.55f).coerceIn(0.05f, 1.0f)
        soundPool.play(tickId, vol, vol, 1, 0, 1.0f)
    }

    fun playBtChime() {
        val s = preferences.settings.value
        if (btChimeId == 0) return
        val vol = s.voiceVolume.coerceIn(0.1f, 1.0f)
        soundPool.play(btChimeId, vol, vol, 1, 0, 1.0f)
    }

    fun playOverspeedChime() {
        val s = preferences.settings.value
        if (overspeedChimeId == 0) return
        val vol = s.voiceVolume.coerceIn(0.1f, 1.0f)
        soundPool.play(overspeedChimeId, vol, vol, 1, 0, 1.0f)
    }

    fun release() {
        runCatching { soundPool.release() }
    }
}
