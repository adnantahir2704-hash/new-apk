package com.example.ui.components

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import android.provider.Settings
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.state.AppScreen
import com.example.ui.theme.DarkTeal
import com.example.ui.theme.LightTeal
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Reads the system animator duration scale so celebratory/optional motion respects reduced-motion preferences.
 */
@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        } catch (_: Exception) {
            false
        }
    }
}

/**
 * Lightweight ambient multi-orb teal/mint gradient canvas behind all screens so frosted Glass UI
 * cards catch realistic depth & translucency at 60fps across budget Android hardware.
 */
@Composable
fun AmbientMeshBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF0F6F8))
            .drawBehind {
                val w = size.width
                val h = size.height
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF087F8C).copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(w * 0.92f, h * 0.06f),
                        radius = w * 0.85f
                    ),
                    radius = w * 0.85f,
                    center = Offset(w * 0.92f, h * 0.06f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF15966B).copy(alpha = 0.11f), Color.Transparent),
                        center = Offset(w * 0.08f, h * 0.34f),
                        radius = w * 0.75f
                    ),
                    radius = w * 0.75f,
                    center = Offset(w * 0.08f, h * 0.34f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF7ADCF5).copy(alpha = 0.18f), Color.Transparent),
                        center = Offset(w * 0.78f, h * 0.76f),
                        radius = w * 0.8f
                    ),
                    radius = w * 0.8f,
                    center = Offset(w * 0.78f, h * 0.76f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFE5A12B).copy(alpha = 0.06f), Color.Transparent),
                        center = Offset(w * 0.18f, h * 0.92f),
                        radius = w * 0.58f
                    ),
                    radius = w * 0.58f,
                    center = Offset(w * 0.18f, h * 0.92f)
                )
            }
    ) {
        content()
    }
}

/**
 * Translucent frosted Glass Card with crisp diagonal specular highlight border and subtle shadow.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(18.dp),
    containerColor: Color = Color.White.copy(alpha = 0.88f),
    accentBorder: Color = PrimaryTeal.copy(alpha = 0.16f),
    shadowElevation: Dp = 4.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val borderBrush = remember(accentBorder) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.92f),
                accentBorder,
                Color.White.copy(alpha = 0.65f)
            )
        )
    }
    val interactiveMod = if (onClick != null) {
        modifier
            .shadow(shadowElevation, shape, ambientColor = DarkTeal.copy(alpha = 0.09f), spotColor = PrimaryTeal.copy(alpha = 0.10f))
            .clip(shape)
            .background(containerColor)
            .border(BorderStroke(1.1.dp, borderBrush), shape)
            .bouncyClickable(onClick = onClick)
    } else {
        modifier
            .shadow(shadowElevation, shape, ambientColor = DarkTeal.copy(alpha = 0.09f), spotColor = PrimaryTeal.copy(alpha = 0.10f))
            .clip(shape)
            .background(containerColor)
            .border(BorderStroke(1.1.dp, borderBrush), shape)
    }
    Column(modifier = interactiveMod, content = content)
}

/**
 * Translucent frosted Glass Header container with soft bottom highlight line.
 */
@Composable
fun GlassSurfaceBar(
    modifier: Modifier = Modifier,
    alpha: Float = 0.84f,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = alpha))
            .border(
                width = 0.8.dp,
                brush = Brush.verticalGradient(
                    listOf(Color.Transparent, Color.White.copy(alpha = 0.7f), PrimaryTeal.copy(alpha = 0.12f))
                ),
                shape = RoundedCornerShape(0.dp)
            ),
        content = content
    )
}

/**
 * Sleek frosted segmented tab bar with smooth active glass pill highlight.
 */
@Composable
fun GlassSegmentedTabs(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "glass_tab"
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.56f))
            .border(
                BorderStroke(1.dp, Brush.linearGradient(listOf(Color.White.copy(alpha = 0.9f), PrimaryTeal.copy(alpha = 0.15f)))),
                RoundedCornerShape(14.dp)
            )
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        labels.forEachIndexed { idx, label ->
            val selected = selectedIndex == idx
            val bg by animateColorAsState(
                targetValue = if (selected) Color.White.copy(alpha = 0.96f) else Color.Transparent,
                animationSpec = tween(220),
                label = "glass_seg_bg_$idx"
            )
            val txtColor by animateColorAsState(
                targetValue = if (selected) PrimaryTeal else MaterialTheme.colorScheme.onSurfaceVariant,
                animationSpec = tween(200),
                label = "glass_seg_txt_$idx"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .shadow(if (selected) 3.dp else 0.dp, RoundedCornerShape(10.dp), ambientColor = PrimaryTeal.copy(alpha = 0.12f))
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg)
                    .clickable { onSelect(idx) }
                    .padding(vertical = 11.dp)
                    .testTag("${testTagPrefix}_$idx"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = txtColor,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
    }
}

