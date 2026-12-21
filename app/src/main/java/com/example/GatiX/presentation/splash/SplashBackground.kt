package com.gatix.presentation.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SplashBackground(
    viaductTrainProgress: Float,
    arcReveal: Float,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "SplashBg")

    val ambientPulse by infinite.animateFloat(
        initialValue = 0.22f,
        targetValue = 0.42f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "AmbientPulse"
    )

    val mistDrift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "MistDrift"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Deep midnight-indigo base gradient
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color(0xFF070B22),
                    0.38f to Color(0xFF0D143B),
                    0.72f to Color(0xFF17184A),
                    0.88f to Color(0xFF282463),
                    1.0f to Color(0xFF0A0E24)
                )
            )
        )

        // Center aura glow behind GatiX emblem
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF3E63FF).copy(alpha = ambientPulse * 0.65f),
                    Color(0xFF6B3DF5).copy(alpha = ambientPulse * 0.30f),
                    Color.Transparent
                ),
                center = Offset(w * 0.50f, h * 0.38f),
                radius = w * 0.68f
            ),
            center = Offset(w * 0.50f, h * 0.38f),
            radius = w * 0.68f
        )

        // Soft top-left glowing violet ribbon arc
        drawCornerArcs(w = w, h = h, reveal = arcReveal, pulse = ambientPulse)

        // Subtle drifting top atmospheric mist
        drawMistLayer(
            w = w,
            h = h,
            drift = mistDrift,
            alphaScale = 0.22f
        )

        // Warm sunset / twilight glow peeking behind lower-right mountains
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFF8F6B).copy(alpha = 0.32f),
                    Color(0xFF9C54FF).copy(alpha = 0.26f),
                    Color.Transparent
                ),
                center = Offset(w * 0.80f, h * 0.86f),
                radius = w * 0.45f
            ),
            center = Offset(w * 0.80f, h * 0.86f),
            radius = w * 0.45f
        )

        // Distant mountain ridge silhouette
        val farRidge = Path().apply {
            moveTo(0f, h * 0.82f)
            cubicTo(w * 0.14f, h * 0.78f, w * 0.24f, h * 0.83f, w * 0.38f, h * 0.845f)
            cubicTo(w * 0.52f, h * 0.86f, w * 0.64f, h * 0.81f, w * 0.74f, h * 0.83f)
            cubicTo(w * 0.86f, h * 0.86f, w * 0.92f, h * 0.83f, w, h * 0.845f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = farRidge,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF23255E),
                    Color(0xFF151941)
                ),
                startY = h * 0.78f,
                endY = h
            )
        )

        // Closer mountain flank on right
        val nearHill = Path().apply {
            moveTo(w * 0.48f, h)
            cubicTo(w * 0.66f, h * 0.91f, w * 0.84f, h * 0.86f, w, h * 0.84f)
            lineTo(w, h)
            close()
        }
        drawPath(path = nearHill, color = Color(0xFF111536))

        // Arched railway viaduct bridge + gliding train with amber windows
        drawViaductAndTrain(w = w, h = h, progress = viaductTrainProgress)

        // Subtle foreground mist at bottom edge
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0xFF9FB2E8).copy(alpha = 0.08f + mistDrift * 0.04f),
                    Color(0xFF0A0E24).copy(alpha = 0.42f)
                ),
                startY = h * 0.91f,
                endY = h
            ),
            topLeft = Offset(0f, h * 0.91f),
            size = Size(w, h * 0.09f)
        )
    }
}

