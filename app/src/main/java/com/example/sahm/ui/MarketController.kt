package com.example.sahm.ui

import android.app.Activity
import android.view.View
import com.example.sahm.R
import com.example.sahm.data.SahmDatabaseHelper
import com.example.sahm.data.StockCache
import com.example.sahm.models.Stock
import org.json.JSONArray
import org.json.JSONObject

class MarketController(activity: Activity, view: View, database: SahmDatabaseHelper,
    private val screen: String) : ScreenController(activity, view, database) {
    private val cache = StockCache(database)
    private var sector = "All"
    private var sort = "gainers"

    override fun bind() {
        click(R.id.search_button) { navigation.open("search") }
        click(R.id.refresh_button) { refresh() }
        click(R.id.banks_button) { sector = "Banks"; refresh() }
        click(R.id.all_button) { sector = "All"; refresh() }
        click(R.id.losers_button) { sort = "losers"; refresh() }
        click(R.id.gainers_button) { sort = "gainers"; refresh() }
    }

    override fun refresh() {
        view.findViewById<View>(R.id.all_button)?.isSelected = sector == "All"
        view.findViewById<View>(R.id.banks_button)?.isSelected = sector == "Banks"
        view.findViewById<View>(R.id.gainers_button)?.isSelected = sort == "gainers"
        view.findViewById<View>(R.id.losers_button)?.isSelected = sort == "losers"
        status("Loading…")
        val watchlist = screen == "watchlist"
        api.get(if (watchlist) "watchlist.php" else "stocks.php",
            if (watchlist) emptyMap() else mapOf("sector" to sector, "sort" to sort),
            { response ->
                val stocks = response.getJSONObject("data").getJSONArray("stocks")
                if (watchlist) cache.saveWatchlist(session.userId(), stocks) else cache.save(stocks)
                showStocks(stocks)
                status(if (stocks.length() == 0) "Your list is empty. Open a stock to add it."
                    else MarketLabels.response(response.getJSONObject("data")))
            },
            { message, code ->
                if (code == 0 || code == 503) {
                    val saved = if (watchlist) cache.loadWatchlist(session.userId()) else cache.load()
                    val filtered = JSONArray()
                    for (index in 0 until saved.length()) {
                        val item = saved.getJSONObject(index)
                        if (sector == "All" || item.optString("sector") == sector) filtered.put(item)
                    }
                    showStocks(filtered)
                    status(MarketLabels.cached(filtered))
                } else showError(message, code)
            })
        if (screen == "home") loadHome()
    }

    private fun showStocks(stocks: JSONArray) {
        val recycler = view.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.data_list)
        recycler.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(activity)
        recycler.isNestedScrollingEnabled = false
        recycler.adapter = StockListAdapter(stocks) { navigation.open("stock", symbol = it) }
    }

    private fun loadHome() {
        api.get("portfolio.php", success = { response ->
            val data = response.getJSONObject("data")
            UiTools.text(view, R.id.portfolio_value, UiTools.money(data.getDouble("value")))
            UiTools.text(view, R.id.portfolio_return, "Unrealized: " + UiTools.money(data.getDouble("profit"))
                + " • " + UiTools.percent(data.getDouble("return_percent")) + "\n" + MarketLabels.response(data))
        }, failure = { message, _ -> UiTools.text(view, R.id.portfolio_return, message) })
        api.get("investors.php", success = { response ->
            list(R.id.investor_list, response.getJSONObject("data").getJSONArray("investors"),
                { Pair(it.getString("full_name"), "@" + it.getString("handle") + " • " + it.getString("followers") + " followers") },
                { navigation.open("investor", itemId = it.getInt("id")) })
        }, failure = { _, _ -> })
    }
}
