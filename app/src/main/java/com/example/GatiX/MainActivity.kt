package com.example.GatiX

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gatix.di.AppModule
import com.gatix.domain.model.ThemeMode
import com.gatix.presentation.navigation.AppNavigation
import com.gatix.presentation.splash.AnimatedSplashScreen
import com.gatix.presentation.theme.GatiXTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AppModule.init(applicationContext)

        setContent {
            val themeMode by AppModule.settingsUseCase
                .observeThemeMode()
                .collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)

            GatiXTheme(themeMode = themeMode) {
                GatiXApp()
            }
        }
    }
}

@Composable
fun GatiXApp() {
    var showSplash by remember { mutableStateOf(true) }

    Crossfade(
        targetState = showSplash,
        animationSpec = tween(durationMillis = 450),
        label = "SplashTransition"
    ) { showingSplash ->
        if (showingSplash) {
            AnimatedSplashScreen(
                onAnimationFinished = { showSplash = false }
            )
        } else {
            AppNavigation()
        }
    }
}
