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
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import ru.nukleer.itmo.widgetapp.BuildConfig
import ru.nukleer.itmo.widgetapp.R
import ru.nukleer.itmo.widgetapp.databinding.AboutActivityBinding

class AboutActivity : Activity() {
    private lateinit var binding: AboutActivityBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = AboutActivityBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.aboutProgram.text = getString(R.string.about_program_sub, BuildConfig.VERSION_NAME)

        val openSource = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/KirillAldashkin/my_itmo_widgets"))
        binding.openSource.setOnClickListener { startActivity(openSource) }

        val openSourceQrcode = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/g0dkar/qrcode-kotlin"))
        binding.openSourceQrcode.setOnClickListener { startActivity(openSourceQrcode) }

        for(i in 0 until binding.licenseList.childCount) {
            val child = binding.licenseList.getChildAt(i) as LinearLayout
            child.getChildAt(0).setOnClickListener { updateSelection(i) }
        }
        updateSelection(0)
    }

    fun updateSelection(target: Int) {
        for(i in 0 until binding.licenseList.childCount) {
            val show = if (i == target) View.VISIBLE else View.GONE

            val child = binding.licenseList.getChildAt(i) as LinearLayout
            for(j in 1 until child.childCount) {
                child.getChildAt(j).visibility = show
            }
        }
    }
}
