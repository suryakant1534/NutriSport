plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.serialization)
}

kotlin {
    androidLibrary {
        namespace = "com.nutrisport.navigation"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
    }

    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Navigation"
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

            implementation(libs.kotlinx.serialization.json)
            implementation(libs.androidx.navigation.compose)

            implementation(libs.koin.compose.viewmodel)

            implementation(projects.shared)
            implementation(projects.feature.auth)
            implementation(projects.feature.home)
            implementation(projects.feature.profile)
            implementation(projects.feature.adminPanel)
            implementation(projects.feature.productDetails)
            implementation(projects.feature.adminPanel.manageProduct)
            implementation(projects.feature.category)
            implementation(projects.feature.checkout)
            implementation(projects.feature.makePayment)
            implementation(projects.feature.paymentCompleted)
            implementation(projects.feature.verificationPayment)
            implementation(projects.firebase.authentication)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}