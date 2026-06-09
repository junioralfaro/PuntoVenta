package com.puntoventa.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.puntoventa.data.model.Category
import com.puntoventa.data.model.Product
import com.puntoventa.data.model.Subproduct
import com.puntoventa.data.model.SubproductOption
import com.puntoventa.data.repository.PosRepository
import com.puntoventa.ui.theme.*
import kotlinx.coroutines.launch
import java.util.UUID

private data class SubproductEntry(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val isRequired: Boolean = false,
    val maxSelections: Int = 1,
    val options: List<SubproductOptionEntry> = emptyList()
)

private data class SubproductOptionEntry(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val priceModifier: String = "0.0",
    val isDefault: Boolean = false
)

@Composable
fun ProductConfigScreen(
    productId: String?,
    repository: PosRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val categories by repository.getMainCategories().collectAsState(initial = emptyList())
    val isEditing = productId != null

    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var cost by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("0") }
    var minStock by remember { mutableStateOf("5") }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var imageUrl by remember { mutableStateOf("") }
    var purchasePercentage by remember { mutableStateOf("") }
    var extraPercentage by remember { mutableStateOf("") }
    var hasSubproducts by remember { mutableStateOf(false) }
    var subproductEntries by remember { mutableStateOf(listOf<SubproductEntry>()) }
    var showSubproductDialog by remember { mutableStateOf(false) }
    var showOptionDialog by remember { mutableStateOf(false) }
    var editingSubproductIndex by remember { mutableStateOf(-1) }
    var editingOptionSubproductIndex by remember { mutableStateOf(-1) }
    var editingOptionIndex by remember { mutableStateOf(-1) }
    var isLoading by remember { mutableStateOf(isEditing) }

    LaunchedEffect(productId) {
        if (productId != null) {
            val products = repository.getAllProducts()
            products.collect { list ->
                val product = list.find { it.id == productId }
                if (product != null) {
                    name = product.name
                    description = product.description
                    price = if (product.price > 0) product.price.toString() else ""
                    cost = if (product.cost > 0) product.cost.toString() else ""
                    stock = product.stock.toString()
                    minStock = product.minStock.toString()
                    selectedCategoryId = product.categoryId
                    imageUrl = product.imageUrl
                    purchasePercentage = if (product.purchasePercentage > 0) product.purchasePercentage.toString() else ""
                    extraPercentage = if (product.extraPercentage > 0) product.extraPercentage.toString() else ""
                    hasSubproducts = product.hasSubproducts
                    isLoading = false
                    return@collect
                }
            }
        }
    }

    LaunchedEffect(productId, hasSubproducts) {
        if (productId != null && hasSubproducts) {
            val subproducts = repository.getSubproducts(productId)
            subproducts.collect { subs ->
                val entries = mutableListOf<SubproductEntry>()
                for (sub in subs) {
                    val options = repository.getSubproductOptions(sub.id)
                    options.collect { opts ->
                        entries.add(
                            SubproductEntry(
                                id = sub.id,
                                name = sub.name,
                                isRequired = sub.isRequired,
                                maxSelections = sub.maxSelections,
                                options = opts.map { opt ->
                                    SubproductOptionEntry(
                                        id = opt.id,
                                        name = opt.name,
                                        priceModifier = opt.priceModifier.toString(),
                                        isDefault = opt.isDefault
                                    )
                                }
                            )
                        )
                    }
                }
                subproductEntries = entries
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBlack)
    ) {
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
                    text = if (isEditing) "Editar Producto" else "Nuevo Producto",
                    color = CyberTextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(24.dp))

            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = CyberNeonCyan)
                }
            }

            FormField(
                label = "Nombre",
                value = name,
                onValueChange = { name = it }
            )
            FormField(
                label = "Descripción",
                value = description,
                onValueChange = { description = it },
                singleLine = false,
                minLines = 2
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FormField(
                    label = "Precio",
                    value = price,
                    onValueChange = { price = it },
                    modifier = Modifier.weight(1f),
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal
                )
                FormField(
                    label = "Costo",
                    value = cost,
                    onValueChange = { cost = it },
                    modifier = Modifier.weight(1f),
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FormField(
                    label = "Stock",
                    value = stock,
                    onValueChange = { stock = it },
                    modifier = Modifier.weight(1f),
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                )
                FormField(
                    label = "Stock Mínimo",
                    value = minStock,
                    onValueChange = { minStock = it },
                    modifier = Modifier.weight(1f),
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                )
            }

            if (categories.isNotEmpty()) {
                CategorySelector(
                    categories = categories,
                    selectedCategoryId = selectedCategoryId,
                    onCategorySelected = { selectedCategoryId = it }
                )
            }

            FormField(
                label = "URL de Imagen",
                value = imageUrl,
                onValueChange = { imageUrl = it }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FormField(
                    label = "% de Compra",
                    value = purchasePercentage,
                    onValueChange = { purchasePercentage = it },
                    modifier = Modifier.weight(1f),
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal
                )
                FormField(
                    label = "% Extraer",
                    value = extraPercentage,
                    onValueChange = { extraPercentage = it },
                    modifier = Modifier.weight(1f),
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal
                )
            }

            Spacer(Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "Tiene subproductos",
                    color = CyberTextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = hasSubproducts,
                    onCheckedChange = { hasSubproducts = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = CyberNeonCyan,
                        checkedTrackColor = CyberNeonCyan.copy(alpha = 0.3f),
                        uncheckedThumbColor = CyberTextMuted,
                        uncheckedTrackColor = CyberNeonCyan.copy(alpha = 0.3f)
                    )
                )
            }

            if (hasSubproducts) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Configuración de Subproductos",
                    color = CyberNeonCyan,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(8.dp))

                subproductEntries.forEachIndexed { index, entry ->
                    SubproductSection(
                        entry = entry,
                        onEdit = {
                            editingSubproductIndex = index
                            showSubproductDialog = true
                        },
                        onDelete = {
                            subproductEntries = subproductEntries.toMutableList().apply { removeAt(index) }
                        },
                        onAddOption = {
                            editingOptionSubproductIndex = index
                            editingOptionIndex = -1
                            showOptionDialog = true
                        },
                        onEditOption = { optIndex ->
                            editingOptionSubproductIndex = index
                            editingOptionIndex = optIndex
                            showOptionDialog = true
                        },
                        onDeleteOption = { optIndex ->
                            val updated = subproductEntries.toMutableList()
                            val opts = updated[index].options.toMutableList()
                            opts.removeAt(optIndex)
                            updated[index] = updated[index].copy(options = opts)
                            subproductEntries = updated
                        }
                    )
                }

                Spacer(Modifier.height(8.dp))
                TextButton(
                    onClick = {
                        editingSubproductIndex = -1
                        showSubproductDialog = true
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        tint = CyberNeonCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Agregar subproducto", color = CyberNeonCyan)
                }
            }

            Spacer(Modifier.height(32.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(CyberNeonCyan, CyberNeonCyanDim)
                        )
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        scope.launch {
                            val product = Product(
                                id = productId ?: UUID.randomUUID().toString(),
                                name = name,
                                description = description,
                                price = price.toDoubleOrNull() ?: 0.0,
                                cost = cost.toDoubleOrNull() ?: 0.0,
                                purchasePercentage = purchasePercentage.toDoubleOrNull() ?: 0.0,
                                extraPercentage = extraPercentage.toDoubleOrNull() ?: 0.0,
                                imageUrl = imageUrl,
                                categoryId = selectedCategoryId ?: "",
                                stock = stock.toIntOrNull() ?: 0,
                                minStock = minStock.toIntOrNull() ?: 5,
                                hasSubproducts = hasSubproducts,
                                isActive = true
                            )
                            repository.addProduct(product)

                            if (hasSubproducts && productId != null) {
                                subproductEntries.forEach { entry ->
                                    val sub = Subproduct(
                                        id = entry.id,
                                        productId = product.id,
                                        name = entry.name,
                                        isRequired = entry.isRequired,
                                        maxSelections = entry.maxSelections
                                    )
                                    repository.addProduct(
                                        Product(
                                            id = sub.id,
                                            name = sub.name,
                                            price = 0.0,
                                            categoryId = product.categoryId,
                                            isActive = true
                                        )
                                    )
                                    entry.options.forEach { opt ->
                                        repository.addProduct(
                                            Product(
                                                id = opt.id,
                                                name = opt.name,
                                                price = opt.priceModifier.toDoubleOrNull() ?: 0.0,
                                                categoryId = product.categoryId,
                                                isActive = true
                                            )
                                        )
                                    }
                                }
                            }

                            onBack()
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Guardar Producto",
                    color = CyberBlack,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(Modifier.height(48.dp))
        }
    }

    if (showSubproductDialog) {
        AddSubproductDialog(
            initial = if (editingSubproductIndex >= 0) subproductEntries[editingSubproductIndex] else null,
            onDismiss = { showSubproductDialog = false },
            onSave = { entry ->
                val updated = subproductEntries.toMutableList()
                if (editingSubproductIndex >= 0) {
                    updated[editingSubproductIndex] = entry
                } else {
                    updated.add(entry)
                }
                subproductEntries = updated
                showSubproductDialog = false
            }
        )
    }

    if (showOptionDialog) {
        AddOptionDialog(
            initial = if (editingOptionIndex >= 0 && editingOptionSubproductIndex >= 0) {
                subproductEntries[editingOptionSubproductIndex].options.getOrNull(editingOptionIndex)
            } else null,
            onDismiss = { showOptionDialog = false },
            onSave = { option ->
                val updated = subproductEntries.toMutableList()
                val opts = updated[editingOptionSubproductIndex].options.toMutableList()
                if (editingOptionIndex >= 0 && editingOptionIndex < opts.size) {
                    opts[editingOptionIndex] = option
                } else {
                    opts.add(option)
                }
                updated[editingOptionSubproductIndex] = updated[editingOptionSubproductIndex].copy(options = opts)
                subproductEntries = updated
                showOptionDialog = false
            }
        )
    }
}

