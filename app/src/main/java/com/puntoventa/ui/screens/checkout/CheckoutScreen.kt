package com.puntoventa.ui.screens.checkout

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.puntoventa.data.model.Sale
import com.puntoventa.data.model.SaleItem
import com.puntoventa.data.repository.PosRepository
import com.puntoventa.ui.screens.cart.CartManager
import com.puntoventa.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun CheckoutScreen(
    repository: PosRepository,
    onBack: () -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var processing by remember { mutableStateOf(false) }
    var completed by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBlack)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberSurface)
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Atrás", tint = CyberTextPrimary)
            }
            Text(
                text = "Checkout",
                color = CyberTextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
        }

        if (completed) {
            CompletionScreen(onComplete = onComplete)
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Resumen del Pedido",
                    color = CyberNeonCyan,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )

                val items = CartManager.items
                if (items.isEmpty()) {
                    Text(
                        text = "No hay productos en el carrito",
                        color = CyberTextSecondary,
                        modifier = Modifier.padding(vertical = 24.dp),
                        textAlign = TextAlign.Center
                    )
                } else {
                    items.entries.forEach { (_, cartItem) ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(CyberSurfaceCard)
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = cartItem.product.name,
                                        color = CyberTextPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "x${cartItem.quantity}  @ $${String.format("%.2f", cartItem.product.price)}",
                                        color = CyberTextSecondary,
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                                Text(
                                    text = "$${String.format("%.2f", cartItem.product.price * cartItem.quantity)}",
                                    color = CyberNeonCyan,
                                    fontSize = 15.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    DividerLine()
                    Spacer(Modifier.height(8.dp))

                    SummaryLine("Subtotal", CartManager.subtotal)
                    if (CartManager.totalPurchasePercentage > 0) {
                        SummaryLine("% Compra", CartManager.totalPurchasePercentage)
                    }
                    if (CartManager.totalExtraPercentage > 0) {
                        SummaryLine("% Extra", CartManager.totalExtraPercentage)
                    }
                    DividerLine()
                    SummaryLine("Total", CartManager.grandTotal, bold = true, accent = true)

                    Spacer(Modifier.height(16.dp))

                    if (errorMessage != null) {
                        Text(
                            text = errorMessage!!,
                            color = CyberCoral,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Button(
                        onClick = {
                            processing = true
                            errorMessage = null
                            scope.launch {
                                try {
                                    val items = CartManager.items
                                    val saleId = java.util.UUID.randomUUID().toString()
                                    val saleItems = items.entries.map { (_, ci) ->
                                        SaleItem(
                                            id = java.util.UUID.randomUUID().toString(),
                                            saleId = saleId,
                                            productId = ci.product.id,
                                            productName = ci.product.name,
                                            quantity = ci.quantity,
                                            unitPrice = ci.product.price,
                                            totalPrice = ci.product.price * ci.quantity
                                        )
                                    }
                                    val sale = Sale(
                                        id = saleId,
                                        total = CartManager.grandTotal,
                                        subtotal = CartManager.subtotal,
                                        totalCost = CartManager.totalPurchasePercentage + CartManager.totalExtraPercentage,
                                        isCompleted = true
                                    )
                                    repository.insertSale(sale)
                                    repository.insertSaleItems(saleItems)
                                    CartManager.clear()
                                    completed = true
                                } catch (e: Exception) {
                                    errorMessage = "Error al procesar: ${e.message}"
                                } finally {
                                    processing = false
                                }
                            }
                        },
                        enabled = !processing && items.isNotEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberNeonCyan,
                            contentColor = CyberBlack
                        )
                    ) {
                        Text(
                            text = if (processing) "Procesando..." else "Completar Venta",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryLine(label: String, value: Double, bold: Boolean = false, accent: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = if (accent) CyberTextPrimary else CyberTextSecondary,
            fontSize = if (bold) 16.sp else 14.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            text = "$${String.format("%.2f", value)}",
            color = if (accent) CyberNeonCyan else CyberTextSecondary,
            fontSize = if (bold) 16.sp else 14.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun DividerLine() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(CyberNeonCyan.copy(alpha = 0.3f))
    )
}

@Composable
private fun CompletionScreen(onComplete: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition()
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse)
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = CyberNeonGreen,
            modifier = Modifier.size(96.dp * scale)
        )
        Spacer(Modifier.height(24.dp))
        Text(
            text = "¡Venta Completada!",
            color = CyberTextPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(32.dp))
        Button(
            onClick = onComplete,
            modifier = Modifier.padding(horizontal = 32.dp).height(48.dp).fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CyberNeonCyan, contentColor = CyberBlack)
        ) {
            Text("Volver al Menú", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}
