package com.teka.storemngr.navigation

const val ROOT_GRAPH_ROUTE = "root_graph_route"
const val AUTH_GRAPH_ROUTE = "auth_graph_route"
const val MAIN_GRAPH_ROUTE = "main_graph_route"
const val To_MAIN_GRAPH_ROUTE = "to_main_graph_route"

sealed class AppScreens(val route: String, val title: String? = null) {

    // Auth screens
    object LoginScreen : AppScreens(route = "login_screen")
    object SignUpScreen : AppScreens(route = "signup_screen")

    // Feature Template
    object FeatureTemplateScreen : AppScreens(route = "feature_template_screen")
    object FeatureDetailScreen : AppScreens(route = "feature_detail_screen/{itemId}") {
        fun createRoute(itemId: String) = "feature_detail_screen/$itemId"
    }

    // Settings
    object SettingsScreen : AppScreens(route = "settings_screen")
}