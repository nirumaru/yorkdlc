package com.example.yorkdlc.ui.meal

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.yorkdlc.data.db.relation.MealItemWithMenuItem
import com.example.yorkdlc.databinding.ItemMealDetailItemBinding

class MealItemAdapter : ListAdapter<MealItemWithMenuItem, MealItemAdapter.VH>(DIFF) {

    inner class VH(private val b: ItemMealDetailItemBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: MealItemWithMenuItem) {
            b.tvName.text = item.menuItem.name
            b.tvScore.text = "F:${item.mealItem.flavourScore}★ P:${item.mealItem.priceScore}★"
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemMealDetailItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<MealItemWithMenuItem>() {
            override fun areItemsTheSame(a: MealItemWithMenuItem, b: MealItemWithMenuItem) =
                a.mealItem.id == b.mealItem.id
            override fun areContentsTheSame(a: MealItemWithMenuItem, b: MealItemWithMenuItem) = a == b
        }
    }
}
