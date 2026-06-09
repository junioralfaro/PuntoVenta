package com.puntoventa.data.model

data class ShoppingItem(
    val id: String,
    val productId: String,
    val productName: String,
    val quantity: Int,
    val estimatedCost: Double,
    val isPurchased: Boolean = false,
    val purchasedBy: String = "",
    val purchasedAt: Long = 0L,
    val requestedBy: String = "",
    val lastUpdated: Long = System.currentTimeMillis()
)
