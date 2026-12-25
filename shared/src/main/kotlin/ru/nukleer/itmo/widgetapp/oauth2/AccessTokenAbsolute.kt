/*
Copyright (C) 2026  Kirill Aldashkin

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU General Public License for more details.

You should have received a copy of the GNU General Public License
along with this program.  If not, see <https://www.gnu.org/licenses/>.
*/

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
