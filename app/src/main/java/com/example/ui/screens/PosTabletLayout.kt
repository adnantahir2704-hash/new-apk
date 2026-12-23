package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Discount
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.formatPkr
import com.example.core.formatQty
import com.example.data.model.Business
import com.example.data.model.Product
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassInput
import com.example.ui.components.GlassPill
import com.example.ui.components.stockTone
import com.example.ui.state.AppUiState
import com.example.ui.state.CartItem
import com.example.ui.theme.DarkTeal
import com.example.ui.theme.LightTeal
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.PrimaryTeal

@Composable
internal fun PosTabletSplitLayout(
    state: AppUiState,
    business: Business?,
    query: String,
    onQueryChange: (String) -> Unit,
    categories: List<String>,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    filteredProducts: List<Product>,
    subtotal: Double,
    taxAmount: Double,
    grandTotal: Double,
    totalItemCount: Double,
    onAddProduct: (Product) -> Unit,
    onUpdateQty: (String, Double) -> Unit,
    onToggleItemWholesale: (String) -> Unit,
    onToggleCartWholesale: (Boolean) -> Unit,
    onShowCustomerDialog: () -> Unit,
    onShowHoldDialog: () -> Unit,
    onShowDiscountDialog: () -> Unit,
    onClearCart: () -> Unit,
    onCashExact: () -> Unit,
    onPayClick: () -> Unit,
    onScanClick: () -> Unit = {},
    onEditCartItemQty: (CartItem) -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        // Left 7/12 Catalog Pane
        Column(
            modifier = Modifier
                .weight(7f)
                .fillMaxHeight()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.88f))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassInput(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = "Search item, SKU or barcode...",
                    leadingIcon = Icons.Filled.Search,
                    trailingContent = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { onQueryChange("") }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear search")
                                }
                            }
                            IconButton(
                                onClick = onScanClick,
                                modifier = Modifier.testTag("pos_scan_button")
                            ) {
                                Icon(
                                    Icons.Filled.QrCodeScanner,
                                    contentDescription = "Scan barcode",
                                    tint = PrimaryTeal
                                )
                            }
                        }
                    },
                    testTag = "pos_search_input"
                )
                if (categories.size > 1) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { onSelectCategory(cat) },
                                label = { Text(if (cat == "ALL") "All Items" else cat) },
                                modifier = Modifier.testTag("pos_cat_${cat.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            if (filteredProducts.isEmpty()) {
                Box(Modifier.padding(20.dp)) {
                    EmptyStateCard(
                        icon = Icons.Filled.PointOfSale,
                        title = "No products found",
                        subtitle = if (query.isBlank()) "Add products in the Products tab to start billing." else "Try another search keyword, SKU, or category."
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 180.dp),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredProducts, key = { it.id }) { product ->
                        val inCartQty = state.cart.firstOrNull { it.productId == product.id }?.qty ?: 0.0
                        PosProductGridCard(
                            product = product,
                            wholesaleMode = state.cartWholesaleEnabled,
                            inCartQty = inCartQty,
                            onAdd = { onAddProduct(product) },
                            onInc = { onUpdateQty(product.id, 1.0) },
                            onDec = { onUpdateQty(product.id, -1.0) }
                        )
                    }
                }
            }
        }

        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // Right 5/12 Active Bill Pane
        Column(
            modifier = Modifier
                .weight(5f)
                .fillMaxHeight()
                .background(Color.White.copy(alpha = 0.78f))
        ) {
            // Bill Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF0A272D), DarkTeal, Color(0xFF0B5A65))
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Current Bill",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = PrimaryTeal
                        ) {
                            Text(
                                "${formatQty(totalItemCount)} items",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    if (state.cart.isNotEmpty()) {
                        IconButton(
                            onClick = onClearCart,
                            modifier = Modifier.testTag("pos_clear_cart_button")
                        ) {
                            Icon(
                                Icons.Filled.DeleteSweep,
                                contentDescription = "Clear bill",
                                tint = Color(0xFFFFB4AB)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.12f),
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onShowCustomerDialog)
                            .testTag("pos_customer_picker")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.Person, contentDescription = null, tint = Color(0xFF9DF8CC), modifier = Modifier.size(18.dp))
                            Text(
                                text = state.cartCustomerName,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onToggleCartWholesale(!state.cartWholesaleEnabled) }
                            .padding(end = 6.dp)
                            .testTag("pos_wholesale_toggle")
                    ) {
                        Checkbox(
                            checked = state.cartWholesaleEnabled,
                            onCheckedChange = onToggleCartWholesale,
                            colors = CheckboxDefaults.colors(
                                checkedColor = PrimaryTeal,
                                uncheckedColor = Color.White.copy(alpha = 0.7f),
                                checkmarkColor = Color.White
                            )
                        )
                        Text("Wholesale", style = MaterialTheme.typography.labelMedium, color = Color.White)
                    }
                }
            }

            // Bill Line Items
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color.Transparent)
            ) {
                if (state.cart.isEmpty()) {
                    Box(Modifier.padding(16.dp)) {
                        EmptyStateCard(
                            icon = Icons.Filled.PointOfSale,
                            title = "Bill is empty",
                            subtitle = "Tap any product on the left catalog to add it to this bill."
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.cart, key = { it.productId }) { item ->
                            PosCartLineRow(
                                item = item,
                                onToggleWholesale = { onToggleItemWholesale(item.productId) },
                                onInc = { onUpdateQty(item.productId, 1.0) },
                                onDec = { onUpdateQty(item.productId, -1.0) },
                                onEditQty = { onEditCartItemQty(item) }
                            )
                        }
                    }
                }
            }

            // Bill Totals & Checkout Dock
            HorizontalDivider(color = PrimaryTeal.copy(alpha = 0.14f))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.92f))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryLine("Subtotal", formatPkr(subtotal))
                if (state.cartDiscount > 0.0) {
                    SummaryLine("Discount", "-${formatPkr(state.cartDiscount)}", PrimaryTeal)
                }
                if (business?.taxEnabled == true) {
                    SummaryLine("Tax (${business.taxRatePercent}%)", formatPkr(taxAmount))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SummaryLine("Grand Total", formatPkr(grandTotal), PrimaryTeal, bold = true)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onShowHoldDialog,
                        enabled = state.cart.isNotEmpty(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pos_hold_button")
                    ) {
                        Icon(Icons.Filled.PauseCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Hold", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onShowDiscountDialog,
                        enabled = state.cart.isNotEmpty(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pos_discount_button")
                    ) {
                        Icon(Icons.Filled.Discount, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (state.cartDiscount > 0) "Disc" else "Discount", maxLines = 1)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onCashExact,
                        enabled = state.cart.isNotEmpty() && !state.busy,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("pos_cash_exact_button")
                    ) {
                        Text("Cash Exact", maxLines = 1)
                    }
                    Button(
                        onClick = onPayClick,
                        enabled = state.cart.isNotEmpty() && !state.busy,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal, contentColor = Color.White),
                        modifier = Modifier
                            .weight(1.35f)
                            .height(50.dp)
                            .testTag("pos_pay_button")
                    ) {
                        Text("Checkout", fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun PosProductGridCard(
    product: Product,
    wholesaleMode: Boolean,
    inCartQty: Double,
    onAdd: () -> Unit,
    onInc: () -> Unit,
    onDec: () -> Unit
) {
    val activePrice = if (wholesaleMode && product.wholesalePrice > 0) product.wholesalePrice else product.retailPrice
    val (_, tone, _) = stockTone(product.stockQty, product.minStock)
    GlassCard(
        shape = RoundedCornerShape(16.dp),
        containerColor = if (inCartQty > 0) LightTeal.copy(alpha = 0.80f) else Color.White.copy(alpha = 0.90f),
        accentBorder = if (inCartQty > 0) PrimaryTeal.copy(alpha = 0.55f) else PrimaryTeal.copy(alpha = 0.14f),
        shadowElevation = if (inCartQty > 0) 4.dp else 2.dp,
        onClick = onAdd,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pos_grid_product_${product.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = product.sku.ifBlank { product.category.ifBlank { "ITEM" } },
                    style = MonoCodeStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(4.dp))
                GlassPill(
                    text = "${formatQty(product.stockQty)} ${product.unit}",
                    tone = tone
                )
            }
            Text(
                text = product.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                minLines = 2
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = formatPkr(activePrice),
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryTeal,
                        fontWeight = FontWeight.Bold
                    )
                    if (wholesaleMode && product.wholesalePrice > 0) {
                        Text(
                            text = "Wholesale",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (inCartQty > 0) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = PrimaryTeal
                    ) {
                        Text(
                            text = formatQty(inCartQty),
                            style = MonoCodeStyle,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            if (inCartQty > 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surface),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDec) {
                        Icon(Icons.Filled.Remove, contentDescription = "Remove one", tint = PrimaryTeal)
                    }
                    Text(formatQty(inCartQty), style = MonoCodeStyle, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onInc) {
                        Icon(Icons.Filled.Add, contentDescription = "Add one", tint = PrimaryTeal)
                    }
                }
            }
        }
    }
}

@Composable
internal fun PosCartLineRow(
    item: CartItem,
    onToggleWholesale: () -> Unit,
    onInc: () -> Unit,
    onDec: () -> Unit,
    onEditQty: (() -> Unit)? = null
) {
    GlassCard(
        shape = RoundedCornerShape(16.dp),
        containerColor = Color.White.copy(alpha = 0.90f),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${formatPkr(item.activePrice)} / ${item.unit}" +
                        if (item.useWholesale) " (WS)" else "",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (item.wholesalePrice > 0.0) {
                    Text(
                        text = if (item.useWholesale) "Switch to retail" else "Use wholesale (${formatPkr(item.wholesalePrice)})",
                        style = MaterialTheme.typography.labelSmall,
                        color = PrimaryTeal,
                        modifier = Modifier
                            .clickable(onClick = onToggleWholesale)
                            .padding(top = 4.dp)
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDec) {
                    Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity", tint = PrimaryTeal)
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (onEditQty != null) LightTeal.copy(alpha = 0.65f) else Color.Transparent,
                    border = if (onEditQty != null) BorderStroke(1.dp, PrimaryTeal.copy(alpha = 0.35f)) else null,
                    modifier = Modifier
                        .then(
                            if (onEditQty != null) {
                                Modifier
                                    .clickable(onClick = onEditQty)
                                    .testTag("pos_cart_qty_${item.productId}")
                            } else {
                                Modifier
                            }
                        )
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = formatQty(item.qty),
                            style = MonoCodeStyle,
                            fontWeight = FontWeight.Bold,
                            color = if (onEditQty != null) PrimaryTeal else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                IconButton(onClick = onInc) {
                    Icon(Icons.Filled.Add, contentDescription = "Increase quantity", tint = PrimaryTeal)
                }
            }
            Text(
                text = formatPkr(item.lineTotal),
                style = MaterialTheme.typography.titleMedium,
                color = PrimaryTeal,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
