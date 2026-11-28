package com.example.sahm.network

import android.content.Context
import com.android.volley.RequestQueue
import com.android.volley.toolbox.Volley

// One RequestQueue uses the application context (Volley lecture, page 10).
object VolleyQueue {
    private var queue: RequestQueue? = null

    fun get(context: Context): RequestQueue {
        if (queue == null) {
            queue = Volley.newRequestQueue(context.applicationContext)
        }
        return queue!!
    }
}
