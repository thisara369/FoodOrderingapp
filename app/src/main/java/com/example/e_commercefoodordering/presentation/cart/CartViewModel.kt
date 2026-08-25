package com.example.e_commercefoodordering.presentation.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.e_commercefoodordering.domain.model.CartItem
import com.example.e_commercefoodordering.domain.model.FoodItem
import com.example.e_commercefoodordering.domain.model.PromoCode
import com.example.e_commercefoodordering.domain.repository.IFoodRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.max

data class CartUiState(
    val items: List<CartItem> = emptyList(),
    val appliedPromoCode: PromoCode? = null,
    val promoInputText: String = "",
    val promoError: String? = null,
    val promoSuccessMessage: String? = null
) {
    val itemCount: Int
        get() = items.sumOf { it.quantity }

    val subtotal: Double
        get() = items.sumOf { it.totalPrice }

    val discount: Double
        get() {
            val promo = appliedPromoCode ?: return 0.0
            return if (subtotal >= promo.minOrderAmount) {
                (subtotal * promo.discountPercent) / 100.0
            } else {
                0.0
            }
        }

    val deliveryFee: Double
        get() {
            if (items.isEmpty()) return 0.0
            return if (subtotal >= 30.0) 0.0 else 2.99
        }

    val tax: Double
        get() {
            if (items.isEmpty()) return 0.0
            val taxableAmount = max(0.0, subtotal - discount)
            return taxableAmount * 0.08 // 8% tax
        }

    val total: Double
        get() {
            if (items.isEmpty()) return 0.0
            return max(0.0, subtotal - discount) + deliveryFee + tax
        }
}

sealed interface CartUiEvent {
    data class ShowMessage(val message: String) : CartUiEvent
}

class CartViewModel(
    private val foodRepository: IFoodRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CartUiState())
    val uiState: StateFlow<CartUiState> = _uiState.asStateFlow()

    private val _eventFlow = MutableSharedFlow<CartUiEvent>()
    val eventFlow: SharedFlow<CartUiEvent> = _eventFlow.asSharedFlow()

    fun addItem(foodItem: FoodItem, quantity: Int = 1, notes: String = "") {
        _uiState.update { current ->
            val existingIndex = current.items.indexOfFirst { it.foodItem.id == foodItem.id }
            val newItems = if (existingIndex != -1) {
                current.items.mapIndexed { index, item ->
                    if (index == existingIndex) {
                        item.copy(
                            quantity = item.quantity + quantity,
                            specialInstructions = if (notes.isNotBlank()) notes else item.specialInstructions
                        )
                    } else item
                }
            } else {
                current.items + CartItem(foodItem = foodItem, quantity = quantity, specialInstructions = notes)
            }
            current.copy(items = newItems)
        }
        viewModelScope.launch {
            _eventFlow.emit(CartUiEvent.ShowMessage("Added ${foodItem.name} to cart"))
        }
    }

    fun updateQuantity(foodItemId: String, newQuantity: Int) {
        _uiState.update { current ->
            val newItems = if (newQuantity <= 0) {
                current.items.filterNot { it.foodItem.id == foodItemId }
            } else {
                current.items.map { item ->
                    if (item.foodItem.id == foodItemId) item.copy(quantity = newQuantity) else item
                }
            }
            current.copy(items = newItems)
        }
    }

    fun removeItem(foodItemId: String) {
        _uiState.update { current ->
            current.copy(items = current.items.filterNot { it.foodItem.id == foodItemId })
        }
    }

    fun clearCart() {
        _uiState.update { CartUiState() }
    }

    fun onPromoInputChanged(code: String) {
        _uiState.update { it.copy(promoInputText = code, promoError = null, promoSuccessMessage = null) }
    }

    fun applyPromoCode() {
        val code = _uiState.value.promoInputText.trim()
        if (code.isBlank()) {
            _uiState.update { it.copy(promoError = "Please enter a promo code") }
            return
        }

        val promo = foodRepository.validatePromoCode(code)
        if (promo != null) {
            if (_uiState.value.subtotal < promo.minOrderAmount) {
                _uiState.update {
                    it.copy(promoError = "Order minimum \$${promo.minOrderAmount.toInt()} required for this code")
                }
            } else {
                _uiState.update {
                    it.copy(
                        appliedPromoCode = promo,
                        promoError = null,
                        promoSuccessMessage = "Promo '${promo.code}' applied! (${promo.discountPercent.toInt()}% off)"
                    )
                }
            }
        } else {
            _uiState.update { it.copy(promoError = "Invalid promo code. Try DISCOUNT10 or FEAST20") }
        }
    }

    fun removePromoCode() {
        _uiState.update { it.copy(appliedPromoCode = null, promoInputText = "", promoSuccessMessage = null) }
    }
}
