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

package ru.nukleer.itmo.widgetapp.activity

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import ru.nukleer.itmo.widgetapp.BuildConfig
import ru.nukleer.itmo.widgetapp.DataStorage
import ru.nukleer.itmo.widgetapp.R
import ru.nukleer.itmo.widgetapp.TextWatcherAfter
import ru.nukleer.itmo.widgetapp.client.Client
import ru.nukleer.itmo.widgetapp.databinding.MainActivityBinding
import kotlin.concurrent.thread
import kotlin.time.Clock

class MainActivity : Activity() {
    private lateinit var binding: MainActivityBinding
    private lateinit var dataStorage: DataStorage
    private lateinit var client: Client

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = MainActivityBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val json = Json {}
        dataStorage = DataStorage(json, this)
        val http = OkHttpClient.Builder().addInterceptor {
            val request = it.request().newBuilder()
                .header("User-Agent", "my_itmo_widgets/${BuildConfig.VERSION_NAME} (Android; https://github.com/KirillAldashkin/my_itmo_widgets)")
                .build()
            return@addInterceptor it.proceed(request)
        }.build()
        client = Client(dataStorage, http, Clock.System)

        binding.settingsButton.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        binding.aboutProgramButton.setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
        }
        binding.loginButton.setOnClickListener {
            dataStorage.token = null
            binding.loginStatus.text = ""
            tryLogin()
        }

        binding.usernameEdit.setText(dataStorage.username)
        binding.passwordEdit.setText(dataStorage.password)
        binding.usernameEdit.addTextChangedListener(TextWatcherAfter { dataStorage.username = it })
        binding.passwordEdit.addTextChangedListener(TextWatcherAfter { dataStorage.password = it })

        // try to show current user info, if logged in
        if((dataStorage.username.isNotEmpty() && dataStorage.password.isNotEmpty()) || dataStorage.token != null) {
            tryLogin()
        }
    }

    fun tryLogin() {
        binding.loginButton.isEnabled = false
        binding.usernameEdit.isEnabled = false
        binding.passwordEdit.isEnabled = false
        thread {
            val text = try {
                (val name, val isu, val email) = client.getId()
                getString(R.string.check_logged_in, name, isu, email)
            } catch (e: Exception) {
                e.toString()
            }
            runOnUiThread {
                binding.loginButton.isEnabled = true
                binding.usernameEdit.isEnabled = true
                binding.passwordEdit.isEnabled = true
                binding.loginStatus.text = text
            }
        }
    }
}
