package com.example.e_commercefoodordering.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.e_commercefoodordering.domain.model.Category
import com.example.e_commercefoodordering.domain.model.FoodItem
import com.example.e_commercefoodordering.domain.repository.IFoodRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SortOption(val displayName: String) {
    POPULAR("Popular"),
    RATING("Top Rated"),
    PRICE_LOW_HIGH("Price: Low to High"),
    PRICE_HIGH_LOW("Price: High to Low")
}

data class HomeFilterState(
    val searchQuery: String = "",
    val selectedCategoryId: String = "all",
    val sortOption: SortOption = SortOption.POPULAR,
    val showOnlyFavorites: Boolean = false
)

class HomeViewModel(
    private val foodRepository: IFoodRepository
) : ViewModel() {

    private val _filterState = MutableStateFlow(HomeFilterState())
    val filterState: StateFlow<HomeFilterState> = _filterState

    val categories: StateFlow<List<Category>> = foodRepository.getCategories()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val filteredFoodItems: StateFlow<List<FoodItem>> = combine(
        foodRepository.getFoodItems(),
        _filterState
    ) { items, filter ->
        var list = items

        // Search query filtering
        if (filter.searchQuery.isNotBlank()) {
            val query = filter.searchQuery.trim().lowercase()
            list = list.filter {
                it.name.lowercase().contains(query) ||
                it.description.lowercase().contains(query) ||
                it.categoryId.lowercase().contains(query)
            }
        }

        // Category filter
        if (filter.selectedCategoryId != "all") {
            list = list.filter { it.categoryId == filter.selectedCategoryId }
        }

        // Favorite filter
        if (filter.showOnlyFavorites) {
            list = list.filter { it.isFavorite }
        }

        // Sorting
        when (filter.sortOption) {
            SortOption.POPULAR -> list.sortedByDescending { if (it.isPopular) 1 else 0 }
            SortOption.RATING -> list.sortedByDescending { it.rating }
            SortOption.PRICE_LOW_HIGH -> list.sortedBy { it.price }
            SortOption.PRICE_HIGH_LOW -> list.sortedByDescending { it.price }
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun onSearchQueryChange(query: String) {
        _filterState.update { it.copy(searchQuery = query) }
    }

    fun onCategorySelect(categoryId: String) {
        _filterState.update { it.copy(selectedCategoryId = categoryId) }
    }

    fun onSortOptionSelect(sortOption: SortOption) {
        _filterState.update { it.copy(sortOption = sortOption) }
    }

    fun toggleFavoritesOnly() {
        _filterState.update { it.copy(showOnlyFavorites = !it.showOnlyFavorites) }
    }

    fun toggleFavorite(foodId: String) {
        viewModelScope.launch {
            foodRepository.toggleFavorite(foodId)
        }
    }
}
