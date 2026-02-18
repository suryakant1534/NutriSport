package com.nutrisport.home

import ContentWithMessageBar
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nutrisport.cart.CartScreen
import com.nutrisport.categories.CategoriesScreen
import com.nutrisport.home.component.BottomBar
import com.nutrisport.home.component.Drawer
import com.nutrisport.home.domain.BottomBarDestination
import com.nutrisport.home.domain.DrawerState
import com.nutrisport.home.domain.isOpened
import com.nutrisport.home.domain.toggle
import com.nutrisport.products_overview.ProductsOverviewScreen
import com.nutrisport.shared.FontSize
import com.nutrisport.shared.IconPrimary
import com.nutrisport.shared.Resources
import com.nutrisport.shared.Surface
import com.nutrisport.shared.SurfaceBrand
import com.nutrisport.shared.SurfaceError
import com.nutrisport.shared.TextPrimary
import com.nutrisport.shared.TextWhite
import com.nutrisport.shared.VoidCallback
import com.nutrisport.shared.disabled
import com.nutrisport.shared.display
import com.nutrisport.shared.domain.ProductCategory
import com.nutrisport.shared.navigation.HomeRoute
import com.nutrisport.shared.util.getScreenWidth
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import rememberMessageBarState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeGraphRoute(
    route: String,
    viewModel: HomeGraphViewModel,
    navigateToAuth: VoidCallback,
    navigateToProfile: VoidCallback,
    navigateToAdminPanel: VoidCallback,
    navigateToProductDetails: (productId: String) -> Unit,
    navigateToCheckout: (cartItemsIds: List<String>) -> Unit,
    navigateToCategory: (category: ProductCategory) -> Unit,
) {
    val navController = rememberNavController()
    val currentRoute = navController.currentBackStackEntryAsState()
    val selectedDestination by remember {
        derivedStateOf {
            val route = currentRoute.value?.destination?.route
            when (route) {
                HomeRoute.ProductsOverview::class.qualifiedName -> BottomBarDestination.ProductsOverview
                HomeRoute.Cart::class.qualifiedName -> BottomBarDestination.Cart
                HomeRoute.Categories::class.qualifiedName -> BottomBarDestination.Categories
                else -> BottomBarDestination.ProductsOverview
            }
        }
    }

    val screenWidth by remember { mutableStateOf(getScreenWidth()) }
    var drawerState by remember { mutableStateOf(DrawerState.Closed) }

    val offsetValue by remember { derivedStateOf { (screenWidth / 1.5).dp } }
    val animatedOffset by animateDpAsState(
        targetValue = if (drawerState.isOpened()) offsetValue else 0.dp
    )

    val animatedScale by animateFloatAsState(
        targetValue = if (drawerState.isOpened()) 0.9f else 1f
    )

    val animatedRadius by animateDpAsState(
        targetValue = if (drawerState.isOpened()) 20.dp else 0.dp
    )

    val messageBarState = rememberMessageBarState()

    Box {
        Drawer(
            isAdmin = viewModel.isAdmin,
            onSignOutClick = {
                viewModel.signOut(
                    onSuccess = navigateToAuth,
                    onError = messageBarState::addError
                )
            },
            onProfileClick = navigateToProfile,
            onAdminPanelClick = navigateToAdminPanel,
            modifier = Modifier
                .fillMaxWidth(fraction = 0.6f)
                .systemBarsPadding(),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(size = animatedRadius))
                .offset(x = animatedOffset)
                .scale(scale = animatedScale)
                .shadow(
                    elevation = animatedRadius,
                    shape = RoundedCornerShape(animatedRadius),
                    ambientColor = Color.Black.disabled,
                    spotColor = Color.Black.disabled,
                )
        ) {
            Scaffold(
                containerColor = Surface,
                topBar = {
                    CenterAlignedTopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Surface,
                            titleContentColor = TextPrimary,
                            navigationIconContentColor = IconPrimary,
                            scrolledContainerColor = Surface,
                        ),
                        navigationIcon = {
                            AnimatedContent(
                                targetState = drawerState
                            ) { drawer ->
                                IconButton(onClick = { drawerState = drawerState.toggle() }) {
                                    Icon(
                                        painter = painterResource(resource = if (drawer.isOpened()) Resources.Icon.Close else Resources.Icon.Menu),
                                        contentDescription = "${if (drawer.isOpened()) "Close" else "Open"} Drawer",
                                        tint = IconPrimary,
                                    )
                                }
                            }
                        },
                        title = {
                            AnimatedContent(
                                targetState = selectedDestination
                            ) { destination ->
                                Text(
                                    text = destination.title,
                                    fontFamily = display(),
                                    fontWeight = FontWeight.Normal,
                                    fontSize = FontSize.Large,
                                    color = TextPrimary,
                                )
                            }
                        },

                        actions = {
                            AnimatedVisibility(
                                visible = selectedDestination == BottomBarDestination.Cart && viewModel.hasCartItems,
                                modifier = Modifier.padding(horizontal = 20.dp),
                            ) {
                                IconButton(
                                    onClick = {
                                        navigateToCheckout(viewModel.cartItemsIds)
                                    }
                                ) {
                                    Icon(
                                        painter = painterResource(Resources.Icon.RightArrow),
                                        contentDescription = "Checkout",
                                        tint = IconPrimary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }
                    )
                },
                bottomBar = {
                    Box(
                        modifier = Modifier.padding(all = 12.dp)
                    ) {
                        BottomBar(
                            selected = selectedDestination,
                            hasCartItems = viewModel.hasCartItems,
                            onSelect = { destination ->
                                navController.navigate(destination.route) {
                                    restoreState = true
                                    launchSingleTop = true
                                    popUpTo<HomeRoute.ProductsOverview> {
                                        saveState = true
                                        inclusive = false
                                    }
                                }
                            }
                        )
                    }
                },
            ) { padding ->
                ContentWithMessageBar(
                    errorMaxLines = 2,
                    contentBackgroundColor = Surface,
                    messageBarState = messageBarState,
                    successContentColor = TextPrimary,
                    successContainerColor = SurfaceBrand,
                    errorContentColor = TextWhite,
                    errorContainerColor = SurfaceError,
                    modifier = Modifier.padding(padding)
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = HomeRoute.fromRoute(route) ?: HomeRoute.ProductsOverview
                    ) {
                        composable<HomeRoute.ProductsOverview> {
                            ProductsOverviewScreen(
                                viewModel = koinViewModel(),
                                navigateToDetails = navigateToProductDetails,
                            )
                        }

                        composable<HomeRoute.Cart> {
                            CartScreen(
                                viewModel = koinViewModel(),
                                onSuccess = messageBarState::addSuccess,
                                onError = messageBarState::addError,
                                navigateToProductDetails = navigateToProductDetails,
                            )
                        }

                        composable<HomeRoute.Categories> {
                            CategoriesScreen(
                                navigateToCategory = navigateToCategory
                            )
                        }
                    }
                }
            }
        }
    }
}