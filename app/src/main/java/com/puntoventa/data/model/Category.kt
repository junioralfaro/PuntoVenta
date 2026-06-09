package com.puntoventa.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey val id: String,
    val name: String,
    val icon: String = "",
    val colorHex: String = "#00F0FF",
    val displayOrder: Int = 0,
    val parentCategoryId: String? = null,
    val isActive: Boolean = true
)
