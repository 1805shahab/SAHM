package com.example.sahm.ui

import android.app.Activity
import android.util.Patterns
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import com.android.volley.Request
import com.example.sahm.R
import com.example.sahm.data.SahmDatabaseHelper

class AuthController(activity: Activity, view: View, database: SahmDatabaseHelper,
    private val register: Boolean) : ScreenController(activity, view, database) {

    override fun bind() {
        click(R.id.submit_button) { submit() }
        click(R.id.api_server_button) {
            api.cancel()
            ServerAddressDialog.show(activity) { status("Server address saved. You can log in now.") }
        }
    }

    override fun refresh() {
        status("Checking server connection…")
        api.get("health.php", success = {
            status("Connected to server. Enter your account details.")
        }, failure = ::showError)
    }

    private fun submit() {
        val email = UiTools.input(view, R.id.email_input)
        val password = UiTools.input(view, R.id.password_input)
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            view.findViewById<EditText>(R.id.email_input).apply {
                error = "Enter a valid email address"
                requestFocus()
            }
            return
        }
        if (password.length < 8) {
            view.findViewById<EditText>(R.id.password_input).apply {
                error = "Use at least 8 characters"
                requestFocus()
            }
            return
        }
        val parameters = mutableMapOf("email" to email, "password" to password)
        if (register) {
            val name = UiTools.input(view, R.id.name_input)
            if (name.isEmpty() || !view.findViewById<CheckBox>(R.id.terms_checkbox).isChecked) {
                status("Enter your name and accept the terms to continue.")
                return
            }
            parameters["full_name"] = name
        }
        val button = view.findViewById<View>(R.id.submit_button)
        button.isEnabled = false
        status("Contacting server…")
        api.send(Request.Method.POST, if (register) "auth/register.php" else "auth/login.php", parameters,
            { response ->
                session.saveLogin(response.getJSONObject("data"))
                navigation.open(if (register) "setup" else "home", clearHistory = true)
            },
            { message, code ->
                button.isEnabled = true
                showError(message, code)
            })
    }
}
