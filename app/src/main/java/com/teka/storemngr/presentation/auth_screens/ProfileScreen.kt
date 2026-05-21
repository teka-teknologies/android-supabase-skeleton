package com.teka.adventisttunesandroid.presentation.auth_screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.teka.storemngr.navigation.AUTH_GRAPH_ROUTE
import com.teka.storemngr.presentation.auth_screens.AuthManager
import com.teka.storemngr.presentation.auth_screens.AuthState

// ✅ Helper composable to get AuthManager from CompositionLocal or pass directly
// Option 1: If you set up LocalAuthManager CompositionLocal
// val LocalAuthManager = staticCompositionLocalOf<AuthManager> { error("No AuthManager") }

// Option 2: Pass AuthManager as parameter (recommended for clarity)


// Example 1: Logout from Profile Screen
@Composable
fun ProfileScreen(
    authManager: AuthManager // ✅ Pass AuthManager as parameter
) {
    val authState by authManager.authState.collectAsState()

    Column {
        Text("Profile")

        Button(
            onClick = { authManager.logout() },
            enabled = authState !is AuthState.LoggingOut
        ) {
            if (authState is AuthState.LoggingOut) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp))
            } else {
                Text("Logout")
            }
        }
    }
}


// Example 2: Logout from Settings Screen
@Composable
fun SettingsScreen(
    authManager: AuthManager
) {
    val context = LocalContext.current

    Column {
        Text("Settings")

        ListItem(
            headlineContent = { Text("Logout") },
            leadingContent = {
                Icon(Icons.Default.ExitToApp, contentDescription = null)
            },
            modifier = Modifier.clickable {
                // Show confirmation dialog
                authManager.logout()
            }
        )
    }
}


// Example 3: Logout with Confirmation Dialog
@Composable
fun LogoutButton(
    authManager: AuthManager
) {
    val context = LocalContext.current
    var showDialog by remember { mutableStateOf(false) }
    val authState by authManager.authState.collectAsState()

    Button(onClick = { showDialog = true }) {
        Text("Logout")
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Confirm Logout") },
            text = { Text("Are you sure you want to logout?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        authManager.logout()
                        showDialog = false
                    }
                ) {
                    Text("Yes, Logout")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Listen to auth state changes
    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.LoggedOut -> {
                // Navigate to login screen (handled by AuthManager)
                Toast.makeText(context, "Logged out successfully", Toast.LENGTH_SHORT).show()
            }
            is AuthState.SessionExpired -> {
                Toast.makeText(context, "Session expired. Please login again", Toast.LENGTH_SHORT).show()
            }
            else -> {}
        }
    }
}


// Example 4: Automatic logout on session expiry
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    authManager: AuthManager,
    navController: NavHostController
) {
    val authState by authManager.authState.collectAsState()
    val startDestination by authManager.startDestination.collectAsState()

    // Monitor auth state changes
    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.SessionExpired -> {
                // Automatically navigate to login
                navController.navigate(AUTH_GRAPH_ROUTE) {
                    popUpTo(0) { inclusive = true }
                }
            }
            is AuthState.LoggedOut -> {
                navController.navigate(AUTH_GRAPH_ROUTE) {
                    popUpTo(0) { inclusive = true }
                }
            }
            else -> {}
        }
    }

    // Your main content
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My App") },
                actions = {
                    IconButton(onClick = { authManager.logout() }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Logout")
                    }
                }
            )
        }
    ) { padding ->
        // Content
    }
}


// Example 5: Display current user info
@Composable
fun UserInfoCard(
    authManager: AuthManager
) {
    val userDetails by authManager.getCurrentUserDetails().collectAsState(initial = null)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            userDetails?.let { user ->
                Text(
                    text = user.email ?: "No email",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "User ID: ${user.userId}",
                    style = MaterialTheme.typography.bodySmall
                )
                user.phone?.let {
                    Text(
                        text = "Phone: $it",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = { authManager.logout() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Logout")
                }
            } ?: run {
                CircularProgressIndicator()
            }
        }
    }
}


// Example 6: Check session on app start (in MainActivity or main composable)
@Composable
fun AppRoot(
    authManager: AuthManager
) {
    val isLoading by authManager.isLoading.collectAsState()
    val startDestination by authManager.startDestination.collectAsState()

    LaunchedEffect(Unit) {
        // Check if user has existing session
        authManager.checkExistingSession()
    }

    if (isLoading || startDestination == null) {
        // Show splash screen
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        // Navigate to appropriate screen
        NavHost(
            navController = rememberNavController(),
            startDestination = startDestination!!
        ) {
            // Your navigation setup
        }
    }
}