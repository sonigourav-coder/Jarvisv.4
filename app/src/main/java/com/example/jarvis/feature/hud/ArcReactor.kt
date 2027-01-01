package com.example.jarvis.feature.hud

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ArcReactor(
    isBoostActive: Boolean,
    statusLabel: String,
    onCoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "arc_reactor")

    val outerRotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isBoostActive) 3500 else 8000, easing = LinearEasing)
        ),
        label = "outer_rot"
    )

    val innerRotation by transition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isBoostActive) 5000 else 12000, easing = LinearEasing)
        ),
        label = "inner_rot"
    )

    val corePulse by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = if (isBoostActive) 1.10f else 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isBoostActive) 650 else 1400),
            repeatMode = RepeatMode.Reverse
        ),
        label = "core_pulse"
    )

    val primaryColor = if (isBoostActive) JarvisColors.MintActive else JarvisColors.CyanGlow

    Box(
        modifier = modifier
            .size(210.dp)
            .clip(CircleShape)
            .clickable(onClick = onCoreClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxR = (size.minDimension / 2f) * 0.88f

            // Ambient radial reactor glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primaryColor.copy(alpha = 0.30f), Color.Transparent),
                    center = center,
                    radius = maxR * 1.14f
                ),
                radius = maxR * 1.14f,
                center = center
            )

            // Outer rotating HUD arcs
            for (i in 0 until 4) {
                drawArc(
                    color = primaryColor.copy(alpha = 0.88f),
                    startAngle = outerRotation + (i * 90f),
                    sweepAngle = 58f,
                    useCenter = false,
                    topLeft = Offset(center.x - maxR, center.y - maxR),
                    size = Size(maxR * 2f, maxR * 2f),
                    style = Stroke(width = 4.5f, cap = StrokeCap.Round)
                )
            }

            // Middle counter-rotating electric-blue ring
            val midR = maxR * 0.74f
            for (i in 0 until 6) {
                drawArc(
                    color = JarvisColors.ElectricBlue.copy(alpha = 0.92f),
                    startAngle = innerRotation + (i * 60f),
                    sweepAngle = 34f,
                    useCenter = false,
                    topLeft = Offset(center.x - midR, center.y - midR),
                    size = Size(midR * 2f, midR * 2f),
                    style = Stroke(width = 6f, cap = StrokeCap.Round)
                )
            }

            // Radial energy ticks
            val tickInner = maxR * 0.57f
            val tickOuter = maxR * 0.65f
            for (deg in 0 until 360 step 15) {
                val rad = Math.toRadians((deg + outerRotation * 0.35).toDouble())
                val start = Offset(
                    x = center.x + (tickInner * cos(rad)).toFloat(),
                    y = center.y + (tickInner * sin(rad)).toFloat()
                )
                val end = Offset(
                    x = center.x + (tickOuter * cos(rad)).toFloat(),
                    y = center.y + (tickOuter * sin(rad)).toFloat()
                )
                drawLine(
                    color = primaryColor.copy(alpha = 0.55f),
                    start = start,
                    end = end,
                    strokeWidth = 2.5f
                )
            }

            // Inner pulsing reactor core
            val coreR = maxR * 0.43f * corePulse
            drawCircle(
                color = Color(0xFF031822),
                radius = coreR,
                center = center
            )
            drawCircle(
                color = primaryColor,
                radius = coreR,
                center = center,
                style = Stroke(width = 3.5f)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "CORE",
                color = primaryColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = statusLabel,
                color = JarvisColors.TextPrimary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}
