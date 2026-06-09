package com.puntoventa.data.repository

import com.puntoventa.data.local.PosDao
import com.puntoventa.data.model.*
import com.puntoventa.data.remote.FirebaseService
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class PosRepository(
    private val dao: PosDao,
    private val firebase: FirebaseService
) {
    fun getMainCategories(): Flow<List<Category>> = dao.getMainCategories()
    fun getSubcategories(parentId: String): Flow<List<Category>> = dao.getSubcategories(parentId)
    fun getProductsByCategory(categoryId: String): Flow<List<Product>> = dao.getProductsByCategory(categoryId)
    fun getAllProducts(): Flow<List<Product>> = dao.getAllProducts()
    fun getLowStockProducts(): Flow<List<Product>> = dao.getLowStockProducts()
    fun getSubproducts(productId: String): Flow<List<Subproduct>> = dao.getSubproducts(productId)
    fun getSubproductOptions(subproductId: String): Flow<List<SubproductOption>> = dao.getSubproductOptions(subproductId)
    fun getAllSales(): Flow<List<Sale>> = dao.getAllSales()
    fun getDailyRevenue(startOfDay: Long): Flow<Double?> = dao.getDailyRevenue(startOfDay)
    fun getMonthlyRevenue(startOfMonth: Long): Flow<Double?> = dao.getMonthlyRevenue(startOfMonth)
    fun getAllExpenses(): Flow<List<Expense>> = dao.getAllExpenses()
    fun getInventoryMovements(productId: String): Flow<List<InventoryMovement>> = dao.getInventoryMovements(productId)

    suspend fun saveSale(sale: Sale, items: List<SaleItem>) {
        dao.insertSale(sale)
        dao.insertSaleItems(items)
        items.forEach { item ->
            dao.removeStock(item.productId, item.quantity)
        }
    }

    suspend fun addProduct(product: Product) = dao.insertProduct(product)

    suspend fun addStock(productId: String, quantity: Int) {
        dao.addStock(productId, quantity)
        dao.insertInventoryMovement(
            InventoryMovement(
                id = UUID.randomUUID().toString(),
                productId = productId,
                quantity = quantity,
                type = MovementType.INCOMING
            )
        )
    }

    suspend fun insertSale(sale: Sale) = dao.insertSale(sale)

    suspend fun insertSaleItems(items: List<SaleItem>) = dao.insertSaleItems(items)

    suspend fun insertCategory(category: Category) = dao.insertCategory(category)

    suspend fun deleteCategory(category: Category) = dao.deleteCategory(category)

    suspend fun insertExpense(expense: Expense) = dao.insertExpense(expense)

    // Shopping list via Firebase
    fun observeShoppingList() = firebase.observeShoppingList()

    suspend fun addShoppingItem(item: ShoppingItem) = firebase.addShoppingItem(item)

    suspend fun markPurchased(itemId: String, purchasedBy: String) =
        firebase.markAsPurchased(itemId, purchasedBy)

    suspend fun removeShoppingItem(itemId: String) = firebase.removeShoppingItem(itemId)
}
