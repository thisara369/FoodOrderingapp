package com.example.e_commercefoodordering

import com.example.e_commercefoodordering.data.local.MockDataSource
import com.example.e_commercefoodordering.data.repository.AuthRepositoryImpl
import com.example.e_commercefoodordering.data.repository.FoodRepositoryImpl
import com.example.e_commercefoodordering.presentation.auth.AuthViewModel
import com.example.e_commercefoodordering.presentation.cart.CartViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FoodOrderingUnitTest {

    private lateinit var foodRepository: FoodRepositoryImpl
    private lateinit var authRepository: AuthRepositoryImpl
    private lateinit var cartViewModel: CartViewModel
    private lateinit var authViewModel: AuthViewModel

    @Before
    fun setUp() {
        foodRepository = FoodRepositoryImpl()
        authRepository = AuthRepositoryImpl()
        cartViewModel = CartViewModel(foodRepository)
        authViewModel = AuthViewModel(authRepository)
    }

    @Test
    fun cart_addItemAndCalculateSubtotal() {
        val item1 = MockDataSource.foodItems[0] // price: 11.99
        val item2 = MockDataSource.foodItems[1] // price: 13.50

        cartViewModel.addItem(item1, 2)
        cartViewModel.addItem(item2, 1)

        val state = cartViewModel.uiState.value
        assertEquals(3, state.itemCount)
        assertEquals(37.48, state.subtotal, 0.01)
        // Subtotal > 30, so delivery fee is 0.0
        assertEquals(0.0, state.deliveryFee, 0.01)
    }

    @Test
    fun cart_applyPromoCodeDiscount() {
        val item = MockDataSource.foodItems[0] // price: 11.99
        cartViewModel.addItem(item, 3) // subtotal: 35.97

        cartViewModel.onPromoInputChanged("FEAST20")
        cartViewModel.applyPromoCode()

        val state = cartViewModel.uiState.value
        assertNotNull(state.appliedPromoCode)
        assertEquals("FEAST20", state.appliedPromoCode?.code)
        // 20% discount on 35.97 = 7.194
        assertEquals(7.194, state.discount, 0.01)
    }

    @Test
    fun cart_deliveryFeeUnderThreshold() {
        val item = MockDataSource.foodItems[0] // price: 11.99
        cartViewModel.addItem(item, 1)

        val state = cartViewModel.uiState.value
        assertEquals(2.99, state.deliveryFee, 0.01)
    }

    @Test
    fun auth_validationRequiresValidEmailAndPassword() {
        authViewModel.onEmailChange("invalidemail")
        authViewModel.onPasswordChange("123")
        authViewModel.signIn()

        val state = authViewModel.uiState.value
        assertNotNull(state.emailError)
        assertNotNull(state.passwordError)
    }
}
