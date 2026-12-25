package ru.nukleer.itmo.widgetapp

sealed interface Result<out T, out E> {
    data class Ok<out T>(val ok: T) : Result<T, Nothing>
    data class Error<out E>(val error: E) : Result<Nothing, E>
}
