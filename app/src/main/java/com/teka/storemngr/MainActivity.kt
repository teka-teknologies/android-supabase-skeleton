package com.teka.storemngr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.teka.storemngr.data_layer.DataStoreRepository
import com.teka.storemngr.navigation.RootNavGraph
import com.teka.storemngr.presentation.auth_screens.AuthManager
import com.teka.storemngr.presentation.auth_screens.AuthState
import com.teka.storemngr.utils.composition_locals.DialogController
import com.teka.storemngr.utils.composition_locals.LocalAuthManager
import com.teka.storemngr.utils.composition_locals.LocalDialogController
import com.teka.storemngr.ui.theme.StoreMngrTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // ✅ Inject AuthManager instead of using viewModels
    @Inject
    lateinit var authManager: AuthManager

    private lateinit var dataStoreRepository: DataStoreRepository
    private val dialogController = DialogController()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        dataStoreRepository = DataStoreRepository(context = applicationContext)

        val splashScreen = installSplashScreen()
        Timber.tag("MainActivity").d("AuthManager initialized: ${::authManager.isInitialized}")


        lifecycleScope.launch {
            authManager.startDestination.collect { destination ->
                Timber.tag("MainActivity").d("Start destination changed: $destination")
            }
        }

        setContent {
            CompositionLocalProvider(
                LocalAuthManager provides authManager,
                LocalDialogController provides dialogController,
            ) {
                StoreMngrTheme {
                   MainActivityContent(
                        authManager = authManager,
                        splashScreen = splashScreen
                    )
                }
            }
        }
    }
}

@Composable
fun MainActivityContent(
    authManager: AuthManager,
    splashScreen: androidx.core.splashscreen.SplashScreen
) {
    val startDestination by authManager.startDestination.collectAsState()
    val isLoading by authManager.isLoading.collectAsState()
    val isOnline by authManager.isOnline.collectAsState()
    val offlineMode by authManager.offlineMode.collectAsState()
    val authState by authManager.authState.collectAsState()

    // Keep splash screen visible while loading
    splashScreen.setKeepOnScreenCondition { startDestination.isNullOrEmpty() }

    Box(modifier = Modifier.fillMaxSize()) {
        // Main content
        startDestination?.let { destination ->
            RootNavGraph(
                navController = rememberNavController(),
                startDestination = destination,
            )
        }

        // Network status indicators
        NetworkStatusBanner(
            isOnline = isOnline,
            offlineMode = offlineMode,
            authState = authState,
            onRefresh = { authManager.refreshSession() }
        )

        // Offline mode indicator when authenticated in offline mode
        if (offlineMode && authState == AuthState.OfflineMode) {
            OfflineModeIndicator(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 40.dp)
            )
        }

        // Requires online authentication message
        if (authState == AuthState.RequiresOnlineAuth) {
            RequiresOnlineDialog()
        }
    }
}


@Composable
fun NetworkStatusBanner(
    isOnline: Boolean,
    offlineMode: Boolean,
    authState: AuthState,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Show banner when offline or when session needs refresh
    if (!isOnline) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .padding(8.dp),
            color = MaterialTheme.colorScheme.errorContainer,
            shape = MaterialTheme.shapes.small
        ) {
            Row(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudOff,
                        contentDescription = "Offline",
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (offlineMode) {
                            "You're offline - Limited functionality"
                        } else {
                            "No internet connection"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
    } else if (authState == AuthState.SessionExpired) {
        // Show when session expired and network is back
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .padding(8.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer,
            shape = MaterialTheme.shapes.small
        ) {
            Row(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Session expired. Please login again.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}


@Composable
fun OfflineModeIndicator(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.small,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.CloudOff,
                contentDescription = "Offline Mode",
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Offline Mode",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}


@Composable
fun RequiresOnlineDialog() {
    AlertDialog(
        onDismissRequest = { /* Cannot dismiss */ },
        icon = {
            Icon(
                imageVector = Icons.Default.CloudOff,
                contentDescription = null,
                modifier = Modifier.size(48.dp)
            )
        },
        title = {
            Text("Internet Connection Required")
        },
        text = {
            Text(
                "You need to be online to log in for the first time. " +
                        "Please check your internet connection and try again."
            )
        },
        confirmButton = {
            // No confirm button - user must connect to internet
        }
    )
}

