package com.gatix.presentation.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AnimatedSplashScreen(
    onAnimationFinished: () -> Unit
) {
    val arcReveal = remember { Animatable(0f) }
    val emblemProgress = remember { Animatable(0f) }
    val trainProgress = remember { Animatable(0f) }
    val viaductTrainProgress = remember { Animatable(0f) }

    val wordmarkAlpha = remember { Animatable(0f) }
    val wordmarkOffset = remember { Animatable(24f) }

    val subtitleAlpha = remember { Animatable(0f) }
    val dividerScale = remember { Animatable(0f) }
    val featuresAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // 1. Background neon arcs sweep in & scenic viaduct train glides smoothly
        launch {
            arcReveal.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
        }
        launch {
            viaductTrainProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 3600, easing = CubicBezierEasing(0.18f, 0.0f, 0.25f, 1.0f))
            )
        }

        // 2. Sculpted 'G' emblem fades & springs in
        delay(180)
        launch {
            emblemProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.72f,
                    stiffness = Spring.StiffnessLow
                )
            )
        }

        // 3. Express train rockets through the 'G' into lock-in position
        delay(260)
        launch {
            trainProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 820,
                    easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
                )
            )
        }

        // 4. 'GatiX' wordmark slides up
        delay(540)
        launch {
            wordmarkAlpha.animateTo(1f, tween(600))
        }
        launch {
            wordmarkOffset.animateTo(0f, tween(650, easing = FastOutSlowInEasing))
        }

        // 5. Hairline dividers expand & 'INDIAN RAILWAY COMPANION' appears
        delay(320)
        launch {
            dividerScale.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
        }
        launch {
            subtitleAlpha.animateTo(1f, tween(550))
        }

        // 6. Track icon & 'Track • Book • Explore • Assist' fade in
        delay(280)
        launch {
            featuresAlpha.animateTo(1f, tween(550))
        }

        delay(1650)
        onAnimationFinished()
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        SplashBackground(
            viaductTrainProgress = viaductTrainProgress.value,
            arcReveal = arcReveal.value
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .offset(y = (-36).dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GatiXLogo(
                emblemProgress = emblemProgress.value,
                trainProgress = trainProgress.value,
                modifier = Modifier.width(265.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Wordmark: bold italic 'Gati' (white) + 'X' (full magenta → violet → cyan gradient)
            val xGradient = Brush.linearGradient(
                colorStops = arrayOf(
                    0.0f to Color(0xFFFF4CF0),
                    0.48f to Color(0xFF8C56FF),
                    1.0f to Color(0xFF31C2FF)
                )
            )
            Row(
                modifier = Modifier
                    .alpha(wordmarkAlpha.value)
                    .offset(y = wordmarkOffset.value.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Gati",
                    fontSize = 62.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = (-1).sp,
                    color = Color.White
                )
                Text(
                    text = "X",
                    fontSize = 62.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    style = androidx.compose.ui.text.TextStyle(brush = xGradient)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Flanking gradient hairlines + 'INDIAN RAILWAY COMPANION'
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .alpha(subtitleAlpha.value),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                GradientHairline(
                    isLeft = true,
                    modifier = Modifier
                        .weight(1f)
                        .height(2.dp)
                        .scale(scaleX = dividerScale.value, scaleY = 1f)
                )
                Text(
                    text = "INDIAN RAILWAY COMPANION",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 2.6.sp,
                    color = Color(0xFFE5ECFF),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                GradientHairline(
                    isLeft = false,
                    modifier = Modifier
                        .weight(1f)
                        .height(2.dp)
                        .scale(scaleX = dividerScale.value, scaleY = 1f)
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Perspective railway track glyph
            RailwayTrackIcon(
                modifier = Modifier
                    .size(width = 40.dp, height = 24.dp)
                    .alpha(featuresAlpha.value)
                    .scale(0.85f + 0.15f * featuresAlpha.value)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Track  •  Book  •  Explore  •  Assist",
                fontSize = 13.sp,
                fontStyle = FontStyle.Italic,
                letterSpacing = 0.6.sp,
                color = Color(0xFFD6E0FF),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .alpha(featuresAlpha.value)
                    .offset(y = (8 * (1f - featuresAlpha.value)).dp)
            )
        }
    }
}

@Composable
private fun GradientHairline(
    isLeft: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val brush = if (isLeft) {
            Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFFB5C7FF)))
        } else {
            Brush.horizontalGradient(listOf(Color(0xFFB5C7FF), Color.Transparent))
        }
        drawLine(
            brush = brush,
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width, size.height / 2f),
            strokeWidth = 2f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun RailwayTrackIcon(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val color = Color(0xFFEAF0FF)

        // Left & right converging rails
        drawLine(color, Offset(w * 0.40f, 0f), Offset(w * 0.14f, h), strokeWidth = 3.2f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.60f, 0f), Offset(w * 0.86f, h), strokeWidth = 3.2f, cap = StrokeCap.Round)

        // Perspective sleepers
        listOf(0.24f to 0.24f, 0.52f to 0.16f, 0.84f to 0.06f).forEach { (yf, inset) ->
            drawLine(
                color = color,
                start = Offset(w * inset, h * yf),
                end = Offset(w * (1f - inset), h * yf),
                strokeWidth = 2.8f + yf * 1.4f,
                cap = StrokeCap.Round
            )
        }
    }
}
