
package com.gatix.presentation.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
    val logoScale = remember { Animatable(0.65f) }
    val logoAlpha = remember { Animatable(0f) }
    val logoOffset = remember { Animatable(25f) }

    val textAlpha = remember { Animatable(0f) }
    val taglineAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            logoScale.animateTo(
                1f,
                spring(
                    dampingRatio = 0.65f,
                    stiffness = Spring.StiffnessLow
                )
            )
        }

        launch {
            logoAlpha.animateTo(1f, tween(1000))
        }

        launch {
            logoOffset.animateTo(
                0f,
                tween(900, easing = FastOutSlowInEasing)
            )
        }

        delay(1100)

        launch {
            textAlpha.animateTo(1f, tween(800))
        }

        delay(400)

        taglineAlpha.animateTo(1f, tween(700))

        delay(1800)

        onAnimationFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF080D1C),
                        Color(0xFF11143A),
                        Color(0xFF17104A)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GatiXLogo(
                modifier = Modifier
                    .size(180.dp)
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value)
                    .offset(y = logoOffset.value.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "GatiX",
                fontSize = 46.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                letterSpacing = 1.sp,
                modifier = Modifier.alpha(textAlpha.value)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "INDIAN RAILWAY COMPANION",
                fontSize = 12.sp,
                letterSpacing = 3.sp,
                color = Color(0xFFB9B9F8),
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(taglineAlpha.value)
            )

            Spacer(modifier = Modifier.height(35.dp))

            Text(
                text = "TRACK  •  BOOK  •  EXPLORE  •  ASSIST",
                fontSize = 11.sp,
                letterSpacing = 1.sp,
                color = Color(0xFFA5B0C8),
                modifier = Modifier.alpha(taglineAlpha.value)
            )
        }
    }
}
