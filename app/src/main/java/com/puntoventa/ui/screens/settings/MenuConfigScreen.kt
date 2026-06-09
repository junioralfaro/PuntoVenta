package com.puntoventa.ui.screens.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.puntoventa.data.model.Category
import com.puntoventa.data.model.Product
import com.puntoventa.data.repository.PosRepository
import com.puntoventa.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MenuConfigScreen(
    repository: PosRepository,
    onBack: () -> Unit,
    onEditProduct: (String) -> Unit,
    onAddProduct: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val categories by repository.getMainCategories().collectAsState(initial = emptyList())
    var expandedCategories by remember { mutableStateOf(setOf<String>()) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<Category?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBlack)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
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
                    text = "Configurar Menú",
                    color = CyberTextPrimary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(16.dp))

            if (categories.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay categorías. Agrega productos desde el botón inferior.",
                        color = CyberTextMuted,
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(categories, key = { it.id }) { category ->
                        val isExpanded = expandedCategories.contains(category.id)
                        val products by repository.getProductsByCategory(category.id)
                            .collectAsState(initial = emptyList())
                        var showCategoryMenu by remember { mutableStateOf(false) }

                        CategoryCard(
                            category = category,
                            isExpanded = isExpanded,
                            products = products,
                            onToggleExpand = {
                                expandedCategories = if (isExpanded) {
                                    expandedCategories - category.id
                                } else {
                                    expandedCategories + category.id
                                }
                            },
                            onLongClick = { showCategoryMenu = true },
                            onProductTap = { product ->
                                onEditProduct(product.id)
                            },
                            onEditProduct = { product ->
                                onEditProduct(product.id)
                            },
                            onDeleteProduct = { product ->
                                scope.launch {
                                    repository.addProduct(product.copy(isActive = false))
                                }
                            }
                        )

                        if (showCategoryMenu) {
                            AlertDialog(
                                onDismissRequest = { showCategoryMenu = false },
                                containerColor = CyberSurfaceCard,
                                title = {
                                    Text(
                                        text = category.name,
                                        color = CyberTextPrimary
                                    )
                                },
                                text = {
                                    Text(
                                        text = "¿Qué deseas hacer con esta categoría?",
                                        color = CyberTextSecondary
                                    )
                                },
                                confirmButton = {
                                    TextButton(onClick = {
                                        showCategoryMenu = false
                                        editingCategory = category
                                        showCategoryDialog = true
                                    }) {
                                        Text("Editar", color = CyberNeonCyan)
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = {
                                        showCategoryMenu = false
                                        scope.launch {
                                            repository.deleteCategory(category)
                                        }
                                    }) {
                                        Text("Eliminar", color = CyberCoral)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onAddProduct,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp),
            containerColor = CyberNeonCyan,
            contentColor = CyberBlack,
            shape = CircleShape
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Agregar Producto"
            )
        }

        if (showCategoryDialog && editingCategory != null) {
            EditCategoryDialog(
                category = editingCategory!!,
                onDismiss = { showCategoryDialog = false; editingCategory = null },
                onSave = { name ->
                    scope.launch {
                        repository.insertCategory(
                            editingCategory!!.copy(name = name)
                        )
                    }
                    showCategoryDialog = false
                    editingCategory = null
                }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CategoryCard(
    category: Category,
    isExpanded: Boolean,
    products: List<Product>,
    onToggleExpand: () -> Unit,
    onLongClick: () -> Unit,
    onProductTap: (Product) -> Unit,
    onEditProduct: (Product) -> Unit,
    onDeleteProduct: (Product) -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "scale"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .background(CyberSurfaceCard)
            .border(1.dp, CyberNeonCyan, RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = onToggleExpand,
                onLongClick = onLongClick
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CyberSurfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Fastfood,
                    contentDescription = null,
                    tint = CyberNeonCyan,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.name,
                    color = CyberTextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${products.size} producto(s)",
                    color = CyberTextMuted,
                    fontSize = 12.sp
                )
            }
            IconButton(onClick = onToggleExpand) {
                Icon(
                    imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (isExpanded) "Colapsar" else "Expandir",
                    tint = CyberTextSecondary
                )
            }
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                products.forEach { product ->
                    ProductItemRow(
                        product = product,
                        onTap = { onProductTap(product) },
                        onEdit = { onEditProduct(product) },
                        onDelete = { onDeleteProduct(product) }
                    )
                }
                if (products.isEmpty()) {
                    Text(
                        text = "Sin productos en esta categoría",
                        color = CyberTextMuted,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductItemRow(
    product: Product,
    onTap: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CyberSurfaceElevated.copy(alpha = 0.5f))
            .border(1.dp, CyberNeonCyan.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onTap
            )
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = product.name,
                color = CyberTextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "$${String.format("%.2f", product.price)}",
                    color = CyberNeonCyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Stock: ${product.stock}",
                    color = if (product.stock <= product.minStock) CyberCoral else CyberTextMuted,
                    fontSize = 12.sp
                )
            }
        }
        Row {
            IconButton(
                onClick = onEdit,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Editar",
                    tint = CyberNeonCyan,
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Eliminar",
                    tint = CyberCoral,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun EditCategoryDialog(
    category: Category,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var name by remember { mutableStateOf(category.name) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CyberSurfaceCard,
        title = {
            Text(
                text = "Editar Categoría",
                color = CyberTextPrimary
            )
        },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre", color = CyberTextSecondary) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = CyberTextPrimary,
                    unfocusedTextColor = CyberTextPrimary,
                    focusedBorderColor = CyberNeonCyan,
                    unfocusedBorderColor = CyberNeonCyan.copy(alpha = 0.3f),
                    cursorColor = CyberNeonCyan
                )
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(name) }) {
                Text("Guardar", color = CyberNeonCyan)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = CyberTextMuted)
            }
        }
    )
}
