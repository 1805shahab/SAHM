package com.example.sahm.ui

import com.example.sahm.models.Stock
import org.json.JSONArray
import org.json.JSONObject

object MarketLabels {
    fun response(data: JSONObject): String {
        return data.optJSONObject("market")?.optString("message") ?: "Saved prices. Source information unavailable."
    }

    fun stock(stock: Stock, offline: Boolean = false): String {
        if (stock.priceSource != "psx_lens") {
            return "Sample price • market data is not available for this stock yet."
        }
        return (if (offline) "Offline • saved delayed price" else "Delayed session price") +
            " | Session: " + stock.priceAsOf + " | Data by PSX Lens (psxlens.com)"
    }

    fun cached(items: JSONArray): String {
        if (items.length() == 0) return "Offline • no saved prices available."
        var sourced = 0
        for (index in 0 until items.length()) {
            if (items.getJSONObject(index).optString("price_source") == "psx_lens") sourced++
        }
        return if (sourced == 0) "Offline • cached sample prices only."
        else "Offline • saved delayed prices | Data by PSX Lens (psxlens.com)" +
            if (sourced < items.length()) " | Some rows are sample prices." else ""
    }
}
