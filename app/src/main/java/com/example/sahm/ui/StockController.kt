package com.example.sahm.ui

import android.app.Activity
import android.view.View
import com.android.volley.Request
import com.example.sahm.R
import com.example.sahm.data.SahmDatabaseHelper
import com.example.sahm.data.StockCache
import com.example.sahm.models.Stock

class StockController(activity: Activity, view: View, database: SahmDatabaseHelper) : ScreenController(activity, view, database) {
    private val symbol = activity.intent.getStringExtra("symbol").orEmpty().ifEmpty { "MEBL" }
    private var watching = false
    private val history = StockHistory(activity, view, api, symbol)

    override fun bind() {
        history.bind()
        click(R.id.record_button) { navigation.open("record", symbol) }
        click(R.id.call_button) { navigation.open("call", symbol) }
        click(R.id.watchlist_button) {
            api.send(if (watching) Request.Method.DELETE else Request.Method.POST, "watchlist.php",
                mapOf("symbol" to symbol), { watching = !watching; updateWatchButton(); status(it.getString("msg")) }, ::showError)
        }
    }

    override fun refresh() {
        history.refresh()
        api.get("stocks.php", mapOf("symbol" to symbol), { response ->
            val items = response.getJSONObject("data").getJSONArray("stocks")
            if (items.length() == 0) { status("Stock not found."); return@get }
            StockCache(database).save(items)
            display(Stock.fromJson(items.getJSONObject(0)))
            status(MarketLabels.response(response.getJSONObject("data")))
        }, { message, code ->
            if (code == 0 || code == 503) {
                val items = StockCache(database).load(symbol)
                if (items.length() > 0) {
                    val stock = Stock.fromJson(items.getJSONObject(0))
                    display(stock)
                    status(MarketLabels.stock(stock, offline = true))
                } else {
                    status(message)
                }
            } else showError(message, code)
        })
        api.get("watchlist.php", success = { response ->
            val items = response.getJSONObject("data").getJSONArray("stocks")
            watching = false
            for (index in 0 until items.length()) {
                if (items.getJSONObject(index).getString("symbol") == symbol) watching = true
            }
            updateWatchButton()
        }, failure = { _, _ -> })
    }

    private fun updateWatchButton() {
        UiTools.text(view, R.id.watchlist_button, if (watching) "Remove from watchlist" else "Add to watchlist")
    }

    private fun display(stock: Stock) {
        view.findViewById<android.widget.TextView>(R.id.stock_change).setTextColor(activity.getColor(
            if (stock.changePercent >= 0) R.color.green else R.color.orange))
        UiTools.text(view, R.id.stock_name, stock.symbol + " • " + stock.name)
        UiTools.text(view, R.id.stock_price, UiTools.money(stock.price))
        UiTools.text(view, R.id.stock_change, UiTools.percent(stock.changePercent) + " • " + stock.sector)
    }
}
