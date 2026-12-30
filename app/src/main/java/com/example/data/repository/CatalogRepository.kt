package com.example.data.repository

import com.example.core.sanitizeLocalId
import com.example.data.local.CategoryEntity
import com.example.data.local.ProductEntity
import com.example.data.local.RecommendationEntity
import com.example.data.local.ServerLogEntity
import com.example.data.local.SmartPriceDao
import com.example.data.local.StoreIntegrationEntity
import com.example.data.model.CategoryItem
import com.example.data.model.PriceHistoryPoint
import com.example.data.model.ProductItem
import com.example.data.model.RecommendationItem
import com.example.data.model.ServerLogEntry
import com.example.data.model.StoreIntegrationRecord
import com.example.data.model.StoreOffer
import com.example.data.model.UserProfile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class CatalogRepository(
    private val dao: SmartPriceDao,
    private val localUserId: String = UserProfile.LOCAL_USER_ID
) {
    fun observeCategories(): Flow<List<CategoryItem>> =
        dao.observeCategories().map { list -> list.map { it.toModel() } }

    fun observeRecommendations(): Flow<List<RecommendationItem>> =
        dao.observeRecommendations().map { list -> list.map { it.toModel() } }

    fun observeProducts(): Flow<List<ProductItem>> =
        dao.observeProducts().map { list -> list.map { it.toModel() } }

    fun observeStoreIntegrations(): Flow<List<StoreIntegrationRecord>> =
        dao.observeStoreIntegrations().map { list -> list.map { it.toModel() } }

    fun observeAllUsersAdmin(): Flow<List<UserProfile>> =
        dao.observeAllUsers().map { list -> list.map { it.toModel() } }

    fun observeServerLogsAdmin(): Flow<List<ServerLogEntry>> =
        dao.observeServerLogs().map { list -> list.map { it.toModel() } }

    suspend fun logServerEvent(severity: String, source: String, message: String): Result<Unit> = try {
        val allowedSeverity = if (severity in listOf("info", "warning", "error")) severity else "error"
        dao.insertServerLog(
            ServerLogEntity(
                id = UUID.randomUUID().toString(),
                userId = localUserId,
                severity = allowedSeverity,
                source = source.trim().take(80).ifBlank { "app" },
                message = message.trim().take(1000).ifBlank { "Неизвестное событие" },
                createdAt = System.currentTimeMillis()
            )
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteServerLog(logId: String): Result<Unit> = try {
        dao.deleteServerLog(logId)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun saveCategory(
        existingId: String?,
        name: String,
        slug: String,
        iconKey: String,
        sortOrder: Long,
        active: Boolean
    ): Result<Unit> = try {
        val docId = existingId?.takeIf { it.isNotBlank() } ?: sanitizeLocalId(slug.ifBlank { name })
        val now = System.currentTimeMillis()
        val existing = dao.getCategoryById(docId)
        dao.upsertCategory(
            CategoryEntity(
                id = docId,
                name = name.trim().take(80).ifBlank { "Категория" },
                slug = sanitizeLocalId(slug.ifBlank { name }).take(80),
                iconKey = iconKey.trim().take(40).ifBlank { "devices" },
                sortOrder = sortOrder.coerceIn(0L, 1000L),
                active = active,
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

    suspend fun deleteCategory(categoryId: String): Result<Unit> = try {
        dao.deleteCategory(categoryId)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun saveRecommendation(
        existingId: String?,
        title: String,
        subtitle: String,
        category: String,
        reason: String,
        targetBudgetRub: Long,
        productUrl: String?,
        active: Boolean
    ): Result<Unit> = try {
        val docId = existingId?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val existing = dao.getRecommendationById(docId)
        val cleanUrl = productUrl?.trim()?.take(600)?.takeIf { it.startsWith("https://") }
        dao.upsertRecommendation(
            RecommendationEntity(
                id = docId,
                title = title.trim().take(160).ifBlank { "Рекомендация" },
                subtitle = subtitle.trim().take(240),
                category = category.trim().take(80).ifBlank { "Смартфоны" },
                reason = reason.trim().take(1000).ifBlank { "Проверенный подбор" },
                targetBudgetRub = targetBudgetRub.coerceIn(0L, 100_000_000L),
                productUrl = cleanUrl,
                active = active,
                createdByUid = existing?.createdByUid ?: localUserId,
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

    suspend fun deleteRecommendation(recId: String): Result<Unit> = try {
        dao.deleteRecommendation(recId)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun saveProduct(
        existingId: String?,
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
        greatDeal: Boolean
    ): Result<Unit> = try {
        val docId = existingId?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val existing = dao.getProductById(docId)
        dao.upsertProduct(
            ProductEntity.fromFields(
                id = docId,
                title = title,
                brand = brand,
                model = model,
                category = category,
                specs = specs,
                rating = rating,
                reviewsCount = reviewsCount,
                offers = offers,
                priceHistory = priceHistory,
                popular = popular,
                greatDeal = greatDeal,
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

    suspend fun deleteProduct(productId: String): Result<Unit> = try {
        dao.deleteProduct(productId)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun saveStoreIntegration(
        storeKey: String,
        displayName: String,
        status: String,
        apiEndpoint: String?,
        notes: String
    ): Result<Unit> = try {
        val docId = sanitizeLocalId(storeKey)
        val cleanEndpoint = apiEndpoint?.trim()?.take(400)?.takeIf { it.startsWith("https://") }
        val allowedStatus = if (status in listOf("not_configured", "connected", "error", "rate_limited")) status else "not_configured"
        dao.upsertStoreIntegration(
            StoreIntegrationEntity(
                id = docId,
                storeKey = docId.take(40),
                displayName = displayName.trim().take(80),
                status = allowedStatus,
                apiEndpoint = cleanEndpoint,
                notes = notes.trim().take(500),
                updatedAt = System.currentTimeMillis()
            )
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}
