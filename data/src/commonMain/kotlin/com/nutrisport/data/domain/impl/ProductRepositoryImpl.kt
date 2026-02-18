package com.nutrisport.data.domain.impl

import com.nutrisport.data.domain.ProductRepository
import com.nutrisport.shared.domain.Product
import com.nutrisport.shared.domain.ProductCategory
import com.nutrisport.shared.util.RequestState
import com.surya.firebase.firestore.ProductFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch

class ProductRepositoryImpl(
    private val productFirestore: ProductFirestore,
) : ProductRepository {
    override fun readNewOrDiscountedProductsFlow() = productFirestore
        .newOrDiscountedProduct()
        .catch { emit(RequestState.Error("Error during read products: ${it.message}")) }

    override fun productFlowById(productId: String): Flow<RequestState<Product>> = productFirestore
        .productFlowByProductId(productId)
        .catch { emit(RequestState.Error("Error during read product: ${it.message}")) }

    override fun productsFlowByIds(ids: List<String>) = productFirestore.readProductsFlowByIds(ids)
        .catch { emit(RequestState.Error(message = "Error during read products: ${it.message}")) }

    override fun productsFlowByCategory(category: ProductCategory) =
        productFirestore.readProductsFlowByCategory(category)
            .catch { emit(RequestState.Error("Error during read products: ${it.message}")) }

    override fun productsFlowByCategoryAndQuery(
        category: ProductCategory,
        query: String
    ) = productFirestore.readProductsFlowByCategoryAndQuery(
        category, query,
    ).catch { emit(RequestState.Error("Error during read products: ${it.message}")) }
}