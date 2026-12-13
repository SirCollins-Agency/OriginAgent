package io.originlabs.originagent.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.originlabs.originagent.ui.OriginViewModel
import io.originlabs.originagent.ui.components.OriginSigil
import io.originlabs.originagent.ui.components.Pressable
import io.originlabs.originagent.ui.icons.OriginIcons
import io.originlabs.originagent.ui.theme.ODL
import io.originlabs.originagent.ui.theme.OriginDisplay
import java.time.LocalTime

/**
 * Home is intentionally a single door.
 *
 * Before anything else is revealed, there is exactly one action here: Explore.
 * No shortcuts, no grids, no settings — the rest of the product lives behind
 * that one button, so the first moment stays calm and legible.
 */
@Composable
fun HomeScreen(
    viewModel: OriginViewModel,
    onExplore: () -> Unit,
) {
    val greeting = remember { greetingFor(LocalTime.now().hour) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 112.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            OriginSigil(diameter = 104.dp)

            Spacer(Modifier.height(26.dp))

            Text(
                text = "ORIGIN",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = OriginDisplay,
                    letterSpacing = 8.sp,
                    fontSize = 16.sp,
                ),
                color = ODL.Text,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "PERSONAL AGENT",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 3.sp),
                color = ODL.TextMuted,
            )

            Spacer(Modifier.height(30.dp))

            Text(
                text = "$greeting.",
                style = MaterialTheme.typography.displaySmall,
                color = ODL.Text,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "One place to begin.",
                style = MaterialTheme.typography.displaySmall.copy(brush = AuroraText()),
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(14.dp))

            Text(
                text = "Your agent, Spaces, Nexus and Library are behind one door.",
                style = MaterialTheme.typography.bodyMedium,
                color = ODL.TextSecondary,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(34.dp))

            ExploreButton(onClick = onExplore)

            Spacer(Modifier.height(20.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(ODL.Mint),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${viewModel.accessLabel} Mode · on this device",
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.TextMuted,
                )
            }
        }
    }
}

@Composable
private fun AuroraText(): Brush =
    Brush.linearGradient(listOf(ODL.Mint, ODL.Sky, ODL.Violet))

/**
 * The only control on Home. One large surface, one promise: everything is
 * reachable from here.
 */
@Composable
private fun ExploreButton(onClick: () -> Unit) {
    val shape = RoundedCornerShape(26.dp)
    Pressable(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        ODL.Mint.copy(alpha = 0.20f),
                        ODL.Sky.copy(alpha = 0.16f),
                        ODL.Violet.copy(alpha = 0.14f),
                    ),
                ),
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        ODL.Mint.copy(alpha = 0.65f),
                        ODL.Sky.copy(alpha = 0.38f),
                        ODL.Violet.copy(alpha = 0.30f),
                    ),
                ),
                shape = shape,
            ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(ODL.Mint.copy(alpha = 0.14f))
                    .border(1.dp, ODL.Mint.copy(alpha = 0.34f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = OriginIcons.Compass,
                    contentDescription = null,
                    tint = ODL.Mint,
                    modifier = Modifier.size(23.dp),
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Explore",
                    style = MaterialTheme.typography.titleLarge,
                    color = ODL.Text,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "Agent · Spaces · Nexus · Library",
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.TextSecondary,
                )
            }
            Icon(
                imageVector = OriginIcons.ArrowRight,
                contentDescription = null,
                tint = ODL.Mint,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

private fun greetingFor(hour: Int): String = when (hour) {
    in 5..11 -> "Good morning"
    in 12..16 -> "Good afternoon"
    in 17..21 -> "Good evening"
    else -> "Still awake"
}
