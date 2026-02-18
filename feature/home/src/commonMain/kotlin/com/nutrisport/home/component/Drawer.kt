package com.nutrisport.home.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.nutrisport.home.domain.DrawerItem
import com.nutrisport.shared.FontSize
import com.nutrisport.shared.SurfaceLighter
import com.nutrisport.shared.TextPrimary
import com.nutrisport.shared.TextSecondary
import com.nutrisport.shared.VoidCallback
import com.nutrisport.shared.body
import com.nutrisport.shared.display

@Composable
fun Drawer(
    isAdmin: Boolean,
    onProfileClick: VoidCallback? = null,
    onContactUsClick: VoidCallback? = null,
    onBlogClick: VoidCallback? = null,
    onLocationsClick: VoidCallback? = null,
    onSignOutClick: VoidCallback? = null,
    onAdminPanelClick: VoidCallback? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(50.dp, Alignment.Top),
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceLighter)
            .padding(all = 12.dp),
    ) {
        DrawerHeader()
        DrawerBody(
            isAdmin = isAdmin,
            onProfileClick = onProfileClick,
            onContactUsClick = onContactUsClick,
            onBlogClick = onBlogClick,
            onLocationsClick = onLocationsClick,
            onSignOutClick = onSignOutClick,
            onAdminPanelClick = onAdminPanelClick,
        )
    }
}

@Composable
private fun DrawerHeader() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Nutrisport",
            fontFamily = display(),
            fontSize = FontSize.ExtraLarge,
            lineHeight = 0.8.em,
            color = TextSecondary,
        )
        Text(
            text = "Healthy Lifestyle",
            fontFamily = body(),
            fontSize = FontSize.Regular,
            color = TextPrimary,
        )
    }
}

@Composable
private fun DrawerBody(
    isAdmin: Boolean,
    onProfileClick: VoidCallback? = null,
    onContactUsClick: VoidCallback? = null,
    onBlogClick: VoidCallback? = null,
    onLocationsClick: VoidCallback? = null,
    onSignOutClick: VoidCallback? = null,
    onAdminPanelClick: VoidCallback? = null,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        DrawerItems(
            onProfileClick = onProfileClick,
            onContactUsClick = onContactUsClick,
            onBlogClick = onBlogClick,
            onLocationsClick = onLocationsClick,
            onSignOutClick = onSignOutClick,
        )
        DrawerBottomItem(
            isAdmin = isAdmin,
            onAdminPanelClick = onAdminPanelClick,
        )
    }
}


@Composable
private fun DrawerItems(
    onProfileClick: VoidCallback? = null,
    onContactUsClick: VoidCallback? = null,
    onBlogClick: VoidCallback? = null,
    onLocationsClick: VoidCallback? = null,
    onSignOutClick: VoidCallback? = null,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = 12.dp)
    ) {
        DrawerItem.entries.take(5).forEach { item ->
            DrawerItemCard(
                drawerItem = item,
                onClick = when (item) {
                    DrawerItem.Profile -> onProfileClick
                    DrawerItem.Contact -> onContactUsClick
                    DrawerItem.Blog -> onBlogClick
                    DrawerItem.Locations -> onLocationsClick
                    DrawerItem.SignOut -> onSignOutClick
                    else -> null
                }
            )
        }
    }
}

@Composable
private fun DrawerBottomItem(
    isAdmin: Boolean,
    onAdminPanelClick: VoidCallback? = null,
) {
    AnimatedContent(isAdmin) { admin ->
        if (admin) DrawerItemCard(
            drawerItem = DrawerItem.AdminPanel,
            onClick = onAdminPanelClick
        )
    }
}
