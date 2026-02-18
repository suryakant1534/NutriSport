package com.surya.firebase.storage

class IosProductThumbnailStorage : ProductThumbnailStorage {
    override suspend fun uploadImage(
        imagePath: String,
        onSuccess: (thumbnailUrl: String, imagePath: String) -> Unit,
        onError: (errorMessage: String) -> Unit
    ) {
        TODO("Not yet implemented")
    }

    override suspend fun getDownloadUrl(imagePath: String): String {
        TODO("Not yet implemented")
    }

    override suspend fun deleteImage(imagePath: String) {
        TODO("Not yet implemented")
    }
}