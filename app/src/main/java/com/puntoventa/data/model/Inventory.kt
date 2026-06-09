package com.puntoventa.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "inventory_movements")
data class InventoryMovement(
    @PrimaryKey val id: String,
    val productId: String,
    val quantity: Int,
    val type: MovementType,
    val timestamp: Long = System.currentTimeMillis(),
    val note: String = ""
)

enum class MovementType {
    INCOMING, OUTGOING, ADJUSTMENT
}
