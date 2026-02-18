package com.surya.firebase.firestore

import com.nutrisport.shared.domain.CartItem

interface CartItemFirestore {
    fun customerDocumentPath(
        customerId: String,
    ): String {
        return "${CustomerFirestore.CUSTOMER_COLLECTION_PATH}/$customerId"
    }

    suspend fun createCartItem(
        cartItem: CartItem,
        onSuccess: (CartItem) -> Unit,
        onError: (message: String) -> Unit,
    )

    suspend fun updateCartQuantityById(
        cartItemId: String,
        quantity: Int,
    )

    suspend fun deleteCartItemById(
        cartItemId: String,
    )

    suspend fun deleteCartItemsByIds(
        cartIds: List<String>,
    )

    suspend fun findCartItemByIds(
        ids: List<String>,
    ): List<CartItem>
}