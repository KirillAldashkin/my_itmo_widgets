package ru.nukleer.itmo.widgetapp.oauth2

import kotlinx.serialization.Serializable

// not all fields
@Serializable
@Suppress("PropertyName")
data class AccessToken(
    val id_token: String,
    val access_token: String,
    val expires_in: Int,
    val refresh_token: String,
    val refresh_expires_in: Int
)
