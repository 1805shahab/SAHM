package com.example.sahm.ui

import android.app.Activity
import android.view.View
import com.android.volley.Request
import com.example.sahm.R
import com.example.sahm.data.SahmDatabaseHelper

class ProfileController(activity: Activity, view: View, database: SahmDatabaseHelper,
    private val ownProfile: Boolean) : ScreenController(activity, view, database) {
    private val owner = if (ownProfile) session.userId() else activity.intent.getIntExtra("item_id", 0)
    private var following = false
    private var showTrades = false

    override fun bind() {
        click(R.id.positions_button) { showTrades = false; loadPortfolio() }
        click(R.id.transactions_button) { showTrades = true; loadPortfolio() }
        click(R.id.follow_button) {
            api.send(if (following) Request.Method.DELETE else Request.Method.POST, "follows.php",
                mapOf("id" to owner.toString()), { refresh() }, ::showError)
        }
    }

    override fun refresh() {
        if (owner == 0) { status("Open an investor from Discover."); return }
        api.get("profile.php", mapOf("id" to owner.toString()), { response ->
            val user = response.getJSONObject("data").getJSONObject("user")
            UiTools.text(view, R.id.profile_name, user.getString("full_name"))
            UiTools.text(view, R.id.profile_handle, "@" + user.getString("handle"))
            UiTools.text(view, R.id.profile_bio, user.optString("bio") + "\n" + user.optString("city"))
            UiTools.text(view, R.id.profile_stats, user.getString("followers") + " followers • "
                + user.getString("following") + " following • " + user.getString("thesis_count") + " public theses")
            ProfilePhotos.load(api, view, owner, user.getString("full_name"))
            following = user.optInt("is_following") == 1
            UiTools.text(view, R.id.follow_button, if (following) "Unfollow" else "Follow")
            view.findViewById<View>(R.id.follow_button)?.visibility = if (owner == session.userId()) View.GONE else View.VISIBLE
            status("Profile loaded.")
        }, ::showError)
        loadPortfolio()
    }

    private fun loadPortfolio() {
        view.findViewById<View>(R.id.positions_button)?.isSelected = !showTrades
        view.findViewById<View>(R.id.transactions_button)?.isSelected = showTrades
        if (showTrades && ownProfile) {
            api.get("trades.php", success = { response ->
                if (!showTrades) return@get
                val items = response.getJSONObject("data").getJSONArray("trades")
                list(R.id.data_list, items, { Pair(it.getString("side").uppercase() + " " + it.getString("symbol"),
                    it.getString("quantity") + " shares • " + UiTools.money(it.getDouble("price")) + " • " + it.getString("trade_date")) }, {})
                status("${items.length()} recorded trades. Pending local trades are shown on Record a trade.")
            }, failure = ::showError)
            return
        }
        api.get("portfolio.php", mapOf("id" to owner.toString()), { response ->
            val data = response.getJSONObject("data")
            UiTools.text(view, R.id.portfolio_value, UiTools.money(data.getDouble("value")))
            UiTools.text(view, R.id.portfolio_return, "Unrealized: " + UiTools.money(data.getDouble("profit"))
                + " • Realized: " + UiTools.money(data.getDouble("realized_profit")) + "\n" + MarketLabels.response(data))
            if (showTrades) return@get
            list(R.id.data_list, data.getJSONArray("positions"), {
                Pair(it.getString("symbol") + " • " + UiTools.money(it.getDouble("value")),
                    it.getString("quantity") + " shares • Average " + UiTools.money(it.getDouble("average_price"))
                        + " • " + UiTools.percent(it.getDouble("return_percent")))
            }, { navigation.open("stock", symbol = it.getString("symbol")) })
        }, { message, code ->
            list(R.id.data_list, org.json.JSONArray(), { Pair("", "") }, {})
            UiTools.text(view, R.id.portfolio_value, "Unavailable")
            UiTools.text(view, R.id.portfolio_return, message)
            if (code == 401) showError(message, code)
        })
    }
}
