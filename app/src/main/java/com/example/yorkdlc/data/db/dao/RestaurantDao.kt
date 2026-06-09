package com.example.yorkdlc.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.yorkdlc.data.db.entity.Restaurant
import kotlinx.coroutines.flow.Flow

@Dao
interface RestaurantDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(vararg restaurants: Restaurant)

    @Query("SELECT * FROM restaurants ORDER BY name")
    fun getAll(): Flow<List<Restaurant>>

    @Query("SELECT * FROM restaurants WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): Restaurant?
}
