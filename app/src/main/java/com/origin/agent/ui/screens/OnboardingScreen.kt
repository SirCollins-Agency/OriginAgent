package com.origin.agent.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun OnboardingScreen(onComplete: (name: String, mode: String) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var mode by rememberSaveable { mutableStateOf("Guest") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Text("Origin Agent", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.SemiBold)
        Text("The Universal Adaptive Agent", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Text(
            "A local-first, modular intelligence environment. Start in Guest Mode — no registration required.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Choose mode", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = mode == "Guest", onClick = { mode = "Guest" }, label = { Text("Guest Mode") })
                    FilterChip(selected = mode == "Membership", onClick = { mode = "Membership" }, label = { Text("Membership (optional)") })
                }
                Text(
                    if (mode == "Guest") "Local-first core functionality. No account needed. Your data stays on device."
                    else "Optional OneOrigin ecosystem services. Local data remains yours and is never held hostage.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("What should Origin call you? (optional)") },
            singleLine = true
        )

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("v0.0.1 foundation includes", style = MaterialTheme.typography.titleMedium)
                Text("• Explore as a first-class module")
                Text("• Interaction, Spaces, Projects, Library")
                Text("• Local-first inline chat (edit/copy/save/resend)")
                Text("• Model Hub / Trust / Settings foundations")
                Text("• QVAC + Fastlane integration strategy")
            }
        }

        Button(onClick = { onComplete(name.trim(), mode) }, modifier = Modifier.fillMaxWidth()) {
            Text("Enter Origin Agent")
        }
        Text(
            "Android 8.0+ target. Capabilities adapt to device resources.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
