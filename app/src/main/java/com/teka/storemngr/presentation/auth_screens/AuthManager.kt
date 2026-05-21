package com.teka.storemngr.presentation.auth_screens

import android.content.Context
import com.teka.storemngr.data_layer.DataStoreRepository
import com.teka.storemngr.data_layer.network.NetworkMonitor
import com.teka.storemngr.navigation.AUTH_GRAPH_ROUTE
import com.teka.storemngr.navigation.To_MAIN_GRAPH_ROUTE
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.ExperimentalTime

/**
 * Singleton manager for authentication state across the app
 * This replaces AuthViewModel since auth state should persist beyond single screen lifecycle
 */
@Singleton
class AuthManager @Inject constructor(
    private val dataStoreRepository: DataStoreRepository,
    @ApplicationContext val applicationContext: Context,
    private val supabase: SupabaseClient,
    private val networkMonitor: NetworkMonitor
) {
    // Use application scope instead of viewModelScope
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private var _startDestination = MutableStateFlow<String?>(null)
    val startDestination: StateFlow<String?> = _startDestination

    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    private val _authState = MutableStateFlow<AuthState>(AuthState.Initial)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _isOnline = MutableStateFlow(false)
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val _offlineMode = MutableStateFlow(false)
    val offlineMode: StateFlow<Boolean> = _offlineMode.asStateFlow()

    init {
        // Monitor network connectivity in background
        scope.launch {
            monitorNetworkStatus()
        }

        // Determine start destination
        scope.launch {
            determineStartDestination()
        }
    }

    /**
     * Monitor network status changes
     */
    private suspend fun monitorNetworkStatus() {
        networkMonitor.isOnline.collectLatest { online ->
            _isOnline.value = online
            Timber.tag("AuthManager").i("Network status: ${if (online) "Online" else "Offline"}")

            if (online && _authState.value == AuthState.OfflineMode) {
                // Network restored, try to sync
                syncWhenOnline()
            }
        }
    }

    /**
     * Determine start destination based on auth status and network availability
     */
    private suspend fun determineStartDestination() {
        val isOnline = networkMonitor.isCurrentlyOnline()
        _isOnline.value = isOnline

        if (isOnline) {
            // Set initial destination based on current session
            val currentUser = supabase.auth.currentUserOrNull()
            _startDestination.value = if (currentUser != null) {
                _authState.value = AuthState.Authenticated
                To_MAIN_GRAPH_ROUTE
            } else {
                _authState.value = AuthState.Unauthenticated
                AUTH_GRAPH_ROUTE
            }
            _isLoading.value = false

            // Start monitoring session changes in background
            scope.launch {
                updateStartDestination()
            }
        } else {
            // Offline: Check local data
            handleOfflineStart()
        }
    }


    /**
     * Handle app start when offline
     */
    private suspend fun handleOfflineStart() {
        try {
            // Check if we have saved user data locally
            val userDetails = dataStoreRepository.getSupabaseUserDetails().first()
            val isLoggedIn = dataStoreRepository.readLoggedInState().first()

            if (userDetails != null && isLoggedIn) {
                // User was previously logged in, allow offline access
                _authState.value = AuthState.OfflineMode
                _offlineMode.value = true
                _startDestination.value = To_MAIN_GRAPH_ROUTE

                Timber.tag("AuthManager").i("Starting in offline mode for user: ${userDetails.email}")
            } else {
                // No saved user, require online login
                _authState.value = AuthState.RequiresOnlineAuth
                _startDestination.value = AUTH_GRAPH_ROUTE

                Timber.tag("AuthManager").i("No saved user found, login required")
            }
        } catch (e: Exception) {
            Timber.tag("AuthManager").e("Error handling offline start: ${e.message}")
            _authState.value = AuthState.RequiresOnlineAuth
            _startDestination.value = AUTH_GRAPH_ROUTE
        } finally {
            _isLoading.value = false
        }
    }

    /**
     * Sync data when network comes back online
     */
    private suspend fun syncWhenOnline() {
        try {
            val currentUser = supabase.auth.currentUserOrNull()

            if (currentUser != null) {
                // Session is still valid, update user details
                saveUserDetailsAfterLogin()
                _authState.value = AuthState.Authenticated
                _offlineMode.value = false

                Timber.tag("AuthManager").i("Synced with server, session valid")
            } else {
                // Session expired, need to re-authenticate
                _authState.value = AuthState.SessionExpired
                _startDestination.value = AUTH_GRAPH_ROUTE

                Timber.tag("AuthManager").w("Session expired, re-authentication required")
            }
        } catch (e: Exception) {
            Timber.tag("AuthManager").e("Error syncing when online: ${e.message}")
            // Continue in offline mode if sync fails
            _authState.value = AuthState.OfflineMode
        }
    }

    /**
     * Save user details after successful login
     */
    @OptIn(ExperimentalTime::class)
    fun saveUserDetailsAfterLogin() {
        scope.launch {
            try {
                val user = supabase.auth.currentUserOrNull()

                if (user != null) {
                    dataStoreRepository.saveSupabaseUserDetails(
                        userId = user.id,
                        email = user.email,
                        phone = user.phone,
                        userName = user.userMetadata?.get("name")?.toString(),
                        createdAt = user.createdAt.toString()
                    )

                    dataStoreRepository.saveLoggedInState(true)

                    Timber.tag("AuthManager").i("User details saved for: ${user.email}")
                } else {
                    Timber.tag("AuthManager").w("No user found to save details")
                }
            } catch (e: Exception) {
                Timber.tag("AuthManager").e("Error saving user details: ${e.message}")
            }
        }
    }

    /**
     * Logout user and clear all session data
     */
    fun logout() {
        scope.launch {
            _authState.value = AuthState.LoggingOut

            try {
                if (_isOnline.value) {
                    // Online: Sign out from Supabase
                    supabase.auth.signOut()
                    Timber.tag("AuthManager").i("Signed out from Supabase")
                } else {
                    // Offline: Just clear local data
                    Timber.tag("AuthManager").i("Offline logout - clearing local data only")
                }

                // Clear all local data
                clearAllUserData()

                // Update state
                _authState.value = AuthState.LoggedOut
                _offlineMode.value = false
                _startDestination.value = AUTH_GRAPH_ROUTE

                Timber.tag("AuthManager").i("Logout successful")
            } catch (e: Exception) {
                Timber.tag("AuthManager").e("Error during logout: ${e.message}")

                // Even if logout fails, clear local data
                clearAllUserData()
                _authState.value = AuthState.LoggedOut
                _offlineMode.value = false
                _startDestination.value = AUTH_GRAPH_ROUTE
            }
        }
    }

    /**
     * Check and restore existing session on app start
     */
    @OptIn(ExperimentalTime::class)
    fun checkExistingSession() {
        scope.launch {
            val isOnline = networkMonitor.isCurrentlyOnline()

            if (!isOnline) {
                handleOfflineStart()
                return@launch
            }

            try {
                val currentUser = supabase.auth.currentUserOrNull()

                if (currentUser != null) {
                    // User has valid session, update local data
                    dataStoreRepository.saveSupabaseUserDetails(
                        userId = currentUser.id,
                        email = currentUser.email,
                        phone = currentUser.phone,
                        userName = currentUser.userMetadata?.get("name")?.toString(),
                        createdAt = currentUser.createdAt.toString()
                    )

                    dataStoreRepository.saveLoggedInState(true)
                    _authState.value = AuthState.Authenticated

                    Timber.tag("AuthManager").i("Existing session restored for: ${currentUser.email}")
                } else {
                    // No valid session
                    dataStoreRepository.saveLoggedInState(false)
                    _authState.value = AuthState.Unauthenticated

                    Timber.tag("AuthManager").i("No existing session found")
                }
            } catch (e: Exception) {
                Timber.tag("AuthManager").e("Error checking session: ${e.message}")
                _authState.value = AuthState.Unauthenticated
            }
        }
    }

    /**
     * Clear all user data from DataStore
     */
    private suspend fun clearAllUserData() {
        try {
            dataStoreRepository.clearSupabaseUserDetails()
            dataStoreRepository.clearUserData()
            dataStoreRepository.saveLoggedInState(false)

            Timber.tag("AuthManager").i("All user data cleared")
        } catch (e: Exception) {
            Timber.tag("AuthManager").e("Error clearing user data: ${e.message}")
        }
    }

    /**
     * Monitor Supabase session status changes (only when online)
     */
    private suspend fun updateStartDestination() {
        supabase.auth.sessionStatus.collectLatest { status ->
            when (status) {
                is SessionStatus.Authenticated -> {
                    _startDestination.value = To_MAIN_GRAPH_ROUTE
                    _authState.value = AuthState.Authenticated
                    _offlineMode.value = false

                    // Ensure user details are saved
                    saveUserDetailsAfterLogin()
                }

                is SessionStatus.NotAuthenticated -> {
                    _startDestination.value = AUTH_GRAPH_ROUTE
                    _authState.value = AuthState.Unauthenticated
                    _offlineMode.value = false
                }

                SessionStatus.Initializing -> {
                    _authState.value = AuthState.Initial
                }

                is SessionStatus.RefreshFailure -> {
                    Timber.tag("AuthManager").w("Session refresh failed: ${status.cause}")

                    // Try one more refresh attempt before giving up
                    if (_isOnline.value) {
                        scope.launch {
                            try {
                                supabase.auth.refreshCurrentSession()
                                Timber.tag("AuthManager").i("Manual refresh succeeded")
                            } catch (e: Exception) {
                                // Now clear and require re-auth
                                _authState.value = AuthState.SessionExpired
                                clearAllUserData()
                                _startDestination.value = AUTH_GRAPH_ROUTE
                            }
                        }
                    } else {
                        // Offline - switch to offline mode instead of logging out
                        _authState.value = AuthState.OfflineMode
                        _offlineMode.value = true
                    }
                }
            }
            _isLoading.value = false
        }
    }

    /**
     * Get current user details from DataStore
     */
    fun getCurrentUserDetails() = dataStoreRepository.getSupabaseUserDetails()

    /**
     * Force refresh session when coming back online
     */
    fun refreshSession() {
        if (!_isOnline.value) {
            Timber.tag("AuthManager").w("Cannot refresh session while offline")
            return
        }

        scope.launch {
            try {
                // Force refresh the session
                supabase.auth.refreshCurrentSession()
                saveUserDetailsAfterLogin()
                _authState.value = AuthState.Authenticated
                _offlineMode.value = false

                Timber.tag("AuthManager").i("Session refreshed successfully")
            } catch (e: Exception) {
                Timber.tag("AuthManager").e("Failed to refresh session: ${e.message}")
            }
        }
    }
}

/**
 * Sealed class representing authentication states
 */
sealed class AuthState {
    object Initial : AuthState()
    object Authenticated : AuthState()
    object Unauthenticated : AuthState()
    object LoggingOut : AuthState()
    object LoggedOut : AuthState()
    object SessionExpired : AuthState()
    object OfflineMode : AuthState()
    object RequiresOnlineAuth : AuthState()
}