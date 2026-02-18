package com.nutrisport.shared.component.dialog

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.nutrisport.shared.FontSize
import com.nutrisport.shared.IconPrimary
import com.nutrisport.shared.Resources
import com.nutrisport.shared.Surface
import com.nutrisport.shared.TextPrimary
import com.nutrisport.shared.TextSecondary
import com.nutrisport.shared.VoidCallback
import com.nutrisport.shared.VoidCallbackWithParam
import com.nutrisport.shared.body
import com.nutrisport.shared.disabled
import com.nutrisport.shared.domain.ProductCategory
import com.nutrisport.shared.half
import com.nutrisport.shared.title
import com.nutrisport.shared.twentyPercent
import org.jetbrains.compose.resources.painterResource

@Composable
fun ProductCategoryPickerDialog(
    selectedCategory: ProductCategory,
    onDismiss: VoidCallback? = null,
    onCategorySelected: VoidCallbackWithParam<ProductCategory>? = null,
) {
    var selectedCategory by remember { mutableStateOf(selectedCategory) }

    AlertDialog(
        modifier = Modifier.padding(horizontal = 16.dp),
        containerColor = Surface,
        onDismissRequest = onDismiss ?: {},
        properties = DialogProperties(
            dismissOnClickOutside = false,
        ),
        confirmButton = {
            TextButton(
                enabled = onCategorySelected != null,
                onClick = { onCategorySelected?.invoke(selectedCategory) },
                colors = ButtonDefaults.textButtonColors(
                    containerColor = Surface,
                    contentColor = TextSecondary,
                    disabledContentColor = TextSecondary.disabled,
                )
            ) {
                Text(
                    text = "Confirm",
                    fontSize = FontSize.Medium,
                    fontWeight = FontWeight.Medium,
                )
            }
        },
        dismissButton = {
            TextButton(
                enabled = onDismiss != null,
                onClick = { onDismiss?.invoke() },
                colors = ButtonDefaults.textButtonColors(
                    containerColor = Surface,
                    contentColor = TextSecondary,
                    disabledContentColor = TextSecondary.half,
                ),
            ) {
                Text(
                    text = "Cancel",
                    fontSize = FontSize.Medium,
                    fontWeight = FontWeight.Medium,
                )
            }
        },
        title = {
            Text(
                text = "Choose a Category",
                color = TextPrimary,
                fontSize = FontSize.ExtraMedium,
                fontFamily = body(),
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            ) {
                ProductCategory.entries.forEach { currentCategory ->
                    val animatedBackground by animateColorAsState(
                        targetValue = if (currentCategory == selectedCategory)
                            currentCategory.color.twentyPercent
                        else Color.Transparent
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(animatedBackground)
                            .clickable { selectedCategory = currentCategory }
                            .padding(
                                vertical = 16.dp,
                                horizontal = 12.dp,
                            ),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = currentCategory.title,
                            modifier = Modifier.weight(1f),
                            color = TextPrimary,
                            fontSize = FontSize.Regular,
                            fontFamily = title(),
                        )

                        AnimatedVisibility(
                            visible = selectedCategory == currentCategory,
                            modifier = Modifier.size(14.dp)
                        ) {
                            Icon(
                                modifier = Modifier.fillMaxSize(),
                                painter = painterResource(Resources.Icon.Checkmark),
                                contentDescription = "Checkmark Icon",
                                tint = IconPrimary,
                            )
                        }
                    }
                }
            }
        }
    )
}