package com.drivedeck.launcher.service

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.drivedeck.launcher.data.BuiltInVoicePack
import com.drivedeck.launcher.data.LauncherPreferences
import com.drivedeck.launcher.data.LauncherSettings
import com.drivedeck.launcher.data.VoiceCooldown
import com.drivedeck.launcher.data.VoiceLanguage
import com.drivedeck.launcher.data.VoiceTriggerMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class TtsStatus(val label: String) {
    INITIALIZING("Preparing audio engine..."),
    READY("Studio voice pack ready"),
    MISSING_DATA("Language pack not installed"),
    ERROR("Voice engine unavailable")
}

class VoicePackManager(
    private val context: Context,
    private val preferences: LauncherPreferences
) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var mediaPlayer: MediaPlayer? = null
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val mainHandler = Handler(Looper.getMainLooper())
    private var pendingSpeakRunnable: Runnable? = null
    private var audioFocusRequest: AudioFocusRequest? = null

    private val _status = MutableStateFlow(TtsStatus.READY)
    val status: StateFlow<TtsStatus> = _status.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

    // Fired whenever welcome greeting begins (syncs Cinematic Startup Intro!)
    var onWelcomeStarted: (() -> Unit)? = null
    var onWelcomeFinished: (() -> Unit)? = null

    init {
        initTts()
    }

    private fun initTts() {
        runCatching { tts = TextToSpeech(context.applicationContext, this) }
            .onFailure { _lastError.value = it.message }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) { _isSpeaking.value = true }
                override fun onDone(utteranceId: String?) {
                    _isSpeaking.value = false
                    abandonAudioFocus()
                }
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _isSpeaking.value = false
                    abandonAudioFocus()
                }
                override fun onError(utteranceId: String?, errorCode: Int) {
                    _isSpeaking.value = false
                    abandonAudioFocus()
                }
            })
            _status.value = TtsStatus.READY
            _lastError.value = null
            applyVoiceSettings(preferences.settings.value)
        }
    }

    fun applyVoiceSettings(settings: LauncherSettings) {
        val engine = tts ?: return
        if (settings.voicePack != BuiltInVoicePack.CUSTOM_TTS) {
            _status.value = TtsStatus.READY
            return
        }
        val locale = when (settings.voiceLanguage) {
            VoiceLanguage.DEFAULT -> Locale.getDefault()
            VoiceLanguage.EN_IN -> Locale("en", "IN")
            VoiceLanguage.EN_US -> Locale.US
            VoiceLanguage.HI_IN -> Locale("hi", "IN")
        }
        val result = engine.setLanguage(locale)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            _status.value = TtsStatus.MISSING_DATA
            engine.setLanguage(Locale.getDefault())
        } else {
            _status.value = TtsStatus.READY
        }
        engine.setSpeechRate(settings.voiceRate.coerceIn(0.5f, 2.0f))
        engine.setPitch(settings.voicePitch.coerceIn(0.5f, 2.0f))
    }

    fun resolveTemplate(rawText: String): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val greeting = when (hour) {
            in 4..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..20 -> "Good evening"
            else -> "Good night"
        }
        val date = Date()
        return rawText
            .replace("{greeting}", greeting, ignoreCase = true)
            .replace("{time}", SimpleDateFormat("h:mm a", Locale.getDefault()).format(date), ignoreCase = true)
            .replace("{date}", SimpleDateFormat("d MMMM", Locale.getDefault()).format(date), ignoreCase = true)
            .replace("{day}", SimpleDateFormat("EEEE", Locale.getDefault()).format(date), ignoreCase = true)
            .trim()
    }

    private fun resolveWelcomeRawName(settings: LauncherSettings): String {
        if (settings.useTimeBasedGreeting && settings.voicePack == BuiltInVoicePack.EXECUTIVE) {
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            val candidate = when (hour) {
                in 4..11 -> "welcome_morning"
                in 12..16 -> "welcome_afternoon"
                in 17..20 -> "welcome_evening"
                else -> "welcome_night"
            }
            if (context.resources.getIdentifier(candidate, "raw", context.packageName) != 0) {
                return candidate
            }
        }
        return settings.voicePack.rawResName
    }

    fun onScreenTurnedOff() {
        stopSpeaking()
        preferences.setPendingScreenOnVoice(true)
    }

    fun triggerGreeting(reason: TriggerReason) {
        val settings = preferences.settings.value
        if (!settings.voiceEnabled) return

        when (settings.voiceTriggerMode) {
            VoiceTriggerMode.SCREEN_OFF_THEN_ON -> {
                if (reason == TriggerReason.BOOT) {
                    preferences.setPendingScreenOnVoice(false)
                    preferences.markLastSpoken(System.currentTimeMillis())
                    onWelcomeStarted?.invoke()
                    scheduleSpeak(settings, delayMs = settings.voiceDelaySeconds * 1000L, isWelcome = true)
                } else if (reason == TriggerReason.SCREEN_ON && preferences.isPendingScreenOnVoice()) {
                    preferences.setPendingScreenOnVoice(false)
                    preferences.markLastSpoken(System.currentTimeMillis())
                    onWelcomeStarted?.invoke()
                    scheduleSpeak(settings, delayMs = settings.voiceDelaySeconds * 1000L, isWelcome = true)
                }
                return
            }
            VoiceTriggerMode.BOOT_ONLY -> if (reason != TriggerReason.BOOT) return
            VoiceTriggerMode.EVERY_OPEN -> {
                if (reason != TriggerReason.LAUNCHER_OPEN && reason != TriggerReason.SCREEN_ON && reason != TriggerReason.BOOT) return
            }
        }

        val now = System.currentTimeMillis()
        when (settings.voiceCooldown) {
            VoiceCooldown.ONCE_PER_BOOT -> if (reason != TriggerReason.BOOT && preferences.spokenThisProcess) return
            else -> {
                val cd = if (reason == TriggerReason.BOOT) 0L else settings.voiceCooldown.cooldownMs
                if (cd > 0L && now - preferences.getLastSpoken() < cd) return
            }
        }
        preferences.markLastSpoken(now)
        onWelcomeStarted?.invoke()
        scheduleSpeak(settings, delayMs = settings.voiceDelaySeconds * 1000L, isWelcome = true)
    }

    fun speakNow(overrideText: String? = null) {
        val settings = preferences.settings.value
        scheduleSpeak(settings, delayMs = 0L, overrideText = overrideText, isWelcome = false)
    }

    fun previewBuiltInPack(pack: BuiltInVoicePack) {
        val settings = preferences.settings.value
        stopSpeaking()
        if (pack.rawResName.isNotBlank()) {
            playRawResource(pack.rawResName, settings, isWelcome = false)
        } else if (pack == BuiltInVoicePack.CUSTOM_AUDIO && !settings.voiceCustomAudioUri.isNullOrBlank()) {
            playCustomAudio(settings.voiceCustomAudioUri, settings)
        } else {
            speakTts(resolveTemplate(settings.voiceMessage), settings)
        }
    }

    /**
     * Plays a studio event voice alert (Bluetooth Connected, Overspeed, Insurance/PUC reminder)
     * using the user's dedicated Voice Pack Volume slider!
     */
    fun playEventAlert(rawResName: String) {
        val settings = preferences.settings.value
        if (_isSpeaking.value) return // Don't cut off welcome voice!
        playRawResource(rawResName, settings, isWelcome = false)
    }

    fun stopSpeaking() {
        pendingSpeakRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingSpeakRunnable = null
        runCatching { tts?.stop() }
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
        }
        _isSpeaking.value = false
        abandonAudioFocus()
    }

    private fun scheduleSpeak(
        settings: LauncherSettings,
        delayMs: Long,
        overrideText: String? = null,
        isWelcome: Boolean = false
    ) {
        pendingSpeakRunnable?.let { mainHandler.removeCallbacks(it) }
        val runnable = Runnable {
            when {
                overrideText != null -> speakTts(resolveTemplate(overrideText), settings)
                settings.voicePack.rawResName.isNotBlank() ->
                    playRawResource(resolveWelcomeRawName(settings), settings, isWelcome = isWelcome)
                settings.voicePack == BuiltInVoicePack.CUSTOM_AUDIO && !settings.voiceCustomAudioUri.isNullOrBlank() ->
                    playCustomAudio(settings.voiceCustomAudioUri, settings)
                else -> {
                    val message = resolveTemplate(settings.voiceMessage)
                    if (message.isNotBlank()) speakTts(message, settings)
                }
            }
        }
        pendingSpeakRunnable = runnable
        if (delayMs > 0L) mainHandler.postDelayed(runnable, delayMs) else mainHandler.post(runnable)
    }

    private fun playRawResource(resName: String, settings: LauncherSettings, isWelcome: Boolean) {
        val resId = context.resources.getIdentifier(resName, "raw", context.packageName)
        if (resId == 0) {
            _lastError.value = "Audio resource missing: $resName"
            return
        }
        runCatching {
            mediaPlayer?.release()
            if (settings.voiceAudioDucking) requestAudioFocus()
            val player = MediaPlayer.create(context, resId)
            if (player == null) {
                _lastError.value = "Could not load audio: $resName"
                abandonAudioFocus()
                return
            }
            val vol = settings.voiceVolume.coerceIn(0f, 1f)
            mediaPlayer = player.apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setVolume(vol, vol)
                setOnCompletionListener {
                    _isSpeaking.value = false
                    abandonAudioFocus()
                    it.release()
                    mediaPlayer = null
                    if (isWelcome) onWelcomeFinished?.invoke()
                }
                setOnErrorListener { mp, _, _ ->
                    _isSpeaking.value = false
                    abandonAudioFocus()
                    mp.release()
                    mediaPlayer = null
                    _lastError.value = "Playback error on $resName"
                    true
                }
                _isSpeaking.value = true
                _lastError.value = null
                start()
            }
        }.onFailure {
            _isSpeaking.value = false
            _lastError.value = it.message ?: "Unable to play audio"
            abandonAudioFocus()
        }
    }

    private fun speakTts(text: String, settings: LauncherSettings) {
        val engine = tts ?: return
        applyVoiceSettings(settings)
        if (settings.voiceAudioDucking) requestAudioFocus()
        _isSpeaking.value = true
        val params = android.os.Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, settings.voiceVolume.coerceIn(0f, 1f))
        }
        val result = engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, UUID.randomUUID().toString())
        if (result == TextToSpeech.ERROR) {
            _isSpeaking.value = false
            _lastError.value = "Could not speak text. Check TTS settings."
            abandonAudioFocus()
        } else {
            _lastError.value = null
        }
    }

    private fun playCustomAudio(uriString: String, settings: LauncherSettings) {
        runCatching {
            mediaPlayer?.release()
            if (settings.voiceAudioDucking) requestAudioFocus()
            val vol = settings.voiceVolume.coerceIn(0f, 1f)
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                val parsed = Uri.parse(uriString)
                if (parsed.scheme == "file" && !parsed.path.isNullOrBlank()) {
                    setDataSource(parsed.path!!)
                } else {
                    setDataSource(context, parsed)
                }
                setVolume(vol, vol)
                setOnCompletionListener {
                    _isSpeaking.value = false
                    abandonAudioFocus()
                    it.release()
                    mediaPlayer = null
                }
                setOnErrorListener { mp, _, _ ->
                    _isSpeaking.value = false
                    abandonAudioFocus()
                    mp.release()
                    mediaPlayer = null
                    _lastError.value = "Custom audio file failed to play"
                    true
                }
                prepareAsync()
                setOnPreparedListener {
                    _isSpeaking.value = true
                    it.start()
                }
            }
        }.onFailure {
            _isSpeaking.value = false
            _lastError.value = "Unable to open selected audio file"
            abandonAudioFocus()
        }
    }

    private fun requestAudioFocus() {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    ).build()
                audioFocusRequest = request
                audioManager.requestAudioFocus(request)
            } else {
                @Suppress("DEPRECATION")
                audioManager.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            }
        }
    }

    private fun abandonAudioFocus() {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                audioFocusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
                audioFocusRequest = null
            } else {
                @Suppress("DEPRECATION")
                audioManager.abandonAudioFocus(null)
            }
        }
    }

    fun release() {
        stopSpeaking()
        runCatching { tts?.shutdown() }
        tts = null
    }

    enum class TriggerReason { BOOT, SCREEN_ON, LAUNCHER_OPEN }
}
