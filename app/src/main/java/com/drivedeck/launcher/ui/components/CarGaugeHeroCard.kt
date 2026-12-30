package com.drivedeck.launcher.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drivedeck.launcher.R
import com.drivedeck.launcher.data.CarColorPreset
import com.drivedeck.launcher.data.LauncherSettings
import com.drivedeck.launcher.service.ConnectivityUiState
import com.drivedeck.launcher.service.GpsState
import com.drivedeck.launcher.ui.theme.LocalDriveDeckColors
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun CarGaugeHeroCard(
    settings: LauncherSettings,
    gpsState: GpsState,
    connectivity: ConnectivityUiState,
    tripMeters: Float,
    maxSpeedKmh: Float,
    onRequestLocation: () -> Unit,
    onResetTrip: () -> Unit,
    onEnterStandby: () -> Unit,
    onOverspeedCrossed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalDriveDeckColors.current
    val demoActive = settings.demoDriveActive
    var demoSpeedKmh by remember { mutableFloatStateOf(0f) }
    var lastOverspeedAlertMs by remember { mutableLongStateOf(0L) }

    // Live Drive Session Timer (elapsed minutes)
    var driveSeconds by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            driveSeconds += 1L
        }
    }

    // Demo Drive animation loop (toggled inside Settings -> Speed & Dash!)
    LaunchedEffect(demoActive) {
        if (!demoActive) {
            demoSpeedKmh = 0f
            return@LaunchedEffect
        }
        var t = 0f
        var lastNs = withFrameNanos { it }
        while (demoActive) {
            val nowNs = withFrameNanos { it }
            val dt = ((nowNs - lastNs) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastNs = nowNs
            t += dt
            val wave = (sin(t * 0.60f - PI.toFloat() / 2f) + 1f) * 0.5f
            demoSpeedKmh = (wave * 80f).coerceIn(0f, 80f)
        }
    }

    val effectiveSpeedKmh = if (demoActive) demoSpeedKmh else gpsState.speedKmh
    val isKmh = settings.speedUnit.label == "km/h"
    val speedDisplay = (effectiveSpeedKmh * (if (isKmh) 1f else 0.621371f)).roundToInt()
    val maxScale = if (isKmh) 80f else 50f
    val overspeed = settings.overspeedThreshold > 0 && speedDisplay >= settings.overspeedThreshold

    LaunchedEffect(overspeed) {
        if (overspeed && settings.overspeedAlertEnabled) {
            val nowMs = System.currentTimeMillis()
            if (nowMs - lastOverspeedAlertMs > 35_000L) {
                lastOverspeedAlertMs = nowMs
                onOverspeedCrossed()
            }
        }
    }

    val animatedFraction by animateFloatAsState(
        targetValue = (speedDisplay / maxScale).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "dottedGauge"
    )

    val isMoving = effectiveSpeedKmh > 1.2f
    val activeZoneColor = when {
        overspeed || effectiveSpeedKmh >= 70f -> Color(0xFFF24B50) // 70-80 Red
        effectiveSpeedKmh >= 30f -> Color(0xFF22C55E)              // 30-70 Green
        else -> Color(0xFFFACC15)                                  // 0-30 Yellow
    }

    val infiniteTransition = rememberInfiniteTransition(label = "carEffects")
    val headlightPulse by infiniteTransition.animateFloat(
        initialValue = 0.24f,
        targetValue = 0.42f,
        animationSpec = infiniteRepeatable(tween(1900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "headlightPulse"
    )
    val dangerPulse by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(380, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "dangerPulse"
    )

    val tripLabel = if (settings.speedUnit.label == "km/h") {
        String.format("%.1f", tripMeters / 1000f)
    } else {
        String.format("%.1f", tripMeters / 1609.34f)
    }
    val tripUnit = if (settings.speedUnit.label == "km/h") "trip km" else "trip mi"

    val driveTimeLabel = remember(driveSeconds) {
        val h = driveSeconds / 3600
        val m = (driveSeconds % 3600) / 60
        if (h > 0) "${h}h ${m}m" else "${m}m"
    }

    val maxDisplay = ((if (demoActive) maxOf(maxSpeedKmh, demoSpeedKmh) else maxSpeedKmh) *
        (if (isKmh) 1f else 0.621371f)).roundToInt()

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(colors.cardBg)
            .border(
                width = if (overspeed) 1.6.dp else 1.dp,
                color = if (overspeed) colors.danger.copy(alpha = dangerPulse) else colors.cardBorder,
                shape = RoundedCornerShape(18.dp)
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Clean top strip: brand + Wi-Fi/BT connected dots + GPS + 1-tap Night Standby moon button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = settings.carBrand.uppercase(),
                color = colors.textMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Live Wi-Fi / Hotspot connected indicator
                Icon(
                    imageVector = Icons.Rounded.Wifi,
                    contentDescription = "Wi-Fi status",
                    tint = if (connectivity.wifiConnected || connectivity.internetOnline) colors.success else colors.textMuted.copy(alpha = 0.4f),
                    modifier = Modifier.size(14.dp)
                )
                // Live Bluetooth connected indicator
                Icon(
                    imageVector = Icons.Rounded.Bluetooth,
                    contentDescription = "Bluetooth status",
                    tint = when {
                        connectivity.bluetoothConnected -> colors.success
                        connectivity.bluetoothEnabled -> colors.accent.copy(alpha = 0.7f)
                        else -> colors.textMuted.copy(alpha = 0.4f)
                    },
                    modifier = Modifier.size(14.dp)
                )
                // Live GPS dot
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { if (!gpsState.permissionGranted) onRequestLocation() }
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                when {
                                    demoActive -> colors.rubyGauge
                                    !gpsState.permissionGranted -> colors.danger
                                    gpsState.hasFix -> colors.success
                                    else -> colors.warning
                                }
                            )
                    )
                    Text(
                        text = when {
                            demoActive -> "DEMO"
                            !gpsState.permissionGranted -> "GPS"
                            gpsState.hasFix -> "GPS"
                            else -> "WAIT"
                        },
                        color = colors.textMuted,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                // 1-tap Minimal Night Standby Screensaver button
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.trackBg.copy(alpha = 0.65f))
                        .clickable(onClick = onEnterStandby),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bedtime,
                        contentDescription = "Night Standby Mode",
                        tint = colors.accent,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }

        // Dotted concentric arc gauge (0-30 Yellow, 30-70 Green, 70-80 Red) + edited family Swift Dzire portrait
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clickable { if (!gpsState.permissionGranted) onRequestLocation() },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.98f)
                    .aspectRatio(1.12f, matchHeightConstraintsFirst = true),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height * 0.60f)
                    val outerRadius = size.minDimension * 0.49f
                    val ringCount = 4
                    val ringSpacing = size.minDimension * 0.036f
                    val dotCount = 40
                    val startAngle = 152f
                    val sweepTotal = 236f

                    // Subtle speed-zone ambient glow behind portrait
                    val auraAlpha = if (overspeed) 0.24f * dangerPulse else if (isMoving) 0.16f else 0.09f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(activeZoneColor.copy(alpha = auraAlpha), Color.Transparent),
                            center = Offset(center.x, center.y - size.minDimension * 0.06f),
                            radius = outerRadius * 0.85f
                        ),
                        center = Offset(center.x, center.y - size.minDimension * 0.06f),
                        radius = outerRadius * 0.85f
                    )

                    for (col in 0 until dotCount) {
                        val frac = col.toFloat() / (dotCount - 1)
                        val zoneSpeedKmh = frac * 80f
                        val zoneBaseColor = when {
                            zoneSpeedKmh <= 30f -> Color(0xFFFACC15) // 0-30 km/h Yellow
                            zoneSpeedKmh <= 70f -> Color(0xFF22C55E) // 30-70 km/h Green
                            else -> Color(0xFFF24B50)                // 70-80 km/h Red
                        }

                        val angleDeg = startAngle + frac * sweepTotal
                        val rad = angleDeg * PI / 180.0
                        val cosA = cos(rad).toFloat()
                        val sinA = sin(rad).toFloat()
                        val lit = frac <= animatedFraction

                        for (ring in 0 until ringCount) {
                            val r = outerRadius - ring * ringSpacing
                            val x = center.x + r * cosA
                            val y = center.y + r * sinA
                            val dotColor = if (lit) {
                                val brightness = 0.86f + (1f - ring.toFloat() / ringCount) * 0.14f
                                if (overspeed && zoneSpeedKmh >= 70f) {
                                    Color(0xFFFF4D52).copy(alpha = (brightness * dangerPulse).coerceIn(0.45f, 1f))
                                } else {
                                    zoneBaseColor.copy(alpha = brightness)
                                }
                            } else {
                                // Show faint preview tint of the Yellow / Green / Red speed bands even at 0 km/h
                                zoneBaseColor.copy(alpha = 0.22f)
                            }
                            drawCircle(
                                color = dotColor,
                                radius = (size.minDimension * 0.013f).coerceAtLeast(2.4.dp.toPx()),
                                center = Offset(x, y)
                            )
                        }
                    }
                }

                // Edited Family + Swift Dzire Portrait (or user's custom photo!) nestled cleanly inside the 0-80 arc
                val customHeroBitmap = remember(settings.customHeroPhotoUri, settings.customHeroPhotoUpdatedMs) {
                    com.drivedeck.launcher.service.HeroPhotoProcessor.loadBitmap(settings.customHeroPhotoUri)?.asImageBitmap()
                }
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth(0.68f)
                        .padding(top = 18.dp, bottom = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val imgMaxH = maxHeight * 0.90f
                    val imgModifier = Modifier
                        .height(imgMaxH)
                        .fillMaxWidth()
                        .graphicsLayer {
                            val pulse = if (isMoving) 1.0f + (headlightPulse - 0.30f) * 0.05f else 1.0f
                            scaleX = pulse
                            scaleY = pulse
                        }
                    if (customHeroBitmap != null) {
                        Image(
                            bitmap = customHeroBitmap,
                            contentDescription = settings.carBrand,
                            contentScale = ContentScale.Fit,
                            modifier = imgModifier
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.swift_dzire_family_hero),
                            contentDescription = settings.carBrand,
                            contentScale = ContentScale.Fit,
                            modifier = imgModifier
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .align(Alignment.BottomCenter),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("0", color = Color(0xFFFACC15), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(maxScale.roundToInt().toString(), color = Color(0xFFF24B50), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Bold Live Speed Readout
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
        ) {
            Text(
                text = "$speedDisplay ${settings.speedUnit.label}",
                color = if (overspeed) colors.danger else colors.textPrimary,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1).sp,
                lineHeight = 42.sp
            )
            Text(
                text = when {
                    overspeed -> "HIGH SPEED! (${settings.overspeedThreshold}+ ${settings.speedUnit.label})"
                    demoActive -> "Demo drive running (0–80 km/h)"
                    !gpsState.permissionGranted -> "Tap for GPS location permission"
                    gpsState.hasFix -> "Live GPS speed • Limit ${maxScale.roundToInt()}"
                    else -> "Waiting for GPS lock"
                },
                color = if (overspeed) colors.danger else colors.textSecondary,
                fontSize = 11.sp,
                fontWeight = if (overspeed) FontWeight.Bold else FontWeight.Normal,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(color = colors.divider, thickness = 1.dp)
        Spacer(modifier = Modifier.height(8.dp))

        // 4-slot live telemetry footer: TRIP | TIME | MAX | HEADING + Reset
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LiveStatColumn(value = tripLabel, label = tripUnit, modifier = Modifier.weight(1f))
            LiveStatColumn(value = driveTimeLabel, label = "drive", modifier = Modifier.weight(0.95f))
            LiveStatColumn(value = "$maxDisplay", label = "max", modifier = Modifier.weight(0.85f))
            LiveStatColumn(
                value = if (gpsState.hasFix) gpsState.cardinalDirection else "--",
                label = "dir",
                modifier = Modifier.weight(0.75f)
            )
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(colors.trackBg.copy(alpha = 0.65f))
                    .clickable {
                        driveSeconds = 0L
                        onResetTrip()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.RestartAlt,
                    contentDescription = "Reset trip",
                    tint = colors.accent,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

private fun carBodyColorFilter(preset: CarColorPreset): ColorFilter? {
    return when (preset) {
        CarColorPreset.SILKY_SILVER -> null
        CarColorPreset.PEARL_WHITE -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.12f, 0f, 0f, 0f, 18f,
                    0f, 1.12f, 0f, 0f, 18f,
                    0f, 0f, 1.10f, 0f, 16f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        CarColorPreset.GALLANT_RED -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.18f, 0f, 0f, 0f, 12f,
                    0f, 0.34f, 0f, 0f, 0f,
                    0f, 0f, 0.36f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        CarColorPreset.OXFORD_BLUE -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.32f, 0f, 0f, 0f, 0f,
                    0f, 0.56f, 0f, 0f, 6f,
                    0f, 0f, 1.18f, 0f, 16f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        CarColorPreset.MAGMA_GREY -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.62f, 0f, 0f, 0f, 0f,
                    0f, 0.64f, 0f, 0f, 0f,
                    0f, 0f, 0.68f, 0f, 4f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        CarColorPreset.MIDNIGHT_BLACK -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.38f, 0f, 0f, 0f, 0f,
                    0f, 0.39f, 0f, 0f, 0f,
                    0f, 0f, 0.42f, 0f, 3f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
    }
}

@Composable
private fun LiveStatColumn(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalDriveDeckColors.current
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        Text(label, color = colors.textMuted, fontSize = 9.sp, maxLines = 1)
    }
}
