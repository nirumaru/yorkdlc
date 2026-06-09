package com.example.yorkdlc.ui.meal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.yorkdlc.data.db.entity.MenuItem
import com.example.yorkdlc.data.repository.AuthRepository
import com.example.yorkdlc.data.repository.MealRepository
import com.example.yorkdlc.data.repository.RestaurantRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class RecordMealState {
    object Idle : RecordMealState()
    data class Success(val mealId: Long) : RecordMealState()
    data class Error(val message: String) : RecordMealState()
}

class RecordMealViewModel(
    val restaurantId: Long,
    private val restaurantRepo: RestaurantRepository,
    private val mealRepo: MealRepository,
    private val authRepo: AuthRepository
) : ViewModel() {

    private val _menuItems = MutableStateFlow<List<MenuItem>>(emptyList())
    val menuItems: StateFlow<List<MenuItem>> = _menuItems

    // Key: menuItemId, Value: (flavourScore, priceScore)
    val selections = mutableMapOf<Long, Pair<Int, Int>>()

    private val _state = MutableStateFlow<RecordMealState>(RecordMealState.Idle)
    val state: StateFlow<RecordMealState> = _state

    init {
        viewModelScope.launch {
            restaurantRepo.getMenuItems(restaurantId).collect { _menuItems.value = it }
        }
    }

    fun save(notes: String) {
        if (selections.isEmpty()) {
            _state.value = RecordMealState.Error("Select at least one item")
            return
        }
        viewModelScope.launch {
            val mealId = mealRepo.recordMeal(
                userId = authRepo.currentUserId,
                restaurantId = restaurantId,
                notes = notes,
                items = selections.entries.map { (menuItemId, scores) ->
                    Triple(menuItemId, scores.first, scores.second)
                }
            )
            _state.value = RecordMealState.Success(mealId)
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
                    RecordMealViewModel(restaurantId, restaurantRepo, mealRepo, authRepo) as T
            }
    }
}
