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
import com.example.yorkdlc.databinding.FragmentRestaurantDetailBinding
import com.example.yorkdlc.ui.util.loadDrawable
import kotlinx.coroutines.launch

class RestaurantDetailFragment : Fragment() {

    private var _b: FragmentRestaurantDetailBinding? = null
    private val b get() = _b!!
    private val restaurantId: Long by lazy { requireArguments().getLong("restaurantId") }
    private val vm: RestaurantDetailViewModel by viewModels {
        val c = (requireActivity().application as YorkDlcApplication).container
        RestaurantDetailViewModel.factory(restaurantId, c.restaurantRepo, c.mealRepo, c.authRepo)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        FragmentRestaurantDetailBinding.inflate(inflater, container, false).also { _b = it }.root

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val menuAdapter = MenuItemReadAdapter()
        val prevAdapter = PreviousMealAdapter { meal ->
            findNavController().navigate(
                R.id.action_detail_to_mealDetail,
                bundleOf("mealId" to meal.meal.id)
            )
        }

        b.rvMenu.layoutManager = LinearLayoutManager(requireContext())
        b.rvMenu.adapter = menuAdapter
        b.rvPreviousMeals.layoutManager = LinearLayoutManager(requireContext())
        b.rvPreviousMeals.adapter = prevAdapter

        b.btnRecordMeal.setOnClickListener {
            val rid = vm.state.value.restaurant?.id ?: return@setOnClickListener
            findNavController().navigate(
                R.id.action_detail_to_record,
                bundleOf("restaurantId" to rid)
            )
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.state.collect { s ->
                    b.tvName.text = s.restaurant?.name ?: ""
                    b.tvCuisine.text = s.restaurant?.cuisine ?: ""
                    b.tvAddress.text = s.restaurant?.address ?: ""
                    b.tvAvgScore.text = if (s.flavourAverage > 0)
                        "Your avg flavour score: %.1f★".format(s.flavourAverage)
                    else "No meals recorded yet"
                    b.ivHero.loadDrawable(s.restaurant?.imageUrl ?: "")
                    menuAdapter.submitList(s.menuItems)
                    prevAdapter.submitList(s.previousMeals)
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
