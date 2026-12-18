package com.example.data

import android.util.Log
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import org.json.JSONObject

enum class WalletCardType(val label: String, val defaultCurrency: String) {
    GOOGLE("Google Card", "USD"),
    APPLE("Apple Card", "USD"),
    TNPAY("My App • TNPay", "TND"),
    PAYPAL("PayPal", "USD");

    companion object {
        fun fromRaw(raw: String): WalletCardType =
            entries.firstOrNull { it.name == raw } ?: GOOGLE
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val providerLabel: String = "Google",
    val developerAccount: Boolean = false,
    val developerStudio: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WalletCard(
    @DocumentId val id: String = "",
    val userId: String = "",
    val cardType: String = WalletCardType.GOOGLE.name,
    val title: String = "",
    val holderName: String = "",
    val lastFour: String = "0000",
    val balanceCents: Long = 0L,
    val currency: String = "USD",
    val defaultCard: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedType: WalletCardType
        get() = WalletCardType.fromRaw(cardType)
}

@Keep
@IgnoreExtraProperties
data class CloudPublishedApp(
    @DocumentId val id: String = "",
    val userId: String = "",
    val localAppId: String = "",
    val name: String = "",
    val subtitle: String = "",
    val developer: String = "",
    val category: String = "",
    val gameApp: Boolean = false,
    val priceText: String = "GET",
    val iconKey: String = "lumina",
    val accentColorHex: Long = 0xFF007AFF,
    val secondaryColorHex: Long = 0xFF38BDF8,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class GiftCurrency(
    val code: String,
    val symbol: String,
    val displayName: String,
    val perUsdRate: Double
) {
    USD("USD", "$", "Dollar ($)", 1.0),
    EUR("EUR", "€", "Euro (€)", 0.92),
    TND("TND", "DNR", "Dinar (DNR)", 3.12);

    companion object {
        fun fromCode(code: String): GiftCurrency =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: USD

        fun convertCents(amountCents: Long, fromCode: String, toCode: String): Long {
            if (fromCode.equals(toCode, ignoreCase = true)) return amountCents
            val fromRate = fromCode(fromCode).perUsdRate
            val toRate = fromCode(toCode).perUsdRate
            val inUsd = amountCents / fromRate
            return kotlin.math.round(inUsd * toRate).toLong().coerceAtLeast(1L)
        }

        fun formatCents(amountCents: Long, code: String): String {
            val amount = amountCents / 100.0
            return when (fromCode(code)) {
                USD -> String.format(java.util.Locale.US, "$%.2f USD", amount)
                EUR -> String.format(java.util.Locale.US, "%.2f € EUR", amount)
                TND -> String.format(java.util.Locale.US, "%.2f DNR", amount)
            }
        }
    }
}

enum class PurchaseItemType(val label: String) {
    APP_PURCHASE("App Purchase"),
    GIFT_CARD_BUY("Gift Card Order"),
    GIFT_CARD_SEND("Gift Card Sent"),
    GIFT_CARD_REDEEM("Code Utilisé");

    companion object {
        fun fromRaw(raw: String): PurchaseItemType =
            entries.firstOrNull { it.name == raw } ?: APP_PURCHASE
    }
}

data class ParsedGiftCode(
    val normalizedCode: String,
    val brandHint: String,
    val amountUnits: Int,
    val currency: GiftCurrency
)

object GiftCodeParser {
    private val generatedRegex = Regex("^([A-Z]{2})-(\\d{1,3})(US|EU|TN)-([A-Z0-9]{4})$")
    private val giftWordRegex = Regex("^([A-Z]{2,8})-GIFT-(\\d{1,3})(USD|EUR|DNR|TND|US|EU|TN)$")
    private val promoRegex = Regex("^([A-Z]{2,10})-(\\d{1,3})(USD|EUR|DNR|TND|US|EU|TN)?(?:-[A-Z0-9]{2,8})?$")

    private val specialPromoCodes = mapOf(
        "MSK407028" to ParsedGiftCode(
            normalizedCode = "MSK407028",
            brandHint = "Promo Apps VIP",
            amountUnits = 50,
            currency = GiftCurrency.USD
        )
    )

    fun isAppPromoCode(rawInput: String): Boolean {
        val normalized = rawInput.trim().uppercase(java.util.Locale.US)
        return normalized == "MSK407028"
    }

    fun parse(rawInput: String): ParsedGiftCode? {
        val normalized = rawInput.trim()
            .uppercase(java.util.Locale.US)
            .replace(Regex("\\s+"), "-")
        if (normalized.length !in 5..36) return null

        specialPromoCodes[normalized]?.let { return it }

        generatedRegex.matchEntire(normalized)?.let { m ->
            val prefix = m.groupValues[1]
            val amount = m.groupValues[2].toIntOrNull() ?: return null
            if (amount !in 5..500) return null
            val cur = resolveCurrency(m.groupValues[3], prefix)
            return ParsedGiftCode(normalized, resolveBrand(prefix), amount, cur)
        }

        giftWordRegex.matchEntire(normalized)?.let { m ->
            val prefix = m.groupValues[1]
            val amount = m.groupValues[2].toIntOrNull() ?: return null
            if (amount !in 5..500) return null
            val cur = resolveCurrency(m.groupValues[3], prefix)
            return ParsedGiftCode(normalized, resolveBrand(prefix), amount, cur)
        }

        promoRegex.matchEntire(normalized)?.let { m ->
            val prefix = m.groupValues[1]
            val amount = m.groupValues[2].toIntOrNull() ?: return null
            if (amount !in 5..500) return null
            val cur = resolveCurrency(m.groupValues[3].ifBlank { null }, prefix)
            return ParsedGiftCode(normalized, resolveBrand(prefix), amount, cur)
        }

        return null
    }

    private fun resolveCurrency(token: String?, prefix: String): GiftCurrency {
        return when (token) {
            "EUR", "EU" -> GiftCurrency.EUR
            "DNR", "TND", "TN" -> GiftCurrency.TND
            "USD", "US" -> GiftCurrency.USD
            else -> when {
                prefix.startsWith("TN") -> GiftCurrency.TND
                prefix == "EU" -> GiftCurrency.EUR
                else -> GiftCurrency.USD
            }
        }
    }

    private fun resolveBrand(prefix: String): String {
        return when (prefix) {
            "GO", "GOOGLE" -> "Google"
            "AP", "APPLE" -> "Apple"
            "TN", "TNPAY" -> "TNPay"
            "PA", "PAYPAL" -> "PayPal"
            else -> "AppVault"
        }
    }
}

@Keep
@IgnoreExtraProperties
data class PurchaseRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemType: String = PurchaseItemType.APP_PURCHASE.name,
    val title: String = "",
    val subtitle: String = "",
    val amountCents: Long = 0L,
    val currency: String = "USD",
    val paymentCardTitle: String = "",
    val recipientEmail: String = "",
    val giftCode: String = "",
    val appId: String = "",
    val status: String = "COMPLETED",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val resolvedType: PurchaseItemType
        get() = PurchaseItemType.fromRaw(itemType)
}

enum class NotificationCategory(val label: String) {
    PURCHASE("Achat"),
    GIFT_CARD("Carte Cadeau"),
    REVIEW("Avis"),
    GAME_CENTER("Game Center"),
    STORE_UPDATE("Store");

    companion object {
        fun fromRaw(raw: String): NotificationCategory =
            entries.firstOrNull { it.name == raw } ?: STORE_UPDATE
    }
}

@Keep
@IgnoreExtraProperties
data class StoreNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = NotificationCategory.STORE_UPDATE.name,
    val title: String = "",
    val message: String = "",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val resolvedCategory: NotificationCategory
        get() = NotificationCategory.fromRaw(category)
}

@Keep
@IgnoreExtraProperties
data class CloudUserReview(
    @DocumentId val id: String = "",
    val userId: String = "",
    val appId: String = "",
    val appName: String = "",
    val authorName: String = "",
    val rating: Int = 5,
    val title: String = "",
    val body: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GameCenterProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val gamertag: String = "Player",
    val xp: Int = 0,
    val gamesPlayed: Int = 0,
    val highScore: Int = 0,
    val achievementsUnlocked: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val level: Int get() = (xp / 150) + 1
    val xpInCurrentLevel: Int get() = xp % 150
}

data class GameAchievement(
    val id: String,
    val title: String,
    val description: String,
    val xpReward: Int
)

object GameCenterCatalog {
    val achievements: List<GameAchievement> = listOf(
        GameAchievement("first_quest", "First Quest", "Install your first Game Center title", 80),
        GameAchievement("arcade_explorer", "Arcade Explorer", "Play or launch 3 games in Game Center", 120),
        GameAchievement("pro_collector", "Pro Collector", "Purchase an app or premium game", 150),
        GameAchievement("top_critic", "Top Critic", "Publish a star rating and review", 100),
        GameAchievement("gift_giver", "Gift Giver", "Buy or send an AppVault gift card", 140),
        GameAchievement("creator_legend", "Creator Studio", "Activate Developer Account or submit an app", 200)
    )
}

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write")
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val auth = FirebaseAuth.getInstance()
    val currentUser = auth.currentUser

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}
