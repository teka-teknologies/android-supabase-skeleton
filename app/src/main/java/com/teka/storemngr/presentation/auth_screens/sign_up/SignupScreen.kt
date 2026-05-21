package com.teka.storemngr.presentation.auth_screens.sign_up

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

@Composable
fun SignupScreen(
    navigator: NavHostController
) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "Signup Screen Placeholder")
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { navigator.popBackStack() }) {
                Text("Back to Login")
            }
        }
    }
}
