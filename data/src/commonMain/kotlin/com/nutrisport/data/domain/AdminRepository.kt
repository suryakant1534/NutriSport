package com.nutrisport.data.domain

import com.nutrisport.shared.domain.Product
import com.nutrisport.shared.domain.ProductWrapper
import com.nutrisport.shared.util.RequestState
import kotlinx.coroutines.flow.Flow

interface AdminRepository {
    suspend fun createProduct(
        product: Product,
        onSuccess: (productId: String) -> Unit,
        onError: (errorMessage: String) -> Unit,
    )

    suspend fun updateProduct(
        product: Product,
        onSuccess: () -> Unit,
        onError: (errorMessage: String) -> Unit,
    )

    suspend fun uploadProductThumbnailImage(
        localFilePath: String,
        onSuccess: (thumbnailUrl: String, thumbnailPath: String) -> Unit,
        onError: (errorMessage: String) -> Unit,
    )

    suspend fun deleteUploadedFile(uploadedFilePath: String)

    suspend fun readProductById(
        productId: String,
    ): Product?

    suspend fun readLatestProducts(
        count: Int = 10,
        nextDocumentSnapshot: Any? = null,
    ): Result<ProductWrapper>

    fun readLatestProductsFlow(
        count: Int = 10,
    ): Flow<RequestState<List<Product>>>

    suspend fun deleteProductById(
        productId: String,
        onSuccess: () -> Unit,
        onError: (errorMessage: String) -> Unit,
    )

    suspend fun searchProducts(
        query: String,
        count: Int,
    ): Flow<RequestState<List<Product>>>
}