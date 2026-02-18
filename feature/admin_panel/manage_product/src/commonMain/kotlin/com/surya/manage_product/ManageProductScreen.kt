package com.surya.manage_product

import ContentWithMessageBar
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.nutrisport.shared.ButtonPrimary
import com.nutrisport.shared.FontSize
import com.nutrisport.shared.IconPrimary
import com.nutrisport.shared.Resources
import com.nutrisport.shared.Surface
import com.nutrisport.shared.SurfaceBrand
import com.nutrisport.shared.SurfaceDarker
import com.nutrisport.shared.SurfaceError
import com.nutrisport.shared.SurfaceLighter
import com.nutrisport.shared.SurfaceSecondary
import com.nutrisport.shared.TextPrimary
import com.nutrisport.shared.TextSecondary
import com.nutrisport.shared.TextWhite
import com.nutrisport.shared.VoidCallback
import com.nutrisport.shared.body
import com.nutrisport.shared.component.CustomTextField
import com.nutrisport.shared.component.InfoCard
import com.nutrisport.shared.component.LoadingCard
import com.nutrisport.shared.component.PrimaryButton
import com.nutrisport.shared.component.dialog.ProductCategoryPickerDialog
import com.nutrisport.shared.display
import com.nutrisport.shared.domain.ProductCategory
import com.nutrisport.shared.extension.getString
import com.nutrisport.shared.title
import com.nutrisport.shared.util.DisplayResult
import com.nutrisport.shared.util.RequestState
import com.surya.manage_product.util.PhotoPicker
import org.jetbrains.compose.resources.painterResource
import rememberMessageBarState

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun ManageProductScreen(
    viewModel: ManageProductViewModel,
    navigateToBack: () -> Unit,
    photoPicker: PhotoPicker,
) {
    val messageBarState = rememberMessageBarState()

    photoPicker.Initialize(onImageSelect = viewModel::onPickImage)

    Scaffold(
        containerColor = Surface,
        topBar = {
            TopAppBar(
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
                        text = "${if (viewModel.isNewProduct) "New" else "Edit"} Product",
                        fontFamily = display(),
                        fontSize = FontSize.Large,
                        color = TextPrimary,
                    )
                },
                actions = {
                    var isMenuExpanded by remember { mutableStateOf(false) }
                    if (!viewModel.isNewProduct) {
                        IconButton(
                            onClick = { isMenuExpanded = !isMenuExpanded }
                        ) {
                            Icon(
                                painter = painterResource(Resources.Icon.VerticalMenu),
                                contentDescription = "Vertical Menu",
                                tint = IconPrimary,
                            )
                        }
                        DropdownMenu(
                            containerColor = Surface,
                            expanded = isMenuExpanded,
                            onDismissRequest = { isMenuExpanded = false },
                        ) {
                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(
                                        modifier = Modifier.size(14.dp),
                                        painter = painterResource(Resources.Icon.Delete),
                                        contentDescription = "Delete",
                                        tint = IconPrimary,
                                    )
                                },
                                text = {
                                    Text(
                                        text = "Delete",
                                        color = IconPrimary,
                                        fontSize = FontSize.Regular,
                                    )
                                },
                                onClick = {
                                    isMenuExpanded = false
                                    viewModel.deleteProduct(
                                        onSuccess = navigateToBack,
                                        onError = messageBarState::addError,
                                    )
                                }
                            )
                        }
                    }
                }
            )
        },
    ) { innerPadding ->
        ContentWithMessageBar(
            errorMaxLines = 2,
            contentBackgroundColor = Surface,
            messageBarState = messageBarState,
            successContentColor = TextPrimary,
            successContainerColor = SurfaceBrand,
            errorContentColor = TextWhite,
            errorContainerColor = SurfaceError,
            modifier = Modifier.padding(innerPadding),
        ) {
            Column(
                modifier = Modifier
                    .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                ProductForm(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 12.dp)
                        .imePadding(),
                    viewModel = viewModel,
                    openImagePickerCallback = photoPicker::launch,
                )

                PrimaryButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = if (viewModel.isSaving) "Working.." else if (viewModel.isNewProduct) "Add New Product" else "Update",
                    icon = if (viewModel.isNewProduct) Resources.Icon.Plus else Resources.Icon.Checkmark,
                    enabled = viewModel.isFormValid,
                    onClick = {
                        viewModel.save(
                            onSuccess = {
                                messageBarState.addSuccess(
                                    if (viewModel.isNewProduct) "Product Added!" else "Product Updated!"
                                )
                            },
                            onError = messageBarState::addError,
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun ProductForm(
    modifier: Modifier = Modifier,
    viewModel: ManageProductViewModel,
    openImagePickerCallback: VoidCallback,
) {
    var isOpenProductCategoriesDialog by remember { mutableStateOf(false) }

    AnimatedVisibility(
        visible = isOpenProductCategoriesDialog
    ) {
        ProductCategoryPickerDialog(
            selectedCategory = viewModel.selectedCategory,
            onDismiss = { isOpenProductCategoriesDialog = false },
            onCategorySelected = { newCategory ->
                isOpenProductCategoriesDialog = false
                viewModel.onCategorySelected(newCategory)
            }
        )
    }

    val screenState by viewModel.screenState.collectAsStateWithLifecycle()

    screenState.DisplayResult(
        modifier = modifier,
        onLoading = ::LoadingCard,
        onError = { errorMessage ->
            InfoCard(
                image = Resources.Image.Cat,
                title = "Oops!",
                subtitle = errorMessage,
            )
        },
        onSuccess = { state ->
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    space = 12.dp,
                    alignment = Alignment.Top,
                ),
            ) {
                ProductThumbnailEditor(
                    thumbnailState = viewModel.thumbnailState,
                    openImagePickerCallback = openImagePickerCallback,
                    resetThumbnailState = viewModel::resetThumbnailState,
                    deleteThumbnail = viewModel::deleteThumbnail,
                )

                ProductTextField(
                    state = state.titleState,
                    label = "Title*",
                    hintText = "Product Title",
                    validator = viewModel::titleValidator,
                )

                ProductTextField(
                    state = state.descriptionState,
                    label = "Description*",
                    hintText = "Product Description",
                    validator = viewModel::descriptionValidator,
                    isExpanded = true,
                    imeAction = ImeAction.Unspecified
                )

//                AlertTextField(
//                    modifier = Modifier
//                        .padding(top = 8.dp)
//                        .fillMaxWidth(),
//                    text = viewModel.selectedCategory.title,
//                    onClick = { isOpenProductCategoriesDialog = !isOpenProductCategoriesDialog },
//                )

                ProductTextField(
                    state = state.categoryState,
                    label = "Category*",
                    readOnly = true,
                    onClick = { isOpenProductCategoriesDialog = !isOpenProductCategoriesDialog }
                )

                AnimatedVisibility(
                    visible = viewModel.selectedCategory != ProductCategory.Accessories,
                ) {
                    Column {
                        ProductTextField(
                            state = state.weightState,
                            label = "Weight*",
                            hintText = "Product Weight",
                            keyboardType = KeyboardType.Decimal,
                            validator = viewModel::weightValidator,
                        )

                        ProductTextField(
                            state = state.flavorsState,
                            label = "Flavors*",
                            hintText = "Separate with comma (,)",
                            validator = viewModel::flavorsValidator,
                        )
                    }
                }

                ProductTextField(
                    state = state.priceState,
                    label = "Price*",
                    hintText = "Product Price",
                    keyboardType = KeyboardType.Decimal,
                    validator = viewModel::priceValidator,
                    imeAction = ImeAction.Done,
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ProductToggleRow(
                        title = "New",
                        state = state.isNewState,
                    )

                    ProductToggleRow(
                        title = "Popular",
                        state = state.isPopularState,
                    )

                    ProductToggleRow(
                        title = "Discounted",
                        state = state.isDiscountedState,
                    )
                }
            }
        },
    )
}

@Composable
private fun ProductToggleRow(
    modifier: Modifier = Modifier,
    title: String,
    state: BooleanState,
) = Row(
    modifier = modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
) {
    Text(
        text = title,
        fontSize = FontSize.Regular,
        fontWeight = FontWeight.Normal,
        fontFamily = body(),
        color = TextPrimary,
    )

    Switch(
        checked = state.checked,
        onCheckedChange = state::onCheckedChange,
        enabled = state.enabled,
        colors = SwitchDefaults.colors(
            checkedTrackColor = SurfaceSecondary,
            uncheckedTrackColor = SurfaceDarker,
            checkedThumbColor = Surface,
            uncheckedThumbColor = Surface,
            checkedBorderColor = SurfaceSecondary,
            uncheckedBorderColor = SurfaceDarker,
        ),
    )
}

class BooleanState(
    initialValue: Boolean = false,
    enabled: Boolean = true,
) {
    var enabled by mutableStateOf(enabled)
        private set
    var checked by mutableStateOf(initialValue)
        private set

    fun onCheckedChange(newValue: Boolean) {
        checked = newValue
    }

    fun disable() {
        if (enabled) enabled = false
    }

    fun enable() {
        if (!enabled) enabled = true
    }
}

@Composable
private fun ProductTextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    label: String? = null,
    hintText: String? = null,
    readOnly: Boolean = false,
    isExpanded: Boolean = false,
    onClick: VoidCallback? = null,
    validator: ((String) -> String?)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
) {
    var isError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(errorMessage) {
        if ((errorMessage != null) != isError) isError = !isError
    }

    CustomTextField(
        state = state,
        label = label,
        isExpanded = isExpanded,
        isError = isError,
        placeholder = hintText,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = imeAction,
        ),
        helperText = errorMessage,
        readOnly = readOnly,
        onClick = onClick,
        modifier = modifier.onFocusChanged { focusState ->
            if (!focusState.hasFocus) errorMessage = validator?.invoke(state.getString())
        },
    )
}

