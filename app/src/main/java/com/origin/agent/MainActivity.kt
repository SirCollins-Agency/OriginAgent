package com.origin.agent

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.origin.agent.data.OriginStore
import com.origin.agent.ui.OriginAgentRoot
import com.origin.agent.ui.theme.OriginTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = (application as OriginAgentApp).store
        setContent {
            OriginTheme(themeMode = store.themeMode, dynamicColor = store.dynamicColor) {
                OriginAgentRoot(store = store)
            }
        }
    }
}
