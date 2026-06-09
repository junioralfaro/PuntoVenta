package com.puntoventa.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subproducts")
data class Subproduct(
    @PrimaryKey val id: String,
    val productId: String,
    val name: String,
    val isRequired: Boolean = false,
    val maxSelections: Int = 1,
    val displayOrder: Int = 0
)

@Entity(tableName = "subproduct_options")
data class SubproductOption(
    @PrimaryKey val id: String,
    val subproductId: String,
    val name: String,
    val priceModifier: Double = 0.0,
    val isDefault: Boolean = false,
    val displayOrder: Int = 0
)
