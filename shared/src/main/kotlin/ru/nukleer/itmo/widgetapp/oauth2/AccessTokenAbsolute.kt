package ru.nukleer.itmo.widgetapp.oauth2

import kotlinx.serialization.Serializable
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

// not all fields
@Serializable
@Suppress("PropertyName")
data class AccessTokenAbsolute(
    val id_token: String,
    val access_token: String,
    val expires_at: Instant,
    val refresh_token: String,
    val refresh_expires_at: Instant,
) {
    constructor(token: AccessToken, now: Instant) : this(
        token.id_token,
        token.access_token,
        expiry(now, token.expires_in),
        token.refresh_token,
        expiry(now, token.refresh_expires_in)
    )
}

private fun expiry(now: Instant, seconds: Int): Instant = if (seconds > 0) {
    now + seconds.seconds
} else {
    Instant.DISTANT_FUTURE
}
