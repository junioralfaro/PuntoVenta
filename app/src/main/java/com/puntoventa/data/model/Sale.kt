package com.puntoventa.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sales")
data class Sale(
    @PrimaryKey val id: String,
    val total: Double,
    val subtotal: Double,
    val totalCost: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis(),
    val paymentMethod: String = "cash",
    val isCompleted: Boolean = false
)

@Entity(tableName = "sale_items")
data class SaleItem(
    @PrimaryKey val id: String,
    val saleId: String,
    val productId: String,
    val productName: String,
    val quantity: Int,
    val unitPrice: Double,
    val unitCost: Double = 0.0,
    val subproductSelections: String = "",
    val totalPrice: Double,
    val totalCost: Double = 0.0
)
