package com.example.sahm.models

import org.json.JSONObject

data class Stock(
    val symbol: String,
    val name: String,
    val sector: String,
    val price: Double,
    val changePercent: Double,
    val shariah: Int,
    val priceSource: String = "sample",
    val priceAsOf: String = "",
    val priceFetchedAt: Long = 0
) {
    fun toJson(): JSONObject {
        return JSONObject().put("symbol", symbol).put("name", name)
            .put("sector", sector).put("price", price)
            .put("change_percent", changePercent).put("is_shariah", shariah)
            .put("price_source", priceSource).put("price_as_of", priceAsOf)
            .put("price_fetched_at", priceFetchedAt)
    }

    companion object {
        fun fromJson(value: JSONObject): Stock {
            return Stock(value.getString("symbol"), value.getString("name"),
                value.getString("sector"), value.getDouble("price"),
                value.getDouble("change_percent"), value.optInt("is_shariah"),
                value.optString("price_source", "sample"), value.optString("price_as_of", ""),
                value.optLong("price_fetched_at", 0))
        }
    }
}
