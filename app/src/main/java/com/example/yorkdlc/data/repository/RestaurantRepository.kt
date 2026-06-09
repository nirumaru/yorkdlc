package com.example.yorkdlc.data.repository

import com.example.yorkdlc.data.db.dao.MealItemDao
import com.example.yorkdlc.data.db.dao.MenuItemDao
import com.example.yorkdlc.data.db.dao.RestaurantDao
import com.example.yorkdlc.data.db.entity.MenuItem
import com.example.yorkdlc.data.db.entity.Restaurant
import kotlinx.coroutines.flow.Flow
class RestaurantRepository(
    private val restaurantDao: RestaurantDao,
    private val menuItemDao: MenuItemDao,
    private val mealItemDao: MealItemDao
) {
    fun getAll(): Flow<List<Restaurant>> = restaurantDao.getAll()

    suspend fun getById(id: Long): Restaurant? = restaurantDao.getById(id)

    fun getMenuItems(restaurantId: Long): Flow<List<MenuItem>> =
        menuItemDao.getByRestaurant(restaurantId)

    suspend fun getMenuItemsOnce(restaurantId: Long): List<MenuItem> =
        menuItemDao.getByRestaurantOnce(restaurantId)

    suspend fun getFlavourAverage(restaurantId: Long, userId: Long): Double =
        mealItemDao.avgFlavourScore(restaurantId, userId) ?: 0.0
}
