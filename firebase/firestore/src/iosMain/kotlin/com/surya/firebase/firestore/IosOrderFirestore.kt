package com.surya.firebase.firestore

import com.nutrisport.shared.domain.Order

class IosOrderFirestore: OrderFirestore {
    override suspend fun createOrder(
        order: Order,
        onSuccess: () -> Unit,
        onError: (message: String) -> Unit
    ) {
        TODO("Not yet implemented")
    }
}