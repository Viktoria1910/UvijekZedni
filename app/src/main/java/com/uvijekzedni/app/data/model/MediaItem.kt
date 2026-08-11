package com.uvijekzedni.app.data.model

data class MediaItem(
    val id: String = "",
    val title: String = "",
    val url: String = "",
    val type: String = "image",
    val uploaderName: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
