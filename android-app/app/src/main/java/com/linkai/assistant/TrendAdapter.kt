package com.linkai.assistant

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.linkai.assistant.api.Trend

class TrendAdapter(
    private var trends: List<Trend>,
    private val onItemClick: (Trend) -> Unit
) : RecyclerView.Adapter<TrendAdapter.TrendViewHolder>() {

    class TrendViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvSource: TextView = view.findViewById(R.id.tvSource)
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvSummary: TextView = view.findViewById(R.id.tvSummary)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrendViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_trend, parent, false)
        return TrendViewHolder(view)
    }

    override fun onBindViewHolder(holder: TrendViewHolder, position: Int) {
        val trend = trends[position]
        holder.tvSource.text = trend.source
        holder.tvTitle.text = trend.title
        holder.tvSummary.text = trend.summary
        
        holder.itemView.setOnClickListener {
            onItemClick(trend)
        }
    }

    override fun getItemCount() = trends.size

    fun updateData(newTrends: List<Trend>) {
        trends = newTrends
        notifyDataSetChanged()
    }
}
