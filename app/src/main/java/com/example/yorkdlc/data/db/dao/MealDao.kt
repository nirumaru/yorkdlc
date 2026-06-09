package com.example.yorkdlc.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.yorkdlc.data.db.entity.Meal
import com.example.yorkdlc.data.db.relation.MealWithItems
import kotlinx.coroutines.flow.Flow

@Dao
interface MealDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(meal: Meal): Long

    @Transaction
    @Query("SELECT * FROM meals WHERE userId = :userId ORDER BY date DESC")
    fun getMealsForUser(userId: Long): Flow<List<MealWithItems>>

    @Transaction
    @Query("SELECT * FROM meals WHERE id = :mealId LIMIT 1")
    suspend fun getMealWithItems(mealId: Long): MealWithItems?

    @Transaction
    @Query("SELECT * FROM meals WHERE restaurantId = :restaurantId AND userId = :userId ORDER BY date DESC")
    fun getMealsForRestaurantByUser(restaurantId: Long, userId: Long): Flow<List<MealWithItems>>
}
