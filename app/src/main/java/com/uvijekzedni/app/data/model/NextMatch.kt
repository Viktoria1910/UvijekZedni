package com.uvijekzedni.app.data.model

data class NextMatch(
    val opponent: String = "",
    val location: String = "",
    val dateTime: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)
