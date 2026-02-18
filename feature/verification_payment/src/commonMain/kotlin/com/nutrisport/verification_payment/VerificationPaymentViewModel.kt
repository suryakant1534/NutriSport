package com.nutrisport.verification_payment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrisport.data.domain.CustomerRepository
import com.nutrisport.paypal.PaypalOrderRepository
import com.nutrisport.shared.domain.Order
import com.nutrisport.shared.util.onError
import com.nutrisport.shared.util.onSuccess
import com.nutrisport.verification_payment.event.VerificationPaymentEvent
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class VerificationPaymentViewModel(
    private val success: Boolean,
    private val orderId: String,
    private val paypalOrderRepository: PaypalOrderRepository,
    private val customerRepository: CustomerRepository,
) : ViewModel() {
    private val eventChannel = Channel<VerificationPaymentEvent>()
    val events = eventChannel.receiveAsFlow()

    fun initialize() {
        viewModelScope.launch {
            if (!success) {
                eventChannel.send(
                    VerificationPaymentEvent.OnNavigateToPaymentCompletedEvent(
                        false, "Payment failed."
                    )
                )
                return@launch
            }
            val customerId = customerRepository.getCurrentUserId()
                ?: return@launch eventChannel.send(
                    VerificationPaymentEvent.OnNavigateToPaymentCompletedEvent(
                        false, "Customer not found."
                    )
                )

            paypalOrderRepository.getById(orderId).onSuccess { order ->
                val ids = order.purchaseUnits.flatMap { units -> units.items.mapNotNull { it.sku } }
                launch {
                    val cartItems = customerRepository.findCartItemByIds(ids)

                    launch {
                        customerRepository.createOrder(
                            order = Order(
                                id = Uuid.random().toHexString(),
                                customerId = customerId,
                                items = cartItems,
                                amount = order.purchaseUnits.sumOf { it.amount.value.toDouble() },
                                transactionToken = order.id,
                            ),
                            onSuccess = {},
                            onError = {},
                        )
                    }
                    launch {
                        customerRepository.deleteCartItemByIds(ids)
                    }
                }.join()
                eventChannel.send(
                    VerificationPaymentEvent.OnNavigateToPaymentCompletedEvent(
                        success = true,
                        message = null,
                    )
                )
            }.onError {
                eventChannel.send(
                    VerificationPaymentEvent.OnNavigateToPaymentCompletedEvent(
                        success = false,
                        message = "Failed to load order details: ${it.name}",
                    )
                )
            }
        }
    }
}