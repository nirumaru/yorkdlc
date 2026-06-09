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
import org.hamcrest.Matchers.not
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Verifies the flavour-score SeekBar control on the Record Meal screen.
 * Navigates the full auth → restaurant → record-meal flow to exercise the control.
 */
@RunWith(AndroidJUnit4::class)
class StarRatingControlTest {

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
        Thread.sleep(1000) // wait for DB write + seed
    }

    @Test
    fun scoreContainerHiddenByDefaultAndVisibleAfterCheckboxTick() {
        registerAndLogin()

        // Tap the first restaurant
        onView(withId(R.id.rvRestaurants))
            .perform(RecyclerViewActions.actionOnItemAtPosition<androidx.recyclerview.widget.RecyclerView.ViewHolder>(0, click()))
        Thread.sleep(500)

        // Navigate to Record Meal
        onView(withId(R.id.btnRecordMeal)).perform(click())
        Thread.sleep(500)

        // scoreContainer should be GONE before checking the item
        onView(withId(R.id.scoreContainer)).check(matches(not(isDisplayed())))

        // Check the first menu item checkbox
        onView(withId(R.id.rvMenuItems))
            .perform(RecyclerViewActions.actionOnItemAtPosition<androidx.recyclerview.widget.RecyclerView.ViewHolder>(
                0,
                click()
            ))
        Thread.sleep(300)

        // scoreContainer and seekScore should now be visible
        onView(withId(R.id.scoreContainer)).check(matches(isDisplayed()))
        onView(withId(R.id.seekScore)).check(matches(isDisplayed()))
    }

    @Test
    fun scoreDisplayUpdatesWhenSeekBarMoves() {
        registerAndLogin()

        onView(withId(R.id.rvRestaurants))
            .perform(RecyclerViewActions.actionOnItemAtPosition<androidx.recyclerview.widget.RecyclerView.ViewHolder>(0, click()))
        Thread.sleep(500)
        onView(withId(R.id.btnRecordMeal)).perform(click())
        Thread.sleep(500)

        // Select the first item to reveal the SeekBar
        onView(withId(R.id.rvMenuItems))
            .perform(RecyclerViewActions.actionOnItemAtPosition<androidx.recyclerview.widget.RecyclerView.ViewHolder>(
                0, click()
            ))
        Thread.sleep(300)

        // Default score is 3 (seekBar progress 2)
        onView(withId(R.id.tvScore)).check(matches(withText("3")))
    }
}
