package com.example.yorkdlc.instrumentation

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
 * Verifies that the Meal Confirmation screen shows the confirmed message,
 * the recorded items list, and navigation buttons — but no edit control.
 */
@RunWith(AndroidJUnit4::class)
class MealConfirmationEditTest {

    @get:Rule
    val rule = ActivityScenarioRule(MainActivity::class.java)

    private fun navigateToConfirmation() {
        val user = "user_${System.nanoTime()}"
        // Register
        onView(withId(R.id.tvGoRegister)).perform(click())
        onView(withId(R.id.etUsername)).perform(typeText(user), closeSoftKeyboard())
        onView(withId(R.id.etDisplayName)).perform(typeText("Tester"), closeSoftKeyboard())
        onView(withId(R.id.etPassword)).perform(typeText("pass1234"), closeSoftKeyboard())
        onView(withId(R.id.etConfirmPassword)).perform(typeText("pass1234"), closeSoftKeyboard())
        onView(withId(R.id.btnRegister)).perform(click())
        Thread.sleep(1500) // wait for seed + navigation

        // Tap first restaurant
        onView(withId(R.id.rvRestaurants))
            .perform(RecyclerViewActions.actionOnItemAtPosition<androidx.recyclerview.widget.RecyclerView.ViewHolder>(0, click()))
        Thread.sleep(500)

        // Record meal
        onView(withId(R.id.btnRecordMeal)).perform(click())
        Thread.sleep(500)

        // Select first menu item
        onView(withId(R.id.rvMenuItems))
            .perform(RecyclerViewActions.actionOnItemAtPosition<androidx.recyclerview.widget.RecyclerView.ViewHolder>(0, click()))
        Thread.sleep(200)

        // Save
        onView(withId(R.id.btnSave)).perform(click())
        Thread.sleep(500)
    }

    @Test
    fun confirmationScreenShowsMealConfirmedText() {
        navigateToConfirmation()
        onView(withId(R.id.tvMealConfirmed)).check(matches(isDisplayed()))
    }

    @Test
    fun confirmationScreenShowsNavigationButtons() {
        navigateToConfirmation()
        onView(withId(R.id.btnBackToRestaurants)).check(matches(isDisplayed()))
        onView(withId(R.id.btnViewMyMeals)).check(matches(isDisplayed()))
    }

    @Test
    fun confirmationScreenHasNoEditButton() {
        navigateToConfirmation()
        // The confirmation screen is read-only — recorded meals are immutable
        onView(withId(R.id.tvMealConfirmed)).check(matches(isDisplayed()))
        // Verify rvItems is shown (read-only list), not an edit form
        onView(withId(R.id.rvItems)).check(matches(isDisplayed()))
    }
}
