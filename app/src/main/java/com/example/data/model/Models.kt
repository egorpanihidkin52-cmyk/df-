package com.example.data.model

import androidx.annotation.Keep

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class UserRole(val key: String, val labelRu: String) {
    USER("user", "Пользователь"),
    ADMIN("admin", "Локальный режим управления");

    companion object {
        fun fromKey(raw: String?): UserRole =
            entries.firstOrNull { it.key == raw } ?: USER
    }
}

enum class NotificationFrequency(val key: String, val labelRu: String) {
    INSTANT("instant", "Мгновенно"),
    DAILY("daily", "Раз в день"),
    WEEKLY("weekly", "Раз в неделю"),
    OFF("off", "Выключено");

    companion object {
        fun fromKey(raw: String?): NotificationFrequency =
            entries.firstOrNull { it.key == raw } ?: DAILY
    }
}

enum class StoreStatus(val key: String, val labelRu: String) {
    NOT_CONFIGURED("not_configured", "Интеграция не настроена"),
    CONNECTED("connected", "Подключено"),
    ERROR("error", "Ошибка подключения"),
    RATE_LIMITED("rate_limited", "Лимит запросов");

    companion object {
        fun fromKey(raw: String?): StoreStatus =
            entries.firstOrNull { it.key == raw } ?: NOT_CONFIGURED
    }
}

enum class SortOption(val labelRu: String) {
    RELEVANCE("По релевантности"),
    PRICE_ASC("Сначала дешевле"),
    PRICE_DESC("Сначала дороже"),
    RATING_DESC("По рейтингу")
}

@Keep
data class UserProfile(
    val id: String = LOCAL_USER_ID,
    val userId: String = LOCAL_USER_ID,
    val displayName: String = "Пользователь EF",
    val email: String = "",
    val photoUrl: String? = null,
    val role: String = "admin",
    val priceDropAlerts: Boolean = true,
    val newOfferAlerts: Boolean = true,
    val recommendationAlerts: Boolean = true,
    val notificationFrequency: String = "daily",
    val saveSearchHistory: Boolean = true,
    val shareUsageDiagnostics: Boolean = false,
    val createdAt: Long? = null,
    val updatedAt: Long? = null
) {
    companion object {
        const val LOCAL_USER_ID = "local_user"
    }
}

@Keep
data class FavoriteItem(
    val id: String = "",
    val userId: String = UserProfile.LOCAL_USER_ID,
    val productId: String = "",
    val title: String = "",
    val brand: String = "",
    val category: String = "",
    val storeName: String = "",
    val trackedPriceRub: Long = 0L,
    val targetPriceRub: Long = 0L,
    val productUrl: String? = null,
    val alertEnabled: Boolean = true,
    val createdAt: Long? = null,
    val updatedAt: Long? = null
)

@Keep
data class SearchHistoryEntry(
    val id: String = "",
    val userId: String = UserProfile.LOCAL_USER_ID,
    val query: String = "",
    val category: String = "",
    val createdAt: Long? = null
)

@Keep
data class RecentlyViewedItem(
    val id: String = "",
    val userId: String = UserProfile.LOCAL_USER_ID,
    val productId: String = "",
    val title: String = "",
    val brand: String = "",
    val category: String = "",
    val storeName: String = "",
    val priceRub: Long = 0L,
    val viewedAt: Long? = null
)

@Keep
data class ChatMessage(
    val id: String = "",
    val userId: String = UserProfile.LOCAL_USER_ID,
    val conversationId: String = "default",
    val sender: String = "user",
    val text: String = "",
    val createdAt: Long? = null
)

@Keep
data class AppNotification(
    val id: String = "",
    val userId: String = UserProfile.LOCAL_USER_ID,
    val type: String = "system",
    val title: String = "",
    val body: String = "",
    val productId: String? = null,
    val read: Boolean = false,
    val createdAt: Long? = null
)

