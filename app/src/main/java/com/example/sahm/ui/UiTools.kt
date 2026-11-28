package com.example.sahm.ui

import android.view.View
import android.widget.EditText
import android.widget.TextView
import java.util.Locale

object UiTools {
    fun input(view: View, id: Int): String = view.findViewById<EditText>(id).text.toString().trim()

    fun text(view: View, id: Int, value: String) {
        view.findViewById<TextView>(id)?.text = value
    }

    fun money(value: Double): String = String.format(Locale.US, "Rs %,.2f", value)
    fun percent(value: Double): String = String.format(Locale.US, "%+.2f%%", value)
}