private data class DockTabDef(
    val screen: AppScreen,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val LeftDockTabs = listOf(
    DockTabDef(AppScreen.Home, "Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    DockTabDef(AppScreen.Products, "Items", Icons.Filled.Inventory2, Icons.Outlined.Inventory2, "nav_products")
)

private val RightDockTabs = listOf(
    DockTabDef(AppScreen.Reports, "Reports", Icons.Filled.BarChart, Icons.Outlined.BarChart, "nav_reports"),
    DockTabDef(AppScreen.More, "More", Icons.Filled.GridView, Icons.Outlined.GridView, "nav_more")
)

/**
 * Floating frosted Glass Bottom Dock with raised glowing center POS / Quick-Scan action button.
 * Tap center -> POS Counter. Long-press center -> Instant Barcode/QR Scanner or POS focus.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FloatingGlassDock(
    currentScreen: AppScreen,
    cartBadgeCount: Int = 0,
    onSelect: (AppScreen) -> Unit,
    onCenterLongPress: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val posActive = currentScreen == AppScreen.Pos
    val centerScale by animateFloatAsState(
        targetValue = if (posActive) 1.07f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "center_fab_scale"
    )
    val badgeScale by animateFloatAsState(
        targetValue = if (cartBadgeCount > 0) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
        label = "center_badge_scale"
    )

    val staticGlowAlpha = if (posActive) 0.28f else 0.16f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Frosted floating pill bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(26.dp),
                    ambientColor = DarkTeal.copy(alpha = 0.22f),
                    spotColor = PrimaryTeal.copy(alpha = 0.25f)
                )
                .clip(RoundedCornerShape(26.dp))
                .background(Color.White.copy(alpha = 0.88f))
                .border(
                    width = 1.2.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.96f),
                            PrimaryTeal.copy(alpha = 0.22f),
                            Color.White.copy(alpha = 0.80f)
                        )
                    ),
                    shape = RoundedCornerShape(26.dp)
                )
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LeftDockTabs.forEach { tab ->
                DockTabItem(
                    tab = tab,
                    selected = currentScreen == tab.screen,
                    onClick = { onSelect(tab.screen) },
                    modifier = Modifier.weight(1f)
                )
            }
            // Reserved center spacer under floating action button
            Spacer(modifier = Modifier.width(74.dp))
            RightDockTabs.forEach { tab ->
                DockTabItem(
                    tab = tab,
                    selected = currentScreen == tab.screen,
                    onClick = { onSelect(tab.screen) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Raised glowing center POS / Quick Scan Button
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-16).dp),
            contentAlignment = Alignment.Center
        ) {
            // Crisp static outer halo ring (no continuous animation for budget 60fps)
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .scale(centerScale)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(PrimaryTeal.copy(alpha = staticGlowAlpha), Color.Transparent)
                        )
                    )
            )
            // Circular gradient main button
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .scale(centerScale)
                    .shadow(12.dp, CircleShape, ambientColor = DarkTeal.copy(alpha = 0.4f), spotColor = PrimaryTeal.copy(alpha = 0.5f))
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = if (posActive) listOf(Color(0xFF0A272D), PrimaryTeal)
                            else listOf(PrimaryTeal, Color(0xFF0B9BA7))
                        )
                    )
                    .border(2.5.dp, Color.White.copy(alpha = 0.92f), CircleShape)
                    .combinedClickable(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(AppScreen.Pos)
                        },
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onCenterLongPress?.invoke() ?: onSelect(AppScreen.Pos)
                        }
                    )
                    .testTag("nav_pos"),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.PointOfSale,
                        contentDescription = "New Sale & POS Counter",
                        tint = Color.White,
                        modifier = Modifier.size(23.dp)
                    )
                    Text(
                        text = if (posActive) "POS" else "SALE",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        letterSpacing = 0.4.sp
                    )
                }
            }
            // Live Cart Count Badge
            if (cartBadgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-2).dp, y = 2.dp)
                        .scale(badgeScale)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(WarningAmber)
                        .border(1.5.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (cartBadgeCount > 99) "99" else cartBadgeCount.toString(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun DockTabItem(
    tab: DockTabDef,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pillBg by animateColorAsState(
        targetValue = if (selected) LightTeal.copy(alpha = 0.92f) else Color.Transparent,
        animationSpec = tween(220),
        label = "dock_pill_${tab.label}"
    )
    val tint by animateColorAsState(
        targetValue = if (selected) PrimaryTeal else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(200),
        label = "dock_tint_${tab.label}"
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.1f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium),
        label = "dock_scale_${tab.label}"
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(pillBg)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp)
            .testTag(tab.testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                contentDescription = tab.label,
                tint = tint,
                modifier = Modifier
                    .size(22.dp)
                    .scale(scale)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = tab.label,
                style = MaterialTheme.typography.labelSmall,
                color = tint,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

/**
 * Animated radial checkmark ring for checkout celebration screens.
 */
@Composable
fun AnimatedCheckmarkRing(
    modifier: Modifier = Modifier,
    ringColor: Color = SuccessGreen,
    size: Dp = 68.dp
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing))
    }
    Canvas(modifier = modifier.size(size)) {
        val strokeW = this.size.minDimension * 0.09f
        val ringProgress = (progress.value / 0.58f).coerceIn(0f, 1f)
        val checkProgress = ((progress.value - 0.45f) / 0.55f).coerceIn(0f, 1f)

        drawCircle(
            color = ringColor.copy(alpha = 0.14f),
            radius = this.size.minDimension / 2f
        )
        drawArc(
            color = ringColor,
            startAngle = -90f,
            sweepAngle = 360f * ringProgress,
            useCenter = false,
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )
        if (checkProgress > 0f) {
            val w = this.size.width
            val h = this.size.height
            val p1 = Offset(w * 0.28f, h * 0.52f)
            val p2 = Offset(w * 0.44f, h * 0.68f)
            val p3 = Offset(w * 0.74f, h * 0.34f)
            val path = Path().apply {
                moveTo(p1.x, p1.y)
                if (checkProgress <= 0.42f) {
                    val f = checkProgress / 0.42f
                    lineTo(p1.x + (p2.x - p1.x) * f, p1.y + (p2.y - p1.y) * f)
                } else {
                    lineTo(p2.x, p2.y)
                    val f = (checkProgress - 0.42f) / 0.58f
                    lineTo(p2.x + (p3.x - p2.x) * f, p2.y + (p3.y - p2.y) * f)
                }
            }
            drawPath(
                path = path,
                color = ringColor,
                style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

private data class ConfettiParticle(
    val angleRad: Float,
    val speed: Float,
    val radius: Float,
    val color: Color,
    val drift: Float
)

/**
 * Lightweight, non-blocking confetti particle burst overlay for checkout celebrations.
 */
@Composable
fun CheckoutConfettiBurst(
    triggerKey: Any,
    modifier: Modifier = Modifier
) {
    val palette = remember {
        listOf(
            Color(0xFF087F8C), // PrimaryTeal
            Color(0xFF15966B), // SuccessGreen
            Color(0xFF9DF8CC), // Luminous Mint
            Color(0xFFE5A12B), // Warm Amber Gold
            Color(0xFF38BDF8), // Sky Blue
            Color(0xFFFFFFFF)  // Crisp White Spark
        )
    }
    val particles = remember(triggerKey) {
        List(34) { idx ->
            val deg = (idx * (360f / 34f)) + ((idx % 3) * 7f - 7f)
            ConfettiParticle(
                angleRad = (deg * PI / 180.0).toFloat(),
                speed = 0.42f + (idx % 5) * 0.14f,
                radius = 5f + (idx % 4) * 2.2f,
                color = palette[idx % palette.size],
                drift = ((idx % 7) - 3) * 14f
            )
        }
    }
    val reducedMotion = rememberReducedMotion()
    if (reducedMotion) return
    val progress = remember(triggerKey) { Animatable(0f) }
    LaunchedEffect(triggerKey) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 1050, easing = LinearEasing))
    }

    if (progress.value < 0.99f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val t = progress.value
            val eased = 1f - (1f - t) * (1f - t)
            val origin = Offset(size.width * 0.5f, size.height * 0.24f)
            val maxReach = size.minDimension * 0.62f
            val alpha = (1f - ((t - 0.5f).coerceAtLeast(0f) / 0.5f)).coerceIn(0f, 1f)
            val gravity = t * t * size.height * 0.22f

            particles.forEach { p ->
                val dist = maxReach * p.speed * eased
                val x = origin.x + cos(p.angleRad) * dist + p.drift * t
                val y = origin.y + sin(p.angleRad) * dist * 0.72f + gravity
                drawCircle(
                    color = p.color.copy(alpha = alpha),
                    radius = p.radius * (1f - 0.35f * t),
                    center = Offset(x, y)
                )
            }
        }
    }
}
