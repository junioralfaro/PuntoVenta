package com.puntoventa.shopping.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.puntoventa.shopping.data.model.ShoppingItem
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ShoppingFirebaseService {
    private val db = FirebaseFirestore.getInstance()

    fun observeShoppingList(): Flow<List<ShoppingItem>> = callbackFlow {
        val registration: ListenerRegistration = db.collection("shopping_list")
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

    suspend fun markAsPurchased(itemId: String, purchasedBy: String) {
        db.collection("shopping_list").document(itemId).update(
            mapOf(
                "isPurchased" to true,
                "purchasedBy" to purchasedBy,
                "purchasedAt" to System.currentTimeMillis(),
                "lastUpdated" to System.currentTimeMillis()
            )
        ).await()
    }

    suspend fun unmarkAsPurchased(itemId: String) {
        db.collection("shopping_list").document(itemId).update(
            mapOf(
                "isPurchased" to false,
                "purchasedBy" to "",
                "purchasedAt" to 0L,
                "lastUpdated" to System.currentTimeMillis()
            )
        ).await()
    }

    suspend fun addItem(item: ShoppingItem) {
        db.collection("shopping_list").document(item.id).set(item).await()
    }

    suspend fun deleteItem(itemId: String) {
        db.collection("shopping_list").document(itemId).delete().await()
    }
}
