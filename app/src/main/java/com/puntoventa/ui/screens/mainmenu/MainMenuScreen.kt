package com.puntoventa.ui.screens.mainmenu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.puntoventa.data.model.Category
import com.puntoventa.data.repository.PosRepository
import com.puntoventa.ui.components.AnimatedBackground
import com.puntoventa.ui.components.BottomNavBar
import com.puntoventa.ui.components.NavItem
import com.puntoventa.ui.components.NeonCategoryButton
import com.puntoventa.ui.theme.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun MainMenuScreen(
    repository: PosRepository,
    onCategoryClick: (String) -> Unit,
    onCartClick: () -> Unit,
    onSettingsClick: () -> Unit,
    cartItemCount: Int
) {
    val categories by repository.getMainCategories().collectAsState(initial = emptyList())
    val hasDbCategories = categories.isNotEmpty()

    var timeText by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        while (true) {
            timeText = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                .format(Calendar.getInstance().time)
            delay(1000)
        }
    }

    val glow = neonGlowAnimation()
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack)
    ) {
        AnimatedBackground()

        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "PUNTOVENTA",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontSize = 40.sp,
                        letterSpacing = 8.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = CyberNeonCyan,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.shadow(
                        elevation = 24.dp * glow,
                        shape = RoundedCornerShape(8.dp),
                        ambientColor = CyberNeonCyan.copy(alpha = 0.5f * glow),
                        spotColor = CyberNeonCyan.copy(alpha = 0.7f * glow)
                    )
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = timeText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 14.sp,
                        letterSpacing = 6.sp,
                        fontWeight = FontWeight.Light
                    ),
                    color = CyberNeonCyanDim.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(32.dp))

                if (hasDbCategories) {
                    CategoryGrid(
                        categories = categories,
                        onCategoryClick = onCategoryClick
                    )
                } else {
                    DefaultCategoryGrid(onCategoryClick = onCategoryClick)
                }

                Spacer(Modifier.height(16.dp))
            }

            BottomNavBar(
                items = listOf(
                    NavItem("home", "Home", Icons.Default.Home),
                    NavItem("cart", "Cart", Icons.Default.ShoppingCart, badge = cartItemCount),
                    NavItem("settings", "Settings", Icons.Default.Settings),
                    NavItem("reports", "Reports", Icons.Default.BarChart)
                ),
                selectedId = "home",
                onItemSelected = { id ->
                    when (id) {
                        "cart" -> onCartClick()
                        "settings" -> onSettingsClick()
                    }
                }
            )
        }
    }
}

@Composable
private fun DefaultCategoryGrid(onCategoryClick: (String) -> Unit) {
    NeonCategoryButton(
        title = "COMIDA",
        icon = Icons.Default.RestaurantMenu,
        gradientColors = listOf(Color(0xFFFF6B35), Color(0xFFFF3366)),
        onClick = { onCategoryClick("COMIDA") },
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(2.2f),
        isLarge = true
    )

    Spacer(Modifier.height(12.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        NeonCategoryButton(
            title = "BEBIDAS",
            icon = Icons.Default.LocalDrink,
            gradientColors = listOf(Color(0xFF00F0FF), Color(0xFF0066FF)),
            onClick = { onCategoryClick("BEBIDAS") },
            modifier = Modifier
                .weight(1f)
                .aspectRatio(1f)
        )
        NeonCategoryButton(
            title = "POSTRES",
            icon = Icons.Default.Cake,
            gradientColors = listOf(Color(0xFFB537F2), Color(0xFF6B35FF)),
            onClick = { onCategoryClick("POSTRES") },
            modifier = Modifier
                .weight(1f)
                .aspectRatio(1f)
        )
    }

    Spacer(Modifier.height(12.dp))

    NeonCategoryButton(
        title = "EXTRAS",
        icon = Icons.Default.Extension,
        gradientColors = listOf(Color(0xFF00E676), Color(0xFF00C853)),
        onClick = { onCategoryClick("EXTRAS") },
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(2.2f)
    )
}

@Composable
private fun CategoryGrid(
    categories: List<Category>,
    onCategoryClick: (String) -> Unit
) {
    var i = 0
    while (i < categories.size) {
        val cat = categories[i]
        val isLarge = cat.name.equals("COMIDA", ignoreCase = true)

        if (isLarge) {
            NeonCategoryButton(
                title = cat.name,
                icon = iconFromString(cat.icon),
                gradientColors = gradientFromHex(cat.colorHex),
                onClick = { onCategoryClick(cat.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2.2f),
                isLarge = true
            )
            Spacer(Modifier.height(12.dp))
            i++
        } else if (i + 1 < categories.size && !categories[i + 1].name.equals("COMIDA", ignoreCase = true)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NeonCategoryButton(
                    title = cat.name,
                    icon = iconFromString(cat.icon),
                    gradientColors = gradientFromHex(cat.colorHex),
                    onClick = { onCategoryClick(cat.id) },
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                )
                val next = categories[i + 1]
                NeonCategoryButton(
                    title = next.name,
                    icon = iconFromString(next.icon),
                    gradientColors = gradientFromHex(next.colorHex),
                    onClick = { onCategoryClick(next.id) },
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                )
            }
            Spacer(Modifier.height(12.dp))
            i += 2
        } else {
            NeonCategoryButton(
                title = cat.name,
                icon = iconFromString(cat.icon),
                gradientColors = gradientFromHex(cat.colorHex),
                onClick = { onCategoryClick(cat.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2.2f)
            )
            Spacer(Modifier.height(12.dp))
            i++
        }
    }
}

private fun gradientFromHex(hex: String): List<Color> {
    return try {
        val clean = hex.removePrefix("#")
        val argb = if (clean.length == 6) "FF$clean" else clean
        val color = Color(argb.toLong(16))
        listOf(color, color.copy(alpha = 0.6f))
    } catch (_: Exception) {
        listOf(CyberNeonCyan, CyberNeonCyan.copy(alpha = 0.6f))
    }
}

private fun iconFromString(name: String): ImageVector {
    return when (name.lowercase()) {
        "restaurant_menu", "restaurant", "comida", "food" -> Icons.Default.RestaurantMenu
        "local_drink", "drink", "bebidas", "beverage" -> Icons.Default.LocalDrink
        "cake", "postres", "dessert", "dulce" -> Icons.Default.Cake
        "extension", "extras", "extra" -> Icons.Default.Extension
        "shopping_cart", "cart" -> Icons.Default.ShoppingCart
        "home" -> Icons.Default.Home
        "settings" -> Icons.Default.Settings
        "bar_chart", "assessment", "chart", "reports" -> Icons.Default.BarChart
        "star" -> Icons.Default.Star
        "favorite" -> Icons.Default.Favorite
        "person", "people" -> Icons.Default.Person
        "search", "lupa" -> Icons.Default.Search
        "add", "plus", "agregar" -> Icons.Default.Add
        "delete", "remove", "eliminar" -> Icons.Default.Delete
        "edit", "editar" -> Icons.Default.Edit
        "check", "done" -> Icons.Default.Check
        "close", "x" -> Icons.Default.Close
        "menu" -> Icons.Default.Menu
        "info" -> Icons.Default.Info
        "warning", "alert" -> Icons.Default.Warning
        "email", "mail" -> Icons.Default.Email
        "phone", "call" -> Icons.Default.Phone
        "list" -> Icons.Default.List
        "lock" -> Icons.Default.Lock
        "notifications", "bell" -> Icons.Default.Notifications
        "refresh", "sync" -> Icons.Default.Refresh
        else -> Icons.Default.ShoppingCart
    }
}
