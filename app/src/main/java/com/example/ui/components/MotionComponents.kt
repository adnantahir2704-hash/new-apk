package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DarkTeal
import com.example.ui.theme.PrimaryTeal
import kotlinx.coroutines.delay

/**
 * Subtle tactile press-scale spring modifier for cards, tiles, and buttons.
 */
fun Modifier.pressScale(pressedScale: Float = 0.965f): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
        label = "press_scale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Staggered entrance animation (fade + slight vertical slide) for sections and cards.
 */
@Composable
fun StaggeredEntry(
    index: Int = 0,
    modifier: Modifier = Modifier,
    delayStepMs: Long = 45L,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val cappedDelay = (index.coerceAtMost(8)) * delayStepMs
        if (cappedDelay > 0L) delay(cappedDelay)
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)) +
            slideInVertically(
                animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow),
                initialOffsetY = { (it * 0.16f).toInt().coerceIn(14, 48) }
            ),
        modifier = modifier
    ) {
        content()
    }
}

/**
 * Smoothly animates a numeric currency/metric value to the latest target.
 */
@Composable
fun AnimatedMoneyText(
    targetValue: Double,
    formatter: (Double) -> String,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    maxLines: Int = 1,
    modifier: Modifier = Modifier
) {
    val anim = remember { Animatable(0f) }
    LaunchedEffect(targetValue) {
        anim.animateTo(
            targetValue = targetValue.toFloat(),
            animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
        )
    }
    val display = if (kotlin.math.abs(anim.value - targetValue.toFloat()) < 0.5f) {
        formatter(targetValue)
    } else {
        formatter(anim.value.toDouble())
    }
    Text(
        text = display,
        style = style,
        color = color,
        fontWeight = fontWeight,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

/**
 * Smoothly animates an integer KPI counter.
 */
@Composable
fun AnimatedIntText(
    targetValue: Int,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    modifier: Modifier = Modifier
) {
    val anim = remember { Animatable(0f) }
    LaunchedEffect(targetValue) {
        anim.animateTo(
            targetValue = targetValue.toFloat(),
            animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
        )
    }
    val valueInt = kotlin.math.round(anim.value).toInt()
    Text(
        text = valueInt.toString(),
        style = style,
        color = color,
        fontWeight = fontWeight,
        maxLines = 1,
        modifier = modifier
    )
}

/**
 * Soft pulsing status indicator dot for live sync, broadcast, or maintenance states.
 */
@Composable
fun LivePulseDot(
    color: Color,
    dotSize: Dp = 8.dp,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "live_pulse")
    val pulseScale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 2.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_scale"
    )
    val pulseAlpha by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha"
    )
    Box(
        modifier = modifier.size(dotSize * 2f),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(dotSize)
                .graphicsLayer {
                    scaleX = pulseScale
                    scaleY = pulseScale
                    alpha = pulseAlpha
                }
                .clip(CircleShape)
                .background(color)
        )
        Box(
            modifier = Modifier
                .size(dotSize)
                .clip(CircleShape)
                .background(color)
        )
    }
}

/**
 * Deep teal layered gradient container with subtle translucent geometric arcs for visual depth.
 */
@Composable
fun GradientHeroBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    startColor: Color = DarkTeal,
    endColor: Color = Color(0xFF0A606B),
    accentColor: Color = Color(0xFF4DE0EE),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(startColor, endColor, PrimaryTeal.copy(alpha = 0.92f))
                )
            )
            .drawBehind {
                // Soft ambient radial glow top-right
                drawCircle(
                    color = accentColor.copy(alpha = 0.14f),
                    radius = size.maxDimension * 0.42f,
                    center = Offset(size.width * 0.94f, size.height * 0.08f)
                )
                // Secondary soft accent bottom-left
                drawCircle(
                    color = Color.White.copy(alpha = 0.06f),
                    radius = size.maxDimension * 0.32f,
                    center = Offset(size.width * 0.06f, size.height * 1.05f)
                )
                // Crisp subtle ring for architectural polish
                drawCircle(
                    color = Color.White.copy(alpha = 0.07f),
                    radius = size.maxDimension * 0.24f,
                    center = Offset(size.width * 0.9f, size.height * 0.18f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx())
                )
            },
        content = content
    )
}

/**
 * Clean circular initials avatar with gradient tint for businesses and users.
 */
@Composable
fun InitialsAvatar(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    startColor: Color = PrimaryTeal,
    endColor: Color = DarkTeal,
    textColor: Color = Color.White
) {
    val initials = remember(name) {
        name.trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "AT" }
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(startColor, endColor))),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            color = textColor,
            fontWeight = FontWeight.Bold,
            style = androidx.compose.material3.MaterialTheme.typography.labelLarge
        )
    }
}

/**
 * Reusable clickable modifier that pairs tactile spring scaling with standard ripple click.
 */
fun Modifier.bouncyClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.965f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
        label = "bouncy_scale"
    )
    this
        .scale(scale)
        .clickable(
            interactionSource = interactionSource,
            indication = androidx.compose.material3.ripple(),
            enabled = enabled,
            onClick = onClick
        )
}

/**
 * Optional floating idle icon animation for empty states and loading branding.
 */
@Composable
fun FloatingIconBox(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "float_icon")
    val offsetY by infinite.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y"
    )
    Box(
        modifier = modifier.graphicsLayer { translationY = offsetY },
        contentAlignment = Alignment.Center,
        content = content
    )
}
