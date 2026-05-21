package com.teka.storemngr.presentation.feature_template

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.teka.storemngr.ui.theme.ClimateGreen
import com.teka.storemngr.utils.ui_components.StoreMngrTopAppBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeatureScreen(
    viewModel: FeatureViewModel = hiltViewModel(),
    onNavigateToSettings: () -> Unit = {},
    onItemClick: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            StoreMngrTopAppBar(
                title = "Feature Template",
                subtitle = "Starting Point",
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Settings",
                            tint = ClimateGreen
                        )
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(color = ClimateGreen)
                }
                uiState.errorType is FeatureErrorType.NoInternet -> {
                    Text("No Internet Connection")
                }
                else -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Welcome to the Feature Template!",
                            modifier = Modifier.clickable { onItemClick("SAMPLE_ID_123") },
                            color = ClimateGreen
                        )
                        Text(
                            text = "(Click the text above to test dynamic routing)",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { viewModel.loadData() },
                            colors = ButtonDefaults.buttonColors(containerColor = ClimateGreen)
                        ) {
                            Text("Reload Data")
                        }
                    }
                }
            }
        }
    }
}
