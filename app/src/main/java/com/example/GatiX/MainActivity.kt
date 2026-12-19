package com.example.GatiX

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.gatix.presentation.navigation.AppNavigation
import com.gatix.presentation.splash.AnimatedSplashScreen
import com.gatix.presentation.theme.GatiXTheme


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            GatiXTheme {
                GatiXApp()
            }
        }
    }
}
@Composable
fun GatiXApp() {
    var showSplash by remember { mutableStateOf(true) }

    GatiXTheme {
        if (showSplash) {
            AnimatedSplashScreen(
                onAnimationFinished = {
                    showSplash = false
                }
            )
        } else {
            AppNavigation()
        }
    }
}
@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
        Greeting("Android")

}


@Composable
fun ThemePreview() {
    GatiXTheme(darkTheme = true) {
        Text(
            text = "GatiX Dark",
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}