@Composable
private fun ProductThumbnailEditor(
    modifier: Modifier = Modifier,
    openImagePickerCallback: VoidCallback,
    thumbnailState: RequestState<String>,
    resetThumbnailState: VoidCallback,
    deleteThumbnail: VoidCallback,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(300.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(width = 2.dp, color = SurfaceDarker, shape = RoundedCornerShape(12.dp))
            .background(color = SurfaceLighter)
            .clickable(
                enabled = thumbnailState.isIdle(),
                onClick = openImagePickerCallback,
            ),
        contentAlignment = Alignment.Center,
    ) {
        thumbnailState.DisplayResult(
            onIdle = {
                Icon(
                    painter = painterResource(Resources.Icon.Plus),
                    contentDescription = "Add Thumbnail",
                    tint = IconPrimary,
                )
            },
            onLoading = {
                CircularProgressIndicator(
                    color = IconPrimary,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(24.dp),
                )
            },
            onError = { errorMessage ->
                Column(
                    modifier = Modifier
                        .padding(all = 24.dp)
                        .wrapContentSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = errorMessage,
                        maxLines = 6,
                        overflow = TextOverflow.Visible,
                        fontFamily = body(),
                        fontSize = FontSize.ExtraSmall,
                        color = TextPrimary,
                        textAlign = TextAlign.Center,
                    )

                    TextButton(onClick = resetThumbnailState) {
                        Text(
                            text = "Try Again",
                            fontFamily = title(),
                            fontSize = FontSize.Small,
                            color = TextSecondary,
                        )
                    }
                }
            },
            onSuccess = { thumbnail ->
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    var hasError: Boolean? by remember { mutableStateOf(false) }
                    AsyncImage(
                        model = thumbnail,
                        contentDescription = "Product Thumbnail",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        onLoading = { hasError = null },
                        onError = { hasError = true },
                        onSuccess = { hasError = false },
                    )

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = BiasAlignment(
                            horizontalBias = .9f,
                            verticalBias = -.9f,
                        )
                    ) {
                        Alignment.TopStart
                        when (hasError) {
                            null -> ShowImageLoadingState()
                            false -> ShowDeleteIcon(onDeleteIconClick = deleteThumbnail)
                            true -> ShowImageErrorState()
                        }
                    }
                }
            },
        )
    }
}

@Composable
private fun ShowImageLoadingState(
    modifier: Modifier = Modifier,
) = Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.Center,
) {
    CircularProgressIndicator(
        color = IconPrimary,
        strokeWidth = 2.dp,
        modifier = Modifier.size(24.dp),
    )
}

@Composable
private fun ShowImageErrorState(
    modifier: Modifier = Modifier,
) = Box(
    modifier = modifier.wrapContentSize(),
    contentAlignment = Alignment.Center,
) {
    Text(
        text = "Failed to load image, Maybe image is removed.",
        overflow = TextOverflow.Ellipsis,
        fontFamily = body(),
        fontSize = FontSize.ExtraSmall,
        color = TextPrimary,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun ShowDeleteIcon(
    modifier: Modifier = Modifier,
    onDeleteIconClick: VoidCallback,
) = Box(
    modifier = modifier
        .clip(RoundedCornerShape(6.dp))
        .background(ButtonPrimary)
        .clickable(onClick = onDeleteIconClick)
        .padding(all = 12.dp),
) {
    Icon(
        painter = painterResource(Resources.Icon.Delete),
        contentDescription = "Delete Icon",
        tint = IconPrimary,
        modifier = Modifier.size(14.dp)
    )
}