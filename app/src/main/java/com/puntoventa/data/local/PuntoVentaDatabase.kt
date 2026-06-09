package com.puntoventa.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.puntoventa.data.model.*

@Database(
    entities = [
        Category::class,
        Product::class,
        Subproduct::class,
        SubproductOption::class,
        Sale::class,
        SaleItem::class,
        InventoryMovement::class,
        Expense::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PuntoVentaDatabase : RoomDatabase() {
    abstract fun posDao(): PosDao

    companion object {
        @Volatile
        private var INSTANCE: PuntoVentaDatabase? = null

        fun getInstance(context: Context): PuntoVentaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PuntoVentaDatabase::class.java,
                    "puntoventa_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