@Keep
data class ReviewAnalysisRecord(
    val id: String = "",
    val userId: String = UserProfile.LOCAL_USER_ID,
    val productTitle: String = "",
    val sourceName: String = "",
    val sourceReliability: String = "",
    val reviewsCount: Long = 0L,
    val overallRating: Double = 0.0,
    val rawReviewsText: String = "",
    val aiSummary: String = "",
    val pros: List<String> = emptyList(),
    val cons: List<String> = emptyList(),
    val verdict: String = "",
    val createdAt: Long? = null
)

@Keep
data class CategoryItem(
    val id: String = "",
    val name: String = "",
    val slug: String = "",
    val iconKey: String = "devices",
    val sortOrder: Long = 0L,
    val active: Boolean = true,
    val createdAt: Long? = null,
    val updatedAt: Long? = null
)

@Keep
data class RecommendationItem(
    val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val category: String = "",
    val reason: String = "",
    val targetBudgetRub: Long = 0L,
    val productUrl: String? = null,
    val active: Boolean = true,
    val createdByUid: String = UserProfile.LOCAL_USER_ID,
    val createdAt: Long? = null,
    val updatedAt: Long? = null
)

@Keep
data class StoreOffer(
    val storeKey: String = "",
    val storeName: String = "",
    val priceRub: Long = 0L,
    val productUrl: String = "",
    val updatedLabel: String = "",
    val verified: Boolean = true
)

@Keep
data class PriceHistoryPoint(
    val dateLabel: String = "",
    val priceRub: Long = 0L,
    val storeName: String = ""
)

@Keep
data class ProductItem(
    val id: String = "",
    val title: String = "",
    val brand: String = "",
    val model: String = "",
    val category: String = "",
    val specs: String = "",
    val rating: Double = 0.0,
    val reviewsCount: Long = 0L,
    val offers: List<StoreOffer> = emptyList(),
    val priceHistory: List<PriceHistoryPoint> = emptyList(),
    val popular: Boolean = false,
    val greatDeal: Boolean = false,
    val createdAt: Long? = null,
    val updatedAt: Long? = null
) {
    val cheapestOffer: StoreOffer?
        get() = offers.filter { it.priceRub > 0L && it.verified }.minByOrNull { it.priceRub }

    val lowestPriceRub: Long
        get() = cheapestOffer?.priceRub ?: 0L
}

@Keep
data class StoreIntegrationRecord(
    val id: String = "",
    val storeKey: String = "",
    val displayName: String = "",
    val status: String = "not_configured",
    val apiEndpoint: String? = null,
    val notes: String = "",
    val updatedAt: Long? = null
)

@Keep
data class ServerLogEntry(
    val id: String = "",
    val userId: String = UserProfile.LOCAL_USER_ID,
    val severity: String = "error",
    val source: String = "",
    val message: String = "",
    val createdAt: Long? = null
)

data class StructuredReviewResult(
    val overallRating: Double,
    val reviewsCount: Int,
    val sourceReliability: String,
    val summary: String,
    val pros: List<String>,
    val cons: List<String>,
    val verdict: String
)

object DefaultCategories {
    val all: List<CategoryItem> = listOf(
        CategoryItem(id = "smartphones", name = "Смартфоны", slug = "smartphones", iconKey = "smartphone", sortOrder = 1),
        CategoryItem(id = "computers", name = "Компьютеры", slug = "computers", iconKey = "desktop", sortOrder = 2),
        CategoryItem(id = "laptops", name = "Ноутбуки", slug = "laptops", iconKey = "laptop", sortOrder = 3),
        CategoryItem(id = "tv", name = "Телевизоры", slug = "tv", iconKey = "tv", sortOrder = 4),
        CategoryItem(id = "headphones", name = "Наушники", slug = "headphones", iconKey = "headphones", sortOrder = 5),
        CategoryItem(id = "appliances", name = "Бытовая техника", slug = "appliances", iconKey = "kitchen", sortOrder = 6),
        CategoryItem(id = "gaming", name = "Игровые устройства", slug = "gaming", iconKey = "gamepad", sortOrder = 7),
        CategoryItem(id = "accessories", name = "Аксессуары", slug = "accessories", iconKey = "cable", sortOrder = 8)
    )
}
