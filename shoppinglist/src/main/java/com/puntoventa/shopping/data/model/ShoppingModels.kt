package com.puntoventa.shopping.data.model

data class ShoppingItem(
    val id: String = "",
    val productId: String = "",
    val productName: String = "",
    val quantity: Int = 1,
    val estimatedCost: Double = 0.0,
    val isPurchased: Boolean = false,
    val purchasedBy: String = "",
    val purchasedAt: Long = 0L,
    val requestedBy: String = "",
    val lastUpdated: Long = System.currentTimeMillis()
)
