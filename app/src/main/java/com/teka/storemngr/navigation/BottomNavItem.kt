package com.teka.storemngr.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    object FeatureTemplate : BottomNavItem(
        route = AppScreens.FeatureTemplateScreen.route,
        title = "Feature",
        selectedIcon = Icons.Filled.Star,
        unselectedIcon = Icons.Outlined.Star
    )

    companion object {
        val items = listOf(FeatureTemplate)
    }
}
