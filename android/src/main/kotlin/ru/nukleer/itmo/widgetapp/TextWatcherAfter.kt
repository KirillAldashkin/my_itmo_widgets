package ru.nukleer.itmo.widgetapp

import android.text.Editable
import android.text.TextWatcher

class TextWatcherAfter(private val action: (String) -> Unit) : TextWatcher {
    override fun afterTextChanged(s: Editable?) {
        action(s.toString())
    }

    override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}

    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
}
