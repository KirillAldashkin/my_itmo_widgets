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

import android.content.Context
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import ru.nukleer.itmo.widgetapp.client.Storage
import ru.nukleer.itmo.widgetapp.oauth2.AccessTokenAbsolute

class DataStorage(private val json: Json, context: Context) : Storage {
    private val data = context.getSharedPreferences(DataStorage::class.qualifiedName, Context.MODE_PRIVATE)

    override var endpoints: String
        get() = data.getString("endpoints", null)
            ?: "https://endpoints.itmostudents.ru/?key=F2qH95epgNv3Lc1kghGpDnwBjovKoDP9IGyWt272SGk6GEZuMjH2aVE7gzcqKYkQ&v=4.14.0"
        set(value) {
            data.edit().putString("endpoints", value).apply()
        }

    override var password: String
        get() = data.getString("password", null) ?: ""
        set(value) {
            data.edit().putString("password", value).apply()
        }

    override var username: String
        get() = data.getString("username", null) ?: ""
        set(value) {
            data.edit().putString("username", value).apply()
        }

    override var appPassword: String
        get() = data.getString("appPassword", null) ?: "5R8pgeBTvhgT8JbOyjjTSR744LH975Z0"
        set(value) {
            data.edit().putString("appPassword", value).apply()
        }

    override var appUsername: String
        get() = data.getString("appUsername", null) ?: "is-app"
        set(value) {
            data.edit().putString("appUsername", value).apply()
        }

    override var token: AccessTokenAbsolute?
        get() = data.getString("token", null)?.let {
            try {
                json.decodeFromString<AccessTokenAbsolute>(it)
            } catch (_: SerializationException) {
                return null
            }
        }
        set(value) {
            data.edit().putString("token", json.encodeToString(value)).apply()
        }
}
