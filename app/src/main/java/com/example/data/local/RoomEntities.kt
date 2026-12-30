package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.AppNotification
import com.example.data.model.CategoryItem
import com.example.data.model.ChatMessage
import com.example.data.model.FavoriteItem
import com.example.data.model.PriceHistoryPoint
import com.example.data.model.ProductItem
import com.example.data.model.RecentlyViewedItem
import com.example.data.model.RecommendationItem
import com.example.data.model.ReviewAnalysisRecord
import com.example.data.model.SearchHistoryEntry
import com.example.data.model.ServerLogEntry
import com.example.data.model.StoreIntegrationRecord
import com.example.data.model.StoreOffer
import com.example.data.model.UserProfile
import org.json.JSONArray
import org.json.JSONObject

private fun encodeStringList(items: List<String>): String {
    val array = JSONArray()
    items.forEach { array.put(it) }
    return array.toString()
}

private fun decodeStringList(json: String): List<String> {
    if (json.isBlank()) return emptyList()
    return try {
        val array = JSONArray(json)
        buildList {
            for (i in 0 until array.length()) {
                val value = array.optString(i)
                if (value.isNotEmpty()) add(value)
            }
        }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun encodeOffers(offers: List<StoreOffer>): String {
    val array = JSONArray()
    offers.forEach { offer ->
        array.put(
            JSONObject()
                .put("storeKey", offer.storeKey)
                .put("storeName", offer.storeName)
                .put("priceRub", offer.priceRub)
                .put("productUrl", offer.productUrl)
                .put("updatedLabel", offer.updatedLabel)
                .put("verified", offer.verified)
        )
    }
    return array.toString()
}

private fun decodeOffers(json: String): List<StoreOffer> {
    if (json.isBlank()) return emptyList()
    return try {
        val array = JSONArray(json)
        buildList {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                add(
                    StoreOffer(
                        storeKey = obj.optString("storeKey"),
                        storeName = obj.optString("storeName"),
                        priceRub = obj.optLong("priceRub", 0L),
                        productUrl = obj.optString("productUrl"),
                        updatedLabel = obj.optString("updatedLabel"),
                        verified = obj.optBoolean("verified", true)
                    )
                )
            }
        }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun encodePriceHistory(points: List<PriceHistoryPoint>): String {
    val array = JSONArray()
    points.forEach { pt ->
        array.put(
            JSONObject()
                .put("dateLabel", pt.dateLabel)
                .put("priceRub", pt.priceRub)
                .put("storeName", pt.storeName)
        )
    }
    return array.toString()
}

private fun decodePriceHistory(json: String): List<PriceHistoryPoint> {
    if (json.isBlank()) return emptyList()
    return try {
        val array = JSONArray(json)
        buildList {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                add(
                    PriceHistoryPoint(
                        dateLabel = obj.optString("dateLabel"),
                        priceRub = obj.optLong("priceRub", 0L),
                        storeName = obj.optString("storeName")
                    )
                )
            }
        }
    } catch (_: Exception) {
        emptyList()
    }
}

@Entity(tableName = "users")
data class UserProfileEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val displayName: String,
    val email: String,
    val photoUrl: String?,
    val role: String,
    val priceDropAlerts: Boolean,
    val newOfferAlerts: Boolean,
    val recommendationAlerts: Boolean,
    val notificationFrequency: String,
    val saveSearchHistory: Boolean,
    val shareUsageDiagnostics: Boolean,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toModel(): UserProfile = UserProfile(
        id = id,
        userId = userId,
        displayName = displayName,
        email = email,
        photoUrl = photoUrl,
        role = role,
        priceDropAlerts = priceDropAlerts,
        newOfferAlerts = newOfferAlerts,
        recommendationAlerts = recommendationAlerts,
        notificationFrequency = notificationFrequency,
        saveSearchHistory = saveSearchHistory,
        shareUsageDiagnostics = shareUsageDiagnostics,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val productId: String,
    val title: String,
    val brand: String,
    val category: String,
    val storeName: String,
    val trackedPriceRub: Long,
    val targetPriceRub: Long,
    val productUrl: String?,
    val alertEnabled: Boolean,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toModel(): FavoriteItem = FavoriteItem(
        id = id,
        userId = userId,
        productId = productId,
        title = title,
        brand = brand,
        category = category,
        storeName = storeName,
        trackedPriceRub = trackedPriceRub,
        targetPriceRub = targetPriceRub,
        productUrl = productUrl,
        alertEnabled = alertEnabled,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val query: String,
    val category: String,
    val createdAt: Long
) {
    fun toModel(): SearchHistoryEntry = SearchHistoryEntry(
        id = id,
        userId = userId,
        query = query,
        category = category,
        createdAt = createdAt
    )
}

@Entity(tableName = "recently_viewed")
data class RecentlyViewedEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val productId: String,
    val title: String,
    val brand: String,
    val category: String,
    val storeName: String,
    val priceRub: Long,
    val viewedAt: Long
) {
    fun toModel(): RecentlyViewedItem = RecentlyViewedItem(
        id = id,
        userId = userId,
        productId = productId,
        title = title,
        brand = brand,
        category = category,
        storeName = storeName,
        priceRub = priceRub,
        viewedAt = viewedAt
    )
}

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val conversationId: String,
    val sender: String,
    val text: String,
    val createdAt: Long
) {
    fun toModel(): ChatMessage = ChatMessage(
        id = id,
        userId = userId,
        conversationId = conversationId,
        sender = sender,
        text = text,
        createdAt = createdAt
    )
}

@Entity(tableName = "notifications")
data class AppNotificationEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val type: String,
    val title: String,
    val body: String,
    val productId: String?,
    val read: Boolean,
    val createdAt: Long
) {
    fun toModel(): AppNotification = AppNotification(
        id = id,
        userId = userId,
        type = type,
        title = title,
        body = body,
        productId = productId,
        read = read,
        createdAt = createdAt
    )
}

