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

package ru.nukleer.itmo.widgetapp.client

import kotlinx.serialization.json.Json
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import ru.nukleer.itmo.widgetapp.Date
import ru.nukleer.itmo.widgetapp.Result
import ru.nukleer.itmo.widgetapp.client.model.Endpoints
import ru.nukleer.itmo.widgetapp.client.model.IdTokenPayload
import ru.nukleer.itmo.widgetapp.client.model.Pass
import ru.nukleer.itmo.widgetapp.client.model.PassError
import ru.nukleer.itmo.widgetapp.client.model.SchedulePersonal
import ru.nukleer.itmo.widgetapp.jsonObject
import ru.nukleer.itmo.widgetapp.oauth2.AccessTokenAbsolute
import ru.nukleer.itmo.widgetapp.oauth2.InvalidToken
import ru.nukleer.itmo.widgetapp.ensureOk
import ru.nukleer.itmo.widgetapp.oauth2.AccessToken
import ru.nukleer.itmo.widgetapp.send
import kotlin.io.encoding.Base64
import kotlin.time.Clock

class Client(
    private val storage: Storage,
    private val http: OkHttpClient,
    private val clock: Clock,
) {
    private val json = Json { ignoreUnknownKeys = true }

    private var endpoints: Endpoints? = null

    fun pass(): String = makeRequestJson<Pass> { pass }.response.qr_hex

    fun schedulePersonal(start: Date, end: Date): SchedulePersonal = makeRequestJson<SchedulePersonal> {
        schedule_personal
            .replaceFirst($$"$dateStart", start.format())
            .replaceFirst($$"$dateEnd", end.format())
    }

    fun idToken(): IdTokenPayload = makeRequest {
        val id = it.id_token
        val start = id.indexOf('.')
        val end = id.indexOf('.', start + 1)
        val decode = Base64.withPadding(Base64.PaddingOption.ABSENT).decode(id.subSequence(start + 1, end))
        return@makeRequest Result.Ok(json.decodeFromString<IdTokenPayload>(String(decode)))
    }

    private inline fun <reified T>makeRequestJson(crossinline url: Endpoints.() -> String): T = makeRequest {
        val endpoints = synchronized(this) { endpoints() }
        val response = http.newCall(Request.Builder()
            .url(endpoints.url())
            .header("Authorization", "Bearer ${it.access_token}")
            .build()).send()

        return@makeRequest if(response.code in 200 until 300) {
            Result.Ok(response.jsonObject<T>(json))
        } else {
            val error = response.jsonObject<PassError>(json)
            when(error.error_code) {
                PassError.TOKEN_EXPIRED, PassError.TOKEN_INVALID -> Result.Error(InvalidToken)
                else -> throw Exception("Could not get pass: $error")
            }
        }
    }

    private fun <T>makeRequest(request: Client.(AccessTokenAbsolute) -> Result<T, InvalidToken>): T {
        // try with old token
        val oldToken = synchronized(this) { storage.token }
        if(oldToken?.expires_at?.let { it > clock.now() } == true) {
            (this.request(oldToken) as? Result.Ok)?.let { return it.ok }
        }

        // old token is invalid, refresh it
        val newToken = synchronized(this) {
            val token = storage.token
            if(token == oldToken || token == null) {
                val put = refreshToken(token)
                storage.token = put
                put
            } else {
                // token was already refreshed
                token
            }
        }
        (this.request(newToken) as? Result.Ok)?.let { return it.ok }
        throw Exception("Could not refresh token")
    }

    private fun refreshToken(oldToken: AccessTokenAbsolute?): AccessTokenAbsolute {
        val endpoints = endpoints()

        // try to refresh token
        if(oldToken?.refresh_expires_at?.let { it > clock.now() } == true) {
            val refresh = Request.Builder()
                .url(endpoints.login)
                .post(FormBody.Builder()
                    .add("grant_type", "refresh_token")
                    .add("scope", "openid")
                    .add("client_id", storage.appUsername)
                    .add("client_secret", storage.appPassword)
                    .add("refresh_token", oldToken.refresh_token)
                    .build())
                .build()
            try {
                val token = http.newCall(refresh).send().ensureOk().jsonObject<AccessToken>(json)
                return AccessTokenAbsolute(token, clock.now())
            } finally {}
        }

        // get new token
        val acquire = Request.Builder()
            .url(endpoints.login)
            .post(FormBody.Builder()
                .add("grant_type", "password")
                .add("scope", "openid")
                .add("client_id", storage.appUsername)
                .add("client_secret", storage.appPassword)
                .add("username", storage.username)
                .add("password", storage.password)
                .build())
            .build()
        val token = http.newCall(acquire).send().ensureOk().jsonObject<AccessToken>(json)
        return AccessTokenAbsolute(token, clock.now())
    }

    private fun endpoints(): Endpoints {
        var endpoints = this.endpoints
        if(endpoints == null) {
            val request = Request.Builder().url(storage.endpoints).build()
            endpoints = http.newCall(request).send().ensureOk().jsonObject<Endpoints>(json)
            this.endpoints = endpoints
        }
        return endpoints
    }
}

private fun Date.format(): String = "$year-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}"
