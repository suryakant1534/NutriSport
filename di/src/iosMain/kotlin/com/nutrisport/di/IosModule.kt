package com.nutrisport.di

import com.nutrisport.shared.intent.Intent
import com.nutrisport.shared.intent.IosIntent
import com.surya.firebase.authentication.FirebaseAuthentication
import com.surya.firebase.authentication.IosFirebaseAuthentication
import com.surya.firebase.firestore.CartItemFirestore
import com.surya.firebase.firestore.CustomerFirestore
import com.surya.firebase.firestore.IosCartItemFirestore
import com.surya.firebase.firestore.IosCustomerFirestore
import com.surya.firebase.firestore.IosOrderFirestore
import com.surya.firebase.firestore.IosProductCustomerFirestore
import com.surya.firebase.firestore.OrderFirestore
import com.surya.firebase.firestore.ProductFirestore
import com.surya.firebase.storage.IosProductThumbnailStorage
import com.surya.firebase.storage.ProductThumbnailStorage
import com.surya.manage_product.util.IosPhotoPicker
import com.surya.manage_product.util.PhotoPicker
import eu.anifantakis.lib.ksafe.KSafe
import org.koin.core.module.Module
import org.koin.dsl.module

val iosModule: Module = module {
    single<FirebaseAuthentication> { IosFirebaseAuthentication() }
    single<CustomerFirestore> { IosCustomerFirestore() }
    single<PhotoPicker> { IosPhotoPicker() }
    single<ProductThumbnailStorage> { IosProductThumbnailStorage() }
    single<ProductFirestore> { IosProductCustomerFirestore() }
    single<CartItemFirestore> { IosCartItemFirestore() }
    single<OrderFirestore> { IosOrderFirestore() }
    single<Intent> { IosIntent() }

    single<KSafe>(createdAtStart = true) { KSafe() }
}