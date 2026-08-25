package com.example.e_commercefoodordering.presentation.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.e_commercefoodordering.domain.model.CartItem
import com.example.e_commercefoodordering.domain.model.Order
import com.example.e_commercefoodordering.domain.model.PaymentMethod
import com.example.e_commercefoodordering.domain.model.User
import com.example.e_commercefoodordering.domain.repository.IOrderRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class CheckoutUiState(
    val fullName: String = "",
    val streetAddress: String = "",
    val cityZip: String = "",
    val phoneNumber: String = "",
    val deliveryNotes: String = "",
    val selectedPaymentMethod: PaymentMethod = PaymentMethod.CREDIT_CARD,
    val isPlacingOrder: Boolean = false,
    val placedOrder: Order? = null,
    val addressError: String? = null,
    val phoneError: String? = null
)

sealed interface CheckoutEvent {
    data class OrderPlacedSuccessfully(val order: Order) : CheckoutEvent
    data class ShowError(val message: String) : CheckoutEvent
}

class CheckoutViewModel(
    private val orderRepository: IOrderRepository,
    currentUser: User?
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        CheckoutUiState(
            fullName = currentUser?.name ?: "Alex Johnson",
            streetAddress = currentUser?.address ?: "742 Evergreen Terrace",
            cityZip = "Springfield, OR 97477",
            phoneNumber = currentUser?.phone ?: "+1 (555) 234-5678"
        )
    )
    val uiState: StateFlow<CheckoutUiState> = _uiState.asStateFlow()

    private val _eventFlow = MutableSharedFlow<CheckoutEvent>()
    val eventFlow: SharedFlow<CheckoutEvent> = _eventFlow.asSharedFlow()

    fun onAddressChange(address: String) {
        _uiState.update { it.copy(streetAddress = address, addressError = null) }
    }

    fun onCityZipChange(cityZip: String) {
        _uiState.update { it.copy(cityZip = cityZip) }
    }

    fun onPhoneChange(phone: String) {
        _uiState.update { it.copy(phoneNumber = phone, phoneError = null) }
    }

    fun onDeliveryNotesChange(notes: String) {
        _uiState.update { it.copy(deliveryNotes = notes) }
    }

    fun onPaymentMethodSelect(method: PaymentMethod) {
        _uiState.update { it.copy(selectedPaymentMethod = method) }
    }

    fun placeOrder(
        items: List<CartItem>,
        subtotal: Double,
        deliveryFee: Double,
        tax: Double,
        discount: Double,
        total: Double,
        onSuccess: () -> Unit
    ) {
        val state = _uiState.value
        val isAddressValid = state.streetAddress.trim().isNotEmpty()
        val isPhoneValid = state.phoneNumber.trim().isNotEmpty()

        if (!isAddressValid || !isPhoneValid) {
            _uiState.update {
                it.copy(
                    addressError = if (!isAddressValid) "Delivery address is required" else null,
                    phoneError = if (!isPhoneValid) "Contact phone number is required" else null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isPlacingOrder = true) }
            val generatedOrderId = "ORD-${(10000..99999).random()}"
            val fullAddress = "${state.streetAddress}, ${state.cityZip}".trim().removeSuffix(",")

            val order = Order(
                id = generatedOrderId,
                items = items,
                subtotal = subtotal,
                deliveryFee = deliveryFee,
                tax = tax,
                discount = discount,
                total = total,
                deliveryAddress = fullAddress,
                paymentMethod = state.selectedPaymentMethod,
                timestamp = System.currentTimeMillis(),
                status = "Confirmed & Preparing"
            )

            val result = orderRepository.placeOrder(order)
            _uiState.update { it.copy(isPlacingOrder = false, placedOrder = order) }

            result.onSuccess {
                onSuccess()
                _eventFlow.emit(CheckoutEvent.OrderPlacedSuccessfully(order))
            }.onFailure { error ->
                _eventFlow.emit(CheckoutEvent.ShowError(error.message ?: "Failed to place order"))
            }
        }
    }

    fun dismissSuccessDialog() {
        _uiState.update { it.copy(placedOrder = null) }
    }
}
