package com.puntoventa.ui.navigation

import androidx.compose.animation.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.puntoventa.data.repository.PosRepository
import com.puntoventa.ui.screens.mainmenu.MainMenuScreen
import com.puntoventa.ui.screens.submenu.SubmenuScreen
import com.puntoventa.ui.screens.cart.CartScreen
import com.puntoventa.ui.screens.settings.SettingsScreen
import com.puntoventa.ui.screens.settings.MenuConfigScreen
import com.puntoventa.ui.screens.settings.ProductConfigScreen
import com.puntoventa.ui.screens.inventory.InventoryScreen
import com.puntoventa.ui.screens.reports.ReportsScreen
import com.puntoventa.ui.screens.checkout.CheckoutScreen
import com.puntoventa.ui.screens.expenses.ExpensesScreen
import com.puntoventa.ui.screens.productdetail.ProductDetailScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    repository: PosRepository,
    cartItemCount: Int,
    onCartClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = NavRoutes.MAIN_MENU,
        modifier = modifier
    ) {
        composable(NavRoutes.MAIN_MENU) {
            MainMenuScreen(
                repository = repository,
                onCategoryClick = { categoryId ->
                    navController.navigate(NavRoutes.submenu(categoryId))
                },
                onCartClick = onCartClick,
                onSettingsClick = { navController.navigate(NavRoutes.SETTINGS) },
                cartItemCount = cartItemCount
            )
        }

        composable(
            route = NavRoutes.SUBMENU,
            arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
        ) { backStackEntry ->
            val categoryId = backStackEntry.arguments?.getString("categoryId") ?: return@composable
            SubmenuScreen(
                categoryId = categoryId,
                repository = repository,
                onBack = { navController.popBackStack() },
                onCartClick = onCartClick,
                cartItemCount = cartItemCount,
                onProductClick = { productId ->
                    navController.navigate(NavRoutes.productDetail(productId))
                }
            )
        }

        composable(NavRoutes.CART) {
            CartScreen(
                repository = repository,
                onBack = { navController.popBackStack() },
                onCheckout = { navController.navigate(NavRoutes.CHECKOUT) }
            )
        }

        composable(NavRoutes.SETTINGS) {
            SettingsScreen(
                repository = repository,
                onBack = { navController.popBackStack() },
                onMenuConfig = { navController.navigate(NavRoutes.MENU_CONFIG) },
                onInventory = { navController.navigate(NavRoutes.INVENTORY) },
                onReports = { navController.navigate(NavRoutes.REPORTS) },
                onExpenses = { navController.navigate(NavRoutes.EXPENSES) }
            )
        }

        composable(NavRoutes.MENU_CONFIG) {
            MenuConfigScreen(
                repository = repository,
                onBack = { navController.popBackStack() },
                onEditProduct = { productId ->
                    navController.navigate(NavRoutes.productConfig(productId))
                },
                onAddProduct = {
                    navController.navigate(NavRoutes.productConfig(null))
                }
            )
        }

        composable(
            route = NavRoutes.PRODUCT_CONFIG,
            arguments = listOf(navArgument("productId") { type = NavType.StringType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId")
            ProductConfigScreen(
                productId = if (productId == "new") null else productId,
                repository = repository,
                onBack = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.INVENTORY) {
            InventoryScreen(
                repository = repository,
                onBack = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.REPORTS) {
            ReportsScreen(
                repository = repository,
                onBack = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.EXPENSES) {
            ExpensesScreen(
                repository = repository,
                onBack = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.CHECKOUT) {
            CheckoutScreen(
                repository = repository,
                onBack = { navController.popBackStack() },
                onComplete = {
                    navController.navigate(NavRoutes.MAIN_MENU) {
                        popUpTo(NavRoutes.MAIN_MENU) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = NavRoutes.PRODUCT_DETAIL,
            arguments = listOf(navArgument("productId") { type = NavType.StringType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId") ?: return@composable
            ProductDetailScreen(
                productId = productId,
                repository = repository,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
