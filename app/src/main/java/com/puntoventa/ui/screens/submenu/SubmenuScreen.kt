package com.puntoventa.ui.screens.submenu

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.puntoventa.data.model.Category
import com.puntoventa.data.model.Product
import com.puntoventa.data.repository.PosRepository
import com.puntoventa.ui.components.*
import com.puntoventa.ui.screens.cart.CartManager
import com.puntoventa.ui.theme.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.runtime.derivedStateOf

@Composable
fun SubmenuScreen(
    categoryId: String,
    repository: PosRepository,
    onBack: () -> Unit,
    onCartClick: () -> Unit,
    cartItemCount: Int,
    onProductClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeCategoryId by remember { mutableStateOf(categoryId) }
    var headerName by remember { mutableStateOf(categoryId) }

    LaunchedEffect(categoryId) {
        activeCategoryId = categoryId
    }

    val mainCategories by repository.getMainCategories().collectAsState(initial = emptyList())

    LaunchedEffect(mainCategories, activeCategoryId) {
        mainCategories.find { it.id == activeCategoryId }?.let {
            headerName = it.name
        }
    }

    val subcategories by repository.getSubcategories(activeCategoryId)
        .collectAsState(initial = emptyList())
    val products by repository.getProductsByCategory(activeCategoryId)
        .collectAsState(initial = emptyList())

    val coroutineScope = rememberCoroutineScope()
    val tapJob = remember { mutableStateOf<Job?>(null) }

    val totalItems by remember { derivedStateOf { CartManager.totalItems } }
    val totalPrice by remember { derivedStateOf { CartManager.subtotal } }

    fun handleProductTap(product: Product) {
        val existingJob = tapJob.value
        if (existingJob?.isActive == true) {
            existingJob.cancel()
            CartManager.addItem(product, 2)
            tapJob.value = null
        } else {
            tapJob.value = coroutineScope.launch {
                delay(300L)
                CartManager.addItem(product, 1)
                tapJob.value = null
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBlack)
    ) {
        AnimatedBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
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
                    text = headerName,
                    color = CyberTextPrimary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (subcategories.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(subcategories) { subcategory ->
                        SubcategoryChip(
                            subcategory = subcategory,
                            isSelected = activeCategoryId == subcategory.id,
                            onClick = {
                                activeCategoryId = subcategory.id
                                headerName = subcategory.name
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            ProductCardGrid(
                products = products,
                onProductTap = { handleProductTap(it) },
                onProductDoubleTap = { CartManager.addItem(it, 2) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            Spacer(Modifier.height(100.dp))
        }

        if (totalItems > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            ) {
                GlassCard(
                    cornerRadius = 20.dp,
                    borderWidth = 1.dp
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "$totalItems artículo${if (totalItems != 1) "s" else ""}",
                                color = CyberTextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "$${String.format("%.2f", totalPrice)}",
                                color = CyberNeonCyan,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        NeonCategoryButton(
                            title = "Ver Carrito",
                            icon = Icons.Filled.ShoppingCart,
                            gradientColors = listOf(CyberNeonCyan, CyberNeonPurple),
                            onClick = onCartClick,
                            isLarge = false,
                            glowColor = CyberNeonCyan
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SubcategoryChip(
    subcategory: Category,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (isSelected) CyberNeonCyan.copy(alpha = 0.15f) else CyberSurfaceCard
    val borderColor = if (isSelected) CyberNeonCyan else CyberNeonCyan.copy(alpha = 0.3f)
    val textColor = if (isSelected) CyberNeonCyan else CyberTextSecondary

    GlassCard(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        backgroundColor = bgColor,
        borderColor = borderColor,
        borderWidth = 1.dp,
        cornerRadius = 24.dp
    ) {
        Text(
            text = subcategory.name,
            color = textColor,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}