private fun DrawScope.drawCornerArcs(
    w: Float,
    h: Float,
    reveal: Float,
    pulse: Float
) {
    // Top-left tapered curved ribbon wing
    val topWing = Path().apply {
        moveTo(-w * 0.02f, -h * 0.01f)
        lineTo(w * 0.42f * reveal, -h * 0.01f)
        quadraticTo(w * 0.19f * reveal, h * 0.105f, -w * 0.02f, h * 0.215f * reveal)
        close()
    }
    drawPath(
        path = topWing,
        brush = Brush.linearGradient(
            colorStops = arrayOf(
                0.0f to Color(0xFF9C47FF).copy(alpha = 0.65f * reveal),
                0.55f to Color(0xFF3E6BFF).copy(alpha = 0.42f * reveal),
                1.0f to Color(0xFF142156).copy(alpha = 0.18f * reveal)
            ),
            start = Offset(0f, h * 0.20f),
            end = Offset(w * 0.38f, 0f)
        )
    )
    val topRim = Path().apply {
        moveTo(-w * 0.02f, h * 0.215f * reveal)
        quadraticTo(w * 0.19f * reveal, h * 0.105f, w * 0.42f * reveal, -h * 0.01f)
    }
    drawPath(
        path = topRim,
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFFD98BFF).copy(alpha = (0.55f + pulse * 0.35f) * reveal),
                Color(0xFF69B5FF).copy(alpha = 0.60f * reveal)
            ),
            start = Offset(0f, h * 0.20f),
            end = Offset(w * 0.42f, 0f)
        ),
        style = Stroke(width = 3f, cap = StrokeCap.Round)
    )

    // Bottom-right sweeping neon curved glow arc
    val rightGlow = Path().apply {
        moveTo(w * 0.56f, h * 0.855f)
        cubicTo(w * 0.78f, h * 0.755f, w * 0.94f, h * 0.64f, w * 1.05f, h * 0.54f)
        lineTo(w * 1.05f, h * 0.88f)
        close()
    }
    drawPath(
        path = rightGlow,
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF9C4DFF).copy(alpha = 0.32f * reveal),
                Color(0xFF4267FF).copy(alpha = 0.14f * reveal),
                Color.Transparent
            ),
            center = Offset(w * 0.92f, h * 0.68f),
            radius = w * 0.52f
        )
    )
    val rightRim = Path().apply {
        moveTo(w * 0.56f, h * 0.855f)
        cubicTo(w * 0.78f, h * 0.755f, w * 0.94f, h * 0.64f, w * 1.05f, h * 0.54f)
    }
    // Soft outer halo line
    drawPath(
        path = rightRim,
        brush = Brush.linearGradient(
            colors = listOf(
                Color.Transparent,
                Color(0xFF68A5FF).copy(alpha = 0.28f * reveal),
                Color(0xFFD06BFF).copy(alpha = (0.36f + pulse * 0.25f) * reveal)
            ),
            start = Offset(w * 0.56f, h * 0.85f),
            end = Offset(w * 1.02f, h * 0.55f)
        ),
        style = Stroke(width = 16f, cap = StrokeCap.Round)
    )
    // Crisp bright neon rim core
    drawPath(
        path = rightRim,
        brush = Brush.linearGradient(
            colors = listOf(
                Color.Transparent,
                Color(0xFF8EC5FF).copy(alpha = 0.75f * reveal),
                Color(0xFFEA9BFF).copy(alpha = (0.75f + pulse * 0.25f) * reveal)
            ),
            start = Offset(w * 0.56f, h * 0.85f),
            end = Offset(w * 1.02f, h * 0.55f)
        ),
        style = Stroke(width = 3f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawMistLayer(
    w: Float,
    h: Float,
    drift: Float,
    alphaScale: Float
) {
    val shift = (drift - 0.5f) * w * 0.08f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFD6E0FF).copy(alpha = alphaScale),
                Color.Transparent
            ),
            center = Offset(w * 0.88f + shift, h * 0.14f),
            radius = w * 0.42f
        ),
        center = Offset(w * 0.88f + shift, h * 0.14f),
        radius = w * 0.42f
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFBBC9F7).copy(alpha = alphaScale * 0.65f),
                Color.Transparent
            ),
            center = Offset(w * 0.06f - shift, h * 0.08f),
            radius = w * 0.30f
        ),
        center = Offset(w * 0.06f - shift, h * 0.08f),
        radius = w * 0.30f
    )
}

