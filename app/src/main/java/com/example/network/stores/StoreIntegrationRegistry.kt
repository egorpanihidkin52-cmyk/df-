package com.example.network.stores

import com.example.data.model.StoreIntegrationRecord
import com.example.data.model.StoreStatus

class StoreIntegrationRegistry(
    val providers: List<StoreIntegrationProvider> = listOf(
        DnsStoreProvider(),
        EldoradoStoreProvider(),
        MVideoStoreProvider(),
        OzonStoreProvider(),
        WildberriesStoreProvider(),
        YandexMarketStoreProvider()
    )
) {
    fun buildSnapshots(records: List<StoreIntegrationRecord>): List<StoreHealthSnapshot> {
        val byKey = records.associateBy { it.storeKey }
        return providers.map { provider ->
            val record = byKey[provider.storeKey]
            val adminStatus = record?.status?.let { StoreStatus.fromKey(it) }
            val snapshot = provider.currentStatus(record?.apiEndpoint, adminStatus)
            if (record != null && record.notes.isNotBlank()) {
                snapshot.copy(statusMessage = record.notes)
            } else {
                snapshot
            }
        }
    }
}
