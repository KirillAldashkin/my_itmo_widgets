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
import ru.nukleer.itmo.widgetapp.BuildConfig
import ru.nukleer.itmo.widgetapp.R
import ru.nukleer.itmo.widgetapp.databinding.AboutActivityBinding

class AboutActivity : Activity() {
    private lateinit var binding: AboutActivityBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = AboutActivityBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.aboutProgramSub.text = getString(R.string.about_program_sub, BuildConfig.VERSION_NAME)

        val openRepository = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/KirillAldashkin/my_itmo_widgets"))
        val openLicense = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.gnu.org/licenses/gpl-3.0.txt"))

        binding.openRepository.setOnClickListener { startActivity(openRepository) }
        binding.openLicense.setOnClickListener { startActivity(openLicense) }
    }
}
