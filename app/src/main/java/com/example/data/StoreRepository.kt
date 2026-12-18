package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

class StoreRepository(private val dao: StoreDao) {

    val allApps: Flow<List<AppEntity>> = dao.observeAllApps()
    val recentSearches: Flow<List<RecentSearchEntity>> = dao.observeRecentSearches()

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (dao.getAppCount() == 0) {
            dao.insertApps(CatalogSeedData.initialApps)
            dao.insertReviews(CatalogSeedData.initialReviews)
        } else {
            val backfillIds = listOf(
                "tnpay_app",
                "paypal_app",
                "creator_pro_20",
                "velvet_notes",
                "skyline_chess",
                "nova_beats",
                "pixelforge_2d",
                "cyber_drift",
                "horizon_drive"
            )
            backfillIds.forEach { appId ->
                if (!dao.appExists(appId)) {
                    CatalogSeedData.initialApps.firstOrNull { it.id == appId }?.let {
                        dao.insertApp(it)
                    }
                    val reviews = CatalogSeedData.initialReviews.filter { it.appId == appId }
                    if (reviews.isNotEmpty() && dao.getReviewsForAppOnce(appId).isEmpty()) {
                        dao.insertReviews(reviews)
                    }
                }
            }
        }
    }

    fun observeApp(appId: String): Flow<AppEntity?> = dao.observeAppById(appId)

    fun observeReviews(appId: String): Flow<List<AppReviewEntity>> = dao.observeReviewsForApp(appId)

    suspend fun completeInstallOrUpdate(appId: String) {
        dao.updateInstallStatus(
            appId = appId,
            installed = true,
            hasUpdate = false,
            timestamp = System.currentTimeMillis()
        )
    }

    suspend fun uninstallApp(appId: String) {
        dao.updateInstallStatus(
            appId = appId,
            installed = false,
            hasUpdate = false,
            timestamp = 0L
        )
    }

    suspend fun updateAllInstalled() {
        dao.markAllUpdated(System.currentTimeMillis())
    }

    suspend fun toggleWishlist(appId: String, wishlisted: Boolean) {
        dao.updateWishlist(appId, wishlisted)
    }

    suspend fun addReview(app: AppEntity, authorName: String, rating: Int, title: String, body: String) {
        val review = AppReviewEntity(
            appId = app.id,
            authorName = authorName.ifBlank { "AppVault Member" },
            rating = rating.coerceIn(1, 5),
            title = title.trim(),
            body = body.trim(),
            createdAt = System.currentTimeMillis(),
            isUserReview = true
        )
        dao.insertReview(review)

        // Update aggregate app rating smoothly
        val totalScore = (app.rating * app.ratingCount) + review.rating
        val newCount = app.ratingCount + 1
        val newAverage = ((totalScore / newCount) * 10.0).roundToInt() / 10.0
        dao.updateAppRatingStats(app.id, newAverage.coerceIn(1.0, 5.0), newCount)
    }

    suspend fun saveSearchQuery(query: String) {
        val trimmed = query.trim()
        if (trimmed.isNotEmpty()) {
            dao.insertRecentSearch(RecentSearchEntity(query = trimmed, timestamp = System.currentTimeMillis()))
        }
    }

    suspend fun removeSearchQuery(query: String) {
        dao.deleteRecentSearch(query)
    }

    suspend fun clearAllSearches() {
        dao.clearRecentSearches()
    }

    suspend fun publishApp(app: AppEntity) {
        dao.insertApp(app)
    }

    suspend fun removeSubmittedApp(appId: String) {
        dao.deleteAppById(appId)
    }
}
