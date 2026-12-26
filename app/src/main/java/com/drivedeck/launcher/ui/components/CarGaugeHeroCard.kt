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
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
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
import com.drivedeck.launcher.data.LauncherSettings
import com.drivedeck.launcher.service.GpsState
import com.drivedeck.launcher.ui.theme.LocalDriveDeckColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun CarGaugeHeroCard(
    settings: LauncherSettings,
    gpsState: GpsState,
    tripMeters: Float,
    maxSpeedKmh: Float,
    isSpeaking: Boolean,
    onRequestLocation: () -> Unit,
    onResetTrip: () -> Unit,
    onPlayVoicePack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalDriveDeckColors.current
    var demoDriveActive by remember { mutableStateOf(false) }
    var demoSpeedKmh by remember { mutableFloatStateOf(0f) }

    // Smooth demo drive simulation so user can test spinning wheels, road lines & gauge while parked!
    LaunchedEffect(demoDriveActive) {
        if (!demoDriveActive) {
            demoSpeedKmh = 0f
            return@LaunchedEffect
        }
        var t = 0f
        var lastNs = withFrameNanos { it }
        while (demoDriveActive) {
            val nowNs = withFrameNanos { it }
            val dt = ((nowNs - lastNs) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastNs = nowNs
            t += dt
            // Smooth acceleration cruise curve: 0 -> 88 -> 55 -> 112 -> 0 km/h loop
            val wave = (sin(t * 0.65f - PI.toFloat() / 2f) + 1f) * 0.5f
            demoSpeedKmh = (wave * 116f).coerceIn(0f, 120f)
        }
    }

    val realSpeedKmh = gpsState.speedKmh
    val effectiveSpeedKmh = if (demoDriveActive) demoSpeedKmh else realSpeedKmh
    val speedDisplay = (effectiveSpeedKmh * (if (settings.speedUnit.label == "km/h") 1f else 0.621371f)).roundToInt()
    val maxScale = if (settings.speedUnit.label == "km/h") 180f else 120f
    val overspeed = settings.overspeedThreshold > 0 && speedDisplay >= settings.overspeedThreshold

    val animatedFraction by animateFloatAsState(
        targetValue = (speedDisplay / maxScale).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "dottedGauge"
    )

    // Continuous 60fps wheel rotation & scrolling road offset driven by actual car speed!
    var wheelAngleDeg by remember { mutableFloatStateOf(0f) }
    var roadOffset by remember { mutableFloatStateOf(0f) }
    var chassisBouncePhase by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        var lastNs = withFrameNanos { it }
        while (true) {
            val nowNs = withFrameNanos { it }
            val dt = ((nowNs - lastNs) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastNs = nowNs
            val spd = if (demoDriveActive) demoSpeedKmh else gpsState.speedKmh
            if (spd > 0.8f) {
                // Car faces LEFT, so forward motion rotates wheels counter-clockwise (negative degrees)
                val degPerSec = (spd * 12.5f).coerceAtMost(1300f)
                wheelAngleDeg = (wheelAngleDeg - degPerSec * dt) % 360f
                roadOffset = (roadOffset + spd * 0.048f * dt) % 1f
                chassisBouncePhase = (chassisBouncePhase + dt * (6f + spd * 0.08f)) % (2f * PI.toFloat())
            }
        }
    }

    val isMoving = effectiveSpeedKmh > 1.2f
    val chassisBounceDp = if (isMoving) (sin(chassisBouncePhase) * (effectiveSpeedKmh / 90f).coerceIn(0.2f, 1.0f) * 1.4f) else 0f

    // Subtle idle breathing pulse + speaking waveform pulse + overspeed warning pulse
    val infiniteTransition = rememberInfiniteTransition(label = "carEffects")
    val voicePulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.22f,
        animationSpec = infiniteRepeatable(tween(520, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "voicePulse"
    )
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
        String.format("%.1f km", tripMeters / 1000f)
    } else {
        String.format("%.1f mi", tripMeters / 1609.34f)
    }
    val maxDisplay = ((if (demoDriveActive) maxOf(maxSpeedKmh, demoSpeedKmh) else maxSpeedKmh) *
        (if (settings.speedUnit.label == "km/h") 1f else 0.621371f)).roundToInt()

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
        // Top strip: brand + Test Drive animation toggle + Voice replay pulse button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = settings.carBrand.uppercase(),
                    color = colors.textMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (demoDriveActive) colors.rubyGauge.copy(alpha = 0.25f) else colors.trackBg.copy(alpha = 0.5f))
                        .border(
                            width = 1.dp,
                            color = if (demoDriveActive) colors.rubyGauge.copy(alpha = 0.7f) else Color.Transparent,
                            shape = RoundedCornerShape(50)
                        )
                        .clickable { demoDriveActive = !demoDriveActive }
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (demoDriveActive) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                            contentDescription = "Test drive animation",
                            tint = if (demoDriveActive) colors.rubyGauge else colors.accent,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = if (demoDriveActive) "Stop" else "Demo",
                            color = if (demoDriveActive) colors.rubyGauge else colors.textSecondary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .graphicsLayer {
                        val s = if (isSpeaking) voicePulse else 1f
                        scaleX = s
                        scaleY = s
                    }
                    .clip(RoundedCornerShape(50))
                    .background(if (isSpeaking) colors.accent.copy(alpha = 0.28f) else colors.trackBg.copy(alpha = 0.55f))
                    .clickable(onClick = onPlayVoicePack)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isSpeaking) Icons.Rounded.GraphicEq else Icons.Rounded.RecordVoiceOver,
                    contentDescription = "Play welcome voice",
                    tint = colors.accent,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        // Dotted concentric arc gauge + animated Swift Dzire with SPINNING ALLOY WHEELS & MOVING ROAD!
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
                // Ruby-red 5-ring dotted gauge arc
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height * 0.60f)
                    val outerRadius = size.minDimension * 0.49f
                    val ringCount = 5
                    val ringSpacing = size.minDimension * 0.028f
                    val dotCount = 48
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
                                val brightness = 0.78f + (1f - ring.toFloat() / ringCount) * 0.22f
                                if (overspeed) {
                                    Color(0xFFFF4D52).copy(alpha = (brightness * dangerPulse).coerceIn(0.4f, 1f))
                                } else {
                                    colors.rubyGauge.copy(alpha = brightness)
                                }
                            } else {
                                colors.trackBg.copy(alpha = 0.68f)
                            }
                            drawCircle(
                                color = dotColor,
                                radius = size.minDimension * 0.0095f,
                                center = Offset(x, y)
                            )
                        }
                    }
                }

                // Car Stage (Body + Headlight Cone + Spinning Front/Rear Alloy Wheels + Moving Road Lines)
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

                    // Animated moving road streaks directly under tires
                    Canvas(
                        modifier = Modifier
                            .width(carWidth * 1.12f)
                            .height(carHeight + 16.dp)
                    ) {
                        val roadY = size.height - 6.dp.toPx()
                        val dashCount = 6
                        val span = size.width / dashCount
                        // Base subtle road line
                        drawLine(
                            color = colors.accent.copy(alpha = if (isMoving) 0.30f else 0.14f),
                            start = Offset(0f, roadY),
                            end = Offset(size.width, roadY),
                            strokeWidth = 2f
                        )
                        // Scrolling road dashes (move LEFT -> RIGHT as car drives LEFT)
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

                        // Subtle aerodynamic speed lines behind car when driving fast (> 40 km/h)
                        if (effectiveSpeedKmh > 40f) {
                            val streakAlpha = ((effectiveSpeedKmh - 40f) / 80f).coerceIn(0.1f, 0.55f)
                            val lines = listOf(0.24f, 0.44f, 0.62f)
                            lines.forEachIndexed { idx, yFrac ->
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

                        // Warm headlight glow cone in Night Mode (facing LEFT!)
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
                                    colors = listOf(
                                        Color.Transparent,
                                        colors.accent.copy(alpha = beamAlpha)
                                    ),
                                    startX = -size.width * 0.22f,
                                    endX = size.width * 0.09f
                                )
                            )
                        }
                    }

                    // Swift Dzire Body + Perfectly Aligned Spinning Alloy Wheels!
                    Box(
                        modifier = Modifier
                            .width(carWidth)
                            .height(carHeight)
                            .graphicsLayer { translationY = bouncePx }
                    ) {
                        // Main car chassis PNG
                        Image(
                            painter = painterResource(id = R.drawable.swift_dzire_car),
                            contentDescription = "Swift Dzire",
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Exact measured alloy wheel centers & radii from wheel_debug2.png
                        val frontRimPx = carWidthPx * 0.0556f
                        val rearRimPx = carWidthPx * 0.0552f
                        val frontCx = carWidthPx * 0.1949f
                        val frontCy = carHeightPx * 0.7735f
                        val rearCx = carWidthPx * 0.8080f
                        val rearCy = carHeightPx * 0.7749f

                        // Front Spinning Alloy Wheel
                        Image(
                            painter = painterResource(id = R.drawable.wheel_front),
                            contentDescription = null,
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        x = (frontCx - frontRimPx).roundToInt(),
                                        y = (frontCy - frontRimPx).roundToInt()
                                    )
                                }
                                .size(with(density) { (frontRimPx * 2f).toDp() })
                                .graphicsLayer { rotationZ = wheelAngleDeg }
                        )

                        // Rear Spinning Alloy Wheel
                        Image(
                            painter = painterResource(id = R.drawable.wheel_rear),
                            contentDescription = null,
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        x = (rearCx - rearRimPx).roundToInt(),
                                        y = (rearCy - rearRimPx).roundToInt()
                                    )
                                }
                                .size(with(density) { (rearRimPx * 2f).toDp() })
                                .graphicsLayer { rotationZ = wheelAngleDeg }
                        )
                    }
                }

                // 0 and Max Speed labels at tips of dotted arc
                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 0.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "0", color = colors.textMuted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    Text(text = maxScale.roundToInt().toString(), color = colors.textMuted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        // Bold Live Speed Readout
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp)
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
                    overspeed -> "Overspeed alert!"
                    demoDriveActive -> "Demo drive active • wheels spinning"
                    !gpsState.permissionGranted -> "Tap car for GPS speed permission"
                    gpsState.hasFix -> "Live GPS speed"
                    else -> "Ready • waiting for GPS signal"
                },
                color = if (overspeed) colors.danger else colors.textSecondary,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(color = colors.divider, thickness = 1.dp)
        Spacer(modifier = Modifier.height(8.dp))

        // Clean Live GPS Trip Footer (replaces km/L, ₹4250, 2400km service!)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LiveStatColumn(value = tripLabel, label = "trip", modifier = Modifier.weight(1f))
            LiveStatColumn(value = "$maxDisplay", label = "max ${settings.speedUnit.label}", modifier = Modifier.weight(1f))
            LiveStatColumn(
                value = if (gpsState.hasFix) "${gpsState.cardinalDirection} ${gpsState.bearingDeg.roundToInt()}°" else "--",
                label = "heading",
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.trackBg.copy(alpha = 0.65f))
                    .clickable(onClick = onResetTrip),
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
        Text(
            text = value,
            color = colors.textPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        Text(
            text = label,
            color = colors.textMuted,
            fontSize = 10.sp,
            maxLines = 1
        )
    }
}
