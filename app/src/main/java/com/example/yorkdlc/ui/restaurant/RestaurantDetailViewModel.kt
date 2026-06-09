package com.example.yorkdlc.ui.restaurant

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.yorkdlc.data.db.entity.MenuItem
import com.example.yorkdlc.data.db.entity.Restaurant
import com.example.yorkdlc.data.db.relation.MealWithItems
import com.example.yorkdlc.data.repository.AuthRepository
import com.example.yorkdlc.data.repository.MealRepository
import com.example.yorkdlc.data.repository.RestaurantRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class RestaurantDetailUiState(
    val restaurant: Restaurant? = null,
    val menuItems: List<MenuItem> = emptyList(),
    val flavourAverage: Double = 0.0,
    val previousMeals: List<MealWithItems> = emptyList()
)

class RestaurantDetailViewModel(
    private val restaurantId: Long,
    private val restaurantRepo: RestaurantRepository,
    private val mealRepo: MealRepository,
    private val authRepo: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(RestaurantDetailUiState())
    val state: StateFlow<RestaurantDetailUiState> = _state

    init {
        viewModelScope.launch {
            val userId = authRepo.currentUserId
            val restaurant = restaurantRepo.getById(restaurantId)
            val avg = restaurantRepo.getFlavourAverage(restaurantId, userId)
            combine(
                restaurantRepo.getMenuItems(restaurantId),
                mealRepo.getMealsForRestaurantByUser(restaurantId, userId)
            ) { items, meals ->
                RestaurantDetailUiState(restaurant, items, avg, meals)
            }.collect { _state.value = it }
        }
    }

    companion object {
        fun factory(
            restaurantId: Long,
            restaurantRepo: RestaurantRepository,
            mealRepo: MealRepository,
            authRepo: AuthRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    RestaurantDetailViewModel(restaurantId, restaurantRepo, mealRepo, authRepo) as T
            }
    }
}
