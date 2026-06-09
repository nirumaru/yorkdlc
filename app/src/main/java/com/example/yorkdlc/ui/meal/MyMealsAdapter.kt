package com.example.yorkdlc.ui.meal

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.yorkdlc.data.db.relation.MealWithItems
import com.example.yorkdlc.databinding.ItemMyMealBinding
import com.example.yorkdlc.ui.util.loadDrawable
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MyMealsAdapter(private val onClick: (MealWithItems) -> Unit) :
    ListAdapter<MealWithItems, MyMealsAdapter.VH>(DIFF) {

    private val fmt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    inner class VH(private val b: ItemMyMealBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(m: MealWithItems) {
            b.tvRestaurantName.text = m.restaurant.name
            b.tvDate.text = fmt.format(Date(m.meal.date))
            b.tvItemCount.text = "${m.items.size} item(s)"
            b.tvAvgScore.text = "%.1f★".format(m.averageScore)
            b.root.setOnClickListener { onClick(m) }
            b.ivRestaurantThumb.loadDrawable(m.restaurant.imageUrl)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemMyMealBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<MealWithItems>() {
            override fun areItemsTheSame(a: MealWithItems, b: MealWithItems) = a.meal.id == b.meal.id
            override fun areContentsTheSame(a: MealWithItems, b: MealWithItems) = a == b
        }
    }
}
