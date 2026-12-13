package io.originlabs.originagent.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.originlabs.originagent.ui.theme.ODL
import io.originlabs.originagent.ui.theme.OriginDisplay

val AuroraBrush: Brush
    @Composable @ReadOnlyComposable
    get() = Brush.linearGradient(listOf(ODL.Mint, ODL.Sky, ODL.Violet))

/** Ambient background: near-black canvas with two slow aurora fields. */
@Composable
fun AuroraBackdrop(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "aurora")
    val drift by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(26000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "drift",
    )

    val top = ODL.Void
    val bottom = ODL.Abyss
    val mint = ODL.Mint
    val violet = ODL.Violet
    val sky = ODL.Sky

    Canvas(modifier.fillMaxSize()) {
        drawRect(Brush.verticalGradient(listOf(top, bottom, top)))
        val unit = size.maxDimension
        val mintCenter = Offset(
            x = size.width * (0.86f + 0.06f * drift),
            y = size.height * (0.08f + 0.03f * drift),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(mint.copy(alpha = 0.13f), Color.Transparent),
                center = mintCenter,
                radius = unit * 0.52f,
            ),
            radius = unit * 0.52f,
            center = mintCenter,
        )
        val violetCenter = Offset(
            x = size.width * (0.06f - 0.05f * drift),
            y = size.height * (0.66f + 0.04f * drift),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(violet.copy(alpha = 0.10f), Color.Transparent),
                center = violetCenter,
                radius = unit * 0.48f,
            ),
            radius = unit * 0.48f,
            center = violetCenter,
        )
        val skyCenter = Offset(
            x = size.width * (0.5f + 0.1f * drift),
            y = size.height * 0.98f,
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(sky.copy(alpha = 0.07f), Color.Transparent),
                center = skyCenter,
                radius = unit * 0.42f,
            ),
            radius = unit * 0.42f,
            center = skyCenter,
        )
    }
}

/** The Origin sigil: nested orbits with a bright core, slowly turning. */
@Composable
fun OriginSigil(
    diameter: Dp,
    modifier: Modifier = Modifier,
    animated: Boolean = true,
    colors: List<Color> = listOf(ODL.Mint, ODL.Sky, ODL.Violet),
) {
    val transition = rememberInfiniteTransition(label = "sigil")
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(28000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "spin",
    )
    val angle = if (animated) spin else 0f

    Canvas(modifier.size(diameter)) {
        val radius = this.size.minDimension / 2f
        val stroke = (radius * 0.085f).coerceAtLeast(1f)
        val core = radius * 0.30f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(colors[0].copy(alpha = 0.30f), Color.Transparent),
                center = center,
                radius = radius,
            ),
            radius = radius * 0.92f,
        )

        rotate(angle) {
            drawArc(
                brush = Brush.sweepGradient(listOf(colors[0], colors[1], colors[2], colors[0])),
                startAngle = 18f,
                sweepAngle = 128f,
                useCenter = false,
                topLeft = Offset(stroke / 2f, stroke / 2f),
                size = Size(this@Canvas.size.width - stroke, this@Canvas.size.height - stroke),
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawArc(
                color = colors[2].copy(alpha = 0.55f),
                startAngle = 196f,
                sweepAngle = 62f,
                useCenter = false,
                topLeft = Offset(stroke / 2f, stroke / 2f),
                size = Size(this@Canvas.size.width - stroke, this@Canvas.size.height - stroke),
                style = Stroke(width = stroke * 0.7f, cap = StrokeCap.Round),
            )
        }

        rotate(-angle * 0.55f) {
            drawArc(
                color = colors[1].copy(alpha = 0.75f),
                startAngle = 300f,
                sweepAngle = 74f,
                useCenter = false,
                topLeft = Offset(radius * 0.40f, radius * 0.40f),
                size = Size(radius * 1.2f, radius * 1.2f),
                style = Stroke(width = stroke * 0.8f, cap = StrokeCap.Round),
            )
        }

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(colors[1].copy(alpha = 0.45f), colors[2].copy(alpha = 0.10f), Color.Transparent),
                center = center,
                radius = core * 2.4f,
            ),
            radius = core * 2.4f,
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, colors[0]),
                center = center,
                radius = core,
            ),
            radius = core,
        )

        rotate(angle) {
            drawCircle(
                color = colors[0],
                radius = stroke * 1.05f,
                center = Offset(center.x + radius * 0.86f, center.y),
            )
        }
    }
}

