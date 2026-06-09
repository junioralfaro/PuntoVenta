package com.puntoventa.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey val id: String,
    val description: String,
    val amount: Double,
    val category: ExpenseCategory,
    val date: Long = System.currentTimeMillis(),
    val isRecurring: Boolean = false,
    val note: String = ""
)

enum class ExpenseCategory {
    SUPPLIES, RENT, SALARY, UTILITIES, MAINTENANCE, OTHER
}
