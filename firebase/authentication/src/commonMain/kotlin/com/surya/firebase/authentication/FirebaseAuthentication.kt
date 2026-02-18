package com.surya.firebase.authentication

import com.surya.firebase.authentication.data.FirebaseUser

interface FirebaseAuthentication {
    suspend fun signInWithGoogle(
        onSuccess: ((FirebaseUser?) -> Unit)? = null,
        onFailure: ((Exception) -> Unit)? = null,
    )

    fun currentUser(): FirebaseUser?

    suspend fun signOut()
}