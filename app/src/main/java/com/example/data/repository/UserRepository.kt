package com.example.data.repository

import com.example.core.sanitizeLocalId
import com.example.data.local.AppNotificationEntity
import com.example.data.local.ChatMessageEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.RecentlyViewedEntity
import com.example.data.local.ReviewAnalysisEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.local.SmartPriceDao
import com.example.data.local.UserProfileEntity
import com.example.data.model.AppNotification
import com.example.data.model.ChatMessage
import com.example.data.model.FavoriteItem
import com.example.data.model.RecentlyViewedItem
import com.example.data.model.ReviewAnalysisRecord
import com.example.data.model.SearchHistoryEntry
import com.example.data.model.UserProfile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class UserRepository(
    private val dao: SmartPriceDao,
    private val localUserId: String = UserProfile.LOCAL_USER_ID
) {
    suspend fun ensureLocalProfile(): Result<Unit> = try {
        val now = System.currentTimeMillis()
        if (dao.getProfile(localUserId) == null) {
            dao.upsertProfile(
                UserProfileEntity(
                    id = localUserId,
                    userId = localUserId,
                    displayName = "Пользователь EF",
                    email = "",
                    photoUrl = null,
                    role = "admin",
                    priceDropAlerts = true,
                    newOfferAlerts = true,
                    recommendationAlerts = true,
                    notificationFrequency = "daily",
                    saveSearchHistory = true,
                    shareUsageDiagnostics = false,
                    createdAt = now,
                    updatedAt = now
                )
            )
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun observeProfile(): Flow<UserProfile?> =
        dao.observeProfile(localUserId).map { it?.toModel() }

    suspend fun updateProfileIdentity(displayName: String, email: String): Result<Unit> = try {
        val now = System.currentTimeMillis()
        val current = dao.getProfile(localUserId)
        val cleanName = displayName.trim().take(120).ifBlank { "Пользователь EF" }
        val cleanEmail = email.trim().take(200)
        dao.upsertProfile(
            (current ?: UserProfileEntity(
                id = localUserId,
                userId = localUserId,
                displayName = cleanName,
                email = cleanEmail,
                photoUrl = null,
                role = "admin",
                priceDropAlerts = true,
                newOfferAlerts = true,
                recommendationAlerts = true,
                notificationFrequency = "daily",
                saveSearchHistory = true,
                shareUsageDiagnostics = false,
                createdAt = now,
                updatedAt = now
            )).copy(
                displayName = cleanName,
                email = cleanEmail,
                updatedAt = now
            )
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun updateNotificationAndPrivacySettings(
        priceDropAlerts: Boolean,
        newOfferAlerts: Boolean,
        recommendationAlerts: Boolean,
        notificationFrequency: String,
        saveSearchHistory: Boolean,
        shareUsageDiagnostics: Boolean
    ): Result<Unit> = try {
        val now = System.currentTimeMillis()
        val current = dao.getProfile(localUserId)
        dao.upsertProfile(
            (current ?: UserProfileEntity(
                id = localUserId,
                userId = localUserId,
                displayName = "Пользователь EF",
                email = "",
                photoUrl = null,
                role = "admin",
                priceDropAlerts = priceDropAlerts,
                newOfferAlerts = newOfferAlerts,
                recommendationAlerts = recommendationAlerts,
                notificationFrequency = notificationFrequency,
                saveSearchHistory = saveSearchHistory,
                shareUsageDiagnostics = shareUsageDiagnostics,
                createdAt = now,
                updatedAt = now
            )).copy(
                priceDropAlerts = priceDropAlerts,
                newOfferAlerts = newOfferAlerts,
                recommendationAlerts = recommendationAlerts,
                notificationFrequency = notificationFrequency,
                saveSearchHistory = saveSearchHistory,
                shareUsageDiagnostics = shareUsageDiagnostics,
                updatedAt = now
            )
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun observeFavorites(): Flow<List<FavoriteItem>> =
        dao.observeFavorites().map { list -> list.map { it.toModel() } }

    suspend fun saveFavorite(
        productId: String,
        title: String,
        brand: String,
        category: String,
        storeName: String,
        trackedPriceRub: Long,
        targetPriceRub: Long,
        productUrl: String?,
        alertEnabled: Boolean = true
    ): Result<Unit> = try {
        val docId = sanitizeLocalId(productId)
        val now = System.currentTimeMillis()
        val existing = dao.getFavoriteById(docId)
        val cleanUrl = productUrl?.trim()?.take(600)?.takeIf { it.startsWith("https://") }
        dao.upsertFavorite(
            FavoriteEntity(
                id = docId,
                userId = localUserId,
                productId = docId,
                title = (existing?.title ?: title).trim().take(200).ifBlank { "Товар" },
                brand = (existing?.brand ?: brand).trim().take(100),
                category = (existing?.category ?: category).trim().take(80),
                storeName = storeName.trim().take(80),
                trackedPriceRub = trackedPriceRub.coerceIn(0L, 100_000_000L),
                targetPriceRub = targetPriceRub.coerceIn(0L, 100_000_000L),
                productUrl = cleanUrl,
                alertEnabled = alertEnabled,
                createdAt = existing?.createdAt ?: now,
                updatedAt = now
            )
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun removeFavorite(favoriteId: String): Result<Unit> = try {
        dao.deleteFavorite(favoriteId)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun observeSearchHistory(): Flow<List<SearchHistoryEntry>> =
        dao.observeSearchHistory().map { list -> list.map { it.toModel() } }

    suspend fun addSearchHistory(query: String, category: String): Result<Unit> {
        val trimmed = query.trim().take(200)
        if (trimmed.isEmpty()) return Result.success(Unit)
        return try {
            dao.insertSearchHistory(
                SearchHistoryEntity(
                    id = UUID.randomUUID().toString(),
                    userId = localUserId,
                    query = trimmed,
                    category = category.take(80),
                    createdAt = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteSearchHistoryItem(entryId: String): Result<Unit> = try {
        dao.deleteSearchHistory(entryId)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun observeRecentlyViewed(): Flow<List<RecentlyViewedItem>> =
        dao.observeRecentlyViewed().map { list -> list.map { it.toModel() } }

    suspend fun recordRecentlyViewed(
        productId: String,
        title: String,
        brand: String,
        category: String,
        storeName: String,
        priceRub: Long
    ): Result<Unit> = try {
        val docId = sanitizeLocalId(productId)
        dao.upsertRecentlyViewed(
            RecentlyViewedEntity(
                id = docId,
                userId = localUserId,
                productId = docId,
                title = title.trim().take(200).ifBlank { "Товар" },
                brand = brand.trim().take(100),
                category = category.trim().take(80),
                storeName = storeName.trim().take(80),
                priceRub = priceRub.coerceIn(0L, 100_000_000L),
                viewedAt = System.currentTimeMillis()
            )
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun observeChatMessages(): Flow<List<ChatMessage>> =
        dao.observeChatMessages().map { list -> list.map { it.toModel() } }

    suspend fun saveChatMessage(
        sender: String,
        text: String,
        conversationId: String = "default"
    ): Result<Unit> = try {
        val validSender = if (sender == "ai") "ai" else "user"
        dao.insertChatMessage(
            ChatMessageEntity(
                id = UUID.randomUUID().toString(),
                userId = localUserId,
                conversationId = sanitizeLocalId(conversationId),
                sender = validSender,
                text = text.trim().take(12_000).ifBlank { "..." },
                createdAt = System.currentTimeMillis()
            )
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun clearChatHistory(): Result<Unit> = try {
        dao.clearChatMessages()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun observeNotifications(): Flow<List<AppNotification>> =
        dao.observeNotifications().map { list -> list.map { it.toModel() } }

    suspend fun createNotification(
        type: String,
        title: String,
        body: String,
        productId: String? = null
    ): Result<Unit> = try {
        val allowedType = if (type in listOf("price_drop", "new_offer", "recommendation", "system")) type else "system"
        dao.insertNotification(
            AppNotificationEntity(
                id = UUID.randomUUID().toString(),
                userId = localUserId,
                type = allowedType,
                title = title.trim().take(200).ifBlank { "Уведомление" },
                body = body.trim().take(1000).ifBlank { "Обновление SmartPrice by EF" },
                productId = productId?.let { sanitizeLocalId(it) },
                read = false,
                createdAt = System.currentTimeMillis()
            )
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> = try {
        dao.markNotificationRead(notificationId)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteNotification(notificationId: String): Result<Unit> = try {
        dao.deleteNotification(notificationId)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun observeReviewAnalyses(): Flow<List<ReviewAnalysisRecord>> =
        dao.observeReviewAnalyses().map { list -> list.map { it.toModel() } }

    suspend fun saveReviewAnalysis(record: ReviewAnalysisRecord): Result<Unit> = try {
        val id = record.id.ifBlank { UUID.randomUUID().toString() }
        dao.insertReviewAnalysis(
            ReviewAnalysisEntity.fromModel(
                id = id,
                record = record,
                now = System.currentTimeMillis()
            )
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteReviewAnalysis(analysisId: String): Result<Unit> = try {
        dao.deleteReviewAnalysis(analysisId)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}
