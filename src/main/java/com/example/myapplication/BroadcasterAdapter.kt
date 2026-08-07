// ================================================================
// 23. src/main/java/.../BroadcasterAdapter.kt
// ================================================================
package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class BroadcasterAdapter(
    private val onItemClick: (BroadcasterItem) -> Unit
) : RecyclerView.Adapter<BroadcasterAdapter.ViewHolder>() {

    private var items: List<BroadcasterItem> = emptyList()

    fun updateList(newItems: List<BroadcasterItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_broadcaster, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.bind(item, onItemClick)
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameText: TextView = itemView.findViewById(R.id.broadcasterName)
        private val ipText: TextView = itemView.findViewById(R.id.broadcasterIp)
        private val statusText: TextView = itemView.findViewById(R.id.broadcasterStatus)

        fun bind(item: BroadcasterItem, onClick: (BroadcasterItem) -> Unit) {
            nameText.text = item.name
            ipText.text = item.ip
            statusText.text = if (item.isLive) "● LIVE" else "○ offline"
            statusText.setTextColor(
                if (item.isLive) {
                    itemView.context.getColor(R.color.accent_green)
                } else {
                    itemView.context.getColor(R.color.text_muted)
                }
            )

            itemView.setOnClickListener {
                if (item.isLive) onClick(item)
            }
        }
    }
}