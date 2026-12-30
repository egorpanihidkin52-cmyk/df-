package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SmartPriceDao {

    // --- User Profile ---
    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun observeProfile(userId: String): Flow<UserProfileEntity?>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getProfile(userId: String): UserProfileEntity?

    @Query("SELECT * FROM users ORDER BY updatedAt DESC")
    fun observeAllUsers(): Flow<List<UserProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    // --- Favorites ---
    @Query("SELECT * FROM favorites ORDER BY updatedAt DESC")
    fun observeFavorites(): Flow<List<FavoriteEntity>>

    @Query("SELECT * FROM favorites WHERE id = :id LIMIT 1")
    suspend fun getFavoriteById(id: String): FavoriteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE id = :favoriteId")
    suspend fun deleteFavorite(favoriteId: String)

    // --- Search History ---
    @Query("SELECT * FROM search_history ORDER BY createdAt DESC LIMIT 30")
    fun observeSearchHistory(): Flow<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSearchHistory(entry: SearchHistoryEntity)

    @Query("DELETE FROM search_history WHERE id = :entryId")
    suspend fun deleteSearchHistory(entryId: String)

    // --- Recently Viewed ---
    @Query("SELECT * FROM recently_viewed ORDER BY viewedAt DESC LIMIT 12")
    fun observeRecentlyViewed(): Flow<List<RecentlyViewedEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecentlyViewed(item: RecentlyViewedEntity)

    // --- Chat Messages ---
    @Query("SELECT * FROM chat_messages ORDER BY createdAt ASC")
    fun observeChatMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessageEntity)

    @Query("DELETE FROM chat_messages")
    suspend fun clearChatMessages()

    // --- Notifications ---
    @Query("SELECT * FROM notifications ORDER BY createdAt DESC")
    fun observeNotifications(): Flow<List<AppNotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: AppNotificationEntity)

    @Query("UPDATE notifications SET read = 1 WHERE id = :notificationId")
    suspend fun markNotificationRead(notificationId: String)

    @Query("DELETE FROM notifications WHERE id = :notificationId")
    suspend fun deleteNotification(notificationId: String)

    // --- Review Analyses ---
    @Query("SELECT * FROM review_analyses ORDER BY createdAt DESC")
    fun observeReviewAnalyses(): Flow<List<ReviewAnalysisEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReviewAnalysis(record: ReviewAnalysisEntity)

    @Query("DELETE FROM review_analyses WHERE id = :analysisId")
    suspend fun deleteReviewAnalysis(analysisId: String)

    // --- Categories ---
    @Query("SELECT * FROM categories ORDER BY sortOrder ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun countCategories(): Int

    @Query("SELECT * FROM categories WHERE id = :id LIMIT 1")
    suspend fun getCategoryById(id: String): CategoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategory(category: CategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategories(categories: List<CategoryEntity>)

    @Query("DELETE FROM categories WHERE id = :categoryId")
    suspend fun deleteCategory(categoryId: String)

    // --- Recommendations ---
    @Query("SELECT * FROM recommendations ORDER BY updatedAt DESC")
    fun observeRecommendations(): Flow<List<RecommendationEntity>>

    @Query("SELECT * FROM recommendations WHERE id = :id LIMIT 1")
    suspend fun getRecommendationById(id: String): RecommendationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecommendation(recommendation: RecommendationEntity)

    @Query("DELETE FROM recommendations WHERE id = :recId")
    suspend fun deleteRecommendation(recId: String)

    // --- Products ---
    @Query("SELECT * FROM products ORDER BY updatedAt DESC")
    fun observeProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getProductById(id: String): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProduct(product: ProductEntity)

    @Query("DELETE FROM products WHERE id = :productId")
    suspend fun deleteProduct(productId: String)

    // --- Store Integrations ---
    @Query("SELECT * FROM store_integrations ORDER BY storeKey ASC")
    fun observeStoreIntegrations(): Flow<List<StoreIntegrationEntity>>

    @Query("SELECT COUNT(*) FROM store_integrations")
    suspend fun countStoreIntegrations(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStoreIntegration(record: StoreIntegrationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStoreIntegrations(records: List<StoreIntegrationEntity>)

    // --- Local Logs ---
    @Query("SELECT * FROM server_logs ORDER BY createdAt DESC LIMIT 200")
    fun observeServerLogs(): Flow<List<ServerLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServerLog(entry: ServerLogEntity)

    @Query("DELETE FROM server_logs WHERE id = :logId")
    suspend fun deleteServerLog(logId: String)
}
