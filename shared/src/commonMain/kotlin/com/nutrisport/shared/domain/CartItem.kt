package com.nutrisport.shared.domain

import kotlinx.serialization.Serializable
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@Serializable
@OptIn(ExperimentalUuidApi::class)
data class CartItem(
    val id: String = Uuid.random().toHexString(),
    val productId: String = "",
    val flavor: String? = null,
    var quantity: Int = 0,
) {
    companion object {
        fun fromJson(json: Any?): CartItem {
            if (json !is Map<*, *>) throw IllegalArgumentException("Invalid JSON format")
            return CartItem(
                id = json["id"] as String,
                productId = json["productId"] as String,
                flavor = json["flavor"] as String?,
                quantity = json["quantity"] as Int,
            )
        }
    }
}
