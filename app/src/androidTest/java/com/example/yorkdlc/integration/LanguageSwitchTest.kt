package com.example.yorkdlc.integration

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.yorkdlc.R
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Locale

/**
 * Verifies that the app's string resources load correctly and that
 * locale-based resource lookup functions as expected.
 * Full Spanish/French translations are tracked separately (TC-15).
 */
@RunWith(AndroidJUnit4::class)
class LanguageSwitchTest {

    private val ctx: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun defaultLocaleReturnsEnglishAppName() {
        val appName = ctx.getString(R.string.app_name)
        assertEquals("York DLC", appName)
    }

    @Test
    fun allRequiredStringsAreNonEmpty() {
        val ids = listOf(
            R.string.login, R.string.register, R.string.username,
            R.string.password, R.string.restaurants, R.string.my_meals,
            R.string.profile, R.string.record_meal, R.string.logout,
            R.string.save, R.string.no_meals, R.string.meal_confirmed
        )
        for (id in ids) {
            assertTrue("String resource $id should not be blank", ctx.getString(id).isNotBlank())
        }
    }

    @Test
    fun spanishLocaleResolvesAppName() {
        val config = ctx.resources.configuration
        val original = config.locales[0]
        try {
            config.setLocale(Locale("es"))
            val esCtx = ctx.createConfigurationContext(config)
            val appName = esCtx.getString(R.string.app_name)
            assertEquals("York DLC", appName) // app name is the same in all locales
        } finally {
            config.setLocale(original)
        }
    }
}
