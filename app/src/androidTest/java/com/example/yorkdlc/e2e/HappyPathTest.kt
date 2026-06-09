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
 * Full end-to-end happy path:
 * Register → Restaurant list → Restaurant detail → Record meal → Confirmation → My Meals
 */
@RunWith(AndroidJUnit4::class)
class HappyPathTest {

    @get:Rule
    val rule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun fullMealJourneyFromRegisterToHistory() {
        val user = "user_${System.nanoTime()}"

        // 1. Register
        onView(withId(R.id.tvGoRegister)).perform(click())
        onView(withId(R.id.etUsername)).perform(typeText(user), closeSoftKeyboard())
        onView(withId(R.id.etDisplayName)).perform(typeText("Happy Tester"), closeSoftKeyboard())
        onView(withId(R.id.etPassword)).perform(typeText("pass1234"), closeSoftKeyboard())
        onView(withId(R.id.etConfirmPassword)).perform(typeText("pass1234"), closeSoftKeyboard())
        onView(withId(R.id.btnRegister)).perform(click())
        Thread.sleep(1500) // wait for seed data

        // 2. Restaurant list is shown
        onView(withId(R.id.rvRestaurants)).check(matches(isDisplayed()))

        // 3. Tap the first restaurant
        onView(withId(R.id.rvRestaurants))
            .perform(RecyclerViewActions.actionOnItemAtPosition<androidx.recyclerview.widget.RecyclerView.ViewHolder>(0, click()))
        Thread.sleep(500)

        // 4. Restaurant detail is shown
        onView(withId(R.id.tvName)).check(matches(isDisplayed()))
        onView(withId(R.id.btnRecordMeal)).check(matches(isDisplayed()))

        // 5. Start recording a meal
        onView(withId(R.id.btnRecordMeal)).perform(click())
        Thread.sleep(500)
        onView(withId(R.id.rvMenuItems)).check(matches(isDisplayed()))

        // 6. Select first menu item and add a note
        onView(withId(R.id.rvMenuItems))
            .perform(RecyclerViewActions.actionOnItemAtPosition<androidx.recyclerview.widget.RecyclerView.ViewHolder>(0, click()))
        Thread.sleep(200)
        onView(withId(R.id.etNotes)).perform(typeText("Great visit!"), closeSoftKeyboard())

        // 7. Save
        onView(withId(R.id.btnSave)).perform(click())
        Thread.sleep(500)

        // 8. Confirmation screen
        onView(withId(R.id.tvMealConfirmed)).check(matches(isDisplayed()))
        onView(withId(R.id.rvItems)).check(matches(isDisplayed()))

        // 9. Navigate to My Meals
        onView(withId(R.id.btnViewMyMeals)).perform(click())
        Thread.sleep(500)

        // 10. Recorded meal appears in history
        onView(withId(R.id.rvMeals)).check(matches(isDisplayed()))
    }

    @Test
    fun loginFlowWorksAfterRegistration() {
        val user = "user_${System.nanoTime()}"

        // Register and logout
        onView(withId(R.id.tvGoRegister)).perform(click())
        onView(withId(R.id.etUsername)).perform(typeText(user), closeSoftKeyboard())
        onView(withId(R.id.etDisplayName)).perform(typeText("Return User"), closeSoftKeyboard())
        onView(withId(R.id.etPassword)).perform(typeText("mypass99"), closeSoftKeyboard())
        onView(withId(R.id.etConfirmPassword)).perform(typeText("mypass99"), closeSoftKeyboard())
        onView(withId(R.id.btnRegister)).perform(click())
        Thread.sleep(1000)

        // Logout via profile tab
        onView(withId(R.id.profileFragment)).perform(click())
        Thread.sleep(300)
        onView(withId(R.id.btnLogout)).perform(click())
        Thread.sleep(300)

        // Log back in
        onView(withId(R.id.etUsername)).perform(typeText(user), closeSoftKeyboard())
        onView(withId(R.id.etPassword)).perform(typeText("mypass99"), closeSoftKeyboard())
        onView(withId(R.id.btnLogin)).perform(click())
        Thread.sleep(500)

        // Should reach restaurant list
        onView(withId(R.id.rvRestaurants)).check(matches(isDisplayed()))
    }
}
