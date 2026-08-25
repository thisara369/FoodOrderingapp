package com.example.e_commercefoodordering.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.e_commercefoodordering.domain.model.FoodItem
import com.example.e_commercefoodordering.domain.repository.IFoodRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProductDetailUiState(
    val foodItem: FoodItem? = null,
    val quantity: Int = 1,
    val specialNotes: String = "",
    val isLoading: Boolean = true
) {
    val totalPrice: Double
        get() = (foodItem?.price ?: 0.0) * quantity
}

class ProductDetailViewModel(
    private val foodId: String,
    private val foodRepository: IFoodRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductDetailUiState())
    val uiState: StateFlow<ProductDetailUiState> = _uiState.asStateFlow()

    init {
        loadFoodDetails()
    }

    private fun loadFoodDetails() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val item = foodRepository.getFoodById(foodId)
            _uiState.update { it.copy(foodItem = item, isLoading = false) }
        }
    }

    fun increaseQuantity() {
        _uiState.update { it.copy(quantity = it.quantity + 1) }
    }

    fun decreaseQuantity() {
        _uiState.update {
            if (it.quantity > 1) it.copy(quantity = it.quantity - 1) else it
        }
    }

    fun onSpecialNotesChange(notes: String) {
        _uiState.update { it.copy(specialNotes = notes) }
    }

    fun toggleFavorite() {
        val currentItem = _uiState.value.foodItem ?: return
        viewModelScope.launch {
            foodRepository.toggleFavorite(currentItem.id)
            val updated = foodRepository.getFoodById(currentItem.id)
            _uiState.update { it.copy(foodItem = updated) }
        }
    }
}
