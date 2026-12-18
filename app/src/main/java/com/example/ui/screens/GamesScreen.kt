package com.example.ui.screens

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppEntity
import com.example.ui.ChartFilter
import com.example.ui.StoreUiState
import com.example.ui.components.AccountAvatarButton
import com.example.ui.components.AppListRow
import com.example.ui.components.AppScreenshotPreview
import com.example.ui.components.AppSquircleIcon
import com.example.ui.components.GetActionButton
import com.example.ui.components.StoreSectionHeader

@Composable
fun GamesScreen(
    uiState: StoreUiState,
    accountInitial: String,
    gameCenterLevel: Int,
    gameCenterXp: Int,
    onAccountClick: () -> Unit,
    onGameCenterClick: () -> Unit,
    onSelectCategory: (String) -> Unit,
    onSelectChartFilter: (ChartFilter) -> Unit,
    onAddAppClick: () -> Unit,
    onAppClick: (String) -> Unit,
    onAppActionClick: (AppEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val categories = remember {
        listOf("All", "Action", "Adventure", "Indie", "Puzzle", "Racing", "Strategy")
    }

    val filteredGames = remember(uiState.games, uiState.selectedGameCategory) {
        if (uiState.selectedGameCategory == "All") {
            uiState.games
        } else {
            uiState.games.filter { it.category.equals(uiState.selectedGameCategory, ignoreCase = true) }
        }
    }

    val featuredGames = remember(filteredGames) {
        filteredGames.filter { it.isFeatured }.ifEmpty { filteredGames }
    }

    val chartGames = remember(filteredGames, uiState.gamesChartFilter) {
        when (uiState.gamesChartFilter) {
            ChartFilter.TOP_FREE -> filteredGames.filter { it.isFree }.sortedBy { it.chartRank }
            ChartFilter.TOP_PAID -> filteredGames.filter { !it.isFree }.sortedBy { it.chartRank }
            ChartFilter.TOP_RATED -> filteredGames.sortedByDescending { it.rating }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Games",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            FilledTonalButton(
                                onClick = onAddAppClick,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("games_add_app_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add App")
                            }
                            AccountAvatarButton(
                                initial = accountInitial,
                                onClick = onAccountClick,
                                tag = "games_account_button"
                            )
                        }
                    }

                    // iOS Game Center Entry Banner
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(onClick = onGameCenterClick)
                            .testTag("games_open_game_center"),
                        shape = RoundedCornerShape(20.dp),
                        shadowElevation = 4.dp
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF007AFF), Color(0xFF5856D6))
                                    )
                                )
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SportsEsports,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "Game Center • Niveau $gameCenterLevel",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White
                                        )
                                        Text(
                                            text = "$gameCenterXp XP • Trophées & Défis",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.88f)
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = "Open Game Center",
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(categories) { category ->
                            val selected = uiState.selectedGameCategory == category
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectCategory(category) },
                                label = { Text(category) },
                                modifier = Modifier.testTag("game_cat_$category"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }
            }

            // Spotlight Games Carousel
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(featuredGames, key = { it.id }) { game ->
                        SpotlightItemCard(
                            app = game,
                            kicker = if (game.isFree) "FEATURED GAME" else "PREMIUM PICK • ${game.priceText}",
                            uiState = uiState,
                            onCardClick = { onAppClick(game.id) },
                            onActionClick = { onAppActionClick(game) }
                        )
                    }
                }
            }

            // Top Charts Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    StoreSectionHeader(title = "Top Charts")

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ChartFilter.entries.forEach { filter ->
                            val selected = uiState.gamesChartFilter == filter
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectChartFilter(filter) },
                                label = { Text(filter.label) },
                                modifier = Modifier.testTag("games_chart_${filter.name}"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }

                    if (chartGames.isEmpty()) {
                        EmptyCategoryNotice(
                            message = "No games match this filter in ${uiState.selectedGameCategory}.",
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    } else {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp
                        ) {
                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                chartGames.forEachIndexed { index, game ->
                                    AppListRow(
                                        app = game,
                                        installState = uiState.installStateFor(game),
                                        downloadProgress = uiState.downloadProgress[game.id],
                                        onAppClick = { onAppClick(game.id) },
                                        onActionClick = { onAppActionClick(game) },
                                        rankNumber = index + 1,
                                        showCategoryInsteadOfSubtitle = true
                                    )
                                    if (index < chartGames.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(start = 114.dp, end = 16.dp),
                                            color = MaterialTheme.colorScheme.outlineVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // What We're Playing Horizontal Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    StoreSectionHeader(title = "What We're Playing")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(uiState.games.reversed()) { idx, game ->
                            CompactAppSquareTile(
                                app = game,
                                onClick = { onAppClick(game.id) },
                                modifier = Modifier.testTag("playing_tile_${idx}_${game.id}")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SpotlightItemCard(
    app: AppEntity,
    kicker: String,
    uiState: StoreUiState,
    onCardClick: () -> Unit,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = Color(app.accentColorHex)
    val secondary = Color(app.secondaryColorHex)

    Surface(
        modifier = modifier
            .width(316.dp)
            .testTag("spotlight_${app.id}"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier
                .clickable(onClick = onCardClick)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = kicker,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = app.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = app.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(166.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(primary.copy(alpha = 0.25f), secondary.copy(alpha = 0.2f))))
            ) {
                AppScreenshotPreview(
                    app = app,
                    slideIndex = 0,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppSquircleIcon(app = app, size = 44.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.developer,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${app.category} • ${app.sizeMb} MB",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                GetActionButton(
                    app = app,
                    installState = uiState.installStateFor(app),
                    downloadProgress = uiState.downloadProgress[app.id],
                    onClick = onActionClick
                )
            }
        }
    }
}

@Composable
fun CompactAppSquareTile(
    app: AppEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.width(136.dp),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppSquircleIcon(app = app, size = 68.dp)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = app.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = app.category,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (app.isFree) "Free" else app.priceText,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun EmptyCategoryNotice(
    message: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(20.dp)
        )
    }
}
