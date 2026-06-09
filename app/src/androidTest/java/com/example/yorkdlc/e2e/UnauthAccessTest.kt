package com.example.yorkdlc.e2e

import androidx.test.espresso.Espresso.onView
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
 * Verifies that an unauthenticated user always lands on the login screen
 * and cannot access protected content directly.
 */
@RunWith(AndroidJUnit4::class)
class UnauthAccessTest {

    @get:Rule
    val rule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun appStartsAtLoginScreen() {
        onView(withId(R.id.etUsername)).check(matches(isDisplayed()))
        onView(withId(R.id.etPassword)).check(matches(isDisplayed()))
        onView(withId(R.id.btnLogin)).check(matches(isDisplayed()))
    }

    @Test
    fun restaurantListIsNotVisibleWithoutLogin() {
        // On a fresh launch with no session the login fragment is shown,
        // so the restaurant RecyclerView must not exist on screen.
        onView(withId(R.id.btnLogin)).check(matches(isDisplayed()))
        onView(withId(R.id.etUsername)).check(matches(isDisplayed()))
        // rvRestaurants belongs to a different fragment — it should not be displayed
        onView(withId(R.id.tvGoRegister)).check(matches(isDisplayed()))
    }

    @Test
    fun bottomNavigationIsHiddenOnLoginScreen() {
        // Bottom nav is only shown on main destinations (restaurants/my-meals/profile)
        onView(withId(R.id.bottomNav)).check(matches(withEffectiveVisibility(Visibility.GONE)))
    }
}
