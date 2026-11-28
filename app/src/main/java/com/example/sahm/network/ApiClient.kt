package com.example.sahm.network

import android.app.Activity
import android.content.Context
import android.util.Log
import com.android.volley.DefaultRetryPolicy
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.example.sahm.data.SessionPreferences
import org.json.JSONException
import org.json.JSONObject
import java.net.URLEncoder

class ApiClient(private val context: Context, private val requestTag: Any) {
    fun get(
        path: String,
        parameters: Map<String, String> = emptyMap(),
        success: (JSONObject) -> Unit,
        failure: (String, Int) -> Unit
    ) {
        val query = parameters.entries.joinToString("&") {
            URLEncoder.encode(it.key, "UTF-8") + "=" + URLEncoder.encode(it.value, "UTF-8")
        }
        send(Request.Method.GET, path + if (query.isEmpty()) "" else "?$query", emptyMap(), success, failure)
    }

    fun send(
        method: Int,
        path: String,
        parameters: Map<String, String> = emptyMap(),
        success: (JSONObject) -> Unit,
        failure: (String, Int) -> Unit
    ) {
        if (!LocalNetworkPermission.isGranted(context)) {
            if (context is Activity) {
                LocalNetworkPermission.request(context)
            }
            failure("Allow SAHM's local-network permission, then try again.", 403)
            return
        }
        val request = object : StringRequest(
            method,
            ApiConfig.baseUrl(context) + path,
            { body ->
                try {
                    val response = JSONObject(body)
                    if (response.optInt("success") == 1) {
                        success(response)
                    } else {
                        failure(response.optString("msg", "Request failed."), 400)
                    }
                } catch (error: JSONException) {
                    failure("The server did not return valid JSON. Check the API URL and PHP logs.", 500)
                }
            },
            { error ->
                Log.w("SahmNetwork", "Request failed: " + error.javaClass.simpleName +
                    "; cause=" + error.cause?.javaClass?.simpleName)
                val status = error.networkResponse?.statusCode ?: 0
                var message = if (status == 0) {
                    "Cannot reach the server. Check XAMPP and the API server address."
                } else {
                    "Server request failed ($status)."
                }
                val bytes = error.networkResponse?.data
                if (bytes != null) {
                    try {
                        message = JSONObject(String(bytes, Charsets.UTF_8)).optString("msg", message)
                    } catch (ignored: JSONException) {
                        // HTML error pages are not shown as if they were JSON data.
                    }
                }
                failure(message, status)
            }
        ) {
            override fun getParams(): MutableMap<String, String> = parameters.toMutableMap()

            override fun getHeaders(): MutableMap<String, String> {
                val headers = mutableMapOf("Accept" to "application/json")
                val session = SessionPreferences(context).sessionId()
                if (session.isNotEmpty()) {
                    headers["Cookie"] = "SAHMSESSID=$session"
                }
                return headers
            }
        }
        request.tag = requestTag
        request.setShouldCache(false)
        // Retrying a write automatically can duplicate records after a lost response.
        request.retryPolicy = DefaultRetryPolicy(10000, 0, 1f)
        VolleyQueue.get(context).add(request)
    }

    fun cancel() {
        VolleyQueue.get(context).cancelAll(requestTag)
    }
}
