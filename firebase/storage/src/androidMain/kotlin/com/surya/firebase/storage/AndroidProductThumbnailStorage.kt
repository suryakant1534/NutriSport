package com.surya.firebase.storage

import android.util.Log
import androidx.core.net.toUri
import com.google.firebase.Firebase
import com.google.firebase.storage.storage
import kotlinx.coroutines.tasks.await
import java.util.UUID

private const val TAG = "AndroidProductThumbnailStorage"

class AndroidProductThumbnailStorage : ProductThumbnailStorage {
    val storage = Firebase.storage.reference
    val thumbnailRef = storage.child(imageUploadPath)

    override suspend fun uploadImage(
        imagePath: String,
        onSuccess: (thumbnailUrl: String, imagePath: String) -> Unit,
        onError: (errorMessage: String) -> Unit
    ) {
        try {
            Log.d(TAG, "Uploading image: $imagePath")

            val thumbnailPath = thumbnailRef.child(UUID.randomUUID().toString())

            val taskSnapshot = thumbnailPath.putFile(imagePath.toUri()).await()

            return taskSnapshot.error?.message?.let { errorMessage ->
                Log.e(TAG, "Error uploading image: $errorMessage")
                onError("Error uploading image: $errorMessage")
            } ?: taskSnapshot.storage.let { imageRef ->
                Log.d(TAG, "Image uploaded successfully.")
                val thumbnailUrl = imageRef.downloadUrl.await().toString()
                Log.d(TAG, "Thumbnail Url: $thumbnailUrl")
                onSuccess(
                    thumbnailUrl,
                    imageRef.path
                )
                Log.d(TAG, "Image path: ${imageRef.path}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to upload image: ${e.message}")
            onError("Failed to upload image: ${e.message}")
        }
    }

    override suspend fun getDownloadUrl(imagePath: String): String {
        return storage.child(imagePath).downloadUrl.await().toString()
    }

    override suspend fun deleteImage(imagePath: String) {
        storage.child(imagePath).delete().await()
    }
}