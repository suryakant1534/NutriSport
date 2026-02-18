package com.nutrisport.data.domain.impl

import com.nutrisport.data.domain.AdminRepository
import com.nutrisport.data.domain.CustomerRepository
import com.nutrisport.shared.domain.Product
import com.nutrisport.shared.domain.ProductWrapper
import com.nutrisport.shared.util.RequestState
import com.surya.firebase.firestore.ProductFirestore
import com.surya.firebase.storage.ProductThumbnailStorage
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.catch

class AdminRepositoryImpl(
    private val customerRepository: CustomerRepository,
    private val productFirestore: ProductFirestore,
    private val productThumbnailStorage: ProductThumbnailStorage,
) : AdminRepository {
    override suspend fun createProduct(
        product: Product,
        onSuccess: (productId: String) -> Unit,
        onError: (errorMessage: String) -> Unit,
    ) = if (customerRepository.isAdmin()) productFirestore.createProduct(
        product = product,
        onSuccess = onSuccess,
        onError = onError,
    ) else onError("User is not an admin.")

    override suspend fun updateProduct(
        product: Product,
        onSuccess: () -> Unit,
        onError: (errorMessage: String) -> Unit
    ) = if (customerRepository.isAdmin()) productFirestore.updateProduct(
        product = product,
        onSuccess = onSuccess,
        onError = onError,
    ) else onError("User is not an admin.")

    override suspend fun uploadProductThumbnailImage(
        localFilePath: String,
        onSuccess: (thumbnailUrl: String, thumbnailPath: String) -> Unit,
        onError: (errorMessage: String) -> Unit
    ) = productThumbnailStorage.uploadImage(
        imagePath = localFilePath,
        onSuccess = onSuccess,
        onError = onError,
    )

    override suspend fun deleteUploadedFile(
        uploadedFilePath: String,
    ) = productThumbnailStorage.deleteImage(uploadedFilePath)

    override suspend fun readLatestProducts(
        count: Int,
        nextDocumentSnapshot: Any?,
    ): Result<ProductWrapper> = try {
        Result.success(readProducts(count, nextDocumentSnapshot))
    } catch (e: Exception) {
        Result.failure(e)
    }

    private suspend fun readProducts(
        count: Int,
        nextDocumentSnapshot: Any?,
    ): ProductWrapper {
        return nextDocumentSnapshot?.let {
            productFirestore.findLatestProducts(
                count = count,
                nextDocumentSnapshot = it,
            )
        } ?: productFirestore.findLatestProducts(
            count = count,
        )
    }

    override fun readLatestProductsFlow(count: Int) = productFirestore
        .findLatestProductsFlow(count).catch {
            currentCoroutineContext().ensureActive()
            emit(RequestState.Error("Firestore error: ${it.message}"))
        }

    override suspend fun deleteProductById(
        productId: String,
        onSuccess: () -> Unit,
        onError: (errorMessage: String) -> Unit
    ) = productFirestore.deleteProductById(
        productId = productId,
        onSuccess = onSuccess,
        onError = onError,
    )

    override suspend fun readProductById(productId: String) =
        productFirestore.readProductById(productId)

    override suspend fun searchProducts(query: String, count: Int) =
        productFirestore.searchProducts(query, count)
}