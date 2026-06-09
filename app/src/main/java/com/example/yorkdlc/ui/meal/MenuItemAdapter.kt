package com.example.yorkdlc.ui.meal

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.yorkdlc.data.db.entity.MenuItem
import com.example.yorkdlc.databinding.ItemMenuItemRecordBinding
import com.example.yorkdlc.ui.util.loadDrawable

class MenuItemAdapter(
    private val selections: MutableMap<Long, Pair<Int, Int>> // (flavourScore, priceScore)
) : ListAdapter<MenuItem, MenuItemAdapter.VH>(DIFF) {

    inner class VH(private val b: ItemMenuItemRecordBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: MenuItem) {
            b.tvName.text = item.name
            b.tvDescription.text = item.description
            b.tvPrice.text = "£%.2f".format(item.price)
            b.ivFood.loadDrawable(item.imageUrl)

            val selected = selections.containsKey(item.id)
            b.checkbox.setOnCheckedChangeListener(null)
            b.checkbox.isChecked = selected
            b.scoreContainer.visibility = if (selected) View.VISIBLE else View.GONE

            val (savedFlavour, savedPrice) = selections[item.id] ?: Pair(3, 3)
            b.seekFlavour.progress = savedFlavour - 1
            b.tvFlavourScore.text = savedFlavour.toString()
            b.seekPrice.progress = savedPrice - 1
            b.tvPriceScore.text = savedPrice.toString()

            b.checkbox.setOnCheckedChangeListener { _, checked ->
                if (checked) {
                    selections[item.id] = Pair(b.seekFlavour.progress + 1, b.seekPrice.progress + 1)
                    b.scoreContainer.visibility = View.VISIBLE
                } else {
                    selections.remove(item.id)
                    b.scoreContainer.visibility = View.GONE
                }
            }

            b.seekFlavour.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar, progress: Int, fromUser: Boolean) {
                    val score = progress + 1
                    b.tvFlavourScore.text = score.toString()
                    selections[item.id]?.let { selections[item.id] = it.copy(first = score) }
                }
                override fun onStartTrackingTouch(sb: SeekBar) {}
                override fun onStopTrackingTouch(sb: SeekBar) {}
            })

            b.seekPrice.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar, progress: Int, fromUser: Boolean) {
                    val score = progress + 1
                    b.tvPriceScore.text = score.toString()
                    selections[item.id]?.let { selections[item.id] = it.copy(second = score) }
                }
                override fun onStartTrackingTouch(sb: SeekBar) {}
                override fun onStopTrackingTouch(sb: SeekBar) {}
            })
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
