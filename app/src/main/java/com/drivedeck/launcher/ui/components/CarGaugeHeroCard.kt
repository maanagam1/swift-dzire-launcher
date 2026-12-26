package com.drivedeck.launcher.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drivedeck.launcher.R
import com.drivedeck.launcher.data.LauncherSettings
import com.drivedeck.launcher.service.GpsState
import com.drivedeck.launcher.ui.theme.LocalDriveDeckColors
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun CarGaugeHeroCard(
    settings: LauncherSettings,
    gpsState: GpsState,
    isSpeaking: Boolean,
    onToggleGaugeMode: () -> Unit,
    onEditStats: () -> Unit,
    onPlayVoicePack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalDriveDeckColors.current
    val showingSpeed = settings.gaugeShowSpeed
    val speedDisplay = (gpsState.speedMs * settings.speedUnit.factor).roundToInt()
    val maxScale = if (settings.speedUnit.label == "km/h") 180f else 120f
    val overspeed = showingSpeed && settings.overspeedThreshold > 0 && speedDisplay >= settings.overspeedThreshold

    val targetFraction = if (showingSpeed) {
        (speedDisplay / maxScale).coerceIn(0f, 1f)
    } else {
        settings.fuelPercent.coerceIn(0f, 1f)
    }

    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "dottedGauge"
    )

    val formattedCost = NumberFormat.getNumberInstance(Locale("en", "IN")).format(settings.fuelCostMonth)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(colors.cardBg)
            .border(1.dp, if (overspeed) colors.danger.copy(alpha = 0.7f) else colors.cardBorder, RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Subtle top row: brand / mode pill + replay voice icon
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (showingSpeed) "GPS SPEED" else settings.carBrand.uppercase(),
                color = colors.textMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.6.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onToggleGaugeMode)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (isSpeaking) colors.accent.copy(alpha = 0.22f) else colors.trackBg.copy(alpha = 0.55f))
                    .clickable(onClick = onPlayVoicePack)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isSpeaking) Icons.Rounded.GraphicEq else Icons.Rounded.RecordVoiceOver,
                    contentDescription = "Play welcome voice",
                    tint = colors.accent,
                    modifier = Modifier.size(13.dp)
                )
            }
        }

        // Dotted concentric arc gauge wrapping our custom Swift Dzire cutout!
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clickable(onClick = onToggleGaugeMode),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .aspectRatio(1.06f, matchHeightConstraintsFirst = true),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height * 0.58f)
                    val outerRadius = size.minDimension * 0.48f
                    val ringCount = 5
                    val ringSpacing = size.minDimension * 0.029f
                    val dotCount = 46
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
                                // Rich ruby gradient getting slightly brighter toward the outer ring
                                val brightness = 0.80f + (1f - ring.toFloat() / ringCount) * 0.2f
                                if (overspeed) {
                                    Color(0xFFFF4D52).copy(alpha = brightness)
                                } else {
                                    colors.rubyGauge.copy(alpha = brightness)
                                }
                            } else {
                                colors.trackBg.copy(alpha = 0.72f)
                            }
                            drawCircle(
                                color = dotColor,
                                radius = size.minDimension * 0.0098f,
                                center = Offset(x, y)
                            )
                        }
                    }
                }

                // Swift Dzire side-profile cutout centered inside the arc
                Image(
                    painter = painterResource(id = R.drawable.swift_dzire_car),
                    contentDescription = "Swift Dzire",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth(0.76f)
                        .padding(top = 18.dp)
                )

                // E & F labels at bottom tips of the dotted arc (matching reference screenshot)
                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (showingSpeed) "0" else "E",
                        color = colors.textMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = if (showingSpeed) maxScale.roundToInt().toString() else "F",
                        color = colors.textMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Bold Hero Readout (387 km / of fuel left OR live GPS speed)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggleGaugeMode)
                .padding(vertical = 4.dp)
        ) {
            Text(
                text = if (showingSpeed) {
                    "$speedDisplay ${settings.speedUnit.label}"
                } else {
                    "${settings.fuelRangeKm} km"
                },
                color = if (overspeed) colors.danger else colors.textPrimary,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1).sp,
                lineHeight = 42.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (showingSpeed) {
                    if (gpsState.hasFix) "${gpsState.cardinalDirection} ${gpsState.bearingDeg.roundToInt()}° • Tap for fuel range"
                    else "Waiting for GPS • Tap for fuel range"
                } else {
                    "of fuel left"
                },
                color = colors.textSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(color = colors.divider, thickness = 1.dp)
        Spacer(modifier = Modifier.height(10.dp))

        // Bottom 3-Column Metrics Row matching the reference screenshot
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onEditStats)
                .padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatColumn(
                value = String.format(Locale.US, "%.1f", settings.mileageKmpl),
                label = "km per litre",
                modifier = Modifier.weight(1f)
            )
            StatColumn(
                value = "₹$formattedCost",
                label = "this month",
                modifier = Modifier.weight(1.1f)
            )
            StatColumn(
                value = "${settings.serviceDueKm} km",
                label = "to service",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StatColumn(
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
            fontSize = 16.sp,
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
