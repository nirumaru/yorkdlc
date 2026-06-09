package com.example.yorkdlc.data.db.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.example.yorkdlc.data.db.entity.Meal
import com.example.yorkdlc.data.db.entity.MealItem
import com.example.yorkdlc.data.db.entity.MenuItem
import com.example.yorkdlc.data.db.entity.Restaurant

data class MealItemWithMenuItem(
    @Embedded val mealItem: MealItem,
    @Relation(parentColumn = "menuItemId", entityColumn = "id")
    val menuItem: MenuItem
)

data class MealWithItems(
    @Embedded val meal: Meal,
    @Relation(parentColumn = "restaurantId", entityColumn = "id")
    val restaurant: Restaurant,
    @Relation(
        entity = MealItem::class,
        parentColumn = "id",
        entityColumn = "mealId"
    )
    val items: List<MealItemWithMenuItem>
) {
    val averageFlavour: Double
        get() = if (items.isEmpty()) 0.0 else items.map { it.mealItem.flavourScore }.average()
    val averagePrice: Double
        get() = if (items.isEmpty()) 0.0 else items.map { it.mealItem.priceScore }.average()
    val averageScore: Double
        get() = if (items.isEmpty()) 0.0 else (averageFlavour + averagePrice) / 2.0
}
