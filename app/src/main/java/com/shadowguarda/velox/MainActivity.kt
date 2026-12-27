package com.shadowguarda.velox

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.shadowguarda.velox.core.navigation.VeloxRoot
import com.shadowguarda.velox.core.ui.theme.VeloxTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val container = (application as VeloxApp).container
        setContent {
            val settings by container.settingsState.collectAsState()
            VeloxTheme(themeMode = settings.themeMode) {
                VeloxRoot(container = container, settings = settings)
            }
        }
    }
}
