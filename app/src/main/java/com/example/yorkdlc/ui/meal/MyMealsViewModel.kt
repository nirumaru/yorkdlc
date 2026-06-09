package com.example.yorkdlc.ui.meal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.yorkdlc.data.repository.AuthRepository
import com.example.yorkdlc.data.repository.MealRepository

class MyMealsViewModel(authRepo: AuthRepository, mealRepo: MealRepository) : ViewModel() {
    val meals = mealRepo.getMealsForUser(authRepo.currentUserId)

    companion object {
        fun factory(authRepo: AuthRepository, mealRepo: MealRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T = MyMealsViewModel(authRepo, mealRepo) as T
            }
    }
}
