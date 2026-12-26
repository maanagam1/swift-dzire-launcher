package com.drivedeck.launcher.service

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.SystemClock
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.view.KeyEvent
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class MediaUiState(
    val hasActiveSession: Boolean = false,
    val notificationAccessGranted: Boolean = false,
    val title: String = "No music playing",
    val artist: String = "Tap play or open Spotify / BT Audio",
    val sourcePackage: String? = null,
    val sourceAppLabel: String = "Media",
    val albumArt: ImageBitmap? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L
)

class MediaNotificationListener : NotificationListenerService() {
    override fun onListenerConnected() {
        super.onListenerConnected()
        MediaControllerBridge.attach(this)
    }

    override fun onListenerDisconnected() {
        MediaControllerBridge.detach()
        super.onListenerDisconnected()
    }
}

object MediaControllerBridge {
    private val _state = MutableStateFlow(MediaUiState())
    val state: StateFlow<MediaUiState> = _state.asStateFlow()

    private var listenerContext: Context? = null
    private var sessionManager: MediaSessionManager? = null
    private var activeController: MediaController? = null
    private var activePackage: String? = null

    private val sessionCallback = object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: MediaMetadata?) {
            pushState(activeController)
        }

        override fun onPlaybackStateChanged(state: PlaybackState?) {
            pushState(activeController)
        }

        override fun onSessionDestroyed() {
            refreshSessions()
        }
    }

    private val sessionsChangedListener =
        MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
            selectController(controllers)
        }

    fun isNotificationAccessEnabled(context: Context): Boolean {
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ) ?: return false
        val flat = ComponentName(context, MediaNotificationListener::class.java).flattenToString()
        return enabled.contains(flat)
    }

    fun syncAccessStatus(context: Context) {
        val granted = isNotificationAccessEnabled(context)
        if (!granted) {
            _state.value = _state.value.copy(notificationAccessGranted = false)
        } else {
            _state.value = _state.value.copy(notificationAccessGranted = true)
            if (listenerContext == null) {
                runCatching {
                    val sm = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
                    val cn = ComponentName(context, MediaNotificationListener::class.java)
                    selectController(sm.getActiveSessions(cn))
                }
            }
        }
    }

    fun attach(service: NotificationListenerService) {
        listenerContext = service.applicationContext
        val sm = service.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
        sessionManager = sm
        val component = ComponentName(service, MediaNotificationListener::class.java)
        runCatching {
            sm.addOnActiveSessionsChangedListener(sessionsChangedListener, component)
            selectController(sm.getActiveSessions(component))
        }
        _state.value = _state.value.copy(notificationAccessGranted = true)
    }

    fun detach() {
        runCatching { sessionManager?.removeOnActiveSessionsChangedListener(sessionsChangedListener) }
        runCatching { activeController?.unregisterCallback(sessionCallback) }
        activeController = null
        sessionManager = null
        listenerContext = null
        _state.value = MediaUiState(notificationAccessGranted = false)
    }

    private fun refreshSessions() {
        val ctx = listenerContext ?: return
        val sm = sessionManager ?: return
        runCatching {
            val cn = ComponentName(ctx, MediaNotificationListener::class.java)
            selectController(sm.getActiveSessions(cn))
        }
    }

    private fun selectController(controllers: List<MediaController>?) {
        runCatching { activeController?.unregisterCallback(sessionCallback) }
        val chosen = controllers?.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: controllers?.firstOrNull()

        activeController = chosen
        activePackage = chosen?.packageName

        if (chosen != null) {
            chosen.registerCallback(sessionCallback)
        }
        pushState(chosen)
    }

    private fun pushState(controller: MediaController?) {
        val granted = listenerContext?.let { isNotificationAccessEnabled(it) }
            ?: _state.value.notificationAccessGranted

        if (controller == null) {
            _state.value = MediaUiState(
                hasActiveSession = false,
                notificationAccessGranted = granted
            )
            return
        }

        val metadata = controller.metadata
        val playback = controller.playbackState
        val title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
            ?: "Playing Media"
        val artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM)
            ?: appLabelFor(controller.packageName)

        val artBitmap: Bitmap? = metadata?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_ART)
            ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)

        val isPlaying = playback?.state == PlaybackState.STATE_PLAYING
        val duration = metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION)?.coerceAtLeast(0L) ?: 0L
        val position = playback?.position?.coerceAtLeast(0L) ?: 0L

        _state.value = MediaUiState(
            hasActiveSession = true,
            notificationAccessGranted = granted,
            title = title,
            artist = artist,
            sourcePackage = controller.packageName,
            sourceAppLabel = appLabelFor(controller.packageName),
            albumArt = artBitmap?.let {
                runCatching { Bitmap.createScaledBitmap(it, 192, 192, true).asImageBitmap() }.getOrNull()
            },
            isPlaying = isPlaying,
            positionMs = position,
            durationMs = duration
        )
    }

    private fun appLabelFor(pkg: String): String {
        val ctx = listenerContext ?: return pkg.substringAfterLast('.')
        return runCatching {
            val info = ctx.packageManager.getApplicationInfo(pkg, 0)
            ctx.packageManager.getApplicationLabel(info).toString()
        }.getOrDefault(pkg.substringAfterLast('.'))
    }

    fun playPause(context: Context) {
        val controls = activeController?.transportControls
        if (controls != null) {
            if (_state.value.isPlaying) controls.pause() else controls.play()
        } else {
            dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        }
    }

    fun next(context: Context) {
        val controls = activeController?.transportControls
        if (controls != null) {
            controls.skipToNext()
        } else {
            dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_NEXT)
        }
    }

    fun previous(context: Context) {
        val controls = activeController?.transportControls
        if (controls != null) {
            controls.skipToPrevious()
        } else {
            dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_PREVIOUS)
        }
    }

    fun activeSourcePackage(): String? = activePackage

    private fun dispatchMediaKey(context: Context, keyCode: Int) {
        runCatching {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val now = SystemClock.uptimeMillis()
            am.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
            am.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0))
        }
    }
}
