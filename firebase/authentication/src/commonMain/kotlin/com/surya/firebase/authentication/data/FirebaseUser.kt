package com.surya.firebase.authentication.data

data class FirebaseUser(
    val uid: String,
    val displayName: String?,
    val email: String?,
    val photoUrl: String?,
)
