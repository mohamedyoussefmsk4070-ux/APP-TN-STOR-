package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppEntity
import com.example.data.AppInstallState
import com.example.data.AppReviewEntity
import com.example.data.CatalogSeedData
import com.example.data.EditorialStory
import com.example.data.RecentSearchEntity
import com.example.data.StoreDatabase
import com.example.data.StoreRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ChartFilter(val label: String) {
    TOP_FREE("Top Free"),
    TOP_PAID("Top Paid"),
    TOP_RATED("Top Rated")
}

enum class LibraryFilter(val label: String) {
    UPDATES("Updates"),
    INSTALLED("Installed"),
    WISHLIST("Saved"),
    PUBLISHED("Published")
}

data class PersonalizedPick(
    val app: AppEntity,
    val reason: String
)

data class StoreUiState(
    val apps: List<AppEntity> = emptyList(),
    val stories: List<EditorialStory> = CatalogSeedData.editorialStories,
    val downloadProgress: Map<String, Float> = emptyMap(),
    val selectedGameCategory: String = "All",
    val selectedAppCategory: String = "All",
    val gamesChartFilter: ChartFilter = ChartFilter.TOP_FREE,
    val appsChartFilter: ChartFilter = ChartFilter.TOP_FREE,
    val libraryFilter: LibraryFilter = LibraryFilter.UPDATES,
    val searchQuery: String = "",
    val recentSearches: List<RecentSearchEntity> = emptyList(),
    val recommendationFocus: String = "All",
    val isLoading: Boolean = true
) {
    val games: List<AppEntity> get() = apps.filter { it.isGame }
    val nonGameApps: List<AppEntity> get() = apps.filter { !it.isGame }
    val installedApps: List<AppEntity> get() = apps.filter { it.isInstalled }
    val pendingUpdates: List<AppEntity> get() = apps.filter { it.isInstalled && it.hasUpdate }
    val wishlistedApps: List<AppEntity> get() = apps.filter { it.isWishlisted }
    val submittedApps: List<AppEntity> get() = apps.filter { it.isUserSubmitted }

    val personalizedPicks: List<PersonalizedPick>
        get() {
            if (apps.isEmpty()) return emptyList()
            val ownedCategories = installedApps.map { it.category }.toSet()
            val savedCategories = wishlistedApps.map { it.category }.toSet()
            val searchTokens = recentSearches
                .flatMap { it.query.lowercase().split(" ") }
                .filter { it.length >= 2 }
                .toSet()

            val focusFiltered = when (recommendationFocus) {
                "Games" -> apps.filter { it.isGame }
                "Apps" -> apps.filter { !it.isGame }
                "Pro Paid" -> apps.filter { !it.isFree }
                else -> apps
            }

            return focusFiltered
                .map { app ->
                    var score = app.rating * 10.0
                    var reason = "Tendances iOS • ${app.category}"
                    val matchesSearch = searchTokens.any { token ->
                        app.name.lowercase().contains(token) ||
                            app.category.lowercase().contains(token) ||
                            app.tags.lowercase().contains(token)
                    }
                    when {
                        matchesSearch -> {
                            score += 35.0
                            reason = "Basé sur vos recherches"
                        }
                        app.isWishlisted -> {
                            score += 26.0
                            reason = "Dans vos favoris enregistrés"
                        }
                        app.category in savedCategories -> {
                            score += 22.0
                            reason = "Similaire à vos favoris ${app.category}"
                        }
                        app.category in ownedCategories && !app.isInstalled -> {
                            score += 20.0
                            val anchor = installedApps.firstOrNull { it.category == app.category }?.name ?: app.category
                            reason = "Parce que vous utilisez $anchor"
                        }
                        app.isUserSubmitted -> {
                            score += 18.0
                            reason = "Votre création AppVault"
                        }
                        !app.isFree -> {
                            score += 12.0
                            reason = "Sélection Pro • ${app.priceText}"
                        }
                    }
                    if (!app.isInstalled) score += 8.0
                    PersonalizedPick(app, reason) to score
                }
                .sortedByDescending { it.second }
                .map { it.first }
                .take(8)
        }

    fun installStateFor(app: AppEntity): AppInstallState = when {
        downloadProgress.containsKey(app.id) -> AppInstallState.DOWNLOADING
        app.isInstalled && app.hasUpdate -> AppInstallState.UPDATE_AVAILABLE
        app.isInstalled -> AppInstallState.INSTALLED
        else -> AppInstallState.NOT_INSTALLED
    }
}

