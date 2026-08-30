package com.uvijekzedni.app.data.model

data class User(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val role: String = "user",
    val createdAt: Long = System.currentTimeMillis()
)
