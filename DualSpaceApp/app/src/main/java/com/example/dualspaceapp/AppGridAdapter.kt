package com.example.dualspaceapp

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.dualspaceapp.data.AppItem
import com.example.dualspaceapp.databinding.ItemAppBinding

class AppGridAdapter(
    items: List<AppItem>,
    private val onClick: (AppItem) -> Unit
) : RecyclerView.Adapter<AppGridAdapter.VH>() {

    private val items: MutableList<AppItem> = items.toMutableList()

    fun submitList(newItems: List<AppItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    class VH(val binding: ItemAppBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemAppBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.binding.ivIcon.setImageDrawable(item.icon)
        holder.binding.tvLabel.text = item.label
        holder.binding.root.setOnClickListener { onClick(item) }
        holder.binding.root.setOnLongClickListener {
            // Long-press opens the app info page
            try {
                val ctx = holder.binding.root.context
                val intent = android.content.Intent(
                    android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    android.net.Uri.parse("package:${item.packageName}")
                )
                ctx.startActivity(intent)
            } catch (_: Exception) {
            }
            true
        }
    }

    override fun getItemCount(): Int = items.size
}
