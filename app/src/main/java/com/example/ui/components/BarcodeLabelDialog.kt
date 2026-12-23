package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ViewWeek
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.CodeGenerator
import com.example.core.LabelCodeFormat
import com.example.core.LabelPrintItem
import com.example.core.LabelPrintOptions
import com.example.core.formatPkr
import com.example.core.printBarcodeLabelsPdf
import com.example.data.model.Product
import com.example.ui.theme.LightTeal
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.PrimaryTeal

@Composable
fun BarcodeLabelSheetDialog(
    businessName: String,
    products: List<Product>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val copiesMap = remember { mutableStateMapOf<String, Int>() }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFormat by remember { mutableStateOf(LabelCodeFormat.BOTH) }
    var showPrice by remember { mutableStateOf(true) }
    var showStoreName by remember { mutableStateOf(true) }

    val activeProducts = remember(products) { products.filter { it.active } }
    val filteredProducts = remember(activeProducts, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) activeProducts
        else activeProducts.filter {
            it.name.lowercase().contains(q) ||
                it.barcode.lowercase().contains(q) ||
                it.sku.lowercase().contains(q)
        }
    }
    val totalLabels = copiesMap.values.sum()
    val previewProduct = remember(activeProducts, copiesMap.keys.toList(), filteredProducts) {
        activeProducts.firstOrNull { (copiesMap[it.id] ?: 0) > 0 } ?: filteredProducts.firstOrNull()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.QrCode2, contentDescription = null, tint = PrimaryTeal)
                Text("Print QR & Barcode Labels")
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Format Selector Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LabelCodeFormat.entries.forEach { fmt ->
                        FilterChip(
                            selected = selectedFormat == fmt,
                            onClick = { selectedFormat = fmt },
                            leadingIcon = {
                                Icon(
                                    imageVector = when (fmt) {
                                        LabelCodeFormat.BARCODE -> Icons.Filled.ViewWeek
                                        LabelCodeFormat.QR_CODE -> Icons.Filled.QrCode2
                                        LabelCodeFormat.BOTH -> Icons.Filled.QrCode2
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(fmt.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryTeal,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White
                            ),
                            modifier = Modifier.testTag("label_format_${fmt.name.lowercase()}")
                        )
                    }
                }

                // Display Toggles
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = showPrice,
                        onClick = { showPrice = !showPrice },
                        label = { Text("Price") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = LightTeal,
                            selectedLabelColor = PrimaryTeal
                        ),
                        modifier = Modifier.testTag("label_toggle_price")
                    )
                    FilterChip(
                        selected = showStoreName,
                        onClick = { showStoreName = !showStoreName },
                        label = { Text("Store Name") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = LightTeal,
                            selectedLabelColor = PrimaryTeal
                        ),
                        modifier = Modifier.testTag("label_toggle_store")
                    )
                }

                // Live Sticker Preview Card
                if (previewProduct != null) {
                    StickerLivePreviewCard(
                        businessName = businessName,
                        product = previewProduct,
                        format = selectedFormat,
                        showPrice = showPrice,
                        showStoreName = showStoreName
                    )
                }

                // Quick Search
                if (activeProducts.size > 4) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search product, SKU or barcode") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("label_search_input")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { filteredProducts.forEach { copiesMap[it.id] = 4 } }
                    ) { Text("Select All (×4)") }
                    TextButton(onClick = { copiesMap.clear() }) { Text("Clear") }
                }

                if (filteredProducts.isEmpty()) {
                    Text(
                        if (activeProducts.isEmpty()) "No active products to print labels for." else "No products match \"$searchQuery\".",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 220.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredProducts, key = { it.id }) { p ->
                            val count = copiesMap[p.id] ?: 0
                            val checked = count > 0
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (checked) LightTeal.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(
                                    1.dp,
                                    if (checked) PrimaryTeal else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = checked,
                                        onCheckedChange = {
                                            if (it) copiesMap[p.id] = 4 else copiesMap.remove(p.id)
                                        },
                                        colors = CheckboxDefaults.colors(checkedColor = PrimaryTeal)
                                    )
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            p.name,
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            "${formatPkr(p.retailPrice)} • ${p.barcode.ifBlank { p.sku.ifBlank { "Auto" } }}",
                                            style = MonoCodeStyle,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (checked) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = {
                                                    val next = (count - 1).coerceAtLeast(0)
                                                    if (next == 0) copiesMap.remove(p.id) else copiesMap[p.id] = next
                                                }
                                            ) {
                                                Icon(Icons.Filled.Remove, contentDescription = "Fewer labels", tint = PrimaryTeal)
                                            }
                                            Text("$count", style = MonoCodeStyle, fontWeight = FontWeight.Bold)
                                            IconButton(
                                                onClick = { copiesMap[p.id] = (count + 1).coerceAtMost(48) }
                                            ) {
                                                Icon(Icons.Filled.Add, contentDescription = "More labels", tint = PrimaryTeal)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = totalLabels > 0,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
                onClick = {
                    val selected = activeProducts.mapNotNull { p ->
                        val c = copiesMap[p.id] ?: 0
                        if (c > 0) LabelPrintItem(p, c) else null
                    }
                    printBarcodeLabelsPdf(
                        context = context,
                        businessName = businessName,
                        items = selected,
                        options = LabelPrintOptions(
                            format = selectedFormat,
                            showPrice = showPrice,
                            showStoreName = showStoreName
                        )
                    )
                    onDismiss()
                },
                modifier = Modifier.testTag("print_barcode_labels_confirm")
            ) {
                Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Print $totalLabels Labels")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun StickerLivePreviewCard(
    businessName: String,
    product: Product,
    format: LabelCodeFormat,
    showPrice: Boolean,
    showStoreName: Boolean
) {
    val code = remember(product) {
        product.barcode.ifBlank { product.sku.ifBlank { product.id.take(10).uppercase() } }
    }
    val qrBitmap = remember(code, format) {
        if (format == LabelCodeFormat.QR_CODE || format == LabelCodeFormat.BOTH) {
            CodeGenerator.generateQrBitmap(code, sizePx = 220)
        } else null
    }
    val barcodeBitmap = remember(code, format) {
        if (format == LabelCodeFormat.BARCODE || format == LabelCodeFormat.BOTH) {
            CodeGenerator.generateCode128Bitmap(code, widthPx = 420, heightPx = 90)
        } else null
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.White,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        when (format) {
            LabelCodeFormat.BARCODE -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (showStoreName) {
                        Text(
                            businessName.uppercase().take(26),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF0A606B),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        product.name.take(28),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF182B32),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (showPrice) {
                        Text(
                            "${formatPkr(product.retailPrice)} / ${product.unit}",
                            style = MaterialTheme.typography.labelLarge,
                            color = PrimaryTeal,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    barcodeBitmap?.let { bmp ->
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Preview Code 128 barcode for $code",
                            contentScale = ContentScale.FillBounds,
                            filterQuality = FilterQuality.None,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                                .padding(top = 2.dp)
                        )
                    }
                    Text(
                        code,
                        style = MonoCodeStyle,
                        color = Color(0xFF334155),
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }

            LabelCodeFormat.QR_CODE -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    qrBitmap?.let { bmp ->
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Preview QR code for $code",
                            contentScale = ContentScale.Fit,
                            filterQuality = FilterQuality.None,
                            modifier = Modifier.size(72.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                        if (showStoreName) {
                            Text(
                                businessName.uppercase().take(20),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF0A606B),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            product.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF182B32),
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (showPrice) {
                            Text(
                                "${formatPkr(product.retailPrice)} / ${product.unit}",
                                style = MaterialTheme.typography.labelLarge,
                                color = PrimaryTeal,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(code, style = MonoCodeStyle, color = Color(0xFF334155), maxLines = 1)
                    }
                }
            }

            LabelCodeFormat.BOTH -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        qrBitmap?.let { bmp ->
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Preview QR code for $code",
                                contentScale = ContentScale.Fit,
                                filterQuality = FilterQuality.None,
                                modifier = Modifier.size(54.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp), modifier = Modifier.weight(1f)) {
                            if (showStoreName) {
                                Text(
                                    businessName.uppercase().take(22),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF0A606B),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                            Text(
                                product.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF182B32),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (showPrice) {
                                Text(
                                    "${formatPkr(product.retailPrice)} / ${product.unit}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PrimaryTeal,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    barcodeBitmap?.let { bmp ->
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Preview Code 128 barcode for $code",
                            contentScale = ContentScale.FillBounds,
                            filterQuality = FilterQuality.None,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(26.dp)
                        )
                    }
                    Text(
                        code,
                        style = MonoCodeStyle,
                        color = Color(0xFF334155),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 1
                    )
                }
            }
        }
    }
}
