package com.example.yorkdlc.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "meal_items",
    foreignKeys = [
        ForeignKey(entity = Meal::class, parentColumns = ["id"], childColumns = ["mealId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = MenuItem::class, parentColumns = ["id"], childColumns = ["menuItemId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("mealId"), Index("menuItemId")]
)
data class MealItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mealId: Long,
    val menuItemId: Long,
    val flavourScore: Int, // 1-5
    val priceScore: Int    // 1-5
)
