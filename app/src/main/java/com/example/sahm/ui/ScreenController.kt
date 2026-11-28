package com.example.sahm.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.sahm.R
import com.example.sahm.data.SahmDatabaseHelper
import com.example.sahm.data.SessionPreferences
import com.example.sahm.navigation.ScreenNavigator
import com.example.sahm.network.ApiClient
import org.json.JSONArray
import org.json.JSONObject

open class ScreenController(
    protected val activity: Activity,
    protected val view: View,
    protected val database: SahmDatabaseHelper
) {
    protected val api = ApiClient(activity, this)
    protected val session = SessionPreferences(activity)
    protected val navigation = ScreenNavigator(activity)

    open fun bind() {}
    open fun refresh() {}
    open fun pause() {}
    open fun permissionResult(requestCode: Int, granted: Boolean) {}
    open fun activityResult(requestCode: Int, resultCode: Int, data: Intent?) {}
    open fun saveState(state: Bundle) {}
    open fun restoreState(state: Bundle?) {}
    open fun destroy() { api.cancel() }

    protected fun status(message: String) {
        view.findViewById<TextView>(R.id.status_view)?.text = message
    }

    protected fun showError(message: String, code: Int) {
        status(message)
        Toast.makeText(activity, message, Toast.LENGTH_LONG).show()
        if (code == 401 && session.isLoggedIn()) {
            session.clear()
            navigation.open("login", clearHistory = true)
        }
    }

    protected fun list(
        id: Int,
        data: JSONArray,
        format: (JSONObject) -> Pair<String, String>,
        clicked: (JSONObject) -> Unit
    ) {
        val recycler = view.findViewById<RecyclerView>(id)
        recycler.layoutManager = LinearLayoutManager(activity)
        recycler.isNestedScrollingEnabled = false
        recycler.adapter = JsonListAdapter(data, format, clicked)
    }

    protected fun click(id: Int, action: () -> Unit) {
        view.findViewById<View>(id)?.setOnClickListener { action() }
    }
}
