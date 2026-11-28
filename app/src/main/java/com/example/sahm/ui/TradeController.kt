package com.example.sahm.ui

import android.app.Activity
import android.app.AlertDialog
import android.view.View
import android.widget.EditText
import com.android.volley.Request
import com.example.sahm.R
import com.example.sahm.data.OutboxSync
import com.example.sahm.data.SahmDatabaseHelper
import com.example.sahm.data.TradeOutbox
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class TradeController(activity: Activity, view: View, database: SahmDatabaseHelper) : ScreenController(activity, view, database) {
    private val outbox = TradeOutbox(database)
    private var side = "buy"
    private var submittedId = 0L
    private var sending = false

    override fun bind() {
        view.findViewById<EditText>(R.id.symbol_input).setText(activity.intent.getStringExtra("symbol"))
        view.findViewById<EditText>(R.id.date_input).setText(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()))
        view.findViewById<EditText>(R.id.fees_input).setText("0")
        click(R.id.buy_button) { if (submittedId == 0L) { side = "buy"; updateSide() } }
        click(R.id.sell_button) { if (submittedId == 0L) { side = "sell"; updateSide() } }
        click(R.id.submit_button) { if (submittedId == 0L) save() else sync() }
        click(R.id.sync_button) { sync() }
        updateSide()
    }

    override fun refresh() { showPending() }

    private fun updateSide() {
        view.findViewById<View>(R.id.buy_button).isSelected = side == "buy"
        view.findViewById<View>(R.id.sell_button).isSelected = side == "sell"
        UiTools.text(view, R.id.buy_button, if (side == "buy") "✓ Buy" else "Buy")
        UiTools.text(view, R.id.sell_button, if (side == "sell") "✓ Sell" else "Sell")
    }

    private fun lockForm(locked: Boolean) {
        for (id in listOf(R.id.symbol_input, R.id.quantity_input, R.id.price_input, R.id.fees_input, R.id.date_input)) {
            view.findViewById<EditText>(id).isEnabled = !locked
        }
        UiTools.text(view, R.id.submit_button, if (locked) "Retry saved trade" else "Save trade")
    }

    private fun save() {
        if (sending) return
        val symbol = UiTools.input(view, R.id.symbol_input).uppercase()
        val quantity = UiTools.input(view, R.id.quantity_input).toIntOrNull()
        val price = UiTools.input(view, R.id.price_input).toDoubleOrNull()
        val fees = UiTools.input(view, R.id.fees_input).toDoubleOrNull()
        val date = UiTools.input(view, R.id.date_input)
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        formatter.isLenient = false
        val validDate = try {
            val parsed = formatter.parse(date)
            parsed != null && formatter.format(parsed) == date && date <= formatter.format(Date())
        } catch (error: java.text.ParseException) { false }
        if (!symbol.matches(Regex("[A-Z0-9]{1,12}")) || quantity == null || quantity !in 1..1000000 ||
            price == null || !price.isFinite() || price <= 0 || fees == null || !fees.isFinite() || fees < 0 || !validDate) {
            status("Enter a stock symbol, whole quantity, positive price, nonnegative fees and valid YYYY-MM-DD date.")
            return
        }
        val payload = JSONObject().put("client_id", UUID.randomUUID().toString())
            .put("symbol", symbol).put("side", side).put("quantity", quantity)
            .put("price", price).put("fees", fees).put("trade_date", date)
        submittedId = outbox.insert(session.userId(), payload)
        lockForm(true)
        sendTrade(submittedId, payload, true)
    }

    private fun sendTrade(localId: Long, payload: JSONObject, newlySubmitted: Boolean) {
        sending = true
        view.findViewById<View>(R.id.submit_button).isEnabled = false
        val parameters = mutableMapOf<String, String>()
        for (key in payload.keys()) parameters[key] = payload.get(key).toString()
        api.send(Request.Method.POST, "trades.php", parameters, {
            outbox.delete(localId, session.userId())
            sending = false
            navigation.open("profile")
            activity.finish()
        }, { message, code ->
            sending = false
            view.findViewById<View>(R.id.submit_button).isEnabled = true
            if (newlySubmitted && code in listOf(400, 404, 409)) {
                outbox.delete(localId, session.userId())
                submittedId = 0L
                lockForm(false)
                showError(message, code)
            } else {
                outbox.markError(localId, session.userId(), message)
                if (code == 401) showError(message, code)
                else status("Saved locally, not yet on the server. $message Use Retry or Sync pending trades.")
            }
            showPending()
        })
    }

    private fun sync() {
        if (sending) return
        sending = true
        status("Synchronizing pending trades…")
        OutboxSync(api, outbox).sync(session.userId(), { message ->
            sending = false
            if (submittedId > 0L) {
                view.findViewById<EditText>(R.id.quantity_input).text.clear()
                view.findViewById<EditText>(R.id.price_input).text.clear()
            }
            submittedId = 0L
            lockForm(false)
            status(message)
            showPending()
        }, { message, code ->
            sending = false
            showError(message, code)
            showPending()
        })
    }

    private fun showPending() {
        val items = JSONArray()
        for (trade in outbox.load(session.userId())) {
            items.put(JSONObject().put("local_id", trade.id).put("symbol", trade.payload.getString("symbol"))
                .put("detail", trade.payload.getString("side") + " " + trade.payload.getString("quantity")
                    + " shares • " + trade.payload.getString("trade_date") + "\n" + trade.error))
        }
        list(R.id.pending_list, items, { Pair(it.getString("symbol") + " • Pending locally", it.getString("detail")) }, { item ->
            AlertDialog.Builder(activity).setTitle("Pending trade")
                .setMessage("If a response was lost, check Transactions before discarding. Retry uses the same request ID.")
                .setNegativeButton("Cancel", null)
                .setNeutralButton("Discard local copy") { _, _ ->
                    if (!sending) {
                        val id = item.getLong("local_id")
                        outbox.delete(id, session.userId())
                        if (submittedId == id) { submittedId = 0L; lockForm(false) }
                        showPending()
                    }
                }
                .setPositiveButton("Retry all") { _, _ -> sync() }.show()
        })
    }
}
