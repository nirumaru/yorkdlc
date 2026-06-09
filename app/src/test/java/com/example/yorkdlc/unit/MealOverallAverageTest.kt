package com.example.yorkdlc.unit

import com.example.yorkdlc.data.db.entity.Meal
import com.example.yorkdlc.data.db.entity.MealItem
import com.example.yorkdlc.data.db.entity.MenuItem
import com.example.yorkdlc.data.db.entity.Restaurant
import com.example.yorkdlc.data.db.relation.MealItemWithMenuItem
import com.example.yorkdlc.data.db.relation.MealWithItems
import org.junit.Assert.*
import org.junit.Test

class MealOverallAverageTest {

    private val meal = Meal(id = 1, userId = 1, restaurantId = 1)
    private val restaurant = Restaurant(id = 1, name = "Test", cuisine = "Italian", address = "1 High St")

    private fun item(id: Long, score: Int) = MealItemWithMenuItem(
        mealItem = MealItem(id = id, mealId = 1, menuItemId = id, flavourScore = score),
        menuItem = MenuItem(id = id, restaurantId = 1, name = "Item $id", description = "", price = 5.0)
    )

    @Test
    fun singleItemAverageEqualsThatScore() {
        val mwi = MealWithItems(meal, restaurant, listOf(item(1, 4)))
        assertEquals(4.0, mwi.averageScore, 0.001)
    }

    @Test
    fun averageOfMultipleItemsIsCorrect() {
        val mwi = MealWithItems(meal, restaurant, listOf(item(1, 2), item(2, 4), item(3, 3)))
        assertEquals(3.0, mwi.averageScore, 0.001)
    }

    @Test
    fun perfectFiveOnAllItemsReturns5() {
        val mwi = MealWithItems(meal, restaurant, listOf(item(1, 5), item(2, 5), item(3, 5)))
        assertEquals(5.0, mwi.averageScore, 0.001)
    }

    @Test
    fun minimumOneOnAllItemsReturns1() {
        val mwi = MealWithItems(meal, restaurant, listOf(item(1, 1), item(2, 1)))
        assertEquals(1.0, mwi.averageScore, 0.001)
    }

    @Test
    fun fractionalAverageIsComputedCorrectly() {
        val mwi = MealWithItems(meal, restaurant, listOf(item(1, 1), item(2, 2))) // avg = 1.5
        assertEquals(1.5, mwi.averageScore, 0.001)
    }
}
