package com.drivedeck.launcher.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drivedeck.launcher.R
import com.drivedeck.launcher.ui.theme.LocalDriveDeckColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Cinematic ~3.1 second luxury showroom startup intro synced with the welcome voice + SFX:
 * 1. Sweeping ruby dotted arc 0 -> 100%
 * 2. Swift Dzire silhouette fade-in
 * 3. Golden headlight flash-on beam sweep
 * 4. Champagne Gold car name reveal -> smooth fade out into live dashboard
 */
@Composable
fun StartupIntroOverlay(
    carBrand: String,
    onFinished: () -> Unit
) {
    val colors = LocalDriveDeckColors.current
    val arcProgress = remember { Animatable(0f) }
    val carAlpha = remember { Animatable(0f) }
    val headlightFlash = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val exitAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        // Phase 1: Dotted ruby gauge sweep + car fade-in
        val sweepJob = launch {
            arcProgress.animateTo(1f, tween(durationMillis = 1250, easing = FastOutSlowInEasing))
        }
        val carJob = launch {
            delay(200)
            carAlpha.animateTo(1f, tween(durationMillis = 750, easing = FastOutSlowInEasing))
        }
        sweepJob.join()
        carJob.join()

        // Phase 2: Signature headlight flash ON + title reveal
        launch {
            headlightFlash.animateTo(1f, tween(durationMillis = 260))
            headlightFlash.animateTo(0.45f, tween(durationMillis = 480))
        }
        titleAlpha.animateTo(1f, tween(durationMillis = 550, easing = FastOutSlowInEasing))

        delay(850)

        // Phase 3: Silky fade into cockpit dashboard
        exitAlpha.animateTo(0f, tween(durationMillis = 460, easing = FastOutSlowInEasing))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = exitAlpha.value }
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF281212), Color(0xFF0B0707), Color(0xFF050303)),
                    radius = 1100f
                )
            )
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onFinished
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(width = 460.dp, height = 270.dp),
                contentAlignment = Alignment.Center
            ) {
                // Sweeping Ruby Dotted Arc
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height * 0.72f)
                    val outerR = size.height * 0.66f
                    val rings = 4
                    val spacing = 10.dp.toPx()
                    val dots = 42
                    val startDeg = 175f
                    val sweep = 190f
                    val prog = arcProgress.value

                    for (col in 0 until dots) {
                        val f = col.toFloat() / (dots - 1)
                        val rad = (startDeg + f * sweep) * PI / 180.0
                        val lit = f <= prog
                        for (rIdx in 0 until rings) {
                            val r = outerR - rIdx * spacing
                            val x = center.x + (r * cos(rad)).toFloat()
                            val y = center.y + (r * sin(rad)).toFloat()
                            drawCircle(
                                color = if (lit) colors.rubyGauge.copy(alpha = 0.85f + (1f - rIdx / 4f) * 0.15f)
                                else Color(0x28FFFFFF),
                                radius = if (lit) 3.6.dp.toPx() else 2.2.dp.toPx(),
                                center = Offset(x, y)
                            )
                        }
                    }

                    // Volumetric golden headlight beam flash (car faces LEFT)
                    val beam = headlightFlash.value
                    if (beam > 0.02f) {
                        val path = Path().apply {
                            moveTo(size.width * 0.24f, size.height * 0.62f)
                            lineTo(0f, size.height * 0.34f)
                            lineTo(0f, size.height * 0.92f)
                            lineTo(size.width * 0.24f, size.height * 0.70f)
                            close()
                        }
                        drawPath(
                            path = path,
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color.Transparent, colors.accent.copy(alpha = beam * 0.62f)),
                                startX = 0f,
                                endX = size.width * 0.24f
                            )
                        )
                        // Bright headlight core flare
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.White.copy(alpha = beam * 0.85f), Color.Transparent),
                                center = Offset(size.width * 0.23f, size.height * 0.66f),
                                radius = 44.dp.toPx()
                            ),
                            center = Offset(size.width * 0.23f, size.height * 0.66f),
                            radius = 44.dp.toPx()
                        )
                    }
                }

                // Swift Dzire Sedan silhouette fading in cleanly
                Image(
                    painter = painterResource(id = R.drawable.swift_dzire_car),
                    contentDescription = carBrand,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth(0.68f)
                        .graphicsLayer {
                            alpha = carAlpha.value
                            val s = 0.92f + 0.08f * carAlpha.value
                            scaleX = s
                            scaleY = s
                        }
                        .align(Alignment.BottomCenter)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer { alpha = titleAlpha.value }
            ) {
                Text(
                    text = carBrand.uppercase(),
                    color = colors.accent,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 6.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "FASTEN SEAT BELT • DRIVE SAFELY",
                    color = Color(0xFFAFA299),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 2.4.sp
                )
            }
        }

        Text(
            text = "Tap anywhere to skip",
            color = Color(0x55FFFFFF),
            fontSize = 11.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .graphicsLayer { alpha = carAlpha.value }
        )
    }
}
