package com.example.e_commercefoodordering

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.rememberNavController
import com.example.e_commercefoodordering.core.theme.FoodOrderingTheme
import com.example.e_commercefoodordering.data.repository.AuthRepositoryImpl
import com.example.e_commercefoodordering.data.repository.FoodRepositoryImpl
import com.example.e_commercefoodordering.data.repository.OrderRepositoryImpl
import com.example.e_commercefoodordering.domain.repository.IAuthRepository
import com.example.e_commercefoodordering.domain.repository.IFoodRepository
import com.example.e_commercefoodordering.domain.repository.IOrderRepository
import com.example.e_commercefoodordering.navigation.AppNavGraph
import com.example.e_commercefoodordering.presentation.auth.AuthViewModel
import com.example.e_commercefoodordering.presentation.cart.CartViewModel
import com.example.e_commercefoodordering.presentation.home.HomeViewModel
import com.example.e_commercefoodordering.presentation.profile.ProfileViewModel

class MainActivity : ComponentActivity() {

    // Centralized Clean Repositories
    private val authRepository: IAuthRepository by lazy { AuthRepositoryImpl() }
    private val foodRepository: IFoodRepository by lazy { FoodRepositoryImpl() }
    private val orderRepository: IOrderRepository by lazy { OrderRepositoryImpl() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            FoodOrderingTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val navController = rememberNavController()

                    // Central ViewModels
                    val authViewModel = rememberViewModel { AuthViewModel(authRepository) }
                    val cartViewModel = rememberViewModel { CartViewModel(foodRepository) }
                    val homeViewModel = rememberViewModel { HomeViewModel(foodRepository) }
                    val profileViewModel = rememberViewModel { ProfileViewModel(authRepository, orderRepository) }

                    AppNavGraph(
                        navController = navController,
                        authRepository = authRepository,
                        foodRepository = foodRepository,
                        orderRepository = orderRepository,
                        cartViewModel = cartViewModel,
                        authViewModel = authViewModel,
                        homeViewModel = homeViewModel,
                        profileViewModel = profileViewModel
                    )
                }
            }
        }
    }
}

@Suppress("UNCHECKED_CAST")
@androidx.compose.runtime.Composable
inline fun <reified VM : ViewModel> rememberViewModel(
    crossinline factory: () -> VM
): VM {
    return androidx.lifecycle.viewmodel.compose.viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return factory() as T
            }
        }
    )
}