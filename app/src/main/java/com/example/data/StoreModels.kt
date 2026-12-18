package com.example.data

import androidx.annotation.DrawableRes
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "apps")
data class AppEntity(
    @PrimaryKey val id: String,
    val name: String,
    val subtitle: String,
    val developer: String,
    val category: String,
    val isGame: Boolean,
    val priceText: String,
    val isFree: Boolean,
    val hasInAppPurchases: Boolean,
    val rating: Double,
    val ratingCount: Int,
    val ageRating: String,
    val chartRank: Int,
    val sizeMb: Int,
    val version: String,
    val whatsNew: String,
    val description: String,
    val privacySummary: String,
    val iconKey: String,
    val accentColorHex: Long,
    val secondaryColorHex: Long,
    val isFeatured: Boolean,
    val isInstalled: Boolean,
    val hasUpdate: Boolean,
    val isWishlisted: Boolean,
    val installedTimestamp: Long,
    val tags: String,
    val isUserSubmitted: Boolean = false
)

@Entity(tableName = "reviews")
data class AppReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val appId: String,
    val authorName: String,
    val rating: Int,
    val title: String,
    val body: String,
    val createdAt: Long,
    val isUserReview: Boolean = false
)

@Entity(tableName = "recent_searches")
data class RecentSearchEntity(
    @PrimaryKey val query: String,
    val timestamp: Long
)

data class EditorialStory(
    val id: String,
    val kicker: String,
    val title: String,
    val subtitle: String,
    val bodyParagraphs: List<String>,
    @DrawableRes val heroDrawableRes: Int,
    val featuredAppIds: List<String>,
    val isLargeHero: Boolean = true,
    val accentHex: Long = 0xFF0070F3
)

enum class AppInstallState {
    NOT_INSTALLED,
    DOWNLOADING,
    INSTALLED,
    UPDATE_AVAILABLE
}
