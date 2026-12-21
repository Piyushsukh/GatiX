package com.gatix.presentation.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform

/**
 * Vector Recreation of the GatiX Hero Emblem:
 * sculpted italicized 'G', sweeping orbital track swoosh, sleek emerging Vande Bharat-style
 * express train with dark tinted windows & warm headlights, and perspective rail sleepers.
 */
@Composable
fun GatiXLogo(
    emblemProgress: Float = 1f,
    trainProgress: Float = 1f,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "GatiXLogoAnim")

    val headlightGlow by infinite.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "HeadlightGlow"
    )

    val sheenShift by infinite.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "SheenShift"
    )

    Canvas(modifier = modifier.aspectRatio(1.42f)) {
        val w = size.width
        val h = size.height

        // Helper mapping normalized 100x70 design space to canvas pixels
        fun x(nx: Float) = w * (nx / 100f)
        fun y(ny: Float) = h * (ny / 70f)

        // 1. Subtle violet-blue backdrop halo behind the emblem
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF4791FF).copy(alpha = 0.25f * emblemProgress),
                    Color(0xFF8B47FF).copy(alpha = 0.14f * emblemProgress),
                    Color.Transparent
                ),
                center = Offset(x(48f), y(34f)),
                radius = w * 0.42f
            ),
            center = Offset(x(48f), y(34f)),
            radius = w * 0.42f
        )

        // 2. Sculpted italic 'G' emblem
        val gPath = Path().apply {
            moveTo(x(70f), y(10f))
            lineTo(x(47f), y(10f))
            cubicTo(x(26f), y(10f), x(16f), y(28f), x(20f), y(47f))
            cubicTo(x(23f), y(60f), x(34f), y(64f), x(48f), y(64f))
            lineTo(x(54f), y(64f))
            lineTo(x(62f), y(49f))
            lineTo(x(45f), y(49f))
            cubicTo(x(37f), y(49f), x(34f), y(44f), x(34f), y(37f))
            cubicTo(x(34f), y(27f), x(40f), y(21f), x(50f), y(21f))
            lineTo(x(63f), y(21f))
            close()
        }

        val gBrush = Brush.linearGradient(
            colorStops = arrayOf(
                0.0f to Color(0xFFEAF7FF),
                0.35f to Color(0xFFC2E2FF),
                0.68f to Color(0xFF7194FF),
                1.0f to Color(0xFF9E4CFF)
            ),
            start = Offset(x(22f), y(58f)),
            end = Offset(x(70f), y(10f))
        )

        withTransform({
            scale(
                scaleX = 0.85f + 0.15f * emblemProgress,
                scaleY = 0.85f + 0.15f * emblemProgress,
                pivot = Offset(x(45f), y(36f))
            )
        }) {
            drawPath(
                path = gPath,
                brush = gBrush,
                alpha = emblemProgress
            )

            // Crisp cyan-blue rim highlight along upper-left edge of 'G'
            drawPath(
                path = gPath,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF6AE0FF).copy(alpha = 0.8f * emblemProgress),
                        Color.Transparent,
                        Color(0xFFB366FF).copy(alpha = 0.6f * emblemProgress)
                    ),
                    start = Offset(x(20f), y(12f)),
                    end = Offset(x(68f), y(60f))
                ),
                style = Stroke(width = w * 0.008f, join = StrokeJoin.Round)
            )

            // Animated shimmer sweeping across the 'G'
            clipPath(gPath) {
                val sx = w * sheenShift
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.42f * emblemProgress),
                            Color.Transparent
                        ),
                        start = Offset(sx - w * 0.14f, 0f),
                        end = Offset(sx + w * 0.14f, h)
                    )
                )
            }
        }

        // 3. Perspective sleepers/rails on lower right cleanly starting past 'G' edge
        val railAlpha = trainProgress
        val topRail = Path().apply {
            moveTo(x(61f), y(50f))
            quadraticTo(x(72f), y(51.5f), x(82f), y(61f))
        }
        val botRail = Path().apply {
            moveTo(x(57f), y(58.5f))
            quadraticTo(x(68f), y(57.5f), x(77f), y(63f))
        }
        drawPath(
            path = topRail,
            brush = Brush.horizontalGradient(
                listOf(Color(0xFF478BFF).copy(alpha = railAlpha), Color(0xFFA84DFF).copy(alpha = railAlpha))
            ),
            style = Stroke(width = w * 0.013f, cap = StrokeCap.Round)
        )
        drawPath(
            path = botRail,
            brush = Brush.horizontalGradient(
                listOf(Color(0xFF4A7BFF).copy(alpha = railAlpha), Color(0xFFBC54FF).copy(alpha = railAlpha))
            ),
            style = Stroke(width = w * 0.014f, cap = StrokeCap.Round)
        )
        // Sleepers
        listOf(
            Triple(63f, 52.5f, 66.5f),
            Triple(69f, 55.2f, 72.5f)
        ).forEach { (sx1, sy, sx2) ->
            drawLine(
                color = Color(0xFF7B8FFF).copy(alpha = 0.72f * railAlpha),
                start = Offset(x(sx1), y(sy)),
                end = Offset(x(sx2), y(sy + 4.2f)),
                strokeWidth = w * 0.01f,
                cap = StrokeCap.Round
            )
        }

        // 4. Sweeping left magenta-cyan orbital ribbon swoosh
        val leftSwoosh = Path().apply {
            moveTo(x(26f), y(24f))
            cubicTo(x(4f), y(38f), x(2f), y(56f), x(26f), y(45f))
            quadraticTo(x(38f), y(39f), x(52f), y(35f))
        }
        drawPath(
            path = leftSwoosh,
            brush = Brush.linearGradient(
                colorStops = arrayOf(
                    0.0f to Color(0xFFB54DFF),
                    0.45f to Color(0xFF5D7DFF),
                    1.0f to Color(0xFF62D4FF)
                ),
                start = Offset(x(6f), y(50f)),
                end = Offset(x(50f), y(34f))
            ),
            alpha = emblemProgress,
            style = Stroke(width = w * 0.022f, cap = StrokeCap.Round)
        )

        // 5. Sleek aerodynamic express train emerging through the center-right of the 'G'
        val trainSlideX = -w * 0.28f * (1f - trainProgress)
        val trainSlideY = h * 0.06f * (1f - trainProgress)

        withTransform({
            translate(left = trainSlideX, top = trainSlideY)
        }) {
            val bodyPath = Path().apply {
                moveTo(x(26f), y(43f))
                quadraticTo(x(44f), y(33f), x(64f), y(27f))
                cubicTo(x(70f), y(25.5f), x(75f), y(28f), x(80f), y(36f))
                cubicTo(x(84f), y(42f), x(84f), y(46.5f), x(80f), y(47f))
                lineTo(x(34f), y(47f))
                close()
            }

            drawPath(
                path = bodyPath,
                brush = Brush.linearGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF47B8FF),
                        0.30f to Color(0xFFD7ECFF),
                        0.72f to Color(0xFFFFFFFF),
                        1.0f to Color(0xFFF3EEFF)
                    ),
                    start = Offset(x(26f), y(44f)),
                    end = Offset(x(82f), y(34f))
                ),
                alpha = trainProgress
            )

            // Dark aerodynamic lower chassis band
            val stripePath = Path().apply {
                moveTo(x(26f), y(43f))
                lineTo(x(79f), y(43f))
                lineTo(x(81f), y(46.8f))
                lineTo(x(32f), y(46.8f))
                close()
            }
            drawPath(
                path = stripePath,
                brush = Brush.horizontalGradient(
                    listOf(Color(0xFF10205A), Color(0xFF1E2D73), Color(0xFF3E359B))
                ),
                alpha = trainProgress
            )

            // Sleek wrap-around windshield
            val windshield = Path().apply {
                moveTo(x(61f), y(31.5f))
                quadraticTo(x(69f), y(31f), x(74f), y(34.5f))
                lineTo(x(78.5f), y(40f))
                lineTo(x(66f), y(40f))
                close()
            }
            drawPath(
                path = windshield,
                brush = Brush.linearGradient(
                    listOf(Color(0xFF0A1438), Color(0xFF1E377D))
                ),
                alpha = trainProgress
            )

            // 4 crisp dark passenger side windows following train perspective
            val windows = listOf(
                Path().apply {
                    moveTo(x(54f), y(34f)); lineTo(x(59.5f), y(32.5f))
                    lineTo(x(62f), y(40f)); lineTo(x(55.5f), y(40.5f)); close()
                },
                Path().apply {
                    moveTo(x(47.5f), y(36f)); lineTo(x(52.5f), y(34.5f))
                    lineTo(x(54f), y(40.5f)); lineTo(x(48.5f), y(41f)); close()
                },
                Path().apply {
                    moveTo(x(41f), y(38.2f)); lineTo(x(46f), y(36.6f))
                    lineTo(x(47f), y(41.2f)); lineTo(x(42f), y(41.7f)); close()
                },
                Path().apply {
                    moveTo(x(35f), y(40.3f)); lineTo(x(39.5f), y(38.7f))
                    lineTo(x(40.5f), y(41.8f)); lineTo(x(36f), y(42.2f)); close()
                }
            )
            windows.forEach { win ->
                drawPath(path = win, color = Color(0xFF0C1842), alpha = trainProgress)
            }

            // Twin warm glowing headlights on the aerodynamic nose
            val hl1 = Offset(x(71f), y(43.2f))
            val hl2 = Offset(x(81.5f), y(43.4f))

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFD18A).copy(alpha = 0.65f * headlightGlow * trainProgress),
                        Color.Transparent
                    ),
                    center = hl1,
                    radius = w * 0.04f
                ),
                center = hl1,
                radius = w * 0.04f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFD18A).copy(alpha = 0.65f * headlightGlow * trainProgress),
                        Color.Transparent
                    ),
                    center = hl2,
                    radius = w * 0.045f
                ),
                center = hl2,
                radius = w * 0.045f
            )

            drawOval(
                color = Color(0xFFFFF3DC).copy(alpha = trainProgress),
                topLeft = Offset(hl1.x - w * 0.015f, hl1.y - h * 0.01f),
                size = androidx.compose.ui.geometry.Size(w * 0.030f, h * 0.020f)
            )
            drawOval(
                color = Color(0xFFFFF3DC).copy(alpha = trainProgress),
                topLeft = Offset(hl2.x - w * 0.012f, hl2.y - h * 0.01f),
                size = androidx.compose.ui.geometry.Size(w * 0.024f, h * 0.020f)
            )
        }
    }
}
