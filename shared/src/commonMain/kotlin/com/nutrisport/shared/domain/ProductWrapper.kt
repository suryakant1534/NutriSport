package com.nutrisport.shared.domain

data class ProductWrapper(
    val products: List<Product> = emptyList(),
    val lastDocumentSnapshot: Any? = null,
)