/** The presence orb on Home: sigil plus breathing halo. */
@Composable
fun PresenceOrb(diameter: Dp, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "orb")
    val breath by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = androidx.compose.animation.core.FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breath",
    )
    val mint = ODL.Mint
    Box(modifier.size(diameter), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val radius = this.size.minDimension / 2f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(mint.copy(alpha = 0.16f), Color.Transparent),
                    center = center,
                    radius = radius,
                ),
                radius = radius * breath,
            )
        }
        OriginSigil(diameter * 0.72f)
    }
}

/** Frosted panel with a lit top edge. */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(26.dp),
    glow: Color? = null,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 20.dp,
    content: @Composable () -> Unit,
) {
    Box(
        modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        ODL.SurfaceRaised.copy(alpha = 0.92f),
                        ODL.Surface.copy(alpha = 0.96f),
                    ),
                ),
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(ODL.LineBright, ODL.LineSoft),
                ),
                shape = shape,
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                },
            ),
    ) {
        if (glow != null) {
            Box(
                Modifier
                    .matchParentSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(glow.copy(alpha = 0.12f), Color.Transparent),
                            center = Offset(0f, 0f),
                            radius = 460f,
                        ),
                    ),
            )
        }
        Box(Modifier.padding(contentPadding)) { content() }
    }
}

@Composable
fun GradientAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .then(
                if (enabled) {
                    Modifier.background(AuroraBrush)
                } else {
                    Modifier.background(ODL.SurfaceRaised)
                },
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(10.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = if (enabled) ODL.TextOnAccent else ODL.TextMuted,
        )
    }
}

@Composable
fun GhostAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(ODL.SurfaceRaised.copy(alpha = 0.7f))
            .border(1.dp, ODL.LineSoft, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(10.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = ODL.Text,
        )
    }
}

@Composable
fun StatusPill(
    text: String,
    color: Color = ODL.Mint,
    modifier: Modifier = Modifier,
    dot: Boolean = true,
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.28f), CircleShape)
            .padding(horizontal = 11.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (dot) {
            Box(
                Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(color),
            )
            Spacer(Modifier.width(7.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
fun Tag(text: String, color: Color = ODL.TextSecondary, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = color,
        modifier = modifier
            .clip(RoundedCornerShape(7.dp))
            .background(color.copy(alpha = 0.10f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
    )
}

@Composable
fun SectionHeading(
    eyebrow: String? = null,
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
    ) {
        Column(Modifier.weight(1f)) {
            if (eyebrow != null) {
                Text(
                    text = eyebrow.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.TextMuted,
                )
                Spacer(Modifier.height(4.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = ODL.Text,
            )
        }
        trailing?.invoke()
    }
}

@Composable
fun StatTile(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    GlassCard(modifier = modifier, shape = RoundedCornerShape(20.dp), contentPadding = 16.dp) {
        Column {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = OriginDisplay),
                color = accent,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = ODL.TextMuted,
            )
        }
    }
}

@Composable
fun EmptyState(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        OriginSigil(diameter = 56.dp, animated = false)
        Spacer(Modifier.height(18.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = ODL.Text,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = ODL.TextMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(0.82f),
        )
    }
}

/** Three breathing dots used while the agent composes a reply. */
@Composable
fun ThinkingDots(color: Color = ODL.Mint, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "thinking")
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        repeat(3) { index ->
            val alpha by transition.animateFloat(
                initialValue = 0.25f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(620, delayMillis = index * 160),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "dot$index",
            )
            Box(
                Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = alpha)),
            )
        }
    }
}

enum class NavKind { HOME, AGENT, SPACES, DISCOVER, LIBRARY }

