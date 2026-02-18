package com.nutrisport.shared.domain

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PaypalOrder(
    val id: String,
    val intent: Intent,
    val status: Status,
    @SerialName("purchase_units")
    val purchaseUnits: List<PurchaseUnit>,
    val links: List<Link>,
)
