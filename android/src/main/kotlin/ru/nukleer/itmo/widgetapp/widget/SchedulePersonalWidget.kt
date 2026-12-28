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

package ru.nukleer.itmo.widgetapp.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.util.Log
import kotlinx.serialization.json.Json
import ru.nukleer.itmo.widgetapp.DataStorage
import ru.nukleer.itmo.widgetapp.client.Client
import ru.nukleer.itmo.widgetapp.newHttpClient
import kotlin.concurrent.thread
import kotlin.time.Clock

class SchedulePersonalWidget: AppWidgetProvider() {
    private var client: Client? = null

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val client = synchronized(this) {
            var got = client
            if(got == null) {
                got = Client(DataStorage(Json {}, context), newHttpClient(), Clock.System)
                client = got
            }
            got
        }

        thread {
            Log.i(QrPassWidget::class.simpleName, "Updating widgets ${ids.contentToString()}")
        }
    }
}
