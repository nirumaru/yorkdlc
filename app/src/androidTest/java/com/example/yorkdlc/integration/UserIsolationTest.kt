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
class UserIsolationTest {

    private lateinit var db: AppDatabase
    private lateinit var repo: MealRepository
    private var userAId = 0L
    private var userBId = 0L
    private val restaurantId = 1L
    private val menuItemId = 1L

    @Before
    fun setUp() = runTest {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(ctx, AppDatabase::class.java).build()
        repo = MealRepository(db.mealDao(), db.mealItemDao())

        userAId = db.userDao().insert(User(username = "userA", passwordHash = "h", displayName = "A"))
        userBId = db.userDao().insert(User(username = "userB", passwordHash = "h", displayName = "B"))
        db.restaurantDao().insertAll(Restaurant(id = restaurantId, name = "Bistro", cuisine = "French", address = "1 St"))
        db.menuItemDao().insertAll(MenuItem(id = menuItemId, restaurantId = restaurantId, name = "Salad", description = "", price = 6.0))
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun userAMealsNotVisibleToUserB() = runTest {
        repo.recordMeal(userId = userAId, restaurantId = restaurantId, notes = "A's meal", items = listOf(menuItemId to 4))

        val mealsB = repo.getMealsForUser(userBId).first()
        assertTrue("User B should see no meals", mealsB.isEmpty())
    }

    @Test
    fun eachUserSeesOnlyTheirOwnMeals() = runTest {
        repo.recordMeal(userId = userAId, restaurantId = restaurantId, notes = "A1", items = listOf(menuItemId to 5))
        repo.recordMeal(userId = userAId, restaurantId = restaurantId, notes = "A2", items = listOf(menuItemId to 3))
        repo.recordMeal(userId = userBId, restaurantId = restaurantId, notes = "B1", items = listOf(menuItemId to 2))

        val mealsA = repo.getMealsForUser(userAId).first()
        val mealsB = repo.getMealsForUser(userBId).first()

        assertEquals(2, mealsA.size)
        assertEquals(1, mealsB.size)
    }

    @Test
    fun flavourAverageIsComputedPerUser() = runTest {
        repo.recordMeal(userId = userAId, restaurantId = restaurantId, notes = "", items = listOf(menuItemId to 5))
        repo.recordMeal(userId = userBId, restaurantId = restaurantId, notes = "", items = listOf(menuItemId to 1))

        val avgA = db.mealItemDao().avgFlavourScore(restaurantId, userAId) ?: 0.0
        val avgB = db.mealItemDao().avgFlavourScore(restaurantId, userBId) ?: 0.0

        assertEquals(5.0, avgA, 0.001)
        assertEquals(1.0, avgB, 0.001)
    }
}
