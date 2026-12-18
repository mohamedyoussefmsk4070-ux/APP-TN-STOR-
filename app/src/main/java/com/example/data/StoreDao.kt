package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StoreDao {
    @Query("SELECT * FROM apps ORDER BY isFeatured DESC, chartRank ASC, name ASC")
    fun observeAllApps(): Flow<List<AppEntity>>

    @Query("SELECT * FROM apps WHERE id = :appId LIMIT 1")
    fun observeAppById(appId: String): Flow<AppEntity?>

    @Query("SELECT COUNT(*) FROM apps")
    suspend fun getAppCount(): Int

    @Query("SELECT EXISTS(SELECT 1 FROM apps WHERE id = :appId)")
    suspend fun appExists(appId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApps(apps: List<AppEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApp(app: AppEntity)

    @Query("DELETE FROM apps WHERE id = :appId")
    suspend fun deleteAppById(appId: String)

    @Query("UPDATE apps SET isInstalled = :installed, hasUpdate = :hasUpdate, installedTimestamp = :timestamp WHERE id = :appId")
    suspend fun updateInstallStatus(appId: String, installed: Boolean, hasUpdate: Boolean, timestamp: Long)

    @Query("UPDATE apps SET hasUpdate = 0, installedTimestamp = :timestamp WHERE isInstalled = 1 AND hasUpdate = 1")
    suspend fun markAllUpdated(timestamp: Long)

    @Query("UPDATE apps SET isWishlisted = :wishlisted WHERE id = :appId")
    suspend fun updateWishlist(appId: String, wishlisted: Boolean)

    @Query("UPDATE apps SET rating = :newRating, ratingCount = :newCount WHERE id = :appId")
    suspend fun updateAppRatingStats(appId: String, newRating: Double, newCount: Int)

    @Query("SELECT * FROM reviews WHERE appId = :appId ORDER BY isUserReview DESC, createdAt DESC")
    fun observeReviewsForApp(appId: String): Flow<List<AppReviewEntity>>

    @Query("SELECT * FROM reviews WHERE appId = :appId")
    suspend fun getReviewsForAppOnce(appId: String): List<AppReviewEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReviews(reviews: List<AppReviewEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: AppReviewEntity)

    @Query("SELECT * FROM recent_searches ORDER BY timestamp DESC LIMIT 8")
    fun observeRecentSearches(): Flow<List<RecentSearchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecentSearch(search: RecentSearchEntity)

    @Query("DELETE FROM recent_searches WHERE `query` = :query")
    suspend fun deleteRecentSearch(query: String)

    @Query("DELETE FROM recent_searches")
    suspend fun clearRecentSearches()
}
