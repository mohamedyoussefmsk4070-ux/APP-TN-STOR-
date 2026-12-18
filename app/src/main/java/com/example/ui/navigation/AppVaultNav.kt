package com.example.ui.navigation

import android.app.Application
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.AccountRepository
import com.example.data.AppEntity
import com.example.data.AppInstallState
import com.example.data.GiftCodeParser
import com.example.data.GiftCurrency
import com.example.data.LiquidGlassConfig
import com.example.data.LiquidGlassPreferences
import com.example.data.StoreNotificationHelper
import com.example.data.WalletCard
import com.example.ui.AccountViewModel
import com.example.ui.AppStoreViewModel
import com.example.ui.UiState
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.auth.authStateFlow
import com.example.ui.auth.signOut
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.components.LiquidGlassContainer
import com.example.ui.components.LocalLiquidGlass
import com.example.ui.screens.AccountWalletScreen
import com.example.ui.screens.AppDetailScreen
import com.example.ui.screens.AppsScreen
import com.example.ui.screens.DeveloperConsoleScreen
import com.example.ui.screens.GameCenterScreen
import com.example.ui.screens.GamesScreen
import com.example.ui.screens.GiftCardTab
import com.example.ui.screens.GiftCardsScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PurchaseHistoryScreen
import com.example.ui.screens.ReviewsHubScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StoryDetailScreen
import com.example.ui.screens.SubmitAppScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.InstallMint
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToLong

private enum class StoreTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    TODAY("today", "Today", Icons.Rounded.Today, Icons.Outlined.Today),
    GAMES("games", "Games", Icons.Rounded.SportsEsports, Icons.Outlined.SportsEsports),
    APPS("apps", "Apps", Icons.Rounded.Apps, Icons.Outlined.Apps),
    LIBRARY("library", "Library", Icons.Rounded.CollectionsBookmark, Icons.Outlined.CollectionsBookmark),
    SEARCH("search", "Search", Icons.Rounded.Search, Icons.Outlined.Search)
}

private const val ROUTE_APP_DETAIL = "app_detail/{appId}"
private const val ROUTE_STORY_DETAIL = "story_detail/{storyId}"
private const val ROUTE_SUBMIT_APP = "submit_app"
private const val ROUTE_ACCOUNT = "account"
private const val ROUTE_DEVELOPER_CONSOLE = "developer_console"
private const val ROUTE_SETTINGS = "settings"
private const val ROUTE_GIFT_CARDS = "gift_cards?tab={tab}&code={code}"
private const val ROUTE_PURCHASE_HISTORY = "purchase_history"
private const val ROUTE_NOTIFICATIONS = "notifications"
private const val ROUTE_GAME_CENTER = "game_center"
private const val ROUTE_REVIEWS_HUB = "reviews_hub"

private fun giftCardsRoute(tab: GiftCardTab = GiftCardTab.BUY, code: String = ""): String =
    "gift_cards?tab=${tab.name.lowercase()}&code=${Uri.encode(code)}"

