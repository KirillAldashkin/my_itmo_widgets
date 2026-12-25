package ru.nukleer.itmo.widgetapp.client

import ru.nukleer.itmo.widgetapp.oauth2.AccessTokenAbsolute

interface Storage {
    val endpoints: String
    val password: String
    val username: String
    val appPassword: String
    val appUsername: String
    var token: AccessTokenAbsolute?
}
