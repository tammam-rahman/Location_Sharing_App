package com.Tammam.locationsharingapp

data class AppUser(
    val userId: String = "",
    val userEmail: String = "",
    var displayName: String? = null,
    var latitude: Double = 0.0,
    var longitude: Double = 0.0
)
