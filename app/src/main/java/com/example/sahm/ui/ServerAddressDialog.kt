package com.example.sahm.ui

import android.app.Activity
import android.app.AlertDialog
import android.widget.EditText
import android.widget.Toast
import com.example.sahm.R
import com.example.sahm.data.SessionPreferences
import com.example.sahm.network.ApiConfig
import java.net.URI

object ServerAddressDialog {
    fun show(activity: Activity, changed: () -> Unit) {
        val form = activity.layoutInflater.inflate(R.layout.dialog_server_address, null)
        val input = form.findViewById<EditText>(R.id.server_input)
        input.setText(ApiConfig.baseUrl(activity))
        val dialog = AlertDialog.Builder(activity).setTitle("PHP API server")
            .setView(form).setNegativeButton("Cancel", null).setPositiveButton("Save", null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val url = input.text.toString().trim()
                val valid = try {
                    val uri = URI(url)
                    uri.scheme in listOf("http", "https") && !uri.host.isNullOrEmpty()
                        && uri.userInfo == null && uri.query == null && uri.fragment == null
                } catch (error: Exception) { false }
                if (!valid) {
                    Toast.makeText(activity, "Enter a complete http:// or https:// URL.", Toast.LENGTH_LONG).show()
                } else {
                    SessionPreferences(activity).clear()
                    ApiConfig.save(activity, url)
                    dialog.dismiss()
                    changed()
                }
            }
        }
        dialog.show()
    }
}
