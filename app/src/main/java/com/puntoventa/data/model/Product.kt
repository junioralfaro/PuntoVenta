package com.puntoventa.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey val id: String,
    val name: String,
    val description: String = "",
    val emoji: String = "",
    val price: Double,
    val cost: Double = 0.0,
    val purchasePercentage: Double = 0.0,
    val extraPercentage: Double = 0.0,
    val imageUrl: String = "",
    val categoryId: String,
    val stock: Int = 0,
    val minStock: Int = 5,
    val hasSubproducts: Boolean = false,
    val isActive: Boolean = true,
    val sortOrder: Int = 0
)
