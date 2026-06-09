package com.example.yorkdlc.ui.restaurant

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.yorkdlc.data.repository.RestaurantRepository

class RestaurantListViewModel(repo: RestaurantRepository) : ViewModel() {
    val restaurants = repo.getAll()

    companion object {
        fun factory(repo: RestaurantRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T = RestaurantListViewModel(repo) as T
            }
    }
}
