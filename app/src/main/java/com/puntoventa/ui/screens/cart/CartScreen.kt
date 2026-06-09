package com.puntoventa.ui.screens.cart

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.puntoventa.data.model.Product
import com.puntoventa.data.repository.PosRepository
import com.puntoventa.ui.theme.*

object CartManager {
    private val _items = mutableStateMapOf<String, CartItem>()
    val items: Map<String, CartItem> get() = _items

    data class CartItem(val product: Product, var quantity: Int)

    fun addItem(product: Product, quantity: Int = 1) {
        _items[product.id] = CartItem(
            product = product,
            quantity = (_items[product.id]?.quantity ?: 0) + quantity
        )
    }

    fun removeItem(productId: String) {
        _items.remove(productId)
    }

    fun updateQuantity(productId: String, quantity: Int) {
        if (quantity <= 0) {
            _items.remove(productId)
        } else {
            _items[productId]?.let { _items[productId] = it.copy(quantity = quantity) }
        }
    }

    fun clear() {
        _items.clear()
    }

    val totalItems: Int get() = _items.values.sumOf { it.quantity }

    val subtotal: Double get() = _items.values.sumOf { it.product.price * it.quantity }

    val totalPurchasePercentage: Double get() =
        _items.values.sumOf { it.product.price * it.quantity * it.product.purchasePercentage / 100.0 }

    val totalExtraPercentage: Double get() =
        _items.values.sumOf { it.product.price * it.quantity * it.product.extraPercentage / 100.0 }

    val grandTotal: Double get() = subtotal + totalPurchasePercentage + totalExtraPercentage
}

@Composable
fun CartScreen(
    repository: PosRepository,
    onBack: () -> Unit,
    onCheckout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val items by remember { derivedStateOf { CartManager.items } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBlack)
    ) {
        Header(
            title = "Carrito",
            itemCount = CartManager.totalItems,
            onBack = onBack,
            onClear = {
                CartManager.clear()
            }
        )

        if (items.isEmpty()) {
            EmptyCart(modifier = Modifier.weight(1f))
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(
                    items = items.entries.toList(),
                    key = { it.key }
                ) { (productId, cartItem) ->
                    CartItemRow(
                        cartItem = cartItem,
                        onIncrement = { CartManager.updateQuantity(productId, cartItem.quantity + 1) },
                        onDecrement = { CartManager.updateQuantity(productId, cartItem.quantity - 1) },
                        onRemove = { CartManager.removeItem(productId) }
                    )
                }
            }
        }

        if (items.isNotEmpty()) {
            CartSummary(
                subtotal = CartManager.subtotal,
                purchasePercentageTotal = CartManager.totalPurchasePercentage,
                extraPercentageTotal = CartManager.totalExtraPercentage,
                grandTotal = CartManager.grandTotal,
                onCheckout = onCheckout
            )
        }
    }
}

@Composable
private fun Header(
    title: String,
    itemCount: Int,
    onBack: () -> Unit,
    onClear: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CyberSurface)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Atrás",
                tint = CyberTextPrimary
            )
        }
        Text(
            text = title,
            color = CyberTextPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        if (itemCount > 0) {
            IconButton(onClick = onClear) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Limpiar carrito",
                    tint = CyberTextSecondary
                )
            }
        }
    }
}

@Composable
private fun CartItemRow(
    cartItem: CartManager.CartItem,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit
) {
    val product = cartItem.product
    val totalPrice = product.price * cartItem.quantity

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        CyberSurfaceCard,
                        CyberSurfaceCard.copy(alpha = 0.05f)
                    )
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .then(
                Modifier
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                CyberNeonCyan,
                                CyberNeonCyan.copy(alpha = 0.3f)
                            )
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(1.dp)
                    .background(CyberSurfaceCard, RoundedCornerShape(15.dp))
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    color = CyberTextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "$${String.format("%.2f", product.price)} c/u",
                    color = CyberTextSecondary,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                QuantityButton(
                    text = "-",
                    onClick = onDecrement
                )
                Text(
                    text = cartItem.quantity.toString(),
                    color = CyberTextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp),
                    textAlign = TextAlign.Center,
                    fontFamily = FontFamily.Monospace
                )
                QuantityButton(
                    text = "+",
                    onClick = onIncrement
                )
            }

            Spacer(Modifier.width(16.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$${String.format("%.2f", totalPrice)}",
                    color = CyberNeonCyan,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(Modifier.height(4.dp))
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar",
                        tint = CyberCoral,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuantityButton(
    text: String,
    onClick: () -> Unit
) {
    val containerSize = 36.dp
    Box(
        modifier = Modifier
            .size(containerSize)
            .clip(CircleShape)
            .background(CyberNeonCyan.copy(alpha = 0.15f))
            .shadow(
                elevation = 4.dp,
                shape = CircleShape,
                ambientColor = CyberNeonCyan.copy(alpha = 0.3f),
                spotColor = CyberNeonCyan.copy(alpha = 0.5f)
            ),
        contentAlignment = Alignment.Center
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.size(containerSize)
        ) {
            Text(
                text = text,
                color = CyberNeonCyan,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun CartSummary(
    subtotal: Double,
    purchasePercentageTotal: Double,
    extraPercentageTotal: Double,
    grandTotal: Double,
    onCheckout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CyberSurface)
            .padding(16.dp)
    ) {
        SummaryRow(label = "Subtotal", value = subtotal)
        if (purchasePercentageTotal > 0) {
            SummaryRow(label = "% Compra", value = purchasePercentageTotal)
        }
        if (extraPercentageTotal > 0) {
            SummaryRow(label = "% Extra", value = extraPercentageTotal)
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Total",
                color = CyberTextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "$${String.format("%.2f", grandTotal)}",
                color = CyberNeonCyan,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }
        Spacer(Modifier.height(16.dp))
        NeonCheckoutButton(onClick = onCheckout)
    }
}

@Composable
private fun SummaryRow(label: String, value: Double) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = CyberTextSecondary,
            fontSize = 14.sp
        )
        Text(
            text = "$${String.format("%.2f", value)}",
            color = CyberTextSecondary,
            fontSize = 14.sp,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
private fun NeonCheckoutButton(onClick: () -> Unit) {
    val glowAlpha = neonGlowAnimation()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(CyberNeonCyan, CyberNeonCyanDim)
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .shadow(
                elevation = 8.dp * glowAlpha,
                shape = RoundedCornerShape(16.dp),
                ambientColor = CyberNeonCyan.copy(alpha = 0.3f * glowAlpha),
                spotColor = CyberNeonCyan.copy(alpha = 0.5f * glowAlpha)
            ),
        contentAlignment = Alignment.Center
    ) {
        IconButton(onClick = onClick, modifier = Modifier.fillMaxSize()) {
            Text(
                text = "Proceder al Pago",
                color = CyberBlack,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun EmptyCart(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "🛒",
                fontSize = 64.sp
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Tu carrito está vacío",
                color = CyberTextSecondary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Agrega productos desde el menú",
                color = CyberTextMuted,
                fontSize = 14.sp
            )
        }
    }
}
