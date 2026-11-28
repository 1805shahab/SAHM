package com.example.sahm.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class ScreenContentAdapter(
    private val layout: Int,
    private val ready: (View) -> Unit
) : RecyclerView.Adapter<ScreenContentAdapter.Holder>() {
    class Holder(view: View) : RecyclerView.ViewHolder(view)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context).inflate(layout, parent, false)
        ready(view)
        return Holder(view)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {}
    override fun getItemCount(): Int = 1
}
