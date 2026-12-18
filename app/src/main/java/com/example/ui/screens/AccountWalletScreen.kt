package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCard
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PhoneIphone
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Redeem
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CloudPublishedApp
import com.example.data.UserProfile
import com.example.data.WalletCard
import com.example.data.WalletCardType
import com.example.ui.UiState
import com.example.ui.components.AppSquirclePreviewIcon
import com.example.ui.theme.InstallMint
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountWalletScreen(
    profileState: UiState<UserProfile?>,
    cardsState: UiState<List<WalletCard>>,
    publishedAppsState: UiState<List<CloudPublishedApp>>,
    purchasesCount: Int,
    unreadNotificationsCount: Int,
    fallbackDisplayName: String,
    fallbackEmail: String,
    onBackClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onAddCard: (
        cardType: WalletCardType,
        title: String,
        holderName: String,
        lastFour: String,
        balanceCents: Long,
        currency: String,
        makeDefault: Boolean
    ) -> Unit,
    onTopUpCard: (WalletCard, Long) -> Unit,
    onSetDefaultCard: (WalletCard, List<WalletCard>) -> Unit,
    onDeleteCard: (WalletCard) -> Unit,
    onGiftCardsClick: () -> Unit,
    onRedeemCodeClick: () -> Unit,
    onPurchaseHistoryClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onGameCenterClick: () -> Unit,
    onReviewsHubClick: () -> Unit,
    onDeveloperClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onAddAppClick: () -> Unit,
    onPublishedAppClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddCardDialog by remember { mutableStateOf(false) }

    val resolvedProfile = (profileState as? UiState.Success)?.data
    val displayName = resolvedProfile?.displayName?.ifBlank { fallbackDisplayName } ?: fallbackDisplayName
    val email = resolvedProfile?.email?.ifBlank { fallbackEmail } ?: fallbackEmail
    val isDeveloperActive = resolvedProfile?.developerAccount == true
    val developerStudio = resolvedProfile?.developerStudio.orEmpty()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = {
                Text(
                    text = "Account & Cards",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            navigationIcon = {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("account_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            },
            actions = {
                IconButton(
                    onClick = onSettingsClick,
                    modifier = Modifier.testTag("account_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Settings & Liquid Glass"
                    )
                }
                TextButton(
                    onClick = onSignOutClick,
                    modifier = Modifier.testTag("sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sign Out")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
            )
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Account Header Card
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(
                                                    MaterialTheme.colorScheme.primary,
                                                    MaterialTheme.colorScheme.secondary
                                                )
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = displayName.firstOrNull()?.uppercaseChar()?.toString() ?: "A",
                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = displayName,
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (email.isNotBlank()) {
                                        Text(
                                            text = email,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.VerifiedUser,
                                            contentDescription = null,
                                            tint = InstallMint,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Google Account Connected",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = InstallMint
                                        )
                                    }
                                }
                            }

                            // Apple ID Setup Notice Row
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PhoneIphone,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Apple ID Sign-In",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Requires configuring Apple Services ID in Firebase Console Authentication.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.Info,
                                        contentDescription = "Apple Sign-In setup note",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Store Services, Gift Cards, History, Notifications, Game Center, Developer & Settings
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            IosAccountShortcutRow(
                                icon = Icons.Rounded.CardGiftcard,
                                iconTint = Color(0xFF007AFF),
                                title = "Cartes Cadeaux & Envoi",
                                subtitle = "10, 20, 30, 50 • Dollar ($), Euro (€) & DNR",
                                badgeText = null,
                                tag = "open_gift_cards_row",
                                onClick = onGiftCardsClick,
                                showDivider = true
                            )
                            IosAccountShortcutRow(
                                icon = Icons.Rounded.Redeem,
                                iconTint = Color(0xFFFF2D55),
                                title = "Utiliser un code cadeau",
                                subtitle = "Activer un code ($ • € • DNR) sur votre Wallet",
                                badgeText = null,
                                tag = "open_redeem_code_row",
                                onClick = onRedeemCodeClick,
                                showDivider = true
                            )
                            IosAccountShortcutRow(
                                icon = Icons.Rounded.History,
                                iconTint = Color(0xFF34C759),
                                title = "Historique des achats",
                                subtitle = "Apps achetées & reçus de cartes cadeaux",
                                badgeText = if (purchasesCount > 0) purchasesCount.toString() else null,
                                tag = "open_purchase_history_row",
                                onClick = onPurchaseHistoryClick,
                                showDivider = true
                            )
                            IosAccountShortcutRow(
                                icon = Icons.Rounded.Notifications,
                                iconTint = Color(0xFFFF3B30),
                                title = "Notifications",
                                subtitle = "Alertes d'achats, cadeaux & Game Center",
                                badgeText = if (unreadNotificationsCount > 0) unreadNotificationsCount.toString() else null,
                                tag = "open_notifications_row",
                                onClick = onNotificationsClick,
                                showDivider = true
                            )
                            IosAccountShortcutRow(
                                icon = Icons.Rounded.SportsEsports,
                                iconTint = Color(0xFF5856D6),
                                title = "Game Center",
                                subtitle = "XP, trophées, pseudo & records",
                                badgeText = null,
                                tag = "open_game_center_row",
                                onClick = onGameCenterClick,
                                showDivider = true
                            )
                            IosAccountShortcutRow(
                                icon = Icons.Rounded.RateReview,
                                iconTint = Color(0xFFF59E0B),
                                title = "Notes & Avis",
                                subtitle = "Vos avis étoilés et top communauté",
                                badgeText = null,
                                tag = "open_reviews_hub_row",
                                onClick = onReviewsHubClick,
                                showDivider = true
                            )
                            IosAccountShortcutRow(
                                icon = Icons.Rounded.Code,
                                iconTint = MaterialTheme.colorScheme.primary,
                                title = if (isDeveloperActive) {
                                    "Developer Account • ${developerStudio.ifBlank { "Active" }}"
                                } else {
                                    "Create Developer Account"
                                },
                                subtitle = "Add apps & manage your AppVault Store console",
                                badgeText = null,
                                tag = "open_developer_account_row",
                                onClick = onDeveloperClick,
                                showDivider = true
                            )
                            IosAccountShortcutRow(
                                icon = Icons.Rounded.Settings,
                                iconTint = Color(0xFF0EA5E9),
                                title = "Paramètres • Real Liquid Glass",
                                subtitle = "Activer ON/OFF et niveau de flou & verre",
                                badgeText = null,
                                tag = "open_settings_row",
                                onClick = onSettingsClick,
                                showDivider = false
                            )
                        }
                    }
                }

                // Wallet Cards Section Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Store Wallet & Cards",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Google, Apple, PayPal & My App • TNPay",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FilledTonalButton(
                            onClick = { showAddCardDialog = true },
                            modifier = Modifier.testTag("add_wallet_card_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddCard,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Card")
                        }
                    }
                }

                when (cardsState) {
                    is UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                    is UiState.Error -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer
                            ) {
                                Text(
                                    text = cardsState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }
                    is UiState.Success -> {
                        val cards = cardsState.data
                        if (cards.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 1.dp
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CreditCard,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(36.dp)
                                        )
                                        Text(
                                            text = "No cards in your wallet yet",
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Button(onClick = { showAddCardDialog = true }) {
                                            Text("Add Google, Apple, PayPal, or TNPay Card")
                                        }
                                    }
                                }
                            }
                        } else {
                            items(cards, key = { it.id }) { card ->
                                BrandedWalletCard(
                                    card = card,
                                    onTopUpClick = { onTopUpCard(card, 2500L) },
                                    onSetDefaultClick = { onSetDefaultCard(card, cards) },
                                    onDeleteClick = { onDeleteCard(card) }
                                )
                            }
                        }
                    }
                }

                // Cloud Published Apps Section
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "My Store Submissions",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        TextButton(
                            onClick = onAddAppClick,
                            modifier = Modifier.testTag("account_publish_app_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Publish App")
                        }
                    }
                }

                when (publishedAppsState) {
                    is UiState.Loading -> {
                        item {
                            Text(
                                text = "Syncing published apps...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    is UiState.Error -> {
                        item {
                            Text(
                                text = publishedAppsState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                    is UiState.Success -> {
                        val apps = publishedAppsState.data
                        if (apps.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 1.dp
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "No cloud-synced apps yet",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Submit an app to the store and it syncs to your account.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        OutlinedButton(onClick = onAddAppClick) {
                                            Text("Add App")
                                        }
                                    }
                                }
                            }
                        } else {
                            items(apps, key = { it.id }) { app ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onPublishedAppClick(app.localAppId) },
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 1.dp
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        AppSquirclePreviewIcon(
                                            iconKey = app.iconKey,
                                            accentColorHex = app.accentColorHex,
                                            secondaryColorHex = app.secondaryColorHex,
                                            contentDescription = app.name,
                                            size = 48.dp
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = app.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "${app.category} • ${app.priceText}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Rounded.CloudDone,
                                            contentDescription = "Synced to cloud",
                                            tint = MaterialTheme.colorScheme.primary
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

    if (showAddCardDialog) {
        AddWalletCardDialog(
            defaultHolderName = displayName,
            onDismiss = { showAddCardDialog = false },
            onConfirm = { type, title, holder, lastFour, balanceCents, currency, makeDefault ->
                onAddCard(type, title, holder, lastFour, balanceCents, currency, makeDefault)
                showAddCardDialog = false
            }
        )
    }
}

@Composable
private fun BrandedWalletCard(
    card: WalletCard,
    onTopUpClick: () -> Unit,
    onSetDefaultClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val (gradient, badgeLabel) = when (card.resolvedType) {
        WalletCardType.GOOGLE -> Pair(
            listOf(Color(0xFF1F2937), Color(0xFF0F172A)),
            "GOOGLE PAY"
        )
        WalletCardType.APPLE -> Pair(
            listOf(Color(0xFF525866), Color(0xFF23272F)),
            "APPLE CARD"
        )
        WalletCardType.TNPAY -> Pair(
            listOf(Color(0xFF0052CC), Color(0xFF00B8D9)),
            "MY APP • TNPAY"
        )
        WalletCardType.PAYPAL -> Pair(
            listOf(Color(0xFF003087), Color(0xFF0070BA)),
            "PAYPAL"
        )
    }

    val balanceFormatted = String.format(Locale.US, "%.2f %s", card.balanceCents / 100.0, card.currency)
    val topUpLabel = if (card.currency == "TND") "+25 TND" else "+$25.00"

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("wallet_card_${card.id}"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 3.dp
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(gradient))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = badgeLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            if (card.defaultCard) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = InstallMint.copy(alpha = 0.9f)
                                ) {
                                    Text(
                                        text = "DEFAULT",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.Contactless,
                            contentDescription = "Contactless enabled",
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = card.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "${card.holderName} •••• ${card.lastFour}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "BALANCE",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                            Text(
                                text = balanceFormatted,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalButton(
                        onClick = onTopUpClick,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("topup_card_${card.id}")
                    ) {
                        Text(topUpLabel)
                    }
                    if (!card.defaultCard) {
                        OutlinedButton(
                            onClick = onSetDefaultClick,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("default_card_${card.id}")
                        ) {
                            Text("Set Default")
                        }
                    } else {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = InstallMint,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Primary",
                                style = MaterialTheme.typography.labelMedium,
                                color = InstallMint
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.testTag("delete_card_${card.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Remove ${card.title}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddWalletCardDialog(
    defaultHolderName: String,
    onDismiss: () -> Unit,
    onConfirm: (
        cardType: WalletCardType,
        title: String,
        holderName: String,
        lastFour: String,
        balanceCents: Long,
        currency: String,
        makeDefault: Boolean
    ) -> Unit
) {
    var selectedType by remember { mutableStateOf(WalletCardType.TNPAY) }
    var title by remember { mutableStateOf(WalletCardType.TNPAY.label) }
    var holderName by remember { mutableStateOf(defaultHolderName) }
    var lastFour by remember { mutableStateOf("8420") }
    var amountInput by remember { mutableStateOf("50") }
    var makeDefault by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Add Store Card",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Card Network",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WalletCardType.entries.forEach { type ->
                        val selected = selectedType == type
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedType = type
                                title = type.label
                            },
                            label = {
                                Text(
                                    text = when (type) {
                                        WalletCardType.GOOGLE -> "Google"
                                        WalletCardType.APPLE -> "Apple"
                                        WalletCardType.TNPAY -> "TNPay"
                                        WalletCardType.PAYPAL -> "PayPal"
                                    }
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(60) },
                    label = { Text("Card Label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = holderName,
                    onValueChange = { holderName = it.take(80) },
                    label = { Text("Cardholder Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = lastFour,
                        onValueChange = { lastFour = it.filter { ch -> ch.isDigit() }.take(4) },
                        label = { Text("Last 4") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { amountInput = it.filter { ch -> ch.isDigit() }.take(5) },
                        label = { Text("Balance (${selectedType.defaultCurrency})") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1.4f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Set as Default Card",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Switch(
                        checked = makeDefault,
                        onCheckedChange = { makeDefault = it }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amountMajor = amountInput.toLongOrNull() ?: 25L
                    onConfirm(
                        selectedType,
                        title,
                        holderName,
                        lastFour.padStart(4, '0'),
                        amountMajor * 100L,
                        selectedType.defaultCurrency,
                        makeDefault
                    )
                },
                modifier = Modifier.testTag("confirm_add_card_button")
            ) {
                Text("Save Card")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun IosAccountShortcutRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    badgeText: String?,
    tag: String,
    onClick: () -> Unit,
    showDivider: Boolean
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag(tag),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = iconTint.copy(alpha = 0.14f),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!badgeText.isNullOrBlank()) {
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = iconTint
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(20.dp)
            )
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 64.dp, end = 16.dp),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )
        }
    }
}

