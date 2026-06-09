package com.example.yorkdlc.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.yorkdlc.data.repository.AuthRepository
import com.example.yorkdlc.data.repository.AuthResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RegisterViewModel(private val repo: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow<AuthResult?>(null)
    val state: StateFlow<AuthResult?> = _state

    fun register(username: String, displayName: String, password: String, confirm: String) {
        if (username.isBlank() || displayName.isBlank() || password.isBlank()) {
            _state.value = AuthResult.Error("All fields are required")
            return
        }
        if (password != confirm) {
            _state.value = AuthResult.Error("Passwords do not match")
            return
        }
        viewModelScope.launch {
            _state.value = repo.register(username.trim(), displayName.trim(), password)
        }
    }

    companion object {
        fun factory(repo: AuthRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T = RegisterViewModel(repo) as T
            }
    }
}
