package com.uvijekzedni.app.data.model

data class Post(
    val id: String = "",
    val title: String = "",
    val content: String = "",
    val imageUrl: String = "",
    val authorName: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
