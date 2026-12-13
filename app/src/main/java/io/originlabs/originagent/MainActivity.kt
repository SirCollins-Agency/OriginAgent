package io.originlabs.originagent

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.originlabs.originagent.ui.OriginApp
import io.originlabs.originagent.ui.theme.OriginAgentTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            OriginAgentTheme {
                OriginApp()
            }
        }
    }
}
