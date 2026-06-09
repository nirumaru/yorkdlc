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
import com.example.yorkdlc.data.repository.RestaurantRepository
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RestaurantAverageRecomputeTest {

    private lateinit var db: AppDatabase
    private lateinit var mealRepo: MealRepository
    private lateinit var restaurantRepo: RestaurantRepository
    private var userId = 0L
    private val restaurantId = 1L
    private val menuItemId = 1L

    @Before
    fun setUp() = runTest {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(ctx, AppDatabase::class.java).build()
        mealRepo = MealRepository(db.mealDao(), db.mealItemDao())
        restaurantRepo = RestaurantRepository(db.restaurantDao(), db.menuItemDao(), db.mealItemDao())

        userId = db.userDao().insert(User(username = "user", passwordHash = "h", displayName = "User"))
        db.restaurantDao().insertAll(Restaurant(id = restaurantId, name = "Grill", cuisine = "BBQ", address = "2 St"))
        db.menuItemDao().insertAll(MenuItem(id = menuItemId, restaurantId = restaurantId, name = "Ribs", description = "", price = 12.0))
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun averageIsZeroBeforeAnyMeal() = runTest {
        val avg = restaurantRepo.getFlavourAverage(restaurantId, userId)
        assertEquals(0.0, avg, 0.001)
    }

    @Test
    fun averageReflectsFirstMeal() = runTest {
        mealRepo.recordMeal(userId = userId, restaurantId = restaurantId, notes = "", items = listOf(menuItemId to 4))
        val avg = restaurantRepo.getFlavourAverage(restaurantId, userId)
        assertEquals(4.0, avg, 0.001)
    }

    @Test
    fun averageUpdatesAfterSecondMeal() = runTest {
        mealRepo.recordMeal(userId = userId, restaurantId = restaurantId, notes = "", items = listOf(menuItemId to 4))
        mealRepo.recordMeal(userId = userId, restaurantId = restaurantId, notes = "", items = listOf(menuItemId to 2))
        val avg = restaurantRepo.getFlavourAverage(restaurantId, userId)
        assertEquals(3.0, avg, 0.001)
    }

    @Test
    fun averageIsNotAffectedByOtherUsersScores() = runTest {
        val otherUserId = db.userDao().insert(User(username = "other", passwordHash = "h", displayName = "Other"))
        mealRepo.recordMeal(userId = userId, restaurantId = restaurantId, notes = "", items = listOf(menuItemId to 5))
        mealRepo.recordMeal(userId = otherUserId, restaurantId = restaurantId, notes = "", items = listOf(menuItemId to 1))

        val avg = restaurantRepo.getFlavourAverage(restaurantId, userId)
        assertEquals(5.0, avg, 0.001)
    }
}
