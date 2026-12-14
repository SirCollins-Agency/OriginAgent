package io.originlabs.originagent.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import io.originlabs.originagent.core.ResponseLength
import io.originlabs.originagent.core.ResponseTone
import io.originlabs.originagent.ui.OriginViewModel
import io.originlabs.originagent.ui.components.GhostAction
import io.originlabs.originagent.ui.components.GlassCard
import io.originlabs.originagent.ui.components.GradientAction
import io.originlabs.originagent.ui.components.IconTile
import io.originlabs.originagent.ui.components.OriginSegmented
import io.originlabs.originagent.ui.components.StatusPill
import io.originlabs.originagent.ui.icons.OriginIcons
import io.originlabs.originagent.ui.theme.ODL

/**
 * Personalisation is stated, not inferred.
 *
 * The profile is a small, editable instruction block kept in app-private
 * storage. It is added to the prompt for an on-device model or an endpoint the
 * person configured. Clearing it returns Origin to neutral instructions; no
 * behavioural profile is ever built in the background.
 */
@Composable
fun PersonalisationScreen(viewModel: OriginViewModel) {
    val current = viewModel.profile
    var displayName by remember { mutableStateOf(current.displayName) }
    var pronouns by remember { mutableStateOf(current.pronouns) }
    var about by remember { mutableStateOf(current.about) }
    var boundaries by remember { mutableStateOf(current.boundaries) }
    var toneIndex by rememberSaveable {
        mutableIntStateOf(ResponseTone.entries.indexOf(current.tone).coerceAtLeast(0))
    }
    var lengthIndex by rememberSaveable {
        mutableIntStateOf(ResponseLength.entries.indexOf(current.length).coerceAtLeast(0))
    }
    val tones = ResponseTone.entries
    val lengths = ResponseLength.entries

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text(
                    text = "PERSONALISATION",
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.Violet,
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = "How Origin should meet you",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ODL.Text,
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = "A small profile you write yourself. It is added to every model prompt and " +
                        "never inferred from your behaviour.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ODL.TextMuted,
                )
            }
        }

        item {
            GlassCard(contentPadding = 18.dp, glow = ODL.Violet) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconTile(OriginIcons.WandSparkles, ODL.Violet, size = 38.dp, iconSize = 17.dp)
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = if (current.isEmpty) "Neutral instructions" else "Profile active",
                            style = MaterialTheme.typography.titleMedium,
                            color = ODL.Text,
                        )
                        Text(
                            text = if (current.updatedAt > 0L) {
                                "Saved on this device"
                            } else {
                                "Nothing stated yet"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = ODL.TextMuted,
                        )
                    }
                    StatusPill(
                        text = if (current.isEmpty) "Neutral" else "Stated",
                        color = if (current.isEmpty) ODL.TextMuted else ODL.Violet,
                    )
                }
            }
        }

        item {
            GlassCard(contentPadding = 18.dp) {
                Column {
                    OriginField(
                        value = displayName,
                        onValueChange = { displayName = it },
                        label = "What should Origin call you?",
                        placeholder = "Name or nickname",
                        leadingIcon = OriginIcons.User,
                    )
                    Spacer(Modifier.height(9.dp))
                    OriginField(
                        value = pronouns,
                        onValueChange = { pronouns = it },
                        label = "Pronouns · optional",
                        placeholder = "she/her, he/him, they/them",
                        leadingIcon = OriginIcons.User,
                    )
                    Spacer(Modifier.height(13.dp))
                    Text(
                        text = "TONE",
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.TextMuted,
                    )
                    Spacer(Modifier.height(6.dp))
                    OriginSegmented(
                        options = tones.map { it.label },
                        selected = toneIndex.coerceIn(0, tones.lastIndex),
                        onSelect = { toneIndex = it },
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "LENGTH",
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.TextMuted,
                    )
                    Spacer(Modifier.height(6.dp))
                    OriginSegmented(
                        options = lengths.map { it.label },
                        selected = lengthIndex.coerceIn(0, lengths.lastIndex),
                        onSelect = { lengthIndex = it },
                    )
                    Spacer(Modifier.height(13.dp))
                    OriginField(
                        value = about,
                        onValueChange = { about = it },
                        label = "About you · what should be understood",
                        placeholder = "Work, interests, the way you think. Kept on this device.",
                        leadingIcon = OriginIcons.BookOpen,
                        singleLine = false,
                    )
                    Spacer(Modifier.height(9.dp))
                    OriginField(
                        value = boundaries,
                        onValueChange = { boundaries = it },
                        label = "Boundaries · what not to do",
                        placeholder = "Do not flatter me. Ask before assuming. Avoid jargon.",
                        leadingIcon = OriginIcons.ShieldCheck,
                        singleLine = false,
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        GradientAction(
                            text = "Save profile",
                            onClick = {
                                viewModel.savePersonalProfile(
                                    displayName = displayName,
                                    pronouns = pronouns,
                                    tone = tones[toneIndex.coerceIn(0, tones.lastIndex)],
                                    length = lengths[lengthIndex.coerceIn(0, lengths.lastIndex)],
                                    about = about,
                                    boundaries = boundaries,
                                )
                            },
                            icon = OriginIcons.Check,
                            modifier = Modifier.weight(1f),
                        )
                        GhostAction(
                            text = "Clear",
                            onClick = {
                                viewModel.clearPersonalProfile()
                                displayName = ""
                                pronouns = ""
                                about = ""
                                boundaries = ""
                                toneIndex = 0
                                lengthIndex = 1
                            },
                            icon = OriginIcons.Trash2,
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "WHAT A MODEL RECEIVES",
                style = MaterialTheme.typography.labelSmall,
                color = ODL.TextMuted,
            )
        }

        item {
            GlassCard(contentPadding = 16.dp) {
                Column {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ODL.SurfaceSunken.copy(alpha = 0.6f))
                            .border(1.dp, ODL.LineSoft, RoundedCornerShape(14.dp))
                            .padding(13.dp),
                    ) {
                        Text(
                            text = viewModel.profile.systemBlock().ifBlank {
                                "Neutral instructions. Origin answers directly, without a stated tone or personal context."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = ODL.TextSecondary,
                        )
                    }
                    Spacer(Modifier.height(9.dp))
                    Text(
                        text = "This block is inserted into the prompt on this device. When a remote endpoint " +
                            "is selected, ranked memory is not attached; the profile is, because you wrote it.",
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.TextMuted,
                    )
                }
            }
        }
    }
}
