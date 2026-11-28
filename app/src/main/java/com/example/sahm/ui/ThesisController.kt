package com.example.sahm.ui

import android.app.Activity
import android.app.AlertDialog
import android.view.View
import android.widget.EditText
import com.android.volley.Request
import com.example.sahm.R
import com.example.sahm.data.SahmDatabaseHelper

class ThesisController(activity: Activity, view: View, database: SahmDatabaseHelper) : ScreenController(activity, view, database) {
    private val thesisId = activity.intent.getIntExtra("item_id", 0)
    private var liked = false

    override fun bind() {
        click(R.id.like_button) {
            api.send(if (liked) Request.Method.DELETE else Request.Method.POST, "likes.php",
                mapOf("thesis_id" to thesisId.toString()), { refresh() }, ::showError)
        }
        click(R.id.comment_button) {
            val body = UiTools.input(view, R.id.comment_input)
            if (body.isEmpty()) { status("Write a comment first."); return@click }
            api.send(Request.Method.POST, "comments.php", mapOf("thesis_id" to thesisId.toString(), "body" to body), {
                view.findViewById<EditText>(R.id.comment_input).text.clear()
                refresh()
            }, ::showError)
        }
        click(R.id.edit_button) { navigation.open("new_thesis", itemId = thesisId) }
        click(R.id.delete_button) {
            AlertDialog.Builder(activity).setTitle("Delete thesis?")
                .setMessage("This will also remove its comments and likes.")
                .setNegativeButton("Cancel", null).setPositiveButton("Delete") { _, _ ->
                    api.send(Request.Method.DELETE, "theses.php", mapOf("id" to thesisId.toString()), {
                        activity.finish()
                    }, ::showError)
                }.show()
        }
    }

    override fun refresh() {
        if (thesisId == 0) { status("Open a thesis from the feed."); return }
        api.get("theses.php", mapOf("id" to thesisId.toString()), { response ->
            val thesis = response.getJSONObject("data").getJSONObject("thesis")
            UiTools.text(view, R.id.thesis_title, thesis.getString("title"))
            UiTools.text(view, R.id.thesis_author, thesis.getString("full_name") + " • "
                + thesis.getString("symbol") + " • " + thesis.getString("sentiment"))
            UiTools.text(view, R.id.thesis_body, thesis.getString("body"))
            liked = thesis.optInt("is_liked") == 1
            UiTools.text(view, R.id.like_button, (if (liked) "Unlike" else "Like") + " • " + thesis.getString("likes"))
            val own = thesis.getInt("user_id") == session.userId()
            view.findViewById<View>(R.id.edit_button).visibility = if (own) View.VISIBLE else View.GONE
            view.findViewById<View>(R.id.delete_button).visibility = if (own) View.VISIBLE else View.GONE
            status(thesis.getString("visibility") + " • " + thesis.getString("created_at"))
        }, ::showError)
        api.get("comments.php", mapOf("thesis_id" to thesisId.toString()), { response ->
            list(R.id.comment_list, response.getJSONObject("data").getJSONArray("comments"),
                { Pair(it.getString("full_name"), it.getString("body")) }, {})
        }, ::showError)
    }
}
