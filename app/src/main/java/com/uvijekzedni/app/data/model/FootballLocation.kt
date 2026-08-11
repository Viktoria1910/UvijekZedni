package com.uvijekzedni.app.data.model

data class FootballLocation(
    val id: String = "",
    val name: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val address: String = "",
    val type: String = "field"
)
