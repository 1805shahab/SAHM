package com.example.sahm.ui

import android.app.Activity
import android.view.View
import com.android.volley.Request
import com.example.sahm.R
import com.example.sahm.data.SahmDatabaseHelper

class NotificationsController(activity: Activity, view: View, database: SahmDatabaseHelper) : ScreenController(activity, view, database) {
    override fun bind() {
        click(R.id.read_button) { api.send(Request.Method.PUT, "notifications.php", success = { refresh() }, failure = ::showError) }
    }

    override fun refresh() {
        api.get("notifications.php", success = { response ->
            val items = response.getJSONObject("data").getJSONArray("notifications")
            list(R.id.data_list, items, { Pair((if (it.optInt("is_read") == 0) "● " else "") + it.getString("message"), it.getString("created_at")) }, {
                val destination = it.getString("screen")
                if (destination in setOf("feed", "thesis", "investor")) navigation.open(destination, itemId = it.getInt("item_id"))
            })
            status(if (items.length() == 0) "No notifications yet." else "In-app notifications. No OS push service is used.")
        }, failure = ::showError)
    }
}
