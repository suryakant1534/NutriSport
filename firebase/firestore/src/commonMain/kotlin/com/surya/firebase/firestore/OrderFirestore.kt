package com.surya.firebase.firestore

import com.nutrisport.shared.domain.Order

interface OrderFirestore {
    val orderCollectionPath get() = ORDER_COLLECTION_PATH
    suspend fun createOrder(
        order: Order,
        onSuccess: () -> Unit,
        onError: (message: String) -> Unit,
    )

    companion object {
        const val ORDER_COLLECTION_PATH = "orders"
    }
}