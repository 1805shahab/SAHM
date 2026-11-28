package com.example.sahm.ui

import android.app.Activity
import android.view.View
import com.example.sahm.R
import com.example.sahm.data.SahmDatabaseHelper

class InvestorsController(activity: Activity, view: View, database: SahmDatabaseHelper) : ScreenController(activity, view, database) {
    override fun refresh() {
        api.get("investors.php", success = { response ->
            val items = response.getJSONObject("data").getJSONArray("investors")
            list(R.id.investor_list, items,
                { Pair(it.getString("full_name"), "@" + it.getString("handle") + " • " + it.getString("followers") + " followers") },
                { navigation.open("investor", itemId = it.getInt("id")) })
            status(if (items.length() == 0) "No investors yet." else "Ranked by follower count • no live investment rankings")
        }, failure = ::showError)
    }
}
