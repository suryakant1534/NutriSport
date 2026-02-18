package com.nutrisport.home.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.nutrisport.home.domain.BottomBarDestination
import com.nutrisport.shared.IconPrimary
import com.nutrisport.shared.IconSecondary
import com.nutrisport.shared.SurfaceLighter
import org.jetbrains.compose.resources.painterResource

@Composable
fun BottomBar(
    modifier: Modifier = Modifier,
    selected: BottomBarDestination,
    onSelect: (destination: BottomBarDestination) -> Unit,
    hasCartItems: Boolean = false,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(size = 12.dp))
            .background(SurfaceLighter)
            .padding(horizontal = 36.dp, vertical = 24.dp),
    ) {
        BottomBarDestination.entries.forEach { destination ->
            val animatedColor by animateColorAsState(
                targetValue = if (selected == destination) IconSecondary else IconPrimary
            )

            Box(
                contentAlignment = Alignment.TopEnd,
            ) {
                Icon(
                    painter = painterResource(destination.icon),
                    contentDescription = destination.title,
                    tint = animatedColor,
                    modifier = Modifier.clickable { onSelect(destination) }
                )

                AnimatedContent(
                    targetState = destination == BottomBarDestination.Cart && hasCartItems
                ) { isVisible ->
                    if (isVisible) Box(
                        modifier = modifier.size(8.dp)
                            .offset(x = 4.dp, y = (-4).dp)
                            .clip(CircleShape)
                            .background(IconSecondary)
                    )
                }
            }
        }
    }
}