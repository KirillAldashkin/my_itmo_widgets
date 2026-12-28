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

import okhttp3.OkHttpClient
import ru.nukleer.itmo.widgetapp.Date
import ru.nukleer.itmo.widgetapp.client.Client
import ru.nukleer.itmo.widgetapp.client.Storage
import ru.nukleer.itmo.widgetapp.oauth2.AccessTokenAbsolute
import java.io.PrintStream
import java.nio.charset.StandardCharsets
import java.time.LocalDate
import kotlin.time.Clock

fun main() {
    System.setOut(PrintStream(System.out, true, StandardCharsets.UTF_8))

    print("Username: ")
    val username = readln()
    print("Password: ")
    val password = readln()

    val client = Client(
        object : Storage {
            override val endpoints: String = "https://endpoints.itmostudents.ru/?key=F2qH95epgNv3Lc1kghGpDnwBjovKoDP9IGyWt272SGk6GEZuMjH2aVE7gzcqKYkQ&v=4.14.0"
            override val password: String = password
            override val username: String = username
            override val appPassword: String = "5R8pgeBTvhgT8JbOyjjTSR744LH975Z0"
            override val appUsername: String = "is-app"
            override var token: AccessTokenAbsolute? = null
        },
        OkHttpClient.Builder().addInterceptor {
            val request = it.request().newBuilder()
                .header("User-Agent", "my_itmo_widgets/0.0.0 (Console; https://github.com/KirillAldashkin/my_itmo_widgets)")
                .build()
            return@addInterceptor it.proceed(request)
        }.build(),
        Clock.System
    )

    (val name, val isu, val email) = client.idToken()
    println("    Name: $name")
    println("     ISU: $isu")
    println("   Email: $email")

    val pass = client.pass()
    println("    Pass: $pass")

    val now = LocalDate.now()
    val weekStart = now.minusDays(now.dayOfWeek.value.toLong() - 1)
    val weekEnd = now.plusDays(7 - now.dayOfWeek.value.toLong())
    val schedule = client.schedulePersonal(weekStart.toDate(), weekEnd.toDate())

    println("Schedule:")
    @Suppress("LocalVariableName")
    for((val day_number, val date, val lessons) in schedule.data) {
        println("[$day_number] $date")
        for(lesson in lessons) println("  * $lesson")
    }
}

fun LocalDate.toDate(): Date = Date(year.toShort(), monthValue.toByte(), dayOfMonth.toByte())
