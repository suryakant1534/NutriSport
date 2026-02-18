package com.surya.nutrisport

import androidx.compose.ui.window.ComposeUIViewController
import com.nutrisport.di.initializeKoin
import com.nutrisport.di.iosModule

fun MainViewController() = ComposeUIViewController(
    configure = {
        initializeKoin {
            modules(iosModule)
        }
    }
) { App() }