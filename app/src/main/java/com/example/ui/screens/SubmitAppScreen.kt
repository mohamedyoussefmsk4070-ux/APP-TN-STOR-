package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Publish
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.components.AppSquirclePreviewIcon
import com.example.ui.components.StoreIconChoices

private data class GradientPalette(
    val label: String,
    val primaryHex: Long,
    val secondaryHex: Long
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubmitAppScreen(
    onBackClick: () -> Unit,
    onPublishApp: (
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
        secondaryColorHex: Long
    ) -> Unit,
    defaultDeveloperName: String = "",
    modifier: Modifier = Modifier
) {
    val palettes = remember {
        listOf(
            GradientPalette("Cobalt", 0xFF0070F3, 0xFFFB7185),
            GradientPalette("Emerald", 0xFF10B981, 0xFF0284C7),
            GradientPalette("Indigo", 0xFF6366F1, 0xFFEC4899),
            GradientPalette("Sunset", 0xFFF97316, 0xFFDC2626),
            GradientPalette("Teal", 0xFF0D9488, 0xFFF59E0B),
            GradientPalette("Violet", 0xFF8B5CF6, 0xFF06B6D4)
        )
    }

    val appCategories = remember {
        listOf("Productivity", "Photo & Video", "Finance", "Health & Fitness", "Music", "Utilities", "Developer Tools")
    }
    val gameCategories = remember {
        listOf("Action", "Adventure", "Indie", "Puzzle", "Racing", "Strategy")
    }
    val paidPrices = remember { listOf("$0.99", "$1.99", "$4.99", "$9.99", "$20.00", "$49.99") }

    var isGame by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(appCategories.first()) }
    var name by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var developer by remember(defaultDeveloperName) { mutableStateOf(defaultDeveloperName) }
    var version by remember { mutableStateOf("1.0.0") }
    var sizeText by remember { mutableStateOf("42") }
    var isFree by remember { mutableStateOf(true) }
    var selectedPrice by remember { mutableStateOf("$20.00") }
    var customPriceInput by remember { mutableStateOf("20.00") }
    var description by remember { mutableStateOf("") }
    var whatsNew by remember { mutableStateOf("") }
    var selectedIconKey by remember { mutableStateOf(StoreIconChoices.first().first) }
    var selectedPalette by remember { mutableStateOf(palettes.first()) }

    val availableCategories = if (isGame) gameCategories else appCategories

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Add App to Store",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("submit_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Live Storefront Card Preview
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "LIVE STORE PREVIEW",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 3.dp,
                            shadowElevation = 2.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppSquirclePreviewIcon(
                                    iconKey = selectedIconKey,
                                    accentColorHex = selectedPalette.primaryHex,
                                    secondaryColorHex = selectedPalette.secondaryHex,
                                    contentDescription = "Preview icon",
                                    size = 64.dp
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = name.ifBlank { "Your App Name" },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = subtitle.ifBlank { "$selectedCategory • ${developer.ifBlank { "Indie Creator" }}" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (isGame) "Game • $selectedCategory" else "App • $selectedCategory",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                        .padding(horizontal = 16.dp, vertical = 7.dp)
                                ) {
                                    Text(
                                        text = if (isFree) "GET" else selectedPrice,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                // Store Section & Category
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Storefront Section",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FilterChip(
                                selected = !isGame,
                                onClick = {
                                    isGame = false
                                    selectedCategory = appCategories.first()
                                },
                                label = { Text("App") },
                                modifier = Modifier.testTag("submit_type_app"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                            FilterChip(
                                selected = isGame,
                                onClick = {
                                    isGame = true
                                    selectedCategory = gameCategories.first()
                                },
                                label = { Text("Game") },
                                modifier = Modifier.testTag("submit_type_game"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(availableCategories) { category ->
                                FilterChip(
                                    selected = selectedCategory == category,
                                    onClick = { selectedCategory = category },
                                    label = { Text(category) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                )
                            }
                        }
                    }
                }

                // Icon Emblem & Gradient Picker
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Icon Style",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(StoreIconChoices, key = { it.first }) { (key, label) ->
                                val selected = selectedIconKey == key
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { selectedIconKey = key }
                                        .padding(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .then(
                                                if (selected) {
                                                    Modifier.border(
                                                        2.5.dp,
                                                        MaterialTheme.colorScheme.primary,
                                                        RoundedCornerShape(16.dp)
                                                    )
                                                } else Modifier
                                            )
                                            .padding(3.dp)
                                    ) {
                                        AppSquirclePreviewIcon(
                                            iconKey = key,
                                            accentColorHex = selectedPalette.primaryHex,
                                            secondaryColorHex = selectedPalette.secondaryHex,
                                            contentDescription = label,
                                            size = 48.dp
                                        )
                                    }
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = 3.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            palettes.forEach { palette ->
                                val selected = selectedPalette == palette
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable { selectedPalette = palette }
                                        .padding(4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(
                                                        Color(palette.primaryHex),
                                                        Color(palette.secondaryHex)
                                                    )
                                                )
                                            )
                                            .then(
                                                if (selected) {
                                                    Modifier.border(2.5.dp, MaterialTheme.colorScheme.onBackground, CircleShape)
                                                } else Modifier
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "${palette.label} selected",
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // App Metadata Form Fields
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "App Information",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        OutlinedTextField(
                            value = name,
                            onValueChange = { if (it.length <= 30) name = it },
                            label = { Text("App Name *") },
                            placeholder = { Text("e.g. TaskPulse") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("submit_name_input")
                        )
                        OutlinedTextField(
                            value = subtitle,
                            onValueChange = { subtitle = it },
                            label = { Text("Short Tagline") },
                            placeholder = { Text("e.g. Fast daily planner & notes") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("submit_subtitle_input")
                        )
                        OutlinedTextField(
                            value = developer,
                            onValueChange = { developer = it },
                            label = { Text("Developer / Studio") },
                            placeholder = { Text("e.g. Your Studio") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("submit_developer_input")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = version,
                                onValueChange = { version = it },
                                label = { Text("Version") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = sizeText,
                                onValueChange = { input -> sizeText = input.filter { it.isDigit() } },
                                label = { Text("Size (MB)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Pricing Section
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Pricing",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FilterChip(
                                selected = isFree,
                                onClick = { isFree = true },
                                label = { Text("Free (GET)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                            FilterChip(
                                selected = !isFree,
                                onClick = { isFree = false },
                                label = { Text("Paid") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                        if (!isFree) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(paidPrices) { price ->
                                    FilterChip(
                                        selected = selectedPrice == price,
                                        onClick = {
                                            selectedPrice = price
                                            customPriceInput = price.removePrefix("$")
                                        },
                                        label = { Text(price) },
                                        modifier = Modifier.testTag("price_chip_${price.removePrefix("$")}"),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = customPriceInput,
                                onValueChange = { raw ->
                                    val sanitized = raw.filter { it.isDigit() || it == '.' }.take(8)
                                    customPriceInput = sanitized
                                    val parsed = sanitized.toDoubleOrNull()
                                    if (parsed != null && parsed > 0.0) {
                                        selectedPrice = String.format(java.util.Locale.US, "$%.2f", parsed)
                                    }
                                },
                                label = { Text("Custom Price (USD)") },
                                placeholder = { Text("20.00") },
                                prefix = { Text("$") },
                                supportingText = {
                                    Text("Supports PayPal, Google Card, Apple Card & TNPay checkout")
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("submit_custom_price_input")
                            )
                        }
                    }
                }

                // Description & Release Notes
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Description") },
                            placeholder = { Text("Tell users what makes your app special...") },
                            minLines = 3,
                            maxLines = 5,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("submit_description_input")
                        )
                        OutlinedTextField(
                            value = whatsNew,
                            onValueChange = { whatsNew = it },
                            label = { Text("What's New") },
                            placeholder = { Text("• Initial release features") },
                            minLines = 2,
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Publish Button
                item {
                    Button(
                        onClick = {
                            onPublishApp(
                                name,
                                subtitle,
                                developer,
                                selectedCategory,
                                isGame,
                                isFree,
                                selectedPrice,
                                sizeText.toIntOrNull() ?: 42,
                                version,
                                description,
                                whatsNew,
                                selectedIconKey,
                                selectedPalette.primaryHex,
                                selectedPalette.secondaryHex
                            )
                        },
                        enabled = name.isNotBlank(),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("publish_app_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Publish,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Publish to Store",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}
