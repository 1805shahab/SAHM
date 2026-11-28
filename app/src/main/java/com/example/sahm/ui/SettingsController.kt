package com.example.sahm.ui

import android.app.Activity
import android.app.AlertDialog
import android.view.View
import android.widget.Switch
import com.android.volley.Request
import com.example.sahm.R
import com.example.sahm.data.OutboxSync
import com.example.sahm.data.SahmDatabaseHelper
import com.example.sahm.data.TradeOutbox
import com.example.sahm.network.ApiConfig
import com.example.sahm.notifications.PushRegistration

class SettingsController(activity: Activity, view: View, database: SahmDatabaseHelper) : ScreenController(activity, view, database) {
    private var visibility = "private"
    private var syncing = false
    private var loading = false

    override fun bind() {
        view.findViewById<Switch>(R.id.push_switch).setOnCheckedChangeListener { _, checked ->
            if (!loading && checked) {
                if (PushRegistration.allowed(activity)) connectPush()
                else PushRegistration.requestPermission(activity)
            } else if (!loading && !checked) PushRegistration.disconnect(activity)
        }
        click(R.id.privacy_button) {
            val choices = arrayOf("public", "followers", "private")
            AlertDialog.Builder(activity).setTitle("Who can see your positions?")
                .setItems(choices) { _, index ->
                    visibility = choices[index]
                    UiTools.text(view, R.id.privacy_button, "Positions: $visibility")
                }.show()
        }
        click(R.id.save_settings_button) { saveSettings() }
        click(R.id.api_server_button) {
            api.cancel()
            ServerAddressDialog.show(activity) { navigation.open("login", clearHistory = true) }
        }
        click(R.id.password_button) { changePassword() }
        click(R.id.sync_button) {
            if (!syncing) {
                syncing = true
                OutboxSync(api, TradeOutbox(database)).sync(session.userId(), {
                    syncing = false
                    status(it)
                }, { message, code -> syncing = false; showError(message, code) })
            }
        }
        click(R.id.logout_button) {
            if (!syncing) {
                PushRegistration.disconnect(activity)
                api.send(Request.Method.POST, "auth/logout.php", mapOf("installation_id" to PushRegistration.installation(activity)), success = { logoutLocally() }, failure = { _, _ -> logoutLocally() })
            }
        }
    }

    override fun refresh() {
        UiTools.text(view, R.id.server_label, ApiConfig.baseUrl(activity))
        api.get("settings.php", success = { response ->
            val settings = response.getJSONObject("data")
            visibility = settings.getString("positions_visibility")
            UiTools.text(view, R.id.privacy_button, "Positions: $visibility")
            loading = true
            view.findViewById<Switch>(R.id.push_switch).isChecked = settings.optInt("push_enabled") == 1 && PushRegistration.enabled(activity) && PushRegistration.allowed(activity)
            loading = false
            view.findViewById<Switch>(R.id.alerts_switch).isChecked = settings.getInt("in_app_alerts") == 1
            status("Manage account visibility and activity notifications.")
        }, failure = ::showError)
    }

    private fun saveSettings() {
        val alerts = if (view.findViewById<Switch>(R.id.alerts_switch).isChecked) "1" else "0"
        val values = mutableMapOf("positions_visibility" to visibility, "in_app_alerts" to alerts)
        if (PushRegistration.enabled(activity) && view.findViewById<Switch>(R.id.push_switch).isChecked) {
            values["push_enabled"] = "1"
        }
        api.send(Request.Method.PUT, "settings.php", values,
            { status("Settings saved.") }, ::showError)
    }

    override fun permissionResult(requestCode: Int, granted: Boolean) {
        if (requestCode != PushRegistration.PERMISSION_REQUEST) return
        if (granted) connectPush()
        else {
            loading = true
            view.findViewById<Switch>(R.id.push_switch).isChecked = false
            loading = false
            status("Notifications are blocked. You can allow them in Android settings.")
        }
    }

    private fun connectPush() {
        status("Connecting this device to Firebase…")
        PushRegistration.register(activity) { success, message ->
            loading = true
            view.findViewById<Switch>(R.id.push_switch).isChecked = success
            loading = false
            PushRegistration.setEnabled(activity, success)
            status(message)
            if (success) saveSettings()
        }
    }

    private fun logoutLocally() {
        PushRegistration.disconnect(activity)
        session.clear()
        navigation.open("welcome", clearHistory = true)
    }

    private fun changePassword() {
        val form = activity.layoutInflater.inflate(R.layout.dialog_password, null)
        val dialog = AlertDialog.Builder(activity).setTitle("Change password").setView(form)
            .setNegativeButton("Cancel", null).setPositiveButton("Change", null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val old = UiTools.input(form, R.id.old_password_input)
                val new = UiTools.input(form, R.id.new_password_input)
                api.send(Request.Method.PUT, "auth/password.php", mapOf("old_password" to old, "new_password" to new), {
                    dialog.dismiss()
                    status("Password changed.")
                }, ::showError)
            }
        }
        dialog.show()
    }
}
