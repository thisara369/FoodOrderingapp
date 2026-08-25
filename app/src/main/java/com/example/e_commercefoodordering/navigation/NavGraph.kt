package com.example.e_commercefoodordering.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.e_commercefoodordering.core.utils.rememberViewModel
import com.example.e_commercefoodordering.domain.repository.IAuthRepository
import com.example.e_commercefoodordering.domain.repository.IFoodRepository
import com.example.e_commercefoodordering.domain.repository.IOrderRepository
import com.example.e_commercefoodordering.presentation.auth.AuthViewModel
import com.example.e_commercefoodordering.presentation.auth.SignInScreen
import com.example.e_commercefoodordering.presentation.auth.SignUpScreen
import com.example.e_commercefoodordering.presentation.cart.CartViewModel
import com.example.e_commercefoodordering.presentation.checkout.CheckoutScreen
import com.example.e_commercefoodordering.presentation.checkout.CheckoutViewModel
import com.example.e_commercefoodordering.presentation.detail.ProductDetailScreen
import com.example.e_commercefoodordering.presentation.detail.ProductDetailViewModel
import com.example.e_commercefoodordering.presentation.home.HomeViewModel
import com.example.e_commercefoodordering.presentation.main.MainScreen
import com.example.e_commercefoodordering.presentation.profile.ProfileViewModel

@Composable
fun AppNavGraph(
    navController: NavHostController,
    authRepository: IAuthRepository,
    foodRepository: IFoodRepository,
    orderRepository: IOrderRepository,
    cartViewModel: CartViewModel,
    authViewModel: AuthViewModel,
    homeViewModel: HomeViewModel,
    profileViewModel: ProfileViewModel
) {
    val currentUser by authViewModel.currentUser.collectAsState(initial = null)
    val startDestination = if (currentUser != null) Screen.Main.route else Screen.SignIn.route

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Sign In Route
        composable(Screen.SignIn.route) {
            SignInScreen(
                viewModel = authViewModel,
                onNavigateToSignUp = { navController.navigate(Screen.SignUp.route) },
                onSignInSuccess = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.SignIn.route) { inclusive = true }
                    }
                }
            )
        }

        // Sign Up Route
        composable(Screen.SignUp.route) {
            SignUpScreen(
                viewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() },
                onSignUpSuccess = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.SignIn.route) { inclusive = true }
                    }
                }
            )
        }

        // Main Flow (Home, Cart, Profile)
        composable(Screen.Main.route) {
            MainScreen(
                homeViewModel = homeViewModel,
                cartViewModel = cartViewModel,
                profileViewModel = profileViewModel,
                currentUser = currentUser,
                onNavigateToFoodDetail = { foodId ->
                    navController.navigate(Screen.ProductDetail.createRoute(foodId))
                },
                onNavigateToCheckout = {
                    navController.navigate(Screen.Checkout.route)
                },
                onSignOutSuccess = {
                    navController.navigate(Screen.SignIn.route) {
                        popUpTo(Screen.Main.route) { inclusive = true }
                    }
                }
            )
        }

        // Product Detail Route
        composable(
            route = Screen.ProductDetail.route,
            arguments = listOf(
                navArgument("foodId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val foodId = backStackEntry.arguments?.getString("foodId") ?: ""
            val detailViewModel = rememberViewModel {
                ProductDetailViewModel(
                    foodId = foodId,
                    foodRepository = foodRepository
                )
            }
            ProductDetailScreen(
                viewModel = detailViewModel,
                cartViewModel = cartViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Checkout Route
        composable(Screen.Checkout.route) {
            val checkoutViewModel = rememberViewModel {
                CheckoutViewModel(
                    orderRepository = orderRepository,
                    currentUser = currentUser
                )
            }
            CheckoutScreen(
                checkoutViewModel = checkoutViewModel,
                cartViewModel = cartViewModel,
                onNavigateBack = { navController.popBackStack() },
                onOrderSuccessNavigateHome = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Main.route) { inclusive = true }
                    }
                }
            )
        }
    }
}
