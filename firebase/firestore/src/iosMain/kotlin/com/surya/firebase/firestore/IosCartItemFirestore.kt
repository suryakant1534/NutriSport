package com.surya.firebase.firestore

import com.nutrisport.shared.domain.CartItem

class IosCartItemFirestore: CartItemFirestore {
    override suspend fun createCartItem(
        cartItem: CartItem,
        onSuccess: (CartItem) -> Unit,
        onError: (message: String) -> Unit
    ) {
        TODO("Not yet implemented")
    }

    override suspend fun updateCartQuantityById(cartItemId: String, quantity: Int) {
        TODO("Not yet implemented")
    }

    override suspend fun deleteCartItemById(cartItemId: String) {
        TODO("Not yet implemented")
    }

    override suspend fun deleteCartItemsByIds(cartIds: List<String>) {
        TODO("Not yet implemented")
    }

    override suspend fun findCartItemByIds(ids: List<String>): List<CartItem> {
        TODO("Not yet implemented")
    }
}