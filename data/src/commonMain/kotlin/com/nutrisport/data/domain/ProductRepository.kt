package com.nutrisport.data.domain

import com.nutrisport.shared.domain.Product
import com.nutrisport.shared.domain.ProductCategory
import com.nutrisport.shared.util.RequestState
import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    fun readNewOrDiscountedProductsFlow(): Flow<RequestState<List<Product>>>

    fun productFlowById(productId: String): Flow<RequestState<Product>>

    fun productsFlowByIds(ids: List<String>): Flow<RequestState<List<Product>>>

    fun productsFlowByCategory(category: ProductCategory): Flow<RequestState<List<Product>>>

    fun productsFlowByCategoryAndQuery(
        category: ProductCategory,
        query: String,
    ): Flow<RequestState<List<Product>>>
}