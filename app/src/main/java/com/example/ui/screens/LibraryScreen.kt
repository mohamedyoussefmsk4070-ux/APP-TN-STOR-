package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Publish
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppEntity
import com.example.ui.LibraryFilter
import com.example.ui.StoreUiState
import com.example.ui.components.AccountAvatarButton
import com.example.ui.components.AppSquircleIcon
import com.example.ui.components.GetActionButton
import com.example.ui.theme.InstallMint

@Composable
fun LibraryScreen(
    uiState: StoreUiState,
    accountInitial: String,
    onAccountClick: () -> Unit,
    onSelectFilter: (LibraryFilter) -> Unit,
    onUpdateAllClick: () -> Unit,
    onAddAppClick: () -> Unit,
    onAppClick: (String) -> Unit,
    onAppActionClick: (AppEntity) -> Unit,
    onUninstallClick: (AppEntity) -> Unit,
    onToggleWishlistClick: (AppEntity) -> Unit,
    onDeleteSubmittedClick: (AppEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val expandedNotes = remember { mutableStateMapOf<String, Boolean>() }

    val activeList = when (uiState.libraryFilter) {
        LibraryFilter.UPDATES -> uiState.pendingUpdates
        LibraryFilter.INSTALLED -> uiState.installedApps
        LibraryFilter.WISHLIST -> uiState.wishlistedApps
        LibraryFilter.PUBLISHED -> uiState.submittedApps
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Library",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (uiState.libraryFilter == LibraryFilter.UPDATES && uiState.pendingUpdates.isNotEmpty()) {
                                TextButton(
                                    onClick = onUpdateAllClick,
                                    modifier = Modifier.testTag("update_all_button")
                                ) {
                                    Text(
                                        text = "Update All",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                            FilledTonalButton(
                                onClick = onAddAppClick,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("library_add_app_button")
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
                                tag = "library_account_button"
                            )
                        }
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(LibraryFilter.entries) { filter ->
                            val count = when (filter) {
                                LibraryFilter.UPDATES -> uiState.pendingUpdates.size
                                LibraryFilter.INSTALLED -> uiState.installedApps.size
                                LibraryFilter.WISHLIST -> uiState.wishlistedApps.size
                                LibraryFilter.PUBLISHED -> uiState.submittedApps.size
                            }
                            FilterChip(
                                selected = uiState.libraryFilter == filter,
                                onClick = { onSelectFilter(filter) },
                                label = {
                                    Text(if (count > 0) "${filter.label} ($count)" else filter.label)
                                },
                                modifier = Modifier.testTag("library_filter_${filter.name}"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }
            }

            if (activeList.isEmpty()) {
                item {
                    LibraryEmptyState(
                        filter = uiState.libraryFilter,
                        onAddAppClick = onAddAppClick,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                    )
                }
            } else {
                items(activeList, key = { it.id }) { app ->
                    val isExpanded = expandedNotes[app.id] == true
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .clickable { onAppClick(app.id) }
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppSquircleIcon(app = app, size = 56.dp)
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = app.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Version ${app.version} • ${app.sizeMb} MB",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                GetActionButton(
                                    app = app,
                                    installState = uiState.installStateFor(app),
                                    downloadProgress = uiState.downloadProgress[app.id],
                                    onClick = { onAppActionClick(app) }
                                )

                                if (uiState.libraryFilter == LibraryFilter.INSTALLED) {
                                    IconButton(
                                        onClick = { onUninstallClick(app) },
                                        modifier = Modifier.testTag("uninstall_${app.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Uninstall ${app.name}",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                } else if (uiState.libraryFilter == LibraryFilter.WISHLIST) {
                                    IconButton(
                                        onClick = { onToggleWishlistClick(app) },
                                        modifier = Modifier.testTag("unsave_${app.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Remove ${app.name} from Saved",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                } else if (uiState.libraryFilter == LibraryFilter.PUBLISHED) {
                                    IconButton(
                                        onClick = { onDeleteSubmittedClick(app) },
                                        modifier = Modifier.testTag("delete_published_${app.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Remove ${app.name} from Store",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            if (uiState.libraryFilter == LibraryFilter.UPDATES) {
                                Spacer(modifier = Modifier.height(10.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { expandedNotes[app.id] = !isExpanded }
                                        .padding(top = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "What's New in ${app.version}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = if (isExpanded) "Hide release notes" else "Show release notes",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                AnimatedVisibility(visible = isExpanded) {
                                    Text(
                                        text = app.whatsNew,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = 8.dp)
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
private fun LibraryEmptyState(
    filter: LibraryFilter,
    onAddAppClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (icon, title, subtitle) = when (filter) {
        LibraryFilter.UPDATES -> Triple(
            Icons.Rounded.CheckCircle,
            "All Apps Are Up to Date",
            "Every installed app and game is running the latest release."
        )
        LibraryFilter.INSTALLED -> Triple(
            Icons.Rounded.SystemUpdateAlt,
            "No Installed Apps Yet",
            "Tap GET on any app or game in the store to add it to your library."
        )
        LibraryFilter.WISHLIST -> Triple(
            Icons.Rounded.BookmarkBorder,
            "Your Saved List Is Empty",
            "Tap the bookmark icon on any app page to save it for later."
        )
        LibraryFilter.PUBLISHED -> Triple(
            Icons.Rounded.Publish,
            "No Published Apps Yet",
            "Submit your own app or game to publish it directly into AppVault."
        )
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (filter == LibraryFilter.UPDATES) InstallMint else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (filter == LibraryFilter.PUBLISHED) {
                Spacer(modifier = Modifier.height(6.dp))
                Button(onClick = onAddAppClick) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Publish Your App")
                }
            }
        }
    }
}
