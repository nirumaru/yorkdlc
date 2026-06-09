package com.example.yorkdlc.ui.meal

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.yorkdlc.YorkDlcApplication
import com.example.yorkdlc.databinding.FragmentMealDetailBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MealDetailFragment : Fragment() {

    private var _b: FragmentMealDetailBinding? = null
    private val b get() = _b!!
    private val mealId: Long by lazy { requireArguments().getLong("mealId") }
    private val vm: MealDetailViewModel by viewModels {
        MealDetailViewModel.factory(mealId, (requireActivity().application as YorkDlcApplication).container.mealRepo)
    }
    private val fmt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        FragmentMealDetailBinding.inflate(inflater, container, false).also { _b = it }.root

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val adapter = MealItemAdapter()
        b.rvItems.layoutManager = LinearLayoutManager(requireContext())
        b.rvItems.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.meal.collect { meal ->
                    meal ?: return@collect
                    b.tvRestaurantName.text = meal.restaurant.name
                    b.tvDate.text = fmt.format(Date(meal.meal.date))
                    b.tvNotes.text = meal.meal.notes
                    b.tvNotes.visibility = if (meal.meal.notes.isBlank()) View.GONE else View.VISIBLE
                    b.tvAvgScore.text = "Flavour: %.1f★  Price: %.1f★".format(meal.averageFlavour, meal.averagePrice)
                    adapter.submitList(meal.items)
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
