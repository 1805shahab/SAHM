package com.example.sahm.data

import android.content.Context
import org.json.JSONObject

class SessionPreferences(context: Context) {
    private val preferences = context.getSharedPreferences("sahm_session", Context.MODE_PRIVATE)

    fun userId(): Int = preferences.getInt("user_id", 0)
    fun sessionId(): String = preferences.getString("session_id", "") ?: ""
    fun isLoggedIn(): Boolean = userId() > 0 && sessionId().isNotEmpty()
    fun name(): String = preferences.getString("full_name", "") ?: ""

    fun saveLogin(data: JSONObject) {
        val user = data.getJSONObject("user")
        preferences.edit()
            .putInt("user_id", user.getInt("id"))
            .putString("full_name", user.getString("full_name"))
            .putString("session_id", data.getString("session_id"))
            .apply()
    }

    fun updateName(name: String) {
        preferences.edit().putString("full_name", name).apply()
    }

    fun clear() {
        preferences.edit().clear().apply()
    }
}
