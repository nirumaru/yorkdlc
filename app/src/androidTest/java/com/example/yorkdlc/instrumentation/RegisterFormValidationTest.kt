package com.example.yorkdlc.instrumentation

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.*
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.yorkdlc.MainActivity
import com.example.yorkdlc.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RegisterFormValidationTest {

    @get:Rule
    val rule = ActivityScenarioRule(MainActivity::class.java)

    private fun goToRegister() {
        onView(withId(R.id.tvGoRegister)).perform(click())
    }

    @Test
    fun mismatchedPasswordsShowsError() {
        goToRegister()
        onView(withId(R.id.etUsername)).perform(typeText("user_${System.nanoTime()}"), closeSoftKeyboard())
        onView(withId(R.id.etDisplayName)).perform(typeText("Test User"), closeSoftKeyboard())
        onView(withId(R.id.etPassword)).perform(typeText("password123"), closeSoftKeyboard())
        onView(withId(R.id.etConfirmPassword)).perform(typeText("differentpass"), closeSoftKeyboard())
        onView(withId(R.id.btnRegister)).perform(click())

        Thread.sleep(300)
        onView(withId(R.id.tvError)).check(matches(isDisplayed()))
        onView(withId(R.id.tvError)).check(matches(withText("Passwords do not match")))
    }

    @Test
    fun emptyFieldsShowsRequiredError() {
        goToRegister()
        onView(withId(R.id.btnRegister)).perform(click())

        Thread.sleep(300)
        onView(withId(R.id.tvError)).check(matches(isDisplayed()))
        onView(withId(R.id.tvError)).check(matches(withText("All fields are required")))
    }

    @Test
    fun registerScreenHasAllRequiredFields() {
        goToRegister()
        onView(withId(R.id.etUsername)).check(matches(isDisplayed()))
        onView(withId(R.id.etDisplayName)).check(matches(isDisplayed()))
        onView(withId(R.id.etPassword)).check(matches(isDisplayed()))
        onView(withId(R.id.etConfirmPassword)).check(matches(isDisplayed()))
        onView(withId(R.id.btnRegister)).check(matches(isDisplayed()))
    }
}
