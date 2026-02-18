package com.surya.firebase.firestore

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.Filter
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.snapshots
import com.google.firebase.firestore.toObject
import com.nutrisport.shared.domain.Product
import com.nutrisport.shared.domain.ProductCategory
import com.nutrisport.shared.domain.ProductWrapper
import com.nutrisport.shared.util.RequestState
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.tasks.await

private const val TAG = "AndroidProductFirestore"

class AndroidProductFirestore : ProductFirestore {
    private val firestore = Firebase.firestore
    private val productCollection = firestore.collection(productCollectionPath)

    override suspend fun createProduct(
        product: Product,
        onSuccess: (productId: String) -> Unit,
        onError: (message: String) -> Unit,
    ) = try {
        Log.d(TAG, "Creating a product.")
        if (!productCollection.document(product.id).get().await().exists()) {
            Log.d(TAG, "creating a new product with id: ${product.id}")
            productCollection.document(product.id).set(product).await()
            Log.d(TAG, "new product created with id: ${product.id}")
            onSuccess(product.id)
        } else {
            Log.e(TAG, "Product already exists.")
            onError("Product already exists.")
        }
    } catch (e: Exception) {
        currentCoroutineContext().ensureActive()
        Log.e(TAG, "Error creating product: " + (e.message ?: "Unknown error"))
        onError("Error creating product: " + (e.message ?: "Unknown error"))
    }


    override suspend fun updateProduct(
        product: Product,
        onSuccess: () -> Unit,
        onError: (message: String) -> Unit
    ) = try {
        Log.d(TAG, "Updating a product.")
        if (productCollection.document(product.id).get().await().exists()) {
            Log.d(TAG, "updating product with id: ${product.id}")
            productCollection.document(product.id).set(product).await()
            Log.d(TAG, "product updated with id: ${product.id}")
            onSuccess()
        } else {
            Log.e(TAG, "Product does not exist with id: ${product.id}")
            onError("Product does not exist.")
        }
    } catch (e: Exception) {
        currentCoroutineContext().ensureActive()
        Log.e(TAG, "Error updating product: " + (e.message ?: "Unknown error"))
        onError("Error updating product: " + (e.message ?: "Unknown error"))
    }

    override suspend fun findLatestProducts(
        count: Int,
    ) = latestProduct(count, null)

    override suspend fun findLatestProducts(
        count: Int,
        nextDocumentSnapshot: Any,
    ): ProductWrapper {
        if (nextDocumentSnapshot !is DocumentSnapshot) throw IllegalArgumentException(
            "nextDocumentSnapshot must be a DocumentSnapshot"
        )
        return latestProduct(count, nextDocumentSnapshot)
    }

    private suspend fun latestProduct(
        count: Int,
        nextDocumentSnapshot: DocumentSnapshot? = null,
    ): ProductWrapper {
        Log.d(TAG, "Finding latest products.")
        val products = mutableListOf<Product>()
        var query = productCollection.orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(count.toLong())
        if (nextDocumentSnapshot != null) query = query.startAfter(nextDocumentSnapshot)

        var lastDocumentSnapshot: DocumentSnapshot? = null

        val snapshots = query.get().await()
        Log.d(TAG, "total documents found: ${snapshots.size()}")

        if (snapshots.isEmpty.not()) {
            lastDocumentSnapshot = if (snapshots.size() < count) null else snapshots.last()
            for (snapshot in snapshots) if (snapshot.exists()) products.add(
                snapshot.toObject<Product>()
            )
        }

        Log.d(TAG, "Latest products(${products.size}) found successfully.")

        return ProductWrapper(
            products = products,
            lastDocumentSnapshot = lastDocumentSnapshot,
        )
    }

    override fun findLatestProductsFlow(count: Int) = productCollection
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .limit(count.toLong())
        .snapshots()
        .map { it.toObjects(Product::class.java) }
        .map<List<Product>, RequestState<List<Product>>> { RequestState.Success(it) }

    override suspend fun readProductById(productId: String): Product? {
        Log.d(TAG, "Reading product by id: $productId")
        return productCollection.document(productId).get().await().let {
            if (it.exists()) it.toObject<Product>() else null
        }
    }

    override suspend fun deleteProductById(
        productId: String,
        onSuccess: () -> Unit,
        onError: (errorMessage: String) -> Unit
    ) {
        Log.d(TAG, "Deleting product by id: $productId")
        if (productCollection.document(productId).get().await().exists()) {
            productCollection.document(productId).delete().await()
            onSuccess()
        } else {
            Log.e(TAG, "Product does not exist with id: $productId")
            onError("Product does not exist.")
        }
    }

    override suspend fun searchProducts(query: String, count: Int) = productCollection
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .snapshots()
        .map { snapshots ->
            snapshots.map { it.toObject(Product::class.java) }
                .filter { filterProduct(it, query) }
        }.take(count)
        .map { RequestState.Success(it) }

    private fun filterProduct(product: Product, query: String): Boolean {
        if (product.title.contains(query, ignoreCase = true)) return true
        if (product.description.contains(query, ignoreCase = true)) return true

        return false
    }

    override fun newOrDiscountedProduct() = productCollection
        .where(
            Filter.or(
                Filter.equalTo("new", true),
                Filter.equalTo("discounted", true),
            )
        )
        .snapshots()
        .map { it.toObjects(Product::class.java) }
        .map { RequestState.Success(it) }

    override fun productFlowByProductId(productId: String): Flow<RequestState<Product>> =
        productCollection.document(productId)
            .snapshots()
            .map { it.toObject(Product::class.java) }
            .map { product ->
                if (product == null) RequestState.Error(
                    "Product does not exist."
                ) else RequestState.Success(product)
            }

    override fun readProductsFlowByIds(ids: List<String>): Flow<RequestState<List<Product>>> =
        productCollection.whereIn("id", ids)
            .snapshots()
            .map { it.toObjects(Product::class.java) }
            .map { RequestState.Success(it) }

    override fun readProductsFlowByCategory(category: ProductCategory) = productCollection
        .whereEqualTo("category", category.name)
        .snapshots()
        .map { it.toObjects(Product::class.java) }
        .map { if (it.isEmpty()) RequestState.Idle else RequestState.Success(it) }

    override fun readProductsFlowByCategoryAndQuery(
        category: ProductCategory,
        query: String
    ) = productCollection.whereEqualTo("category", category.name)
        .snapshots()
        .map { snapshots ->
            snapshots.toObjects(Product::class.java)
                .filter { filterProduct(it, query) }
        }.map { if (it.isEmpty()) RequestState.Idle else RequestState.Success(it) }
}