package com.surya.manage_product

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrisport.data.domain.AdminRepository
import com.nutrisport.shared.domain.Product
import com.nutrisport.shared.domain.ProductCategory
import com.nutrisport.shared.extension.getString
import com.nutrisport.shared.extension.setText
import com.nutrisport.shared.util.RequestState
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

data class ManageProductState(
    val titleState: TextFieldState = TextFieldState(),
    val descriptionState: TextFieldState = TextFieldState(),
    val categoryState: TextFieldState = TextFieldState(),
    val flavorsState: TextFieldState = TextFieldState(),
    val weightState: TextFieldState = TextFieldState(),
    val priceState: TextFieldState = TextFieldState(),
    val isPopularState: BooleanState = BooleanState(),
    val isDiscountedState: BooleanState = BooleanState(),
    val isNewState: BooleanState = BooleanState(),
)

private fun stateFromProduct(product: Product) = ManageProductState(
    titleState = TextFieldState(product.title),
    descriptionState = TextFieldState(product.description),
    categoryState = TextFieldState(product.category),
    flavorsState = TextFieldState(product.flavors?.joinToString(",").orEmpty()),
    weightState = TextFieldState(product.weight?.toString().orEmpty()),
    priceState = TextFieldState(product.price.toString()),
    isPopularState = BooleanState(product.popular),
    isDiscountedState = BooleanState(product.discounted),
    isNewState = BooleanState(product.new),
)

@OptIn(ExperimentalUuidApi::class)
fun ManageProductState.toProduct(
    thumbnail: String,
    productId: String? = null,
    createdAt: Long? = null,
): Product {
    return Product(
        id = productId ?: Uuid.random().toHexString(),
        title = titleState.getString(),
        description = descriptionState.getString(),
        thumbnail = thumbnail,
        category = categoryState.getString(),
        flavors = if (categoryState.text == ProductCategory.Accessories.name) null
        else flavorsState.text.split(",")
            .filter(String::isNotBlank)
            .map(String::trim),
        weight = if (categoryState.text == ProductCategory.Accessories.name) null
        else weightState.getString().toFloatOrNull(),
        price = priceState.getString().toDouble(),
        popular = isPopularState.checked,
        discounted = isDiscountedState.checked,
        new = if (productId == null) true else isNewState.checked,
        createdAt = createdAt ?: Clock.System.now().toEpochMilliseconds(),
    )
}

