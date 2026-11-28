package com.example.sahm.ui

import android.app.Activity
import android.content.Context
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.sahm.R
import com.example.sahm.network.ApiClient
import org.json.JSONObject
import java.util.Locale

class StockHistory(private val activity: Activity, private val view: View,
    private val api: ApiClient, private val symbol: String) {
    private var period = "1M"
    private val saved = activity.getSharedPreferences("sahm_price_history", Context.MODE_PRIVATE)

    fun bind() {
        for ((id, value) in mapOf(R.id.period_month to "1M", R.id.period_quarter to "3M", R.id.period_year to "1Y")) {
            view.findViewById<View>(id).setOnClickListener { period = value; refresh() }
        }
    }

    fun refresh() {
        val requested = period
        view.findViewById<View>(R.id.period_month).isSelected = period == "1M"
        view.findViewById<View>(R.id.period_quarter).isSelected = period == "3M"
        view.findViewById<View>(R.id.period_year).isSelected = period == "1Y"
        UiTools.text(view, R.id.chart_status, "Loading daily prices…")
        api.get("history.php", mapOf("symbol" to symbol, "period" to requested), { response ->
            if (period != requested) return@get
            val data = response.getJSONObject("data")
            saved.edit().putString(symbol + requested, data.toString()).apply()
            show(data, data.optBoolean("cached"))
        }, { _, _ ->
            if (period != requested) return@get
            val cached = saved.getString(symbol + requested, null)
            if (cached != null) show(JSONObject(cached), true)
            else {
                view.findViewById<RecyclerView>(R.id.chart_list).adapter = null
                UiTools.text(view, R.id.chart_selection, "No price history available")
                UiTools.text(view, R.id.chart_status, "Connect to your server to load daily prices. No sample prices are shown.")
            }
        })
    }

    private fun select(bar: JSONObject) {
        val high = if (bar.optInt("range_known", 1) == 1) UiTools.money(bar.getDouble("high")) else "—"
        val low = if (bar.optInt("range_known", 1) == 1) UiTools.money(bar.getDouble("low")) else "—"
        UiTools.text(view, R.id.chart_selection, bar.getString("date") + " · Close " + UiTools.money(bar.getDouble("close"))
            + "\nOpen " + UiTools.money(bar.getDouble("open")) + " · High " + high + " · Low " + low
            + "\nVolume " + (if (bar.isNull("volume")) "—" else String.format(Locale.US, "%,d", bar.optLong("volume"))))
    }

    private fun show(data: JSONObject, offline: Boolean) {
        val bars = data.getJSONArray("bars")
        val recycler = view.findViewById<RecyclerView>(R.id.chart_list)
        if (bars.length() == 0) {
            recycler.adapter = null
            UiTools.text(view, R.id.chart_selection, "No daily history available for this stock.")
            UiTools.text(view, R.id.chart_status, data.optString("attribution"))
            return
        }
        var low = Double.MAX_VALUE
        var high = 0.0
        for (index in 0 until bars.length()) {
            val bar = bars.getJSONObject(index)
            low = minOf(low, bar.getDouble("low"))
            high = maxOf(high, bar.getDouble("high"))
        }
        val padding = maxOf((high - low) * 0.08, high * 0.002)
        low -= padding
        high += padding
        UiTools.text(view, R.id.chart_high, String.format(Locale.US, "%.2f", high))
        UiTools.text(view, R.id.chart_mid, String.format(Locale.US, "%.2f", (low + high) / 2))
        UiTools.text(view, R.id.chart_low, String.format(Locale.US, "%.2f", low))
        recycler.layoutManager = LinearLayoutManager(activity, RecyclerView.HORIZONTAL, false)
        recycler.adapter = CandleAdapter(bars, low, high, ::select)
        recycler.scrollToPosition(bars.length() - 1)
        select(bars.getJSONObject(bars.length() - 1))
        UiTools.text(view, R.id.chart_status, (if (offline) "Saved history · " else "")
            + bars.getJSONObject(0).getString("date") + " → " + bars.getJSONObject(bars.length() - 1).getString("date")
            + "\nDaily sessions · gaps may exist · unadjusted\n" + data.optString("attribution"))
    }
}