/** Stroke-drawn navigation glyphs, matching the sigil's geometry. */
@Composable
fun NavGlyph(kind: NavKind, tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(23.dp)) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.075f
        val style = Stroke(width = stroke, cap = StrokeCap.Round)
        when (kind) {
            NavKind.HOME -> {
                val path = Path().apply {
                    moveTo(w * 0.16f, h * 0.46f)
                    lineTo(w * 0.5f, h * 0.18f)
                    lineTo(w * 0.84f, h * 0.46f)
                    lineTo(w * 0.84f, h * 0.82f)
                    lineTo(w * 0.16f, h * 0.82f)
                    close()
                }
                drawPath(path, color = tint, style = style)
            }
            NavKind.AGENT -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.15f, h * 0.20f),
                    size = Size(w * 0.70f, h * 0.50f),
                    cornerRadius = CornerRadius(w * 0.22f),
                    style = style,
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.34f, h * 0.70f),
                    end = Offset(w * 0.30f, h * 0.86f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
            }
            NavKind.SPACES -> {
                val gap = w * 0.06f
                val cell = (w - gap * 3f) / 2f
                repeat(2) { row ->
                    repeat(2) { column ->
                        drawRoundRect(
                            color = tint.copy(alpha = if (row == 0 && column == 0) 1f else 0.55f),
                            topLeft = Offset(gap + column * (cell + gap), gap + row * (cell + gap)),
                            size = Size(cell, cell),
                            cornerRadius = CornerRadius(w * 0.10f),
                            style = Stroke(width = stroke * 0.9f),
                        )
                    }
                }
            }
            NavKind.DISCOVER -> {
                drawCircle(color = tint, radius = w * 0.36f, style = style)
                val needle = Path().apply {
                    moveTo(w * 0.62f, h * 0.38f)
                    lineTo(w * 0.55f, h * 0.55f)
                    lineTo(w * 0.38f, h * 0.62f)
                    lineTo(w * 0.45f, h * 0.45f)
                    close()
                }
                drawPath(needle, color = tint, style = Stroke(width = stroke * 0.85f, cap = StrokeCap.Round))
            }
            NavKind.LIBRARY -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.22f, h * 0.16f),
                    size = Size(w * 0.56f, h * 0.68f),
                    cornerRadius = CornerRadius(w * 0.12f),
                    style = style,
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.34f, h * 0.16f),
                    end = Offset(w * 0.34f, h * 0.84f),
                    strokeWidth = stroke * 0.8f,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

@Composable
fun OriginNavBar(
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = listOf(
        "Home" to NavKind.HOME,
        "Agent" to NavKind.AGENT,
        "Spaces" to NavKind.SPACES,
        "Discovery" to NavKind.DISCOVER,
        "Library" to NavKind.LIBRARY,
    )
    Row(
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(ODL.Surface.copy(alpha = 0.94f))
            .border(1.dp, ODL.LineSoft, RoundedCornerShape(24.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        items.forEachIndexed { index, (label, kind) ->
            val active = selected == index
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        if (active) {
                            Brush.verticalGradient(
                                listOf(ODL.Mint.copy(alpha = 0.16f), ODL.Sky.copy(alpha = 0.06f)),
                            )
                        } else {
                            Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                        },
                    )
                    .clickable { onSelect(index) }
                    .padding(vertical = 9.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                NavGlyph(
                    kind = kind,
                    tint = if (active) ODL.Mint else ODL.TextMuted,
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = if (active) ODL.Mint else ODL.TextMuted,
                )
            }
        }
    }
}

/** Rounded, gradient-edged tile used for Space covers. */
@Composable
fun spaceBrush(index: Int): Brush {
    val palettes = listOf(
        listOf(ODL.Mint, ODL.Sky),
        listOf(ODL.Sky, ODL.Violet),
        listOf(ODL.Violet, ODL.Rose),
        listOf(ODL.Amber, ODL.Mint),
    )
    val pair = palettes[index.mod(palettes.size)]
    return Brush.linearGradient(pair.map { it.copy(alpha = 0.24f) } + listOf(ODL.SurfaceRaised.copy(alpha = 0.2f)))
}

@Composable
fun accentFor(index: Int): Color = listOf(ODL.Mint, ODL.Sky, ODL.Violet, ODL.Amber)[index.mod(4)]

@Composable
fun DividerSoft(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(ODL.LineSoft),
    )
}

@Composable
fun GlyphDot(color: Color = ODL.Mint, size: Dp = 8.dp) {
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(color),
    )
}

@Composable
fun AccentText(text: String, style: TextStyle = MaterialTheme.typography.bodyMedium) {
    Text(
        text = text,
        style = style.copy(brush = AuroraBrush),
    )
}
