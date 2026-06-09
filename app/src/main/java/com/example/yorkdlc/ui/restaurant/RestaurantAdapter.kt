package com.example.yorkdlc.ui.restaurant

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.yorkdlc.data.db.entity.Restaurant
import com.example.yorkdlc.databinding.ItemRestaurantBinding
import com.example.yorkdlc.ui.util.loadDrawable

class RestaurantAdapter(private val onClick: (Restaurant) -> Unit) :
    ListAdapter<Restaurant, RestaurantAdapter.VH>(DIFF) {

    inner class VH(private val b: ItemRestaurantBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(r: Restaurant) {
            b.tvName.text = r.name
            b.tvCuisine.text = r.cuisine
            b.tvAddress.text = r.address
            b.root.setOnClickListener { onClick(r) }
            b.ivRestaurant.loadDrawable(r.imageUrl)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemRestaurantBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Restaurant>() {
            override fun areItemsTheSame(a: Restaurant, b: Restaurant) = a.id == b.id
            override fun areContentsTheSame(a: Restaurant, b: Restaurant) = a == b
        }
    }
}
