package com.drivedeck.launcher.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.OndemandVideo
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.WbCloudy
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drivedeck.launcher.data.AppInfo
import com.drivedeck.launcher.data.BuiltInVoicePack
import com.drivedeck.launcher.data.LauncherSettings
import com.drivedeck.launcher.data.WallpaperPreset
import com.drivedeck.launcher.service.GpsState
import com.drivedeck.launcher.service.MediaUiState
import com.drivedeck.launcher.service.TtsStatus
import com.drivedeck.launcher.ui.components.CarGaugeHeroCard
import com.drivedeck.launcher.ui.components.EditVehicleStatsDialog
import com.drivedeck.launcher.ui.theme.LocalDriveDeckColors
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    settings: LauncherSettings,
    gpsState: GpsState,
    tripMeters: Float,
    maxSpeedKmh: Float,
    mediaState: MediaUiState,
    isMuted: Boolean,
    isRefreshingWeather: Boolean,
    installedApps: List<AppInfo>,
    ttsStatus: TtsStatus,
    isSpeaking: Boolean,
    voiceLastError: String?,
    previewResolvedText: String,
    showDrawer: Boolean,
    showSettings: Boolean,
    showEditStats: Boolean,
    initialSettingsTab: SettingsTab,
    onSetShowDrawer: (Boolean) -> Unit,
    onOpenSettings: (SettingsTab) -> Unit,
    onCloseSettings: () -> Unit,
    onSetShowEditStats: (Boolean) -> Unit,
    onSaveVehicleStats: (Long, Long, String, String) -> Unit,
    onRefreshWeatherNow: () -> Unit,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onLaunchApp: (AppInfo) -> Unit,
    onTogglePin: (String) -> Unit,
    onRefreshApps: () -> Unit,
    onOpenNavigation: () -> Unit,
    onNavigateToDestination: (String) -> Unit,
    onVoiceSearch: () -> Unit,
    onOpenVideos: () -> Unit,
    onOpenMusicApp: () -> Unit,
    onOpenPhone: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onToggleLightMode: () -> Unit,
    onToggleMute: () -> Unit,
    onVolumeDown: () -> Unit,
    onVolumeUp: () -> Unit,
    onPlayVoicePack: () -> Unit,
    onPreviewBuiltInPack: (BuiltInVoicePack) -> Unit,
    onTestVoice: (String?) -> Unit,
    onStopVoice: () -> Unit,
    onPickCustomAudio: () -> Unit,
    onClearCustomAudio: () -> Unit,
    onPickCustomWallpaper: () -> Unit,
    onResetTrip: () -> Unit,
    onRequestLocation: () -> Unit,
    onOpenHomePicker: () -> Unit,
    onOpenMediaAccess: () -> Unit,
    onOpenTtsSettings: () -> Unit,
    onToggleWakeService: (Boolean) -> Unit,
    onMediaPrev: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit
) {
    val colors = LocalDriveDeckColors.current
    val context = LocalContext.current

    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(1000L)
        }
    }
    val timeText = remember(now, settings.use24HourClock) {
        SimpleDateFormat(if (settings.use24HourClock) "HH:mm" else "h:mm a", Locale.getDefault()).format(now)
    }
    val dateText = remember(now) {
        SimpleDateFormat("EEE, d MMMM", Locale.getDefault()).format(now)
    }

    val ambient = rememberInfiniteTransition(label = "cockpitAmbient")
    val navArrowBreath by ambient.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "navArrow"
    )
    val eq1 by ambient.animateFloat(0.28f, 1.0f, infiniteRepeatable(tween(420), RepeatMode.Reverse), label = "eq1")
    val eq2 by ambient.animateFloat(0.45f, 0.95f, infiniteRepeatable(tween(340), RepeatMode.Reverse), label = "eq2")
    val eq3 by ambient.animateFloat(0.22f, 0.88f, infiniteRepeatable(tween(510), RepeatMode.Reverse), label = "eq3")
    val eq4 by ambient.animateFloat(0.38f, 1.0f, infiniteRepeatable(tween(390), RepeatMode.Reverse), label = "eq4")
    val voicePulse by ambient.animateFloat(0.92f, 1.14f, infiniteRepeatable(tween(480), RepeatMode.Reverse), label = "vp")

    // Dynamic AQI bar color
    val aqiColor = when {
        settings.aqiValue <= 50 -> Color(0xFF4ADE80)
        settings.aqiValue <= 100 -> Color(0xFF9BE15D)
        settings.aqiValue <= 150 -> Color(0xFFF59E0B)
        else -> Color(0xFFEF4444)
    }

    // Dynamic Weather icon
    val weatherIcon = when (settings.weatherCode) {
        0 -> Icons.Outlined.WbSunny
        in 51..67, in 80..82 -> Icons.Rounded.WaterDrop
        in 95..99 -> Icons.Rounded.Thunderstorm
        else -> Icons.Outlined.WbCloudy
    }

    // Real date-based Insurance & PUC countdowns
    val insDays = remember(settings.insuranceExpiryMs) { LauncherSettings.daysRemaining(settings.insuranceExpiryMs) }
    val pucDays = remember(settings.pucExpiryMs) { LauncherSettings.daysRemaining(settings.pucExpiryMs) }
    val minReminderDays = minOf(insDays, pucDays)
    val reminderColor = when {
        minReminderDays <= 15 -> colors.danger
        minReminderDays <= 30 -> colors.warning
        else -> colors.textSecondary
    }
    val reminderText = "Ins: ${if (insDays < 0) "Exp" else "${insDays}d"}  •  PUC: ${if (pucDays < 0) "Exp" else "${pucDays}d"}"

    val customWallpaperBitmap: ImageBitmap? = remember(settings.customWallpaperUri, settings.wallpaperPreset) {
        if (settings.wallpaperPreset == WallpaperPreset.CUSTOM && !settings.customWallpaperUri.isNullOrBlank()) {
            runCatching {
                context.contentResolver.openInputStream(Uri.parse(settings.customWallpaperUri))?.use { stream ->
                    BitmapFactory.decodeStream(stream)?.asImageBitmap()
                }
            }.getOrNull()
        } else null
    }

    val dimAlpha = settings.effectiveDimAlpha()

    Box(modifier = Modifier.fillMaxSize()) {
        // Obsidian Luxury Background
        if (customWallpaperBitmap != null) {
            Image(
                bitmap = customWallpaperBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(if (colors.isDark) Color(0xAA0A0606) else Color(0x88ECE6DF))
            )
        } else if (colors.isDark) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(settings.wallpaperPreset.glowHex).copy(alpha = 0.25f),
                                Color(settings.wallpaperPreset.bottomHex),
                                Color(settings.wallpaperPreset.topHex)
                            ),
                            radius = 1200f
                        )
                    )
            )
        } else {
            Box(modifier = Modifier.fillMaxSize().background(colors.bgOuter))
        }

        // Clean 3-Column Luxury Bento Grid
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // ================= LEFT COLUMN: SWIFT DZIRE + SPINNING WHEELS + LIVE GPS =================
            CarGaugeHeroCard(
                settings = settings,
                gpsState = gpsState,
                tripMeters = tripMeters,
                maxSpeedKmh = maxSpeedKmh,
                onRequestLocation = onRequestLocation,
                onResetTrip = onResetTrip,
                modifier = Modifier.weight(0.365f).fillMaxHeight()
            )

            // ================= CENTER COLUMN =================
            Column(
                modifier = Modifier.weight(0.33f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 1) Map Card with Voice Search Mic + Pulsing Gold Arrow + Work | Home
                Column(
                    modifier = Modifier
                        .weight(1.45f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.cardBg)
                        .border(1.dp, colors.cardBorder, RoundedCornerShape(18.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clickable(onClick = onOpenNavigation)
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.Center) {
                            Text("Map", color = colors.textPrimary, fontSize = 36.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp)
                            Text("Open Google Maps", color = colors.textSecondary, fontSize = 13.sp)
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // One-tap Hands-Free Voice Mic button
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(colors.accent.copy(alpha = 0.14f))
                                    .border(1.dp, colors.accent.copy(alpha = 0.35f), CircleShape)
                                    .clickable(onClick = onVoiceSearch),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Mic,
                                    contentDescription = "Voice search",
                                    tint = colors.accent,
                                    modifier = Modifier.size(21.dp)
                                )
                            }

                            Canvas(
                                modifier = Modifier
                                    .size(42.dp)
                                    .graphicsLayer {
                                        scaleX = navArrowBreath
                                        scaleY = navArrowBreath
                                    }
                            ) {
                                val w = size.width
                                val h = size.height
                                val path = Path().apply {
                                    moveTo(w * 0.50f, h * 0.08f)
                                    lineTo(w * 0.90f, h * 0.88f)
                                    lineTo(w * 0.50f, h * 0.72f)
                                    lineTo(w * 0.10f, h * 0.88f)
                                    close()
                                }
                                drawPath(path = path, color = colors.accent)
                            }
                        }
                    }

                    HorizontalDivider(color = colors.divider, thickness = 1.dp)

                    Row(modifier = Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.weight(1f).fillMaxHeight().clickable { onNavigateToDestination(settings.workDestination) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Work", color = colors.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.Medium)
                        }
                        VerticalDivider(color = colors.divider, thickness = 1.dp, modifier = Modifier.fillMaxHeight())
                        Box(
                            modifier = Modifier.weight(1f).fillMaxHeight().clickable { onNavigateToDestination(settings.homeDestination) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Home", color = colors.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                // 2) LIVE AQI + Weather Split Card (Auto-fetched via Open-Meteo, tap to refresh!)
                Row(
                    modifier = Modifier
                        .weight(0.72f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.cardBg)
                        .border(1.dp, colors.cardBorder, RoundedCornerShape(18.dp))
                        .clickable(onClick = onRefreshWeatherNow),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(modifier = Modifier.weight(1f).fillMaxHeight(), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(6.dp)
                                .fillMaxHeight()
                                .padding(vertical = 8.dp)
                                .clip(RoundedCornerShape(topEnd = 6.dp, bottomEnd = 6.dp))
                                .background(aqiColor)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(verticalArrangement = Arrangement.Center) {
                            Text(settings.aqiValue.toString(), color = colors.textPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp)
                            Text(
                                text = if (isRefreshingWeather) "Updating..." else settings.aqiLabel,
                                color = colors.textSecondary,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                    }

                    VerticalDivider(color = colors.divider, thickness = 1.dp, modifier = Modifier.fillMaxHeight())

                    Row(
                        modifier = Modifier.weight(1f).fillMaxHeight().padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(weatherIcon, contentDescription = "Weather", tint = colors.accent, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(9.dp))
                        Column(verticalArrangement = Arrangement.Center) {
                            Text("${settings.weatherTempC}°", color = colors.textPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp)
                            Text(
                                text = if (settings.weatherIsLive) "${settings.weatherCondition} • Live" else settings.weatherCondition,
                                color = colors.textSecondary,
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                        }
                    }
                }

                // 3) Live Clock, Date & SINGLE Welcome Voice Replay Button
                Row(
                    modifier = Modifier
                        .weight(0.76f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.cardBg)
                        .border(1.dp, colors.cardBorder, RoundedCornerShape(18.dp))
                        .clickable(onClick = onPlayVoicePack)
                        .padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.Center) {
                        Text(timeText, color = colors.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        Text(
                            text = if (isSpeaking) "Playing welcome voice..." else dateText,
                            color = if (isSpeaking) colors.accent else colors.textSecondary,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                val s = if (isSpeaking) voicePulse else 1f
                                scaleX = s
                                scaleY = s
                            }
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(colors.accent.copy(alpha = if (isSpeaking) 0.28f else 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Rounded.GraphicEq else Icons.Rounded.RecordVoiceOver,
                            contentDescription = "Replay welcome voice",
                            tint = colors.accent,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }

                // 4) Real Date-Based Insurance + PUC Countdown Reminder Card
                Row(
                    modifier = Modifier
                        .weight(0.76f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.cardBg)
                        .border(
                            width = if (minReminderDays <= 15) 1.2.dp else 1.dp,
                            color = if (minReminderDays <= 15) colors.danger.copy(alpha = 0.65f) else colors.cardBorder,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clickable { onSetShowEditStats(true) }
                        .padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                        Text("Insurance & PUC", color = colors.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                        Text(reminderText, color = reminderColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                    Icon(
                        imageVector = Icons.Outlined.Description,
                        contentDescription = "Reminders",
                        tint = if (minReminderDays <= 15) colors.danger else colors.accent,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            // ================= RIGHT COLUMN: MUSIC / - MUTE + / 6-TILE GRID =================
            Column(
                modifier = Modifier.weight(0.305f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 1) Music Player Card (+ animated equalizer bars)
                Column(
                    modifier = Modifier
                        .weight(1.38f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.cardBg)
                        .border(1.dp, colors.cardBorder, RoundedCornerShape(18.dp))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = {
                                if (!mediaState.notificationAccessGranted) onOpenMediaAccess()
                                else onOpenMusicApp()
                            }),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (mediaState.hasActiveSession) mediaState.title else "Evening Drive",
                                color = colors.textPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = when {
                                    mediaState.hasActiveSession -> "Playing in ${mediaState.sourceAppLabel}"
                                    !mediaState.notificationAccessGranted -> "Tap for live track info"
                                    else -> "Ready in Music player"
                                },
                                color = colors.textSecondary,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.Bottom,
                            modifier = Modifier.height(20.dp).padding(start = 8.dp)
                        ) {
                            val bars = if (mediaState.isPlaying) listOf(eq1, eq2, eq3, eq4) else listOf(0.22f, 0.34f, 0.20f, 0.28f)
                            bars.forEach { frac ->
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height((20f * frac).dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(colors.accent.copy(alpha = if (mediaState.isPlaying) 0.9f else 0.35f))
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = "Previous",
                            tint = colors.accent,
                            modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).clickable(onClick = onMediaPrev).padding(2.dp)
                        )
                        Icon(
                            imageVector = if (mediaState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (mediaState.isPlaying) "Pause" else "Play",
                            tint = colors.accent,
                            modifier = Modifier.size(54.dp).clip(RoundedCornerShape(14.dp)).clickable(onClick = onMediaPlayPause).padding(2.dp)
                        )
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Next",
                            tint = colors.accent,
                            modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).clickable(onClick = onMediaNext).padding(2.dp)
                        )
                    }
                }

                // 2) Smart - | Mute | + Volume Control Strip!
                Row(
                    modifier = Modifier
                        .weight(0.68f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (isMuted) colors.rubyGauge.copy(alpha = 0.22f) else colors.cardBg)
                        .border(
                            width = 1.dp,
                            color = if (isMuted) colors.rubyGauge.copy(alpha = 0.65f) else colors.cardBorder,
                            shape = RoundedCornerShape(18.dp)
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.weight(0.28f).fillMaxHeight().clickable(onClick = onVolumeDown),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Volume down", tint = colors.accent, modifier = Modifier.size(26.dp))
                    }
                    VerticalDivider(color = colors.divider, thickness = 1.dp, modifier = Modifier.fillMaxHeight(0.65f))
                    Row(
                        modifier = Modifier.weight(0.44f).fillMaxHeight().clickable(onClick = onToggleMute),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Mute toggle",
                            tint = if (isMuted) colors.rubyGauge else colors.textPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isMuted) "Muted" else "Mute",
                            color = colors.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    VerticalDivider(color = colors.divider, thickness = 1.dp, modifier = Modifier.fillMaxHeight(0.65f))
                    Box(
                        modifier = Modifier.weight(0.28f).fillMaxHeight().clickable(onClick = onVolumeUp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Volume up", tint = colors.accent, modifier = Modifier.size(26.dp))
                    }
                }

                // 3) 6-Tile Quick Grid
                Column(
                    modifier = Modifier
                        .weight(1.62f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.cardBg)
                        .border(1.dp, colors.cardBorder, RoundedCornerShape(18.dp))
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    Row(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        QuickTile(Icons.Outlined.OndemandVideo, "Videos", onOpenVideos, Modifier.weight(1f))
                        QuickTile(Icons.Outlined.MusicNote, "Music", onOpenMusicApp, Modifier.weight(1f))
                        QuickTile(Icons.Outlined.Phone, "Phone", onOpenPhone, Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        QuickTile(Icons.Rounded.Bluetooth, "Bluetooth", onOpenBluetooth, Modifier.weight(1f))
                        QuickTile(
                            Icons.Outlined.LightMode,
                            if (colors.isDark) (if (dimAlpha > 0.1f) "Dimmed" else "Light") else "Night",
                            onToggleLightMode,
                            Modifier.weight(1f)
                        )
                        QuickTile(Icons.Outlined.GridView, "All apps", { onSetShowDrawer(true) }, Modifier.weight(1f))
                    }
                }
            }
        }

        // Non-blocking Night Dimmer Overlay for comfortable highway night driving!
        if (dimAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF060403).copy(alpha = dimAlpha))
            )
        }

        // Edit Reminders & Destinations Dialog
        if (showEditStats) {
            EditVehicleStatsDialog(
                settings = settings,
                onSave = onSaveVehicleStats,
                onRefreshWeatherNow = onRefreshWeatherNow,
                onDismiss = { onSetShowEditStats(false) }
            )
        }

        // App Drawer Overlay
        AnimatedVisibility(visible = showDrawer, enter = fadeIn(), exit = fadeOut()) {
            AppDrawerOverlay(
                apps = installedApps,
                pinnedPackages = settings.pinnedApps,
                onLaunchApp = onLaunchApp,
                onTogglePin = onTogglePin,
                onRefreshApps = onRefreshApps,
                onOpenVoiceSettings = {
                    onSetShowDrawer(false)
                    onOpenSettings(SettingsTab.VOICE_PACK)
                },
                onDismiss = { onSetShowDrawer(false) }
            )
        }

        // Settings Overlay
        AnimatedVisibility(visible = showSettings, enter = fadeIn(), exit = fadeOut()) {
            SettingsOverlay(
                initialTab = initialSettingsTab,
                settings = settings,
                ttsStatus = ttsStatus,
                isSpeaking = isSpeaking,
                voiceLastError = voiceLastError,
                previewResolvedText = previewResolvedText,
                mediaAccessGranted = mediaState.notificationAccessGranted,
                locationGranted = gpsState.permissionGranted,
                onUpdateSettings = onUpdateSettings,
                onPreviewBuiltInPack = onPreviewBuiltInPack,
                onTestVoice = onTestVoice,
                onStopVoice = onStopVoice,
                onPickCustomAudio = onPickCustomAudio,
                onClearCustomAudio = onClearCustomAudio,
                onPickCustomWallpaper = onPickCustomWallpaper,
                onResetTrip = onResetTrip,
                onOpenHomePicker = onOpenHomePicker,
                onRequestLocation = onRequestLocation,
                onOpenMediaAccess = onOpenMediaAccess,
                onOpenTtsSettings = onOpenTtsSettings,
                onToggleWakeService = onToggleWakeService,
                onDismiss = onCloseSettings
            )
        }
    }
}

@Composable
private fun QuickTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalDriveDeckColors.current
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = label, tint = colors.accent, modifier = Modifier.size(28.dp))
        Spacer(modifier = Modifier.height(6.dp))
        Text(label, color = colors.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}
