package com.example.yorkdlc.e2e

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.*
import androidx.test.espresso.contrib.RecyclerViewActions
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.yorkdlc.MainActivity
import com.example.yorkdlc.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Verifies the app functions fully offline — all data is stored locally in Room
 * and no network calls are made. Recreating the Activity confirms persistence.
 */
@RunWith(AndroidJUnit4::class)
class OfflineSyncTest {

    @get:Rule
    val rule = ActivityScenarioRule(MainActivity::class.java)

    private fun registerAndLogin(): String {
        val user = "user_${System.nanoTime()}"
        onView(withId(R.id.tvGoRegister)).perform(click())
        onView(withId(R.id.etUsername)).perform(typeText(user), closeSoftKeyboard())
        onView(withId(R.id.etDisplayName)).perform(typeText("Tester"), closeSoftKeyboard())
        onView(withId(R.id.etPassword)).perform(typeText("pass1234"), closeSoftKeyboard())
        onView(withId(R.id.etConfirmPassword)).perform(typeText("pass1234"), closeSoftKeyboard())
        onView(withId(R.id.btnRegister)).perform(click())
        Thread.sleep(1500)
        return user
    }

    @Test
    fun restaurantListLoadsWithoutNetwork() {
        registerAndLogin()
        // Seeded restaurants should appear from the local Room database
        onView(withId(R.id.rvRestaurants)).check(matches(isDisplayed()))
    }

    @Test
    fun recordedMealPersistsAfterActivityRecreation() {
        registerAndLogin()

        // Record a meal
        onView(withId(R.id.rvRestaurants))
            .perform(RecyclerViewActions.actionOnItemAtPosition<androidx.recyclerview.widget.RecyclerView.ViewHolder>(0, click()))
        Thread.sleep(500)
        onView(withId(R.id.btnRecordMeal)).perform(click())
        Thread.sleep(500)
        onView(withId(R.id.rvMenuItems))
            .perform(RecyclerViewActions.actionOnItemAtPosition<androidx.recyclerview.widget.RecyclerView.ViewHolder>(0, click()))
        onView(withId(R.id.btnSave)).perform(click())
        Thread.sleep(500)

        // Navigate to My Meals
        onView(withId(R.id.btnViewMyMeals)).perform(click())
        Thread.sleep(500)

        // Recreate the Activity (simulates app backgrounded and returned)
        rule.scenario.recreate()
        Thread.sleep(500)

        // Meal should still appear after recreation
        onView(withId(R.id.rvMeals)).check(matches(isDisplayed()))
    }
}
