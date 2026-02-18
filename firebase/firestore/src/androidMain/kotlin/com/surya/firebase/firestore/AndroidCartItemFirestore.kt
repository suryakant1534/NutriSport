package com.surya.firebase.firestore

import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.firestore
import com.nutrisport.shared.domain.CartItem
import com.nutrisport.shared.domain.Customer
import com.surya.firebase.authentication.data.FirebaseUser
import kotlinx.coroutines.tasks.await

class AndroidCartItemFirestore(
    private val currentUserProvider: () -> FirebaseUser?
) : CartItemFirestore {
    private val currentUserId: String
        get() = currentUserProvider()?.uid ?: throw IllegalStateException("User not authenticated")
    private val customerDocumentRef: DocumentReference
        get() = Firebase.firestore.document(customerDocumentPath(currentUserId))

    override suspend fun createCartItem(
        cartItem: CartItem,
        onSuccess: (CartItem) -> Unit,
        onError: (message: String) -> Unit,
    ) {
        try {
            val customerDocRef = customerDocumentRef
            val customerDoc = customerDocRef.get().await()
            if (!customerDoc.exists()) return onError("Customer not found.")

            val cartItems = customerDoc.toObject(Customer::class.java)
                ?.cart ?: mutableListOf()

            val existingCartItem = cartItems.firstOrNull {
                it.productId == cartItem.productId && it.flavor == cartItem.flavor
            }
            if (existingCartItem != null) updateCartQuantityById(
                cartItemId = existingCartItem.productId,
                quantity = cartItem.quantity,
            ) else customerDocRef.update(
                "cart",
                FieldValue.arrayUnion(cartItem),
            ).await()

            onSuccess(existingCartItem ?: cartItem)
        } catch (e: Exception) {
            onError("Error creating cart item: ${e.message}")
        }
    }

    override suspend fun updateCartQuantityById(cartItemId: String, quantity: Int) {
        if (quantity <= 0) return deleteCartItemById(cartItemId)

        val customerDocRef = customerDocumentRef

        Firebase.firestore.runTransaction { transaction ->
            val customerDoc = transaction.get(customerDocRef)

            if (!customerDoc.exists()) throw IllegalStateException("Customer not found.")

            val cartItems = customerDoc.toObject(Customer::class.java)
                ?.cart ?: mutableListOf()

            val cartItemIndex = cartItems.indexOfFirst { it.id == cartItemId }

            if (cartItemIndex == -1) throw IllegalStateException("Cart item not found.")

            cartItems[cartItemIndex] = cartItems[cartItemIndex].copy(
                quantity = quantity,
            )

            transaction.update(customerDocRef, "cart", cartItems)
        }.await()
    }

    override suspend fun deleteCartItemById(cartItemId: String) {
        val customerDocRef = customerDocumentRef

        Firebase.firestore.runTransaction { transaction ->
            val customerDoc = transaction.get(customerDocRef)
            if (!customerDoc.exists()) throw IllegalStateException("Customer not found")
            val cartItems = customerDoc.toObject(Customer::class.java)
                ?.cart ?: mutableListOf()
            val cartItemIndex = cartItems.indexOfFirst { it.id == cartItemId }
            if (cartItemIndex == -1) return@runTransaction
            cartItems.removeAt(cartItemIndex)
            transaction.update(customerDocRef, "cart", cartItems)
        }.await()
    }

    override suspend fun deleteCartItemsByIds(cartIds: List<String>) {
        val customerDocRef = customerDocumentRef
        Firebase.firestore.runTransaction { transaction ->
            val customerDoc = transaction.get(customerDocRef)
            if (!customerDoc.exists()) throw IllegalStateException("Customer not found")
            val cartItems = customerDoc.toObject(Customer::class.java)
                ?.cart ?: mutableListOf()
            cartItems.removeAll { it.id in cartIds }
            transaction.update(customerDocRef, "cart", cartItems)
        }.await()
    }

    override suspend fun findCartItemByIds(ids: List<String>): List<CartItem> {
        return customerDocumentRef.get().await()
            .toObject(Customer::class.java)?.cart?.let { cart ->
                cart.filter { it.id in ids }
            } ?: listOf()
    }
}