package com.akcijehr.app.adapter

import android.graphics.Color
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.akcijehr.app.databinding.ItemDealBinding
import com.akcijehr.app.model.Deal

class DealAdapter(
    private val onDealClick: (Deal) -> Unit
) : ListAdapter<Deal, DealAdapter.DealViewHolder>(DealDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DealViewHolder {
        val binding = ItemDealBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return DealViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DealViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class DealViewHolder(private val binding: ItemDealBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(deal: Deal) {
            binding.apply {
                tvEmoji.text = deal.emoji
                tvName.text = deal.name
                tvNewPrice.text = String.format("%.2f €", deal.newPrice)
                tvOldPrice.text = String.format("%.2f €", deal.oldPrice)
                tvOldPrice.paintFlags = tvOldPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                tvDiscount.text = "-${deal.discountPercent}%"
                tvValidUntil.text = "Do ${deal.validUntil}"
                tvStoreName.text = deal.store.displayName

                try {
                    val storeColor = Color.parseColor(deal.store.colorHex)
                    val storeBgColor = Color.parseColor(deal.store.bgColorHex)
                    tvStoreName.setTextColor(storeColor)
                    tvStoreName.backgroundTintList =
                        android.content.res.ColorStateList.valueOf(storeBgColor)
                } catch (e: Exception) { /* fallback */ }

                root.setOnClickListener { onDealClick(deal) }
            }
        }
    }

    class DealDiffCallback : DiffUtil.ItemCallback<Deal>() {
        override fun areItemsTheSame(oldItem: Deal, newItem: Deal) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Deal, newItem: Deal) = oldItem == newItem
    }
}
