package com.nutrisport.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrisport.data.domain.CustomerRepository
import com.nutrisport.data.domain.ProductRepository
import com.nutrisport.shared.VoidCallback
import com.nutrisport.shared.helper.combined
import com.nutrisport.shared.util.RequestState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CartViewModel(
    private val customerRepository: CustomerRepository,
    private val productRepository: ProductRepository,
) : ViewModel() {
    private val customerStateFlow = customerRepository.readCustomerFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val cartItemWrapperFlow = customerStateFlow.flatMapLatest { state ->
        if (state is RequestState.Success) {
            val cartItems = state.data.cart
            if (cartItems.isEmpty()) return@flatMapLatest flowOf(RequestState.Idle)
            val productIds = cartItems.map { it.productId }.toSet()

            val productsFlow = productRepository.productsFlowByIds(productIds.toList())

            productsFlow.flatMapLatest { productsFlowState ->
                if (productsFlowState is RequestState.Success) {
                    val products = productsFlowState.data

                    val cartItemWrappers = cartItems.map { cartItem ->
                        val product = products.firstOrNull { it.id == cartItem.productId }
                            ?: return@flatMapLatest flowOf(RequestState.Error("Product not found, id: ${cartItem.productId}"))
                        cartItem combined product
                    }

                    flowOf(RequestState.Success(cartItemWrappers))
                } else flowOf(
                    if (productsFlowState is RequestState.Error) RequestState.Error(
                        productsFlowState.message
                    )
                    else RequestState.Loading
                )
            }
        } else flowOf(
            if (state is RequestState.Error) RequestState.Error(state.message)
            else RequestState.Loading
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RequestState.Loading,
    )

    fun onCartItemQuantityChange(
        cartId: String,
        quantity: Int,
        onSuccess: VoidCallback? = null,
        onError: (message: String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                customerRepository.updateCartQuantity(cartId, quantity)
                onSuccess?.invoke()
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                onError("Error updating cart item quantity: ${e.message}")
            }
        }
    }

    fun onCartItemDelete(
        cartId: String,
        onSuccess: VoidCallback? = null,
        onError: (message: String) -> Unit,
    ) {
        viewModelScope.launch {
            try {
                customerRepository.deleteCartItemById(cartId)
                onSuccess?.invoke()
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                onError("Error deleting cart item: ${e.message}")
            }
        }
    }

}