package com.example.yorkdlc.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.yorkdlc.data.db.entity.MenuItem
import kotlinx.coroutines.flow.Flow

@Dao
interface MenuItemDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(vararg items: MenuItem)

    @Query("SELECT * FROM menu_items WHERE restaurantId = :restaurantId ORDER BY name")
    fun getByRestaurant(restaurantId: Long): Flow<List<MenuItem>>

    @Query("SELECT * FROM menu_items WHERE restaurantId = :restaurantId ORDER BY name")
    suspend fun getByRestaurantOnce(restaurantId: Long): List<MenuItem>
}
