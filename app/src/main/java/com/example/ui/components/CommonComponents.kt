package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.CodeGenerator
import com.example.ui.state.AppScreen
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.OnErrorContainer
import com.example.ui.theme.OnSuccessContainer
import com.example.ui.theme.OnWarningContainer
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningContainer

data class NavTabItem(
    val screen: AppScreen,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

val PrimaryNavTabs = listOf(
    NavTabItem(AppScreen.Home, "Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    NavTabItem(AppScreen.Pos, "POS", Icons.Filled.PointOfSale, Icons.Outlined.PointOfSale, "nav_pos"),
    NavTabItem(AppScreen.Products, "Products", Icons.Filled.Inventory2, Icons.Outlined.Inventory2, "nav_products"),
    NavTabItem(AppScreen.Reports, "Reports", Icons.Filled.BarChart, Icons.Outlined.BarChart, "nav_reports"),
    NavTabItem(AppScreen.More, "More", Icons.Filled.GridView, Icons.Outlined.GridView, "nav_more")
)

@Composable
fun AtPosHeader(
    title: String,
    subtitle: String? = null,
    badgeText: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {}
) {
    Surface(
        color = Color.White.copy(alpha = 0.90f),
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (onBack != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("header_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        if (!subtitle.isNullOrBlank()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (!badgeText.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = badgeText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    actions()
                }
            }
            HorizontalDivider(color = Color.White.copy(alpha = 0.7f), thickness = 1.dp)
            HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f), thickness = 0.75.dp)
        }
    }
}

@Composable
fun AtPosBottomNavBar(
    currentScreen: AppScreen,
    onSelect: (AppScreen) -> Unit
) {
    Surface(
        color = Color.White.copy(alpha = 0.90f),
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PrimaryNavTabs.forEach { tab ->
                    val selected = currentScreen == tab.screen
                    val pillBg by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                        animationSpec = tween(220),
                        label = "nav_pill_bg_${tab.label}"
                    )
                    val iconTint by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = tween(200),
                        label = "nav_icon_tint_${tab.label}"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.12f else 1f,
                        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
                        label = "nav_icon_scale_${tab.label}"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(pillBg)
                            .clickable { onSelect(tab.screen) }
                            .padding(vertical = 8.dp)
                            .testTag(tab.testTag),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label,
                                tint = iconTint,
                                modifier = Modifier
                                    .size(22.dp)
                                    .scale(iconScale)
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AtPosNavigationRail(
    currentScreen: AppScreen,
    cartBadgeCount: Int = 0,
    onSelect: (AppScreen) -> Unit
) {
    NavigationRail(
        containerColor = Color.White.copy(alpha = 0.90f),
        windowInsets = WindowInsets.statusBars
    ) {
        Spacer(Modifier.height(16.dp))
        PrimaryNavTabs.forEach { tab ->
            val selected = currentScreen == tab.screen
            val isPos = tab.screen == AppScreen.Pos
            NavigationRailItem(
                selected = selected,
                onClick = { onSelect(tab.screen) },
                icon = {
                    Box {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label
                        )
                        if (isPos && cartBadgeCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = WarningAmber,
                                modifier = Modifier.align(Alignment.TopEnd)
                            ) {
                                Text(
                                    text = cartBadgeCount.toString(),
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                        }
                    }
                },
                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                modifier = Modifier.testTag("${tab.testTag}_rail")
            )
        }
    }
}

enum class BadgeTone { SUCCESS, WARNING, ERROR, NEUTRAL }

@Composable
fun StatusPill(
    text: String,
    tone: BadgeTone,
    icon: ImageVector? = null
) {
    val (bg, fg) = when (tone) {
        BadgeTone.SUCCESS -> SuccessContainer to OnSuccessContainer
        BadgeTone.WARNING -> WarningContainer to OnWarningContainer
        BadgeTone.ERROR -> ErrorContainer to OnErrorContainer
        BadgeTone.NEUTRAL -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    }
    Surface(shape = RoundedCornerShape(999.dp), color = bg) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(13.dp))
            }
            Text(text = text, style = MaterialTheme.typography.labelSmall, color = fg, maxLines = 1)
        }
    }
}

@Composable
fun FeedbackBanner(
    message: String,
    isError: Boolean,
    onDismiss: () -> Unit
) {
    val bg = if (isError) ErrorContainer else SuccessContainer
    val fg = if (isError) OnErrorContainer else OnSuccessContainer
    val icon = if (isError) Icons.Filled.Error else Icons.Filled.CheckCircle
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bg,
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, if (isError) ErrorRed.copy(alpha = 0.28f) else SuccessGreen.copy(alpha = 0.28f)),
        modifier = Modifier
            .fillMaxWidth()
            .bouncyClickable { onDismiss() }
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag("feedback_banner")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.labelMedium,
                color = fg,
                modifier = Modifier.weight(1f)
            )
            Text(text = "OK", style = MaterialTheme.typography.labelSmall, color = fg, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = 0.90f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FloatingIconBox(
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
            }
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(4.dp))
                androidx.compose.material3.Button(
                    onClick = onAction,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun ReceiptBarcodeCanvas(code: String, modifier: Modifier = Modifier) {
    val cleanCode = remember(code) { code.ifBlank { "INV-0001" } }
    val barcodeBmp = remember(cleanCode) {
        CodeGenerator.generateCode128Bitmap(cleanCode, widthPx = 560, heightPx = 110)
    }
    if (barcodeBmp != null) {
        Image(
            bitmap = barcodeBmp.asImageBitmap(),
            contentDescription = "Scannable barcode $cleanCode",
            contentScale = ContentScale.FillBounds,
            filterQuality = FilterQuality.None,
            modifier = modifier
                .fillMaxWidth()
                .height(42.dp)
        )
    }
}

fun stockTone(qty: Double, minStock: Double): Triple<String, BadgeTone, Color> {
    return when {
        qty <= 0.0 -> Triple("Out of Stock", BadgeTone.ERROR, ErrorRed)
        qty <= minStock -> Triple("Low Stock", BadgeTone.WARNING, WarningAmber)
        else -> Triple("In Stock", BadgeTone.SUCCESS, SuccessGreen)
    }
}
