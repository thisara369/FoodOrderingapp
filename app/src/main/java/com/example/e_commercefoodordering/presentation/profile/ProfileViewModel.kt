package com.example.e_commercefoodordering.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.e_commercefoodordering.domain.model.Order
import com.example.e_commercefoodordering.domain.model.User
import com.example.e_commercefoodordering.domain.repository.IAuthRepository
import com.example.e_commercefoodordering.domain.repository.IOrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isEditing: Boolean = false,
    val editedName: String = "",
    val editedPhone: String = "",
    val editedAddress: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

class ProfileViewModel(
    private val authRepository: IAuthRepository,
    private val orderRepository: IOrderRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    val currentUser: StateFlow<User?> = authRepository.currentUser
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val orders: StateFlow<List<Order>> = orderRepository.getOrders()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun startEditing() {
        val user = currentUser.value ?: return
        _uiState.update {
            it.copy(
                isEditing = true,
                editedName = user.name,
                editedPhone = user.phone,
                editedAddress = user.address,
                error = null
            )
        }
    }

    fun cancelEditing() {
        _uiState.update { it.copy(isEditing = false, error = null) }
    }

    fun onNameChange(name: String) {
        _uiState.update { it.copy(editedName = name) }
    }

    fun onPhoneChange(phone: String) {
        _uiState.update { it.copy(editedPhone = phone) }
    }

    fun onAddressChange(address: String) {
        _uiState.update { it.copy(editedAddress = address) }
    }

    fun saveChanges() {
        val user = currentUser.value ?: return
        val state = _uiState.value

        if (state.editedName.isBlank()) {
            _uiState.update { it.copy(error = "Name cannot be empty") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val updatedUser = user.copy(
                name = state.editedName,
                phone = state.editedPhone,
                address = state.editedAddress
            )
            val result = authRepository.updateUser(updatedUser)
            result.onSuccess {
                _uiState.update { it.copy(isEditing = false, isLoading = false) }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, error = e.message ?: "Failed to update profile") }
            }
        }
    }

    fun signOut(onSignedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.signOut()
            onSignedOut()
        }
    }
}
