package com.surya.firebase.firestore

import com.nutrisport.shared.domain.Product
import com.nutrisport.shared.domain.ProductCategory
import com.nutrisport.shared.domain.ProductWrapper
import com.nutrisport.shared.util.RequestState
import kotlinx.coroutines.flow.Flow

interface ProductFirestore {
    val productCollectionPath get() = PRODUCT_COLLECTION_PATH

    suspend fun createProduct(
        product: Product,
        onSuccess: (productId: String) -> Unit,
        onError: (message: String) -> Unit,
    )

    suspend fun updateProduct(
        product: Product,
        onSuccess: () -> Unit,
        onError: (message: String) -> Unit,
    )

    suspend fun findLatestProducts(
        count: Int,
    ): ProductWrapper

    suspend fun findLatestProducts(
        count: Int,
        nextDocumentSnapshot: Any,
    ): ProductWrapper

    fun findLatestProductsFlow(
        count: Int,
    ): Flow<RequestState<List<Product>>>

    suspend fun readProductById(productId: String): Product?

    suspend fun deleteProductById(
        productId: String,
        onSuccess: () -> Unit,
        onError: (errorMessage: String) -> Unit,
    )

    suspend fun searchProducts(
        query: String,
        count: Int,
    ): Flow<RequestState<List<Product>>>

    fun newOrDiscountedProduct(): Flow<RequestState<List<Product>>>

    fun productFlowByProductId(productId: String): Flow<RequestState<Product>>

    fun readProductsFlowByIds(ids: List<String>): Flow<RequestState<List<Product>>>

    fun readProductsFlowByCategory(category: ProductCategory): Flow<RequestState<List<Product>>>

    fun readProductsFlowByCategoryAndQuery(
        category: ProductCategory,
        query: String,
    ): Flow<RequestState<List<Product>>>

    companion object {
        const val PRODUCT_COLLECTION_PATH = "products"
    }
}