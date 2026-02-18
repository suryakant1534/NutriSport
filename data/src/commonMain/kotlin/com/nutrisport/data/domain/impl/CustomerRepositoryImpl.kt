package com.nutrisport.data.domain.impl

import com.nutrisport.data.domain.CustomerRepository
import com.nutrisport.shared.domain.CartItem
import com.nutrisport.shared.domain.Customer
import com.nutrisport.shared.domain.Order
import com.nutrisport.shared.util.RequestState
import com.surya.firebase.authentication.FirebaseAuthentication
import com.surya.firebase.authentication.data.FirebaseUser
import com.surya.firebase.firestore.CartItemFirestore
import com.surya.firebase.firestore.CustomerFirestore
import com.surya.firebase.firestore.OrderFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest

class CustomerRepositoryImpl(
    private val firebaseAuthentication: FirebaseAuthentication,
    private val customerFirestore: CustomerFirestore,
    private val cartItemFirestore: CartItemFirestore,
    private val orderFirestore: OrderFirestore,
) : CustomerRepository {
    override suspend fun createCustomer(
        user: FirebaseUser?,
        onSuccess: (newCustomer: Customer?) -> Unit,
        onError: (message: String) -> Unit
    ) {
        return customerFirestore.createCustomer(
            user = user,
            onSuccess = onSuccess,
            onError = onError
        )
    }

    override fun getCurrentUserId(): String? = firebaseAuthentication.currentUser()?.uid

    override suspend fun isAdmin(): Boolean {
        val customerId = getCurrentUserId() ?: return false
        return customerFirestore.isAdmin(customerId)
    }

    override suspend fun signIn(
        onSuccess: ((FirebaseUser?) -> Unit)?,
        onFailure: ((Exception) -> Unit)?
    ) = firebaseAuthentication.signInWithGoogle(onSuccess, onFailure)

    override suspend fun signOut(): RequestState<Unit> {
        try {
            firebaseAuthentication.signOut()
            return RequestState.Success(Unit)
        } catch (e: Exception) {
            return RequestState.Error("Error while signing out: ${e.message}")
        }
    }

    override fun readCustomerFlow(): Flow<RequestState<Customer>> = channelFlow {
        try {
            getCurrentUserId()?.let { currentUserId ->
                customerFirestore.readCustomerFlow(currentUserId)
                    .collectLatest { customer ->
                        if (customer == null) send(
                            RequestState.Error(
                                "Queried customer document does not exist."
                            )
                        ) else send(RequestState.Success(customer))
                    }
            } ?: send(RequestState.Error("User is not available."))

        } catch (e: Exception) {
            send(RequestState.Error("Error while reading customer: ${e.message}"))
        }
    }

    override suspend fun updateCustomer(
        existCustomer: Customer,
        onSuccess: () -> Unit,
        onError: (message: String) -> Unit
    ) {
        if (getCurrentUserId() == null) return onError("User is not available.")
        customerFirestore.updateCustomer(existCustomer, onSuccess, onError)
    }

    override suspend fun addCartItem(
        cartItem: CartItem,
        onSuccess: (CartItem) -> Unit,
        onError: (message: String) -> Unit
    ) = cartItemFirestore.createCartItem(cartItem, onSuccess, onError)

    override suspend fun updateCartQuantity(
        cartId: String,
        quantity: Int,
    ) = cartItemFirestore.updateCartQuantityById(cartId, quantity)

    override suspend fun deleteCartItemById(cartId: String) {
        cartItemFirestore.deleteCartItemById(cartId)
    }

    override suspend fun createOrder(
        order: Order,
        onSuccess: () -> Unit,
        onError: (message: String) -> Unit
    ) = orderFirestore.createOrder(order, onSuccess, onError)

    override suspend fun deleteCartItemByIds(cartIds: List<String>) {
        cartItemFirestore.deleteCartItemsByIds(cartIds)
    }

    override suspend fun findCartItemByIds(ids: List<String>): List<CartItem> {
        return cartItemFirestore.findCartItemByIds(ids)
    }
}