@Composable
fun AppVaultApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val glassPreferences = remember(context) { LiquidGlassPreferences(context) }
    val liquidGlassConfig by glassPreferences.configFlow.collectAsStateWithLifecycle(
        initialValue = LiquidGlassConfig()
    )

    CompositionLocalProvider(LocalLiquidGlass provides liquidGlassConfig) {
        // Initialize FirebaseAuth off the critical frame-1 main thread so MainActivity commits
        // its initial SurfaceSyncGroup frame immediately without stalling.
        val firebaseAuth by produceState<FirebaseAuth?>(initialValue = null) {
            value = withContext(Dispatchers.IO) { Firebase.auth }
        }

        val auth = firebaseAuth
        if (auth == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            )
            return@CompositionLocalProvider
        }

        val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

        LaunchedEffect(auth) {
            withFrameNanos { }
            delay(350L)
            if (auth.currentUser == null) {
                val credentialManager = CredentialManager.create(context)
                attemptAutoSignIn(
                    context = context,
                    credentialManager = credentialManager,
                    onAuthSuccess = {},
                    onUnauthenticated = {},
                    scope = scope
                )
            }
        }

        val user = currentUser
        if (user == null) {
            AuthScreen(onAuthSuccess = {})
        } else {
            key(user.uid) {
                AuthenticatedStorefront(
                    currentUser = user,
                    glassPreferences = glassPreferences,
                    onSignOutClick = {
                        val credentialManager = CredentialManager.create(context)
                        signOut(credentialManager = credentialManager, scope = scope)
                    }
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedStorefront(
    currentUser: FirebaseUser,
    glassPreferences: LiquidGlassPreferences,
    onSignOutClick: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val application = context.applicationContext as Application
    val viewModel: AppStoreViewModel = viewModel(factory = AppStoreViewModel.Factory(application))
    val accountViewModel: AccountViewModel = viewModel(
        key = currentUser.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                AccountViewModel(AccountRepository(db), currentUser.uid)
            }
        }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val profileState by accountViewModel.profileState.collectAsStateWithLifecycle()
    val cardsState by accountViewModel.cardsState.collectAsStateWithLifecycle()
    val publishedAppsState by accountViewModel.publishedAppsState.collectAsStateWithLifecycle()
    val purchasesState by accountViewModel.purchasesState.collectAsStateWithLifecycle()
    val notificationsState by accountViewModel.notificationsState.collectAsStateWithLifecycle()
    val userReviewsState by accountViewModel.userReviewsState.collectAsStateWithLifecycle()
    val gameCenterState by accountViewModel.gameCenterState.collectAsStateWithLifecycle()
    val liquidGlass = LocalLiquidGlass.current

    var pendingCheckoutApp by remember { mutableStateOf<AppEntity?>(null) }

    val purchasesList = (purchasesState as? UiState.Success)?.data.orEmpty()
    val notificationsList = (notificationsState as? UiState.Success)?.data.orEmpty()
    val unreadNotificationsCount = remember(notificationsList) {
        notificationsList.count { !it.read }
    }
    val gameCenterProfile = (gameCenterState as? UiState.Success)?.data
    val gameCenterLevel = gameCenterProfile?.level ?: 1
    val gameCenterXp = gameCenterProfile?.xp ?: 120

    val accountInitial = remember(currentUser.displayName, currentUser.email) {
        currentUser.displayName?.takeIf { it.isNotBlank() }
            ?: currentUser.email?.takeIf { it.isNotBlank() }
            ?: "A"
    }

    val resolvedDeveloperStudio = (profileState as? UiState.Success)?.data?.developerStudio
        ?.takeIf { it.isNotBlank() }
        ?: (currentUser.displayName?.takeIf { it.isNotBlank() } ?: "")

    LaunchedEffect(currentUser.uid) {
        accountViewModel.initializeAccount(
            displayName = currentUser.displayName ?: currentUser.email?.substringBefore("@") ?: "AppVault Member",
            email = currentUser.email,
            providerLabel = "Google"
        )
    }

    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(accountViewModel) {
        accountViewModel.events.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(accountViewModel, context) {
        accountViewModel.systemAlerts.collect { alert ->
            StoreNotificationHelper.postIfPermitted(
                context = context,
                title = alert.title,
                message = alert.message
            )
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isTopLevelRoute = StoreTab.entries.any { tab ->
        currentDestination?.hierarchy?.any { it.route == tab.route } == true
    }

    val navigateToTab: (StoreTab) -> Unit = { tab ->
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val openAccount: () -> Unit = {
        navController.navigate(ROUTE_ACCOUNT) {
            launchSingleTop = true
        }
    }

    val handleAppAction: (AppEntity) -> Unit = { app ->
        val state = uiState.installStateFor(app)
        when {
            state == AppInstallState.NOT_INSTALLED && !app.isFree -> {
                pendingCheckoutApp = app
            }
            state == AppInstallState.NOT_INSTALLED && app.isFree -> {
                viewModel.onAppPrimaryAction(app)
                accountViewModel.recordFreeAppAcquisition(app)
            }
            state == AppInstallState.INSTALLED && app.isGame -> {
                viewModel.onAppPrimaryAction(app)
                accountViewModel.recordGameLaunchOrChallenge(app.name, 1650)
            }
            else -> {
                viewModel.onAppPrimaryAction(app)
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            LiquidGlassBackdrop()

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (isTopLevelRoute && !useNavigationRail) {
                        val barModifier = if (liquidGlass.enabled) {
                            Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        } else {
                            Modifier
                        }
                        LiquidGlassContainer(
                            modifier = barModifier.fillMaxWidth(),
                            shape = if (liquidGlass.enabled) RoundedCornerShape(26.dp) else RoundedCornerShape(0.dp)
                        ) {
                            NavigationBar(
                                containerColor = Color.Transparent,
                                tonalElevation = 0.dp
                            ) {
                                StoreTab.entries.forEach { tab ->
                                    val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                                    val updateBadgeCount = if (tab == StoreTab.LIBRARY) uiState.pendingUpdates.size else 0
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateToTab(tab) },
                                        icon = {
                                            BadgedBox(
                                                badge = {
                                                    if (updateBadgeCount > 0) {
                                                        Badge {
                                                            Text(updateBadgeCount.toString())
                                                        }
                                                    }
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label
                                                )
                                            }
                                        },
                                        label = { Text(tab.label) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag("nav_${tab.route}")
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isTopLevelRoute && useNavigationRail) {
                        LiquidGlassContainer(
                            shape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp)
                        ) {
                            NavigationRail(
                                containerColor = Color.Transparent
                            ) {
                                StoreTab.entries.forEach { tab ->
                                    val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                                    val updateBadgeCount = if (tab == StoreTab.LIBRARY) uiState.pendingUpdates.size else 0
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateToTab(tab) },
                                        icon = {
                                            BadgedBox(
                                                badge = {
                                                    if (updateBadgeCount > 0) {
                                                        Badge {
                                                            Text(updateBadgeCount.toString())
                                                        }
                                                    }
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label
                                                )
                                            }
                                        },
                                        label = { Text(tab.label) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag("rail_${tab.route}")
                                    )
                                }
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        NavHost(
                            navController = navController,
                            startDestination = StoreTab.TODAY.route
                        ) {
                            composable(StoreTab.TODAY.route) {
                                TodayScreen(
                                    uiState = uiState,
                                    accountInitial = accountInitial,
                                    unreadNotificationsCount = unreadNotificationsCount,
                                    onAccountClick = openAccount,
                                    onNotificationsClick = {
                                        navController.navigate(ROUTE_NOTIFICATIONS) { launchSingleTop = true }
                                    },
                                    onGiftCardsClick = {
                                        navController.navigate(giftCardsRoute(GiftCardTab.BUY)) { launchSingleTop = true }
                                    },
                                    onRedeemCodeClick = {
                                        navController.navigate(giftCardsRoute(GiftCardTab.REDEEM)) { launchSingleTop = true }
                                    },
                                    onHistoryClick = {
                                        navController.navigate(ROUTE_PURCHASE_HISTORY) { launchSingleTop = true }
                                    },
                                    onGameCenterClick = {
                                        navController.navigate(ROUTE_GAME_CENTER) { launchSingleTop = true }
                                    },
                                    onReviewsHubClick = {
                                        navController.navigate(ROUTE_REVIEWS_HUB) { launchSingleTop = true }
                                    },
                                    onSelectRecommendationFocus = viewModel::selectRecommendationFocus,
                                    onAppClick = { appId -> navController.navigate("app_detail/$appId") },
                                    onStoryClick = { storyId -> navController.navigate("story_detail/$storyId") },
                                    onAppActionClick = handleAppAction,
                                    onLibraryShortcutClick = { navigateToTab(StoreTab.LIBRARY) }
                                )
                            }

                            composable(StoreTab.GAMES.route) {
                                GamesScreen(
                                    uiState = uiState,
                                    accountInitial = accountInitial,
                                    gameCenterLevel = gameCenterLevel,
                                    gameCenterXp = gameCenterXp,
                                    onAccountClick = openAccount,
                                    onGameCenterClick = {
                                        navController.navigate(ROUTE_GAME_CENTER) { launchSingleTop = true }
                                    },
                                    onSelectCategory = viewModel::selectGameCategory,
                                    onSelectChartFilter = viewModel::selectGamesChartFilter,
                                    onAddAppClick = { navController.navigate(ROUTE_SUBMIT_APP) },
                                    onAppClick = { appId -> navController.navigate("app_detail/$appId") },
                                    onAppActionClick = handleAppAction
                                )
                            }

                            composable(StoreTab.APPS.route) {
                                AppsScreen(
                                    uiState = uiState,
                                    accountInitial = accountInitial,
                                    onAccountClick = openAccount,
                                    onSelectCategory = viewModel::selectAppCategory,
                                    onSelectChartFilter = viewModel::selectAppsChartFilter,
                                    onAddAppClick = { navController.navigate(ROUTE_SUBMIT_APP) },
                                    onAppClick = { appId -> navController.navigate("app_detail/$appId") },
                                    onAppActionClick = handleAppAction
                                )
                            }

                            composable(StoreTab.LIBRARY.route) {
                                LibraryScreen(
                                    uiState = uiState,
                                    accountInitial = accountInitial,
                                    onAccountClick = openAccount,
                                    onSelectFilter = viewModel::selectLibraryFilter,
                                    onUpdateAllClick = viewModel::updateAllApps,
                                    onAddAppClick = { navController.navigate(ROUTE_SUBMIT_APP) },
                                    onAppClick = { appId -> navController.navigate("app_detail/$appId") },
                                    onAppActionClick = handleAppAction,
                                    onUninstallClick = viewModel::uninstallApp,
                                    onToggleWishlistClick = viewModel::toggleWishlist,
                                    onDeleteSubmittedClick = viewModel::deleteSubmittedApp
                                )
                            }

                            composable(StoreTab.SEARCH.route) {
                                SearchScreen(
                                    uiState = uiState,
                                    accountInitial = accountInitial,
                                    onAccountClick = openAccount,
                                    onQueryChange = viewModel::updateSearchQuery,
                                    onSearchSubmit = viewModel::submitSearch,
                                    onRemoveRecent = viewModel::removeRecentSearch,
                                    onClearRecent = viewModel::clearRecentSearches,
                                    onAppClick = { appId -> navController.navigate("app_detail/$appId") },
                                    onAppActionClick = handleAppAction
                                )
                            }

                            composable(
                                route = ROUTE_APP_DETAIL,
                                arguments = listOf(navArgument("appId") { type = NavType.StringType })
                            ) { backStackEntry ->
                                val appId = backStackEntry.arguments?.getString("appId").orEmpty()
                                val app by viewModel.observeApp(appId).collectAsStateWithLifecycle(initialValue = null)
                                val reviews by viewModel.observeReviews(appId).collectAsStateWithLifecycle(initialValue = emptyList())

                                val resolvedApp = app ?: uiState.apps.firstOrNull { it.id == appId }
                                if (resolvedApp != null) {
                                    AppDetailScreen(
                                        app = resolvedApp,
                                        reviews = reviews,
                                        installState = uiState.installStateFor(resolvedApp),
                                        downloadProgress = uiState.downloadProgress[resolvedApp.id],
                                        onBackClick = { navController.popBackStack() },
                                        onActionClick = { handleAppAction(resolvedApp) },
                                        onUninstallClick = { viewModel.uninstallApp(resolvedApp) },
                                        onToggleWishlist = { viewModel.toggleWishlist(resolvedApp) },
                                        onSubmitReview = { author, rating, title, body ->
                                            viewModel.submitReview(resolvedApp, author, rating, title, body)
                                            accountViewModel.syncUserReview(resolvedApp, author, rating, title, body)
                                        }
                                    )
                                }
                            }

                            composable(
                                route = ROUTE_STORY_DETAIL,
                                arguments = listOf(navArgument("storyId") { type = NavType.StringType })
                            ) { backStackEntry ->
                                val storyId = backStackEntry.arguments?.getString("storyId").orEmpty()
                                val story = uiState.stories.firstOrNull { it.id == storyId }
                                if (story != null) {
                                    StoryDetailScreen(
                                        story = story,
                                        uiState = uiState,
                                        onBackClick = { navController.popBackStack() },
                                        onAppClick = { appId -> navController.navigate("app_detail/$appId") },
                                        onAppActionClick = handleAppAction
                                    )
                                }
                            }

                            composable(ROUTE_SUBMIT_APP) {
                                SubmitAppScreen(
                                    defaultDeveloperName = resolvedDeveloperStudio,
                                    onBackClick = { navController.popBackStack() },
                                    onPublishApp = { name, subtitle, developer, category, isGame, isFree, priceText, sizeMb, version, description, whatsNew, iconKey, accentHex, secondaryHex ->
                                        viewModel.publishUserApp(
                                            name = name,
                                            subtitle = subtitle,
                                            developer = developer,
                                            category = category,
                                            isGame = isGame,
                                            isFree = isFree,
                                            priceText = priceText,
                                            sizeMb = sizeMb,
                                            version = version,
                                            description = description,
                                            whatsNew = whatsNew,
                                            iconKey = iconKey,
                                            accentColorHex = accentHex,
                                            secondaryColorHex = secondaryHex,
                                            onPublished = { publishedApp ->
                                                accountViewModel.syncPublishedApp(publishedApp)
                                                navController.navigate("app_detail/${publishedApp.id}") {
                                                    popUpTo(ROUTE_SUBMIT_APP) { inclusive = true }
                                                }
                                            }
                                        )
                                    }
                                )
                            }

                            composable(ROUTE_ACCOUNT) {
                                AccountWalletScreen(
                                    profileState = profileState,
                                    cardsState = cardsState,
                                    publishedAppsState = publishedAppsState,
                                    purchasesCount = purchasesList.size,
                                    unreadNotificationsCount = unreadNotificationsCount,
                                    fallbackDisplayName = currentUser.displayName ?: "AppVault Member",
                                    fallbackEmail = currentUser.email.orEmpty(),
                                    onBackClick = { navController.popBackStack() },
                                    onSignOutClick = onSignOutClick,
                                    onAddCard = accountViewModel::addCard,
                                    onTopUpCard = accountViewModel::topUpCard,
                                    onSetDefaultCard = accountViewModel::setDefaultCard,
                                    onDeleteCard = accountViewModel::deleteCard,
                                    onGiftCardsClick = { navController.navigate(giftCardsRoute(GiftCardTab.BUY)) },
                                    onRedeemCodeClick = { navController.navigate(giftCardsRoute(GiftCardTab.REDEEM)) },
                                    onPurchaseHistoryClick = { navController.navigate(ROUTE_PURCHASE_HISTORY) },
                                    onNotificationsClick = { navController.navigate(ROUTE_NOTIFICATIONS) },
                                    onGameCenterClick = { navController.navigate(ROUTE_GAME_CENTER) },
                                    onReviewsHubClick = { navController.navigate(ROUTE_REVIEWS_HUB) },
                                    onDeveloperClick = { navController.navigate(ROUTE_DEVELOPER_CONSOLE) },
                                    onSettingsClick = { navController.navigate(ROUTE_SETTINGS) },
                                    onAddAppClick = { navController.navigate(ROUTE_SUBMIT_APP) },
                                    onPublishedAppClick = { appId ->
                                        if (uiState.apps.any { it.id == appId }) {
                                            navController.navigate("app_detail/$appId")
                                        }
                                    }
                                )
                            }

                            composable(
                                route = ROUTE_GIFT_CARDS,
                                arguments = listOf(
                                    navArgument("tab") {
                                        type = NavType.StringType
                                        defaultValue = "buy"
                                    },
                                    navArgument("code") {
                                        type = NavType.StringType
                                        defaultValue = ""
                                    }
                                )
                            ) { backStackEntry ->
                                val rawTab = backStackEntry.arguments?.getString("tab").orEmpty()
                                val rawCode = backStackEntry.arguments?.getString("code").orEmpty()
                                val initialTab = GiftCardTab.entries.firstOrNull {
                                    it.name.equals(rawTab, ignoreCase = true)
                                } ?: GiftCardTab.BUY
                                GiftCardsScreen(
                                    cardsState = cardsState,
                                    purchasesState = purchasesState,
                                    initialTab = initialTab,
                                    initialRedeemCode = rawCode,
                                    onBackClick = { navController.popBackStack() },
                                    onHistoryClick = {
                                        navController.navigate(ROUTE_PURCHASE_HISTORY) { launchSingleTop = true }
                                    },
                                    onProcessGiftCard = accountViewModel::buyOrSendGiftCard,
                                    onRedeemGiftCode = accountViewModel::redeemGiftCode
                                )
                            }

                            composable(ROUTE_PURCHASE_HISTORY) {
                                PurchaseHistoryScreen(
                                    purchasesState = purchasesState,
                                    onBackClick = { navController.popBackStack() },
                                    onOpenGiftShop = {
                                        navController.navigate(giftCardsRoute(GiftCardTab.BUY)) { launchSingleTop = true }
                                    },
                                    onRedeemCodeClick = { giftCode ->
                                        navController.navigate(giftCardsRoute(GiftCardTab.REDEEM, giftCode)) {
                                            launchSingleTop = true
                                        }
                                    },
                                    onAppClick = { appId ->
                                        if (uiState.apps.any { it.id == appId }) {
                                            navController.navigate("app_detail/$appId")
                                        }
                                    }
                                )
                            }

                            composable(ROUTE_NOTIFICATIONS) {
                                NotificationsScreen(
                                    notificationsState = notificationsState,
                                    onBackClick = { navController.popBackStack() },
                                    onMarkRead = accountViewModel::markNotificationRead,
                                    onMarkAllRead = accountViewModel::markAllNotificationsRead
                                )
                            }

                            composable(ROUTE_GAME_CENTER) {
                                GameCenterScreen(
                                    gameCenterState = gameCenterState,
                                    storeUiState = uiState,
                                    fallbackGamertag = currentUser.displayName ?: "AppVault Player",
                                    onBackClick = { navController.popBackStack() },
                                    onUpdateGamertag = accountViewModel::updateGamertag,
                                    onPlayGame = accountViewModel::recordGameLaunchOrChallenge,
                                    onAppClick = { appId -> navController.navigate("app_detail/$appId") }
                                )
                            }

                            composable(ROUTE_REVIEWS_HUB) {
                                ReviewsHubScreen(
                                    storeUiState = uiState,
                                    userReviewsState = userReviewsState,
                                    defaultAuthorName = currentUser.displayName ?: "AppVault Member",
                                    onBackClick = { navController.popBackStack() },
                                    onAppClick = { appId -> navController.navigate("app_detail/$appId") },
                                    onSubmitReview = { app, author, rating, title, body ->
                                        viewModel.submitReview(app, author, rating, title, body)
                                        accountViewModel.syncUserReview(app, author, rating, title, body)
                                    }
                                )
                            }

                            composable(ROUTE_DEVELOPER_CONSOLE) {
                                DeveloperConsoleScreen(
                                    profileState = profileState,
                                    publishedAppsState = publishedAppsState,
                                    localSubmittedApps = uiState.submittedApps,
                                    fallbackDisplayName = currentUser.displayName ?: "AppVault",
                                    onBackClick = { navController.popBackStack() },
                                    onActivateDeveloper = accountViewModel::activateDeveloperAccount,
                                    onAddAppClick = { navController.navigate(ROUTE_SUBMIT_APP) },
                                    onAppClick = { appId ->
                                        if (uiState.apps.any { it.id == appId }) {
                                            navController.navigate("app_detail/$appId")
                                        }
                                    }
                                )
                            }

                            composable(ROUTE_SETTINGS) {
                                SettingsScreen(
                                    liquidGlass = liquidGlass,
                                    onToggleLiquidGlass = { enabled ->
                                        scope.launch { glassPreferences.setEnabled(enabled) }
                                    },
                                    onLevelChange = { level ->
                                        scope.launch { glassPreferences.setLevel(level) }
                                    },
                                    onBackClick = { navController.popBackStack() },
                                    onOpenWalletClick = {
                                        navController.navigate(ROUTE_ACCOUNT) {
                                            launchSingleTop = true
                                        }
                                    },
                                    onOpenDeveloperClick = {
                                        navController.navigate(ROUTE_DEVELOPER_CONSOLE) {
                                            launchSingleTop = true
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val checkoutApp = pendingCheckoutApp
    val availableCards = (cardsState as? UiState.Success)?.data.orEmpty()
    if (checkoutApp != null) {
        PaidAppCheckoutDialog(
            app = checkoutApp,
            cards = availableCards,
            onDismiss = { pendingCheckoutApp = null },
            onOpenWallet = {
                pendingCheckoutApp = null
                openAccount()
            },
            onConfirmPay = { selectedCard, usdAmountCents, promoCode ->
                pendingCheckoutApp = null
                accountViewModel.payForAppWithCard(
                    card = selectedCard,
                    app = checkoutApp,
                    usdAmountCents = usdAmountCents,
                    promoCode = promoCode,
                    onPaid = { viewModel.onAppPrimaryAction(checkoutApp) }
                )
            }
        )
    }
}

@Composable
private fun PaidAppCheckoutDialog(
    app: AppEntity,
    cards: List<WalletCard>,
    onDismiss: () -> Unit,
    onOpenWallet: () -> Unit,
    onConfirmPay: (WalletCard, Long, String?) -> Unit
) {
    val parsedDollars = remember(app.priceText) {
        app.priceText.replace(Regex("[^0-9.]"), "").toDoubleOrNull() ?: 1.99
    }
    val usdAmountCents = remember(parsedDollars) { (parsedDollars * 100.0).roundToLong() }
    var selectedCardId by remember(cards) {
        mutableStateOf(cards.firstOrNull { it.defaultCard }?.id ?: cards.firstOrNull()?.id.orEmpty())
    }
    var promoInput by remember { mutableStateOf("") }
    val normalizedPromo = promoInput.trim().uppercase()
    val hasHalfPromo = GiftCodeParser.isAppPromoCode(normalizedPromo)
    val effectiveUsdCents = remember(usdAmountCents, hasHalfPromo) {
        if (hasHalfPromo) ((usdAmountCents + 1L) / 2L).coerceAtLeast(1L) else usdAmountCents
    }
    val selectedCard = cards.firstOrNull { it.id == selectedCardId } ?: cards.firstOrNull()
    val convertedChargeCents = remember(effectiveUsdCents, selectedCard?.currency) {
        GiftCurrency.convertCents(effectiveUsdCents, "USD", selectedCard?.currency ?: "USD")
    }
    val convertedChargeLabel = remember(convertedChargeCents, selectedCard?.currency) {
        GiftCurrency.formatCents(convertedChargeCents, selectedCard?.currency ?: "USD")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "AppVault Checkout",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${app.name} • ${app.priceText}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (hasHalfPromo) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = InstallMint
                        ) {
                            Text(
                                text = "-50% PROMO",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                if (hasHalfPromo) {
                    val newUsdLabel = GiftCurrency.formatCents(effectiveUsdCents, "USD")
                    Text(
                        text = "Code $normalizedPromo appliqué : $newUsdLabel (au lieu de ${app.priceText})",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = InstallMint
                    )
                } else if (selectedCard != null && !selectedCard.currency.equals("USD", ignoreCase = true)) {
                    Text(
                        text = "Équivalent carte : $convertedChargeLabel",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                OutlinedTextField(
                    value = promoInput,
                    onValueChange = { promoInput = it.take(24) },
                    label = { Text("Code promo Apps (-50%)") },
                    placeholder = { Text("MSK407028") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkout_promo_input")
                )

                FilterChip(
                    selected = hasHalfPromo,
                    onClick = {
                        promoInput = if (hasHalfPromo) "" else "MSK407028"
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.LocalOffer,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text("Code promo -50% : MSK407028") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = InstallMint,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White
                    ),
                    modifier = Modifier.testTag("checkout_promo_chip")
                )

                Text(
                    text = "Choisir un mode de paiement (PayPal, Google, Apple, ou TNPay) :",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (cards.isEmpty()) {
                    Text(
                        text = "Aucune carte chargée pour le moment. Ouvrez votre Wallet pour ajouter ou charger une carte.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                } else {
                    cards.forEach { card ->
                        val isSelected = card.id == selectedCard?.id
                        val balanceLabel = GiftCurrency.formatCents(card.balanceCents, card.currency)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedCardId = card.id },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            },
                            border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = card.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "•••• ${card.lastFour} • $balanceLabel",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    if (selectedCard != null && selectedCard.balanceCents < convertedChargeCents) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Solde sur ${selectedCard.title} insuffisant ($convertedChargeLabel requis). Rechargez dans le Wallet ou choisissez une autre carte.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (selectedCard != null && selectedCard.balanceCents >= convertedChargeCents) {
                Button(
                    onClick = {
                        onConfirmPay(selectedCard, usdAmountCents, if (hasHalfPromo) normalizedPromo else null)
                    },
                    modifier = Modifier.testTag("confirm_checkout_button")
                ) {
                    Text(if (hasHalfPromo) "Payer $convertedChargeLabel (-50%)" else "Payer $convertedChargeLabel")
                }
            } else {
                Button(onClick = onOpenWallet) {
                    Text("Ouvrir Wallet")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}
