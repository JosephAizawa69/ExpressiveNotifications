package com.josephaizawa.expressivenotifications.ui.components

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.josephaizawa.expressivenotifications.ui.theme.LiquidTheme

/**
 * Pure visual tactile press physics (scale dip + subtle glass highlight flush, ZERO vibration).
 */
@Composable
fun Modifier.tactilePress(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.955f,
    highlightColor: Color = LiquidTheme.colors.pressGlow,
): Modifier {
    val isPressed by interactionSource.collectIsPressedAsState()
    val reduceMotion = LiquidTheme.readability.reduceMotion

    val scale by animateFloatAsState(
        targetValue = if (isPressed) (if (reduceMotion) 0.985f else pressedScale) else 1f,
        animationSpec = if (reduceMotion) {
            tween(durationMillis = 80)
        } else {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
            )
        },
        label = "tactile_scale",
    )

    val glowAlpha by animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = tween(durationMillis = if (isPressed) 60 else 180),
        label = "tactile_glow",
    )

    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .drawWithContent {
            drawContent()
            if (glowAlpha > 0.01f) {
                drawRect(color = highlightColor.copy(alpha = highlightColor.alpha * glowAlpha))
            }
        }
}

/**
 * Convenience modifier turning any element into a tactile visual-press clickable surface (no haptics).
 */
@Composable
fun Modifier.tactileClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.955f,
    onClick: () -> Unit,
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    return this
        .tactilePress(interactionSource = interactionSource, pressedScale = pressedScale)
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = onClick,
        )
}

/**
 * Full-screen ambient mesh backdrop with softly drifting orbs and subtle silk/fabric weave.
 */
@Composable
fun LiquidBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LiquidTheme.colors
    val reduceMotion = LiquidTheme.readability.reduceMotion

    val drift1: Float
    val drift2: Float
    if (reduceMotion) {
        drift1 = 0.2f
        drift2 = 0.2f
    } else {
        val infinite = rememberInfiniteTransition(label = "liquid_orbs")
        val anim1 by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12_000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "orb_drift_1",
        )
        val anim2 by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 15_000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "orb_drift_2",
        )
        drift1 = anim1
        drift2 = anim2
    }

    val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.graphicsLayer {
            renderEffect = RenderEffect.createBlurEffect(96f, 96f, Shader.TileMode.CLAMP)
                .asComposeRenderEffect()
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(palette.bgTop, palette.bgMid, palette.bgBottom),
                    start = Offset(0f, 0f),
                    end = Offset(1000f, 2000f),
                ),
            ),
    ) {
        if (palette.showFabricWeave) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 14.dp.toPx()
                val stroke = 2.dp.toPx()
                var startX = -size.height
                while (startX < size.width + size.height) {
                    drawLine(
                        color = palette.fabricStripe,
                        start = Offset(startX, 0f),
                        end = Offset(startX + size.height, size.height),
                        strokeWidth = stroke,
                    )
                    startX += step
                }
            }
        }

        if (!LiquidTheme.readability.reduceTransparency) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .then(blurModifier),
            ) {
                val w = size.width
                val h = size.height
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(palette.orb1, Color.Transparent),
                        center = Offset(w * (0.92f - drift1 * 0.14f), h * (0.08f + drift1 * 0.06f)),
                        radius = w * 0.62f,
                    ),
                    center = Offset(w * (0.92f - drift1 * 0.14f), h * (0.08f + drift1 * 0.06f)),
                    radius = w * 0.62f,
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(palette.orb2, Color.Transparent),
                        center = Offset(w * (0.04f + drift2 * 0.12f), h * (0.42f - drift2 * 0.08f)),
                        radius = w * 0.68f,
                    ),
                    center = Offset(w * (0.04f + drift2 * 0.12f), h * (0.42f - drift2 * 0.08f)),
                    radius = w * 0.68f,
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(palette.orb3, Color.Transparent),
                        center = Offset(w * (0.86f - drift2 * 0.10f), h * (0.86f - drift1 * 0.05f)),
                        radius = w * 0.56f,
                    ),
                    center = Offset(w * (0.86f - drift2 * 0.10f), h * (0.86f - drift1 * 0.05f)),
                    radius = w * 0.56f,
                )
            }
        }

        content()
    }
}

