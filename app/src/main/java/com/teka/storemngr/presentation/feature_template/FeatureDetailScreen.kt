package com.teka.storemngr.presentation.feature_template

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.teka.storemngr.utils.ui_components.StoreMngrTopAppBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeatureDetailScreen(
    itemId: String,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            StoreMngrTopAppBar(
                title = "Detail Screen",
                subtitle = "Item ID: $itemId",
                onNavigateBack = onNavigateBack
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "Viewing details for ID:")
                Text(
                    text = itemId,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(onClick = onNavigateBack) {
                    Text("Go Back")
                }
            }
        }
    }
}
