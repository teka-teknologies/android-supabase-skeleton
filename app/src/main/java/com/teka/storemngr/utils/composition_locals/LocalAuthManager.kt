package com.teka.storemngr.utils.composition_locals
import androidx.compose.runtime.staticCompositionLocalOf
import com.teka.storemngr.presentation.auth_screens.AuthManager

val LocalAuthManager = staticCompositionLocalOf<AuthManager> {
    error("No AuthManager provided")
}