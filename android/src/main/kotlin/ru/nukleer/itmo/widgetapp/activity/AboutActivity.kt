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
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseExpandableListAdapter
import ru.nukleer.itmo.widgetapp.BuildConfig
import ru.nukleer.itmo.widgetapp.R
import ru.nukleer.itmo.widgetapp.databinding.AboutActivityBinding
import ru.nukleer.itmo.widgetapp.databinding.LicenseNoticeContentBinding
import ru.nukleer.itmo.widgetapp.databinding.LicenseNoticeHeaderBinding

class AboutActivity : Activity() {
    private lateinit var binding: AboutActivityBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = AboutActivityBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.aboutProgram.text = getString(R.string.about_program_sub, BuildConfig.VERSION_NAME)

        LicenseListAdapter(
            listOf(
                LicenseNotice(
                    "my-itmo-widgets",
                    "https://github.com/KirillAldashkin/my_itmo_widgets",
                    "Copyright © 2026 Kirill Aldashkin\n\nThis program is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version.\n\nThis program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for more details."
                ),
                LicenseNotice(
                    "qrcode-kotlin",
                    "https://github.com/g0dkar/qrcode-kotlin",
                    "MIT License\n\nCopyright © 2021 Rafael Madureira Lins de Araújo\n\nPermission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files (the \"Software\"), to deal in the Software without restriction, including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is furnished to do so, subject to the following conditions:\n\nThe above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.\n\nTHE SOFTWARE IS PROVIDED \"AS IS\", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE."
                )
            )
        ).let(binding.licenseList::setAdapter)
    }
}

private class LicenseListAdapter(private val notices: List<LicenseNotice>) : BaseExpandableListAdapter() {
    override fun getChild(group: Int, child: Int): LicenseNotice = notices[group]

    override fun getChildId(group: Int, child: Int): Long = 1

    override fun getChildView(group: Int, child: Int, expanded: Boolean, convert: View?, parent: ViewGroup): View {
        val binding = if (convert == null) {
            LayoutInflater
                .from(parent.context)
                .let { LicenseNoticeContentBinding.inflate(it, parent, false) }
        } else {
            LicenseNoticeContentBinding.bind(convert)
        }

        binding.licenseNotice.text = notices[group].text
        val open = Intent(Intent.ACTION_VIEW, Uri.parse(notices[group].link))
        binding.openSource.setOnClickListener { parent.context.startActivity(open) }
        return binding.root
    }

    override fun getChildrenCount(group: Int): Int = 1

    override fun getGroup(index: Int): Any? = null

    override fun getGroupCount(): Int = notices.size

    override fun getGroupId(group: Int): Long = group.toLong()

    override fun getGroupView(group: Int, expanded: Boolean, convert: View?, parent: ViewGroup): View {
        val binding = if (convert == null) {
            LayoutInflater
                .from(parent.context)
                .let { LicenseNoticeHeaderBinding.inflate(it, parent, false) }
        } else {
            LicenseNoticeHeaderBinding.bind(convert)
        }

        binding.root.text = notices[group].name
        return binding.root
    }

    override fun hasStableIds(): Boolean = true

    override fun isChildSelectable(group: Int, child: Int): Boolean = true
}

private data class LicenseNotice(val name: String, val link: String, val text: String)
