package com.nutrisport.di

import com.nutrisport.auth.AuthViewModel
import com.nutrisport.cart.CartViewModel
import com.nutrisport.category.CategoryViewModel
import com.nutrisport.checkout.CheckoutViewModel
import com.nutrisport.data.domain.AdminRepository
import com.nutrisport.data.domain.CustomerRepository
import com.nutrisport.data.domain.ProductRepository
import com.nutrisport.data.domain.impl.AdminRepositoryImpl
import com.nutrisport.data.domain.impl.CustomerRepositoryImpl
import com.nutrisport.data.domain.impl.ProductRepositoryImpl
import com.nutrisport.home.HomeGraphViewModel
import com.nutrisport.networking.createHttpClient
import com.nutrisport.paypal.PaypalAuth
import com.nutrisport.paypal.PaypalOrderRepository
import com.nutrisport.paypal.impl.PaypalAuthImpl
import com.nutrisport.paypal.impl.PaypalOrderRepositoryImpl
import com.nutrisport.product_details.ProductDetailsViewModel
import com.nutrisport.products_overview.ProductsOverviewViewModel
import com.nutrisport.profile.ProfileViewModel
import com.nutrisport.shared.domain.ProductCategory
import com.nutrisport.verification_payment.VerificationPaymentViewModel
import com.surya.admin_panel.AdminPanelViewModel
import com.surya.firebase.authentication.FirebaseAuthentication
import com.surya.firebase.authentication.data.FirebaseUser
import com.surya.manage_product.ManageProductViewModel
import io.ktor.client.HttpClient
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.module

typealias FirebaseUserProvider = () -> FirebaseUser?

val sharedModules = module {
    single<CustomerRepository> { CustomerRepositoryImpl(get(), get(), get(), get()) }
    single<AdminRepository> { AdminRepositoryImpl(get(), get(), get()) }
    single<ProductRepository> { ProductRepositoryImpl(get()) }
    single<FirebaseUserProvider>(named("currentUser")) { get<FirebaseAuthentication>()::currentUser }
    single<PaypalAuth> { PaypalAuthImpl(get()) }
    single<PaypalOrderRepository> { PaypalOrderRepositoryImpl(get()) }

    single<HttpClient> { createHttpClient(get(), get()) }

    viewModelOf(constructor = ::AuthViewModel)
    viewModelOf(constructor = ::HomeGraphViewModel)
    viewModelOf(constructor = ::ProfileViewModel)
    viewModelOf(constructor = ::AdminPanelViewModel)
    viewModelOf(constructor = ::ProductsOverviewViewModel)
    viewModelOf(constructor = ::CartViewModel)

    viewModel { (productId: String?) ->
        ManageProductViewModel(productId, get())
    }

    viewModel { (productId: String) ->
        ProductDetailsViewModel(productId, get(), get())
    }

    viewModel { (category: String) ->
        CategoryViewModel(
            category = ProductCategory.valueOf(category),
            get(),
        )
    }

    viewModel { (cartItemsIds: List<String>) ->
        CheckoutViewModel(cartItemsIds, get(), get(), get())
    }

    viewModel { (success: Boolean, orderId: String) ->
        VerificationPaymentViewModel(success, orderId, get(), get())
    }
}

fun initializeKoin(
    config: (KoinApplication.() -> Unit)? = null
) {
    startKoin {
        config?.let { config -> config() }
        modules(sharedModules)
    }
}