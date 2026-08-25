package com.example.e_commercefoodordering.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.e_commercefoodordering.domain.model.Order
import com.example.e_commercefoodordering.domain.model.User
import com.example.e_commercefoodordering.domain.repository.IAuthRepository
import com.example.e_commercefoodordering.domain.repository.IOrderRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val authRepository: IAuthRepository,
    private val orderRepository: IOrderRepository
) : ViewModel() {

    val currentUser: StateFlow<User?> = authRepository.currentUser
        .stateIn(viewModelScope, SharingStarted.Lazily, null)

    val orders: StateFlow<List<Order>> = orderRepository.getOrders()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun signOut(onSignedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.signOut()
            onSignedOut()
        }
    }
}
