package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.DefaultCategories
import com.example.data.model.UserProfile
import com.example.network.stores.StoreIntegrationRegistry

@Database(
    entities = [
        UserProfileEntity::class,
        FavoriteEntity::class,
        SearchHistoryEntity::class,
        RecentlyViewedEntity::class,
        ChatMessageEntity::class,
        AppNotificationEntity::class,
        ReviewAnalysisEntity::class,
        CategoryEntity::class,
        RecommendationEntity::class,
        ProductEntity::class,
        StoreIntegrationEntity::class,
        ServerLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SmartPriceDatabase : RoomDatabase() {
    abstract fun dao(): SmartPriceDao

    suspend fun ensureSeedData() {
        val dao = dao()
        val now = System.currentTimeMillis()
        if (dao.getProfile(UserProfile.LOCAL_USER_ID) == null) {
            dao.upsertProfile(
                UserProfileEntity(
                    id = UserProfile.LOCAL_USER_ID,
                    userId = UserProfile.LOCAL_USER_ID,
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
        if (dao.countCategories() == 0) {
            dao.upsertCategories(
                DefaultCategories.all.map { cat ->
                    CategoryEntity(
                        id = cat.id,
                        name = cat.name,
                        slug = cat.slug,
                        iconKey = cat.iconKey,
                        sortOrder = cat.sortOrder,
                        active = cat.active,
                        createdAt = now,
                        updatedAt = now
                    )
                }
            )
        }
        if (dao.countStoreIntegrations() == 0) {
            val registry = StoreIntegrationRegistry()
            dao.upsertStoreIntegrations(
                registry.providers.map { provider ->
                    StoreIntegrationEntity(
                        id = provider.storeKey,
                        storeKey = provider.storeKey,
                        displayName = provider.displayName,
                        status = "not_configured",
                        apiEndpoint = null,
                        notes = provider.partnerDocsNote,
                        updatedAt = now
                    )
                }
            )
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: SmartPriceDatabase? = null

        fun getInstance(context: Context): SmartPriceDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SmartPriceDatabase::class.java,
                    "smartprice_local.db"
                )
                    .fallbackToDestructiveMigration(false)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
