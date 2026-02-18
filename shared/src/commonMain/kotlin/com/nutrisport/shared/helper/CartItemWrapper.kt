package com.nutrisport.shared.helper

import com.nutrisport.shared.domain.CartItem
import com.nutrisport.shared.domain.Product

data class CartItemWrapper(
    val id: String,
    val product: Product,
    val flavor: String?,
    val quantity: Int,
)

infix fun CartItem.combined(product: Product) = CartItemWrapper(
    id = id,
    product = product,
    flavor = flavor,
    quantity = quantity,
)
