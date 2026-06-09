package com.example.yorkdlc.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.yorkdlc.R
import com.example.yorkdlc.YorkDlcApplication
import com.example.yorkdlc.data.repository.AuthResult
import com.example.yorkdlc.databinding.FragmentLoginBinding
import kotlinx.coroutines.launch

class LoginFragment : Fragment() {

    private var _b: FragmentLoginBinding? = null
    private val b get() = _b!!
    private val vm: LoginViewModel by viewModels {
        LoginViewModel.factory((requireActivity().application as YorkDlcApplication).container.authRepo)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        FragmentLoginBinding.inflate(inflater, container, false).also { _b = it }.root

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        b.btnLogin.setOnClickListener {
            vm.login(b.etUsername.text.toString(), b.etPassword.text.toString())
        }
        b.tvGoRegister.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_register)
        }

        // Show biometric button only when a user is already stored
        val biometricAvailable = BiometricManager.from(requireContext())
            .canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK) ==
                BiometricManager.BIOMETRIC_SUCCESS
        b.btnBiometric.visibility = if (biometricAvailable && vm.hasSavedUser()) View.VISIBLE else View.GONE

        b.btnBiometric.setOnClickListener { launchBiometricPrompt() }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.state.collect { result ->
                    when (result) {
                        is AuthResult.Success -> findNavController().navigate(R.id.action_login_to_restaurants)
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

    private fun launchBiometricPrompt() {
        val executor = ContextCompat.getMainExecutor(requireContext())
        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                vm.loginBiometric()
            }
            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                b.tvError.visibility = View.VISIBLE
                b.tvError.text = errString
            }
            override fun onAuthenticationFailed() {
                b.tvError.visibility = View.VISIBLE
                b.tvError.text = getString(R.string.biometric_not_available)
            }
        }
        val prompt = BiometricPrompt(this, executor, callback)
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(getString(R.string.biometric_prompt_title))
            .setSubtitle(getString(R.string.biometric_prompt_subtitle))
            .setNegativeButtonText(getString(android.R.string.cancel))
            .build()
        prompt.authenticate(info)
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
