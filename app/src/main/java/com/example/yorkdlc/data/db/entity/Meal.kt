package com.example.yorkdlc.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "meals",
    foreignKeys = [
        ForeignKey(entity = User::class, parentColumns = ["id"], childColumns = ["userId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Restaurant::class, parentColumns = ["id"], childColumns = ["restaurantId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("userId"), Index("restaurantId")]
)
data class Meal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val restaurantId: Long,
    val date: Long = System.currentTimeMillis(),
    val notes: String = ""
)
