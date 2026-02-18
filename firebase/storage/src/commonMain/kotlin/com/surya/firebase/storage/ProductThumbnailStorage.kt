package com.surya.firebase.storage

interface ProductThumbnailStorage {
    val imageUploadPath: String
        get() = "images/thumbnail/product"

    suspend fun uploadImage(
        imagePath: String,
        onSuccess: (thumbnailUrl: String, imagePath: String) -> Unit,
        onError: (errorMessage: String) -> Unit,
    )

    suspend fun getDownloadUrl(imagePath: String): String

    suspend fun deleteImage(imagePath: String)
}