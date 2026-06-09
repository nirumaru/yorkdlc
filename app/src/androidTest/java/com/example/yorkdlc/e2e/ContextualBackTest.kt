package com.example.yorkdlc.e2e

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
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
 * Verifies that the back stack behaves correctly at key navigation points.
 */
@RunWith(AndroidJUnit4::class)
class ContextualBackTest {

    @get:Rule
    val rule = ActivityScenarioRule(MainActivity::class.java)

    private fun registerAndLogin() {
        val user = "user_${System.nanoTime()}"
        onView(withId(R.id.tvGoRegister)).perform(click())
        onView(withId(R.id.etUsername)).perform(typeText(user), closeSoftKeyboard())
        onView(withId(R.id.etDisplayName)).perform(typeText("Tester"), closeSoftKeyboard())
        onView(withId(R.id.etPassword)).perform(typeText("pass1234"), closeSoftKeyboard())
        onView(withId(R.id.etConfirmPassword)).perform(typeText("pass1234"), closeSoftKeyboard())
        onView(withId(R.id.btnRegister)).perform(click())
        Thread.sleep(1500)
    }

    @Test
    fun backFromRegisterReturnsToLogin() {
        onView(withId(R.id.tvGoRegister)).perform(click())
        onView(withId(R.id.btnRegister)).check(matches(isDisplayed()))
        pressBack()
        onView(withId(R.id.btnLogin)).check(matches(isDisplayed()))
    }

    @Test
    fun backFromRestaurantDetailReturnsToList() {
        registerAndLogin()
        onView(withId(R.id.rvRestaurants))
            .perform(RecyclerViewActions.actionOnItemAtPosition<androidx.recyclerview.widget.RecyclerView.ViewHolder>(0, click()))
        Thread.sleep(500)
        onView(withId(R.id.btnRecordMeal)).check(matches(isDisplayed()))

        pressBack()
        Thread.sleep(300)
        onView(withId(R.id.rvRestaurants)).check(matches(isDisplayed()))
    }
}
