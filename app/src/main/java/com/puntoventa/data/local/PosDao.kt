package com.puntoventa.data.local

import androidx.room.*
import com.puntoventa.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PosDao {

    @Query("SELECT * FROM categories WHERE isActive = 1 ORDER BY displayOrder")
    fun getActiveCategories(): Flow<List<Category>>

    @Query("SELECT * FROM categories WHERE isActive = 1 AND parentCategoryId IS NULL ORDER BY displayOrder")
    fun getMainCategories(): Flow<List<Category>>

    @Query("SELECT * FROM categories WHERE parentCategoryId = :parentId AND isActive = 1 ORDER BY displayOrder")
    fun getSubcategories(parentId: String): Flow<List<Category>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: Category)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<Category>)

    @Delete
    suspend fun deleteCategory(category: Category)

    @Query("SELECT * FROM products WHERE isActive = 1 AND categoryId = :categoryId ORDER BY sortOrder")
    fun getProductsByCategory(categoryId: String): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE isActive = 1 ORDER BY sortOrder")
    fun getAllProducts(): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE isActive = 1 AND stock <= minStock")
    fun getLowStockProducts(): Flow<List<Product>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<Product>)

    @Query("UPDATE products SET stock = stock + :quantity WHERE id = :productId")
    suspend fun addStock(productId: String, quantity: Int)

    @Query("UPDATE products SET stock = stock - :quantity WHERE id = :productId")
    suspend fun removeStock(productId: String, quantity: Int)

    @Query("SELECT * FROM subproducts WHERE productId = :productId ORDER BY displayOrder")
    fun getSubproducts(productId: String): Flow<List<Subproduct>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubproduct(subproduct: Subproduct)

    @Query("SELECT * FROM subproduct_options WHERE subproductId = :subproductId ORDER BY displayOrder")
    fun getSubproductOptions(subproductId: String): Flow<List<SubproductOption>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubproductOption(option: SubproductOption)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSale(sale: Sale)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSaleItem(item: SaleItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSaleItems(items: List<SaleItem>)

    @Query("SELECT * FROM sales ORDER BY timestamp DESC")
    fun getAllSales(): Flow<List<Sale>>

    @Query("SELECT * FROM sale_items WHERE saleId = :saleId")
    suspend fun getSaleItems(saleId: String): List<SaleItem>

    @Query("SELECT SUM(total) FROM sales WHERE timestamp >= :startOfDay AND isCompleted = 1")
    fun getDailyRevenue(startOfDay: Long): Flow<Double?>

    @Query("SELECT SUM(total) FROM sales WHERE timestamp >= :startOfMonth AND isCompleted = 1")
    fun getMonthlyRevenue(startOfMonth: Long): Flow<Double?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: Expense)

    @Query("SELECT * FROM expenses ORDER BY date DESC")
    fun getAllExpenses(): Flow<List<Expense>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInventoryMovement(movement: InventoryMovement)

    @Query("SELECT * FROM inventory_movements WHERE productId = :productId ORDER BY timestamp DESC")
    fun getInventoryMovements(productId: String): Flow<List<InventoryMovement>>
}
