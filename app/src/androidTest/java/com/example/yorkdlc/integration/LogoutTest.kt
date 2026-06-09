package com.example.yorkdlc.integration

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.yorkdlc.data.db.AppDatabase
import com.example.yorkdlc.data.db.entity.User
import com.example.yorkdlc.data.repository.AuthRepository
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LogoutTest {

    private lateinit var db: AppDatabase
    private lateinit var repo: AuthRepository

    @Before
    fun setUp() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(ctx, AppDatabase::class.java).build()
        repo = AuthRepository(db.userDao(), ctx)
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun logoutClearsCurrentUserId() = runTest {
        repo.register("alice", "Alice", "pass")
        assertNotEquals(-1L, repo.currentUserId)

        repo.logout()
        assertEquals(-1L, repo.currentUserId)
    }

    @Test
    fun currentUserIsNullAfterLogout() = runTest {
        repo.register("bob", "Bob", "pass")
        repo.logout()
        assertNull(repo.currentUser())
    }

    @Test
    fun loginAfterLogoutRestoresSession() = runTest {
        repo.register("carol", "Carol", "pass123")
        val idAfterRegister = repo.currentUserId
        repo.logout()

        repo.login("carol", "pass123")
        assertEquals(idAfterRegister, repo.currentUserId)
    }

    @Test
    fun logoutIsIdempotent() = runTest {
        repo.register("dave", "Dave", "pass")
        repo.logout()
        repo.logout() // second logout should not throw
        assertEquals(-1L, repo.currentUserId)
    }
}
