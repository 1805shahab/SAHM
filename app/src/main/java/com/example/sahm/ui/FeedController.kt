package com.example.sahm.ui

import android.app.Activity
import android.view.View
import com.example.sahm.R
import com.example.sahm.data.SahmDatabaseHelper

class FeedController(activity: Activity, view: View, database: SahmDatabaseHelper) : ScreenController(activity, view, database) {
    private var mode = "theses"

    override fun bind() {
        click(R.id.theses_button) { mode = "theses"; refresh() }
        click(R.id.calls_button) { mode = "calls"; refresh() }
        click(R.id.mine_button) { mode = "mine"; refresh() }
    }

    override fun refresh() {
        view.findViewById<View>(R.id.theses_button)?.isSelected = mode == "theses"
        view.findViewById<View>(R.id.calls_button)?.isSelected = mode == "calls"
        view.findViewById<View>(R.id.mine_button)?.isSelected = mode == "mine"
        val requestedMode = mode
        val path = if (requestedMode == "calls") "calls.php" else "theses.php"
        api.get(path, if (requestedMode == "mine") mapOf("mine" to "1") else emptyMap(), { response ->
            if (requestedMode != mode) return@get
            val data = response.getJSONObject("data")
            val items = data.getJSONArray(if (requestedMode == "calls") "calls" else "theses")
            list(R.id.data_list, items, { item ->
                if (requestedMode == "calls") Pair(item.getString("full_name") + " • " + item.getString("symbol"),
                    "Entry " + UiTools.money(item.getDouble("entry_price")) + " • Target "
                        + UiTools.money(item.getDouble("target_price")) + " • Stop " + UiTools.money(item.getDouble("stop_price")))
                else Pair(item.getString("title"), item.getString("full_name") + " • " + item.getString("symbol")
                    + " • " + item.getString("sentiment") + " • " + item.getString("visibility"))
            }, { if (requestedMode == "calls") navigation.open("stock", symbol = it.getString("symbol"))
                else navigation.open("thesis", itemId = it.getInt("id")) })
            status(if (items.length() == 0) "Nothing posted yet. Add your first thesis or call."
                else "${items.length()} records loaded.")
        }, ::showError)
    }
}
