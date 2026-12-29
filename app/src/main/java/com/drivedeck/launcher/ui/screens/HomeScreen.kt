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
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material.icons.outlined.Navigation
import androidx.compose.material.icons.outlined.OndemandVideo
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Settings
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
import com.drivedeck.launcher.data.QuickTileAction
import com.drivedeck.launcher.data.QuickTileConfig
import com.drivedeck.launcher.data.WallpaperPreset
import com.drivedeck.launcher.service.ConnectivityUiState
import com.drivedeck.launcher.service.GpsState
import com.drivedeck.launcher.service.MediaUiState
import com.drivedeck.launcher.service.TtsStatus
import com.drivedeck.launcher.ui.components.CarGaugeHeroCard
import com.drivedeck.launcher.ui.components.EditQuickTileDialog
import com.drivedeck.launcher.ui.components.EditVehicleStatsDialog
import com.drivedeck.launcher.ui.components.NightStandbyOverlay
import com.drivedeck.launcher.ui.components.StartupIntroOverlay
import com.drivedeck.launcher.ui.theme.LocalDriveDeckColors
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    settings: LauncherSettings,
    gpsState: GpsState,
    connectivity: ConnectivityUiState,
    scvBoost: Int = 0,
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
    showStandby: Boolean,
    showStartupIntro: Boolean,
    initialSettingsTab: SettingsTab,
    onSetShowDrawer: (Boolean) -> Unit,
    onOpenSettings: (SettingsTab) -> Unit,
    onCloseSettings: () -> Unit,
    onSetShowEditStats: (Boolean) -> Unit,
    onEnterStandby: () -> Unit,
    onExitStandby: () -> Unit,
    onIntroFinished: () -> Unit,
    onPreviewIntro: () -> Unit,
    onOverspeedCrossed: () -> Unit,
    onSaveVehicleStats: (Long, Long, String, String) -> Unit,
    onRefreshWeatherNow: () -> Unit,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onSaveQuickTile: (QuickTileConfig) -> Unit,
    onExecuteQuickTile: (QuickTileConfig) -> Unit,
    onLaunchApp: (AppInfo) -> Unit,
    onTogglePin: (String) -> Unit,
    onRefreshApps: () -> Unit,
    onOpenNavigation: () -> Unit,
    onNavigateToDestination: (String) -> Unit,
    onVoiceSearch: () -> Unit,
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
    var editingTile by remember { mutableStateOf<QuickTileConfig?>(null) }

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
    val navArrowBreath by ambient.animateFloat(0.94f, 1.06f, infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "navArrow")
    val eq1 by ambient.animateFloat(0.22f, 0.92f, infiniteRepeatable(tween(420), RepeatMode.Reverse), label = "eq1")
    val eq2 by ambient.animateFloat(0.38f, 1.00f, infiniteRepeatable(tween(340), RepeatMode.Reverse), label = "eq2")
    val eq3 by ambient.animateFloat(0.18f, 0.85f, infiniteRepeatable(tween(510), RepeatMode.Reverse), label = "eq3")
    val eq4 by ambient.animateFloat(0.34f, 0.96f, infiniteRepeatable(tween(370), RepeatMode.Reverse), label = "eq4")
    val eq5 by ambient.animateFloat(0.26f, 1.00f, infiniteRepeatable(tween(310), RepeatMode.Reverse), label = "eq5")
    val eq6 by ambient.animateFloat(0.42f, 0.90f, infiniteRepeatable(tween(460), RepeatMode.Reverse), label = "eq6")
    val eq7 by ambient.animateFloat(0.20f, 0.94f, infiniteRepeatable(tween(395), RepeatMode.Reverse), label = "eq7")
    val eq8 by ambient.animateFloat(0.30f, 0.88f, infiniteRepeatable(tween(445), RepeatMode.Reverse), label = "eq8")
    val eq9 by ambient.animateFloat(0.24f, 0.78f, infiniteRepeatable(tween(520), RepeatMode.Reverse), label = "eq9")
    val voicePulse by ambient.animateFloat(0.92f, 1.14f, infiniteRepeatable(tween(480), RepeatMode.Reverse), label = "vp")

    val aqiColor = when {
        settings.aqiValue <= 50 -> Color(0xFF4ADE80)
        settings.aqiValue <= 100 -> Color(0xFF9BE15D)
        settings.aqiValue <= 150 -> Color(0xFFF59E0B)
        else -> Color(0xFFEF4444)
    }
    val weatherIcon = when (settings.weatherCode) {
        0 -> Icons.Outlined.WbSunny
        in 51..67, in 80..82 -> Icons.Rounded.WaterDrop
        in 95..99 -> Icons.Rounded.Thunderstorm
        else -> Icons.Outlined.WbCloudy
    }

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

    val appsByPkg = remember(installedApps) { installedApps.associateBy { it.packageName } }
    val tiles = remember(settings.quickTiles) {
        val list = settings.quickTiles.sortedBy { it.slot }
        if (list.size == 6) list else LauncherSettings.defaultQuickTiles()
    }
    val dimAlpha = settings.effectiveDimAlpha()

    Box(modifier = Modifier.fillMaxSize()) {
        // Vivid full-brightness Obsidian background
        if (customWallpaperBitmap != null) {
            Image(
                bitmap = customWallpaperBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(modifier = Modifier.fillMaxSize().background(if (colors.isDark) Color(0x880D0909) else Color(0x66F4EFE9)))
        } else if (colors.isDark) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(settings.wallpaperPreset.glowHex).copy(alpha = 0.28f),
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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 4.dp)
        ) {
        Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // LEFT COLUMN: Edited Family Swift Dzire + 0-80 Y/G/R Arc + Live GPS
            CarGaugeHeroCard(
                settings = settings,
                gpsState = gpsState,
                connectivity = connectivity,
                tripMeters = tripMeters,
                maxSpeedKmh = maxSpeedKmh,
                onRequestLocation = onRequestLocation,
                onResetTrip = onResetTrip,
                onEnterStandby = onEnterStandby,
                onOverspeedCrossed = onOverspeedCrossed,
                modifier = Modifier.weight(0.365f).fillMaxHeight()
            )

            // CENTER COLUMN
            Column(modifier = Modifier.weight(0.33f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // 1) Map Card (with live GPS Area / City Name + Elevation!)
                Column(
                    modifier = Modifier
                        .weight(1.42f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.cardBg)
                        .border(1.dp, colors.cardBorder, RoundedCornerShape(18.dp))
                ) {
                    Row(
                        modifier = Modifier.weight(1f).fillMaxWidth().clickable(onClick = onOpenNavigation).padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp), verticalArrangement = Arrangement.Center) {
                            Text("Map", color = colors.textPrimary, fontSize = 32.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp)
                            val locText = gpsState.locationSummary
                            Text(
                                text = if (locText.isNotBlank()) locText else "Open Google Maps",
                                color = if (locText.isNotBlank()) colors.accent else colors.textSecondary,
                                fontSize = 11.5.sp,
                                fontWeight = if (locText.isNotBlank()) FontWeight.Medium else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(colors.accent.copy(alpha = 0.16f))
                                    .border(1.dp, colors.accent.copy(alpha = 0.4f), CircleShape)
                                    .clickable(onClick = onVoiceSearch),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Mic, contentDescription = "Voice search", tint = colors.accent, modifier = Modifier.size(20.dp))
                            }
                            Canvas(
                                modifier = Modifier.size(38.dp).graphicsLayer {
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
                    Row(modifier = Modifier.fillMaxWidth().height(44.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.weight(1f).fillMaxHeight().clickable { onNavigateToDestination(settings.workDestination) }, contentAlignment = Alignment.Center) {
                            Text("Work", color = colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                        }
                        VerticalDivider(color = colors.divider, thickness = 1.dp, modifier = Modifier.fillMaxHeight())
                        Box(modifier = Modifier.weight(1f).fillMaxHeight().clickable { onNavigateToDestination(settings.homeDestination) }, contentAlignment = Alignment.Center) {
                            Text("Home", color = colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                // 2) Live AQI + Weather Split Card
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
                            modifier = Modifier.width(6.dp).fillMaxHeight().padding(vertical = 8.dp)
                                .clip(RoundedCornerShape(topEnd = 6.dp, bottomEnd = 6.dp)).background(aqiColor)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(verticalArrangement = Arrangement.Center) {
                            Text(settings.aqiValue.toString(), color = colors.textPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold, lineHeight = 26.sp)
                            Text(if (isRefreshingWeather) "Updating..." else settings.aqiLabel, color = colors.textSecondary, fontSize = 10.sp, maxLines = 1)
                        }
                    }
                    VerticalDivider(color = colors.divider, thickness = 1.dp, modifier = Modifier.fillMaxHeight())
                    Row(modifier = Modifier.weight(1f).fillMaxHeight().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        Icon(weatherIcon, contentDescription = "Weather", tint = colors.accent, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(verticalArrangement = Arrangement.Center) {
                            Text("${settings.weatherTempC}°", color = colors.textPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold, lineHeight = 26.sp)
                            Text(if (settings.weatherIsLive) "${settings.weatherCondition} • Live" else settings.weatherCondition, color = colors.textSecondary, fontSize = 10.sp, maxLines = 1)
                        }
                    }
                }

                // 3) Live Clock + Voice Replay Card
                Row(
                    modifier = Modifier
                        .weight(0.76f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.cardBg)
                        .border(1.dp, colors.cardBorder, RoundedCornerShape(18.dp))
                        .clickable(onClick = onPlayVoicePack)
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.Center) {
                        Text(timeText, color = colors.textPrimary, fontSize = 21.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        Text(if (isSpeaking) "Playing welcome voice..." else dateText, color = if (isSpeaking) colors.accent else colors.textSecondary, fontSize = 11.sp, maxLines = 1)
                    }
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                val s = if (isSpeaking) voicePulse else 1f
                                scaleX = s; scaleY = s
                            }
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(colors.accent.copy(alpha = if (isSpeaking) 0.30f else 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Rounded.GraphicEq else Icons.Rounded.RecordVoiceOver,
                            contentDescription = "Replay welcome voice",
                            tint = colors.accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // 4) Insurance & PUC Date Countdown Card
                Row(
                    modifier = Modifier
                        .weight(0.76f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.cardBg)
                        .border(
                            width = if (minReminderDays <= 15) 1.2.dp else 1.dp,
                            color = if (minReminderDays <= 15) colors.danger.copy(alpha = 0.75f) else colors.cardBorder,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clickable { onSetShowEditStats(true) }
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                        Text("Insurance & PUC", color = colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                        Text(reminderText, color = reminderColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                    Icon(Icons.Outlined.Description, contentDescription = "Reminders", tint = if (minReminderDays <= 15) colors.danger else colors.accent, modifier = Modifier.size(24.dp))
                }
            }

            // RIGHT COLUMN
            Column(modifier = Modifier.weight(0.305f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // 1) Music Card
                Column(
                    modifier = Modifier
                        .weight(1.36f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.cardBg)
                        .border(1.dp, colors.cardBorder, RoundedCornerShape(18.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable(onClick = {
                            if (!mediaState.notificationAccessGranted) onOpenMediaAccess()
                            else onExecuteQuickTile(QuickTileConfig(1, "Music", QuickTileAction.MUSIC))
                        }),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (mediaState.hasActiveSession) mediaState.title else "Evening Drive", color = colors.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = when {
                                    mediaState.hasActiveSession -> "Playing in ${mediaState.sourceAppLabel}"
                                    !mediaState.notificationAccessGranted -> "Tap for live track info"
                                    else -> "Ready in Music player"
                                },
                                color = colors.textSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(2.5.dp),
                            verticalAlignment = Alignment.Bottom,
                            modifier = Modifier.height(22.dp).padding(start = 6.dp)
                        ) {
                            val bars = if (mediaState.isPlaying) {
                                listOf(eq1, eq2, eq3, eq4, eq5, eq6, eq7, eq8, eq9)
                            } else {
                                listOf(0.18f, 0.28f, 0.20f, 0.34f, 0.24f, 0.30f, 0.20f, 0.26f, 0.16f)
                            }
                            bars.forEachIndexed { idx, frac ->
                                val barColor = if (mediaState.isPlaying) {
                                    Brush.verticalGradient(
                                        listOf(colors.accent, Color(0xFFD9A648).copy(alpha = 0.72f))
                                    )
                                } else {
                                    Brush.verticalGradient(
                                        listOf(colors.accent.copy(alpha = 0.36f), colors.accent.copy(alpha = 0.18f))
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .width(if (idx == 4) 3.5.dp else 3.dp)
                                        .height((22f * frac).dp.coerceAtLeast(3.dp))
                                        .clip(RoundedCornerShape(50))
                                        .background(barColor)
                                )
                            }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = colors.accent, modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).clickable(onClick = onMediaPrev).padding(2.dp))
                        Icon(if (mediaState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Play/Pause", tint = colors.accent, modifier = Modifier.size(50.dp).clip(RoundedCornerShape(14.dp)).clickable(onClick = onMediaPlayPause).padding(2.dp))
                        Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = colors.accent, modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).clickable(onClick = onMediaNext).padding(2.dp))
                    }
                }

                // 2) Smart - | Mute (with live SCV boost pill!) | + Volume Strip
                Row(
                    modifier = Modifier
                        .weight(0.68f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (isMuted) colors.rubyGauge.copy(alpha = 0.25f) else colors.cardBg)
                        .border(1.dp, if (isMuted) colors.rubyGauge.copy(alpha = 0.7f) else colors.cardBorder, RoundedCornerShape(18.dp)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(0.28f).fillMaxHeight().clickable(onClick = onVolumeDown), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Volume down", tint = colors.accent, modifier = Modifier.size(24.dp))
                    }
                    VerticalDivider(color = colors.divider, thickness = 1.dp, modifier = Modifier.fillMaxHeight(0.65f))
                    Row(modifier = Modifier.weight(0.44f).fillMaxHeight().clickable(onClick = onToggleMute), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        Icon(if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Mute", tint = if (isMuted) colors.rubyGauge else colors.textPrimary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                isMuted -> "Muted"
                                scvBoost > 0 -> "SCV +$scvBoost"
                                else -> "Mute"
                            },
                            color = if (scvBoost > 0 && !isMuted) colors.accent else colors.textPrimary,
                            fontSize = if (scvBoost > 0) 13.5.sp else 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    VerticalDivider(color = colors.divider, thickness = 1.dp, modifier = Modifier.fillMaxHeight(0.65f))
                    Box(modifier = Modifier.weight(0.28f).fillMaxHeight().clickable(onClick = onVolumeUp), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Add, contentDescription = "Volume up", tint = colors.accent, modifier = Modifier.size(24.dp))
                    }
                }

                // 3) EDITABLE 6-Tile Quick Grid (Hold any tile to change app/shortcut!)
                Column(
                    modifier = Modifier
                        .weight(1.66f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.cardBg)
                        .border(1.dp, colors.cardBorder, RoundedCornerShape(18.dp))
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                        tiles.take(3).forEach { tile ->
                            EditableQuickTile(
                                tile = tile,
                                customApp = tile.packageName?.let { appsByPkg[it] },
                                isDark = colors.isDark,
                                isDimmed = dimAlpha > 0.1f,
                                onClick = { onExecuteQuickTile(tile) },
                                onLongClick = { editingTile = tile },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                        tiles.drop(3).take(3).forEach { tile ->
                            EditableQuickTile(
                                tile = tile,
                                customApp = tile.packageName?.let { appsByPkg[it] },
                                isDark = colors.isDark,
                                isDimmed = dimAlpha > 0.1f,
                                onClick = { onExecuteQuickTile(tile) },
                                onLongClick = { editingTile = tile },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Signature luxury footer credit
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 5.dp, bottom = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Made by ❤️ Maan Agam",
                color = colors.accent.copy(alpha = 0.78f),
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp
            )
        }
        }

        // Only dim if user explicitly turned dimmer ON (default 0f = 100% full bright!)
        if (dimAlpha > 0.01f) {
            Box(modifier = Modifier.fillMaxSize().background(Color(0xFF060403).copy(alpha = dimAlpha)))
        }

        // Edit Quick Menu Tile Dialog (triggered by holding any of the 6 tiles!)
        editingTile?.let { tile ->
            EditQuickTileDialog(
                tile = tile,
                installedApps = installedApps,
                onSave = { updated -> onSaveQuickTile(updated) },
                onDismiss = { editingTile = null }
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
                onEditQuickTile = { slot ->
                    onCloseSettings()
                    editingTile = tiles.firstOrNull { it.slot == slot }
                },
                onPreviewIntro = onPreviewIntro,
                onDismiss = onCloseSettings
            )
        }

        // Minimal Night Standby Mode (Pure OLED Black Clock + Live Speedometer)
        AnimatedVisibility(visible = showStandby, enter = fadeIn(), exit = fadeOut()) {
            val spDisplay = (gpsState.speedMs * settings.speedUnit.factor).roundToInt()
            val isOver = settings.overspeedThreshold > 0 && spDisplay >= settings.overspeedThreshold
            NightStandbyOverlay(
                speedDisplay = spDisplay,
                speedUnitLabel = settings.speedUnit.label,
                use24HourClock = settings.use24HourClock,
                accentColor = colors.accent,
                rubyColor = colors.rubyGauge,
                overspeed = isOver,
                onWake = onExitStandby
            )
        }

        // Cinematic Startup Intro Overlay (synced with welcome voice + SFX!)
        if (showStartupIntro) {
            StartupIntroOverlay(
                carBrand = settings.carBrand,
                onFinished = onIntroFinished
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun EditableQuickTile(
    tile: QuickTileConfig,
    customApp: AppInfo?,
    isDark: Boolean,
    isDimmed: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalDriveDeckColors.current
    val displayLabel = if (tile.action == QuickTileAction.LIGHT) {
        if (isDark) (if (isDimmed) "Dimmed" else "Light") else "Night"
    } else tile.label

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (tile.action == QuickTileAction.CUSTOM_APP && customApp?.icon != null) {
            Image(
                bitmap = customApp.icon,
                contentDescription = displayLabel,
                modifier = Modifier.size(30.dp).clip(RoundedCornerShape(8.dp))
            )
        } else {
            val icon: ImageVector = when (tile.action) {
                QuickTileAction.VIDEOS -> Icons.Outlined.OndemandVideo
                QuickTileAction.MUSIC -> Icons.Outlined.MusicNote
                QuickTileAction.PHONE -> Icons.Outlined.Phone
                QuickTileAction.BLUETOOTH -> Icons.Rounded.Bluetooth
                QuickTileAction.LIGHT -> Icons.Outlined.LightMode
                QuickTileAction.ALL_APPS -> Icons.Outlined.GridView
                QuickTileAction.MAPS -> Icons.Outlined.Navigation
                QuickTileAction.VOICE -> Icons.Outlined.RecordVoiceOver
                QuickTileAction.SETTINGS -> Icons.Outlined.Settings
                QuickTileAction.CUSTOM_APP -> Icons.Outlined.GridView
            }
            Icon(icon, contentDescription = displayLabel, tint = colors.accent, modifier = Modifier.size(26.dp))
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(displayLabel, color = colors.textSecondary, fontSize = 10.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
