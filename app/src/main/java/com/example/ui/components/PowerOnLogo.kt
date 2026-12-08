package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPower
import com.example.ui.theme.ObsidianPanel
import com.example.ui.theme.VoltAmber

@Composable
fun PowerOnElectricEmblem(
    isActive: Boolean,
    isCharging: Boolean,
    contentDescriptionText: String,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp
) {
    val transition = rememberInfiniteTransition(label = "power_pulse")
    val pulse by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )
    val sweepRotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep_angle"
    )

    val coreColor = when {
        isActive -> EmeraldPower
        isCharging -> ElectricCyan
        else -> VoltAmber
    }

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = contentDescriptionText },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val center = Offset(w / 2f, h / 2f)
            val radius = (minOf(w, h) / 2f) - 4.dp.toPx()

            // Radial electric aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        coreColor.copy(alpha = 0.30f * pulse),
                        coreColor.copy(alpha = 0.06f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius * 1.15f
                ),
                radius = radius * 1.15f,
                center = center
            )

            // Inner metallic housing
            drawCircle(
                color = ObsidianPanel,
                radius = radius * 0.84f,
                center = center
            )

            // Rotating segmented high-voltage arc
            drawArc(
                color = coreColor.copy(alpha = 0.85f),
                startAngle = sweepRotation,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2f, radius * 2f),
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                color = coreColor.copy(alpha = 0.35f),
                startAngle = sweepRotation + 180f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2f, radius * 2f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )

            // Classic Power Ring (270 degrees open at top)
            val powerRingRadius = radius * 0.56f
            drawArc(
                color = coreColor,
                startAngle = -55f,
                sweepAngle = 290f,
                useCenter = false,
                topLeft = Offset(center.x - powerRingRadius, center.y - powerRingRadius),
                size = Size(powerRingRadius * 2f, powerRingRadius * 2f),
                style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
            )

            // Sharp Electric Lightning Bolt inside the power ring
            val bolt = Path().apply {
                moveTo(center.x + w * 0.05f, center.y - h * 0.25f)
                lineTo(center.x - w * 0.11f, center.y + h * 0.02f)
                lineTo(center.x + w * 0.01f, center.y + h * 0.02f)
                lineTo(center.x - w * 0.05f, center.y + h * 0.25f)
                lineTo(center.x + w * 0.12f, center.y - h * 0.03f)
                lineTo(center.x - w * 0.01f, center.y - h * 0.03f)
                close()
            }
            drawPath(
                path = bolt,
                color = Color.White,
                style = Stroke(width = 1.4.dp.toPx(), join = StrokeJoin.Round)
            )
            drawPath(
                path = bolt,
                color = coreColor
            )
        }
    }
}
