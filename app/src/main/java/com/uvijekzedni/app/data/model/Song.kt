package com.uvijekzedni.app.data.model

data class Song(
    val id: String = "",
    val title: String = "",
    val artist: String = "",
    val url: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
