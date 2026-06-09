package com.example.yorkdlc.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.yorkdlc.data.repository.AuthRepository
import com.example.yorkdlc.data.repository.AuthResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LoginViewModel(private val repo: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow<AuthResult?>(null)
    val state: StateFlow<AuthResult?> = _state

    fun login(username: String, password: String) = viewModelScope.launch {
        _state.value = repo.login(username, password)
    }

    fun loginBiometric() = viewModelScope.launch {
        _state.value = repo.loginBiometric()
    }

    fun hasSavedUser(): Boolean = repo.currentUserId != -1L

    companion object {
        fun factory(repo: AuthRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T = LoginViewModel(repo) as T
            }
    }
}
