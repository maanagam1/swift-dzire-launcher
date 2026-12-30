package com.drivedeck.launcher.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.drivedeck.launcher.R
import com.drivedeck.launcher.service.HeroPhotoProcessor
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drivedeck.launcher.data.AccentPreset
import com.drivedeck.launcher.data.BuiltInVoicePack
import com.drivedeck.launcher.data.CarColorPreset
import com.drivedeck.launcher.data.LauncherPreferences
import com.drivedeck.launcher.data.LauncherSettings
import com.drivedeck.launcher.data.SpeedUnit
import com.drivedeck.launcher.data.ThemeMode
import com.drivedeck.launcher.data.VoiceCooldown
import com.drivedeck.launcher.data.VoiceLanguage
import android.net.Uri
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.drivedeck.launcher.data.StudioVoiceProvider
import com.drivedeck.launcher.data.VoicePreset
import com.drivedeck.launcher.data.VoiceTriggerMode
import com.drivedeck.launcher.data.WallpaperPreset
import com.drivedeck.launcher.service.OnlineVoiceGenerator
import com.drivedeck.launcher.service.TtsStatus
import com.drivedeck.launcher.ui.theme.LocalDriveDeckColors
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.roundToInt

enum class SettingsTab(val label: String, val icon: ImageVector) {
    VOICE_PACK("Voice Pack", Icons.Rounded.RecordVoiceOver),
    APPEARANCE("Theme & Look", Icons.Rounded.Palette),
    DASHBOARD("Speed & Dash", Icons.Rounded.Speed),
    SYSTEM("System", Icons.Rounded.Settings)
}

@Composable
fun SettingsOverlay(
    initialTab: SettingsTab,
    settings: LauncherSettings,
    ttsStatus: TtsStatus,
    isSpeaking: Boolean,
    voiceLastError: String?,
    previewResolvedText: String,
    mediaAccessGranted: Boolean,
    locationGranted: Boolean,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onPreviewBuiltInPack: (BuiltInVoicePack) -> Unit,
    onTestVoice: (String?) -> Unit,
    onStopVoice: () -> Unit,
    onPickCustomAudio: () -> Unit,
    onClearCustomAudio: () -> Unit,
    onPickCustomWallpaper: () -> Unit,
    onPickHeroPhoto: () -> Unit,
    onResetHeroPhoto: () -> Unit,
    onResetTrip: () -> Unit,
    onOpenHomePicker: () -> Unit,
    onRequestLocation: () -> Unit,
    onOpenMediaAccess: () -> Unit,
    onOpenTtsSettings: () -> Unit,
    onToggleWakeService: (Boolean) -> Unit,
    onEditQuickTile: (Int) -> Unit,
    onPreviewIntro: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalDriveDeckColors.current
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xDE070404))
            .clickable(enabled = false) {}
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(24.dp))
                .background(colors.cardBgElevated)
                .border(1.dp, colors.cardBorder, RoundedCornerShape(24.dp))
        ) {
            // Left Sidebar
            Column(
                modifier = Modifier
                    .width(206.dp)
                    .fillMaxHeight()
                    .background(colors.dockBg)
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "SWIFT DZIRE",
                        color = colors.accent,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.6.sp
                    )
                    Text(
                        text = "Cockpit Settings",
                        color = colors.textMuted,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(18.dp))

                    SettingsTab.entries.forEach { tab ->
                        val selected = tab == activeTab
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) colors.accent.copy(alpha = 0.16f) else Color.Transparent
                                )
                                .border(
                                    width = if (selected) 1.dp else 0.dp,
                                    color = if (selected) colors.accent.copy(alpha = 0.5f) else Color.Transparent,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { activeTab = tab }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = if (selected) colors.accent else colors.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = tab.label,
                                color = if (selected) colors.textPrimary else colors.textSecondary,
                                fontSize = 14.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = Color(0xFF171109)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Done", fontWeight = FontWeight.Bold)
                }
            }

            // Right Scrollable Content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (activeTab) {
                    SettingsTab.VOICE_PACK -> VoicePackTab(
                        settings = settings,
                        ttsStatus = ttsStatus,
                        isSpeaking = isSpeaking,
                        voiceLastError = voiceLastError,
                        previewResolvedText = previewResolvedText,
                        onUpdateSettings = onUpdateSettings,
                        onPreviewBuiltInPack = onPreviewBuiltInPack,
                        onTestVoice = onTestVoice,
                        onStopVoice = onStopVoice,
                        onPickCustomAudio = onPickCustomAudio,
                        onClearCustomAudio = onClearCustomAudio,
                        onOpenTtsSettings = onOpenTtsSettings,
                        onToggleWakeService = onToggleWakeService,
                        onPreviewIntro = onPreviewIntro
                    )

                    SettingsTab.APPEARANCE -> AppearanceTab(
                        settings = settings,
                        onUpdateSettings = onUpdateSettings,
                        onPickCustomWallpaper = onPickCustomWallpaper,
                        onPickHeroPhoto = onPickHeroPhoto,
                        onResetHeroPhoto = onResetHeroPhoto,
                        onEditQuickTile = onEditQuickTile
                    )

                    SettingsTab.DASHBOARD -> DashboardTab(
                        settings = settings,
                        onUpdateSettings = onUpdateSettings,
                        onResetTrip = onResetTrip
                    )

                    SettingsTab.SYSTEM -> SystemTab(
                        mediaAccessGranted = mediaAccessGranted,
                        locationGranted = locationGranted,
                        onOpenHomePicker = onOpenHomePicker,
                        onRequestLocation = onRequestLocation,
                        onOpenMediaAccess = onOpenMediaAccess,
                        onOpenTtsSettings = onOpenTtsSettings
                    )
                }
            }
        }
    }
}

