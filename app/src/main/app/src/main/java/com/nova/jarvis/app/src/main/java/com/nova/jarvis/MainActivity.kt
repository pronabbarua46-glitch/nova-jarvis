package com.nova.jarvis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.nova.jarvis.ui.navigation.NovaRoot
import com.nova.jarvis.ui.theme.NovaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as NovaApplication).container
        setContent {
            NovaTheme {
                NovaRoot(container)
            }
        }
    }
}
