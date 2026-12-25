package ru.nukleer.itmo.widgetapp.activity

import android.app.Activity
import android.os.Bundle
import ru.nukleer.itmo.widgetapp.databinding.SettingsActivityBinding

class SettingsActivity : Activity() {
    private lateinit var binding: SettingsActivityBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = SettingsActivityBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.editSettings.setOnCheckedChangeListener { _, checked -> setEnabled(checked) }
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
