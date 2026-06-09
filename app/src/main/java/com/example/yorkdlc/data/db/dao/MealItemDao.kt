package com.example.yorkdlc.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.yorkdlc.data.db.entity.MealItem

@Dao
interface MealItemDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<MealItem>)

    @Query("SELECT AVG(flavourScore) FROM meal_items mi JOIN meals m ON mi.mealId = m.id WHERE m.restaurantId = :restaurantId AND m.userId = :userId")
    suspend fun avgFlavourScore(restaurantId: Long, userId: Long): Double?
}