@Composable
private fun FormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardType: androidx.compose.ui.text.input.KeyboardType = androidx.compose.ui.text.input.KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = CyberTextSecondary) },
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = CyberTextPrimary,
            unfocusedTextColor = CyberTextPrimary,
            focusedBorderColor = CyberNeonCyan,
            unfocusedBorderColor = CyberNeonCyan.copy(alpha = 0.3f),
            cursorColor = CyberNeonCyan
        ),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    )
}

@Composable
private fun CategorySelector(
    categories: List<Category>,
    selectedCategoryId: String?,
    onCategorySelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedCategory = categories.find { it.id == selectedCategoryId }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Text(
            text = "Categoría",
            color = CyberTextSecondary,
            fontSize = 12.sp,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Box {
            OutlinedButton(
                onClick = { expanded = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberTextPrimary),
                border = ButtonDefaults.outlinedButtonBorder(
                    enabled = true,
                    focusedBorderColor = CyberNeonCyan,
                    unfocusedBorderColor = CyberNeonCyan.copy(alpha = 0.3f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = selectedCategory?.name ?: "Seleccionar categoría",
                    color = if (selectedCategory != null) CyberTextPrimary else CyberTextMuted,
                    modifier = Modifier.weight(1f)
                )
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = CyberSurfaceCard,
                modifier = Modifier
                    .border(1.dp, CyberNeonCyan, RoundedCornerShape(12.dp))
                    .clip(RoundedCornerShape(12.dp))
            ) {
                categories.forEach { category ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = category.name,
                                color = if (category.id == selectedCategoryId) CyberNeonCyan else CyberTextPrimary
                            )
                        },
                        onClick = {
                            onCategorySelected(category.id)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SubproductSection(
    entry: SubproductEntry,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onAddOption: () -> Unit,
    onEditOption: (Int) -> Unit,
    onDeleteOption: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(CyberSurfaceCard)
            .padding(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.name.ifBlank { "Subproducto" },
                    color = CyberTextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${entry.options.size} opción(es) · ${if (entry.isRequired) "Obligatorio" else "Opcional"}",
                    color = CyberTextMuted,
                    fontSize = 11.sp
                )
            }
            IconButton(onClick = onEdit, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Filled.Add, "Editar", tint = CyberNeonCyan, modifier = Modifier.size(16.dp))
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Filled.Delete, "Eliminar", tint = CyberCoral, modifier = Modifier.size(16.dp))
            }
        }

        entry.options.forEachIndexed { index, option ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, top = 4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(CyberSurfaceElevated.copy(alpha = 0.4f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = option.name,
                    color = CyberTextSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "$${option.priceModifier}",
                    color = CyberNeonGreen,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
                IconButton(onClick = { onEditOption(index) }, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Filled.Add, "Editar opción", tint = CyberNeonCyan, modifier = Modifier.size(14.dp))
                }
                IconButton(onClick = { onDeleteOption(index) }, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Filled.Close, "Eliminar opción", tint = CyberCoral, modifier = Modifier.size(14.dp))
                }
            }
        }

        TextButton(
            onClick = onAddOption,
            modifier = Modifier.padding(top = 4.dp)
        ) {
            Icon(Icons.Filled.Add, null, tint = CyberNeonCyan, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text("Agregar opción", color = CyberNeonCyan, fontSize = 12.sp)
        }
    }
}

