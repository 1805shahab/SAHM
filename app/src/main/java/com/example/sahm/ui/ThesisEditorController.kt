package com.example.sahm.ui

import android.app.Activity
import android.view.View
import android.widget.EditText
import com.android.volley.Request
import com.example.sahm.R
import com.example.sahm.data.DraftStore
import com.example.sahm.data.SahmDatabaseHelper
import org.json.JSONObject

class ThesisEditorController(activity: Activity, view: View, database: SahmDatabaseHelper) : ScreenController(activity, view, database) {
    private val drafts = DraftStore(database)
    private var thesisId = activity.intent.getIntExtra("item_id", 0)
    private var published = false
    private var loaded = false
    private var sentiment = "bullish"
    private var visibility = "public"

    override fun bind() {
        click(R.id.bullish_button) { sentiment = "bullish"; updateChoices() }
        click(R.id.bearish_button) { sentiment = "bearish"; updateChoices() }
        click(R.id.visibility_button) { visibility = if (visibility == "public") "private" else "public"; updateChoices() }
        click(R.id.submit_button) { publish() }
    }

    override fun refresh() {
        if (loaded) return
        if (thesisId > 0) {
            api.get("theses.php", mapOf("id" to thesisId.toString()), { response ->
                val item = response.getJSONObject("data").getJSONObject("thesis")
                if (item.getInt("user_id") != session.userId()) { status("You can edit only your own thesis."); return@get }
                fill(item)
                loaded = true
            }, ::showError)
        } else {
            val draft = drafts.load(session.userId())
            if (draft != null) {
                thesisId = draft.optInt("id")
                fill(draft)
            } else {
                loaded = true
                updateChoices()
            }
            loaded = true
            status("Draft is saved on this device when you leave this screen.")
        }
    }

    private fun fill(item: JSONObject) {
        for ((id, key) in mapOf(R.id.symbol_input to "symbol", R.id.title_input to "title", R.id.body_input to "body")) {
            view.findViewById<EditText>(id).setText(item.optString(key))
        }
        sentiment = item.optString("sentiment", "bullish")
        visibility = item.optString("visibility", "public")
        updateChoices()
    }

    private fun updateChoices() {
        UiTools.text(view, R.id.visibility_button, "Visibility: $visibility (tap to change)")
        UiTools.text(view, R.id.bullish_button, if (sentiment == "bullish") "✓ Bullish" else "Bullish")
        UiTools.text(view, R.id.bearish_button, if (sentiment == "bearish") "✓ Bearish" else "Bearish")
    }

    private fun values(): JSONObject {
        return JSONObject().put("id", thesisId)
            .put("symbol", UiTools.input(view, R.id.symbol_input).uppercase())
            .put("title", UiTools.input(view, R.id.title_input))
            .put("body", UiTools.input(view, R.id.body_input))
            .put("sentiment", sentiment).put("visibility", visibility)
    }

    override fun pause() {
        if (!published && loaded) drafts.save(session.userId(), values())
    }

    private fun publish() {
        if (!loaded) { status("Wait until the thesis has loaded."); return }
        val data = values()
        val parameters = mutableMapOf<String, String>()
        for (key in data.keys()) parameters[key] = data.get(key).toString()
        if (parameters["title"].isNullOrBlank() || parameters["body"].isNullOrBlank()) {
            status("Enter a title and thesis text."); return
        }
        drafts.save(session.userId(), data)
        view.findViewById<View>(R.id.submit_button).isEnabled = false
        api.send(if (thesisId == 0) Request.Method.POST else Request.Method.PUT, "theses.php", parameters, {
            published = true
            drafts.delete(session.userId())
            navigation.open("thesis", itemId = it.getJSONObject("data").getInt("id"))
            activity.finish()
        }, { message, code ->
            view.findViewById<View>(R.id.submit_button).isEnabled = true
            showError(message + " Your draft remains saved locally.", code)
        })
    }
}
