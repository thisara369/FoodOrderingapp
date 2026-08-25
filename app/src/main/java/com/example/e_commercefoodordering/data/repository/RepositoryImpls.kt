package com.example.e_commercefoodordering.data.repository

import com.example.e_commercefoodordering.data.local.MockDataSource
import com.example.e_commercefoodordering.domain.model.Category
import com.example.e_commercefoodordering.domain.model.FoodItem
import com.example.e_commercefoodordering.domain.model.Order
import com.example.e_commercefoodordering.domain.model.PromoCode
import com.example.e_commercefoodordering.domain.model.User
import com.example.e_commercefoodordering.domain.repository.IAuthRepository
import com.example.e_commercefoodordering.domain.repository.IFoodRepository
import com.example.e_commercefoodordering.domain.repository.IOrderRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class AuthRepositoryImpl : IAuthRepository {
    private val _currentUser = MutableStateFlow<User?>(MockDataSource.initialUser)
    override val currentUser: Flow<User?> = _currentUser.asStateFlow()

    override suspend fun signIn(email: String, password: String): Result<User> {
        delay(400) // Simulated network latency
        return if (email.isNotBlank() && password.length >= 6) {
            val user = User(
                id = "usr_${System.currentTimeMillis() % 10000}",
                name = email.substringBefore("@").replaceFirstChar { it.uppercase() },
                email = email,
                phone = "+1 234 567 8900",
                address = "742 Evergreen Terrace, Springfield"
            )
            _currentUser.value = user
            Result.success(user)
        } else {
            Result.failure(Exception("Invalid email or password (min 6 chars)"))
        }
    }

    override suspend fun signUp(name: String, email: String, password: String): Result<User> {
        delay(500)
        return if (name.isNotBlank() && email.contains("@") && password.length >= 6) {
            val user = User(
                id = "usr_${System.currentTimeMillis() % 10000}",
                name = name,
                email = email,
                phone = "+1 234 567 8900",
                address = "742 Evergreen Terrace, Springfield"
            )
            _currentUser.value = user
            Result.success(user)
        } else {
            Result.failure(Exception("Please provide valid information (password >= 6 chars)"))
        }
    }

    override suspend fun signOut() {
        delay(200)
        _currentUser.value = null
    }

    override fun isUserLoggedIn(): Boolean = _currentUser.value != null

    override suspend fun updateUser(user: User): Result<User> {
        delay(300)
        _currentUser.value = user
        return Result.success(user)
    }
}

class FoodRepositoryImpl : IFoodRepository {
    private val _categories = MutableStateFlow(MockDataSource.categories)
    private val _foodItems = MutableStateFlow(MockDataSource.foodItems)
    private val _favoriteIds = MutableStateFlow<Set<String>>(setOf("f1", "f4", "f9"))

    override fun getCategories(): Flow<List<Category>> = _categories.asStateFlow()

    override fun getFoodItems(): Flow<List<FoodItem>> {
        return _foodItems.map { list ->
            val favs = _favoriteIds.value
            list.map { item -> item.copy(isFavorite = favs.contains(item.id)) }
        }
    }

    override suspend fun getFoodById(id: String): FoodItem? {
        val item = _foodItems.value.find { it.id == id } ?: return null
        return item.copy(isFavorite = _favoriteIds.value.contains(id))
    }

    override suspend fun toggleFavorite(foodId: String) {
        val current = _favoriteIds.value.toMutableSet()
        if (current.contains(foodId)) {
            current.remove(foodId)
        } else {
            current.add(foodId)
        }
        _favoriteIds.value = current
    }

    override fun getFavoriteFoodIds(): Flow<Set<String>> = _favoriteIds.asStateFlow()

    override fun validatePromoCode(code: String): PromoCode? {
        return MockDataSource.promoCodes.find { it.code.equals(code.trim(), ignoreCase = true) }
    }
}

class OrderRepositoryImpl : IOrderRepository {
    private val _orders = MutableStateFlow(MockDataSource.pastOrders)
    override fun getOrders(): Flow<List<Order>> = _orders.asStateFlow()

    override suspend fun placeOrder(order: Order): Result<Order> {
        delay(600)
        _orders.value = listOf(order) + _orders.value
        return Result.success(order)
    }
}
