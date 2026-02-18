plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    androidLibrary {
        namespace = "com.nutrisport.di"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
    }

    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "DI"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.components.ui.tooling.preview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)

            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)

            implementation(ktor.client.core)

            implementation(libs.ksafe)

            implementation(projects.feature.auth)
            implementation(projects.data)
            implementation(projects.feature.home)
            implementation(projects.feature.home.productsOverview)
            implementation(projects.feature.home.cart)
            implementation(projects.feature.profile)
            implementation(projects.feature.adminPanel)
            implementation(projects.feature.adminPanel.manageProduct)
            implementation(projects.feature.productDetails)
            implementation(projects.feature.category)
            implementation(projects.feature.checkout)
            implementation(projects.feature.verificationPayment)
            implementation(projects.firebase.authentication)
            implementation(projects.firebase.firestore)
            implementation(projects.firebase.storage)
            implementation(projects.shared)
            implementation(projects.paypal)
            implementation(projects.networking)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}