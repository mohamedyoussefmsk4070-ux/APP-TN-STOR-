package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.CatalogSeedData
import com.example.data.StoreDatabase
import com.example.data.StoreRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StoreRepositoryTest {

    private lateinit var database: StoreDatabase
    private lateinit var repository: StoreRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, StoreDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = StoreRepository(database.storeDao())
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun `seed catalog installs updates and persists review`() = runTest {
        repository.ensureSeeded()
        val apps = repository.allApps.first()
        assertEquals(CatalogSeedData.initialApps.size, apps.size)

        val targetApp = apps.first { !it.isInstalled }
        repository.completeInstallOrUpdate(targetApp.id)
        val updatedApp = repository.observeApp(targetApp.id).first()!!
        assertTrue(updatedApp.isInstalled)
        assertFalse(updatedApp.hasUpdate)

        repository.toggleWishlist(targetApp.id, !targetApp.isWishlisted)
        val wishlistedApp = repository.observeApp(targetApp.id).first()!!
        assertEquals(!targetApp.isWishlisted, wishlistedApp.isWishlisted)

        val initialReviewCount = repository.observeReviews(targetApp.id).first().size
        repository.addReview(wishlistedApp, "Tester", 5, "Great app", "Works cleanly")
        val reviewsAfter = repository.observeReviews(targetApp.id).first()
        assertEquals(initialReviewCount + 1, reviewsAfter.size)
        assertEquals("Great app", reviewsAfter.first().title)
    }
}
