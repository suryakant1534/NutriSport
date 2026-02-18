package com.surya.firebase.authentication

import com.surya.firebase.authentication.data.FirebaseUser

class IosFirebaseAuthentication : FirebaseAuthentication {
    override suspend fun signInWithGoogle(
        onSuccess: ((FirebaseUser?) -> Unit)?,
        onFailure: ((Exception) -> Unit)?
    ) {
        TODO("Not yet implemented")
    }

    override fun currentUser(): FirebaseUser? {
        TODO("Not yet implemented")
    }

    override suspend fun signOut() {
        TODO("Not yet implemented")
    }
}
