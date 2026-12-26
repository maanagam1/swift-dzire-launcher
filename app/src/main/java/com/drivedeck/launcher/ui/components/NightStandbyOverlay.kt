package com.drivedeck.launcher.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Pure OLED black Minimal Night Standby Mode (Clock + live km/h speed)
 * for glare-free long night highway drives. Tap anywhere to wake dashboard.
 */
@Composable
fun NightStandbyOverlay(
    speedDisplay: Int,
    speedUnitLabel: String,
    use24HourClock: Boolean,
    accentColor: Color,
    rubyColor: Color,
    overspeed: Boolean,
    onWake: () -> Unit
) {
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(1000L)
        }
    }

    val timeText = remember(now, use24HourClock) {
        SimpleDateFormat(if (use24HourClock) "HH:mm" else "h:mm", Locale.getDefault()).format(now)
    }
    val amPm = remember(now, use24HourClock) {
        if (use24HourClock) "" else SimpleDateFormat("a", Locale.getDefault()).format(now).uppercase()
    }
    val dateText = remember(now) {
        SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(now)
    }

    val maxScale = if (speedUnitLabel == "km/h") 180f else 120f
    val arcFrac = (speedDisplay / maxScale).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onWake
            )
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(56.dp)
        ) {
            // Huge low-glare Clock
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = timeText,
                        color = accentColor.copy(alpha = 0.88f),
                        fontSize = 104.sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = (-3).sp,
                        lineHeight = 104.sp
                    )
                    if (amPm.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = amPm,
                            color = accentColor.copy(alpha = 0.55f),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(bottom = 18.dp)
                        )
                    }
                }
                Text(
                    text = dateText,
                    color = Color(0xFF7B7069),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Normal
                )
            }

            // Minimal live Speed ring
            Box(
                modifier = Modifier.width(210.dp).height(210.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                    val stroke = 10.dp.toPx()
                    val s = Size(size.width - stroke, size.height - stroke)
                    val tl = Offset(stroke / 2f, stroke / 2f)
                    drawArc(
                        color = Color(0xFF1F1B1B),
                        startAngle = 140f,
                        sweepAngle = 260f,
                        useCenter = false,
                        topLeft = tl,
                        size = s,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    if (arcFrac > 0.01f) {
                        drawArc(
                            color = if (overspeed) Color(0xFFFF4B50) else rubyColor.copy(alpha = 0.88f),
                            startAngle = 140f,
                            sweepAngle = 260f * arcFrac,
                            useCenter = false,
                            topLeft = tl,
                            size = s,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = speedDisplay.toString(),
                        color = if (overspeed) Color(0xFFFF5258) else Color(0xFFEBE4DC),
                        fontSize = 62.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-2).sp
                    )
                    Text(
                        text = speedUnitLabel.uppercase(),
                        color = Color(0xFF7B7069),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                }
            }
        }

        Text(
            text = "Tap anywhere to return to dashboard",
            color = Color(0xFF3E3835),
            fontSize = 12.sp,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
