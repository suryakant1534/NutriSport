package com.nutrisport.shared.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nutrisport.shared.ButtonDisabled
import com.nutrisport.shared.ButtonPrimary
import com.nutrisport.shared.ButtonSecondary
import com.nutrisport.shared.FontSize
import com.nutrisport.shared.TextPrimary
import com.nutrisport.shared.body
import com.nutrisport.shared.disabled
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun PrimaryButton(
    modifier: Modifier = Modifier,
    text: String,
    icon: DrawableResource? = null,
    enabled: Boolean = true,
    onClick: () -> Unit,
    iconColor: Color? = null,
    isSecondary: Boolean = false,
) {
    Button(
        modifier = modifier.fillMaxWidth().wrapContentHeight(),
        enabled = enabled,
        onClick = onClick,
        shape = RoundedCornerShape(6.dp),
        contentPadding = PaddingValues(all = 20.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSecondary) ButtonSecondary else ButtonPrimary,
            contentColor = TextPrimary,
            disabledContentColor = TextPrimary.disabled,
            disabledContainerColor = ButtonDisabled,
        ),
    ) {
        if (icon != null) {
            Icon(
                painter = painterResource(icon),
                contentDescription = "Button Icon",
                modifier = Modifier.size(14.dp),
                tint = iconColor ?: LocalContentColor.current,
            )
            Spacer(modifier = Modifier.size(12.dp))
        }
        Text(
            text = text,
            fontFamily = body(),
            fontSize = FontSize.Regular,
            fontWeight = FontWeight.Medium,
        )
    }
}