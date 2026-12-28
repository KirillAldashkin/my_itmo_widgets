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

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.util.Log
import android.widget.RemoteViews
import kotlinx.serialization.json.Json
import qrcode.QRCode
import qrcode.raw.ErrorCorrectionLevel
import ru.nukleer.itmo.widgetapp.DataStorage
import ru.nukleer.itmo.widgetapp.R
import ru.nukleer.itmo.widgetapp.client.Client
import ru.nukleer.itmo.widgetapp.newHttpClient
import kotlin.concurrent.thread
import kotlin.time.Clock

private const val REQUEST_CODE_UPDATE: Int = 123

class QrPassWidget: AppWidgetProvider() {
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
            Log.i(QrPassWidget::class.simpleName, "Updating QR pass")
            val image = try {
                qr(client.pass()).render().nativeImage() as Bitmap
            } catch(e: Exception) {
                Log.e(QrPassWidget::class.simpleName, "Failed to fetch", e)
                null
            }
            Log.i(QrPassWidget::class.simpleName, "QR pass updated")

            val update = Intent(context, QrPassWidget::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            }
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }

            val views = RemoteViews(context.packageName, R.layout.qr_pass_widget)

            if(image != null) {
                views.setImageViewBitmap(R.id.qr_pass_view, image)
            } else {
                views.setImageViewResource(R.id.qr_pass_view, R.drawable.sync_error)
            }

            val pending = PendingIntent.getBroadcast(context, REQUEST_CODE_UPDATE, update, flags)
            views.setOnClickPendingIntent(R.id.qr_pass_view, pending)
            manager.updateAppWidget(ids, views)
        }
    }
}

private fun qr(data: String): QRCode = QRCode
    .ofSquares()
    .withInnerSpacing(0)
    .withInformationDensity(0)
    .withErrorCorrectionLevel(ErrorCorrectionLevel.LOW)
    .build(data)
