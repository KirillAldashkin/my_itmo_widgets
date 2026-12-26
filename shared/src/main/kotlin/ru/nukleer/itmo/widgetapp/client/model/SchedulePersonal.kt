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

package ru.nukleer.itmo.widgetapp.client.model

import kotlinx.serialization.Serializable
import ru.nukleer.itmo.widgetapp.IntEnum
import ru.nukleer.itmo.widgetapp.IntEnumSerializer

// not all fields
@Serializable
@Suppress("PropertyName")
data class SchedulePersonal(val data: List<Day>) {
    @Serializable
    data class Day(
        val day_number: Int,
        val date: String,
        val lessons: List<Lesson>
    )

    @Serializable
    data class Lesson(
        val subject: String,
        val time_start: String,
        val time_end: String,
        val teacher_name: String,
        val room: String?,
        val building: String?,
        val work_type_id: WorkTypeId,
    )

    @Serializable(with = WorkTypeId.Serializer::class)
    enum class WorkTypeId(override val code: Int) : IntEnum {
        LECTURE(1),
        LAB_WORK(2),
        PRACTICE(3),
        EXAM(5),
        TEST(6),
        DIFF_TEST(9),
        EXAM_CONSULTATION(10),
        SPORT(11);

        object Serializer : IntEnumSerializer<WorkTypeId>("WorkTypeId", entries)
    }
}
