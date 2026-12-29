package com.drivedeck.launcher.service

import android.content.Context
import android.media.AudioManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Speed-Compensated Auto Volume (SCV) for car Android stereos.
 * Smoothly boosts STREAM_MUSIC by +1 step at 50-69 km/h and +2 steps at 70+ km/h
 * with hysteresis so volume never jumps rapidly, then restores normal volume when slowing down.
 */
class SpeedVolumeController(context: Context) {

    private val audioManager =
        context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private var appliedBoost = 0
    private var lastChangeMs = 0L

    private val _currentBoost = MutableStateFlow(0)
    val currentBoost: StateFlow<Int> = _currentBoost.asStateFlow()

    fun onSpeedUpdated(speedKmh: Float, enabled: Boolean, isVoicePlaying: Boolean) {
        if (isVoicePlaying) return // Never fight the 50% welcome stereo volume or alerts!

        if (!enabled) {
            restore()
            return
        }

        val desiredBoost = when {
            speedKmh >= 70f -> 2
            speedKmh >= 62f && appliedBoost >= 2 -> 2
            speedKmh >= 50f -> 1
            speedKmh >= 38f && appliedBoost >= 1 -> 1
            else -> 0
        }

        if (desiredBoost == appliedBoost) return

        val now = System.currentTimeMillis()
        if (now - lastChangeMs < 1500L) return

        val delta = desiredBoost - appliedBoost
        applyDelta(delta)
        appliedBoost = desiredBoost
        _currentBoost.value = appliedBoost
        lastChangeMs = now
    }

    /** Call when the user manually taps Volume + / - or Mute so SCV stays synced cleanly. */
    fun resetBaseline() {
        appliedBoost = 0
        _currentBoost.value = 0
    }

    fun restore() {
        if (appliedBoost == 0) return
        applyDelta(-appliedBoost)
        appliedBoost = 0
        _currentBoost.value = 0
    }

    private fun applyDelta(delta: Int) {
        runCatching {
            val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
            val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            // Keep volume muted if user explicitly left stereo at 0.
            if (current == 0 && delta > 0) return@runCatching
            val next = (current + delta).coerceIn(1, maxVol)
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, next, 0)
        }
    }
}
