package io.originlabs.originagent.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.LocalIndication
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.originlabs.originagent.ui.icons.OriginIcons
import io.originlabs.originagent.ui.theme.ODL
import io.originlabs.originagent.ui.theme.OriginDisplay

val AuroraBrush: Brush
    @Composable @ReadOnlyComposable
    get() = Brush.linearGradient(listOf(ODL.Mint, ODL.Sky, ODL.Violet))

val PrimaryBrush: Brush
    @Composable @ReadOnlyComposable
    get() = Brush.linearGradient(listOf(ODL.Mint, ODL.Sky))

/** Ambient background: near-black canvas with restrained aurora fields. */
@Composable
fun AuroraBackdrop(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "aurora")
    val drift by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(38000, easing = LinearEasing),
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
            x = size.width * (0.88f + 0.05f * drift),
            y = size.height * (0.06f + 0.02f * drift),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(mint.copy(alpha = 0.11f), Color.Transparent),
                center = mintCenter,
                radius = unit * 0.50f,
            ),
            radius = unit * 0.50f,
            center = mintCenter,
        )
        val violetCenter = Offset(
            x = size.width * (0.04f - 0.04f * drift),
            y = size.height * (0.62f + 0.03f * drift),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(violet.copy(alpha = 0.08f), Color.Transparent),
                center = violetCenter,
                radius = unit * 0.46f,
            ),
            radius = unit * 0.46f,
            center = violetCenter,
        )
        val skyCenter = Offset(
            x = size.width * (0.55f + 0.08f * drift),
            y = size.height * 1.02f,
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(sky.copy(alpha = 0.05f), Color.Transparent),
                center = skyCenter,
                radius = unit * 0.40f,
            ),
            radius = unit * 0.40f,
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
            animation = tween(30000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "spin",
    )
    val angle = if (animated) spin else 0f

    Canvas(modifier.size(diameter)) {
        val radius = this.size.minDimension / 2f
        val stroke = (radius * 0.08f).coerceAtLeast(1f)
        val core = radius * 0.28f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(colors[0].copy(alpha = 0.26f), Color.Transparent),
                center = center,
                radius = radius,
            ),
            radius = radius * 0.94f,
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
                color = colors[2].copy(alpha = 0.52f),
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
                color = colors[1].copy(alpha = 0.72f),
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
                colors = listOf(colors[1].copy(alpha = 0.38f), colors[2].copy(alpha = 0.08f), Color.Transparent),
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
            animation = tween(4800, easing = FastOutSlowInEasing),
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
                    colors = listOf(mint.copy(alpha = 0.14f), Color.Transparent),
                    center = center,
                    radius = radius,
                ),
                radius = radius * breath,
            )
        }
        OriginSigil(diameter * 0.72f)
    }
}

/**
 * Scale-on-press wrapper. Quiet, instant feedback instead of a heavy ripple;
 * every tappable surface in the product uses it.
 */
@Composable
fun Pressable(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = spring(stiffness = 640f, dampingRatio = 0.72f),
        label = "press",
    )
    Box(
        modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                enabled = enabled,
                onClick = onClick,
            ),
    ) {
        content()
    }
}

/** Frosted panel with a lit top edge. */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(28.dp),
    glow: Color? = null,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 20.dp,
    content: @Composable () -> Unit,
) {
    val surface: Modifier = modifier
        .clip(shape)
        .background(
            Brush.verticalGradient(
                listOf(
                    ODL.SurfaceRaised.copy(alpha = 0.88f),
                    ODL.Surface.copy(alpha = 0.94f),
                ),
            ),
        )
        .border(
            width = 1.dp,
            brush = Brush.verticalGradient(listOf(ODL.LineBright, ODL.LineSoft)),
            shape = shape,
        )

    Box(
        surface.then(
            if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier,
        ),
    ) {
        if (glow != null) {
            Box(
                Modifier
                    .matchParentSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(glow.copy(alpha = 0.10f), Color.Transparent),
                            center = Offset(0f, 0f),
                            radius = 520f,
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
    icon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
) {
    val shape = RoundedCornerShape(18.dp)
    Pressable(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .clip(shape)
            .then(
                if (enabled) {
                    Modifier.background(PrimaryBrush)
                } else {
                    Modifier.background(ODL.SurfaceRaised)
                },
            ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) ODL.TextOnAccent else ODL.TextMuted,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(9.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (enabled) ODL.TextOnAccent else ODL.TextMuted,
            )
            if (trailingIcon != null) {
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = if (enabled) ODL.TextOnAccent else ODL.TextMuted,
                    modifier = Modifier.size(17.dp),
                )
            }
        }
    }
}

@Composable
fun GhostAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    val shape = RoundedCornerShape(18.dp)
    Pressable(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .clip(shape)
            .background(ODL.SurfaceRaised.copy(alpha = 0.66f))
            .border(1.dp, ODL.LineSoft, shape),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ODL.TextSecondary,
                    modifier = Modifier.size(17.dp),
                )
                Spacer(Modifier.width(9.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) ODL.Text else ODL.TextMuted,
            )
        }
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
            .background(color.copy(alpha = 0.10f))
            .border(1.dp, color.copy(alpha = 0.24f), CircleShape)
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
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.09f))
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
    icon: ImageVector? = null,
) {
    GlassCard(modifier = modifier, shape = RoundedCornerShape(22.dp), contentPadding = 16.dp) {
        Column {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(17.dp),
                )
                Spacer(Modifier.height(10.dp))
            }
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
    icon: ImageVector = OriginIcons.Sparkles,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(ODL.SurfaceRaised.copy(alpha = 0.7f))
                .border(1.dp, ODL.LineSoft, RoundedCornerShape(22.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ODL.TextSecondary,
                modifier = Modifier.size(26.dp),
            )
        }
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

/** Round glass control for a single icon. */
@Composable
fun OriginIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = ODL.TextSecondary,
    diameter: Dp = 42.dp,
    iconSize: Dp = 19.dp,
    filled: Boolean = false,
) {
    Pressable(
        onClick = onClick,
        modifier = modifier
            .size(diameter)
            .clip(CircleShape)
            .background(if (filled) ODL.SurfaceRaised else ODL.SurfaceRaised.copy(alpha = 0.62f))
            .border(1.dp, ODL.LineSoft, CircleShape),
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(iconSize),
            )
        }
    }
}

