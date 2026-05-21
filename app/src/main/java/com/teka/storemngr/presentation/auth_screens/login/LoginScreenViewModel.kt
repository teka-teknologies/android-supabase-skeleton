package com.teka.storemngr.presentation.auth_screens.login

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teka.storemngr.data_layer.DataStoreRepository
import com.teka.storemngr.presentation.auth_screens.AuthManager // Import AuthManager instead
import com.teka.adventisttunesandroid.presentation.auth_screens.GoogleSignInHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import timber.log.Timber
import javax.inject.Inject
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email


import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.tasks.Task
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.IDToken

data class LoginFormUiState(
    var role: String? = null,
    var email: String? = null,
    var password: String? = null,
    val isSavingFormData: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val roleError: String? = null
)

data class LoginState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val isGoogleSignInLoading: Boolean = false, // Separate loading state for Google
    val googleSignInStep: GoogleSignInStep = GoogleSignInStep.Idle // Track sign-in steps

)

// Track Google Sign-In progress
enum class GoogleSignInStep {
    Idle,
    OpeningDialog,
    WaitingForSelection,
    ProcessingToken,
    Authenticating
}


@HiltViewModel
class LoginScreenViewModel @Inject constructor(
    private val appContext: Context,
    private val dataStoreRepository: DataStoreRepository,
    private val supabase: SupabaseClient,
    private val authManager: AuthManager // ✅ Inject AuthManager (Singleton) instead of ViewModel
) : ViewModel() {

    // UI state holder
    private val _loginFormUiState = MutableStateFlow(LoginFormUiState())
    val loginFormUiState: StateFlow<LoginFormUiState> = _loginFormUiState

    private val _fieldErrors = MutableStateFlow<Map<String, String>>(emptyMap())
    val fieldErrors: StateFlow<Map<String, String>> = _fieldErrors

    private val _loginState = mutableStateOf(LoginState())
    val loginState: State<LoginState> = _loginState

    private val _baseUrl = MutableStateFlow<String>("")
    val baseUrl: StateFlow<String> = _baseUrl

    init {
        clearAllFieldErrors()
    }


    /**
     * User sign in with email and password
     */
    fun userSignIn() {
        _loginState.value = loginState.value.copy(isLoading = true)

        viewModelScope.launch {
            try {
                // Perform sign in
                supabase.auth.signInWith(Email) {
                    email = loginFormUiState.value.email.toString()
                    password = loginFormUiState.value.password.toString()
                }

                // Get the current user
                val user = supabase.auth.currentUserOrNull()

                if (user != null) {
                    // ✅ Use AuthManager to save user details centrally
                    authManager.saveUserDetailsAfterLogin()

                    // Update UI state
                    _loginState.value = loginState.value.copy(
                        isLoading = false,
                        isLoggedIn = true
                    )

                    updateUiState { copy(successMessage = "Login Successful") }

                    Timber.tag("LoginVM").i("Login successful for user: ${user.email}")

                    // Navigation will be handled by AuthManager's session status listener
                } else {
                    updateUiState { copy(errorMessage = "Login Failed: No user found") }
                    _loginState.value = loginState.value.copy(isLoading = false)
                }

            } catch (e: Exception) {
                updateUiState { copy(errorMessage = "Login Failed: ${e.message}") }
                Timber.tag("LoginVM").e("Login failed: ${e.localizedMessage}")
                _loginState.value = loginState.value.copy(isLoading = false)
            }
        }
    }


    /**
     * Validate form fields and submit if valid
     */
    fun validateAndSubmitSimple(vararg fieldValidators: Pair<String?, (String) -> String?>): Boolean {
        val fieldNames = listOf("email", "password", "role")
        val newErrors = mutableMapOf<String, String>()
        val errorMessages = mutableListOf<String>()

        fieldValidators.forEachIndexed { index, (value, validator) ->
            val error = validator(value ?: "")
            if (error != null) {
                errorMessages.add(error)
                if (index < fieldNames.size) {
                    newErrors[fieldNames[index]] = error
                }
            }
        }

        _fieldErrors.value = newErrors

        return if (errorMessages.isEmpty()) {
            userSignIn()
            true
        } else {
            updateUiState { copy(errorMessage = errorMessages.first()) }
            false
        }
    }


    /**
     * Update UI state
     */
    fun updateUiState(update: LoginFormUiState.() -> LoginFormUiState) {
        _loginFormUiState.update { it.update() }
    }

    /**
     * Clear error message
     */
    fun clearError() {
        updateUiState { copy(errorMessage = null) }
    }

    /**
     * Clear success message
     */
    fun clearSuccess() {
        updateUiState { copy(successMessage = null) }
    }

    /**
     * Clear specific field error
     */
    fun clearFieldError(fieldName: String) {
        _fieldErrors.value = _fieldErrors.value.toMutableMap().apply {
            remove(fieldName)
        }
    }

    /**
     * Clear all field errors
     */
    fun clearAllFieldErrors() {
        _fieldErrors.value = emptyMap()
    }


    private val googleSignInHelper = GoogleSignInHelper(appContext)

    fun getGoogleSignInIntent(): Intent {
        // Show that we're opening the dialog
        _loginState.value = loginState.value.copy(
            isGoogleSignInLoading = true,
            googleSignInStep = GoogleSignInStep.OpeningDialog
        )
        return googleSignInHelper.getSignInIntent()
    }

    // Call this when the Google Sign-In dialog is displayed
    fun onGoogleDialogShown() {
        _loginState.value = loginState.value.copy(
            googleSignInStep = GoogleSignInStep.WaitingForSelection
        )
    }

    // Call this if user cancels
    fun onGoogleSignInCancelled() {
        _loginState.value = loginState.value.copy(
            isGoogleSignInLoading = false,
            googleSignInStep = GoogleSignInStep.Idle
        )
        updateUiState { copy(errorMessage = null) } // Don't show error for cancellation
    }

    /**
     * Handle Google Sign-In result and authenticate with Supabase
     */
    fun handleGoogleSignInResult(task: Task<GoogleSignInAccount>) {
        // Update step to show we're processing
        _loginState.value = loginState.value.copy(
            googleSignInStep = GoogleSignInStep.ProcessingToken
        )
        viewModelScope.launch {
            try {
                val account = googleSignInHelper.handleSignInResult(task)

                if (account != null) {
                    val idToken = account.idToken

                    if (idToken != null) {
                        // Update step to show we're authenticating
                        _loginState.value = loginState.value.copy(
                            googleSignInStep = GoogleSignInStep.Authenticating
                        )

                        // Sign in to Supabase with Google ID token
                        supabase.auth.signInWith(IDToken) {
                            this.idToken = idToken
                            provider = Google
                        }

                        val user = supabase.auth.currentUserOrNull()

                        if (user != null) {
                            authManager.saveUserDetailsAfterLogin()

                            _loginState.value = loginState.value.copy(
                                isLoading = false,
                                isLoggedIn = true
                            )

                            updateUiState { copy(successMessage = "Login Successful") }
                            Timber.tag("LoginVM").i("Google login successful for user: ${user.email}")
                        } else {
                            updateUiState { copy(errorMessage = "Login Failed: No user found") }
                            _loginState.value = loginState.value.copy(isLoading = false)
                        }
                    } else {
                        updateUiState { copy(errorMessage = "Google Login Failed: No ID token") }
                        _loginState.value = loginState.value.copy(isLoading = false)
                    }
                } else {
                    updateUiState { copy(errorMessage = "Google Login Failed") }
                    _loginState.value = loginState.value.copy(isLoading = false)
                }

            } catch (e: Exception) {
                updateUiState { copy(errorMessage = "Google Login Failed: ${e.message}") }
                Timber.tag("LoginVM").e("Google login failed: ${e.localizedMessage}")
                _loginState.value = loginState.value.copy(isLoading = false)
            }
        }
    }

}