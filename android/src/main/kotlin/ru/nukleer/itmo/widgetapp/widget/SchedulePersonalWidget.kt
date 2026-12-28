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
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import kotlinx.serialization.json.Json
import ru.nukleer.itmo.widgetapp.DataStorage
import ru.nukleer.itmo.widgetapp.Date
import ru.nukleer.itmo.widgetapp.R
import ru.nukleer.itmo.widgetapp.client.Client
import ru.nukleer.itmo.widgetapp.client.model.SchedulePersonal
import ru.nukleer.itmo.widgetapp.newHttpClient
import java.util.Calendar
import kotlin.time.Clock

class SchedulePersonalWidget: AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val intent = Intent(context, SchedulePersonalService::class.java).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            data = Uri.parse(toUri(Intent.URI_INTENT_SCHEME))
        }

        val views = RemoteViews(context.packageName, R.layout.schedule_personal_widget)
        views.setRemoteAdapter(R.id.widget_personal_list, intent)
        views.setEmptyView(R.id.widget_personal_list, R.id.schedule_personal_empty)
        manager.updateAppWidget(ids, views)
        manager.notifyAppWidgetViewDataChanged(ids, R.id.widget_personal_list)
    }
}

class SchedulePersonalService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory {
        val client = Client(DataStorage(Json {}, applicationContext), newHttpClient(), Clock.System)
        return DataProvider(applicationContext, client)
    }
}

class DataProvider(private val context: Context, private val client: Client): RemoteViewsService.RemoteViewsFactory {
    private var data: SchedulePersonal.Day? = null

    override fun getCount(): Int = data?.lessons?.size ?: 0

    override fun getViewAt(index: Int): RemoteViews? {
        val lesson = data?.lessons?.get(index) ?: return null
        val item = RemoteViews(context.packageName, R.layout.schedule_personal_item)

        val background = when(lesson.work_type_id) {
            SchedulePersonal.WorkTypeId.LECTURE -> R.drawable.batch_lecture
            SchedulePersonal.WorkTypeId.LAB_WORK -> R.drawable.batch_lab_work
            SchedulePersonal.WorkTypeId.PRACTICE -> R.drawable.batch_practice
            SchedulePersonal.WorkTypeId.EXAM -> R.drawable.batch_exam
            SchedulePersonal.WorkTypeId.TEST -> R.drawable.batch_test
            SchedulePersonal.WorkTypeId.DIFF_TEST -> R.drawable.batch_diff_test
            SchedulePersonal.WorkTypeId.EXAM_CONSULTATION -> R.drawable.batch_exam_consultation
            SchedulePersonal.WorkTypeId.SPORT -> R.drawable.batch_sport
        }
        val string = when(lesson.work_type_id) {
            SchedulePersonal.WorkTypeId.LECTURE -> context.getString(R.string.worktype_lecture)
            SchedulePersonal.WorkTypeId.LAB_WORK -> context.getString(R.string.worktype_lab_work)
            SchedulePersonal.WorkTypeId.PRACTICE -> context.getString(R.string.worktype_practice)
            SchedulePersonal.WorkTypeId.EXAM -> context.getString(R.string.worktype_exam)
            SchedulePersonal.WorkTypeId.TEST -> context.getString(R.string.worktype_test)
            SchedulePersonal.WorkTypeId.DIFF_TEST -> context.getString(R.string.worktype_diff_test)
            SchedulePersonal.WorkTypeId.EXAM_CONSULTATION -> context.getString(R.string.worktype_exam_consultation)
            SchedulePersonal.WorkTypeId.SPORT -> context.getString(R.string.worktype_sport)
        }
        item.setTextViewText(R.id.schedule_personal_type, string)
        item.setInt(R.id.schedule_personal_type, "setBackgroundResource", background)

        item.setTextViewText(R.id.schedule_personal_start, lesson.time_start)
        item.setTextViewText(R.id.schedule_personal_end, lesson.time_end)

        item.setTextViewText(R.id.schedule_personal_subject, lesson.subject)
        val place = context.getString(R.string.schedule_personal_place, lesson.room, lesson.building)
        item.setTextViewText(R.id.schedule_personal_place, place)

        return item
    }

    override fun onDataSetChanged() {
        val calendar = Calendar.getInstance()
        val date = Date(
            calendar.get(Calendar.YEAR).toShort(),
            (calendar.get(Calendar.MONTH) + 1).toByte(),
            calendar.get(Calendar.DAY_OF_MONTH).toByte()
        )

        Log.i(SchedulePersonalWidget::class.simpleName, "Updating schedule")
        data = try {
            client.schedulePersonal(date, date).data[0]
        } catch (e: Exception) {
            Log.e(SchedulePersonalWidget::class.simpleName, "Failed to fetch", e)
            null
        }
        Log.i(SchedulePersonalWidget::class.simpleName, "Schedule updated $data")
    }

    override fun getLoadingView(): RemoteViews? = null

    override fun getItemId(index: Int): Long = index.toLong()

    override fun getViewTypeCount(): Int = 1

    override fun hasStableIds(): Boolean = true

    override fun onCreate() {}

    override fun onDestroy() {}
}