/**
 * Core translucent Liquid Glass surface with specular rim border, sheen, and tactile press bounce.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    pressedScale: Float = 0.965f,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LiquidTheme.colors
    val shape = RoundedCornerShape(cornerRadius)
    val interactionSource = remember { MutableInteractionSource() }
    val isInteractive = onClick != null || onLongClick != null

    val baseModifier = modifier
        .let {
            if (isInteractive) {
                it.tactilePress(interactionSource = interactionSource, pressedScale = pressedScale)
            } else {
                it
            }
        }
        .shadow(
            elevation = if (palette.isDark) 8.dp else 6.dp,
            shape = shape,
            ambientColor = if (palette.isDark) Color(0x55000000) else Color(0x221A5698),
            spotColor = if (palette.isDark) Color(0x55000000) else Color(0x1E1A5698),
            clip = false,
        )
        .clip(shape)
        .background(
            Brush.linearGradient(
                colors = listOf(palette.cardTop, palette.cardMid, palette.cardBottom),
                start = Offset(0f, 0f),
                end = Offset(600f, 600f),
            ),
        )
        .border(
            width = if (LiquidTheme.readability.highContrast) 1.5.dp else 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(palette.cardBorderTop, palette.cardBorderBottom),
                start = Offset(0f, 0f),
                end = Offset(380f, 500f),
            ),
            shape = shape,
        )
        .let {
            when {
                onLongClick != null -> it.combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick ?: {},
                    onLongClick = onLongClick,
                )
                onClick != null -> it.clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                )
                else -> it
            }
        }

    Box(modifier = baseModifier) {
        if (!LiquidTheme.readability.reduceTransparency) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(palette.cardSheenStart, palette.cardSheenMid, Color.Transparent),
                            start = Offset(0f, 0f),
                            end = Offset(420f, 260f),
                        ),
                    ),
            )
        }
        content()
    }
}

/**
 * Wraps a Liquid Glass card with softly peeking translucent layers underneath when [isStacked] is true.
 * Pressing gently dips the whole stack together for a physical feel (no vibration).
 */
@Composable
fun StackedLiquidCard(
    isStacked: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LiquidTheme.colors
    if (!isStacked) {
        LiquidGlassCard(
            modifier = modifier.fillMaxWidth(),
            cornerRadius = 21.dp,
            pressedScale = 0.96f,
            onClick = onClick,
            content = content,
        )
        return
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val reduceMotion = LiquidTheme.readability.reduceMotion

    val layerScale by animateFloatAsState(
        targetValue = if (isPressed && !reduceMotion) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "stack_press_scale",
    )
    val layerShift by animateDpAsState(
        targetValue = if (isPressed && !reduceMotion) 2.dp else 0.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "stack_layer_shift",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = layerScale
                scaleY = layerScale
            }
            .padding(bottom = 10.dp),
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(horizontal = 20.dp)
                .offset(y = 10.dp - layerShift * 1.6f)
                .clip(RoundedCornerShape(20.dp))
                .background(palette.stackLayer2Bg)
                .border(1.dp, palette.stackLayer2Border, RoundedCornerShape(20.dp)),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(horizontal = 10.dp)
                .offset(y = 5.dp - layerShift * 0.8f)
                .clip(RoundedCornerShape(20.dp))
                .background(palette.stackLayer1Bg)
                .border(1.dp, palette.stackLayer1Border, RoundedCornerShape(20.dp)),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (palette.isDark) 8.dp else 6.dp,
                    shape = RoundedCornerShape(21.dp),
                    ambientColor = if (palette.isDark) Color(0x55000000) else Color(0x221A5698),
                    spotColor = if (palette.isDark) Color(0x55000000) else Color(0x1E1A5698),
                )
                .clip(RoundedCornerShape(21.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(palette.cardTop, palette.cardMid, palette.cardBottom),
                    ),
                )
                .border(
                    width = if (LiquidTheme.readability.highContrast) 1.5.dp else 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(palette.cardBorderTop, palette.cardBorderBottom),
                    ),
                    shape = RoundedCornerShape(21.dp),
                )
                .drawWithContent {
                    drawContent()
                    if (isPressed) {
                        drawRect(color = palette.pressGlow)
                    }
                }
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                ),
        ) {
            if (!LiquidTheme.readability.reduceTransparency) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(palette.cardSheenStart, palette.cardSheenMid, Color.Transparent),
                                start = Offset(0f, 0f),
                                end = Offset(420f, 260f),
                            ),
                        ),
                )
            }
            content()
        }
    }
}

