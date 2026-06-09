package com.puntoventa.ui.navigation

object NavRoutes {
    const val MAIN_MENU = "main_menu"
    const val SUBMENU = "submenu/{categoryId}"
    const val PRODUCT_DETAIL = "product_detail/{productId}"
    const val CART = "cart"
    const val CHECKOUT = "checkout"
    const val SETTINGS = "settings"
    const val MENU_CONFIG = "menu_config"
    const val PRODUCT_CONFIG = "product_config/{productId}"
    const val INVENTORY = "inventory"
    const val REPORTS = "reports"
    const val EXPENSES = "expenses"

    fun submenu(categoryId: String) = "submenu/$categoryId"
    fun productDetail(productId: String) = "product_detail/$productId"
    fun productConfig(productId: String?) = if (productId != null) "product_config/$productId" else "product_config/new"
}
