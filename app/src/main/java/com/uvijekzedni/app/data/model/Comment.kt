package com.uvijekzedni.app.data.model

data class Comment(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userPhotoUrl: String = "",
    val content: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
