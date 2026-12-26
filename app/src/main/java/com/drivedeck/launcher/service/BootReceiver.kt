package com.drivedeck.launcher.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.drivedeck.launcher.DriveDeckApp

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == "android.intent.action.QUICKBOOT_POWERON" ||
            action == "com.htc.intent.action.QUICKBOOT_POWERON"
        ) {
            val app = context.applicationContext as? DriveDeckApp ?: return
            val settings = app.preferences.settings.value
            if (settings.voiceEnabled && settings.voiceWakeServiceEnabled) {
                ScreenWakeService.start(context)
            }
            if (settings.voiceEnabled) {
                app.voicePackManager.triggerGreeting(VoicePackManager.TriggerReason.BOOT)
            }
        }
    }
}
