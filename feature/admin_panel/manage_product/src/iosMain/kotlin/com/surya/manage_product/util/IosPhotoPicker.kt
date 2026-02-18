package com.surya.manage_product.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIImagePickerController
import platform.UIKit.UIImagePickerControllerDelegateProtocol
import platform.UIKit.UIImagePickerControllerImageURL
import platform.UIKit.UIImagePickerControllerSourceType
import platform.UIKit.UINavigationController
import platform.UIKit.UINavigationControllerDelegateProtocol
import platform.UIKit.UITabBarController
import platform.UIKit.UIViewController
import platform.darwin.NSObject

class IosPhotoPicker : PhotoPicker {
    private val openPhotoPickerState = mutableStateOf(false)

    @Composable
    override fun Initialize(onImageSelect: (uri: String?) -> Unit) {
        val openPhotoPicker by remember { openPhotoPickerState }

        val photoPicker = UIImagePickerController().apply {
            sourceType =
                UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypePhotoLibrary
            allowsEditing = false
            mediaTypes = listOf("public.jpeg", "public.png", "public.heif")
            delegate = PickerDialog { uri ->
                openPhotoPickerState.value = false
                onImageSelect(uri)
            }
        }

        LaunchedEffect(key1 = openPhotoPicker) {
            if (openPhotoPicker) getCurrentViewController()?.presentViewController(
                viewControllerToPresent = photoPicker,
                animated = true,
                completion = null,
            )
        }
    }

    override fun launch() {
        if (!openPhotoPickerState.value) openPhotoPickerState.value = true
    }

    private fun getCurrentViewController() = findTopViewController(
        UIApplication.sharedApplication.keyWindow?.rootViewController
    )

    private fun findTopViewController(viewController: UIViewController?): UIViewController? {
        return when (viewController) {
            is UINavigationController -> findTopViewController(viewController.visibleViewController)
            is UITabBarController -> findTopViewController(viewController.selectedViewController)
            is UIViewController -> viewController.presentedViewController?.let(::findTopViewController)
            else -> viewController
        }
    }

    private class PickerDialog(
        private val callback: (uri: String?) -> Unit
    ) : NSObject(), UIImagePickerControllerDelegateProtocol,
        UINavigationControllerDelegateProtocol {
        override fun imagePickerController(
            picker: UIImagePickerController,
            didFinishPickingMediaWithInfo: Map<Any?, *>
        ) = (didFinishPickingMediaWithInfo[UIImagePickerControllerImageURL] as? NSURL).let { url ->
            callback(url?.absoluteString)
            picker.dismissViewControllerAnimated(true, completion = null)
        }

        override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
            callback(null)
            picker.dismissViewControllerAnimated(true, completion = null)
        }
    }
}