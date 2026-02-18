plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.android.lint)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeHotReload)
}

kotlin {

    androidLibrary {
        namespace = "com.nutrisport.verification_payment"
        compileSdk {
            version = release(libs.versions.android.compileSdk.get().toInt()) { minorApiLevel = 1 }
        }
        minSdk = libs.versions.android.minSdk.get().toInt()
    }

    val xcfName = "feature:verification_paymentKit"

    iosArm64 {
        binaries.framework {
            baseName = xcfName
        }
    }

    iosSimulatorArm64 {
        binaries.framework {
            baseName = xcfName
        }
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(libs.kotlin.stdlib)
                implementation(libs.compose.ui)
                implementation(libs.compose.runtime)
                implementation(libs.compose.material3)

                implementation(libs.androidx.lifecycle.viewmodelCompose)

                implementation(projects.shared)
                implementation(projects.paypal)
                implementation(projects.data)
            }
        }

        androidMain.dependencies {
            implementation(libs.androidx.compose.ui.tooling.preview)
        }
    }

}