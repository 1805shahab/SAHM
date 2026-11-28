package com.example.sahm.ui

import android.app.Activity
import android.view.View
import android.widget.EditText
import com.android.volley.Request
import com.example.sahm.R
import com.example.sahm.data.SahmDatabaseHelper

class CallController(activity: Activity, view: View, database: SahmDatabaseHelper) : ScreenController(activity, view, database) {
    private var visibility = "public"

    override fun bind() {
        view.findViewById<EditText>(R.id.symbol_input).setText(activity.intent.getStringExtra("symbol"))
        click(R.id.visibility_button) {
            visibility = if (visibility == "public") "private" else "public"
            UiTools.text(view, R.id.visibility_button, "Visibility: $visibility")
        }
        click(R.id.submit_button) {
            val parameters = mapOf("symbol" to UiTools.input(view, R.id.symbol_input).uppercase(),
                "entry_price" to UiTools.input(view, R.id.entry_input),
                "target_price" to UiTools.input(view, R.id.target_input),
                "stop_price" to UiTools.input(view, R.id.stop_input), "visibility" to visibility)
            view.findViewById<View>(R.id.submit_button).isEnabled = false
            api.send(Request.Method.POST, "calls.php", parameters, {
                navigation.open("feed")
                activity.finish()
            }, { message, code ->
                view.findViewById<View>(R.id.submit_button).isEnabled = true
                showError(message, code)
            })
        }
    }
}