class ManageProductViewModel(
    private var productId: String?,
    private val adminRepository: AdminRepository,
) : ViewModel() {
    var isNewProduct by mutableStateOf(productId == null)
        private set

    private val _screenState = MutableStateFlow(
        value = if (isNewProduct) RequestState.Success(ManageProductState())
        else RequestState.Idle,
    )

    val screenState = _screenState.asStateFlow()

    var thumbnailState: RequestState<String> by mutableStateOf(
        value = if (isNewProduct) RequestState.Idle else RequestState.Loading
    )
        private set
    private var tempThumbnailPath: String? = null

    var selectedCategory = ProductCategory.Protein
        private set

    val isFormValid by derivedStateOf {
        !isSaving && !isDeleting &&
                thumbnailState is RequestState.Success &&
                (screenState.value as? RequestState.Success
                    ?: return@derivedStateOf false).data.run {
                    titleState.getString().let(::titleValidator) == null &&
                            descriptionState.getString().let(::descriptionValidator) == null &&
                            categoryState.getString().let(::categoryValidator) == null &&
                            flavorsState.getString().let(::flavorsValidator) == null &&
                            weightState.getString().let(::weightValidator) == null &&
                            priceState.getString().let(::priceValidator) == null
                }
    }

    var isSaving by mutableStateOf(false)
        private set

    fun save(
        onSuccess: () -> Unit,
        onError: (errorMessage: String) -> Unit,
    ) {
        if (!isFormValid) return onError(
            "Form is not valid."
        )

        if (screenState.value.isSuccess().not()) return onError(
            "Screen state is not success, still: ${screenState.value::class.simpleName}"
        )

        if (thumbnailState.isSuccess().not()) return onError(
            "Thumbnail state is not success, still: ${thumbnailState::class.simpleName}"
        )

        val saveCallback = if (isNewProduct) ::createNewProduct else ::updateProduct
        viewModelScope.launch(Dispatchers.IO) {
            isSaving = true
            saveCallback(
                screenState.value.getSuccessData().toProduct(
                    thumbnail = thumbnailState.getSuccessData(),
                    productId = productId,
                ),
                {
                    onSuccess()
                    tempThumbnailPath = null
                },
                onError,
            )
            isSaving = false
        }
    }

    private var isDeleting by mutableStateOf(false)
    fun deleteProduct(
        onSuccess: () -> Unit,
        onError: (errorMessage: String) -> Unit,
    ) {
        viewModelScope.launch {
            isDeleting = true
            adminRepository.deleteProductById(
                productId = productId ?: return@launch onError(
                    "Product id is null."
                ).apply { isDeleting = false },
                onSuccess = onSuccess,
                onError = onError,
            )
            isDeleting = false
        }
    }

    private suspend fun createNewProduct(
        product: Product,
        onSuccess: () -> Unit,
        onError: (errorMessage: String) -> Unit,
    ) {
        adminRepository.createProduct(
            product = product,
            onSuccess = {
                onSuccess()
                productId = it
                isNewProduct = false
                screenState.value.getSuccessData().isNewState.enable()
            },
            onError = onError,
        )
    }

    private suspend fun updateProduct(
        product: Product,
        onSuccess: () -> Unit,
        onError: (errorMessage: String) -> Unit,
    ) {
        adminRepository.updateProduct(
            product = product,
            onSuccess = onSuccess,
            onError = onError,
        )
    }

    fun onPickImage(uri: String?) {
        uri?.let { uri ->
            viewModelScope.launch {
                thumbnailState = RequestState.Loading
                adminRepository.uploadProductThumbnailImage(
                    localFilePath = uri,
                    onSuccess = { thumbnailUrl, thumbnailPath ->
                        thumbnailState = RequestState.Success(thumbnailUrl)
                        tempThumbnailPath = thumbnailPath
                    },
                    onError = {
                        thumbnailState = RequestState.Error(it)
                    }
                )
            }
        }
    }

    fun onCategorySelected(newCategory: ProductCategory) {
        if (screenState.value.isSuccess()) {
            selectedCategory = newCategory
            screenState.value.getSuccessData().categoryState.setText(newCategory.name)
        }
    }

    fun resetThumbnailState() {
        thumbnailState = RequestState.Idle
        tempThumbnailPath = null
    }

    fun deleteThumbnail() {
        tempThumbnailPath?.let(::deleteThumbnail)
        resetThumbnailState()
    }

    @OptIn(DelicateCoroutinesApi::class)
    private fun deleteThumbnail(thumbnailImagePath: String) {
        //TODO:- Remove to delete image on global scope.
        GlobalScope.launch(Dispatchers.IO) {
            adminRepository.deleteUploadedFile(thumbnailImagePath)
        }
    }

    fun loadProduct(productId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _screenState.value = RequestState.Loading
                val product = adminRepository.readProductById(productId)
                _screenState.value = if (product == null) RequestState.Error(
                    "Product not found."
                ) else {
                    thumbnailState = RequestState.Success(product.thumbnail)
                    selectedCategory = ProductCategory.valueOf(product.category)
                    RequestState.Success(stateFromProduct(product))
                }
            } catch (e: Exception) {
                _screenState.value = RequestState.Error(
                    "Error loading product: ${e.message ?: "Unknown error"}"
                )
            }
        }
    }

    init {
        if (isNewProduct) screenState.value.getSuccessData().isNewState.apply {
            onCheckedChange(true)
            disable()
        }
        productId?.let(::loadProduct)
    }

    fun titleValidator(title: String): String? {
        if (title.isBlank()) return "title is required"
        if (title.length !in 3..50) return "title must be between 3 and 25 characters"

        return null
    }

    fun descriptionValidator(description: String): String? {
        if (description.isBlank()) return "description is required"
        if (description.length !in 20..3500) return "description must be between 20 and 300 characters"

        return null
    }

    fun categoryValidator(category: String): String? {
        if (category.isBlank()) return "category is required"

        return null
    }

    fun flavorsValidator(flavors: String): String? {
        if (selectedCategory == ProductCategory.Accessories) return null
        if (flavors.isBlank()) return "flavors is required"
        flavors.split(",").forEach { flavor ->
            if (flavor.isBlank()) return "flavors must not be empty"
            if (flavor.length !in 3..25) return "flavors must be between 3 and 25 characters"
        }

        return null
    }

    fun weightValidator(weight: String): String? {
        if (selectedCategory == ProductCategory.Accessories) return null
        if (weight.isBlank()) return "weight is required"
        val weightValue = weight.toFloatOrNull() ?: return "weight must be a number"
        if (weightValue < 0) return "weight must be greater than 0"

        return null
    }

    fun priceValidator(price: String): String? {
        if (price.isBlank()) return "price is required"
        val priceValue = price.toDoubleOrNull() ?: return "price must be a number"
        if (priceValue < 0) return "price must be greater than 0"

        return null
    }

    override fun onCleared() {
        super.onCleared()
        tempThumbnailPath?.let(::deleteThumbnail)
    }
}