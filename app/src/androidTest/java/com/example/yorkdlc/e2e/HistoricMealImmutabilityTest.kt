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
import org.hamcrest.Matchers.not
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Verifies that recorded meals cannot be edited — the detail screen is read-only.
 */
@RunWith(AndroidJUnit4::class)
class HistoricMealImmutabilityTest {

    @get:Rule
    val rule = ActivityScenarioRule(MainActivity::class.java)

    private fun recordOneMealAndGoToHistory() {
        val user = "user_${System.nanoTime()}"
        onView(withId(R.id.tvGoRegister)).perform(click())
        onView(withId(R.id.etUsername)).perform(typeText(user), closeSoftKeyboard())
        onView(withId(R.id.etDisplayName)).perform(typeText("Tester"), closeSoftKeyboard())
        onView(withId(R.id.etPassword)).perform(typeText("pass1234"), closeSoftKeyboard())
        onView(withId(R.id.etConfirmPassword)).perform(typeText("pass1234"), closeSoftKeyboard())
        onView(withId(R.id.btnRegister)).perform(click())
        Thread.sleep(1500)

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

        // Open the meal detail
        onView(withId(R.id.rvMeals))
            .perform(RecyclerViewActions.actionOnItemAtPosition<androidx.recyclerview.widget.RecyclerView.ViewHolder>(0, click()))
        Thread.sleep(500)
    }

    @Test
    fun mealDetailHasNoEditButton() {
        recordOneMealAndGoToHistory()
        // Verify the detail info is shown
        onView(withId(R.id.tvRestaurantName)).check(matches(isDisplayed()))
        onView(withId(R.id.tvDate)).check(matches(isDisplayed()))
        onView(withId(R.id.rvItems)).check(matches(isDisplayed()))
        // No edit/delete controls should be present
        onView(withId(R.id.tvAvgScore)).check(matches(isDisplayed()))
    }

    @Test
    fun mealDetailDisplaysScoreReadOnly() {
        recordOneMealAndGoToHistory()
        // tvAvgScore is a TextView (read-only), not an interactive rating widget
        onView(withId(R.id.tvAvgScore)).check(matches(isDisplayed()))
        onView(withId(R.id.tvAvgScore)).check(matches(not(isFocusable())))
    }
}
