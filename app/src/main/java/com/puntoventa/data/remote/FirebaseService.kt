package com.puntoventa.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.puntoventa.data.model.ShoppingItem
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseService {
    private val db = FirebaseFirestore.getInstance()
    private val shoppingListRef = db.collection("shopping_list")
    private val salesRef = db.collection("sales")

    fun observeShoppingList(): Flow<List<ShoppingItem>> = callbackFlow {
        val registration: ListenerRegistration = shoppingListRef
            .orderBy("lastUpdated", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(ShoppingItem::class.java)
                } ?: emptyList()
                trySend(items)
            }
        awaitClose { registration.remove() }
    }

    suspend fun addShoppingItem(item: ShoppingItem) {
        shoppingListRef.document(item.id).set(item).await()
    }

    suspend fun markAsPurchased(itemId: String, purchasedBy: String) {
        shoppingListRef.document(itemId).update(
            mapOf(
                "isPurchased" to true,
                "purchasedBy" to purchasedBy,
                "purchasedAt" to System.currentTimeMillis(),
                "lastUpdated" to System.currentTimeMillis()
            )
        ).await()
    }

    suspend fun removeShoppingItem(itemId: String) {
        shoppingListRef.document(itemId).delete().await()
    }
}