@Composable
private fun VoicePackTab(
    settings: LauncherSettings,
    ttsStatus: TtsStatus,
    isSpeaking: Boolean,
    voiceLastError: String?,
    previewResolvedText: String,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onPreviewBuiltInPack: (BuiltInVoicePack) -> Unit,
    onTestVoice: (String?) -> Unit,
    onStopVoice: () -> Unit,
    onPickCustomAudio: () -> Unit,
    onClearCustomAudio: () -> Unit,
    onOpenTtsSettings: () -> Unit,
    onToggleWakeService: (Boolean) -> Unit,
    onPreviewIntro: () -> Unit
) {
    val colors = LocalDriveDeckColors.current
    var newPresetName by remember { mutableStateOf("") }

    SectionHeader(
        title = "Studio Voice, Intro & SFX",
        subtitle = "Independent voice volume, time-of-day greetings, cinematic startup intro, and spoken car alerts"
    )

    // Master Enable + Play/Stop button
    SettingsCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Play Welcome Voice on Car Start", color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(
                    text = (if (voiceLastError != null) voiceLastError else "Active: ${settings.voicePack.label}"),
                    color = if (voiceLastError != null) colors.danger else colors.accent,
                    fontSize = 12.sp
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { if (isSpeaking) onStopVoice() else onTestVoice(null) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSpeaking) colors.danger else colors.accent,
                        contentColor = if (isSpeaking) Color.White else Color(0xFF171109)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isSpeaking) "Stop" else "Play Now", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Switch(
                    checked = settings.voiceEnabled,
                    onCheckedChange = { enabled -> onUpdateSettings { it.copy(voiceEnabled = enabled) } },
                    colors = SwitchDefaults.colors(checkedTrackColor = colors.accent)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        SliderRow(
            label = "Voice Pack & Alert Volume (Independent)",
            valueText = "${(settings.voiceVolume * 100).roundToInt()}%",
            value = settings.voiceVolume,
            range = 0.05f..1.0f,
            steps = 0,
            onValueChange = { v -> onUpdateSettings { it.copy(voiceVolume = v) } }
        )
        Spacer(modifier = Modifier.height(6.dp))
        ToggleRow(
            title = "Screen ON Welcome at Fixed Stereo Volume",
            subtitle = "Temporarily sets car stereo volume to ${settings.welcomeStereoVolumePercent}%, then restores your previous volume",
            checked = settings.autoWelcomeStereoVolumeEnabled,
            onCheckedChange = { enabled -> onUpdateSettings { it.copy(autoWelcomeStereoVolumeEnabled = enabled) } }
        )
        if (settings.autoWelcomeStereoVolumeEnabled) {
            SliderRow(
                label = "Welcome Stereo Volume Level",
                valueText = "${settings.welcomeStereoVolumePercent}%",
                value = settings.welcomeStereoVolumePercent.toFloat(),
                range = 10f..100f,
                steps = 0,
                onValueChange = { v -> onUpdateSettings { it.copy(welcomeStereoVolumePercent = v.roundToInt()) } }
            )
        }
    }

    // Cinematic Startup Intro + Smart Event Voice Alerts + UI Click SFX
    SettingsCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Cinematic Startup Intro", color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("Ruby arc sweep + headlight flash synced with welcome voice", color = colors.textMuted, fontSize = 11.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onPreviewIntro, shape = RoundedCornerShape(10.dp)) {
                    Text("Preview", color = colors.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Switch(
                    checked = settings.startupIntroEnabled,
                    onCheckedChange = { onUpdateSettings { s -> s.copy(startupIntroEnabled = it) } },
                    colors = SwitchDefaults.colors(checkedTrackColor = colors.accent)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        ToggleRow("Time-Based Greeting (Morning / Evening / Night)", "Applies when Executive Male + SFX pack is selected", settings.useTimeBasedGreeting) {
            onUpdateSettings { s -> s.copy(useTimeBasedGreeting = it) }
        }
        ToggleRow("Luxury UI Button Click SFX", "Soft cabin tick sound on dashboard taps", settings.uiClickSfxEnabled) {
            onUpdateSettings { s -> s.copy(uiClickSfxEnabled = it) }
        }
        ToggleRow("Bluetooth Connected Voice Alert", "Says \"Bluetooth connected. Ready for music.\"", settings.btAlertEnabled) {
            onUpdateSettings { s -> s.copy(btAlertEnabled = it) }
        }
        ToggleRow("Overspeed Spoken Warning", "Says \"Please slow down\" above limit (35s gap)", settings.overspeedAlertEnabled) {
            onUpdateSettings { s -> s.copy(overspeedAlertEnabled = it) }
        }
        ToggleRow("Daily Insurance / PUC Voice Reminder", "Once a day when expiry is 10 days or less", settings.reminderAlertEnabled) {
            onUpdateSettings { s -> s.copy(reminderAlertEnabled = it) }
        }
    }

    // Studio Pre-Rendered Male Voice + SFX Packs Picker
    SettingsCard {
        Text(
            text = "Choose Studio Male Voice (No Robotic TTS!)",
            color = colors.textPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
        Text(
            text = when (settings.voicePack) {
                BuiltInVoicePack.SCORPIO_VMS, BuiltInVoicePack.SCORPIO_ROYAL ->
                    "\"Welcome to Swift Dzire, your dream car. Your car is powerful and elegant, so please drive carefully. Fasten your seat belt and enjoy your journey!\""
                BuiltInVoicePack.ERTIGA_VMS ->
                    "\"Welcome to Ertiga, your dream car. Your car is powerful and elegant, so please drive carefully. Fasten your seat belt and enjoy your journey!\""
                BuiltInVoicePack.AURA_VMS ->
                    "\"Welcome to Aura, your dream car. Your car is powerful and elegant, so please drive carefully. Fasten your seat belt and enjoy your journey!\""
                BuiltInVoicePack.VICKY_VMS ->
                    "\"Welcome to Vicky Yadav ji, your dream car. Your car is powerful and elegant, so please drive carefully. Fasten your seat belt and enjoy your journey!\""
                else ->
                    "\"Welcome to Swift Dzire. Please fasten your seat belt and drive safely. Have a wonderful journey!\""
            },
            color = colors.textSecondary,
            fontSize = 12.sp
        )
        Spacer(modifier = Modifier.height(10.dp))

        BuiltInVoicePack.entries.forEach { pack ->
            val selected = settings.voicePack == pack
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (selected) colors.accent.copy(alpha = 0.14f) else colors.trackBg.copy(alpha = 0.55f))
                    .border(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) colors.accent else Color.Transparent,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .clickable {
                        onUpdateSettings { it.copy(voicePack = pack) }
                        if (pack == BuiltInVoicePack.CUSTOM_AUDIO && settings.voiceCustomAudioUri.isNullOrBlank()) {
                            onPickCustomAudio()
                        }
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (selected) Icons.Rounded.GraphicEq else Icons.Rounded.RecordVoiceOver,
                    contentDescription = null,
                    tint = if (selected) colors.accent else colors.textMuted,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(pack.label, color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(pack.subtitle, color = colors.textMuted, fontSize = 11.sp)
                }
                if (pack.rawResName.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(colors.accent.copy(alpha = 0.2f))
                            .clickable { onPreviewBuiltInPack(pack) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Preview", tint = colors.accent, modifier = Modifier.size(20.dp))
                    }
                }
                if (selected) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = colors.accent, modifier = Modifier.size(18.dp))
                }
            }
        }
    }

    // Online Custom Studio Voice Creator (Azure exact en-IN-PrabhatNeural OR Gemini 3.8 TTS + OEM VMS Chime)
    OnlineStudioVoiceCard(
        settings = settings,
        onUpdateSettings = onUpdateSettings,
        onPlayGenerated = { onTestVoice(null) }
    )

    // Trigger Mode & Background Screen-On Listener
    SettingsCard {
        Text("When to Play", color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(6.dp))
        VoiceTriggerMode.entries.forEach { mode ->
            val selected = settings.voiceTriggerMode == mode
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) colors.accent.copy(alpha = 0.14f) else colors.trackBg.copy(alpha = 0.45f))
                    .clickable { onUpdateSettings { it.copy(voiceTriggerMode = mode) } }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(mode.label, color = colors.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text(mode.description, color = colors.textMuted, fontSize = 11.sp)
                }
                if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = colors.accent)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text("Repeat Cooldown (prevents replaying after Maps/calls)", color = colors.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            VoiceCooldown.entries.forEach { cd ->
                val selected = settings.voiceCooldown == cd
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) colors.accent else colors.trackBg)
                        .clickable { onUpdateSettings { it.copy(voiceCooldown = cd) } }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = cd.label,
                        color = if (selected) Color(0xFF171109) else colors.textPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        SliderRow(
            label = "Startup Delay (car amplifier warm-up)",
            valueText = "${settings.voiceDelaySeconds} sec",
            value = settings.voiceDelaySeconds.toFloat(),
            range = 0f..10f,
            steps = 9,
            onValueChange = { v -> onUpdateSettings { it.copy(voiceDelaySeconds = v.roundToInt()) } }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Lower Music Volume While Playing", color = colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text("Smooth audio ducking during welcome message", color = colors.textMuted, fontSize = 11.sp)
            }
            Switch(
                checked = settings.voiceAudioDucking,
                onCheckedChange = { onUpdateSettings { s -> s.copy(voiceAudioDucking = it) } },
                colors = SwitchDefaults.colors(checkedTrackColor = colors.accent)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Listen Even Behind Maps/Other Apps", color = colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text("Keeps lightweight screen-on listener running", color = colors.textMuted, fontSize = 11.sp)
            }
            Switch(
                checked = settings.voiceWakeServiceEnabled,
                onCheckedChange = {
                    onUpdateSettings { s -> s.copy(voiceWakeServiceEnabled = it) }
                    onToggleWakeService(it)
                },
                colors = SwitchDefaults.colors(checkedTrackColor = colors.accent)
            )
        }
    }

    // Optional Custom Audio MP3/WAV File
    SettingsCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Custom MP3 / WAV Audio File", color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(
                    text = settings.voiceCustomAudioName ?: "Pick your own recording from storage",
                    color = colors.textMuted,
                    fontSize = 12.sp
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (settings.voiceCustomAudioUri != null) {
                    OutlinedButton(onClick = onClearCustomAudio, shape = RoundedCornerShape(12.dp)) {
                        Text("Clear", color = colors.textSecondary, fontSize = 12.sp)
                    }
                }
                Button(
                    onClick = {
                        onUpdateSettings { it.copy(voicePack = BuiltInVoicePack.CUSTOM_AUDIO) }
                        onPickCustomAudio()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.trackBg, contentColor = colors.textPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.AudioFile, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pick File", fontSize = 12.sp)
                }
            }
        }
    }

    // Optional Custom Text (TTS Fallback only if user switches to Custom Text mode)
    if (settings.voicePack == BuiltInVoicePack.CUSTOM_TTS) {
        SettingsCard {
            Text("Custom Text (Android TTS)", color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(ttsStatus.label, color = colors.textMuted, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = settings.voiceMessage,
                onValueChange = { text -> onUpdateSettings { it.copy(voiceMessage = text) } },
                minLines = 2,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.accent,
                    unfocusedBorderColor = colors.cardBorder,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VoiceLanguage.entries.forEach { lang ->
                    val selected = settings.voiceLanguage == lang
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) colors.accent else colors.trackBg)
                            .clickable { onUpdateSettings { it.copy(voiceLanguage = lang) } }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(lang.label, color = if (selected) Color(0xFF171109) else colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Preview: \"$previewResolvedText\"", color = colors.textMuted, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onTestVoice(settings.voiceMessage) },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = Color(0xFF171109)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Test Text", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(onClick = onOpenTtsSettings, shape = RoundedCornerShape(12.dp)) {
                    Text("Open TTS Settings", color = colors.textPrimary, fontSize = 12.sp)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = newPresetName,
                    onValueChange = { newPresetName = it },
                    placeholder = { Text("Save as preset...", fontSize = 12.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        val label = newPresetName.trim().ifBlank { "Preset ${settings.voicePresets.size + 1}" }
                        onUpdateSettings {
                            it.copy(
                                voicePresets = it.voicePresets + VoicePreset(
                                    id = UUID.randomUUID().toString(),
                                    name = label,
                                    message = it.voiceMessage,
                                    languageTag = it.voiceLanguage.tag
                                )
                            )
                        }
                        newPresetName = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = Color(0xFF171109)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("Save")
                }
            }
            settings.voicePresets.forEach { preset ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.trackBg.copy(alpha = 0.5f))
                        .clickable { onUpdateSettings { it.copy(voiceMessage = preset.message) } }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(preset.name, color = colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text(preset.message, color = colors.textMuted, fontSize = 10.sp, maxLines = 1)
                    }
                    if (settings.voicePresets.size > 1) {
                        Icon(
                            Icons.Rounded.Delete,
                            contentDescription = "Delete",
                            tint = colors.textMuted,
                            modifier = Modifier.size(20.dp).clickable {
                                onUpdateSettings { s -> s.copy(voicePresets = s.voicePresets.filterNot { it.id == preset.id }) }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppearanceTab(
    settings: LauncherSettings,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onPickCustomWallpaper: () -> Unit,
    onPickHeroPhoto: () -> Unit,
    onResetHeroPhoto: () -> Unit,
    onEditQuickTile: (Int) -> Unit
) {
    val colors = LocalDriveDeckColors.current

    SectionHeader(
        title = "Theme, Hero Photo & Car Identity",
        subtitle = "Obsidian Night luxury cockpit — change your car/family photo anytime"
    )

    // Dashboard Hero Photo Picker (car/family portrait inside 0-80 speed arc + startup intro!)
    SettingsCard {
        val customHeroPreview = remember(settings.customHeroPhotoUri, settings.customHeroPhotoUpdatedMs) {
            HeroPhotoProcessor.loadBitmap(settings.customHeroPhotoUri)?.asImageBitmap()
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 72.dp, height = 86.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF1A1212))
                    .border(1.dp, colors.accent.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .clickable(onClick = onPickHeroPhoto),
                contentAlignment = Alignment.Center
            ) {
                if (customHeroPreview != null) {
                    Image(
                        bitmap = customHeroPreview,
                        contentDescription = "Hero photo preview",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize().padding(3.dp)
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.swift_dzire_family_hero),
                        contentDescription = "Default hero photo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize().padding(3.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Dashboard Hero Photo",
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = if (customHeroPreview != null) {
                        "Custom photo active (auto-blended inside speed arc & intro)"
                    } else {
                        "Default family + Swift Dzire photo active. Tap below to pick any photo."
                    },
                    color = colors.textMuted,
                    fontSize = 11.5.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onPickHeroPhoto,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accent,
                            contentColor = Color(0xFF171109)
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Change Photo", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    if (!settings.customHeroPhotoUri.isNullOrBlank()) {
                        OutlinedButton(
                            onClick = onResetHeroPhoto,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Reset Default", color = colors.textSecondary, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }

    SettingsCard {
        Text("Theme Mode", color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeMode.entries.forEach { mode ->
                val selected = settings.themeMode == mode
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) colors.accent else colors.trackBg)
                        .clickable { onUpdateSettings { it.copy(themeMode = mode) } }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = mode.label,
                        color = if (selected) Color(0xFF171109) else colors.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }

    SettingsCard {
        Text("Accent Color (Icons & Highlights)", color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AccentPreset.entries.forEach { preset ->
                val selected = settings.accentPreset == preset
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(preset.hex))
                        .border(
                            width = if (selected) 3.dp else 1.dp,
                            color = if (selected) Color.White else Color.Transparent,
                            shape = CircleShape
                        )
                        .clickable { onUpdateSettings { it.copy(accentPreset = preset) } },
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) Icon(Icons.Rounded.Check, contentDescription = preset.label, tint = Color(0xFF171109))
                }
            }
        }
    }

    SettingsCard {
        Text("Swift Dzire Car Body Color", color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CarColorPreset.entries.forEach { carCol ->
                val selected = settings.carColor == carCol
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { onUpdateSettings { it.copy(carColor = carCol) } }
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color(carCol.swatchHex))
                            .border(
                                width = if (selected) 3.dp else 1.dp,
                                color = if (selected) colors.accent else colors.cardBorder,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            val checkTint = if (carCol == CarColorPreset.PEARL_WHITE || carCol == CarColorPreset.SILKY_SILVER) Color(0xFF171109) else Color.White
                            Icon(Icons.Rounded.Check, contentDescription = carCol.label, tint = checkTint, modifier = Modifier.size(18.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(carCol.label.substringAfter(" "), color = colors.textSecondary, fontSize = 10.sp)
                }
            }
        }
    }

    SettingsCard {
        Text("Screen Brightness & Night Dimmer", color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Full Screen Brightness (100%)", color = colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text("Keeps car display bright & sharp in sunlight", color = colors.textMuted, fontSize = 11.sp)
            }
            Switch(
                checked = settings.forceFullBrightness,
                onCheckedChange = { onUpdateSettings { s -> s.copy(forceFullBrightness = it) } },
                colors = SwitchDefaults.colors(checkedTrackColor = colors.accent)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Auto Dim (7 PM – 6 AM)", color = colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text("Off by default — turn on only if night glare bothers you", color = colors.textMuted, fontSize = 11.sp)
            }
            Switch(
                checked = settings.autoDimNight,
                onCheckedChange = { onUpdateSettings { s -> s.copy(autoDimNight = it) } },
                colors = SwitchDefaults.colors(checkedTrackColor = colors.accent)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        SliderRow(
            label = "Manual Dimmer Level (0% = off)",
            valueText = "${(settings.nightDimmerLevel * 100).roundToInt()}%",
            value = settings.nightDimmerLevel,
            range = 0f..0.65f,
            steps = 0,
            onValueChange = { v -> onUpdateSettings { it.copy(nightDimmerLevel = v) } }
        )
    }

    SettingsCard {
        Text("Edit Quick Menu Apps (6 Tiles)", color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Text("Tap any tile below (or long-press it on Home screen) to change its app or name", color = colors.textMuted, fontSize = 11.sp)
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            settings.quickTiles.sortedBy { it.slot }.forEach { tile ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.trackBg)
                        .border(1.dp, colors.accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .clickable { onEditQuickTile(tile.slot) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "#${tile.slot + 1} ${tile.label}",
                        color = colors.accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    SettingsCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Background", color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            OutlinedButton(onClick = onPickCustomWallpaper, shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Rounded.Wallpaper, contentDescription = null, modifier = Modifier.size(16.dp), tint = colors.accent)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Gallery Photo", color = colors.textPrimary, fontSize = 12.sp)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            WallpaperPreset.entries.filter { it != WallpaperPreset.CUSTOM }.forEach { wp ->
                val selected = settings.wallpaperPreset == wp
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { onUpdateSettings { it.copy(wallpaperPreset = wp) } }
                ) {
                    Box(
                        modifier = Modifier
                            .width(104.dp)
                            .height(58.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(listOf(Color(wp.topHex), Color(wp.bottomHex), Color(wp.glowHex).copy(alpha = 0.5f)))
                            )
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) colors.accent else colors.cardBorder,
                                shape = RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(wp.label, color = colors.textSecondary, fontSize = 11.sp)
                }
            }
        }
    }

    SettingsCard {
        Text("Car Name Badge", color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = settings.carBrand,
            onValueChange = { text -> onUpdateSettings { it.copy(carBrand = text.take(22)) } },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colors.accent,
                unfocusedBorderColor = colors.cardBorder,
                focusedTextColor = colors.textPrimary,
                unfocusedTextColor = colors.textPrimary
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LauncherPreferences.CAR_BRAND_OPTIONS.forEach { brand ->
                val selected = settings.carBrand.equals(brand, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) colors.accent else colors.trackBg)
                        .clickable { onUpdateSettings { it.copy(carBrand = brand) } }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = brand,
                        color = if (selected) Color(0xFF171109) else colors.textPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardTab(
    settings: LauncherSettings,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onResetTrip: () -> Unit
) {
    val colors = LocalDriveDeckColors.current

    SectionHeader(
        title = "Speedometer, Clock & Motion",
        subtitle = "0–30 Yellow • 30–70 Green • 70–80 Red speed arc with 78 km/h high-speed warning"
    )

    SettingsCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Demo Drive Mode (Test Animation)", color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("Simulate 0–116 km/h to preview spinning wheels while parked", color = colors.textMuted, fontSize = 12.sp)
            }
            Switch(
                checked = settings.demoDriveActive,
                onCheckedChange = { onUpdateSettings { s -> s.copy(demoDriveActive = it) } },
                colors = SwitchDefaults.colors(checkedTrackColor = colors.accent)
            )
        }
    }

    SettingsCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("24-Hour Clock Format", color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("Switch between 14:30 and 2:30 PM on dashboard", color = colors.textMuted, fontSize = 12.sp)
            }
            Switch(
                checked = settings.use24HourClock,
                onCheckedChange = { onUpdateSettings { s -> s.copy(use24HourClock = it) } },
                colors = SwitchDefaults.colors(checkedTrackColor = colors.accent)
            )
        }
    }

    SettingsCard {
        Text("Speed Unit", color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SpeedUnit.entries.forEach { unit ->
                val selected = settings.speedUnit == unit
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) colors.accent else colors.trackBg)
                        .clickable { onUpdateSettings { it.copy(speedUnit = unit) } }
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text(unit.label.uppercase(), color = if (selected) Color(0xFF171109) else colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }

    SettingsCard {
        SliderRow(
            label = "High Speed Warning Limit (0 = off)",
            valueText = if (settings.overspeedThreshold == 0) "Off" else "${settings.overspeedThreshold} ${settings.speedUnit.label}",
            value = settings.overspeedThreshold.coerceIn(0, 80).toFloat(),
            range = 0f..80f,
            steps = 0,
            onValueChange = { v -> onUpdateSettings { it.copy(overspeedThreshold = v.roundToInt()) } }
        )
        Spacer(modifier = Modifier.height(6.dp))
        ToggleRow(
            title = "Speed-Based Auto Volume (SCV)",
            subtitle = "50–69 km/h: +1 vol • 70+ km/h: +2 vol • Auto normal when slow",
            checked = settings.speedAutoVolumeEnabled,
            onCheckedChange = { enabled -> onUpdateSettings { it.copy(speedAutoVolumeEnabled = enabled) } }
        )
    }

    SettingsCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Reset GPS Trip Stats", color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("Clear recorded trip distance & max speed", color = colors.textMuted, fontSize = 12.sp)
            }
            OutlinedButton(onClick = onResetTrip, shape = RoundedCornerShape(12.dp)) {
                Text("Reset", color = colors.danger, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SystemTab(
    mediaAccessGranted: Boolean,
    locationGranted: Boolean,
    onOpenHomePicker: () -> Unit,
    onRequestLocation: () -> Unit,
    onOpenMediaAccess: () -> Unit,
    onOpenTtsSettings: () -> Unit
) {
    val colors = LocalDriveDeckColors.current

    SectionHeader(
        title = "Launcher & Permissions",
        subtitle = "Set DriveDeck as your default Swift Dzire car screen launcher"
    )

    ActionCard(
        icon = Icons.Rounded.Home,
        title = "Set as Default Home Launcher",
        subtitle = "Choose DriveDeck so Home button always opens this screen",
        buttonLabel = "Choose",
        highlight = true,
        onClick = onOpenHomePicker
    )

    ActionCard(
        icon = Icons.Rounded.GpsFixed,
        title = "GPS Location Permission",
        subtitle = if (locationGranted) "Granted — Speedometer active" else "Enable for live GPS speed mode",
        buttonLabel = if (locationGranted) "Granted" else "Grant",
        highlight = !locationGranted,
        onClick = onRequestLocation
    )

    ActionCard(
        icon = Icons.Rounded.MusicNote,
        title = "Live Music / Track Info Access",
        subtitle = if (mediaAccessGranted) "Granted — Shows Spotify, YT Music & BT tracks" else "Enable Notification Access for song names",
        buttonLabel = if (mediaAccessGranted) "Manage" else "Enable",
        highlight = !mediaAccessGranted,
        onClick = onOpenMediaAccess
    )

    ActionCard(
        icon = Icons.Rounded.RecordVoiceOver,
        title = "Android TTS Engine (Optional)",
        subtitle = "Only needed if using Custom Text mode instead of Studio MP3 packs",
        buttonLabel = "Open TTS",
        highlight = false,
        onClick = onOpenTtsSettings
    )

    SettingsCard {
        Text("Purana Launcher Band Kaise Karein (Car Screen Guide)", color = colors.accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "1) Upar 'Choose' button tap karke DriveDeck ko 'Always' select karein.\n" +
                "2) Agar purana launcher phir bhi aaye (TS7/TS10/FY Android stereos):\n" +
                "   • Android Settings → Apps → Default Apps → Home App → DriveDeck.\n" +
                "   • Ya Car Settings → Factory / Launcher → purane Launcher ko off/replace karein.",
            color = colors.textSecondary,
            fontSize = 11.sp,
            lineHeight = 16.sp
        )
    }
}

@Composable
private fun SectionHeader(title: String, subtitle: String) {
    val colors = LocalDriveDeckColors.current
    Column {
        Text(title, color = colors.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(2.dp))
        Text(subtitle, color = colors.textMuted, fontSize = 13.sp)
    }
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    val colors = LocalDriveDeckColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.cardBg)
            .border(1.dp, colors.cardBorder, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        content()
    }
}

@Composable
private fun SliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    onValueChange: (Float) -> Unit
) {
    val colors = LocalDriveDeckColors.current
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(valueText, color = colors.accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = colors.accent,
                activeTrackColor = colors.accent,
                inactiveTrackColor = colors.trackBg
            )
        )
    }
}

@Composable
private fun ActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    buttonLabel: String,
    highlight: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalDriveDeckColors.current
    SettingsCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = colors.accent)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(title, color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(subtitle, color = colors.textMuted, fontSize = 12.sp)
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (highlight) colors.accent else colors.trackBg,
                    contentColor = if (highlight) Color(0xFF171109) else colors.textPrimary
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(buttonLabel, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = LocalDriveDeckColors.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, color = colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = colors.textMuted, fontSize = 11.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = colors.accent)
        )
    }
}

@Composable
private fun OnlineStudioVoiceCard(
    settings: LauncherSettings,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onPlayGenerated: () -> Unit
) {
    val colors = LocalDriveDeckColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var customText by remember { mutableStateOf(settings.voiceMessage) }
    var apiKeyVisible by remember { mutableStateOf(false) }
    var isGenerating by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var statusIsError by remember { mutableStateOf(false) }

    val provider = settings.studioVoiceProvider
    val voiceList = if (provider == StudioVoiceProvider.AZURE) {
        OnlineVoiceGenerator.AZURE_VOICES
    } else {
        OnlineVoiceGenerator.GEMINI_VOICES
    }
    val activeVoice = if (voiceList.any { it.first == settings.studioVoiceName }) {
        settings.studioVoiceName
    } else {
        provider.defaultVoice
    }

    SettingsCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "Create Custom Studio Message (Online)",
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = "Internet sirf 1 baar banate waqt chahiye — phir car start par 100% offline bajega!",
                    color = colors.textMuted,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Provider Selector: Azure (exact same VMS voice) vs Gemini 3.8 TTS
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StudioVoiceProvider.entries.forEach { p ->
                val selected = provider == p
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) colors.accent.copy(alpha = 0.16f) else colors.trackBg.copy(alpha = 0.5f))
                        .border(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) colors.accent else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            onUpdateSettings {
                                it.copy(studioVoiceProvider = p, studioVoiceName = p.defaultVoice)
                            }
                            statusMessage = null
                        }
                        .padding(horizontal = 10.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = if (p == StudioVoiceProvider.AZURE) "Azure (Same Voice)" else "Gemini 3.8 Voice",
                        color = if (selected) colors.accent else colors.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Text(
                        text = p.subtitle,
                        color = colors.textMuted,
                        fontSize = 10.sp,
                        lineHeight = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Custom Message Input
        OutlinedTextField(
            value = customText,
            onValueChange = { customText = it },
            label = { Text("Apna custom car welcome message likhein", fontSize = 11.sp) },
            placeholder = { Text("Welcome to Ertiga, your dream car...", fontSize = 12.sp) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
            maxLines = 4,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = colors.textPrimary,
                unfocusedTextColor = colors.textPrimary,
                focusedBorderColor = colors.accent,
                unfocusedBorderColor = colors.cardBorder,
                focusedLabelColor = colors.accent,
                unfocusedLabelColor = colors.textMuted
            )
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Quick Car Name Replace Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("Swift Dzire", "Ertiga", "Aura", "Scorpio", "Fortuner", "Thar", "Creta").forEach { carName ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(colors.trackBg.copy(alpha = 0.7f))
                        .border(1.dp, colors.cardBorder, RoundedCornerShape(50))
                        .clickable {
                            customText = "Welcome to $carName, your dream car. Your car is powerful and elegant, so please drive carefully. Fasten your seat belt and enjoy your journey!"
                        }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(carName, color = colors.accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Voice Picker Chips
        Text("Studio Voice", color = colors.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            voiceList.forEach { (voiceId, label) ->
                val selected = activeVoice == voiceId
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) colors.accent.copy(alpha = 0.2f) else colors.trackBg.copy(alpha = 0.55f))
                        .border(
                            width = 1.dp,
                            color = if (selected) colors.accent else colors.cardBorder,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { onUpdateSettings { it.copy(studioVoiceName = voiceId) } }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = label,
                        color = if (selected) colors.accent else colors.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        // Azure Region selector (only when Azure selected)
        if (provider == StudioVoiceProvider.AZURE) {
            Spacer(modifier = Modifier.height(8.dp))
            Text("Azure Region", color = colors.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OnlineVoiceGenerator.AZURE_REGIONS.forEach { region ->
                    val selected = settings.studioAzureRegion == region
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) colors.accent.copy(alpha = 0.2f) else colors.trackBg.copy(alpha = 0.55f))
                            .border(
                                width = 1.dp,
                                color = if (selected) colors.accent else colors.cardBorder,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { onUpdateSettings { it.copy(studioAzureRegion = region) } }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = region,
                            color = if (selected) colors.accent else colors.textMuted,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // API Key Input (stored only locally on this device!)
        OutlinedTextField(
            value = settings.studioApiKey,
            onValueChange = { k -> onUpdateSettings { it.copy(studioApiKey = k.trim()) } },
            label = {
                Text(
                    if (provider == StudioVoiceProvider.AZURE) "Azure Speech API Key (Free F0 tier supported)"
                    else "Google AI Studio Gemini API Key",
                    fontSize = 11.sp
                )
            },
            placeholder = { Text("Paste API key once (saved locally)", fontSize = 12.sp) },
            singleLine = true,
            visualTransformation = if (apiKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable { apiKeyVisible = !apiKeyVisible },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (apiKeyVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = "Show/Hide Key",
                        tint = colors.textMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = colors.textPrimary,
                unfocusedTextColor = colors.textPrimary,
                focusedBorderColor = colors.accent,
                unfocusedBorderColor = colors.cardBorder,
                focusedLabelColor = colors.accent,
                unfocusedLabelColor = colors.textMuted
            )
        )

        Spacer(modifier = Modifier.height(6.dp))

        ToggleRow(
            title = "Add Scorpio VMS OEM Chime & Cabin Echo",
            subtitle = "Auto-mixes exact 3-note intro chime, warm bass EQ & outro ping",
            checked = settings.studioAddVmsChime,
            onCheckedChange = { enabled -> onUpdateSettings { it.copy(studioAddVmsChime = enabled) } }
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                if (isGenerating) return@Button
                isGenerating = true
                statusMessage = "Studio voice bana rahe hain..."
                statusIsError = false
                scope.launch {
                    val result = OnlineVoiceGenerator.generateCustomWelcome(
                        context = context,
                        provider = provider,
                        apiKey = settings.studioApiKey,
                        text = customText,
                        voiceName = activeVoice,
                        azureRegion = settings.studioAzureRegion,
                        addVmsChime = settings.studioAddVmsChime
                    )
                    isGenerating = false
                    result.onSuccess { gen ->
                        val shortName = "Studio Custom (${gen.providerLabel})"
                        onUpdateSettings {
                            it.copy(
                                voicePack = BuiltInVoicePack.CUSTOM_AUDIO,
                                voiceCustomAudioUri = Uri.fromFile(gen.file).toString(),
                                voiceCustomAudioName = shortName,
                                voiceMessage = customText.trim()
                            )
                        }
                        statusIsError = false
                        statusMessage = "Ready! (${String.format("%.1f", gen.durationSec)}s) Offline saved & active."
                        onPlayGenerated()
                    }.onFailure { err ->
                        statusIsError = true
                        statusMessage = err.message ?: "Voice generate nahi ho paya."
                    }
                }
            },
            enabled = !isGenerating,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.accent,
                contentColor = Color(0xFF171109)
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(46.dp)
        ) {
            if (isGenerating) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = Color(0xFF171109),
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Generating Studio Audio...", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            } else {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Generate Studio Voice & Set Welcome", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        if (!statusMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = statusMessage!!,
                color = if (statusIsError) colors.danger else colors.success,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