/** Rounded accent tile that gives an icon a place to live. */
@Composable
fun IconTile(
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    iconSize: Dp = 19.dp,
    radius: Dp = 14.dp,
) {
    Box(
        modifier
            .size(size)
            .clip(RoundedCornerShape(radius))
            .background(tint.copy(alpha = 0.11f))
            .border(1.dp, tint.copy(alpha = 0.20f), RoundedCornerShape(radius)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}

/** A small, quiet segmented control. */
@Composable
fun OriginSegmented(
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(ODL.SurfaceRaised.copy(alpha = 0.55f))
            .border(1.dp, ODL.LineSoft, RoundedCornerShape(18.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEachIndexed { index, label ->
            val active = selected == index
            val background by animateColorAsState(
                targetValue = if (active) ODL.Surface else Color.Transparent,
                animationSpec = tween(220),
                label = "segment$index",
            )
            val tint by animateColorAsState(
                targetValue = if (active) ODL.Text else ODL.TextMuted,
                animationSpec = tween(220),
                label = "segmentTint$index",
            )
            Pressable(
                onClick = { onSelect(index) },
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(background)
                    .then(
                        if (active) {
                            Modifier.border(1.dp, ODL.LineSoft, RoundedCornerShape(14.dp))
                        } else {
                            Modifier
                        },
                    ),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = tint,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                )
            }
        }
    }
}

enum class NavKind(val label: String, val icon: ImageVector) {
    HOME("Home", OriginIcons.House),
    AGENT("Agent", OriginIcons.Sparkles),
    SPACES("Spaces", OriginIcons.Layers),
    NEXUS("Nexus", OriginIcons.Compass),
    LIBRARY("Library", OriginIcons.Library),
}

@Composable
fun OriginNavBar(
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    Row(
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(ODL.Surface.copy(alpha = 0.92f))
            .border(1.dp, ODL.LineSoft, RoundedCornerShape(28.dp))
            .padding(horizontal = 7.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        NavKind.entries.forEachIndexed { index, kind ->
            val active = selected == index
            val tint by animateColorAsState(
                targetValue = if (active) ODL.Mint else ODL.TextMuted,
                animationSpec = tween(220),
                label = "navTint$index",
            )
            val scale by animateFloatAsState(
                targetValue = if (active) 1f else 0.94f,
                animationSpec = spring(stiffness = 520f, dampingRatio = 0.7f),
                label = "navScale$index",
            )
            val background by animateColorAsState(
                targetValue = if (active) ODL.Mint.copy(alpha = 0.10f) else Color.Transparent,
                animationSpec = tween(220),
                label = "navBg$index",
            )
            Pressable(
                onClick = {
                    if (!active) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(index)
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(background),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 9.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = kind.icon,
                        contentDescription = kind.label,
                        tint = tint,
                        modifier = Modifier
                            .size(21.dp)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            },
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = kind.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = tint,
                    )
                }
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
    return Brush.linearGradient(pair.map { it.copy(alpha = 0.20f) } + listOf(ODL.SurfaceRaised.copy(alpha = 0.16f)))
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

/** Monospaced block for protocol output and tokens. */
@Composable
fun CodeBlock(text: String, modifier: Modifier = Modifier, maxHeight: Dp = 260.dp) {
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(ODL.SurfaceSunken)
            .border(1.dp, ODL.LineSoft, RoundedCornerShape(18.dp))
            .padding(14.dp),
    ) {
        BasicText(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                fontSize = 11.5.sp,
                lineHeight = 17.sp,
                color = ODL.TextSecondary,
            ),
            modifier = Modifier
                .heightIn(max = maxHeight)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        )
    }
}
