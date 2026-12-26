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

package ru.nukleer.itmo.widgetapp

import kotlinx.serialization.json.Json
import okhttp3.Call
import okhttp3.HttpUrl
import okhttp3.Response
import java.io.IOException

sealed class HttpException : Exception {
    constructor() : super()
    constructor(cause: Throwable) : super(cause)

    data class IO(val url: HttpUrl, override val cause: Throwable) : HttpException(cause)
    data class StatusCode(val url: HttpUrl, val code: Int, val body: String) : HttpException()
    data class Header(val url: HttpUrl, val key: String, val actual: String?) : HttpException()
    data class Body(val url: HttpUrl, override val cause: Throwable, val body: String) : HttpException(cause)
}

fun Call.send(): Response = try {
    execute()
} catch (io: IOException) {
    throw HttpException.IO(this.request().url, io)
}

fun Response.ensureOk(): Response {
    if (code !in 200 until 300) {
        val ex = HttpException.StatusCode(request.url, code, body.string())
        close()
        throw ex
    }
    return this
}

inline fun <reified T> Response.jsonObject(json: Json): T {
    if (headers["Content-Type"] != "application/json") {
        val ex = HttpException.Header(request.url, "Content-Type", headers["Content-Type"])
        close()
        throw ex
    }
    return use {
        val body = it.body.string()
        try {
            json.decodeFromString<T>(body)
        } catch (e: Throwable) {
            throw HttpException.Body(it.request.url, e, body)
        }
    }
}
