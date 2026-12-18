package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AccountRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun logFlowErrorIfSignedIn(
        error: Throwable,
        userId: String,
        operationType: OperationType,
        path: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }

    fun observeProfile(userId: String): Flow<UserProfile?> {
        if (userId.isBlank()) return flowOf(null)
        val path = "users/$userId"
        return db.collection("users").document(userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                logFlowErrorIfSignedIn(error, userId, OperationType.GET, path)
                throw error
            }
    }

    fun observeCards(userId: String): Flow<List<WalletCard>> {
        if (userId.isBlank()) return flowOf(emptyList())
        val path = "users/$userId/cards"
        return db.collection("users").document(userId).collection("cards")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(WalletCard::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.defaultCard }
            }
            .catch { error ->
                logFlowErrorIfSignedIn(error, userId, OperationType.LIST, path)
                throw error
            }
    }

    fun observePublishedApps(userId: String): Flow<List<CloudPublishedApp>> {
        if (userId.isBlank()) return flowOf(emptyList())
        val path = "users/$userId/published_apps"
        return db.collection("users").document(userId).collection("published_apps")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(CloudPublishedApp::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                logFlowErrorIfSignedIn(error, userId, OperationType.LIST, path)
                throw error
            }
    }

    fun observePurchases(userId: String): Flow<List<PurchaseRecord>> {
        if (userId.isBlank()) return flowOf(emptyList())
        val path = "users/$userId/purchases"
        return db.collection("users").document(userId).collection("purchases")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(PurchaseRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                logFlowErrorIfSignedIn(error, userId, OperationType.LIST, path)
                throw error
            }
    }

    fun observeNotifications(userId: String): Flow<List<StoreNotification>> {
        if (userId.isBlank()) return flowOf(emptyList())
        val path = "users/$userId/notifications"
        return db.collection("users").document(userId).collection("notifications")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(StoreNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                logFlowErrorIfSignedIn(error, userId, OperationType.LIST, path)
                throw error
            }
    }

    fun observeUserReviews(userId: String): Flow<List<CloudUserReview>> {
        if (userId.isBlank()) return flowOf(emptyList())
        val path = "users/$userId/reviews"
        return db.collection("users").document(userId).collection("reviews")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(CloudUserReview::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                logFlowErrorIfSignedIn(error, userId, OperationType.LIST, path)
                throw error
            }
    }

    fun observeGameCenterProfile(userId: String): Flow<GameCenterProfile?> {
        if (userId.isBlank()) return flowOf(null)
        val path = "users/$userId/game_center/profile"
        return db.collection("users").document(userId).collection("game_center").document("profile")
            .snapshots()
            .map { snapshot ->
                snapshot.toObject(GameCenterProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                logFlowErrorIfSignedIn(error, userId, OperationType.GET, path)
                throw error
            }
    }

    suspend fun ensureProfileAndStarterCards(
        displayName: String,
        email: String?,
        providerLabel: String
    ): Result<Unit> {
        var currentPath = "users"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            currentPath = userRef.path
            val userSnap = userRef.get().await()
            val safeName = displayName.trim().ifBlank { "AppVault Member" }.take(80)
            val safeEmail = email?.trim().orEmpty().take(160)

            if (!userSnap.exists()) {
                val profilePayload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "providerLabel" to providerLabel.take(40),
                    "developerAccount" to false,
                    "developerStudio" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                userRef.set(profilePayload).await()
            }

            // Seed Google, Apple, My App TNPay, and PayPal cards if user has no cards yet
            val cardsCol = userRef.collection("cards")
            currentPath = cardsCol.path
            val existingCards = cardsCol.get().await()
            if (existingCards.isEmpty) {
                val starterCards = listOf(
                    "card_google" to mapOf(
                        "userId" to uid,
                        "cardType" to WalletCardType.GOOGLE.name,
                        "title" to "Google Card",
                        "holderName" to safeName,
                        "lastFour" to "4821",
                        "balanceCents" to 5000L,
                        "currency" to "USD",
                        "defaultCard" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    "card_apple" to mapOf(
                        "userId" to uid,
                        "cardType" to WalletCardType.APPLE.name,
                        "title" to "Apple Card",
                        "holderName" to safeName,
                        "lastFour" to "1188",
                        "balanceCents" to 5000L,
                        "currency" to "USD",
                        "defaultCard" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    "card_tnpay" to mapOf(
                        "userId" to uid,
                        "cardType" to WalletCardType.TNPAY.name,
                        "title" to "My App • TNPay",
                        "holderName" to safeName,
                        "lastFour" to "9042",
                        "balanceCents" to 15000L,
                        "currency" to "TND",
                        "defaultCard" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    "card_paypal" to mapOf(
                        "userId" to uid,
                        "cardType" to WalletCardType.PAYPAL.name,
                        "title" to "PayPal Wallet",
                        "holderName" to safeName,
                        "lastFour" to "7731",
                        "balanceCents" to 10000L,
                        "currency" to "USD",
                        "defaultCard" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                starterCards.forEach { (docId, payload) ->
                    cardsCol.document(docId).set(payload).await()
                }
            } else {
                val hasPaypal = existingCards.documents.any {
                    it.getString("cardType") == WalletCardType.PAYPAL.name
                }
                if (!hasPaypal) {
                    cardsCol.document("card_paypal").set(
                        mapOf(
                            "userId" to uid,
                            "cardType" to WalletCardType.PAYPAL.name,
                            "title" to "PayPal Wallet",
                            "holderName" to safeName,
                            "lastFour" to "7731",
                            "balanceCents" to 10000L,
                            "currency" to "USD",
                            "defaultCard" to false,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            // Seed Game Center profile if absent
            val gcRef = userRef.collection("game_center").document("profile")
            currentPath = gcRef.path
            val gcSnap = gcRef.get().await()
            if (!gcSnap.exists()) {
                gcRef.set(
                    mapOf(
                        "userId" to uid,
                        "gamertag" to safeName.take(60),
                        "xp" to 120,
                        "gamesPlayed" to 2,
                        "highScore" to 1450,
                        "achievementsUnlocked" to listOf("first_quest"),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            // Seed welcome notification if user has none yet
            val notifCol = userRef.collection("notifications")
            currentPath = notifCol.path
            if (notifCol.limit(1).get().await().isEmpty) {
                notifCol.document("welcome_notif").set(
                    mapOf(
                        "userId" to uid,
                        "category" to NotificationCategory.STORE_UPDATE.name,
                        "title" to "Bienvenue sur AppVault iOS",
                        "message" to "Cartes cadeaux 10/20/30/50 ($ • € • DNR), Game Center et Liquid Glass prêts.",
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, currentPath)
            Result.failure(e)
        }
    }

    suspend fun addCard(
        cardType: WalletCardType,
        title: String,
        holderName: String,
        lastFour: String,
        balanceCents: Long,
        currency: String,
        makeDefault: Boolean
    ): Result<Unit> {
        var path = "users/unauthenticated/cards"
        return try {
            val uid = requireUserId()
            val cardsCol = db.collection("users").document(uid).collection("cards")
            val docRef = cardsCol.document()
            path = docRef.path

            val safeLastFour = lastFour.filter { it.isDigit() }.takeLast(4).padStart(4, '0')
            val payload = mapOf(
                "userId" to uid,
                "cardType" to cardType.name,
                "title" to title.trim().ifBlank { cardType.label }.take(60),
                "holderName" to holderName.trim().ifBlank { "AppVault Member" }.take(80),
                "lastFour" to safeLastFour,
                "balanceCents" to balanceCents.coerceIn(0L, 100_000_000L),
                "currency" to if (currency in listOf("USD", "TND", "EUR")) currency else cardType.defaultCurrency,
                "defaultCard" to makeDefault,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun topUpCard(cardId: String, currentBalanceCents: Long, deltaCents: Long): Result<Unit> {
        var path = "users/unauthenticated/cards/$cardId"
        return try {
            val uid = requireUserId()
            require(cardId.isNotBlank()) { "Card ID cannot be blank" }
            val docRef = db.collection("users").document(uid).collection("cards").document(cardId)
            path = docRef.path
            val updatedBalance = (currentBalanceCents + deltaCents).coerceIn(0L, 100_000_000L)
            docRef.update(
                mapOf(
                    "balanceCents" to updatedBalance,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun chargeCard(cardId: String, currentBalanceCents: Long, amountCents: Long): Result<Unit> {
        var path = "users/unauthenticated/cards/$cardId"
        return try {
            val uid = requireUserId()
            require(cardId.isNotBlank()) { "Card ID cannot be blank" }
            require(amountCents >= 0L) { "Charge amount cannot be negative" }
            require(currentBalanceCents >= amountCents) { "Insufficient card balance" }
            val docRef = db.collection("users").document(uid).collection("cards").document(cardId)
            path = docRef.path
            val updatedBalance = (currentBalanceCents - amountCents).coerceIn(0L, 100_000_000L)
            docRef.update(
                mapOf(
                    "balanceCents" to updatedBalance,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setDefaultCard(targetCardId: String, allCards: List<WalletCard>): Result<Unit> {
        var path = "users/unauthenticated/cards/$targetCardId"
        return try {
            val uid = requireUserId()
            val cardsCol = db.collection("users").document(uid).collection("cards")
            allCards.forEach { card ->
                val ref = cardsCol.document(card.id)
                path = ref.path
                val shouldBeDefault = card.id == targetCardId
                if (card.defaultCard != shouldBeDefault) {
                    ref.update(
                        mapOf(
                            "defaultCard" to shouldBeDefault,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCard(cardId: String): Result<Unit> {
        var path = "users/unauthenticated/cards/$cardId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("cards").document(cardId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun activateDeveloperAccount(studioName: String): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            val safeStudio = studioName.trim().ifBlank { "AppVault Studio" }.take(80)
            userRef.update(
                mapOf(
                    "developerAccount" to true,
                    "developerStudio" to safeStudio,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun syncPublishedApp(app: AppEntity): Result<Unit> {
        var path = "users/unauthenticated/published_apps/${app.id}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("published_apps").document(app.id)
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "localAppId" to app.id,
                "name" to app.name.take(60),
                "subtitle" to app.subtitle.take(160),
                "developer" to app.developer.take(80),
                "category" to app.category.take(60),
                "gameApp" to app.isGame,
                "priceText" to app.priceText.take(20),
                "iconKey" to app.iconKey.take(40),
                "accentColorHex" to app.accentColorHex,
                "secondaryColorHex" to app.secondaryColorHex,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordPurchase(
        itemType: PurchaseItemType,
        title: String,
        subtitle: String,
        amountCents: Long,
        currency: String,
        paymentCardTitle: String,
        recipientEmail: String? = null,
        giftCode: String? = null,
        appId: String? = null
    ): Result<String> {
        var path = "users/unauthenticated/purchases"
        return try {
            val uid = requireUserId()
            val col = db.collection("users").document(uid).collection("purchases")
            val docRef = col.document()
            path = docRef.path
            val safeCurrency = if (currency in listOf("USD", "EUR", "TND")) currency else "USD"
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "itemType" to itemType.name,
                "title" to title.trim().ifBlank { "AppVault Order" }.take(100),
                "subtitle" to subtitle.trim().take(180),
                "amountCents" to amountCents.coerceIn(0L, 100_000_000L),
                "currency" to safeCurrency,
                "paymentCardTitle" to paymentCardTitle.trim().ifBlank { "Wallet Card" }.take(80),
                "status" to "COMPLETED",
                "createdAt" to FieldValue.serverTimestamp()
            )
            if (!recipientEmail.isNullOrBlank()) {
                payload["recipientEmail"] = recipientEmail.trim().take(160)
            }
            if (!giftCode.isNullOrBlank()) {
                payload["giftCode"] = giftCode.trim().take(60)
            }
            if (!appId.isNullOrBlank()) {
                payload["appId"] = appId.trim().take(128)
            }
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun isGiftCodeAlreadyRedeemed(normalizedCode: String): Result<Boolean> {
        var path = "users/unauthenticated/purchases"
        return try {
            val uid = requireUserId()
            val col = db.collection("users").document(uid).collection("purchases")
            path = col.path
            val snap = col.whereEqualTo("itemType", PurchaseItemType.GIFT_CARD_REDEEM.name)
                .whereEqualTo("giftCode", normalizedCode)
                .limit(1)
                .get()
                .await()
            Result.success(!snap.isEmpty)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun addNotification(
        category: NotificationCategory,
        title: String,
        message: String
    ): Result<Unit> {
        var path = "users/unauthenticated/notifications"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("notifications").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "category" to category.name,
                "title" to title.trim().ifBlank { "AppVault" }.take(100),
                "message" to message.trim().ifBlank { "Store update" }.take(300),
                "read" to false,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        var path = "users/unauthenticated/notifications/$notificationId"
        return try {
            val uid = requireUserId()
            if (notificationId.isBlank()) return Result.success(Unit)
            val docRef = db.collection("users").document(uid).collection("notifications").document(notificationId)
            path = docRef.path
            docRef.update(mapOf("read" to true)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun markAllNotificationsRead(notifications: List<StoreNotification>): Result<Unit> {
        var path = "users/unauthenticated/notifications"
        return try {
            val uid = requireUserId()
            val col = db.collection("users").document(uid).collection("notifications")
            notifications.filter { !it.read && it.id.isNotBlank() }.forEach { notif ->
                val ref = col.document(notif.id)
                path = ref.path
                ref.update(mapOf("read" to true)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun syncUserReview(
        appId: String,
        appName: String,
        authorName: String,
        rating: Int,
        title: String,
        body: String
    ): Result<Unit> {
        var path = "users/unauthenticated/reviews"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("reviews").document()
            path = docRef.path
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "appId" to appId.trim().take(128),
                "appName" to appName.trim().ifBlank { "AppVault App" }.take(80),
                "authorName" to authorName.trim().ifBlank { "AppVault Member" }.take(80),
                "rating" to rating.coerceIn(1, 5),
                "body" to body.trim().ifBlank { "Great experience" }.take(600),
                "createdAt" to FieldValue.serverTimestamp()
            )
            if (title.isNotBlank()) {
                payload["title"] = title.trim().take(120)
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordGameCenterProgress(
        xpDelta: Int,
        gamesPlayedDelta: Int = 0,
        candidateScore: Int = 0,
        unlockAchievementId: String? = null
    ): Result<Boolean> {
        var path = "users/unauthenticated/game_center/profile"
        return try {
            val uid = requireUserId()
            val gcRef = db.collection("users").document(uid).collection("game_center").document("profile")
            path = gcRef.path
            val snap = gcRef.get().await()
            val existing = snap.toObject(GameCenterProfile::class.java)
            val currentUnlocked = existing?.achievementsUnlocked.orEmpty().toMutableList()
            var unlockedNew = false
            var bonusXp = 0
            if (!unlockAchievementId.isNullOrBlank() && unlockAchievementId !in currentUnlocked) {
                currentUnlocked.add(unlockAchievementId)
                unlockedNew = true
                bonusXp = GameCenterCatalog.achievements.firstOrNull { it.id == unlockAchievementId }?.xpReward ?: 0
            }
            val nextXp = ((existing?.xp ?: 120) + xpDelta + bonusXp).coerceIn(0, 10_000_000)
            val nextGamesPlayed = ((existing?.gamesPlayed ?: 0) + gamesPlayedDelta).coerceIn(0, 1_000_000)
            val nextHighScore = maxOf(existing?.highScore ?: 0, candidateScore).coerceIn(0, 100_000_000)
            val safeTag = (existing?.gamertag?.ifBlank { "Player" } ?: "Player").take(60)

            if (!snap.exists()) {
                gcRef.set(
                    mapOf(
                        "userId" to uid,
                        "gamertag" to safeTag,
                        "xp" to nextXp,
                        "gamesPlayed" to nextGamesPlayed,
                        "highScore" to nextHighScore,
                        "achievementsUnlocked" to currentUnlocked.take(50),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                gcRef.update(
                    mapOf(
                        "gamertag" to safeTag,
                        "xp" to nextXp,
                        "gamesPlayed" to nextGamesPlayed,
                        "highScore" to nextHighScore,
                        "achievementsUnlocked" to currentUnlocked.take(50),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(unlockedNew)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateGamertag(newTag: String): Result<Unit> {
        var path = "users/unauthenticated/game_center/profile"
        return try {
            val uid = requireUserId()
            val gcRef = db.collection("users").document(uid).collection("game_center").document("profile")
            path = gcRef.path
            val safeTag = newTag.trim().ifBlank { "Player" }.take(60)
            val snap = gcRef.get().await()
            if (snap.exists()) {
                gcRef.update(
                    mapOf(
                        "gamertag" to safeTag,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                gcRef.set(
                    mapOf(
                        "userId" to uid,
                        "gamertag" to safeTag,
                        "xp" to 120,
                        "gamesPlayed" to 2,
                        "highScore" to 1450,
                        "achievementsUnlocked" to listOf("first_quest"),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
