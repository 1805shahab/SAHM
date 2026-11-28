package com.example.sahm.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.sahm.R
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs
import kotlin.math.roundToInt

// Each candle is two ordinary XML Views in a RelativeLayout, bound by RecyclerView.
class CandleAdapter(private val bars: JSONArray, private val low: Double, private val high: Double,
    private val selected: (JSONObject) -> Unit) : RecyclerView.Adapter<CandleAdapter.Holder>() {
    private var selection = bars.length() - 1
    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val wick: View = view.findViewById(R.id.candle_wick)
        val body: View = view.findViewById(R.id.candle_body)
        val date: TextView = view.findViewById(R.id.candle_date)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        return Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_candle, parent, false))
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val bar = bars.getJSONObject(position)
        val density = holder.itemView.resources.displayMetrics.density
        val plot = (168 * density).roundToInt()
        fun y(price: Double): Int = (4 * density + (high - price) / (high - low) * plot).roundToInt()
        val open = bar.getDouble("open")
        val close = bar.getDouble("close")
        val color = holder.itemView.context.getColor(if (close >= open) R.color.green else R.color.orange)
        fun place(part: View, top: Int, bottom: Int, minimum: Int) {
            val params = part.layoutParams as RelativeLayout.LayoutParams
            params.topMargin = top
            params.height = maxOf(minimum, bottom - top)
            part.layoutParams = params
            part.setBackgroundColor(color)
        }
        place(holder.wick, y(bar.getDouble("high")), y(bar.getDouble("low")), 1)
        holder.wick.visibility = if (bar.optInt("range_known", 1) == 1) View.VISIBLE else View.INVISIBLE
        place(holder.body, y(maxOf(open, close)), y(minOf(open, close)), maxOf(2, density.roundToInt()))
        holder.date.text = if (position % 5 == 0 || position == bars.length() - 1) bar.getString("date").takeLast(2) else ""
        holder.itemView.isSelected = position == selection
        holder.itemView.contentDescription = bar.getString("date") + ": open " + open + ", close " + close
        holder.itemView.setOnClickListener {
            val previous = selection
            selection = holder.bindingAdapterPosition
            if (selection != RecyclerView.NO_POSITION) {
                notifyItemChanged(previous)
                notifyItemChanged(selection)
                selected(bars.getJSONObject(selection))
            }
        }
    }

    override fun getItemCount(): Int = bars.length()
}
