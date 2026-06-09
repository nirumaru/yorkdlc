package com.example.yorkdlc.data.repository

import com.example.yorkdlc.data.db.dao.MealDao
import com.example.yorkdlc.data.db.dao.MealItemDao
import com.example.yorkdlc.data.db.entity.Meal
import com.example.yorkdlc.data.db.entity.MealItem
import com.example.yorkdlc.data.db.relation.MealWithItems
import kotlinx.coroutines.flow.Flow

class MealRepository(
    private val mealDao: MealDao,
    private val mealItemDao: MealItemDao
) {
    /** Returns the new meal id. */
    suspend fun recordMeal(
        userId: Long,
        restaurantId: Long,
        notes: String,
        items: List<Triple<Long, Int, Int>> // (menuItemId, flavourScore, priceScore)
    ): Long {
        val mealId = mealDao.insert(Meal(userId = userId, restaurantId = restaurantId, notes = notes))
        mealItemDao.insertAll(items.map { (menuItemId, flavour, price) ->
            MealItem(mealId = mealId, menuItemId = menuItemId, flavourScore = flavour, priceScore = price)
        })
        return mealId
    }

    fun getMealsForUser(userId: Long): Flow<List<MealWithItems>> =
        mealDao.getMealsForUser(userId)

    suspend fun getMealWithItems(mealId: Long): MealWithItems? =
        mealDao.getMealWithItems(mealId)

    fun getMealsForRestaurantByUser(restaurantId: Long, userId: Long): Flow<List<MealWithItems>> =
        mealDao.getMealsForRestaurantByUser(restaurantId, userId)
}
