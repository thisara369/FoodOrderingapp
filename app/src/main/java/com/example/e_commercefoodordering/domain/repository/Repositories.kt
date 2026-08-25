package com.example.e_commercefoodordering.domain.repository

import com.example.e_commercefoodordering.domain.model.Category
import com.example.e_commercefoodordering.domain.model.FoodItem
import com.example.e_commercefoodordering.domain.model.Order
import com.example.e_commercefoodordering.domain.model.PromoCode
import com.example.e_commercefoodordering.domain.model.User
import kotlinx.coroutines.flow.Flow

interface IAuthRepository {
    val currentUser: Flow<User?>
    suspend fun signIn(email: String, password: String): Result<User>
    suspend fun signUp(name: String, email: String, password: String): Result<User>
    suspend fun signOut()
    fun isUserLoggedIn(): Boolean
    suspend fun updateUser(user: User): Result<User>
}

interface IFoodRepository {
    fun getCategories(): Flow<List<Category>>
    fun getFoodItems(): Flow<List<FoodItem>>
    suspend fun getFoodById(id: String): FoodItem?
    suspend fun toggleFavorite(foodId: String)
    fun getFavoriteFoodIds(): Flow<Set<String>>
    fun validatePromoCode(code: String): PromoCode?
}

interface IOrderRepository {
    fun getOrders(): Flow<List<Order>>
    suspend fun placeOrder(order: Order): Result<Order>
}
