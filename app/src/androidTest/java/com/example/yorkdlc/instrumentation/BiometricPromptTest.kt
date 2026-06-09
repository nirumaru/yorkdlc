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

/**
 * Verifies credential-based login prompt — the app uses BCrypt password
 * authentication rather than biometric hardware, so these tests cover the
 * login screen's field presence and error feedback.
 */
@RunWith(AndroidJUnit4::class)
class BiometricPromptTest {

    @get:Rule
    val rule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun loginScreenDisplaysUsernameAndPasswordFields() {
        onView(withId(R.id.etUsername)).check(matches(isDisplayed()))
        onView(withId(R.id.etPassword)).check(matches(isDisplayed()))
        onView(withId(R.id.btnLogin)).check(matches(isDisplayed()))
    }

    @Test
    fun loginWithUnknownCredentialsShowsErrorMessage() {
        onView(withId(R.id.etUsername)).perform(typeText("no_such_user"), closeSoftKeyboard())
        onView(withId(R.id.etPassword)).perform(typeText("wrongpass"), closeSoftKeyboard())
        onView(withId(R.id.btnLogin)).perform(click())

        Thread.sleep(500)
        onView(withId(R.id.tvError)).check(matches(isDisplayed()))
    }

    @Test
    fun loginScreenHasLinkToRegister() {
        onView(withId(R.id.tvGoRegister)).check(matches(isDisplayed()))
    }
}
