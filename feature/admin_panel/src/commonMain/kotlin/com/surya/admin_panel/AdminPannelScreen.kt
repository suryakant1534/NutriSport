package com.surya.admin_panel

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarColors
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nutrisport.shared.BorderIdle
import com.nutrisport.shared.ButtonPrimary
import com.nutrisport.shared.FontSize
import com.nutrisport.shared.IconPrimary
import com.nutrisport.shared.Resources
import com.nutrisport.shared.Surface
import com.nutrisport.shared.TextPrimary
import com.nutrisport.shared.component.InfoCard
import com.nutrisport.shared.component.LoadingCard
import com.nutrisport.shared.component.ProductCard
import com.nutrisport.shared.display
import com.nutrisport.shared.title
import com.nutrisport.shared.util.DisplayResult
import org.jetbrains.compose.resources.painterResource

@Composable
fun AdminPanelScreen(
    viewModel: AdminPanelViewModel,
    navigateToBack: () -> Unit,
    navigateToManageProduct: (productId: String?) -> Unit
) = Scaffold(
    containerColor = Surface,
    topBar = {
        AdminPanelTopAppBar(
            navigateToBack = navigateToBack,
            onSearchQueryChanged = viewModel::updateSearchQuery,
        )
    },
    floatingActionButton = {
        FloatingActionButton(
            onClick = { navigateToManageProduct(null) },
            containerColor = ButtonPrimary,
            contentColor = IconPrimary,
        ) {
            Icon(
                painter = painterResource(Resources.Icon.Plus),
                contentDescription = "Add Icon",
            )
        }
    }
) { innerPadding ->
    val productsState = viewModel.filteredProducts.collectAsStateWithLifecycle()
    productsState.value.DisplayResult(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        onIdle = {
            InfoCard(
                image = Resources.Image.Cat,
                title = "Oops!",
                subtitle = "No any products found.",
            )
        },
        onLoading = ::LoadingCard,
        onError = { errorMessage ->
            InfoCard(
                image = Resources.Image.Cat,
                title = "Oops!",
                subtitle = errorMessage,
            )
        },
        onSuccess = { lastProducts ->
            AnimatedContent(
                targetState = lastProducts
            ) { products ->
                if (products.isEmpty()) return@AnimatedContent InfoCard(
                    image = Resources.Image.Cat,
                    title = "Oops!",
                    subtitle = "No any products found.",
                )

                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                        .padding(all = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(products.size) { index ->
                        ProductCard(
                            product = products[index],
                            onClick = navigateToManageProduct,
                        )
                    }
                }
            }
        },
    )
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun AdminPanelTopAppBar(
    navigateToBack: () -> Unit,
    onSearchQueryChanged: (query: String) -> Unit,
) {
    var isSearchActive by remember { mutableStateOf(false) }

    AnimatedContent(
        targetState = isSearchActive
    ) { searchActive ->
        if (searchActive) SearchBar(
            modifier = Modifier.fillMaxWidth(),
            colors = SearchBarColors(
                containerColor = Surface,
                dividerColor = BorderIdle,
                inputFieldColors = TextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = Surface,
                    unfocusedContainerColor = Surface,
                    focusedIndicatorColor = Surface,
                    unfocusedIndicatorColor = Surface,
                    focusedPlaceholderColor = TextPrimary,
                    unfocusedPlaceholderColor = TextPrimary,
                ),
            ),
            expanded = false,
            onExpandedChange = {},
            content = {},
            inputField = {
                var query by remember { mutableStateOf("") }
                SearchBarDefaults.InputField(
                    query = query,
                    onQueryChange = {
                        query = it
                        onSearchQueryChanged(query)
                    },
                    onSearch = onSearchQueryChanged,
                    expanded = true,
                    onExpandedChange = {},
                    placeholder = {
                        Text(
                            text = "Search Product",
                            fontFamily = title(),
                            fontSize = FontSize.Regular,
                            color = TextPrimary,
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                if (query.isNotBlank()) {
                                    query = ""
                                    onSearchQueryChanged(query)
                                } else isSearchActive = false
                            },
                        ) {
                            Icon(
                                painter = painterResource(Resources.Icon.Close),
                                contentDescription = "Close Icon",
                                tint = IconPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    },
                )
            },
        ) else TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Surface,
                titleContentColor = TextPrimary,
                navigationIconContentColor = IconPrimary,
                scrolledContainerColor = Surface,
            ),
            navigationIcon = {
                IconButton(onClick = navigateToBack) {
                    Icon(
                        painter = painterResource(Resources.Icon.BackArrow),
                        contentDescription = "Back Arrow",
                        tint = IconPrimary,
                    )
                }
            },
            title = {
                Text(
                    text = "Admin Panel",
                    fontFamily = display(),
                    fontSize = FontSize.Large,
                    color = TextPrimary,
                )
            },
            actions = {
                IconButton(onClick = { isSearchActive = true }) {
                    Icon(
                        painter = painterResource(Resources.Icon.Search),
                        contentDescription = "Search Icon",
                        tint = IconPrimary,
                    )
                }
            }
        )
    }
}
