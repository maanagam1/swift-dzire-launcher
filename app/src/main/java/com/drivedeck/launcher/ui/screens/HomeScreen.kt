package com.drivedeck.launcher.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.OndemandVideo
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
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
import com.drivedeck.launcher.data.ThemeMode
import com.drivedeck.launcher.data.WallpaperPreset
import com.drivedeck.launcher.service.GpsState
import com.drivedeck.launcher.service.MediaUiState
import com.drivedeck.launcher.service.TtsStatus
import com.drivedeck.launcher.ui.components.CarGaugeHeroCard
import com.drivedeck.launcher.ui.components.EditVehicleStatsDialog
import com.drivedeck.launcher.ui.components.LogFuelDialog
import com.drivedeck.launcher.ui.theme.LocalDriveDeckColors

@Composable
fun HomeScreen(
    settings: LauncherSettings,
    gpsState: GpsState,
    mediaState: MediaUiState,
    isMuted: Boolean,
    installedApps: List<AppInfo>,
    ttsStatus: TtsStatus,
    isSpeaking: Boolean,
    voiceLastError: String?,
    previewResolvedText: String,
    showDrawer: Boolean,
    showSettings: Boolean,
    showLogFuel: Boolean,
    showEditStats: Boolean,
    initialSettingsTab: SettingsTab,
    onSetShowDrawer: (Boolean) -> Unit,
    onOpenSettings: (SettingsTab) -> Unit,
    onCloseSettings: () -> Unit,
    onSetShowLogFuel: (Boolean) -> Unit,
    onSetShowEditStats: (Boolean) -> Unit,
    onLogFuelFill: (Float, Int, Int, String) -> Unit,
    onSaveVehicleStats: (Int, Float, Int, Int, String, String, String) -> Unit,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onLaunchApp: (AppInfo) -> Unit,
    onTogglePin: (String) -> Unit,
    onRefreshApps: () -> Unit,
    onOpenNavigation: () -> Unit,
    onNavigateToDestination: (String) -> Unit,
    onOpenVideos: () -> Unit,
    onOpenMusicApp: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onToggleLightMode: () -> Unit,
    onToggleMute: () -> Unit,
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

    val customWallpaperBitmap: ImageBitmap? = remember(settings.customWallpaperUri, settings.wallpaperPreset) {
        if (settings.wallpaperPreset == WallpaperPreset.CUSTOM && !settings.customWallpaperUri.isNullOrBlank()) {
            runCatching {
                context.contentResolver.openInputStream(Uri.parse(settings.customWallpaperUri))?.use { stream ->
                    BitmapFactory.decodeStream(stream)?.asImageBitmap()
                }
            }.getOrNull()
        } else null
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Obsidian Luxury Background (matches reference bezel aesthetic)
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
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.bgOuter)
            )
        }

        // Exact 3-Column Luxury Bento Grid from Reference Screenshot
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // ================= LEFT COLUMN: SWIFT DZIRE + DOTTED GAUGE HERO =================
            CarGaugeHeroCard(
                settings = settings,
                gpsState = gpsState,
                isSpeaking = isSpeaking,
                onToggleGaugeMode = { onUpdateSettings { it.copy(gaugeShowSpeed = !it.gaugeShowSpeed) } },
                onEditStats = { onSetShowEditStats(true) },
                onPlayVoicePack = onPlayVoicePack,
                modifier = Modifier
                    .weight(0.365f)
                    .fillMaxHeight()
            )

            // ================= CENTER COLUMN: MAP / AQI+WEATHER / LOG FUEL / INSURANCE =================
            Column(
                modifier = Modifier
                    .weight(0.33f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 1) Map Card with Work | Home split bottom bar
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
                            Text(
                                text = "Map",
                                color = colors.textPrimary,
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.5).sp
                            )
                            Text(
                                text = "Open Google Maps",
                                color = colors.textSecondary,
                                fontSize = 13.sp
                            )
                        }

                        // Crisp Champagne Gold Navigation Arrow matching reference
                        Canvas(modifier = Modifier.size(46.dp)) {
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

                    HorizontalDivider(color = colors.divider, thickness = 1.dp)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable { onNavigateToDestination(settings.workDestination) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Work",
                                color = colors.textPrimary,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        VerticalDivider(color = colors.divider, thickness = 1.dp, modifier = Modifier.fillMaxHeight())
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable { onNavigateToDestination(settings.homeDestination) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Home",
                                color = colors.textPrimary,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // 2) AQI + Weather Split Card
                Row(
                    modifier = Modifier
                        .weight(0.72f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.cardBg)
                        .border(1.dp, colors.cardBorder, RoundedCornerShape(18.dp))
                        .clickable { onSetShowEditStats(true) },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left AQI with Lime Vertical Bar
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(6.dp)
                                .fillMaxHeight()
                                .padding(vertical = 8.dp)
                                .clip(RoundedCornerShape(topEnd = 6.dp, bottomEnd = 6.dp))
                                .background(colors.aqiGreen)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(verticalArrangement = Arrangement.Center) {
                            Text(
                                text = settings.aqiValue.toString(),
                                color = colors.textPrimary,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 28.sp
                            )
                            Text(
                                text = settings.aqiLabel,
                                color = colors.textSecondary,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                    }

                    VerticalDivider(color = colors.divider, thickness = 1.dp, modifier = Modifier.fillMaxHeight())

                    // Right Weather with Gold Sun Icon
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WbSunny,
                            contentDescription = "Weather",
                            tint = colors.accent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(verticalArrangement = Arrangement.Center) {
                            Text(
                                text = "${settings.weatherTempC}°",
                                color = colors.textPrimary,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 28.sp
                            )
                            Text(
                                text = settings.weatherCondition,
                                color = colors.textSecondary,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                    }
                }

                // 3) Log fuel Card
                InfoActionCard(
                    title = "Log fuel",
                    subtitle = settings.lastFuelLabel,
                    subtitleColor = colors.textSecondary,
                    icon = Icons.Outlined.LocalGasStation,
                    onClick = { onSetShowLogFuel(true) },
                    modifier = Modifier
                        .weight(0.76f)
                        .fillMaxWidth()
                )

                // 4) Insurance Card
                InfoActionCard(
                    title = "Insurance",
                    subtitle = settings.insuranceLabel,
                    subtitleColor = colors.warning,
                    icon = Icons.Outlined.Description,
                    onClick = { onSetShowEditStats(true) },
                    modifier = Modifier
                        .weight(0.76f)
                        .fillMaxWidth()
                )
            }

            // ================= RIGHT COLUMN: MUSIC / MUTE / 6-TILE QUICK GRID =================
            Column(
                modifier = Modifier
                    .weight(0.305f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 1) Music Player Card (champagne gold controls!)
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
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = {
                                if (!mediaState.notificationAccessGranted) onOpenMediaAccess()
                                else onOpenMusicApp()
                            })
                    ) {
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = "Previous",
                            tint = colors.accent,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onMediaPrev)
                                .padding(2.dp)
                        )
                        Icon(
                            imageVector = if (mediaState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (mediaState.isPlaying) "Pause" else "Play",
                            tint = colors.accent,
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onMediaPlayPause)
                                .padding(2.dp)
                        )
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Next",
                            tint = colors.accent,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onMediaNext)
                                .padding(2.dp)
                        )
                    }
                }

                // 2) Full-Width Mute Toggle Strip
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
                        )
                        .clickable(onClick = onToggleMute),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Mute toggle",
                        tint = if (isMuted) colors.rubyGauge else colors.textPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (isMuted) "Muted" else "Mute",
                        color = colors.textPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                // 3) 6-Tile Quick Actions Grid (Videos, Music, Fuel log / Bluetooth, Light, All apps)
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
                        QuickTile(Icons.Outlined.LocalGasStation, "Fuel log", { onSetShowLogFuel(true) }, Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        QuickTile(Icons.Rounded.Bluetooth, "Bluetooth", onOpenBluetooth, Modifier.weight(1f))
                        QuickTile(
                            Icons.Outlined.LightMode,
                            if (colors.isDark) "Light" else "Night",
                            onToggleLightMode,
                            Modifier.weight(1f)
                        )
                        QuickTile(Icons.Outlined.GridView, "All apps", { onSetShowDrawer(true) }, Modifier.weight(1f))
                    }
                }
            }
        }

        // Fuel Log Modal
        if (showLogFuel) {
            LogFuelDialog(
                fuelLogs = settings.fuelLogs,
                onAddLog = onLogFuelFill,
                onDismiss = { onSetShowLogFuel(false) }
            )
        }

        // Edit Vehicle Stats / Insurance / Destinations Modal
        if (showEditStats) {
            EditVehicleStatsDialog(
                settings = settings,
                onSave = onSaveVehicleStats,
                onDismiss = { onSetShowEditStats(false) }
            )
        }

        // App Drawer Overlay (also has Settings & Voice Pack button right inside header!)
        AnimatedVisibility(
            visible = showDrawer,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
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

        // Settings Overlay (Studio Voice Pack + Theme + GPS + System)
        AnimatedVisibility(
            visible = showSettings,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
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
private fun InfoActionCard(
    title: String,
    subtitle: String,
    subtitleColor: Color,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalDriveDeckColors.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(colors.cardBg)
            .border(1.dp, colors.cardBorder, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
            Text(
                text = title,
                color = colors.textPrimary,
                fontSize = 19.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
            Text(
                text = subtitle,
                color = subtitleColor,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = colors.accent,
            modifier = Modifier.size(28.dp)
        )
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
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = colors.accent,
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            color = colors.textSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}
