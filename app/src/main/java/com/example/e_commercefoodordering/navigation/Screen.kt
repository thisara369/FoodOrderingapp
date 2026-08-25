package com.example.e_commercefoodordering.navigation

sealed class Screen(val route: String) {
    object SignIn : Screen("sign_in")
    object SignUp : Screen("sign_up")
    object Main : Screen("main")
    object Home : Screen("home")
    object ProductDetail : Screen("product_detail/{foodId}") {
        fun createRoute(foodId: String) = "product_detail/$foodId"
    }
    object Cart : Screen("cart")
    object Checkout : Screen("checkout")
    object Profile : Screen("profile")
}

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val selectedIconName: String,
    val unselectedIconName: String
) {
    object Home : BottomNavItem("home_tab", "Home", "home", "home_outlined")
    object Cart : BottomNavItem("cart_tab", "Cart", "shopping_cart", "shopping_cart_outlined")
    object Profile : BottomNavItem("profile_tab", "Profile", "person", "person_outlined")
}
