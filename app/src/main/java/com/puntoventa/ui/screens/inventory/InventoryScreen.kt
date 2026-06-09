package com.puntoventa.ui.screens.inventory

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.puntoventa.data.model.Product
import com.puntoventa.data.repository.PosRepository
import com.puntoventa.ui.components.GlassCard
import com.puntoventa.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun InventoryScreen(
    repository: PosRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val products by repository.getAllProducts().collectAsState(initial = emptyList())
    var searchQuery by remember { mutableStateOf("") }
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var stockQuantity by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    val filteredProducts = remember(products, searchQuery) {
        if (searchQuery.isBlank()) products
        else products.filter { it.name.contains(searchQuery, ignoreCase = true) }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBlack)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(Modifier.height(48.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Atrás",
                        tint = CyberTextPrimary
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Inventario",
                    color = CyberTextPrimary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(16.dp))

            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                cornerRadius = 12.dp
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = CyberTextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    TextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                "Buscar producto...",
                                color = CyberTextMuted,
                                fontSize = 14.sp
                            )
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            cursorColor = CyberNeonCyan,
                            focusedTextColor = CyberTextPrimary,
                            unfocusedTextColor = CyberTextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(filteredProducts, key = { it.id }) { product ->
                    val statusColor = when {
                        product.stock <= 0 -> CyberCoral
                        product.stock <= product.minStock -> CyberGold
                        else -> CyberNeonGreen
                    }
                    val statusLabel = when {
                        product.stock <= 0 -> "Sin stock"
                        product.stock <= product.minStock -> "Stock bajo"
                        else -> "En stock"
                    }

                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { selectedProduct = product }
                            ),
                        cornerRadius = 16.dp,
                        borderColor = if (product.stock <= product.minStock) CyberCoral else CyberNeonCyan
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = product.name,
                                    color = CyberTextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Stock: ${product.stock}",
                                        color = if (product.stock <= product.minStock) CyberCoral else CyberTextSecondary,
                                        fontSize = 14.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = if (product.stock <= product.minStock) FontWeight.Bold else FontWeight.Normal
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = "Mín: ${product.minStock}",
                                        color = CyberTextMuted,
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(statusColor)
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = statusLabel,
                                    color = statusColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (selectedProduct != null) {
        AlertDialog(
            onDismissRequest = {
                selectedProduct = null
                stockQuantity = ""
            },
            containerColor = CyberSurface,
            title = {
                Text(
                    text = "Agregar Stock",
                    color = CyberTextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = "Producto: ${selectedProduct?.name}",
                        color = CyberTextSecondary,
                        fontSize = 14.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Stock actual: ${selectedProduct?.stock}",
                        color = CyberTextSecondary,
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = stockQuantity,
                        onValueChange = { stockQuantity = it.filter { c -> c.isDigit() } },
                        label = { Text("Cantidad a agregar", color = CyberTextMuted) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = CyberTextPrimary,
                            unfocusedTextColor = CyberTextPrimary,
                            focusedBorderColor = CyberNeonCyan,
                            unfocusedBorderColor = CyberNeonCyan.copy(alpha = 0.3f),
                            cursorColor = CyberNeonCyan
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val quantity = stockQuantity.toIntOrNull()
                        if (quantity != null && quantity > 0 && selectedProduct != null) {
                            scope.launch {
                                repository.addStock(selectedProduct!!.id, quantity)
                            }
                        }
                        selectedProduct = null
                        stockQuantity = ""
                    }
                ) {
                    Text("Agregar", color = CyberNeonCyan)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        selectedProduct = null
                        stockQuantity = ""
                    }
                ) {
                    Text("Cancelar", color = CyberTextMuted)
                }
            }
        )
    }
}
