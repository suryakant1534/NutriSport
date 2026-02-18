rootProject.name = "NutriSport"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }

    versionCatalogs {
        create("ktor") {
            from("io.ktor:ktor-version-catalog:3.4.0")
        }
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

include(":androidApp")
include(":composeApp")
include(":shared")
include(":feature:auth")
include(":navigation")
include(":di")
include(":data")
include(":feature:home")
include(":feature:profile")
include(":firebase:authentication")
include(":firebase:firestore")
include(":feature:admin_panel")
include(":feature:admin_panel:manage_product")
include(":firebase:storage")
include(":feature:home:products_overview")
include(":feature:product_details")
include(":feature:home:cart")
include(":feature:home:categories")
include(":feature:category")
include(":feature:checkout")
include(":feature:payment_completed")
include(":paypal")
include(":networking")
include(":feature:make_payment")
include(":feature:verification_payment")
