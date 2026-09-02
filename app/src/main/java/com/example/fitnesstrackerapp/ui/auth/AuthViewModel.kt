package com.example.fitnesstrackerapp.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitnesstrackerapp.data.local.UserEntity
import com.example.fitnesstrackerapp.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val user: UserEntity) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("Ju lutem plotësoni të gjitha fushat!")
            return
        }

        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val user = repository.loginUser(email, password)
            if (user != null) {
                _authState.value = AuthState.Success(user)
            } else {
                _authState.value = AuthState.Error("Email ose fjalëkalim i pasaktë!")
            }
        }
    }

    fun register(username: String, email: String, password: String) {
        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("Ju lutem plotësoni të gjitha fushat!")
            return
        }

        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val newUser = UserEntity(username = username, email = email, passwordHash = password)
            repository.registerUser(newUser)
            _authState.value = AuthState.Success(newUser)
        }
    }
}