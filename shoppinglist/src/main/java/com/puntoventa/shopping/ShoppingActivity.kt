package com.puntoventa.shopping

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.puntoventa.shopping.data.model.ShoppingItem
import com.puntoventa.shopping.data.remote.ShoppingFirebaseService
import com.puntoventa.shopping.ui.theme.ShoppingTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class ShoppingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ShoppingTheme {
                ShoppingListScreen()
            }
        }
    }
}

@Composable
fun ShoppingListScreen() {
    val firebase = remember { ShoppingFirebaseService() }
    val items by firebase.observeShoppingList().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var userName by remember { mutableStateOf("") }
    var showNameDialog by remember { mutableStateOf(true) }
    var showAddDialog by remember { mutableStateOf(false) }

    if (showNameDialog) {
        NameInputDialog(
            onConfirm = { name ->
                userName = name
                showNameDialog = false
            }
        )
    }

    if (showAddDialog) {
        AddItemDialog(
            onConfirm = { item ->
                scope.launch {
                    firebase.addItem(item)
                    showAddDialog = false
                }
            },
            onDismiss = { showAddDialog = false }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0F))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Header(
                userName = userName,
                onAddClick = { showAddDialog = true }
            )

            if (items.isEmpty()) {
                EmptyState()
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(items, key = { it.id }) { item ->
                        ShoppingItemCard(
                            item = item,
                            currentUser = userName,
                            onTogglePurchased = {
                                scope.launch {
                                    if (item.isPurchased) {
                                        firebase.unmarkAsPurchased(item.id)
                                    } else {
                                        firebase.markAsPurchased(item.id, userName)
                                    }
                                }
                            },
                            onDelete = {
                                scope.launch {
                                    firebase.deleteItem(item.id)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Header(userName: String, onAddClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF14141F))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Lista de Compras",
                color = Color(0xFF00E676),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Hola, $userName",
                color = Color(0xFFA0A0B8),
                fontSize = 14.sp
            )
        }
        IconButton(onClick = onAddClick) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Agregar",
                tint = Color(0xFF00E676),
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun ShoppingItemCard(
    item: ShoppingItem,
    currentUser: String,
    onTogglePurchased: () -> Unit,
    onDelete: () -> Unit
) {
    val bgColor = if (item.isPurchased) Color(0xFF1A2E1A) else Color(0xFF1E1E2E)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .clickable { onTogglePurchased() }
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(
                        if (item.isPurchased) Color(0xFF00E676) else Color(0xFF3A3A4E)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (item.isPurchased) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = Color(0xFF0A0A0F),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.productName,
                    color = if (item.isPurchased) Color(0xFF666680) else Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (item.isPurchased) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "x${item.quantity}",
                        color = Color(0xFF00E676),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (item.estimatedCost > 0) {
                        Text(
                            text = "$$${String.format("%.2f", item.estimatedCost)}",
                            color = Color(0xFFA0A0B8),
                            fontSize = 12.sp
                        )
                    }
                }
                if (item.isPurchased && item.purchasedBy.isNotBlank()) {
                    Text(
                        text = "Comprado por ${item.purchasedBy}",
                        color = Color(0xFF666680),
                        fontSize = 11.sp
                    )
                }
                if (item.requestedBy.isNotBlank() && item.requestedBy != currentUser) {
                    Text(
                        text = "Solicitado por ${item.requestedBy}",
                        color = Color(0xFFA0A0B8),
                        fontSize = 11.sp
                    )
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = "Eliminar",
                    tint = Color(0xFFFF6B6B),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Filled.ShoppingCart,
                contentDescription = null,
                tint = Color(0xFF3A3A4E),
                modifier = Modifier.size(64.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Lista vacía",
                color = Color(0xFF6B6B80),
                fontSize = 18.sp
            )
            Text(
                text = "Agrega artículos para comprar",
                color = Color(0xFF6B6B80),
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun NameInputDialog(onConfirm: (String) -> Unit) {
    var name by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = {},
        containerColor = Color(0xFF1E1E2E),
        title = {
            Text(
                text = "Tu nombre",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre", color = Color(0xFFA0A0B8)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF00E676),
                    unfocusedBorderColor = Color(0xFF3A3A4E),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = Color(0xFF00E676)
                )
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank()) onConfirm(name.trim())
                },
                enabled = name.isNotBlank()
            ) {
                Text("Comenzar", color = Color(0xFF00E676), fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun AddItemDialog(onConfirm: (ShoppingItem) -> Unit, onDismiss: () -> Unit) {
    var productName by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("1") }
    var cost by remember { mutableStateOf("") }
    var requestedBy by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1E1E2E),
        title = {
            Text("Nuevo artículo", color = Color.White, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = productName,
                    onValueChange = { productName = it },
                    label = { Text("Producto", color = Color(0xFFA0A0B8)) },
                    singleLine = true,
                    colors = textFieldColors()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = quantity,
                        onValueChange = { quantity = it.filter { c -> c.isDigit() } },
                        label = { Text("Cantidad", color = Color(0xFFA0A0B8)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = textFieldColors()
                    )
                    OutlinedTextField(
                        value = cost,
                        onValueChange = { cost = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Costo est.", color = Color(0xFFA0A0B8)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = textFieldColors()
                    )
                }
                OutlinedTextField(
                    value = requestedBy,
                    onValueChange = { requestedBy = it },
                    label = { Text("Solicitado por", color = Color(0xFFA0A0B8)) },
                    singleLine = true,
                    colors = textFieldColors()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val item = ShoppingItem(
                        id = UUID.randomUUID().toString(),
                        productName = productName.trim(),
                        quantity = quantity.toIntOrNull() ?: 1,
                        estimatedCost = cost.toDoubleOrNull() ?: 0.0,
                        requestedBy = requestedBy.trim()
                    )
                    onConfirm(item)
                },
                enabled = productName.isNotBlank()
            ) {
                Text("Agregar", color = Color(0xFF00E676), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = Color(0xFFFF6B6B))
            }
        }
    )
}

@Composable
private fun textFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Color(0xFF00E676),
    unfocusedBorderColor = Color(0xFF3A3A4E),
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    cursorColor = Color(0xFF00E676)
)
