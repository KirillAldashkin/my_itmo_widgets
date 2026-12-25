package ru.nukleer.itmo.widgetapp

import kotlinx.serialization.json.Json
import okhttp3.Call
import okhttp3.HttpUrl
import okhttp3.Response
import java.io.IOException

sealed class HttpException : Exception {
    val url: HttpUrl

    constructor(url: HttpUrl) : super() {
        this.url = url
    }

    constructor(url: HttpUrl, cause: Throwable) : super(cause) {
        this.url = url
    }

    class IO(url: HttpUrl, cause: IOException) : HttpException(url, cause) {
        override val cause: IOException
            get() = super.cause as IOException
    }
    class StatusCode(url: HttpUrl, val code: Int, val body: String) : HttpException(url)
    class Header(url: HttpUrl, val key: String, val actual: String?) : HttpException(url)
    class Body(url: HttpUrl, cause: Throwable, val body: String) : HttpException(url, cause)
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
