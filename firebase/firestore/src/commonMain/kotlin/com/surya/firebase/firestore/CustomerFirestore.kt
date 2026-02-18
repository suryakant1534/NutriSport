package com.surya.firebase.firestore

import com.nutrisport.shared.domain.Customer
import com.surya.firebase.authentication.data.FirebaseUser
import kotlinx.coroutines.flow.Flow

fun FirebaseUser.toCustomer() = Customer(
    id = uid,
    firstName = displayName?.split(" ")?.first() ?: "Unknown",
    lastName = displayName?.split(" ")?.last() ?: "Unknown",
    email = email ?: "Unknown",
)

interface CustomerFirestore {
    val customerCollectionPath get() = CUSTOMER_COLLECTION_PATH

    suspend fun createCustomer(
        user: FirebaseUser?,
        onSuccess: (newCustomer: Customer?) -> Unit,
        onError: (message: String) -> Unit,
    )

    fun readCustomerFlow(
        customerId: String,
    ): Flow<Customer?>

    suspend fun updateCustomer(
        existCustomer: Customer,
        onSuccess: () -> Unit,
        onError: (message: String) -> Unit,
    )

    suspend fun isAdmin(
        customerId: String,
    ): Boolean

    companion object {
        const val CUSTOMER_COLLECTION_PATH = "customers"
    }
}