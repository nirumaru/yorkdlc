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
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.yorkdlc.R
import com.example.yorkdlc.YorkDlcApplication
import com.example.yorkdlc.databinding.FragmentMealConfirmationBinding
import kotlinx.coroutines.launch

class MealConfirmationFragment : Fragment() {

    private var _b: FragmentMealConfirmationBinding? = null
    private val b get() = _b!!
    private val mealId: Long by lazy { requireArguments().getLong("mealId") }
    private val vm: MealDetailViewModel by viewModels {
        MealDetailViewModel.factory(mealId, (requireActivity().application as YorkDlcApplication).container.mealRepo)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        FragmentMealConfirmationBinding.inflate(inflater, container, false).also { _b = it }.root

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val adapter = MealItemAdapter()
        b.rvItems.layoutManager = LinearLayoutManager(requireContext())
        b.rvItems.adapter = adapter

        b.btnBackToRestaurants.setOnClickListener {
            findNavController().navigate(R.id.action_confirmation_to_restaurants)
        }
        b.btnViewMyMeals.setOnClickListener {
            findNavController().navigate(R.id.action_confirmation_to_myMeals)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.meal.collect { meal -> meal?.let { adapter.submitList(it.items) } }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
