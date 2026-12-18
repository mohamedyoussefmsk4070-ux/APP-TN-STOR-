package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Redeem
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.GiftCodeParser
import com.example.data.GiftCurrency
import com.example.data.PurchaseItemType
import com.example.data.PurchaseRecord
import com.example.data.WalletCard
import com.example.ui.UiState
import com.example.ui.components.LiquidGlassContainer
import com.example.ui.theme.InstallMint

enum class GiftCardTab(val label: String) {
    BUY("Acheter"),
    SEND("Envoyer"),
    REDEEM("Code")
}

private enum class GiftShopBrand(val label: String, val colors: List<Color>) {
    APPVAULT("AppVault", listOf(Color(0xFF007AFF), Color(0xFF5AC8FA))),
    GOOGLE("Google", listOf(Color(0xFF1F2937), Color(0xFF0EA5E9))),
    APPLE("Apple", listOf(Color(0xFF3A3A3C), Color(0xFF8E8E93))),
    TNPAY("TNPay", listOf(Color(0xFF0052CC), Color(0xFF00B8D9))),
    PAYPAL("PayPal", listOf(Color(0xFF003087), Color(0xFF0070BA)))
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GiftCardsScreen(
    cardsState: UiState<List<WalletCard>>,
    purchasesState: UiState<List<PurchaseRecord>>,
    initialTab: GiftCardTab = GiftCardTab.BUY,
    initialRedeemCode: String = "",
    onBackClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onProcessGiftCard: (
        brandLabel: String,
        denomination: Int,
        currency: GiftCurrency,
        paymentCard: WalletCard,
        allCards: List<WalletCard>,
        isSendGift: Boolean,
        creditWalletDirectly: Boolean,
        recipientEmail: String,
        personalMessage: String,
        onCompleted: (giftCode: String, summary: String) -> Unit
    ) -> Unit,
    onRedeemGiftCode: (
        rawCode: String,
        targetCard: WalletCard,
        onRedeemed: (normalizedCode: String, creditedLabel: String, summary: String) -> Unit
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current
    val cards = (cardsState as? UiState.Success)?.data.orEmpty()
    val purchases = (purchasesState as? UiState.Success)?.data.orEmpty()

    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }
    var selectedBrand by remember { mutableStateOf(GiftShopBrand.APPVAULT) }
    var selectedCurrency by remember { mutableStateOf(GiftCurrency.USD) }
    var selectedAmount by remember { mutableIntStateOf(20) }
    var creditWalletDirectly by remember { mutableStateOf(true) }
    var recipientEmail by remember { mutableStateOf("") }
    var personalMessage by remember { mutableStateOf("Joyeux cadeau AppVault !") }
    var redeemCodeInput by remember(initialRedeemCode) { mutableStateOf(initialRedeemCode) }
    var selectedCardId by remember(cards) {
        mutableStateOf(cards.firstOrNull { it.defaultCard }?.id ?: cards.firstOrNull()?.id.orEmpty())
    }
    var receiptResult by remember { mutableStateOf<Pair<String, String>?>(null) }
    var redeemReceipt by remember { mutableStateOf<Triple<String, String, String>?>(null) }

    val selectedCard = cards.firstOrNull { it.id == selectedCardId } ?: cards.firstOrNull()
    val isSendMode = activeTab == GiftCardTab.SEND
    val denominations = remember { listOf(10, 20, 30, 50) }
    val redeemedCodesSet = remember(purchases) {
        purchases.filter { it.resolvedType == PurchaseItemType.GIFT_CARD_REDEEM }
            .map { it.giftCode.uppercase() }
            .toSet()
    }
    val quickRedeemCandidates = remember(purchases, redeemedCodesSet) {
        val boughtCodes = purchases
            .filter {
                (it.resolvedType == PurchaseItemType.GIFT_CARD_BUY ||
                    it.resolvedType == PurchaseItemType.GIFT_CARD_SEND) &&
                    it.giftCode.isNotBlank()
            }
            .map { it.giftCode.uppercase() }
        val samples = listOf("MSK407028", "AV-20US-2026", "EU-30EU-2026", "TN-50TN-2026", "APPVAULT-10")
        (boughtCodes + samples).distinct().filter { it !in redeemedCodesSet }.take(6)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = {
                Text(
                    text = "Cartes Cadeaux",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            navigationIcon = {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("gift_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            },
            actions = {
                IconButton(
                    onClick = onHistoryClick,
                    modifier = Modifier.testTag("gift_history_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = "Historique des achats"
                    )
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
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // iOS Segmented Mode Switcher: Buy Card vs Send Gift Card vs Redeem Code
                item {
                    LiquidGlassContainer(
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            GiftCardTab.entries.forEach { tab ->
                                val active = activeTab == tab
                                val tabIcon = when (tab) {
                                    GiftCardTab.BUY -> Icons.Rounded.ShoppingBag
                                    GiftCardTab.SEND -> Icons.Rounded.Send
                                    GiftCardTab.REDEEM -> Icons.Rounded.Redeem
                                }
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { activeTab = tab }
                                        .testTag("tab_gift_${tab.name.lowercase()}"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) MaterialTheme.colorScheme.primary else Color.Transparent
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = tabIcon,
                                            contentDescription = null,
                                            tint = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (activeTab == GiftCardTab.REDEEM) {
                    val parsed = GiftCodeParser.parse(redeemCodeInput)
                    val normalizedUpper = redeemCodeInput.trim().uppercase().replace(Regex("\\s+"), "-")
                    val alreadyUsed = normalizedUpper.isNotBlank() && normalizedUpper in redeemedCodesSet

                    item {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            shadowElevation = 6.dp
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFFFF2D55), Color(0xFF5856D6), Color(0xFF007AFF))
                                        )
                                    )
                                    .padding(20.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Redeem,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(26.dp)
                                            )
                                            Text(
                                                text = "Utiliser un Code Cadeau",
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = Color.White
                                            )
                                        }
                                        if (parsed != null) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = if (alreadyUsed) Color(0xFFFF9500) else InstallMint
                                            ) {
                                                Text(
                                                    text = if (alreadyUsed) "Déjà utilisé" else "Code valide",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = if (parsed != null) {
                                            "${parsed.brandHint} • ${GiftCurrency.formatCents(parsed.amountUnits * 100L, parsed.currency.code)}"
                                        } else {
                                            "Saisissez un code (ex: AV-20US-2026 ou APPVAULT-20) pour créditer votre Wallet."
                                        },
                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "1. Entrer le code cadeau",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                OutlinedTextField(
                                    value = redeemCodeInput,
                                    onValueChange = { redeemCodeInput = it.take(36) },
                                    label = { Text("Code cadeau") },
                                    placeholder = { Text("AV-20US-2026") },
                                    singleLine = true,
                                    trailingIcon = {
                                        Row {
                                            if (redeemCodeInput.isNotEmpty()) {
                                                IconButton(onClick = { redeemCodeInput = "" }) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Clear,
                                                        contentDescription = "Effacer"
                                                    )
                                                }
                                            } else {
                                                IconButton(
                                                    onClick = {
                                                        val pasted = clipboardManager.getText()?.text.orEmpty()
                                                        if (pasted.isNotBlank()) {
                                                            redeemCodeInput = pasted.trim().take(36)
                                                        }
                                                    }
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.ContentPaste,
                                                        contentDescription = "Coller"
                                                    )
                                                }
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("redeem_code_input")
                                )

                                if (quickRedeemCandidates.isNotEmpty()) {
                                    Text(
                                        text = "Codes disponibles en 1 clic :",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        quickRedeemCandidates.forEach { sampleCode ->
                                            FilterChip(
                                                selected = normalizedUpper == sampleCode,
                                                onClick = { redeemCodeInput = sampleCode },
                                                label = { Text(sampleCode) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                    selectedLabelColor = Color.White
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "2. Carte Wallet à créditer",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                if (cards.isEmpty()) {
                                    Text(
                                        text = "Chargement des cartes Wallet...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    cards.forEach { card ->
                                        val isSelected = card.id == selectedCard?.id
                                        val previewCredit = if (parsed != null) {
                                            GiftCurrency.convertCents(
                                                parsed.amountUnits * 100L,
                                                parsed.currency.code,
                                                card.currency
                                            )
                                        } else {
                                            0L
                                        }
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
                                                        style = MaterialTheme.typography.titleSmall
                                                    )
                                                    Text(
                                                        text = "Solde : ${GiftCurrency.formatCents(card.balanceCents, card.currency)}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                if (parsed != null) {
                                                    Text(
                                                        text = "+${GiftCurrency.formatCents(previewCredit, card.currency)}",
                                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                        color = InstallMint
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Button(
                                    onClick = {
                                        val targetCard = selectedCard ?: return@Button
                                        onRedeemGiftCode(redeemCodeInput, targetCard) { code, creditLabel, summary ->
                                            redeemCodeInput = ""
                                            redeemReceipt = Triple(code, creditLabel, summary)
                                        }
                                    },
                                    enabled = selectedCard != null && redeemCodeInput.isNotBlank() && !alreadyUsed,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("confirm_redeem_code_button"),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Redeem,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (alreadyUsed) {
                                            "Code déjà utilisé"
                                        } else {
                                            "Activer le code cadeau"
                                        },
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }
                } else {

                // Live Visual Gift Card Preview
                item {
                    val formattedFace = GiftCurrency.formatCents(selectedAmount * 100L, selectedCurrency.code)
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        shadowElevation = 6.dp
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.linearGradient(selectedBrand.colors))
                                .padding(20.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(22.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CardGiftcard,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Text(
                                            text = "${selectedBrand.label} Gift Card",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color.White.copy(alpha = 0.22f)
                                    ) {
                                        Text(
                                            text = selectedCurrency.symbol,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Column {
                                        Text(
                                            text = if (isSendMode) "CADEAU À ENVOYER" else "CARTE DIGITALE",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.78f)
                                        )
                                        Text(
                                            text = formattedFace,
                                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = Color.White
                                        )
                                    }
                                    if (isSendMode && recipientEmail.isNotBlank()) {
                                        Text(
                                            text = "Pour: ${recipientEmail.take(22)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White.copy(alpha = 0.9f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Brand, Currency ($ / € / DNR) & Denomination (10 / 20 / 30 / 50)
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "1. Choisir la marque",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                GiftShopBrand.entries.forEach { brand ->
                                    FilterChip(
                                        selected = selectedBrand == brand,
                                        onClick = { selectedBrand = brand },
                                        label = { Text(brand.label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                            }

                            Text(
                                text = "2. Devise : Dollar ($), Euro (€) ou Dinar (DNR)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                GiftCurrency.entries.forEach { cur ->
                                    val selected = selectedCurrency == cur
                                    FilterChip(
                                        selected = selected,
                                        onClick = { selectedCurrency = cur },
                                        label = { Text(cur.displayName) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("currency_chip_${cur.code}"),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                            }

                            Text(
                                text = "3. Montant : 10, 20, 30 ou 50 ${selectedCurrency.symbol}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                denominations.forEach { amount ->
                                    val selected = selectedAmount == amount
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable { selectedAmount = amount }
                                            .testTag("denomination_${amount}"),
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                        }
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 14.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = "$amount",
                                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = selectedCurrency.symbol,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (selected) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Recipient Details (Send Mode) or Wallet Credit Option (Buy Mode)
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (isSendMode) {
                                Text(
                                    text = "4. Destinataire du cadeau",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                OutlinedTextField(
                                    value = recipientEmail,
                                    onValueChange = { recipientEmail = it.take(160) },
                                    label = { Text("Email ou nom du destinataire") },
                                    placeholder = { Text("ami@exemple.com") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("gift_recipient_input")
                                )
                                OutlinedTextField(
                                    value = personalMessage,
                                    onValueChange = { personalMessage = it.take(120) },
                                    label = { Text("Message personnel (optionnel)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Créditer directement mon Wallet",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                        )
                                        Text(
                                            text = if (creditWalletDirectly) {
                                                "Ajoute le montant à votre carte Wallet et génère un reçu"
                                            } else {
                                                "Génère uniquement un code cadeau imprimable"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = creditWalletDirectly,
                                        onCheckedChange = { creditWalletDirectly = it }
                                    )
                                }
                            }
                        }
                    }
                }

                // Payment Wallet Card Selector
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Moyen de paiement",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            if (cards.isEmpty()) {
                                Text(
                                    text = "Chargement des cartes Wallet...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                cards.forEach { card ->
                                    val isSelected = card.id == selectedCard?.id
                                    val convertedCharge = GiftCurrency.convertCents(
                                        selectedAmount * 100L,
                                        selectedCurrency.code,
                                        card.currency
                                    )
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
                                                    style = MaterialTheme.typography.titleSmall
                                                )
                                                Text(
                                                    text = "Solde : ${GiftCurrency.formatCents(card.balanceCents, card.currency)}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Text(
                                                text = "-${GiftCurrency.formatCents(convertedCharge, card.currency)}",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            val canSubmit = selectedCard != null && (!isSendMode || recipientEmail.isNotBlank())
                            Button(
                                onClick = {
                                    val payCard = selectedCard ?: return@Button
                                    onProcessGiftCard(
                                        selectedBrand.label,
                                        selectedAmount,
                                        selectedCurrency,
                                        payCard,
                                        cards,
                                        isSendMode,
                                        creditWalletDirectly,
                                        recipientEmail.ifBlank { "ami@appvault.app" },
                                        personalMessage
                                    ) { code, summary ->
                                        receiptResult = code to summary
                                    }
                                },
                                enabled = canSubmit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("confirm_gift_card_button"),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(
                                    imageVector = if (isSendMode) Icons.Rounded.Send else Icons.Rounded.CardGiftcard,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isSendMode) {
                                        "Envoyer ${selectedAmount} ${selectedCurrency.symbol}"
                                    } else {
                                        "Acheter Carte ${selectedAmount} ${selectedCurrency.symbol}"
                                    },
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
                }
            }
        }
    }

    val confirmed = receiptResult
    if (confirmed != null) {
        val (code, summary) = confirmed
        AlertDialog(
            onDismissRequest = { receiptResult = null },
            title = {
                Text(
                    text = if (isSendMode) "Carte Cadeau Envoyée !" else "Carte Cadeau Prête !",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = summary, style = MaterialTheme.typography.bodyMedium)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "CODE CADEAU",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = code,
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "Voici ta carte cadeau AppVault (${selectedBrand.label} • $selectedAmount ${selectedCurrency.symbol}) ! Code : $code"
                            )
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Partager la carte cadeau"))
                    }
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Partager")
                }
            },
            dismissButton = {
                TextButton(onClick = { receiptResult = null }) {
                    Text("Fermer")
                }
            }
        )
    }

    val redeemed = redeemReceipt
    if (redeemed != null) {
        val (code, creditLabel, summary) = redeemed
        AlertDialog(
            onDismissRequest = { redeemReceipt = null },
            title = {
                Text(
                    text = "Code Cadeau Activé !",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = summary, style = MaterialTheme.typography.bodyMedium)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = InstallMint.copy(alpha = 0.14f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "CRÉDIT AJOUTÉ",
                                style = MaterialTheme.typography.labelSmall,
                                color = InstallMint
                            )
                            Text(
                                text = "+$creditLabel",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = InstallMint
                            )
                            Text(
                                text = "Code : $code",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { redeemReceipt = null }) {
                    Text("Parfait")
                }
            }
        )
    }
}
