
package com.gatix.presentation.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun GatiXLogo(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(
        label = "GatiXLogo"
    )

    val sweep by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            tween(2200, easing = LinearEasing)
        ),
        label = "LightSweep"
    )

    val glow by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Glow"
    )

    val trainMovement by infiniteTransition.animateFloat(
        initialValue = -0.025f,
        targetValue = 0.025f,
        animationSpec = infiniteRepeatable(
            tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "TrainMovement"
    )

    Canvas(modifier = modifier.size(180.dp)) {
        val center = this.center
        val logoSize = size.minDimension

        val blue = Color(0xFF3867FF)
        val purple = Color(0xFF8747F5)

        val logoTopLeft = Offset(
            center.x - logoSize * 0.38f,
            center.y - logoSize * 0.38f
        )

        val logoDimensions = Size(
            logoSize * 0.76f,
            logoSize * 0.76f
        )

        // Main G emblem
        drawArc(
            brush = Brush.sweepGradient(
                listOf(
                    blue,
                    Color(0xFF45C5FF),
                    purple,
                    blue
                )
            ),
            startAngle = 40f,
            sweepAngle = 285f,
            useCenter = false,
            topLeft = logoTopLeft,
            size = logoDimensions,
            style = Stroke(
                width = logoSize * 0.13f,
                cap = StrokeCap.Round
            )
        )

        // Horizontal G stroke
        drawLine(
            brush = Brush.horizontalGradient(
                listOf(blue, purple)
            ),
            start = Offset(
                center.x,
                center.y + logoSize * 0.08f
            ),
            end = Offset(
                center.x + logoSize * 0.35f,
                center.y + logoSize * 0.08f
            ),
            strokeWidth = logoSize * 0.13f,
            cap = StrokeCap.Round
        )

        // Moving light trail
        drawArc(
            brush = Brush.sweepGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0xFF45C5FF).copy(alpha = glow),
                    Color.White.copy(alpha = glow),
                    Color.Transparent
                ),
                center = center
            ),
            startAngle = sweep,
            sweepAngle = 45f,
            useCenter = false,
            topLeft = logoTopLeft,
            size = logoDimensions,
            style = Stroke(
                width = logoSize * 0.045f,
                cap = StrokeCap.Round
            )
        )

        // Train position
        val trainLeft = center.x -
                logoSize * 0.20f +
                logoSize * trainMovement

        val trainTop = center.y - logoSize * 0.12f

        // Train body
        drawRoundRect(
            brush = Brush.horizontalGradient(
                listOf(Color.White, Color(0xFFDCE7FF))
            ),
            topLeft = Offset(trainLeft, trainTop),
            size = Size(
                logoSize * 0.40f,
                logoSize * 0.22f
            ),
            cornerRadius = CornerRadius(logoSize * 0.07f)
        )

        // Windshield
        drawRoundRect(
            color = blue,
            topLeft = Offset(
                trainLeft + logoSize * 0.08f,
                trainTop + logoSize * 0.035f
            ),
            size = Size(
                logoSize * 0.23f,
                logoSize * 0.09f
            ),
            cornerRadius = CornerRadius(logoSize * 0.025f)
        )

        // Headlight glow
        drawCircle(
            color = Color(0xFF72D9FF).copy(alpha = glow * 0.35f),
            radius = logoSize * 0.11f,
            center = Offset(
                trainLeft + logoSize * 0.39f,
                trainTop + logoSize * 0.17f
            )
        )

        // Headlight
        drawCircle(
            color = Color.White.copy(alpha = glow),
            radius = logoSize * 0.025f,
            center = Offset(
                trainLeft + logoSize * 0.39f,
                trainTop + logoSize * 0.17f
            )
        )

        // Railway line
        drawLine(
            color = Color.White.copy(alpha = 0.85f),
            start = Offset(
                center.x - logoSize * 0.25f,
                center.y + logoSize * 0.48f
            ),
            end = Offset(
                center.x + logoSize * 0.25f,
                center.y + logoSize * 0.48f
            ),
            strokeWidth = logoSize * 0.025f
        )
    }
}
