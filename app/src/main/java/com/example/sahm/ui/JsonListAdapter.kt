package com.example.sahm.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.sahm.R
import org.json.JSONArray
import org.json.JSONObject

// A basic RecyclerView adapter. The row's actual UI is in item_data_row.xml.
class JsonListAdapter(
    private val items: JSONArray,
    private val format: (JSONObject) -> Pair<String, String>,
    private val clicked: (JSONObject) -> Unit
) : RecyclerView.Adapter<JsonListAdapter.Holder>() {
    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.row_title)
        val detail: TextView = view.findViewById(R.id.row_detail)
        val avatar: TextView = view.findViewById(R.id.row_avatar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        return Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_data_row, parent, false))
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = items.getJSONObject(position)
        val display = format(item)
        holder.title.text = display.first
        holder.detail.text = display.second
        holder.avatar.text = display.first.take(2).uppercase()
        holder.itemView.setOnClickListener { clicked(item) }
    }

    override fun getItemCount(): Int = items.length()
}