@Composable
private fun AddSubproductDialog(
    initial: SubproductEntry?,
    onDismiss: () -> Unit,
    onSave: (SubproductEntry) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var isRequired by remember { mutableStateOf(initial?.isRequired ?: false) }
    var maxSelections by remember { mutableStateOf((initial?.maxSelections ?: 1).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CyberSurfaceCard,
        title = {
            Text(
                text = if (initial != null) "Editar Subproducto" else "Agregar Subproducto",
                color = CyberTextPrimary
            )
        },
        text = {
            Column {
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
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Obligatorio", color = CyberTextPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Switch(
                        checked = isRequired,
                        onCheckedChange = { isRequired = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CyberNeonCyan,
                            checkedTrackColor = CyberNeonCyan.copy(alpha = 0.3f),
                            uncheckedThumbColor = CyberTextMuted,
                            uncheckedTrackColor = CyberNeonCyan.copy(alpha = 0.3f)
                        )
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = maxSelections,
                    onValueChange = { maxSelections = it },
                    label = { Text("Selecciones máximas", color = CyberTextSecondary) },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = CyberTextPrimary,
                        unfocusedTextColor = CyberTextPrimary,
                        focusedBorderColor = CyberNeonCyan,
                        unfocusedBorderColor = CyberNeonCyan.copy(alpha = 0.3f),
                        cursorColor = CyberNeonCyan
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    SubproductEntry(
                        id = initial?.id ?: UUID.randomUUID().toString(),
                        name = name,
                        isRequired = isRequired,
                        maxSelections = maxSelections.toIntOrNull() ?: 1,
                        options = initial?.options ?: emptyList()
                    )
                )
            }) {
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

@Composable
private fun AddOptionDialog(
    initial: SubproductOptionEntry?,
    onDismiss: () -> Unit,
    onSave: (SubproductOptionEntry) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var priceModifier by remember { mutableStateOf(initial?.priceModifier ?: "0.0") }
    var isDefault by remember { mutableStateOf(initial?.isDefault ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CyberSurfaceCard,
        title = {
            Text(
                text = if (initial != null) "Editar Opción" else "Agregar Opción",
                color = CyberTextPrimary
            )
        },
        text = {
            Column {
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
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = priceModifier,
                    onValueChange = { priceModifier = it },
                    label = { Text("Modificador de precio", color = CyberTextSecondary) },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = CyberTextPrimary,
                        unfocusedTextColor = CyberTextPrimary,
                        focusedBorderColor = CyberNeonCyan,
                        unfocusedBorderColor = CyberNeonCyan.copy(alpha = 0.3f),
                        cursorColor = CyberNeonCyan
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Por defecto", color = CyberTextPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Switch(
                        checked = isDefault,
                        onCheckedChange = { isDefault = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CyberNeonCyan,
                            checkedTrackColor = CyberNeonCyan.copy(alpha = 0.3f),
                            uncheckedThumbColor = CyberTextMuted,
                            uncheckedTrackColor = CyberNeonCyan.copy(alpha = 0.3f)
                        )
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    SubproductOptionEntry(
                        id = initial?.id ?: UUID.randomUUID().toString(),
                        name = name,
                        priceModifier = priceModifier,
                        isDefault = isDefault
                    )
                )
            }) {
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
