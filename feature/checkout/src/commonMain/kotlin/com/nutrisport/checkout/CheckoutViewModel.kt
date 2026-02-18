package com.nutrisport.checkout

import MessageBarState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrisport.data.domain.CustomerRepository
import com.nutrisport.data.domain.ProductRepository
import com.nutrisport.paypal.PaypalOrderRepository
import com.nutrisport.shared.Constants
import com.nutrisport.shared.component.ProfileField
import com.nutrisport.shared.component.setText
import com.nutrisport.shared.domain.Address
import com.nutrisport.shared.domain.Amount
import com.nutrisport.shared.domain.AmountDetail
import com.nutrisport.shared.domain.Breakdown
import com.nutrisport.shared.domain.CartItem
import com.nutrisport.shared.domain.Country
import com.nutrisport.shared.domain.Customer
import com.nutrisport.shared.domain.Intent
import com.nutrisport.shared.domain.Item
import com.nutrisport.shared.domain.Name
import com.nutrisport.shared.domain.Order
import com.nutrisport.shared.domain.OrderRequest
import com.nutrisport.shared.domain.PhoneNumber
import com.nutrisport.shared.domain.PurchaseUnit
import com.nutrisport.shared.domain.Shipping
import com.nutrisport.shared.helper.CartItemWrapper
import com.nutrisport.shared.helper.combined
import com.nutrisport.shared.util.RequestState
import com.nutrisport.shared.util.onError
import com.nutrisport.shared.util.onSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class CheckoutViewModel(
    private val cartItemsIds: List<String>,
    private val customerRepository: CustomerRepository,
    private val productRepository: ProductRepository,
    private val paypalOrderRepository: PaypalOrderRepository,
) : ViewModel() {
    val messageBarState = MessageBarState()
    val firstNameField = ProfileField(
        validator = ::firstNameValidator,
    )
    val lastNameField = ProfileField(
        validator = ::lastNameValidator,
    )
    val emailField = ProfileField(
        enabled = false,
    )
    val cityField = ProfileField(
        validator = ::cityValidator,
    )
    val postalCodeField = ProfileField(
        validator = ::postalCodeValidator,
        keyboardType = KeyboardType.Number,
    )
    val addressField = ProfileField(
        validator = ::addressValidator,
    )
    val phoneNumberField = ProfileField(
        validator = ::phoneNumberValidator,
        keyboardType = KeyboardType.Number,
        imeAction = ImeAction.Done,
    )
    var country: Country = Country.India
        private set

    private val updatedCustomer: Customer
        get() = currentCustomer.copy(
            firstName = firstNameField.text,
            lastName = lastNameField.text,
            city = cityField.text,
            postalCode = postalCodeField.text,
            address = addressField.text,
            phoneNumber = PhoneNumber(
                dialCode = country.dialCode,
                number = phoneNumberField.text,
            )
        )

    val isFormValid: Boolean by derivedStateOf {
        firstNameValidator(firstNameField.text) == null &&
                lastNameValidator(lastNameField.text) == null &&
                cityValidator(cityField.text) == null &&
                postalCodeValidator(postalCodeField.text) == null &&
                addressValidator(addressField.text) == null &&
                phoneNumberValidator(phoneNumberField.text) == null
    }

    fun onCountrySelected(newCountry: Country) {
        if (newCountry == country) return
        country = newCountry
    }

    fun firstNameValidator(firstName: String): String? {
        if (firstName.isBlank()) return "First name is required."
        return null
    }

    fun lastNameValidator(lastName: String): String? {
        if (lastName.isBlank()) return "Last name is required."
        return null
    }

    fun cityValidator(city: String): String? {
        if (city.isBlank()) return "City is required."
        return null
    }

    fun postalCodeValidator(postalCode: String): String? {
        if (postalCode.isBlank()) return "Postal code is required."
        return null
    }

    fun addressValidator(address: String): String? {
        if (address.isBlank()) return "Address is required."
        return null
    }

    fun phoneNumberValidator(phoneNumber: String): String? {
        if (phoneNumber.isBlank()) return "Phone number is required."
        return null
    }

    private val _screenState = MutableStateFlow<RequestState<Unit>>(RequestState.Idle)

    val screenState: StateFlow<RequestState<Unit>> = _screenState.asStateFlow()

    var checkoutAmount = 0.0
        private set

    private lateinit var currentCustomer: Customer
    private lateinit var currentSelectedCartItems: List<CartItem>

    private val cartItemWrapper: MutableList<CartItemWrapper> = mutableListOf()

    init {
        _screenState.value = RequestState.Loading
        customerRepository.readCustomerFlow().onEach { state ->
            when (state) {
                is RequestState.Success -> updateCustomerInfo(state.data)
                is RequestState.Error -> _screenState.value = RequestState.Error(state.message)
                else -> _screenState.value = RequestState.Loading
            }

            if (state.isSuccess()) {
                val productsIds = currentSelectedCartItems.map { it.productId }.toSet()
                productRepository.productsFlowByIds(productsIds.toList()).collectLatest { state ->
                    when (state) {
                        is RequestState.Success -> state.data.let { products ->
                            cartItemWrapper.clear()

                            checkoutAmount = currentSelectedCartItems.sumOf { cartItem ->
                                val product = products.firstOrNull { it.id == cartItem.productId }
                                if (product != null) cartItemWrapper.add(cartItem combined product)
                                cartItem.quantity * (product?.price ?: 0.0)
                            }

                            _screenState.value = RequestState.Success(Unit)
                        }

                        is RequestState.Error -> _screenState.value =
                            RequestState.Error(state.message)

                        else -> _screenState.value = RequestState.Loading
                    }
                }
            }
        }.launchIn(viewModelScope)
    }

    private fun updateCustomerInfo(customer: Customer) {
        currentCustomer = customer
        firstNameField.setText(customer.firstName)
        lastNameField.setText(customer.lastName)
        emailField.setText(customer.email)
        cityField.setText(customer.city)
        postalCodeField.setText(customer.postalCode)
        addressField.setText(customer.address)
        phoneNumberField.setText(customer.phoneNumber?.number)
        country = customer.country ?: Country.India
        currentSelectedCartItems = customer.cart.filter { it.id in cartItemsIds }
    }

    private val order: Order
        get() = Order(
            customerId = currentCustomer.id,
            items = currentSelectedCartItems,
            amount = checkoutAmount,
        )

    var isWorking by mutableStateOf(false)
        private set

    fun onPayOnDeliveryClick(
        navigateToPaymentCompleted: (
            success: Boolean,
            message: String?,
        ) -> Unit,
    ) {
        viewModelScope.launch {
            isWorking = true
            updateCurrentCustomer()
            customerRepository.createOrder(
                order = order,
                onSuccess = {
                    viewModelScope.launch {
                        customerRepository.deleteCartItemByIds(currentSelectedCartItems.map { it.id })
                        isWorking = false
                        navigateToPaymentCompleted(true, null)
                    }
                },
                onError = {
                    isWorking = false
                    navigateToPaymentCompleted(false, it)
                },
            )
        }
    }

    fun onPaypalClick(
        navigateToMakePayment: (payerActionUrl: String) -> Unit,
    ) {
        viewModelScope.launch {
            isWorking = true
            updateCurrentCustomer()
            paypalOrderRepository.create(
                OrderRequest(
                    intent = Intent.CAPTURE,
                    purchaseUnits = listOf(
                        PurchaseUnit(
                            amount = AmountDetail(
                                currencyCode = "USD",
                                value = checkoutAmount.toString(),
                                breakdown = Breakdown(
                                    itemTotal = Amount(
                                        currencyCode = "USD",
                                        value = checkoutAmount.toString()
                                    )
                                )
                            ),
                            shipping = Shipping(
                                name = Name(
                                    fullName = "${currentCustomer.firstName} ${currentCustomer.lastName}"
                                ),
                                address = Address(
                                    addressLine1 = currentCustomer.address ?: "",
                                    city = currentCustomer.city ?: "",
                                    state = currentCustomer.country?.name ?: "",
                                    postalCode = currentCustomer.postalCode ?: "",
                                    countryCode = currentCustomer.country?.code ?: "IN",
                                )
                            ),
                            items = cartItemWrapper.map { wrapper ->
                                Item(
                                    name = wrapper.product.title,
                                    description = wrapper.product.description,
                                    unitAmount = Amount(
                                        currencyCode = "USD",
                                        value = wrapper.product.price.toString(),
                                    ),
                                    quantity = wrapper.quantity.toString(),
                                    sku = wrapper.id,
                                )
                            },
                        )
                    )
                )
            ).onSuccess { paymentResponse ->
                navigateToMakePayment(
                    paymentResponse.links.first {
                        it.rel == Constants.PAYER_ACTION_REL
                    }.href
                )
            }.onError {
                messageBarState.addError("Error: ${it.name}")
            }
            isWorking = false
        }
    }

    private suspend fun updateCurrentCustomer() {
        customerRepository.updateCustomer(
            updatedCustomer,
            onError = messageBarState::addError,
            onSuccess = {},
        )
    }
}