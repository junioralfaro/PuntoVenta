package com.puntoventa

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.rememberNavController
import com.puntoventa.ui.navigation.AppNavHost
import com.puntoventa.ui.screens.cart.CartManager
import com.puntoventa.ui.screens.cart.CartScreen
import com.puntoventa.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PuntoVentaTheme {
                val app = application as PuntoVentaApp
                val navController = rememberNavController()
                var showCart by remember { mutableStateOf(false) }
                val cartItemCount by remember { derivedStateOf { CartManager.totalItems } }

                Box(modifier = Modifier.fillMaxSize()) {
                    AppNavHost(
                        navController = navController,
                        repository = app.repository,
                        cartItemCount = cartItemCount,
                        onCartClick = { showCart = true },
                        modifier = Modifier.fillMaxSize()
                    )

                    AnimatedVisibility(
                        visible = showCart,
                        enter = slideInHorizontally { it },
                        exit = slideOutHorizontally { it }
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.5f))
                                    .clickable { showCart = false }
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(0.85f)
                                    .align(Alignment.CenterEnd)
                            ) {
                                CartScreen(
                                    repository = app.repository,
                                    onBack = { showCart = false },
                                    onCheckout = {
                                        showCart = false
                                        navController.navigate("checkout") {
                                            launchSingleTop = true
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
