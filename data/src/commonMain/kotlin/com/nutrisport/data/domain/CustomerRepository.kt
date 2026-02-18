package com.nutrisport.data.domain

import com.nutrisport.shared.domain.CartItem
import com.nutrisport.shared.domain.Customer
import com.nutrisport.shared.domain.Order
import com.nutrisport.shared.util.RequestState
import com.surya.firebase.authentication.data.FirebaseUser
import kotlinx.coroutines.flow.Flow

interface CustomerRepository {
    suspend fun createCustomer(
        user: FirebaseUser?,
        onSuccess: (newCustomer: Customer?) -> Unit,
        onError: (message: String) -> Unit,
    )

    fun getCurrentUserId(): String?

    suspend fun isAdmin(): Boolean

    suspend fun signIn(
        onSuccess: ((FirebaseUser?) -> Unit)? = null,
        onFailure: ((Exception) -> Unit)? = null,
    )

    suspend fun signOut(): RequestState<Unit>

    fun readCustomerFlow(): Flow<RequestState<Customer>>

    suspend fun updateCustomer(
        existCustomer: Customer,
        onSuccess: () -> Unit,
        onError: (message: String) -> Unit,
    )

    suspend fun addCartItem(
        cartItem: CartItem,
        onSuccess: (CartItem) -> Unit,
        onError: (message: String) -> Unit,
    )

    suspend fun updateCartQuantity(
        cartId: String,
        quantity: Int,
    )

    suspend fun deleteCartItemById(cartId: String)

    suspend fun deleteCartItemByIds(cartIds: List<String>)

    suspend fun createOrder(
        order: Order,
        onSuccess: () -> Unit,
        onError: (message: String) -> Unit,
    )

    suspend fun findCartItemByIds(ids: List<String>): List<CartItem>
}