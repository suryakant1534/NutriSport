package com.surya.firebase.firestore

import com.nutrisport.shared.domain.Product
import com.nutrisport.shared.domain.ProductCategory
import com.nutrisport.shared.domain.ProductWrapper
import com.nutrisport.shared.util.RequestState
import kotlinx.coroutines.flow.Flow

class IosProductCustomerFirestore: ProductFirestore {
    override suspend fun createProduct(
        product: Product,
        onSuccess: (productId: String) -> Unit,
        onError: (message: String) -> Unit
    ) {
        TODO("Not yet implemented")
    }

    override suspend fun updateProduct(
        product: Product,
        onSuccess: () -> Unit,
        onError: (message: String) -> Unit
    ) {
        TODO("Not yet implemented")
    }

    override suspend fun findLatestProducts(
        count: Int
    ): ProductWrapper {
        TODO("Not yet implemented")
    }

    override suspend fun findLatestProducts(
        count: Int,
        nextDocumentSnapshot: Any
    ): ProductWrapper {
        TODO("Not yet implemented")
    }

    override fun findLatestProductsFlow(count: Int): Flow<RequestState<List<Product>>> {
        TODO("Not yet implemented")
    }

    override suspend fun readProductById(productId: String): Product? {
        TODO("Not yet implemented")
    }

    override suspend fun deleteProductById(
        productId: String,
        onSuccess: () -> Unit,
        onError: (errorMessage: String) -> Unit
    ) {
        TODO("Not yet implemented")
    }

    override suspend fun searchProducts(query: String, count: Int): Flow<RequestState<List<Product>>> {
        TODO("Not yet implemented")
    }

    override fun newOrDiscountedProduct(): Flow<RequestState<List<Product>>> {
        TODO("Not yet implemented")
    }

    override fun productFlowByProductId(productId: String): Flow<RequestState<Product>> {
        TODO("Not yet implemented")
    }

    override fun readProductsFlowByIds(ids: List<String>): Flow<RequestState<List<Product>>> {
        TODO("Not yet implemented")
    }

    override fun readProductsFlowByCategory(category: ProductCategory): Flow<RequestState<List<Product>>> {
        TODO("Not yet implemented")
    }

    override fun readProductsFlowByCategoryAndQuery(
        category: ProductCategory,
        query: String
    ): Flow<RequestState<List<Product>>> {
        TODO("Not yet implemented")
    }
}