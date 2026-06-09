package com.example.yorkdlc.ui.restaurant

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.yorkdlc.data.db.entity.MenuItem
import com.example.yorkdlc.databinding.ItemMenuItemRecordBinding
import com.example.yorkdlc.ui.util.loadDrawable

class MenuItemReadAdapter : ListAdapter<MenuItem, MenuItemReadAdapter.VH>(DIFF) {

    inner class VH(private val b: ItemMenuItemRecordBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: MenuItem) {
            b.checkbox.visibility = View.GONE
            b.scoreContainer.visibility = View.GONE
            b.tvName.text = item.name
            b.tvDescription.text = item.description
            b.tvPrice.text = "£%.2f".format(item.price)
            b.ivFood.loadDrawable(item.imageUrl)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemMenuItemRecordBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<MenuItem>() {
            override fun areItemsTheSame(a: MenuItem, b: MenuItem) = a.id == b.id
            override fun areContentsTheSame(a: MenuItem, b: MenuItem) = a == b
        }
    }
}
