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
