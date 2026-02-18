package com.nutrisport.product_details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrisport.data.domain.CustomerRepository
import com.nutrisport.data.domain.ProductRepository
import com.nutrisport.shared.domain.CartItem
import com.nutrisport.shared.domain.Customer
import com.nutrisport.shared.util.RequestState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.IO
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

@OptIn(FlowPreview::class)
class ProductDetailsViewModel(
    productId: String,
    productRepository: ProductRepository,
    private val customerRepository: CustomerRepository,
) : ViewModel() {
    val productFlow = productRepository.productFlowById(productId).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RequestState.Loading,
    )
    private var currentCustomer: Customer? = null
    private var currentSelectedCartItem: CartItem? = null

    private val _quantityFlow = MutableStateFlow(0)

    val quantityFlow = _quantityFlow.asStateFlow()

    private var flavor: String? = null

    private tailrec suspend fun getCurrentCustomer(): Customer {
        currentCustomer?.let { return it }
        delay(1.seconds)
        return getCurrentCustomer()
    }

    fun onFlavorChange(flavor: String?) {
        if (this.flavor == flavor) return
        this.flavor = flavor
        if (flavor == null) {
            currentSelectedCartItem = null
            _quantityFlow.value = 0
        } else {
            val cartItem = currentCustomer?.cart?.firstOrNull { cartItem ->
                cartItem.flavor == flavor && cartItem.productId == productFlow.value.getSuccessData().id
            }

            if (cartItem == null) {
                currentSelectedCartItem = null
                _quantityFlow.value = 0
            } else {
                currentSelectedCartItem = cartItem
                _quantityFlow.value = cartItem.quantity
            }
        }
    }

    fun onQuantityChange(quantity: Int) {
        if (quantityFlow.value == quantity) return
        _quantityFlow.value = quantity
        currentSelectedCartItem?.let { cartItem ->
            cartItem.quantity = quantity
        }
    }

    fun addToCart(
        onSuccess: (message: String) -> Unit,
        onError: (message: String) -> Unit,
    ) {
        viewModelScope.launch {
            val cartItem = CartItem(
                flavor = flavor,
                quantity = 1,
                productId = productFlow.value.getSuccessData().id,
            )

            _quantityFlow.value = 1

            val currentCustomer = getCurrentCustomer()
            currentCustomer.cart.add(cartItem)

            val cartItemIndex = currentCustomer.cart.indexOfFirst {
                it.productId == cartItem.productId
            }

            currentSelectedCartItem = currentCustomer.cart[cartItemIndex]

            customerRepository.addCartItem(
                cartItem = cartItem,
                onError = {
                    _quantityFlow.value = 0
                    currentSelectedCartItem = null
                    currentCustomer.cart.remove(cartItem)
                    onError(it)
                },
                onSuccess = {
                    onSuccess("Cart added successfully!")
                    if (cartItem.id != it.id) currentCustomer.cart[cartItemIndex] = it
                    currentSelectedCartItem = it
                },
            )
        }
    }

    fun onDeleteCart() {
        _quantityFlow.value = 0
        val cartId = currentSelectedCartItem?.id
        currentSelectedCartItem = null
        if (cartId != null) {
            currentCustomer?.let { customer ->
                customer.cart.remove(customer.cart.find { it.id == cartId })
            }
            viewModelScope.launch(Dispatchers.IO) {
                customerRepository.deleteCartItemById(cartId)
            }
        }
    }

    init {
        customerRepository.readCustomerFlow().onEach { requestState ->
            if (requestState is RequestState.Success) currentCustomer = requestState.data
        }.launchIn(viewModelScope)

        quantityFlow.debounce(1.seconds).onEach { quantity ->
            if (quantity < 1) return@onEach
            currentSelectedCartItem?.id?.let { cartId ->
                customerRepository.updateCartQuantity(cartId, quantity)
            }
        }.launchIn(viewModelScope)
    }
}