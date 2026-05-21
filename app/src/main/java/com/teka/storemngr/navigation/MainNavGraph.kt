package com.teka.storemngr.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.teka.storemngr.presentation.feature_template.FeatureDetailScreen
import com.teka.storemngr.presentation.feature_template.FeatureScreen
import com.teka.storemngr.presentation.settings.SettingsScreen

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainNavGraph(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = AppScreens.FeatureTemplateScreen.route,
        route = MAIN_GRAPH_ROUTE,
        modifier = modifier
    ) {
        composable(
            route = AppScreens.FeatureTemplateScreen.route,
            enterTransition = ScreenTransitions.enterTransition,
            exitTransition = ScreenTransitions.exitTransition,
            popEnterTransition = ScreenTransitions.popEnterTransition,
            popExitTransition = ScreenTransitions.popExitTransition,
        ) {
            FeatureScreen(
                onNavigateToSettings = {
                    navController.navigate(AppScreens.SettingsScreen.route)
                },
                onItemClick = { itemId ->
                    navController.navigate(AppScreens.FeatureDetailScreen.createRoute(itemId))
                }
            )
        }

        composable(
            route = AppScreens.FeatureDetailScreen.route,
            arguments = listOf(navArgument("itemId") { type = NavType.StringType }),
            enterTransition = ScreenTransitions.enterTransition,
            exitTransition = ScreenTransitions.exitTransition,
            popEnterTransition = ScreenTransitions.popEnterTransition,
            popExitTransition = ScreenTransitions.popExitTransition,
        ) { backStackEntry ->
            val itemId = backStackEntry.arguments?.getString("itemId") ?: ""
            FeatureDetailScreen(
                itemId = itemId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = AppScreens.SettingsScreen.route,
            enterTransition = ScreenTransitions.enterTransition,
            exitTransition = ScreenTransitions.exitTransition,
            popEnterTransition = ScreenTransitions.popEnterTransition,
            popExitTransition = ScreenTransitions.popExitTransition,
        ) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}