private fun DrawScope.drawViaductAndTrain(
    w: Float,
    h: Float,
    progress: Float
) {
    val bridgeStartY = h * 0.865f
    val bridgeEndY = h * 0.945f
    val deckTopY = { x: Float ->
        bridgeStartY + (bridgeEndY - bridgeStartY) * (x / w)
    }

    // Bridge body with curved arches cut out conceptually by painting bridge piers
    val bridgeColor = Color(0xFF0A0F28)
    val bridgeBody = Path().apply {
        moveTo(0f, deckTopY(0f))
        lineTo(w, deckTopY(w))
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(path = bridgeBody, color = bridgeColor)

    // Arches inside the viaduct silhouette (true semicircular tops)
    val archCount = 7
    val archSpan = w / archCount
    for (i in 0 until archCount) {
        val cx = (i + 0.5f) * archSpan
        val archW = archSpan * 0.66f
        val r = archW / 2f
        val crownY = deckTopY(cx) + h * 0.028f
        val archPath = Path().apply {
            moveTo(cx - r, h)
            lineTo(cx - r, crownY + r)
            cubicTo(cx - r, crownY + r * 0.25f, cx - r * 0.45f, crownY, cx, crownY)
            cubicTo(cx + r * 0.45f, crownY, cx + r, crownY + r * 0.25f, cx + r, crownY + r)
            lineTo(cx + r, h)
            close()
        }
        drawPath(
            path = archPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF21245A), Color(0xFF0E1333)),
                startY = crownY,
                endY = h
            )
        )
    }

    // Subtle railing line along viaduct deck
    drawLine(
        color = Color(0xFF5366B8).copy(alpha = 0.55f),
        start = Offset(0f, deckTopY(0f)),
        end = Offset(w, deckTopY(w)),
        strokeWidth = 2.5f
    )

    // Slope angle in degrees for train alignment
    val slopeAngleRad = kotlin.math.atan2(
        (bridgeEndY - bridgeStartY).toDouble(),
        w.toDouble()
    )
    val slopeDeg = (slopeAngleRad * 180.0 / PI).toFloat()

    // Train gliding from left onto the viaduct
    val headX = (-w * 0.15f) + (w * 0.72f) * progress
    val headY = deckTopY(headX.coerceIn(0f, w)) - h * 0.004f

    val coachW = w * 0.21f
    val coachH = h * 0.024f
    val gap = w * 0.01f

    // Warm headlight cone sweeping ahead of the train
    val beamOrigin = Offset(headX - 2f, headY - coachH * 0.30f)
    val beamLen = w * 0.22f
    val beamEndX = beamOrigin.x + cos(slopeAngleRad).toFloat() * beamLen
    val beamEndY = beamOrigin.y + sin(slopeAngleRad).toFloat() * beamLen
    val beamPath = Path().apply {
        moveTo(beamOrigin.x, beamOrigin.y)
        lineTo(beamEndX, beamEndY - coachH * 0.75f)
        lineTo(beamEndX, beamEndY + coachH * 0.45f)
        close()
    }
    drawPath(
        path = beamPath,
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFFFFD89E).copy(alpha = 0.42f),
                Color.Transparent
            ),
            start = beamOrigin,
            end = Offset(beamEndX, beamEndY)
        )
    )

    // Draw 4 sleek illuminated coaches behind the aerodynamic nose
    for (c in 0..3) {
        val backDist = c * (coachW + gap)
        val cx = headX - cos(slopeAngleRad).toFloat() * backDist
        val cy = headY - sin(slopeAngleRad).toFloat() * backDist

        rotate(degrees = slopeDeg, pivot = Offset(cx, cy)) {
            val isEngine = c == 0
            val left = cx - coachW
            val top = cy - coachH

            if (isEngine) {
                // Sleek tapered bullet nose
                val nosePath = Path().apply {
                    moveTo(left, top)
                    lineTo(cx - coachW * 0.28f, top)
                    cubicTo(
                        cx - coachW * 0.10f, top,
                        cx - coachW * 0.02f, top + coachH * 0.42f,
                        cx, top + coachH * 0.85f
                    )
                    lineTo(cx, top + coachH)
                    lineTo(left, top + coachH)
                    close()
                }
                drawPath(
                    path = nosePath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF42569A), Color(0xFF17204B)),
                        startY = top,
                        endY = top + coachH
                    )
                )
            } else {
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF394B8B), Color(0xFF17204B)),
                        startY = top,
                        endY = top + coachH
                    ),
                    topLeft = Offset(left, top),
                    size = Size(coachW, coachH),
                    cornerRadius = CornerRadius(3f, 3f)
                )
            }

            // Warm glowing passenger windows
            val winCount = if (isEngine) 5 else 7
            val padX = coachW * 0.08f
            val availW = coachW - padX * 2f - (if (isEngine) coachW * 0.26f else 0f)
            val step = availW / winCount
            for (wIdx in 0 until winCount) {
                drawRoundRect(
                    color = Color(0xFFFFBE7B).copy(alpha = 0.92f),
                    topLeft = Offset(left + padX + wIdx * step, top + coachH * 0.34f),
                    size = Size(step * 0.68f, coachH * 0.28f),
                    cornerRadius = CornerRadius(2f, 2f)
                )
            }

            // Subtle warm headlight flare on nose tip
            if (isEngine) {
                val hl = Offset(cx - 4f, top + coachH * 0.68f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFE5B8).copy(alpha = 0.75f), Color.Transparent),
                        center = hl,
                        radius = coachH * 0.6f
                    ),
                    radius = coachH * 0.6f,
                    center = hl
                )
                drawCircle(
                    color = Color(0xFFFFF8EA),
                    radius = coachH * 0.14f,
                    center = hl
                )
            }
        }
    }
}
