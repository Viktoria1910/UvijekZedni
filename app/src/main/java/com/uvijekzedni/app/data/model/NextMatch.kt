package com.uvijekzedni.app.data.model

data class NextMatch(
    val opponent: String = "",
    val location: String = "",
    val dateTime: String = "",
    val homeLogoUrl: String = "",
    val awayLogoUrl: String = "",
    val attendingUsers: List<String> = emptyList(),
    val updatedAt: Long = System.currentTimeMillis()
)
