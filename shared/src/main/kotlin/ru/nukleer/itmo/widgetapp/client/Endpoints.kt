package ru.nukleer.itmo.widgetapp.client

import kotlinx.serialization.Serializable

// not all fields
@Serializable
data class Endpoints(
    val login: String
)
