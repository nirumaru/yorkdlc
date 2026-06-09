package com.example.yorkdlc.unit

import com.example.yorkdlc.data.db.entity.Meal
import com.example.yorkdlc.data.db.entity.Restaurant
import com.example.yorkdlc.data.db.relation.MealWithItems
import org.junit.Assert.*
import org.junit.Test

class ZeroVisitsScoreTest {

    @Test
    fun mealWithNoItemsReturnsZeroAverageScore() {
        val mwi = MealWithItems(
            meal = Meal(id = 1, userId = 1, restaurantId = 1),
            restaurant = Restaurant(id = 1, name = "Test", cuisine = "Italian", address = "1 High St"),
            items = emptyList()
        )
        assertEquals(0.0, mwi.averageScore, 0.001)
    }

    @Test
    fun zeroScoreIsDistinctFromAbsenceOfVisit() {
        // averageScore == 0.0 when items are empty, not because scores are 0
        val mwi = MealWithItems(
            meal = Meal(id = 2, userId = 1, restaurantId = 1),
            restaurant = Restaurant(id = 1, name = "Test", cuisine = "Italian", address = "1 High St"),
            items = emptyList()
        )
        assertEquals(0.0, mwi.averageScore, 0.001)
        assertTrue(mwi.items.isEmpty())
    }
}
