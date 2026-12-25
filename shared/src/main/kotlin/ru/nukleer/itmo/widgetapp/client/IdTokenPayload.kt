package ru.nukleer.itmo.widgetapp.client

import kotlinx.serialization.Serializable

// not all fields
@Serializable
data class IdTokenPayload(
    val name: String,
    val isu: Int,
    val email: String
)
