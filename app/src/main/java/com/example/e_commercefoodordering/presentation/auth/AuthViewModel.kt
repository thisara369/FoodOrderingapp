package com.example.e_commercefoodordering.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.e_commercefoodordering.domain.model.User
import com.example.e_commercefoodordering.domain.repository.IAuthRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val name: String = "",
    val email: String = "user@example.com",
    val password: String = "password123",
    val isPasswordVisible: Boolean = false,
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

sealed interface AuthEvent {
    object NavigateToHome : AuthEvent
    data class ShowSnackbar(val message: String) : AuthEvent
}

class AuthViewModel(
    private val authRepository: IAuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _eventFlow = MutableSharedFlow<AuthEvent>()
    val eventFlow: SharedFlow<AuthEvent> = _eventFlow.asSharedFlow()

    val currentUser = authRepository.currentUser

    fun onNameChange(name: String) {
        _uiState.update { it.copy(name = name, nameError = null, errorMessage = null) }
    }

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, emailError = null, errorMessage = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, passwordError = null, errorMessage = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun signIn() {
        val state = _uiState.value
        val isEmailValid = state.email.contains("@") && state.email.contains(".")
        val isPasswordValid = state.password.length >= 6

        if (!isEmailValid || !isPasswordValid) {
            _uiState.update {
                it.copy(
                    emailError = if (!isEmailValid) "Please enter a valid email" else null,
                    passwordError = if (!isPasswordValid) "Password must be at least 6 characters" else null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.signIn(state.email, state.password)
            _uiState.update { it.copy(isLoading = false) }

            result.onSuccess {
                _eventFlow.emit(AuthEvent.NavigateToHome)
            }.onFailure { error ->
                _uiState.update { it.copy(errorMessage = error.message ?: "Authentication failed") }
                _eventFlow.emit(AuthEvent.ShowSnackbar(error.message ?: "Authentication failed"))
            }
        }
    }

    fun signUp() {
        val state = _uiState.value
        val isNameValid = state.name.trim().isNotEmpty()
        val isEmailValid = state.email.contains("@") && state.email.contains(".")
        val isPasswordValid = state.password.length >= 6

        if (!isNameValid || !isEmailValid || !isPasswordValid) {
            _uiState.update {
                it.copy(
                    nameError = if (!isNameValid) "Name cannot be empty" else null,
                    emailError = if (!isEmailValid) "Please enter a valid email" else null,
                    passwordError = if (!isPasswordValid) "Password must be at least 6 characters" else null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.signUp(state.name, state.email, state.password)
            _uiState.update { it.copy(isLoading = false) }

            result.onSuccess {
                _eventFlow.emit(AuthEvent.NavigateToHome)
            }.onFailure { error ->
                _uiState.update { it.copy(errorMessage = error.message ?: "Sign up failed") }
                _eventFlow.emit(AuthEvent.ShowSnackbar(error.message ?: "Sign up failed"))
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
        }
    }
}
