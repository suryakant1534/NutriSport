package com.surya.manage_product.util

import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember

private const val TAG = "AndroidPhotoPicker"

class AndroidPhotoPicker : PhotoPicker {
    private val openPhotoPickerState = mutableStateOf(false)

    @Composable
    override fun Initialize(onImageSelect: (uri: String?) -> Unit) {
        val openPhotoPicker by remember { openPhotoPickerState }
        val pickMedia = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            dismissPhotoPicker()
            Log.d(TAG, "Selected URI: $uri")
            uri?.let { onImageSelect(it.toString()) }
        }

        LaunchedEffect(key1 = openPhotoPicker) {
            if(openPhotoPicker) pickMedia.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageOnly
                )
            )
        }
    }

    private fun dismissPhotoPicker() {
        openPhotoPickerState.value = false
    }

    override fun launch() {
        Log.d(TAG, "current photo picker state: ${openPhotoPickerState.value}")
        if (!openPhotoPickerState.value) openPhotoPickerState.value = true
    }
}