package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Redeem
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppEntity
import com.example.data.EditorialStory
import com.example.ui.PersonalizedPick
import com.example.ui.StoreUiState
import com.example.ui.components.AccountAvatarButton
import com.example.ui.components.AppListRow
import com.example.ui.components.AppSquircleIcon
import com.example.ui.components.GetActionButton
import com.example.ui.components.LiquidGlassContainer
import com.example.ui.components.StoreSectionHeader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TodayScreen(
    uiState: StoreUiState,
    accountInitial: String,
    unreadNotificationsCount: Int,
    onAccountClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onGiftCardsClick: () -> Unit,
    onRedeemCodeClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onGameCenterClick: () -> Unit,
    onReviewsHubClick: () -> Unit,
    onSelectRecommendationFocus: (String) -> Unit,
    onAppClick: (String) -> Unit,
    onStoryClick: (String) -> Unit,
    onAppActionClick: (AppEntity) -> Unit,
    onLibraryShortcutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateLabel = remember {
        SimpleDateFormat("EEEE, MMM d", Locale.getDefault())
            .format(Date())
            .uppercase(Locale.getDefault())
    }

    val largeStories = remember(uiState.stories) { uiState.stories.filter { it.isLargeHero } }
    val collectionStories = remember(uiState.stories) { uiState.stories.filter { !it.isLargeHero } }
    val spotlightApps = remember(uiState.apps) { uiState.apps.filter { it.isFeatured }.take(6) }
    val appsById = remember(uiState.apps) { uiState.apps.associateBy { it.id } }
    val focusChoices = remember { listOf("All", "Games", "Apps", "Pro Paid") }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(top = 10.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // iOS App Store Editorial Today Header + Notifications + Library + Account
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = dateLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Today",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onNotificationsClick,
                            modifier = Modifier.testTag("today_notifications_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadNotificationsCount > 0) {
                                        Badge(
                                            containerColor = MaterialTheme.colorScheme.tertiary,
                                            contentColor = Color.White
                                        ) {
                                            Text(unreadNotificationsCount.toString())
                                        }
                                    }
                                }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Notifications,
                                        contentDescription = "Notifications",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = onLibraryShortcutClick,
                            modifier = Modifier.testTag("today_library_shortcut")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (uiState.pendingUpdates.isNotEmpty()) {
                                        Badge(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = Color.White
                                        ) {
                                            Text(uiState.pendingUpdates.size.toString())
                                        }
                                    }
                                }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DownloadDone,
                                        contentDescription = "Open Library & Updates",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                        AccountAvatarButton(
                            initial = accountInitial,
                            onClick = onAccountClick,
                            tag = "today_account_button"
                        )
                    }
                }
            }

            // iOS Style Quick Store Shortcuts (Gift Cards 10/20/30/50, Game Center, History, Notes & Avis)
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        IosQuickHubPill(
                            icon = Icons.Rounded.CardGiftcard,
                            label = "Cartes Cadeaux",
                            accent = Color(0xFF007AFF),
                            onClick = onGiftCardsClick,
                            tag = "quick_gift_cards"
                        )
                    }
                    item {
                        IosQuickHubPill(
                            icon = Icons.Rounded.Redeem,
                            label = "Code Cadeau",
                            accent = Color(0xFFFF2D55),
                            onClick = onRedeemCodeClick,
                            tag = "quick_redeem_code"
                        )
                    }
                    item {
                        IosQuickHubPill(
                            icon = Icons.Rounded.SportsEsports,
                            label = "Game Center",
                            accent = Color(0xFF5856D6),
                            onClick = onGameCenterClick,
                            tag = "quick_game_center"
                        )
                    }
                    item {
                        IosQuickHubPill(
                            icon = Icons.Rounded.History,
                            label = "Historique",
                            accent = Color(0xFF34C759),
                            onClick = onHistoryClick,
                            tag = "quick_history"
                        )
                    }
                    item {
                        IosQuickHubPill(
                            icon = Icons.Rounded.Star,
                            label = "Notes & Avis",
                            accent = Color(0xFFF59E0B),
                            onClick = onReviewsHubClick,
                            tag = "quick_reviews"
                        )
                    }
                }
            }

            // Personalized Recommendations Carousel ("Recommandé pour vous")
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StoreSectionHeader(title = "Pour Vous • Recommandé")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(focusChoices) { focus ->
                            FilterChip(
                                selected = uiState.recommendationFocus == focus,
                                onClick = { onSelectRecommendationFocus(focus) },
                                label = {
                                    Text(
                                        when (focus) {
                                            "All" -> "Pour Vous"
                                            "Pro Paid" -> "Pro ($20 & +)"
                                            else -> focus
                                        }
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.personalizedPicks, key = { it.app.id }) { pick ->
                            PersonalizedRecommendationCard(
                                pick = pick,
                                uiState = uiState,
                                onCardClick = { onAppClick(pick.app.id) },
                                onActionClick = { onAppActionClick(pick.app) }
                            )
                        }
                    }
                }
            }

            // Large Hero Story Cards (App of the Day & Game of the Day)
            items(largeStories, key = { it.id }) { story ->
                val leadApp = story.featuredAppIds.firstOrNull()?.let { appsById[it] }
                EditorialHeroCard(
                    story = story,
                    leadApp = leadApp,
                    uiState = uiState,
                    onStoryClick = { onStoryClick(story.id) },
                    onAppClick = { leadApp?.let { onAppClick(it.id) } },
                    onAppActionClick = { leadApp?.let(onAppActionClick) },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            // Curated Collections Carousel
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    StoreSectionHeader(title = "Curated Collections")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(collectionStories, key = { it.id }) { story ->
                            CollectionStoryCard(
                                story = story,
                                onClick = { onStoryClick(story.id) }
                            )
                        }
                    }
                }
            }

            // Editor's Top Picks Grouped iOS Card
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    StoreSectionHeader(title = "Sélection iOS App Store")
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        shadowElevation = 1.dp
                    ) {
                        Column(modifier = Modifier.padding(vertical = 6.dp)) {
                            spotlightApps.forEachIndexed { index, app ->
                                AppListRow(
                                    app = app,
                                    installState = uiState.installStateFor(app),
                                    downloadProgress = uiState.downloadProgress[app.id],
                                    onAppClick = { onAppClick(app.id) },
                                    onActionClick = { onAppActionClick(app) }
                                )
                                if (index < spotlightApps.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 90.dp, end = 16.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IosQuickHubPill(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    tag: String
) {
    LiquidGlassContainer(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(50)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(15.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun PersonalizedRecommendationCard(
    pick: PersonalizedPick,
    uiState: StoreUiState,
    onCardClick: () -> Unit,
    onActionClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(268.dp)
            .testTag("recommended_card_${pick.app.id}"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .clickable(onClick = onCardClick)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
            ) {
                Text(
                    text = pick.reason,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AppSquircleIcon(app = pick.app, size = 54.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pick.app.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = pick.app.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "★ ${String.format(Locale.US, "%.1f", pick.app.rating)} • ${pick.app.category}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                GetActionButton(
                    app = pick.app,
                    installState = uiState.installStateFor(pick.app),
                    downloadProgress = uiState.downloadProgress[pick.app.id],
                    onClick = onActionClick
                )
            }
        }
    }
}

@Composable
private fun EditorialHeroCard(
    story: EditorialStory,
    leadApp: AppEntity?,
    uiState: StoreUiState,
    onStoryClick: () -> Unit,
    onAppClick: () -> Unit,
    onAppActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("story_card_${story.id}"),
        shape = RoundedCornerShape(26.dp),
        shadowElevation = 6.dp,
        tonalElevation = 4.dp,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.clickable(onClick = onStoryClick)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(248.dp)
            ) {
                Image(
                    painter = painterResource(id = story.heroDrawableRes),
                    contentDescription = story.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.25f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.84f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFFFACC15),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = story.kicker,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = story.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = story.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (leadApp != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onAppClick)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppSquircleIcon(app = leadApp, size = 48.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = leadApp.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = leadApp.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    GetActionButton(
                        app = leadApp,
                        installState = uiState.installStateFor(leadApp),
                        downloadProgress = uiState.downloadProgress[leadApp.id],
                        onClick = onAppActionClick
                    )
                }
            }
        }
    }
}

@Composable
private fun CollectionStoryCard(
    story: EditorialStory,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(276.dp)
            .height(206.dp)
            .testTag("collection_card_${story.id}"),
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 4.dp,
        tonalElevation = 2.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(onClick = onClick)
        ) {
            Image(
                painter = painterResource(id = story.heroDrawableRes),
                contentDescription = story.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.1f),
                                Color.Black.copy(alpha = 0.85f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = story.kicker,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.85f),
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = story.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
