package com.example.yorkdlc.ui.auth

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
import com.example.yorkdlc.R
import com.example.yorkdlc.YorkDlcApplication
import com.example.yorkdlc.data.repository.AuthResult
import com.example.yorkdlc.databinding.FragmentRegisterBinding
import kotlinx.coroutines.launch

class RegisterFragment : Fragment() {

    private var _b: FragmentRegisterBinding? = null
    private val b get() = _b!!
    private val vm: RegisterViewModel by viewModels {
        RegisterViewModel.factory((requireActivity().application as YorkDlcApplication).container.authRepo)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        FragmentRegisterBinding.inflate(inflater, container, false).also { _b = it }.root

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        b.btnRegister.setOnClickListener {
            vm.register(
                b.etUsername.text.toString(),
                b.etDisplayName.text.toString(),
                b.etPassword.text.toString(),
                b.etConfirmPassword.text.toString()
            )
        }
        b.tvGoLogin.setOnClickListener { findNavController().popBackStack() }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.state.collect { result ->
                    when (result) {
                        is AuthResult.Success -> findNavController().navigate(R.id.action_register_to_restaurants)
                        is AuthResult.Error -> {
                            b.tvError.visibility = View.VISIBLE
                            b.tvError.text = result.message
                        }
                        null -> {}
                    }
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
