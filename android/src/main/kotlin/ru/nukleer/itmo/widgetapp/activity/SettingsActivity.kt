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
import android.os.Bundle
import kotlinx.serialization.json.Json
import ru.nukleer.itmo.widgetapp.DataStorage
import ru.nukleer.itmo.widgetapp.TextWatcherAfter
import ru.nukleer.itmo.widgetapp.databinding.SettingsActivityBinding

class SettingsActivity : Activity() {
    private lateinit var binding: SettingsActivityBinding
    private lateinit var dataStorage: DataStorage

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = SettingsActivityBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dataStorage = DataStorage(Json {}, this)
        binding.endpointsUriEdit.setText(dataStorage.endpoints)
        binding.appUsernameEdit.setText(dataStorage.appUsername)
        binding.appPasswordEdit.setText(dataStorage.appPassword)

        binding.editSettings.setOnCheckedChangeListener { _, checked -> setEnabled(checked) }
        binding.endpointsUriEdit.addTextChangedListener(TextWatcherAfter { dataStorage.endpoints = it })
        binding.appUsernameEdit.addTextChangedListener(TextWatcherAfter { dataStorage.appUsername = it })
        binding.appPasswordEdit.addTextChangedListener(TextWatcherAfter { dataStorage.appPassword = it })
    }

    override fun onResume() {
        super.onResume()
        binding.editSettings.isChecked = false
        setEnabled(false)
    }

    private fun setEnabled(enabled: Boolean) {
        binding.endpointsUriEdit.isEnabled = enabled
        binding.appUsernameEdit.isEnabled = enabled
        binding.appPasswordEdit.isEnabled = enabled
    }
}
