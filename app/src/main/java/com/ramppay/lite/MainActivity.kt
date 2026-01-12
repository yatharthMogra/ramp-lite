package com.ramppay.lite

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.ramppay.lite.ui.navigation.RampPayNavHost

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RampPayApp(app = application as App)
        }
    }
}

@Composable
private fun RampPayApp(app: App) {
    Surface(modifier = Modifier, color = MaterialTheme.colorScheme.background) {
        RampPayNavHost(app.appContainer)
    }
}
