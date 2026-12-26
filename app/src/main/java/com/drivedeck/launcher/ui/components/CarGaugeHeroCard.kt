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
            val wave = (sin(t * 0.65f - PI.toFloat() / 2f) + 1f) * 0.5f
            demoSpeedKmh = (wave * 116f).coerceIn(0f, 120f)
        }
    }

    val effectiveSpeedKmh = if (demoActive) demoSpeedKmh else gpsState.speedKmh
    val speedDisplay = (effectiveSpeedKmh * (if (settings.speedUnit.label == "km/h") 1f else 0.621371f)).roundToInt()
    val maxScale = if (settings.speedUnit.label == "km/h") 180f else 120f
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

    // Continuous 60fps wheel rotation & scrolling road offset driven by car speed
    var wheelAngleDeg by remember { mutableFloatStateOf(0f) }
    var roadOffset by remember { mutableFloatStateOf(0f) }
    var chassisBouncePhase by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        var lastNs = withFrameNanos { it }
        while (true) {
            val nowNs = withFrameNanos { it }
            val dt = ((nowNs - lastNs) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastNs = nowNs
            val spd = if (demoActive) demoSpeedKmh else gpsState.speedKmh
            if (spd > 0.8f) {
                val degPerSec = (spd * 12.5f).coerceAtMost(1300f)
                wheelAngleDeg = (wheelAngleDeg - degPerSec * dt) % 360f
                roadOffset = (roadOffset + spd * 0.048f * dt) % 1f
                chassisBouncePhase = (chassisBouncePhase + dt * (6f + spd * 0.08f)) % (2f * PI.toFloat())
            }
        }
    }

    val isMoving = effectiveSpeedKmh > 1.2f
    val chassisBounceDp = if (isMoving) (sin(chassisBouncePhase) * (effectiveSpeedKmh / 90f).coerceIn(0.2f, 1.0f) * 1.4f) else 0f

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
        (if (settings.speedUnit.label == "km/h") 1f else 0.621371f)).roundToInt()

    val carColorFilter = remember(settings.carColor) { carBodyColorFilter(settings.carColor) }
    val density = LocalDensity.current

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

        // Dotted concentric arc gauge + animated Swift Dzire with SPINNING WHEELS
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
                    val dotCount = 38
                    val startAngle = 152f
                    val sweepTotal = 236f

                    for (col in 0 until dotCount) {
                        val frac = col.toFloat() / (dotCount - 1)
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
                                val brightness = 0.84f + (1f - ring.toFloat() / ringCount) * 0.16f
                                if (overspeed) {
                                    Color(0xFFFF4D52).copy(alpha = (brightness * dangerPulse).coerceIn(0.45f, 1f))
                                } else {
                                    colors.rubyGauge.copy(alpha = brightness)
                                }
                            } else {
                                colors.trackBg.copy(alpha = 0.72f)
                            }
                            drawCircle(
                                color = dotColor,
                                radius = (size.minDimension * 0.013f).coerceAtLeast(2.4.dp.toPx()),
                                center = Offset(x, y)
                            )
                        }
                    }
                }

                // Car Stage (Headlight + Road + Body + Rotating Wheels)
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth(0.79f)
                        .padding(top = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val carWidth = maxWidth
                    val carHeight = carWidth * (351f / 880f)
                    val carWidthPx = with(density) { carWidth.toPx() }
                    val carHeightPx = with(density) { carHeight.toPx() }
                    val bouncePx = with(density) { chassisBounceDp.dp.toPx() }

                    Canvas(
                        modifier = Modifier
                            .width(carWidth * 1.12f)
                            .height(carHeight + 16.dp)
                    ) {
                        val roadY = size.height - 6.dp.toPx()
                        val dashCount = 6
                        val span = size.width / dashCount
                        drawLine(
                            color = colors.accent.copy(alpha = if (isMoving) 0.30f else 0.14f),
                            start = Offset(0f, roadY),
                            end = Offset(size.width, roadY),
                            strokeWidth = 2f
                        )
                        for (i in -1..dashCount) {
                            val startX = ((i + roadOffset) * span)
                            val dashW = span * (if (isMoving) 0.50f else 0.28f)
                            drawRoundRect(
                                color = colors.accent.copy(alpha = if (isMoving) 0.68f else 0.24f),
                                topLeft = Offset(startX, roadY - 1.5.dp.toPx()),
                                size = Size(dashW, 3.dp.toPx()),
                                cornerRadius = CornerRadius(2f, 2f)
                            )
                        }

                        if (effectiveSpeedKmh > 40f) {
                            val streakAlpha = ((effectiveSpeedKmh - 40f) / 80f).coerceIn(0.1f, 0.55f)
                            listOf(0.24f, 0.44f, 0.62f).forEachIndexed { idx, yFrac ->
                                val offset = ((roadOffset + idx * 0.33f) % 1f)
                                val sx = size.width * (0.45f + offset * 0.55f)
                                val len = size.width * (0.08f + idx * 0.03f)
                                drawLine(
                                    color = colors.accent.copy(alpha = streakAlpha * (1f - offset)),
                                    start = Offset(sx, size.height * yFrac),
                                    end = Offset(sx + len, size.height * yFrac),
                                    strokeWidth = 2.2f
                                )
                            }
                        }

                        if (colors.isDark) {
                            val beamAlpha = if (isMoving) headlightPulse + 0.14f else headlightPulse * 0.6f
                            val beamPath = Path().apply {
                                moveTo(size.width * 0.09f, size.height * 0.48f)
                                lineTo(-size.width * 0.22f, size.height * 0.28f)
                                lineTo(-size.width * 0.22f, size.height * 0.90f)
                                lineTo(size.width * 0.09f, size.height * 0.62f)
                                close()
                            }
                            drawPath(
                                path = beamPath,
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color.Transparent, colors.accent.copy(alpha = beamAlpha)),
                                    startX = -size.width * 0.22f,
                                    endX = size.width * 0.09f
                                )
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .width(carWidth)
                            .height(carHeight)
                            .graphicsLayer { translationY = bouncePx }
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.swift_dzire_car),
                            contentDescription = "Swift Dzire",
                            colorFilter = carColorFilter,
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier.fillMaxSize()
                        )

                        val frontRimPx = carWidthPx * 0.0556f
                        val rearRimPx = carWidthPx * 0.0552f
                        val frontCx = carWidthPx * 0.1949f
                        val frontCy = carHeightPx * 0.7735f
                        val rearCx = carWidthPx * 0.8080f
                        val rearCy = carHeightPx * 0.7749f

                        Image(
                            painter = painterResource(id = R.drawable.wheel_front),
                            contentDescription = null,
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier
                                .offset {
                                    IntOffset((frontCx - frontRimPx).roundToInt(), (frontCy - frontRimPx).roundToInt())
                                }
                                .size(with(density) { (frontRimPx * 2f).toDp() })
                                .graphicsLayer { rotationZ = wheelAngleDeg }
                        )

                        Image(
                            painter = painterResource(id = R.drawable.wheel_rear),
                            contentDescription = null,
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier
                                .offset {
                                    IntOffset((rearCx - rearRimPx).roundToInt(), (rearCy - rearRimPx).roundToInt())
                                }
                                .size(with(density) { (rearRimPx * 2f).toDp() })
                                .graphicsLayer { rotationZ = wheelAngleDeg }
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .align(Alignment.BottomCenter),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("0", color = colors.textMuted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    Text(maxScale.roundToInt().toString(), color = colors.textMuted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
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
                    overspeed -> "Overspeed warning!"
                    demoActive -> "Demo drive running (turn off in Settings)"
                    !gpsState.permissionGranted -> "Tap for GPS location permission"
                    gpsState.hasFix -> "Live GPS speed"
                    else -> "Waiting for GPS lock"
                },
                color = if (overspeed) colors.danger else colors.textSecondary,
                fontSize = 11.sp,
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
