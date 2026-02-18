package com.surya.nutrisport

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import com.nutrisport.data.domain.CustomerRepository
import com.nutrisport.navigation.SetupNavGraph
import com.nutrisport.shared.navigation.Route
import org.koin.compose.koinInject

@Preview
@Composable
fun App() {
    MaterialTheme {
        val isPreview = LocalInspectionMode.current
        if (isPreview) return@MaterialTheme SetupNavGraph(Route.Auth)
        val customerRepository = koinInject<CustomerRepository>()
        val isUserAuthenticated = remember { customerRepository.getCurrentUserId() != null }
        val startDestination = remember { if (isUserAuthenticated) Route.Home() else Route.Auth }

        SetupNavGraph(
            startDestination = startDestination
        )
    }
}