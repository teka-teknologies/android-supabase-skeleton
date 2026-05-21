package com.teka.storemngr.presentation.auth_screens.login

import android.app.Activity
import android.util.Patterns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.teka.storemngr.ui.theme.quicksand
import com.teka.storemngr.ui.theme.rajdhani
import com.teka.storemngr.utils.ui_components.CustomSnackbarHost
import com.teka.storemngr.utils.ui_components.HandleSnackbarMessages
import com.teka.storemngr.utils.ui_components.SnackbarManagerWithEncoding
import com.teka.storemngr.utils.composition_locals.LocalDialogController
import com.teka.storemngr.utils.ui_components.CustomInputTextField2
import com.teka.storemngr.utils.ui_components.InputDialogWidget
import kotlinx.coroutines.delay
import timber.log.Timber
import com.teka.storemngr.R

@OptIn(ExperimentalComposeUiApi::class, ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    navigator: NavHostController,
    viewModel: LoginScreenViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val uiState by viewModel.loginFormUiState.collectAsState()
    val fieldErrors by viewModel.fieldErrors.collectAsState()

    val baseUrl = viewModel.baseUrl.collectAsState()
    val loginState = viewModel.loginState.value
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val dialogController = LocalDialogController.current
    val scrollState = rememberScrollState()

    var isPasswordOpen by remember { mutableStateOf(false) }
    var isDemoMenuExpanded by remember { mutableStateOf(false) }

    val hostState = remember { SnackbarHostState() }
    val haptic = LocalHapticFeedback.current
    val snackbarManager = remember {
        SnackbarManagerWithEncoding(
            hostState = hostState,
            haptic = haptic
        )
    }

    HandleSnackbarMessages(
        snackbarManager = snackbarManager,
        errorMessage = uiState.errorMessage,
        successMessage = uiState.successMessage,
        onClearError = { viewModel.clearError() },
        onClearSuccess = { viewModel.clearSuccess() }
    )

    if (dialogController.showDialog.value) {
        InputDialogWidget(
            title = "Change link",
            label = "enter link: ",
            initialValue = baseUrl.value,
            onSubmit = { inputUrl ->
                Timber.d("User input: $inputUrl")
                dialogController.triggerDialog(false)
            },
            onDismiss = {
                dialogController.triggerDialog(false)
            }
        )
    }

    //screen validators
    val emailValidator: (String) -> String? = { value ->
        when {
            value.isBlank() -> "Email is required"
            !Patterns.EMAIL_ADDRESS.matcher(value).matches() -> "Please enter a valid email address"
            else -> {
                viewModel.clearFieldError("email")
                null
            }
        }
    }
    val passwordValidator: (String) -> String? = { value ->
        when {
            value.isBlank() -> "Password is required"
            value.length < 4 -> "Password must be at least 4 characters"
            else -> {
                viewModel.clearFieldError("password")
                null
            }
        }
    }


    val googleSignInLauncher2 = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            viewModel.handleGoogleSignInResult(task)
        } else {
            viewModel.updateUiState { copy(errorMessage = "Google Sign-In cancelled") }
        }
    }

    // Update the googleSignInLauncher to handle cancellation
    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            viewModel.handleGoogleSignInResult(task)
        } else {
            // User cancelled
            viewModel.onGoogleSignInCancelled()
        }
    }

    // Add this effect to track when dialog is shown
    LaunchedEffect(loginState.isGoogleSignInLoading) {
        if (loginState.isGoogleSignInLoading &&
            loginState.googleSignInStep == GoogleSignInStep.OpeningDialog) {
            // Small delay to show "Opening..." before dialog appears
            delay(300)
            viewModel.onGoogleDialogShown()
        }
    }

    Scaffold(
        snackbarHost = { CustomSnackbarHost(hostState = snackbarManager.hostState) },
        containerColor = Color(0xFFF8F9FA)
    ) { scaffoldPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(scaffoldPadding)
                .padding(horizontal = 12.dp)
                .padding(top = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.size(120.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.blooming_restaurant_logo),
                        contentDescription = "Blooming Logo",
                        modifier = Modifier.size(110.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                // Replace the content inside the Card (starting from "Welcome Back") with this:

                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "Welcome Back",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1A1A),
                        fontFamily = rajdhani
                    )

                    Text(
                        text = "Sign in to continue to Blooming App",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFF6B7280),
                        fontFamily = rajdhani,
                        modifier = Modifier.padding(top = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Google Sign-In Button (moved to top, equal prominence)
                    OutlinedButton(
                        onClick = {
                            val signInIntent = viewModel.getGoogleSignInIntent()
                            googleSignInLauncher.launch(signInIntent)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White
                        ),
                        border = BorderStroke(1.5.dp, Color(0xFFE5E7EB)),
                        enabled = !loginState.isGoogleSignInLoading && !loginState.isLoading
                    ) {
                        when (loginState.googleSignInStep) {
                            GoogleSignInStep.Idle -> {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_google),
                                        contentDescription = "Google",
                                        modifier = Modifier.size(30.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Continue with Google",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF1A1A1A),
                                        fontFamily = rajdhani
                                    )
                                }
                            }
                            GoogleSignInStep.OpeningDialog -> {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Opening...",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF6B7280),
                                        fontFamily = rajdhani
                                    )
                                }
                            }
                            GoogleSignInStep.WaitingForSelection -> {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Select account...",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF6B7280),
                                        fontFamily = rajdhani
                                    )
                                }
                            }
                            GoogleSignInStep.ProcessingToken -> {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Processing...",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF6B7280),
                                        fontFamily = rajdhani
                                    )
                                }
                            }
                            GoogleSignInStep.Authenticating -> {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Signing in...",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF6B7280),
                                        fontFamily = rajdhani
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Divider with "OR"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = Color(0xFFE5E7EB),
                            thickness = 1.dp
                        )
                        Text(
                            text = "or continue with email",
                            modifier = Modifier.padding(horizontal = 16.dp),
                            fontSize = 12.sp,
                            color = Color(0xFF9CA3AF),
                            fontFamily = quicksand
                        )
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = Color(0xFFE5E7EB),
                            thickness = 1.dp
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    CustomInputTextField2(
                        labelText = "Email",
                        value = uiState.email ?: "",
                        onValueChange = { viewModel.updateUiState { copy(email = it) } },
                        onValidate = emailValidator,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.Mail,
                                contentDescription = "Email",
                                tint = Color(0xFF6B7280)
                            )
                        },
                        errorMessage = fieldErrors["email"],
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    CustomInputTextField2(
                        labelText = "Password",
                        value = uiState.password ?: "",
                        onValueChange = { viewModel.updateUiState { copy(password = it) } },
                        onValidate = passwordValidator,
                        visualTransformation = if (isPasswordOpen) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    isPasswordOpen = !isPasswordOpen
                                }
                            ) {
                                val icon = if (isPasswordOpen) R.drawable.ic_eye_close else R.drawable.ic_eye_open
                                Icon(
                                    painter = painterResource(id = icon),
                                    contentDescription = if (isPasswordOpen) "Hide Password" else "Show Password",
                                    modifier = Modifier.size(20.dp),
                                    tint = Color(0xFF6B7280)
                                )
                            }
                        },
                        errorMessage = fieldErrors["password"],
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            viewModel.validateAndSubmitSimple(
                                uiState.email to emailValidator,
                                uiState.password to passwordValidator,
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                    ) {
                        if (loginState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "Sign In with Email",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = rajdhani
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Don't have an account?",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF6B7280),
                            fontFamily = quicksand
                        )
                        TextButton(
                            onClick = {
                                navigator.navigate("signup_screen")
                            }
                        ) {
                            Text(
                                text = "Sign Up",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                fontFamily = quicksand
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Sacred melodies that speak to the soul, shared by the Adventist Family",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF6B7280),
                fontFamily = quicksand,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Faith • Worship • Hope",
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF9CA3AF),
                fontFamily = quicksand,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )


            Spacer(modifier = Modifier.height(24.dp))
        }

        if (loginState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Box(
                        modifier = Modifier.padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CircularProgressIndicator(
                                strokeWidth = 3.dp
                            )
                            Text(
                                text = "Signing in...",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF6B7280),
                                fontFamily = quicksand
                            )
                        }
                    }
                }
            }
        }


    }
}