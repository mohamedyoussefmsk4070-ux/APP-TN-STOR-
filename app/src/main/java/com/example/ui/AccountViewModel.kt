package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccountRepository
import com.example.data.AppEntity
import com.example.data.CloudPublishedApp
import com.example.data.CloudUserReview
import com.example.data.GameCenterProfile
import com.example.data.GiftCodeParser
import com.example.data.GiftCurrency
import com.example.data.NotificationCategory
import com.example.data.PurchaseItemType
import com.example.data.PurchaseRecord
import com.example.data.StoreNotification
import com.example.data.UserProfile
import com.example.data.WalletCard
import com.example.data.WalletCardType
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.random.Random

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class SystemAlertPayload(val title: String, val message: String)

class AccountViewModel(
    private val repository: AccountRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private val _systemAlerts = MutableSharedFlow<SystemAlertPayload>(extraBufferCapacity = 8)
    val systemAlerts: SharedFlow<SystemAlertPayload> = _systemAlerts.asSharedFlow()

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing profile", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val cardsState: StateFlow<UiState<List<WalletCard>>> = repository.observeCards(currentUserId)
        .map<List<WalletCard>, UiState<List<WalletCard>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing wallet cards", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load cards"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val publishedAppsState: StateFlow<UiState<List<CloudPublishedApp>>> =
        repository.observePublishedApps(currentUserId)
            .map<List<CloudPublishedApp>, UiState<List<CloudPublishedApp>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing published apps", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load published apps"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val purchasesState: StateFlow<UiState<List<PurchaseRecord>>> =
        repository.observePurchases(currentUserId)
            .map<List<PurchaseRecord>, UiState<List<PurchaseRecord>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing purchases", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load purchase history"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val notificationsState: StateFlow<UiState<List<StoreNotification>>> =
        repository.observeNotifications(currentUserId)
            .map<List<StoreNotification>, UiState<List<StoreNotification>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing notifications", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load notifications"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val userReviewsState: StateFlow<UiState<List<CloudUserReview>>> =
        repository.observeUserReviews(currentUserId)
            .map<List<CloudUserReview>, UiState<List<CloudUserReview>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing user reviews", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load reviews"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val gameCenterState: StateFlow<UiState<GameCenterProfile?>> =
        repository.observeGameCenterProfile(currentUserId)
            .map<GameCenterProfile?, UiState<GameCenterProfile?>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing Game Center profile", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load Game Center"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    fun initializeAccount(displayName: String, email: String?, providerLabel: String) {
        viewModelScope.launch {
            val result = repository.ensureProfileAndStarterCards(displayName, email, providerLabel)
            result.onFailure { error ->
                _events.tryEmit(error.localizedMessage ?: "Failed to initialize account wallet")
            }
        }
    }

    fun addCard(
        cardType: WalletCardType,
        title: String,
        holderName: String,
        lastFour: String,
        balanceCents: Long,
        currency: String,
        makeDefault: Boolean
    ) {
        viewModelScope.launch {
            val result = repository.addCard(
                cardType = cardType,
                title = title,
                holderName = holderName,
                lastFour = lastFour,
                balanceCents = balanceCents,
                currency = currency,
                makeDefault = makeDefault
            )
            result.onSuccess {
                _events.tryEmit("${cardType.label} added to Wallet")
                emitNotification(
                    category = NotificationCategory.STORE_UPDATE,
                    title = "Carte ajoutée au Wallet",
                    message = "${title.ifBlank { cardType.label }} prête pour vos achats."
                )
            }.onFailure { error ->
                _events.tryEmit(error.localizedMessage ?: "Unable to add card")
            }
        }
    }

    fun topUpCard(card: WalletCard, deltaCents: Long) {
        viewModelScope.launch {
            val result = repository.topUpCard(card.id, card.balanceCents, deltaCents)
            result.onSuccess {
                val formatted = GiftCurrency.formatCents(deltaCents, card.currency)
                _events.tryEmit("Added $formatted to ${card.title}")
            }.onFailure { error ->
                _events.tryEmit(error.localizedMessage ?: "Unable to top up card")
            }
        }
    }

    fun setDefaultCard(card: WalletCard, allCards: List<WalletCard>) {
        viewModelScope.launch {
            val result = repository.setDefaultCard(card.id, allCards)
            result.onSuccess {
                _events.tryEmit("${card.title} set as default payment card")
            }.onFailure { error ->
                _events.tryEmit(error.localizedMessage ?: "Unable to update default card")
            }
        }
    }

    fun deleteCard(card: WalletCard) {
        viewModelScope.launch {
            val result = repository.deleteCard(card.id)
            result.onSuccess {
                _events.tryEmit("Removed ${card.title}")
            }.onFailure { error ->
                _events.tryEmit(error.localizedMessage ?: "Unable to delete card")
            }
        }
    }

    fun payForAppWithCard(
        card: WalletCard,
        app: AppEntity,
        usdAmountCents: Long,
        promoCode: String? = null,
        onPaid: () -> Unit
    ) {
        viewModelScope.launch {
            val normalizedPromo = promoCode?.trim()?.uppercase(Locale.US).orEmpty()
            val hasHalfPromo = normalizedPromo.isNotEmpty() && GiftCodeParser.isAppPromoCode(normalizedPromo)
            val effectiveUsdCents = if (hasHalfPromo) {
                ((usdAmountCents + 1L) / 2L).coerceAtLeast(1L)
            } else {
                usdAmountCents
            }
            val chargeInCardCurrency = GiftCurrency.convertCents(effectiveUsdCents, "USD", card.currency)
            if (card.balanceCents < chargeInCardCurrency) {
                val needed = GiftCurrency.formatCents(chargeInCardCurrency, card.currency)
                _events.tryEmit("Insufficient balance ($needed needed) on ${card.title}.")
                return@launch
            }
            val result = repository.chargeCard(card.id, card.balanceCents, chargeInCardCurrency)
            result.onSuccess {
                val formatted = GiftCurrency.formatCents(chargeInCardCurrency, card.currency)
                val subtitle = if (hasHalfPromo) {
                    "${app.category} • Promo -50% ($normalizedPromo)"
                } else {
                    "${app.category} • ${app.developer}"
                }
                repository.recordPurchase(
                    itemType = PurchaseItemType.APP_PURCHASE,
                    title = app.name,
                    subtitle = subtitle,
                    amountCents = chargeInCardCurrency,
                    currency = card.currency,
                    paymentCardTitle = card.title,
                    giftCode = if (hasHalfPromo) normalizedPromo else null,
                    appId = app.id
                )
                emitNotification(
                    category = NotificationCategory.PURCHASE,
                    title = if (hasHalfPromo) "Achat -50% confirmé : ${app.name}" else "Achat confirmé : ${app.name}",
                    message = if (hasHalfPromo) {
                        "Payé $formatted (-50% avec $normalizedPromo) via ${card.title}."
                    } else {
                        "Payé $formatted avec ${card.title}."
                    }
                )
                repository.recordGameCenterProgress(
                    xpDelta = 60,
                    gamesPlayedDelta = if (app.isGame) 1 else 0,
                    unlockAchievementId = "pro_collector"
                )
                val promoTag = if (hasHalfPromo) " (Promo -50% $normalizedPromo)" else ""
                _events.tryEmit("Payé $formatted$promoTag pour ${app.name} via ${card.title}")
                onPaid()
            }.onFailure { error ->
                _events.tryEmit(error.localizedMessage ?: "Payment failed")
            }
        }
    }

    fun recordFreeAppAcquisition(app: AppEntity) {
        viewModelScope.launch {
            repository.recordPurchase(
                itemType = PurchaseItemType.APP_PURCHASE,
                title = app.name,
                subtitle = "${app.category} • Téléchargement gratuit",
                amountCents = 0L,
                currency = "USD",
                paymentCardTitle = "AppVault Free",
                appId = app.id
            )
            emitNotification(
                category = NotificationCategory.PURCHASE,
                title = "${app.name} installée",
                message = "Disponible dans votre Bibliothèque et Historique des achats."
            )
            if (app.isGame) {
                repository.recordGameCenterProgress(
                    xpDelta = 35,
                    gamesPlayedDelta = 1,
                    unlockAchievementId = "first_quest"
                )
            }
        }
    }

    fun buyOrSendGiftCard(
        brandLabel: String,
        denominationUnits: Int,
        currency: GiftCurrency,
        paymentCard: WalletCard,
        allCards: List<WalletCard>,
        isSendGift: Boolean,
        creditWalletDirectly: Boolean,
        recipientEmail: String,
        personalMessage: String,
        onCompleted: (giftCode: String, summary: String) -> Unit
    ) {
        viewModelScope.launch {
            val faceCents = denominationUnits * 100L
            val chargeCents = GiftCurrency.convertCents(faceCents, currency.code, paymentCard.currency)
            if (paymentCard.balanceCents < chargeCents) {
                val needed = GiftCurrency.formatCents(chargeCents, paymentCard.currency)
                _events.tryEmit("Solde insuffisant ($needed requis) sur ${paymentCard.title}.")
                return@launch
            }

            val debitResult = repository.chargeCard(paymentCard.id, paymentCard.balanceCents, chargeCents)
            if (debitResult.isFailure) {
                _events.tryEmit(debitResult.exceptionOrNull()?.localizedMessage ?: "Échec du paiement")
                return@launch
            }

            val generatedCode = generateGiftCode(brandLabel, denominationUnits, currency.code)
            val faceLabel = GiftCurrency.formatCents(faceCents, currency.code)

            if (!isSendGift && creditWalletDirectly) {
                val targetCard = allCards.firstOrNull {
                    it.resolvedType.label.contains(brandLabel, ignoreCase = true) ||
                        brandLabel.contains(it.resolvedType.name, ignoreCase = true)
                } ?: paymentCard
                val creditDelta = GiftCurrency.convertCents(faceCents, currency.code, targetCard.currency)
                val baseBalance = if (targetCard.id == paymentCard.id) {
                    (paymentCard.balanceCents - chargeCents).coerceAtLeast(0L)
                } else {
                    targetCard.balanceCents
                }
                repository.topUpCard(targetCard.id, baseBalance, creditDelta)
            }

            val itemType = if (isSendGift) PurchaseItemType.GIFT_CARD_SEND else PurchaseItemType.GIFT_CARD_BUY
            val subtitle = if (isSendGift) {
                val msgSuffix = if (personalMessage.isNotBlank()) " • \"${personalMessage.take(60)}\"" else ""
                "Envoyée à ${recipientEmail.trim()}$msgSuffix"
            } else if (creditWalletDirectly) {
                "$brandLabel • Créditée au Wallet"
            } else {
                "$brandLabel • Code cadeau prêt"
            }

            repository.recordPurchase(
                itemType = itemType,
                title = "Carte $brandLabel ($faceLabel)",
                subtitle = subtitle,
                amountCents = faceCents,
                currency = currency.code,
                paymentCardTitle = paymentCard.title,
                recipientEmail = if (isSendGift) recipientEmail else null,
                giftCode = generatedCode
            )

            val notifTitle = if (isSendGift) "Carte cadeau envoyée" else "Carte cadeau achetée"
            val notifBody = if (isSendGift) {
                "$faceLabel envoyé à $recipientEmail (Code : $generatedCode)."
            } else {
                "Carte $brandLabel de $faceLabel • Code : $generatedCode"
            }
            emitNotification(
                category = NotificationCategory.GIFT_CARD,
                title = notifTitle,
                message = notifBody
            )

            repository.recordGameCenterProgress(
                xpDelta = 50,
                unlockAchievementId = "gift_giver"
            )

            _events.tryEmit("$notifTitle • $faceLabel")
            onCompleted(generatedCode, notifBody)
        }
    }

    fun redeemGiftCode(
        rawCode: String,
        targetCard: WalletCard,
        onRedeemed: (normalizedCode: String, creditedLabel: String, summary: String) -> Unit
    ) {
        viewModelScope.launch {
            val parsed = GiftCodeParser.parse(rawCode)
            if (parsed == null) {
                _events.tryEmit("Code cadeau invalide. Exemple : AV-20US-2026 ou APPVAULT-20")
                return@launch
            }

            val localRedeemed = (purchasesState.value as? UiState.Success)?.data.orEmpty().any {
                it.resolvedType == PurchaseItemType.GIFT_CARD_REDEEM &&
                    it.giftCode.equals(parsed.normalizedCode, ignoreCase = true)
            }
            if (localRedeemed) {
                _events.tryEmit("Ce code cadeau (${parsed.normalizedCode}) a déjà été utilisé.")
                return@launch
            }

            val cloudRedeemedCheck = repository.isGiftCodeAlreadyRedeemed(parsed.normalizedCode)
            if (cloudRedeemedCheck.getOrNull() == true) {
                _events.tryEmit("Ce code cadeau (${parsed.normalizedCode}) a déjà été utilisé.")
                return@launch
            }

            val faceCents = parsed.amountUnits * 100L
            val creditCents = GiftCurrency.convertCents(faceCents, parsed.currency.code, targetCard.currency)
            val topUpResult = repository.topUpCard(targetCard.id, targetCard.balanceCents, creditCents)
            if (topUpResult.isFailure) {
                _events.tryEmit(topUpResult.exceptionOrNull()?.localizedMessage ?: "Échec lors de l'activation du code")
                return@launch
            }

            val creditLabel = GiftCurrency.formatCents(creditCents, targetCard.currency)
            val faceLabel = GiftCurrency.formatCents(faceCents, parsed.currency.code)

            repository.recordPurchase(
                itemType = PurchaseItemType.GIFT_CARD_REDEEM,
                title = "Code Utilisé (${parsed.brandHint} • $faceLabel)",
                subtitle = "Crédité sur ${targetCard.title} (+$creditLabel)",
                amountCents = faceCents,
                currency = parsed.currency.code,
                paymentCardTitle = targetCard.title,
                giftCode = parsed.normalizedCode
            )

            val summary = "$creditLabel ajoutés sur ${targetCard.title} (Code ${parsed.normalizedCode})."
            emitNotification(
                category = NotificationCategory.GIFT_CARD,
                title = "Code cadeau activé : $faceLabel",
                message = summary
            )

            repository.recordGameCenterProgress(
                xpDelta = 45,
                unlockAchievementId = "gift_giver"
            )

            _events.tryEmit("+$creditLabel crédités sur ${targetCard.title} !")
            onRedeemed(parsed.normalizedCode, creditLabel, summary)
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(notificationId)
        }
    }

    fun markAllNotificationsRead(notifications: List<StoreNotification>) {
        viewModelScope.launch {
            repository.markAllNotificationsRead(notifications)
                .onSuccess { _events.tryEmit("Toutes les notifications marquées comme lues") }
        }
    }

    fun syncUserReview(app: AppEntity, authorName: String, rating: Int, title: String, body: String) {
        viewModelScope.launch {
            repository.syncUserReview(
                appId = app.id,
                appName = app.name,
                authorName = authorName,
                rating = rating,
                title = title,
                body = body
            )
            emitNotification(
                category = NotificationCategory.REVIEW,
                title = "Avis publié ($rating★) • ${app.name}",
                message = title.ifBlank { body.take(80) }
            )
            repository.recordGameCenterProgress(
                xpDelta = 40,
                unlockAchievementId = "top_critic"
            )
        }
    }

    fun recordGameLaunchOrChallenge(appName: String, earnedScore: Int) {
        viewModelScope.launch {
            val gamesCount = ((gameCenterState.value as? UiState.Success)?.data?.gamesPlayed ?: 0) + 1
            val unlock = if (gamesCount >= 3) "arcade_explorer" else "first_quest"
            val result = repository.recordGameCenterProgress(
                xpDelta = 45,
                gamesPlayedDelta = 1,
                candidateScore = earnedScore,
                unlockAchievementId = unlock
            )
            result.onSuccess { unlockedNew ->
                val bonusMsg = if (unlockedNew) " • Nouveau trophée débloqué !" else ""
                _events.tryEmit("Game Center: +45 XP ($appName)$bonusMsg")
                if (unlockedNew) {
                    emitNotification(
                        category = NotificationCategory.GAME_CENTER,
                        title = "Trophée Game Center débloqué",
                        message = "Session $appName enregistrée • Score $earnedScore pts."
                    )
                }
            }
        }
    }

    fun updateGamertag(gamertag: String) {
        viewModelScope.launch {
            repository.updateGamertag(gamertag).onSuccess {
                _events.tryEmit("Pseudo Game Center mis à jour")
            }
        }
    }

    fun activateDeveloperAccount(studioName: String) {
        viewModelScope.launch {
            val result = repository.activateDeveloperAccount(studioName)
            result.onSuccess {
                repository.recordGameCenterProgress(
                    xpDelta = 50,
                    unlockAchievementId = "creator_legend"
                )
                emitNotification(
                    category = NotificationCategory.STORE_UPDATE,
                    title = "Compte Développeur activé",
                    message = "Studio ${studioName.ifBlank { "Indie" }} prêt à publier sur AppVault."
                )
                _events.tryEmit("Developer Account activated for ${studioName.ifBlank { "your studio" }}")
            }.onFailure { error ->
                _events.tryEmit(error.localizedMessage ?: "Unable to activate Developer Account")
            }
        }
    }

    fun syncPublishedApp(app: AppEntity) {
        viewModelScope.launch {
            val result = repository.syncPublishedApp(app)
            result.onSuccess {
                repository.recordGameCenterProgress(
                    xpDelta = 75,
                    unlockAchievementId = "creator_legend"
                )
                emitNotification(
                    category = NotificationCategory.STORE_UPDATE,
                    title = "App publiée : ${app.name}",
                    message = "${app.name} (${app.priceText}) est maintenant en ligne sur AppVault."
                )
            }.onFailure { error ->
                Log.w(TAG, "Cloud sync for published app failed: ${error.message}")
            }
        }
    }

    private suspend fun emitNotification(
        category: NotificationCategory,
        title: String,
        message: String
    ) {
        repository.addNotification(category, title, message)
        _systemAlerts.tryEmit(SystemAlertPayload(title, message))
    }

    private fun generateGiftCode(brand: String, amount: Int, currencyCode: String): String {
        val prefix = brand.filter { it.isLetter() }.take(2).uppercase(Locale.US).ifEmpty { "AV" }
        val suffix = (1000..9999).random(Random(System.nanoTime()))
        return "$prefix-$amount${currencyCode.take(2)}-$suffix"
    }

    private companion object {
        const val TAG = "AccountVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
