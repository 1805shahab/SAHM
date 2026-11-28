package com.example.sahm.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.sahm.R
import com.example.sahm.models.Stock
import org.json.JSONArray

class StockListAdapter(private val items: JSONArray, private val clicked: (String) -> Unit) :
    RecyclerView.Adapter<StockListAdapter.Holder>() {
    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val initials: TextView = view.findViewById(R.id.stock_initials)
        val symbol: TextView = view.findViewById(R.id.stock_symbol)
        val name: TextView = view.findViewById(R.id.stock_name)
        val price: TextView = view.findViewById(R.id.stock_price)
        val change: TextView = view.findViewById(R.id.stock_change)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        return Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_stock, parent, false))
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val stock = Stock.fromJson(items.getJSONObject(position))
        holder.initials.text = stock.symbol.take(2)
        holder.symbol.text = stock.symbol
        holder.name.text = stock.name
        holder.price.text = UiTools.money(stock.price)
        holder.change.text = UiTools.percent(stock.changePercent)
        holder.change.setTextColor(holder.itemView.context.getColor(if (stock.changePercent >= 0) R.color.green else R.color.orange))
        holder.itemView.setOnClickListener { clicked(stock.symbol) }
    }

    override fun getItemCount(): Int = items.length()
}
