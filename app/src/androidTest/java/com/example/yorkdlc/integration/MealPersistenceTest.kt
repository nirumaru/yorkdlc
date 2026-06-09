package com.example.yorkdlc.integration

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.yorkdlc.data.db.AppDatabase
import com.example.yorkdlc.data.db.entity.MenuItem
import com.example.yorkdlc.data.db.entity.Restaurant
import com.example.yorkdlc.data.db.entity.User
import com.example.yorkdlc.data.repository.MealRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MealPersistenceTest {

    private lateinit var db: AppDatabase
    private lateinit var repo: MealRepository
    private var userId = 0L
    private val restaurantId = 1L
    private val menuItemId = 1L

    @Before
    fun setUp() = runTest {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(ctx, AppDatabase::class.java).build()
        repo = MealRepository(db.mealDao(), db.mealItemDao())

        userId = db.userDao().insert(User(username = "alice", passwordHash = "hash", displayName = "Alice"))
        db.restaurantDao().insertAll(Restaurant(id = restaurantId, name = "The Bistro", cuisine = "French", address = "1 Rue"))
        db.menuItemDao().insertAll(MenuItem(id = menuItemId, restaurantId = restaurantId, name = "Croissant", description = "", price = 2.50))
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun recordedMealIsRetrievableByUser() = runTest {
        val mealId = repo.recordMeal(
            userId = userId,
            restaurantId = restaurantId,
            notes = "Lovely",
            items = listOf(menuItemId to 4)
        )

        val meals = repo.getMealsForUser(userId).first()
        assertEquals(1, meals.size)
        assertEquals(mealId, meals[0].meal.id)
        assertEquals("Lovely", meals[0].meal.notes)
    }

    @Test
    fun mealItemsStoredWithCorrectFlavourScore() = runTest {
        repo.recordMeal(userId = userId, restaurantId = restaurantId, notes = "", items = listOf(menuItemId to 5))

        val meals = repo.getMealsForUser(userId).first()
        assertEquals(1, meals[0].items.size)
        assertEquals(5, meals[0].items[0].mealItem.flavourScore)
    }

    @Test
    fun mealCountIncreasesWithEachRecording() = runTest {
        repo.recordMeal(userId = userId, restaurantId = restaurantId, notes = "", items = listOf(menuItemId to 3))
        repo.recordMeal(userId = userId, restaurantId = restaurantId, notes = "", items = listOf(menuItemId to 4))

        val meals = repo.getMealsForUser(userId).first()
        assertEquals(2, meals.size)
    }

    @Test
    fun getMealWithItemsReturnsCorrectRestaurant() = runTest {
        val mealId = repo.recordMeal(userId = userId, restaurantId = restaurantId, notes = "", items = listOf(menuItemId to 3))
        val mwi = repo.getMealWithItems(mealId)
        assertNotNull(mwi)
        assertEquals("The Bistro", mwi!!.restaurant.name)
    }
}
