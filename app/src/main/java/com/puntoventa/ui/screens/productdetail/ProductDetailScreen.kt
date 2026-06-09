package com.puntoventa.ui.screens.productdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.puntoventa.data.model.Product
import com.puntoventa.data.repository.PosRepository
import com.puntoventa.ui.screens.cart.CartManager
import com.puntoventa.ui.theme.*

@Composable
fun ProductDetailScreen(
    productId: String,
    repository: PosRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val products by repository.products.collectAsState(initial = emptyList())
    val product = remember(products, productId) { products.find { it.id == productId } }
    var quantity by remember { mutableIntStateOf(1) }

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
                text = product?.name ?: "Producto",
                color = CyberTextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
        }

        if (product == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Producto no encontrado", color = CyberTextSecondary)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CyberSurfaceCard),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = product.emoji ?: "📦",
                        fontSize = 64.sp
                    )
                }

                Text(
                    text = product.name,
                    color = CyberTextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Precio: $${String.format("%.2f", product.price)}",
                    color = CyberNeonCyan,
                    fontSize = 20.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )

                if (product.description != null) {
                    Text(
                        text = product.description,
                        color = CyberTextSecondary,
                        fontSize = 14.sp
                    )
                }

                Spacer(Modifier.height(8.dp))

                Text("Cantidad:", color = CyberTextPrimary, fontSize = 16.sp)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    QuantityButton(text = "-") { if (quantity > 1) quantity-- }
                    Text(
                        text = quantity.toString(),
                        color = CyberTextPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    QuantityButton(text = "+") { quantity++ }
                }

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = {
                        CartManager.addItem(product, quantity)
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberNeonCyan,
                        contentColor = CyberBlack
                    )
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Agregar al Carrito — $${String.format("%.2f", product.price * quantity)}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun QuantityButton(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(CyberNeonCyan.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
    ) {
        IconButton(onClick = onClick, modifier = Modifier.size(48.dp)) {
            Text(text = text, color = CyberNeonCyan, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
    }
}
