package com.surya.firebase.authentication

import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.nutrisport.shared.util.ActivityProvider
import com.surya.firebase.authentication.data.FirebaseUser

fun com.google.firebase.auth.FirebaseUser.toFirebaseUser() = FirebaseUser(
    uid = uid,
    displayName = displayName,
    email = email,
    photoUrl = photoUrl?.toString()
)

private const val TAG = "AndroidFirebaseAuthentication"

class AndroidFirebaseAuthentication(
    context: Context,
    private val activityProvider: ActivityProvider,
) : FirebaseAuthentication {
    private val firebaseAuth by lazy { Firebase.auth }
    private val credentialManager by lazy { CredentialManager.create(context) }

    override fun currentUser(): FirebaseUser? = firebaseAuth.currentUser?.toFirebaseUser()

    override suspend fun signOut() {
        credentialManager.clearCredentialState(
            request = ClearCredentialStateRequest()
        )
        firebaseAuth.signOut()
    }

    override suspend fun signInWithGoogle(
        onSuccess: ((FirebaseUser?) -> Unit)?,
        onFailure: ((Exception) -> Unit)?,
    ) {
        try {
            val context: Context = activityProvider.getCurrentActivity()
                ?: error("Activity not found")

            Log.d(TAG, "SingIn with google")
            val googleCredentialOption = GetGoogleIdOption.Builder()
                .setAutoSelectEnabled(true)
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(context.getString(R.string.web_client_id))
                .build()

            Log.d(TAG, "google credential option created.")

            val credentialRequest = GetCredentialRequest.Builder()
                .addCredentialOption(googleCredentialOption)
                .build()

            Log.d(TAG, "credential request created.")

            val result =
                credentialManager.getCredential(context, credentialRequest)

            Log.d(TAG, "credential manager get credential called.")

            val credential = result.credential

            Log.d(TAG, "credential received.")

            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                Log.d(TAG, "credential is google id token credential.")
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                Log.d(TAG, "google id token credential created.")

                firebaseAuthWithGoogle(
                    idToken = googleIdTokenCredential.idToken,
                    onSuccess = onSuccess,
                    onFailure = onFailure
                )

                Log.d(TAG, "firebase auth with google called.")
            } else Log.d(TAG, "credential is not google id token credential.")
        } catch (nce: NoCredentialException) {
            Log.e(TAG, "No credential exception: ${nce.message}")
            onFailure?.invoke(RuntimeException("You have not logged in with google, You can add google account on settings."))
        } catch (e: Exception) {
            Log.e(TAG, "Error while signing in with google: ${e.message}")
            onFailure?.invoke(e)
        }
    }

    private fun firebaseAuthWithGoogle(
        idToken: String,
        onSuccess: ((FirebaseUser?) -> Unit)?,
        onFailure: ((Exception) -> Unit)?,
    ) {
        Log.d(TAG, "firebase auth with google called.")
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        Log.d(TAG, "credential created.")
        firebaseAuth.signInWithCredential(credential)
            .addOnSuccessListener { result ->
                Log.d(TAG, "firebase auth with google success.")
                onSuccess?.invoke(result.user?.toFirebaseUser())
            }
            .addOnFailureListener { exception ->
                Log.d(TAG, "firebase auth with google failure.")
                onFailure?.invoke(exception)
            }
    }
}