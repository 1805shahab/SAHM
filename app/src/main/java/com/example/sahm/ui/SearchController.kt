package com.example.sahm.ui

import android.app.Activity
import android.view.View
import com.example.sahm.R
import com.example.sahm.data.SahmDatabaseHelper

class SearchController(activity: Activity, view: View, database: SahmDatabaseHelper) : ScreenController(activity, view, database) {
    override fun bind() { click(R.id.search_button) { refresh() } }

    override fun refresh() {
        val query = UiTools.input(view, R.id.search_input)
        status("Search stocks, investors and public theses.")
        api.get("stocks.php", mapOf("q" to query), { response ->
            status(MarketLabels.response(response.getJSONObject("data")))
            list(R.id.data_list, response.getJSONObject("data").getJSONArray("stocks"),
                { Pair(it.getString("symbol"), it.getString("name") + " • " + UiTools.money(it.getDouble("price"))) },
                { navigation.open("stock", symbol = it.getString("symbol")) })
        }, ::showError)
        api.get("investors.php", mapOf("q" to query), { response ->
            list(R.id.investor_list, response.getJSONObject("data").getJSONArray("investors"),
                { Pair(it.getString("full_name"), "@" + it.getString("handle")) },
                { navigation.open("investor", itemId = it.getInt("id")) })
        }, ::showError)
        api.get("theses.php", mapOf("q" to query), { response ->
            list(R.id.thesis_list, response.getJSONObject("data").getJSONArray("theses"),
                { Pair(it.getString("title"), it.getString("symbol") + " • " + it.getString("full_name")) },
                { navigation.open("thesis", itemId = it.getInt("id")) })
        }, ::showError)
    }
}
