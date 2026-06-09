package com.example.yorkdlc.ui.meal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.yorkdlc.data.db.relation.MealWithItems
import com.example.yorkdlc.data.repository.MealRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MealDetailViewModel(
    private val mealId: Long,
    private val repo: MealRepository
) : ViewModel() {

    private val _meal = MutableStateFlow<MealWithItems?>(null)
    val meal: StateFlow<MealWithItems?> = _meal

    init {
        viewModelScope.launch { _meal.value = repo.getMealWithItems(mealId) }
    }

    companion object {
        fun factory(mealId: Long, repo: MealRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T = MealDetailViewModel(mealId, repo) as T
            }
    }
}
