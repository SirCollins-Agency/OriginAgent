package com.origin.agent.ui.screens

import com.origin.agent.ui.icons.OriginGlyphs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.origin.agent.ui.components.OriginCard

@Composable
fun OnboardingScreen(onComplete: (name: String, mode: String) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var mode by rememberSaveable { mutableStateOf("Guest") }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(Modifier.height(24.dp))
            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp)) {
                Icon(OriginGlyphs.Origin, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(16.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Origin Agent", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.SemiBold)
                Text("A universal, adaptive intelligence environment.", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Text(
                    "Local-first, trustworthy, and built to help you accomplish meaningful work — with you in control.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OriginCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("How would you like to begin?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("Guest Mode gives you full local core functionality. No account required.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    RowButtons(mode = mode, onMode = { mode = it })
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Your name (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            OriginCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("What you get now", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Bullet("A calm, capable local-first workspace")
                    Bullet("Spaces, Projects, and Library to organize real work")
                    Bullet("Trust controls you can see and change")
                    Bullet("Model Hub: download/import/load/unload local models")
                    Bullet("A foundation that grows by rings — without lock-in")
                }
            }

            Spacer(Modifier.height(8.dp))
            Button(onClick = { onComplete(name.trim(), mode) }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text("Continue")
            }
            Text(
                "By continuing you keep full local control. Optional membership/ecosystem services can be added later — never required.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun RowButtons(mode: String, onMode: (String) -> Unit) {
    androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (mode == "Guest") Button(onClick = { onMode("Guest") }) { Text("Guest Mode") } else FilledTonalButton(onClick = { onMode("Guest") }) { Text("Guest Mode") }
        if (mode == "Membership") Button(onClick = { onMode("Membership") }) { Text("Membership") } else FilledTonalButton(onClick = { onMode("Membership") }) { Text("Membership") }
    }
}

@Composable
private fun Bullet(text: String) {
    Text("• $text", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}