@Entity(tableName = "review_analyses")
data class ReviewAnalysisEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val productTitle: String,
    val sourceName: String,
    val sourceReliability: String,
    val reviewsCount: Long,
    val overallRating: Double,
    val rawReviewsText: String,
    val aiSummary: String,
    val prosJson: String,
    val consJson: String,
    val verdict: String,
    val createdAt: Long
) {
    fun toModel(): ReviewAnalysisRecord = ReviewAnalysisRecord(
        id = id,
        userId = userId,
        productTitle = productTitle,
        sourceName = sourceName,
        sourceReliability = sourceReliability,
        reviewsCount = reviewsCount,
        overallRating = overallRating,
        rawReviewsText = rawReviewsText,
        aiSummary = aiSummary,
        pros = decodeStringList(prosJson),
        cons = decodeStringList(consJson),
        verdict = verdict,
        createdAt = createdAt
    )

    companion object {
        fun fromModel(id: String, record: ReviewAnalysisRecord, now: Long): ReviewAnalysisEntity =
            ReviewAnalysisEntity(
                id = id,
                userId = record.userId.ifBlank { UserProfile.LOCAL_USER_ID },
                productTitle = record.productTitle.trim().take(200).ifBlank { "Товар" },
                sourceName = record.sourceName.trim().take(120),
                sourceReliability = record.sourceReliability.trim().take(80),
                reviewsCount = record.reviewsCount.coerceIn(0L, 1_000_000L),
                overallRating = record.overallRating.coerceIn(0.0, 5.0),
                rawReviewsText = record.rawReviewsText.trim().take(15_000).ifBlank { "—" },
                aiSummary = record.aiSummary.trim().take(4_000),
                prosJson = encodeStringList(record.pros.take(20).map { it.take(300) }),
                consJson = encodeStringList(record.cons.take(20).map { it.take(300) }),
                verdict = record.verdict.trim().take(2_000),
                createdAt = record.createdAt ?: now
            )
    }
}

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val slug: String,
    val iconKey: String,
    val sortOrder: Long,
    val active: Boolean,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toModel(): CategoryItem = CategoryItem(
        id = id,
        name = name,
        slug = slug,
        iconKey = iconKey,
        sortOrder = sortOrder,
        active = active,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

@Entity(tableName = "recommendations")
data class RecommendationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val reason: String,
    val targetBudgetRub: Long,
    val productUrl: String?,
    val active: Boolean,
    val createdByUid: String,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toModel(): RecommendationItem = RecommendationItem(
        id = id,
        title = title,
        subtitle = subtitle,
        category = category,
        reason = reason,
        targetBudgetRub = targetBudgetRub,
        productUrl = productUrl,
        active = active,
        createdByUid = createdByUid,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val title: String,
    val brand: String,
    val model: String,
    val category: String,
    val specs: String,
    val rating: Double,
    val reviewsCount: Long,
    val offersJson: String,
    val priceHistoryJson: String,
    val popular: Boolean,
    val greatDeal: Boolean,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toModel(): ProductItem = ProductItem(
        id = id,
        title = title,
        brand = brand,
        model = model,
        category = category,
        specs = specs,
        rating = rating,
        reviewsCount = reviewsCount,
        offers = decodeOffers(offersJson),
        priceHistory = decodePriceHistory(priceHistoryJson),
        popular = popular,
        greatDeal = greatDeal,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    companion object {
        fun fromFields(
            id: String,
            title: String,
            brand: String,
            model: String,
            category: String,
            specs: String,
            rating: Double,
            reviewsCount: Long,
            offers: List<StoreOffer>,
            priceHistory: List<PriceHistoryPoint>,
            popular: Boolean,
            greatDeal: Boolean,
            createdAt: Long,
            updatedAt: Long
        ): ProductEntity = ProductEntity(
            id = id,
            title = title.trim().take(200).ifBlank { "Товар" },
            brand = brand.trim().take(100).ifBlank { "—" },
            model = model.trim().take(120),
            category = category.trim().take(80).ifBlank { "Смартфоны" },
            specs = specs.trim().take(4000),
            rating = rating.coerceIn(0.0, 5.0),
            reviewsCount = reviewsCount.coerceIn(0L, 10_000_000L),
            offersJson = encodeOffers(offers.take(20)),
            priceHistoryJson = encodePriceHistory(priceHistory.take(60)),
            popular = popular,
            greatDeal = greatDeal,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }
}

@Entity(tableName = "store_integrations")
data class StoreIntegrationEntity(
    @PrimaryKey val id: String,
    val storeKey: String,
    val displayName: String,
    val status: String,
    val apiEndpoint: String?,
    val notes: String,
    val updatedAt: Long
) {
    fun toModel(): StoreIntegrationRecord = StoreIntegrationRecord(
        id = id,
        storeKey = storeKey,
        displayName = displayName,
        status = status,
        apiEndpoint = apiEndpoint,
        notes = notes,
        updatedAt = updatedAt
    )
}

@Entity(tableName = "server_logs")
data class ServerLogEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val severity: String,
    val source: String,
    val message: String,
    val createdAt: Long
) {
    fun toModel(): ServerLogEntry = ServerLogEntry(
        id = id,
        userId = userId,
        severity = severity,
        source = source,
        message = message,
        createdAt = createdAt
    )
}
