package com.surya.firebase.firestore

import com.nutrisport.shared.domain.CartItem
import com.nutrisport.shared.domain.Customer
import com.surya.firebase.authentication.data.FirebaseUser
import kotlinx.coroutines.flow.Flow

class IosCustomerFirestore : CustomerFirestore {
    override suspend fun createCustomer(
        user: FirebaseUser?,
        onSuccess: (newCustomer: Customer?) -> Unit,
        onError: (message: String) -> Unit
    ) {
        TODO("Not yet implemented")
    }

    override fun readCustomerFlow(customerId: String): Flow<Customer?> {
        TODO("Not yet implemented")
    }

    override suspend fun updateCustomer(
        existCustomer: Customer,
        onSuccess: () -> Unit,
        onError: (message: String) -> Unit
    ) {
        TODO("Not yet implemented")
    }

    override suspend fun isAdmin(customerId: String): Boolean {
        TODO("Not yet implemented")
    }
}