package com.nutrisport.shared.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.nutrisport.shared.FontSize
import com.nutrisport.shared.IconPrimary
import com.nutrisport.shared.Resources
import com.nutrisport.shared.SurfaceBrand
import com.nutrisport.shared.SurfaceDarker
import com.nutrisport.shared.TextPrimary
import com.nutrisport.shared.body
import com.nutrisport.shared.disabled
import org.jetbrains.compose.resources.painterResource

enum class QuantityCounterSize(
    val spacing: Dp,
    val padding: Dp,
) {
    Small(
        spacing = 4.dp,
        padding = 8.dp,
    ),
    Large(
        spacing = 8.dp,
        padding = 12.dp,
    )
}

private fun QuantityCounterSize.isSmall() = this == QuantityCounterSize.Small

@Composable
fun QuantityCounter(
    modifier: Modifier = Modifier,
    size: QuantityCounterSize,
    quantity: Int = 1,
    minQuantity: Int = 1,
    maxQuantity: Int = Int.MAX_VALUE,
    onChange: (quantity: Int) -> Unit,
    onDelete: () -> Unit,
) {
    var quantity by remember { mutableStateOf(quantity) }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(size.spacing, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        QuantityCounterItem(
            padding = size.padding,
            type = QuantityCounterType.Clickable.Decrement(
                enabled = quantity != minQuantity - 1,
                onDeleteEnabled = quantity == minQuantity,
                onDecrement = {
                    if (quantity > minQuantity) onChange(--quantity)
                },
                onDelete = {
                    quantity--
                    onDelete()
                }
            ),
            size = size,
        )

        QuantityCounterItem(
            padding = size.padding,
            type = QuantityCounterType.Counter(quantity),
            size = size,
        )

        QuantityCounterItem(
            padding = size.padding,
            type = QuantityCounterType.Clickable.Increment(
                enabled = quantity < maxQuantity,
                onClick = {
                    if (quantity < maxQuantity) onChange(++quantity)
                },
            ),
            size = size,
        )
    }
}

private sealed interface QuantityCounterType {
    sealed class Clickable(
        val enabled: Boolean,
        val onClick: () -> Unit,
    ) : QuantityCounterType {
        class Increment(
            enabled: Boolean = true,
            onClick: () -> Unit,
        ) : Clickable(enabled, onClick)

        class Decrement(
            enabled: Boolean = true,
            val onDeleteEnabled: Boolean = false,
            onDecrement: () -> Unit,
            onDelete: () -> Unit,
        ) : Clickable(enabled, onClick = if (onDeleteEnabled) onDelete else onDecrement)
    }

    data class Counter(val quantity: Int = 1) : QuantityCounterType
}

@Composable
private fun QuantityCounterItem(
    modifier: Modifier = Modifier,
    type: QuantityCounterType,
    size: QuantityCounterSize,
    padding: Dp,
) {
    val animatedBackgroundColor by animateColorAsState(
        targetValue = if (type is QuantityCounterType.Clickable)
            if (type.enabled) SurfaceBrand
            else SurfaceBrand.disabled
        else SurfaceDarker
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(animatedBackgroundColor).then(
                if (type is QuantityCounterType.Clickable) Modifier.clickable(
                    enabled = type.enabled,
                    onClick = type.onClick,
                ) else Modifier
            ).padding(all = padding),
        contentAlignment = Alignment.Center,
    ) {
        when (type) {
            is QuantityCounterType.Clickable -> {
                val icon = when (type) {
                    is QuantityCounterType.Clickable.Increment -> Resources.Icon.Plus
                    is QuantityCounterType.Clickable.Decrement -> if (type.onDeleteEnabled)
                        Resources.Icon.Delete
                    else Resources.Icon.Minus
                }

                val animatedIconColor by animateColorAsState(
                    targetValue = if (type.enabled) IconPrimary else IconPrimary.disabled
                )

                AnimatedContent(icon) { icon ->
                    Icon(
                        modifier = Modifier.size(14.dp),
                        painter = painterResource(icon),
                        contentDescription = "Quantity Counter Item Icon",
                        tint = animatedIconColor,
                    )
                }
            }

            is QuantityCounterType.Counter -> Text(
                text = "+${type.quantity}",
                fontSize = FontSize.ExtraSmall,
                color = TextPrimary,
                fontWeight = if (size.isSmall()) FontWeight.Normal else FontWeight.Medium,
                fontFamily = body(),
                lineHeight = FontSize.ExtraSmall * 1.3,
                letterSpacing = (-.10).em,
            )
        }
    }
}