package com.example.network.stores

class DnsStoreProvider : StoreIntegrationProvider {
    override val storeKey = "dns"
    override val displayName = "DNS"
    override val officialSiteUrl = "https://www.dns-shop.ru"
    override val partnerDocsNote = "Требуется серверный партнёрский фид/API DNS. Прямые ключи не хранятся в APK."
}

class EldoradoStoreProvider : StoreIntegrationProvider {
    override val storeKey = "eldorado"
    override val displayName = "Эльдорадо"
    override val officialSiteUrl = "https://www.eldorado.ru"
    override val partnerDocsNote = "Требуется партнёрская товарная выгрузка Эльдорадо (HTTPS API / YML на сервере)."
}

class MVideoStoreProvider : StoreIntegrationProvider {
    override val storeKey = "mvideo"
    override val displayName = "М.Видео"
    override val officialSiteUrl = "https://www.mvideo.ru"
    override val partnerDocsNote = "Требуется авторизованная партнёрская интеграция М.Видео через серверный прокси."
}

class OzonStoreProvider : StoreIntegrationProvider {
    override val storeKey = "ozon"
    override val displayName = "Ozon"
    override val officialSiteUrl = "https://www.ozon.ru"
    override val partnerDocsNote = "Требуется официальный Ozon Seller/Partner API (ключи хранятся только на сервере)."
}

class WildberriesStoreProvider : StoreIntegrationProvider {
    override val storeKey = "wildberries"
    override val displayName = "Wildberries"
    override val officialSiteUrl = "https://www.wildberries.ru"
    override val partnerDocsNote = "Требуется официальный API Wildberries (токен доступа хранится только на сервере)."
}

class YandexMarketStoreProvider : StoreIntegrationProvider {
    override val storeKey = "yandex_market"
    override val displayName = "Яндекс Маркет"
    override val officialSiteUrl = "https://market.yandex.ru"
    override val partnerDocsNote = "Требуется официальный партнёрский API Яндекс Маркета с серверной авторизацией."
}
