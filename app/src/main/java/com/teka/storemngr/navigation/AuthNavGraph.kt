package com.teka.storemngr.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.teka.storemngr.presentation.auth_screens.login.LoginScreen
import com.teka.storemngr.presentation.auth_screens.sign_up.SignupScreen

fun NavGraphBuilder.authNavGraph(
    navController: NavHostController
){

    navigation(
        startDestination = AppScreens.LoginScreen.route,
        route = AUTH_GRAPH_ROUTE
    ) {
        composable(
            route = AppScreens.LoginScreen.route,
            enterTransition = ScreenTransitions.enterTransition,
            exitTransition = ScreenTransitions.exitTransition,
            popEnterTransition = ScreenTransitions.popEnterTransition,
            popExitTransition = ScreenTransitions.popExitTransition,
            content = {
                LoginScreen(
                    navigator = navController
                )
            }
        )

        composable(
            route = "signup_screen",
            enterTransition = ScreenTransitions.enterTransition,
            exitTransition = ScreenTransitions.exitTransition,
            popEnterTransition = ScreenTransitions.popEnterTransition,
            popExitTransition = ScreenTransitions.popExitTransition
        ) {
            SignupScreen(navigator = navController)
        }

    }
}