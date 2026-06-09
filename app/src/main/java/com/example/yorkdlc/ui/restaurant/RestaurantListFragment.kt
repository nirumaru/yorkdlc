package com.example.yorkdlc.ui.restaurant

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
import com.example.yorkdlc.databinding.FragmentRestaurantListBinding
import kotlinx.coroutines.launch

class RestaurantListFragment : Fragment() {

    private var _b: FragmentRestaurantListBinding? = null
    private val b get() = _b!!
    private val vm: RestaurantListViewModel by viewModels {
        RestaurantListViewModel.factory((requireActivity().application as YorkDlcApplication).container.restaurantRepo)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        FragmentRestaurantListBinding.inflate(inflater, container, false).also { _b = it }.root

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val adapter = RestaurantAdapter { restaurant ->
            findNavController().navigate(
                R.id.action_list_to_detail,
                bundleOf("restaurantId" to restaurant.id)
            )
        }
        b.rvRestaurants.layoutManager = LinearLayoutManager(requireContext())
        b.rvRestaurants.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.restaurants.collect { list ->
                    adapter.submitList(list)
                    b.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
