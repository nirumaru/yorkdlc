package com.example.yorkdlc.ui.meal

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.yorkdlc.R
import com.example.yorkdlc.YorkDlcApplication
import com.example.yorkdlc.databinding.FragmentMyMealsBinding
import kotlinx.coroutines.launch

class MyMealsFragment : Fragment() {

    private var _b: FragmentMyMealsBinding? = null
    private val b get() = _b!!
    private val vm: MyMealsViewModel by viewModels {
        val c = (requireActivity().application as YorkDlcApplication).container
        MyMealsViewModel.factory(c.authRepo, c.mealRepo)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        FragmentMyMealsBinding.inflate(inflater, container, false).also { _b = it }.root

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val adapter = MyMealsAdapter { meal ->
            findNavController().navigate(
                R.id.action_myMeals_to_detail,
                bundleOf("mealId" to meal.meal.id)
            )
        }
        b.rvMeals.layoutManager = LinearLayoutManager(requireContext())
        b.rvMeals.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.meals.collect { list ->
                    adapter.submitList(list)
                    b.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
