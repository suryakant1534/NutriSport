package com.nutrisport.di

import com.nutrisport.shared.intent.AndroidIntent
import com.nutrisport.shared.intent.Intent
import com.nutrisport.shared.util.ActivityProvider
import com.nutrisport.shared.util.impl.DefaultActivityProvider
import com.surya.firebase.authentication.AndroidFirebaseAuthentication
import com.surya.firebase.authentication.FirebaseAuthentication
import com.surya.firebase.firestore.AndroidCartItemFirestore
import com.surya.firebase.firestore.AndroidCustomerFirestore
import com.surya.firebase.firestore.AndroidOrderFirestore
import com.surya.firebase.firestore.AndroidProductFirestore
import com.surya.firebase.firestore.CartItemFirestore
import com.surya.firebase.firestore.CustomerFirestore
import com.surya.firebase.firestore.OrderFirestore
import com.surya.firebase.firestore.ProductFirestore
import com.surya.firebase.storage.AndroidProductThumbnailStorage
import com.surya.firebase.storage.ProductThumbnailStorage
import com.surya.manage_product.util.AndroidPhotoPicker
import com.surya.manage_product.util.PhotoPicker
import eu.anifantakis.lib.ksafe.KSafe
import org.koin.android.ext.koin.androidApplication
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module

val androidModule: Module = module {
    single<FirebaseAuthentication> { AndroidFirebaseAuthentication(get(), get()) }
    single<CustomerFirestore> { AndroidCustomerFirestore() }
    single<PhotoPicker> { AndroidPhotoPicker() }
    single<ProductThumbnailStorage> { AndroidProductThumbnailStorage() }
    single<ProductFirestore> { AndroidProductFirestore() }
    single<CartItemFirestore> { AndroidCartItemFirestore(get(named("currentUser"))) }
    single<OrderFirestore> { AndroidOrderFirestore() }
    single<Intent> { AndroidIntent(get()) }

    single<KSafe>(createdAtStart = true) { KSafe(androidApplication().applicationContext) }
    single<ActivityProvider>(createdAtStart = true) { DefaultActivityProvider(application = get()) }
}