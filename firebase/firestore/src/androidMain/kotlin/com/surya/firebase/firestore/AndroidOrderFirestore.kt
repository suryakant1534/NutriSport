package com.surya.firebase.firestore

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.nutrisport.shared.domain.Order
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.tasks.await

private const val TAG = "AndroidOrderFirestore"

class AndroidOrderFirestore : OrderFirestore {
    private val firestore = Firebase.firestore
    private val orderCollection = firestore.collection(orderCollectionPath)

    override suspend fun createOrder(
        order: Order,
        onSuccess: () -> Unit,
        onError: (message: String) -> Unit
    ) {
        try {
            Log.d(TAG, "Creating a order")
            if (!orderCollection.document(order.id).get().await().exists()) {
                Log.d(TAG, "creating a new order with id: ${order.id}")
                orderCollection.document(order.id).set(order).await()
                Log.d(TAG, "new order created with id: ${order.id}")
                onSuccess()
            } else {
                Log.d(TAG, "creating a new order with id: ${order.id}")
                onError("Order already exists.")
            }
        } catch (e: Exception) {
            currentCoroutineContext().ensureActive()
            Log.e(TAG, "Error creating order: " + (e.message ?: "Unknown error"))
            onError("Error creating order: " + (e.message ?: "Unknown error"))
        }
    }
}