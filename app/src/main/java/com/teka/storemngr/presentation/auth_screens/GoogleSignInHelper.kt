package com.teka.adventisttunesandroid.presentation.auth_screens

import android.content.Context
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import timber.log.Timber

class GoogleSignInHelper(private val context: Context) {

    private val googleSignInClient: GoogleSignInClient

    init {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken("167368485330-phqf8accmt7p2genjsqfv5u1i9fk6v5j.apps.googleusercontent.com") // From Google Cloud Console (Web client)
            .requestEmail()
            .requestProfile() // Request profile for faster account loading
            .build()

        googleSignInClient = GoogleSignIn.getClient(context, gso)
    }



    /**
     * Get sign-in intent with pre-silentSignIn attempt
     * This can speed up the account selection if user was previously signed in
     */
    fun getSignInIntent(): Intent {
        // Attempt silent sign-in first (won't show UI if successful)
        // Uncomment if you want to try silent sign-in before showing picker

        googleSignInClient.silentSignIn().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Timber.i("Silent sign-in successful")
                // You'd need to pass this result back through a callback
            } else {
                Timber.i("Silent sign-in failed, will show picker")
            }
        }


        return googleSignInClient.signInIntent
    }


    fun handleSignInResult(task: Task<GoogleSignInAccount>): GoogleSignInAccount? {
        return try {
            val account = task.getResult(ApiException::class.java)
            Timber.i("Google sign-in successful: ${account?.email}")
            account
        } catch (e: ApiException) {
            // Log specific error codes for debugging
            when (e.statusCode) {
                12500 -> Timber.e("Google sign-in failed: Sign-in currently disabled (${e.statusCode})")
                12501 -> Timber.e("Google sign-in failed: User cancelled (${e.statusCode})")
                10 -> Timber.e("Google sign-in failed: Developer error - check SHA-1 and OAuth client (${e.statusCode})")
                else -> Timber.e("Google sign-in failed: ${e.statusCode} - ${e.message}")
            }
            null
        }
    }

    fun signOut() {
        googleSignInClient.signOut()
    }


}