package com.surya.firebase.firestore

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.snapshots
import com.nutrisport.shared.domain.CartItem
import com.nutrisport.shared.domain.Customer
import com.surya.firebase.authentication.data.FirebaseUser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.tasks.await

private const val TAG = "AndroidCustomerFirestore"

class AndroidCustomerFirestore : CustomerFirestore {
    private val firestore = Firebase.firestore

    override suspend fun createCustomer(
        user: FirebaseUser?,
        onSuccess: (newCustomer: Customer?) -> Unit,
        onError: (message: String) -> Unit,
    ) {
        try {
            if (user == null) return onError("User is not available.")
            Log.d(TAG, "creating customer collection")
            val customerCollection = firestore.collection(customerCollectionPath)
            Log.d(TAG, "customer collection created")
            val newCustomer = user.toCustomer()

            if (!customerCollection.document(newCustomer.id).get().await().exists()) {
                Log.d(TAG, "creating new customer with id: ${newCustomer.id}")
                customerCollection.document(newCustomer.id).set(newCustomer)
                Log.d(TAG, "new customer created with id: ${newCustomer.id}")
                onSuccess(newCustomer)
            } else {
                Log.d(TAG, "customer already exists with id: ${newCustomer.id}")
                onSuccess(null)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error while creating a customer: ${e.message}")
            onError("Error while creating a customer: ${e.message}")
        }
    }

    override fun readCustomerFlow(
        customerId: String,
    ): Flow<Customer?> = channelFlow {
        firestore.collection(customerCollectionPath)
            .document(customerId)
            .snapshots()
            .collectLatest { document ->
                if (document.exists()) send(document.toObject(Customer::class.java))
                else send(null)
            }
    }

    override suspend fun updateCustomer(
        existCustomer: Customer,
        onSuccess: () -> Unit,
        onError: (message: String) -> Unit
    ) {
        try {
            Log.d(TAG, "updating customer with id: ${existCustomer.id}")
            val existCustomerDocumented = firestore.collection(customerCollectionPath)
                .document(existCustomer.id)
            if (existCustomerDocumented.get().await().exists()) existCustomerDocumented
                .update(
                    "firstName", existCustomer.firstName,
                    "lastName", existCustomer.lastName,
                    "city", existCustomer.city,
                    "postalCode", existCustomer.postalCode,
                    "address", existCustomer.address,
                    "phoneNumber", existCustomer.phoneNumber,
                )
                .await() else {
                Log.d(TAG, "customer does not exist with id: ${existCustomer.id}")
                onError("Customer does not exist.")
            }
            Log.d(TAG, "customer updated with id: ${existCustomer.id}")
            onSuccess()
        } catch (e: Exception) {
            Log.e(TAG, "Error while updating customer: ${e.message}")
            onError("Error while updating customer: ${e.message}")
        }
    }

    override suspend fun isAdmin(customerId: String): Boolean {
        val privateDataDoc = firestore.collection(customerCollectionPath)
            .document(customerId)
            .collection("privateData")

        return privateDataDoc.document("role")
            .get().await()
            .get("isAdmin", Boolean::class.java) ?: false
    }
}