@Composable
fun GlossyBluePill(
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    pressedScale: Float = 0.92f,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LiquidTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .let {
                if (onClick != null) {
                    it.tactilePress(
                        interactionSource = interactionSource,
                        pressedScale = pressedScale,
                        highlightColor = Color(0x40FFFFFF),
                    )
                } else {
                    it
                }
            }
            .shadow(
                elevation = if (palette.isDark) 7.dp else 5.dp,
                shape = shape,
                ambientColor = Color(0x482266B2),
                spotColor = Color(0x482266B2),
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(palette.primaryTop, palette.primaryBottom),
                ),
            )
            .border(1.dp, palette.primaryBorder, shape)
            .let {
                if (onClick != null) {
                    it.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick,
                    )
                } else {
                    it
                }
            },
        content = content,
    )
}

@Composable
fun LiquidGlassSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    val palette = LiquidTheme.colors
    LiquidGlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = palette.soft,
                modifier = Modifier.size(19.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.soft,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = palette.ink,
                        fontSize = (14f * LiquidTheme.readability.textSize.multiplier).sp,
                        fontWeight = if (LiquidTheme.readability.boldText) FontWeight.SemiBold else FontWeight.Normal,
                    ),
                    cursorBrush = SolidColor(palette.primarySolid),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (query.isNotEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .tactileClickable(pressedScale = 0.85f) { onQueryChange("") },
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        tint = palette.muted,
                        modifier = Modifier.size(17.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    isActive: Boolean,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val palette = LiquidTheme.colors
    LiquidGlassCard(
        modifier = modifier,
        cornerRadius = 50.dp,
        pressedScale = 0.92f,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (isActive) palette.statusDot else palette.soft),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (isActive) palette.accentText else palette.muted,
            )
        }
    }
}

@Composable
fun CalmFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LiquidTheme.colors
    if (selected) {
        GlossyBluePill(
            modifier = modifier,
            pressedScale = 0.91f,
            onClick = onClick,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            )
        }
    } else {
        LiquidGlassCard(
            modifier = modifier,
            cornerRadius = 50.dp,
            pressedScale = 0.91f,
            onClick = onClick,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = palette.muted,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
fun LiquidGlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LiquidTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val reduceMotion = LiquidTheme.readability.reduceMotion

    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 18.dp else 0.dp,
        animationSpec = if (reduceMotion) tween(80) else spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "switch_thumb",
    )
    val thumbScale by animateFloatAsState(
        targetValue = if (isPressed && !reduceMotion) 1.18f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
        label = "switch_thumb_scale",
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) palette.primaryBorder else palette.switchOffBorder,
        animationSpec = tween(durationMillis = 160),
        label = "switch_border",
    )

    Box(
        modifier = modifier
            .width(44.dp)
            .height(26.dp)
            .tactilePress(interactionSource = interactionSource, pressedScale = 0.92f)
            .clip(CircleShape)
            .background(
                if (checked) {
                    Brush.linearGradient(listOf(palette.primaryTop, palette.primaryBottom))
                } else {
                    SolidColor(palette.switchOffTrack)
                },
            )
            .border(1.dp, borderColor, CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
            ) { onCheckedChange(!checked) }
            .padding(3.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .graphicsLayer {
                    scaleX = thumbScale
                    scaleY = thumbScale
                }
                .size(18.dp)
                .shadow(elevation = 3.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(listOf(Color.White, Color(0xFFEEF6FF))),
                ),
        )
    }
}

@Composable
fun CalmEmptyCard(
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    action: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val palette = LiquidTheme.colors
    LiquidGlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(palette.softPillBg)
                    .border(1.dp, palette.iconChipBorder, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                icon()
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = palette.ink,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.muted,
                textAlign = TextAlign.Center,
            )
            if (action != null) {
                Spacer(modifier = Modifier.height(18.dp))
                action()
            }
        }
    }
}

@Composable
fun LiquidNavCapsule(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LiquidTheme.colors
    val shape = CircleShape
    Box(
        modifier = modifier
            .shadow(
                elevation = if (palette.isDark) 16.dp else 12.dp,
                shape = shape,
                ambientColor = if (palette.isDark) Color(0x88000000) else Color(0x2E185090),
                spotColor = if (palette.isDark) Color(0x88000000) else Color(0x2E185090),
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(palette.navTop, palette.navBottom),
                ),
            )
            .border(
                width = if (LiquidTheme.readability.highContrast) 1.5.dp else 1.dp,
                color = palette.navBorder,
                shape = shape,
            ),
        content = content,
    )
}
