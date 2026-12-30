package com.example.network.stores

import com.example.data.model.StoreOffer
import com.example.data.model.StoreStatus

data class StoreHealthSnapshot(
    val storeKey: String,
    val displayName: String,
    val officialSiteUrl: String,
    val partnerDocsNote: String,
    val status: StoreStatus,
    val statusMessage: String,
    val apiEndpoint: String? = null
)

interface StoreIntegrationProvider {
    val storeKey: String
    val displayName: String
    val officialSiteUrl: String
    val partnerDocsNote: String

    fun currentStatus(apiEndpoint: String?, adminStatus: StoreStatus?): StoreHealthSnapshot {
        val resolvedStatus = when {
            adminStatus == StoreStatus.CONNECTED && !apiEndpoint.isNullOrBlank() -> StoreStatus.CONNECTED
            adminStatus == StoreStatus.ERROR -> StoreStatus.ERROR
            adminStatus == StoreStatus.RATE_LIMITED -> StoreStatus.RATE_LIMITED
            else -> StoreStatus.NOT_CONFIGURED
        }
        val message = when (resolvedStatus) {
            StoreStatus.NOT_CONFIGURED ->
                "Интеграция не настроена. Подключите официальный партнёрский API $displayName на сервере."
            StoreStatus.CONNECTED ->
                "Серверный шлюз указан: $apiEndpoint"
            StoreStatus.ERROR ->
                "Серверная интеграция $displayName вернула ошибку. Проверьте журнал."
            StoreStatus.RATE_LIMITED ->
                "Временно превышен лимит запросов к API $displayName."
        }
        return StoreHealthSnapshot(
            storeKey = storeKey,
            displayName = displayName,
            officialSiteUrl = officialSiteUrl,
            partnerDocsNote = partnerDocsNote,
            status = resolvedStatus,
            statusMessage = message,
            apiEndpoint = apiEndpoint
        )
    }

    /**
     * Never returns fabricated or simulated prices.
     * Real pricing data is served exclusively through the configured backend API or verified Firestore offers.
     */
    suspend fun searchOffers(query: String, configuredEndpoint: String?): List<StoreOffer> = emptyList()
}
