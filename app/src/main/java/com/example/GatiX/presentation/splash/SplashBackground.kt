
package com.gatix.presentation.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun SplashBackground() {
    val transition = rememberInfiniteTransition(
        label = "BackgroundAnimation"
    )

    val glow by transition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "BackgroundGlow"
    )

    val beamPosition by transition.animateFloat(
        initialValue = -0.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = LinearEasing)
        ),
        label = "LightBeam"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        // Blue ambient glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF3867FF).copy(alpha = glow),
                    Color.Transparent
                ),
                center = Offset(
                    size.width * 0.18f,
                    size.height * 0.35f
                ),
                radius = size.width * 0.65f
            ),
            radius = size.width * 0.65f,
            center = Offset(
                size.width * 0.18f,
                size.height * 0.35f
            )
        )

        // Purple ambient glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF8747F5).copy(alpha = glow),
                    Color.Transparent
                ),
                center = Offset(
                    size.width * 0.85f,
                    size.height * 0.65f
                ),
                radius = size.width * 0.6f
            ),
            radius = size.width * 0.6f,
            center = Offset(
                size.width * 0.85f,
                size.height * 0.65f
            )
        )

        // Moving light beam
        val x = size.width * beamPosition

        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0xFF65BFFF).copy(alpha = 0.25f),
                    Color.Transparent
                ),
                startX = x - 120f,
                endX = x + 120f
            ),
            start = Offset(x - 120f, size.height * 0.2f),
            end = Offset(x + 120f, size.height * 0.8f),
            strokeWidth = 3f
        )
    }
}
