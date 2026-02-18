plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.android.lint)
}

kotlin {
    androidLibrary {
        namespace = "com.nutrisport.networking"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
    }

    val xcfName = "networkingKit"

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
                implementation(ktor.client.core)
                implementation(ktor.client.auth)
                implementation(ktor.client.contentNegotiation)
                implementation(ktor.client.logging)
                implementation(ktor.serialization.kotlinx.json)

                implementation(libs.ksafe)

                implementation(projects.shared)
                implementation(projects.paypal)
            }
        }

        androidMain {
            dependencies {
                implementation(ktor.client.okhttp)
            }
        }

        iosMain {
            dependencies {
                implementation(ktor.client.darwin)
            }
        }
    }

}