package com.nutrisport.verification_payment.event

sealed interface VerificationPaymentEvent {
    data class OnNavigateToPaymentCompletedEvent(
        val success: Boolean,
        val message: String?,
    ) : VerificationPaymentEvent
}