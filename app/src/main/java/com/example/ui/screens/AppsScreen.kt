package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppEntity
import com.example.ui.ChartFilter
import com.example.ui.StoreUiState
import com.example.ui.components.AccountAvatarButton
import com.example.ui.components.AppListRow
import com.example.ui.components.StoreSectionHeader

@Composable
fun AppsScreen(
    uiState: StoreUiState,
    accountInitial: String,
    onAccountClick: () -> Unit,
    onSelectCategory: (String) -> Unit,
    onSelectChartFilter: (ChartFilter) -> Unit,
    onAddAppClick: () -> Unit,
    onAppClick: (String) -> Unit,
    onAppActionClick: (AppEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val categories = remember {
        listOf(
            "All",
            "Productivity",
            "Photo & Video",
            "Finance",
            "Health & Fitness",
            "Music",
            "Utilities",
            "Developer Tools"
        )
    }

    val filteredApps = remember(uiState.nonGameApps, uiState.selectedAppCategory) {
        if (uiState.selectedAppCategory == "All") {
            uiState.nonGameApps
        } else {
            uiState.nonGameApps.filter { it.category.equals(uiState.selectedAppCategory, ignoreCase = true) }
        }
    }

    val featuredApps = remember(filteredApps) {
        filteredApps.filter { it.isFeatured }.ifEmpty { filteredApps }
    }

    val chartApps = remember(filteredApps, uiState.appsChartFilter) {
        when (uiState.appsChartFilter) {
            ChartFilter.TOP_FREE -> filteredApps.filter { it.isFree }.sortedBy { it.chartRank }
            ChartFilter.TOP_PAID -> filteredApps.filter { !it.isFree }.sortedBy { it.chartRank }
            ChartFilter.TOP_RATED -> filteredApps.sortedByDescending { it.rating }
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
                            text = "Apps",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            FilledTonalButton(
                                onClick = onAddAppClick,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("apps_add_app_button")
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
                                tag = "apps_account_button"
                            )
                        }
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(categories) { category ->
                            val selected = uiState.selectedAppCategory == category
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectCategory(category) },
                                label = { Text(category) },
                                modifier = Modifier.testTag("app_cat_$category"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }
            }

            // Spotlight Apps Carousel
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(featuredApps, key = { it.id }) { app ->
                        SpotlightItemCard(
                            app = app,
                            kicker = if (app.isFree) "ESSENTIAL APP" else "PRO TOOL • ${app.priceText}",
                            uiState = uiState,
                            onCardClick = { onAppClick(app.id) },
                            onActionClick = { onAppActionClick(app) }
                        )
                    }
                }
            }

            // Top Apps Chart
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
                            val selected = uiState.appsChartFilter == filter
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectChartFilter(filter) },
                                label = { Text(filter.label) },
                                modifier = Modifier.testTag("apps_chart_${filter.name}"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }

                    if (chartApps.isEmpty()) {
                        EmptyCategoryNotice(
                            message = "No apps match this filter in ${uiState.selectedAppCategory}.",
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
                                chartApps.forEachIndexed { index, app ->
                                    AppListRow(
                                        app = app,
                                        installState = uiState.installStateFor(app),
                                        downloadProgress = uiState.downloadProgress[app.id],
                                        onAppClick = { onAppClick(app.id) },
                                        onActionClick = { onAppActionClick(app) },
                                        rankNumber = index + 1,
                                        showCategoryInsteadOfSubtitle = true
                                    )
                                    if (index < chartApps.lastIndex) {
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

            // Must-Have Toolkit
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    StoreSectionHeader(title = "Must-Have Toolkit")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.nonGameApps.sortedByDescending { it.rating }, key = { it.id }) { app ->
                            CompactAppSquareTile(
                                app = app,
                                onClick = { onAppClick(app.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}
