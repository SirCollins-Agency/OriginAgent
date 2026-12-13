package io.originlabs.originagent.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import io.originlabs.originagent.core.AccessMode
import io.originlabs.originagent.core.AppwriteConfig
import io.originlabs.originagent.ui.OriginViewModel
import io.originlabs.originagent.ui.components.GhostAction
import io.originlabs.originagent.ui.components.GlassCard
import io.originlabs.originagent.ui.components.GradientAction
import io.originlabs.originagent.ui.components.OriginSigil
import io.originlabs.originagent.ui.components.StatusPill
import io.originlabs.originagent.ui.theme.ODL

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    viewModel: OriginViewModel,
    onDismiss: () -> Unit,
) {
    var showAuth by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel.identity.mode) {
        if (viewModel.identity.mode == AccessMode.MEMBER) showAuth = false
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = ODL.Surface,
        scrimColor = Color.Black.copy(alpha = 0.62f),
    ) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 36.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OriginSigil(diameter = 40.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineSmall,
                        color = ODL.Text,
                    )
                    Text(
                        text = "Identity, privacy and build",
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.TextMuted,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = ODL.TextMuted,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 20.dp) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Identity",
                            style = MaterialTheme.typography.titleMedium,
                            color = ODL.Text,
                        )
                        Spacer(Modifier.weight(1f))
                        StatusPill(
                            text = if (viewModel.identity.mode == AccessMode.MEMBER) "Member" else "Guest",
                            color = if (viewModel.identity.mode == AccessMode.MEMBER) ODL.Sky else ODL.Mint,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = when {
                            viewModel.identity.mode == AccessMode.MEMBER ->
                                viewModel.identity.email ?: "Signed-in member"
                            else ->
                                "Guest Mode. Everything works on this device without an account; sign in only for membership identity."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = ODL.TextSecondary,
                    )
                    Spacer(Modifier.height(16.dp))
                    if (viewModel.identity.mode == AccessMode.MEMBER) {
                        GhostAction(
                            text = "Sign out",
                            onClick = { viewModel.signOut() },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        GradientAction(
                            text = "Sign in or create account",
                            onClick = {
                                viewModel.clearNotice()
                                showAuth = true
                            },
                            enabled = !viewModel.busy,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 20.dp) {
                Column {
                    Text(
                        text = "Local-first contract",
                        style = MaterialTheme.typography.titleMedium,
                        color = ODL.Text,
                    )
                    Spacer(Modifier.height(10.dp))
                    ContractRow("Data stays local", "Memory, Spaces and conversation are stored on this device.")
                    ContractRow("No silent scraping", "Chat does not quietly become memory; you choose what to keep.")
                    ContractRow("Portable by design", "JSON export and import work without an account.")
                    ContractRow("Replaceable backend", "Appwrite is reached through one client seam, not the UI.")
                }
            }

            Spacer(Modifier.height(14.dp))

            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 20.dp) {
                Column {
                    Text(
                        text = "About this build",
                        style = MaterialTheme.typography.titleMedium,
                        color = ODL.Text,
                    )
                    Spacer(Modifier.height(10.dp))
                    InfoRow("Version", AppwriteConfig.APP_VERSION)
                    InfoRow("Project", AppwriteConfig.PROJECT_NAME)
                    InfoRow("Region", "Appwrite Cloud · fra")
                    InfoRow("Endpoint", AppwriteConfig.ENDPOINT)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Ring 0 baseline and a Ring 1 interaction shell. Generative models, planning, tools and automation are not in this build.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ODL.TextMuted,
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Text(
                text = "Copyright 2026 OriginLabs. Proprietary software.",
                style = MaterialTheme.typography.labelSmall,
                color = ODL.TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    if (showAuth) {
        AuthDialog(
            busy = viewModel.busy,
            message = viewModel.notice,
            onDismiss = {
                viewModel.clearNotice()
                showAuth = false
            },
            onSignIn = { email, password -> viewModel.signIn(email, password) },
            onSignUp = { name, email, password -> viewModel.signUp(name, email, password) },
        )
    }
}

@Composable
private fun ContractRow(title: String, body: String) {
    Row(Modifier.padding(vertical = 5.dp)) {
        Box(
            Modifier
                .padding(top = 6.dp)
                .size(5.dp)
                .clip(CircleShape)
                .background(ODL.Mint),
        )
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = ODL.Text,
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = ODL.TextMuted,
            )
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.padding(vertical = 3.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ODL.TextMuted,
            modifier = Modifier.width(78.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = ODL.TextSecondary,
        )
    }
}

@Composable
private fun AuthDialog(
    busy: Boolean,
    message: String?,
    onDismiss: () -> Unit,
    onSignIn: (String, String) -> Unit,
    onSignUp: (String, String, String) -> Unit,
) {
    var createMode by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ODL.SurfaceRaised,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = if (createMode) "Create membership" else "Sign in",
                style = MaterialTheme.typography.headlineSmall,
                color = ODL.Text,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Membership is optional. Local data stays on this device either way.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ODL.TextMuted,
                )
                if (createMode) {
                    AuthField(value = name, onValueChange = { name = it }, label = "Name")
                }
                AuthField(value = email, onValueChange = { email = it }, label = "Email")
                AuthField(
                    value = password,
                    onValueChange = { password = it },
                    label = "Password",
                    password = true,
                )
                TextButton(
                    onClick = {
                        createMode = !createMode
                    },
                    enabled = !busy,
                ) {
                    Text(
                        text = if (createMode) "I already have an account" else "Create a new account instead",
                        color = ODL.Mint,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
                if (message != null) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.labelMedium,
                        color = ODL.Rose,
                    )
                }
            }
        },
        confirmButton = {
            GradientAction(
                text = if (createMode) "Create" else "Sign in",
                onClick = {
                    if (createMode) onSignUp(name, email, password) else onSignIn(email, password)
                },
                enabled = !busy && email.isNotBlank() && password.isNotBlank(),
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !busy) {
                Text("Cancel", color = ODL.TextMuted)
            }
        },
    )
}

@Composable
private fun AuthField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    password: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        visualTransformation = if (password) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ODL.Mint.copy(alpha = 0.7f),
            unfocusedBorderColor = ODL.Line,
            focusedLabelColor = ODL.Mint,
            unfocusedLabelColor = ODL.TextMuted,
            focusedContainerColor = ODL.Surface,
            unfocusedContainerColor = ODL.Surface,
            cursorColor = ODL.Mint,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
}
