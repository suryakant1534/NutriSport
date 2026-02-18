package com.nutrisport.shared.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutrisport.shared.BorderIdle
import com.nutrisport.shared.FontSize
import com.nutrisport.shared.SurfaceLighter
import com.nutrisport.shared.TextPrimary
import com.nutrisport.shared.VoidCallback
import com.nutrisport.shared.body
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun AlertTextField(
    text: String,
    modifier: Modifier = Modifier,
    icon: DrawableResource? = null,
    onClick: VoidCallback? = null,
    shape: Shape = RoundedCornerShape(size = 6.dp)
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top,
        modifier = modifier
            .height(58.dp)
            .background(SurfaceLighter)
            .border(width = 1.dp, color = BorderIdle, shape = shape)
            .clip(shape)
            .clickable(enabled = onClick != null, onClick = { onClick?.invoke() })
            .padding(horizontal = 16.dp, vertical = 20.dp),
    ) {
        if (icon != null) Icon(
            painter = painterResource(icon),
            contentDescription = "Text field icon",
            tint = Color.Unspecified,
        )

        Text(
            text = text,
            color = TextPrimary,
            fontSize = FontSize.Regular,
            fontFamily = body(),
            lineHeight = .1.sp
        )
    }
}