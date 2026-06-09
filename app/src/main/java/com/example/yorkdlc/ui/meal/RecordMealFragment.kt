package com.example.yorkdlc.ui.meal

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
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
import com.example.yorkdlc.databinding.FragmentRecordMealBinding
import kotlinx.coroutines.launch

class RecordMealFragment : Fragment() {

    private var _b: FragmentRecordMealBinding? = null
    private val b get() = _b!!
    private val restaurantId: Long by lazy { requireArguments().getLong("restaurantId") }
    private val vm: RecordMealViewModel by viewModels {
        val c = (requireActivity().application as YorkDlcApplication).container
        RecordMealViewModel.factory(restaurantId, c.restaurantRepo, c.mealRepo, c.authRepo)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        FragmentRecordMealBinding.inflate(inflater, container, false).also { _b = it }.root

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val adapter = MenuItemAdapter(vm.selections)
        b.rvMenuItems.layoutManager = LinearLayoutManager(requireContext())
        b.rvMenuItems.adapter = adapter

        b.btnSave.setOnClickListener { vm.save(b.etNotes.text.toString()) }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.menuItems.collect { adapter.submitList(it) }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.state.collect { state ->
                    when (state) {
                        is RecordMealState.Success ->
                            findNavController().navigate(
                                R.id.action_record_to_confirmation,
                                bundleOf("mealId" to state.mealId)
                            )
                        is RecordMealState.Error ->
                            Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                        RecordMealState.Idle -> {}
                    }
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
