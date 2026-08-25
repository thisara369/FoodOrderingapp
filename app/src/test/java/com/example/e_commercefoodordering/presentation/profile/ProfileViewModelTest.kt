package com.example.e_commercefoodordering.presentation.profile

import com.example.e_commercefoodordering.data.repository.AuthRepositoryImpl
import com.example.e_commercefoodordering.data.repository.OrderRepositoryImpl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    private lateinit var viewModel: ProfileViewModel
    private lateinit var authRepository: AuthRepositoryImpl
    private lateinit var orderRepository: OrderRepositoryImpl
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        authRepository = AuthRepositoryImpl()
        orderRepository = OrderRepositoryImpl()
        viewModel = ProfileViewModel(authRepository, orderRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun startEditing_initializesFieldsCorrectly() = runTest {
        advanceUntilIdle()
        val user = viewModel.currentUser.value
        assertNotNull(user)

        viewModel.startEditing()

        val state = viewModel.uiState.value
        assertTrue(state.isEditing)
        assertEquals(user?.name, state.editedName)
        assertEquals(user?.phone, state.editedPhone)
        assertEquals(user?.address, state.editedAddress)
    }

    @Test
    fun saveChanges_updatesUserAndExitsEditingMode() = runTest {
        advanceUntilIdle()
        viewModel.startEditing()
        
        val newName = "Updated Name"
        val newPhone = "+1 999 888 7777"
        val newAddress = "New Address"

        viewModel.onNameChange(newName)
        viewModel.onPhoneChange(newPhone)
        viewModel.onAddressChange(newAddress)
        
        viewModel.saveChanges()
        
        // Wait for potential delays (AuthRepositoryImpl has delay(300))
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isEditing)
        assertFalse(state.isLoading)
        
        val updatedUser = viewModel.currentUser.value
        assertEquals(newName, updatedUser?.name)
        assertEquals(newPhone, updatedUser?.phone)
        assertEquals(newAddress, updatedUser?.address)
    }

    @Test
    fun saveChanges_withEmptyName_showsError() = runTest {
        advanceUntilIdle()
        viewModel.startEditing()
        viewModel.onNameChange("")
        
        viewModel.saveChanges()
        
        val state = viewModel.uiState.value
        assertTrue(state.isEditing)
        assertNotNull(state.error)
        assertEquals("Name cannot be empty", state.error)
    }

    @Test
    fun cancelEditing_discardsChanges() = runTest {
        advanceUntilIdle()
        val originalName = viewModel.currentUser.value?.name
        
        viewModel.startEditing()
        viewModel.onNameChange("Changed Name")
        viewModel.cancelEditing()
        
        val state = viewModel.uiState.value
        assertFalse(state.isEditing)
        assertEquals(originalName, viewModel.currentUser.value?.name)
    }
}