class AppStoreViewModel(
    application: Application,
    private val repository: StoreRepository
) : AndroidViewModel(application) {

    private val _downloadProgress = MutableStateFlow<Map<String, Float>>(emptyMap())
    private val _selectedGameCategory = MutableStateFlow("All")
    private val _selectedAppCategory = MutableStateFlow("All")
    private val _gamesChartFilter = MutableStateFlow(ChartFilter.TOP_FREE)
    private val _appsChartFilter = MutableStateFlow(ChartFilter.TOP_FREE)
    private val _libraryFilter = MutableStateFlow(LibraryFilter.UPDATES)
    private val _searchQuery = MutableStateFlow("")
    private val _recommendationFocus = MutableStateFlow("All")

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private val activeDownloadJobs = mutableMapOf<String, Job>()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    val uiState: StateFlow<StoreUiState> = combine(
        repository.allApps,
        _downloadProgress,
        _selectedGameCategory,
        _selectedAppCategory,
        _gamesChartFilter,
        _appsChartFilter,
        _libraryFilter,
        _searchQuery,
        repository.recentSearches,
        _recommendationFocus
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val apps = values[0] as List<AppEntity>
        @Suppress("UNCHECKED_CAST")
        val downloads = values[1] as Map<String, Float>
        val gameCat = values[2] as String
        val appCat = values[3] as String
        val gameChart = values[4] as ChartFilter
        val appChart = values[5] as ChartFilter
        val libFilter = values[6] as LibraryFilter
        val query = values[7] as String
        @Suppress("UNCHECKED_CAST")
        val recent = values[8] as List<RecentSearchEntity>
        val recFocus = values[9] as String

        StoreUiState(
            apps = apps,
            downloadProgress = downloads,
            selectedGameCategory = gameCat,
            selectedAppCategory = appCat,
            gamesChartFilter = gameChart,
            appsChartFilter = appChart,
            libraryFilter = libFilter,
            searchQuery = query,
            recentSearches = recent,
            recommendationFocus = recFocus,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StoreUiState()
    )

    fun selectRecommendationFocus(focus: String) {
        _recommendationFocus.value = focus
    }

    fun observeApp(appId: String): Flow<AppEntity?> = repository.observeApp(appId)

    fun observeReviews(appId: String): Flow<List<AppReviewEntity>> = repository.observeReviews(appId)

    fun selectGameCategory(category: String) {
        _selectedGameCategory.value = category
    }

    fun selectAppCategory(category: String) {
        _selectedAppCategory.value = category
    }

    fun selectGamesChartFilter(filter: ChartFilter) {
        _gamesChartFilter.value = filter
    }

    fun selectAppsChartFilter(filter: ChartFilter) {
        _appsChartFilter.value = filter
    }

    fun selectLibraryFilter(filter: LibraryFilter) {
        _libraryFilter.value = filter
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun submitSearch(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            repository.saveSearchQuery(query)
        }
    }

    fun removeRecentSearch(query: String) {
        viewModelScope.launch {
            repository.removeSearchQuery(query)
        }
    }

    fun clearRecentSearches() {
        viewModelScope.launch {
            repository.clearAllSearches()
        }
    }

    fun onAppPrimaryAction(app: AppEntity) {
        val currentState = uiState.value.installStateFor(app)
        when (currentState) {
            AppInstallState.DOWNLOADING -> cancelDownload(app.id)
            AppInstallState.INSTALLED -> _events.tryEmit("Opening ${app.name}...")
            AppInstallState.NOT_INSTALLED, AppInstallState.UPDATE_AVAILABLE -> startDownload(app)
        }
    }

    private fun startDownload(app: AppEntity) {
        if (activeDownloadJobs.containsKey(app.id)) return
        val job = viewModelScope.launch {
            try {
                val steps = 20
                for (step in 1..steps) {
                    val progress = step / steps.toFloat()
                    _downloadProgress.update { it + (app.id to progress) }
                    delay(85L)
                }
                repository.completeInstallOrUpdate(app.id)
                val verb = if (app.hasUpdate) "Updated" else "Installed"
                _events.tryEmit("$verb ${app.name}")
            } finally {
                _downloadProgress.update { it - app.id }
                activeDownloadJobs.remove(app.id)
            }
        }
        activeDownloadJobs[app.id] = job
    }

    private fun cancelDownload(appId: String) {
        activeDownloadJobs.remove(appId)?.cancel()
        _downloadProgress.update { it - appId }
    }

    fun updateAllApps() {
        val pending = uiState.value.pendingUpdates
        if (pending.isEmpty()) return
        pending.forEach { startDownload(it) }
    }

    fun uninstallApp(app: AppEntity) {
        cancelDownload(app.id)
        viewModelScope.launch {
            repository.uninstallApp(app.id)
            _events.tryEmit("Removed ${app.name} from device")
        }
    }

    fun toggleWishlist(app: AppEntity) {
        viewModelScope.launch {
            val next = !app.isWishlisted
            repository.toggleWishlist(app.id, next)
            _events.tryEmit(if (next) "Saved ${app.name} to Wishlist" else "Removed ${app.name} from Wishlist")
        }
    }

    fun submitReview(app: AppEntity, authorName: String, rating: Int, title: String, body: String) {
        viewModelScope.launch {
            repository.addReview(app, authorName, rating, title, body)
            _events.tryEmit("Review published for ${app.name}")
        }
    }

    fun publishUserApp(
        name: String,
        subtitle: String,
        developer: String,
        category: String,
        isGame: Boolean,
        isFree: Boolean,
        priceText: String,
        sizeMb: Int,
        version: String,
        description: String,
        whatsNew: String,
        iconKey: String,
        accentColorHex: Long,
        secondaryColorHex: Long,
        onPublished: (AppEntity) -> Unit
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return

        val slug = cleanName.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').take(80).ifEmpty { "app" }
        val appId = "user_${slug}_${System.currentTimeMillis()}"
        val resolvedPrice = if (isFree) "GET" else priceText.ifBlank { "$1.99" }
        val newApp = AppEntity(
            id = appId,
            name = cleanName,
            subtitle = subtitle.trim().ifBlank { "$category • By ${developer.trim().ifBlank { "Indie Creator" }}" },
            developer = developer.trim().ifBlank { "Indie Creator" },
            category = category,
            isGame = isGame,
            priceText = resolvedPrice,
            isFree = isFree,
            hasInAppPurchases = false,
            rating = 5.0,
            ratingCount = 1,
            ageRating = "4+",
            chartRank = 1,
            sizeMb = sizeMb.coerceIn(1, 2000),
            version = version.trim().ifBlank { "1.0.0" },
            whatsNew = whatsNew.trim().ifBlank { "• Initial release on AppVault" },
            description = description.trim().ifBlank { "$cleanName is now available on AppVault." },
            privacySummary = "Data Not Collected",
            iconKey = iconKey,
            accentColorHex = accentColorHex,
            secondaryColorHex = secondaryColorHex,
            isFeatured = true,
            isInstalled = false,
            hasUpdate = false,
            isWishlisted = false,
            installedTimestamp = 0L,
            tags = "$cleanName,$category,$developer,${if (isGame) "game" else "app"}".lowercase(),
            isUserSubmitted = true
        )

        viewModelScope.launch {
            repository.publishApp(newApp)
            _events.tryEmit("Published $cleanName to AppVault")
            onPublished(newApp)
        }
    }

    fun deleteSubmittedApp(app: AppEntity) {
        if (!app.isUserSubmitted) return
        cancelDownload(app.id)
        viewModelScope.launch {
            repository.removeSubmittedApp(app.id)
            _events.tryEmit("Removed ${app.name} from store")
        }
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val db = StoreDatabase.getInstance(application)
            val repo = StoreRepository(db.storeDao())
            return AppStoreViewModel(application, repo) as T
        }
    }
}
