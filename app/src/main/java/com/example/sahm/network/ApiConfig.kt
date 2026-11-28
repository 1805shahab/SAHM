package com.example.sahm.network

import android.content.Context

object ApiConfig {
    const val DEFAULT_URL = "http://10.0.2.2/sahm_api/"

    fun baseUrl(context: Context): String {
        return context.getSharedPreferences("sahm_server", Context.MODE_PRIVATE)
            .getString("base_url", DEFAULT_URL) ?: DEFAULT_URL
    }

    fun save(context: Context, url: String) {
        context.getSharedPreferences("sahm_server", Context.MODE_PRIVATE)
            .edit().putString("base_url", url.trim().trimEnd('/') + "/").apply()
    }
}
