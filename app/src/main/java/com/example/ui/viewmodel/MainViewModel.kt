package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.userFriendlyLocalError
import com.example.data.local.SmartPriceDatabase
import com.example.data.model.AppNotification
import com.example.data.model.CategoryItem
import com.example.data.model.DefaultCategories
import com.example.data.model.FavoriteItem
import com.example.data.model.ProductItem
import com.example.data.model.RecentlyViewedItem
import com.example.data.model.RecommendationItem
import com.example.data.model.SearchHistoryEntry
import com.example.data.model.SortOption
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.repository.CatalogRepository
import com.example.data.repository.UserRepository
import com.example.network.stores.StoreHealthSnapshot
import com.example.network.stores.StoreIntegrationRegistry
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "MainViewModel"
private const val STOP_TIMEOUT_MS = 5000L

data class SearchFilterState(
    val query: String = "",
    val selectedCategory: String? = null,
    val minPriceRub: String = "",
    val maxPriceRub: String = "",
    val sortOption: SortOption = SortOption.RELEVANCE,
    val selectedForCompare: Set<String> = emptySet()
)

class MainViewModel(
    private val database: SmartPriceDatabase,
    private val userRepo: UserRepository,
    private val catalogRepo: CatalogRepository,
    private val storeRegistry: StoreIntegrationRegistry = StoreIntegrationRegistry()
) : ViewModel() {

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _searchFilter = MutableStateFlow(SearchFilterState())
    val searchFilter: StateFlow<SearchFilterState> = _searchFilter.asStateFlow()

    private fun <T> Flow<T>.toUiState(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Error observing $label", error)
                emit(UiState.Error(userFriendlyLocalError(error)))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val profileState: StateFlow<UiState<UserProfile?>> =
        userRepo.observeProfile().toUiState("profile")

    val categoriesState: StateFlow<UiState<List<CategoryItem>>> =
        catalogRepo.observeCategories()
            .map { list -> if (list.isEmpty()) DefaultCategories.all else list.filter { it.active } }
            .toUiState("categories")

    val recommendationsState: StateFlow<UiState<List<RecommendationItem>>> =
        catalogRepo.observeRecommendations()
            .map { list -> list.filter { it.active } }
            .toUiState("recommendations")

    val productsState: StateFlow<UiState<List<ProductItem>>> =
        catalogRepo.observeProducts().toUiState("products")

    val storeIntegrationsState: StateFlow<UiState<List<StoreHealthSnapshot>>> =
        catalogRepo.observeStoreIntegrations()
            .map { records -> storeRegistry.buildSnapshots(records) }
            .toUiState("store_integrations")

    val favoritesState: StateFlow<UiState<List<FavoriteItem>>> =
        userRepo.observeFavorites().toUiState("favorites")

    val searchHistoryState: StateFlow<UiState<List<SearchHistoryEntry>>> =
        userRepo.observeSearchHistory().toUiState("search_history")

    val recentlyViewedState: StateFlow<UiState<List<RecentlyViewedItem>>> =
        userRepo.observeRecentlyViewed().toUiState("recently_viewed")

    val notificationsState: StateFlow<UiState<List<AppNotification>>> =
        userRepo.observeNotifications().toUiState("notifications")

    val unreadNotificationsCount: StateFlow<Int> =
        notificationsState.map { state ->
            (state as? UiState.Success)?.data?.count { !it.read } ?: 0
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 0)

    val isAdmin: StateFlow<Boolean> =
        profileState.map { true }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), true)

    val filteredProducts: StateFlow<List<ProductItem>> =
        combine(productsState, searchFilter) { pState, filter ->
            val all = (pState as? UiState.Success)?.data.orEmpty()
            val q = filter.query.trim().lowercase()
            val minPrice = filter.minPriceRub.filter { it.isDigit() }.toLongOrNull()
            val maxPrice = filter.maxPriceRub.filter { it.isDigit() }.toLongOrNull()

            val filtered = all.filter { item ->
                val matchesCat = filter.selectedCategory.isNullOrBlank() ||
                    item.category.equals(filter.selectedCategory, ignoreCase = true)
                val matchesQuery = q.isEmpty() ||
                    item.title.lowercase().contains(q) ||
                    item.brand.lowercase().contains(q) ||
                    item.model.lowercase().contains(q) ||
                    item.specs.lowercase().contains(q) ||
                    item.category.lowercase().contains(q)
                val price = item.lowestPriceRub
                val matchesMin = minPrice == null || price >= minPrice
                val matchesMax = maxPrice == null || (price in 1..maxPrice)
                matchesCat && matchesQuery && matchesMin && matchesMax
            }

            when (filter.sortOption) {
                SortOption.RELEVANCE -> filtered
                SortOption.PRICE_ASC -> filtered.sortedBy { if (it.lowestPriceRub > 0L) it.lowestPriceRub else Long.MAX_VALUE }
                SortOption.PRICE_DESC -> filtered.sortedByDescending { it.lowestPriceRub }
                SortOption.RATING_DESC -> filtered.sortedByDescending { it.rating }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    init {
        viewModelScope.launch {
            try {
                database.ensureSeedData()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Error seeding local database", e)
                _feedbackMessage.value = userFriendlyLocalError(e)
            }
        }
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun showFeedback(message: String) {
        _feedbackMessage.value = message
    }

    fun updateSearchQuery(query: String) {
        _searchFilter.value = _searchFilter.value.copy(query = query)
    }

    fun selectCategoryFilter(category: String?) {
        _searchFilter.value = _searchFilter.value.copy(selectedCategory = category)
    }

    fun updatePriceRange(minPrice: String, maxPrice: String) {
        _searchFilter.value = _searchFilter.value.copy(
            minPriceRub = minPrice.filter { it.isDigit() },
            maxPriceRub = maxPrice.filter { it.isDigit() }
        )
    }

    fun updateSortOption(option: SortOption) {
        _searchFilter.value = _searchFilter.value.copy(sortOption = option)
    }

    fun resetFilters() {
        _searchFilter.value = SearchFilterState()
    }

    fun toggleCompareSelection(productId: String) {
        val current = _searchFilter.value.selectedForCompare
        val updated = if (productId in current) {
            current - productId
        } else {
            if (current.size >= 4) {
                _feedbackMessage.value = "Можно сравнивать до 4 моделей одновременно."
                current
            } else {
                current + productId
            }
        }
        _searchFilter.value = _searchFilter.value.copy(selectedForCompare = updated)
    }

    fun clearCompareSelection() {
        _searchFilter.value = _searchFilter.value.copy(selectedForCompare = emptySet())
    }

    fun submitSearch(query: String, category: String? = null) {
        val trimmed = query.trim()
        _searchFilter.value = _searchFilter.value.copy(
            query = trimmed,
            selectedCategory = category ?: _searchFilter.value.selectedCategory
        )
        val saveEnabled = (profileState.value as? UiState.Success)?.data?.saveSearchHistory ?: true
        if (trimmed.isNotEmpty() && saveEnabled) {
            viewModelScope.launch {
                userRepo.addSearchHistory(trimmed, category ?: _searchFilter.value.selectedCategory.orEmpty())
            }
        }
    }

    fun deleteSearchHistoryEntry(entryId: String) {
        viewModelScope.launch {
            val res = userRepo.deleteSearchHistoryItem(entryId)
            if (res.isFailure) {
                _feedbackMessage.value = userFriendlyLocalError(res.exceptionOrNull() ?: Exception())
            }
        }
    }

    fun recordProductViewed(product: ProductItem) {
        val best = product.cheapestOffer
        viewModelScope.launch {
            userRepo.recordRecentlyViewed(
                productId = product.id,
                title = product.title,
                brand = product.brand,
                category = product.category,
                storeName = best?.storeName ?: "Нет предложений",
                priceRub = best?.priceRub ?: 0L
            )
        }
    }

    fun toggleFavorite(product: ProductItem, targetPriceRub: Long? = null) {
        val favorites = (favoritesState.value as? UiState.Success)?.data.orEmpty()
        val existing = favorites.firstOrNull { it.productId == product.id }
        val best = product.cheapestOffer
        viewModelScope.launch {
            if (existing != null && targetPriceRub == null) {
                val res = userRepo.removeFavorite(existing.id)
                _feedbackMessage.value = if (res.isSuccess) "Удалено из избранного" else userFriendlyLocalError(res.exceptionOrNull() ?: Exception())
            } else {
                val target = targetPriceRub ?: ((best?.priceRub ?: 0L) * 9 / 10).coerceAtLeast(0L)
                val res = userRepo.saveFavorite(
                    productId = product.id,
                    title = product.title,
                    brand = product.brand,
                    category = product.category,
                    storeName = best?.storeName ?: "Не подключено",
                    trackedPriceRub = best?.priceRub ?: 0L,
                    targetPriceRub = target,
                    productUrl = best?.productUrl,
                    alertEnabled = true
                )
                _feedbackMessage.value = if (res.isSuccess) "Добавлено в избранное и отслеживание цены" else userFriendlyLocalError(res.exceptionOrNull() ?: Exception())
            }
        }
    }

    fun addManualFavorite(
        title: String,
        brand: String,
        category: String,
        storeName: String,
        trackedPriceRub: Long,
        targetPriceRub: Long,
        productUrl: String?
    ) {
        if (title.isBlank()) {
            _feedbackMessage.value = "Введите название товара"
            return
        }
        viewModelScope.launch {
            val id = "manual_${System.currentTimeMillis()}"
            val res = userRepo.saveFavorite(
                productId = id,
                title = title,
                brand = brand,
                category = category,
                storeName = storeName.ifBlank { "Вручную" },
                trackedPriceRub = trackedPriceRub,
                targetPriceRub = targetPriceRub,
                productUrl = productUrl,
                alertEnabled = true
            )
            _feedbackMessage.value = if (res.isSuccess) "Товар добавлен в избранное" else userFriendlyLocalError(res.exceptionOrNull() ?: Exception())
        }
    }

    fun updateFavoriteAlert(item: FavoriteItem, alertEnabled: Boolean, targetPriceRub: Long = item.targetPriceRub) {
        viewModelScope.launch {
            val res = userRepo.saveFavorite(
                productId = item.productId,
                title = item.title,
                brand = item.brand,
                category = item.category,
                storeName = item.storeName,
                trackedPriceRub = item.trackedPriceRub,
                targetPriceRub = targetPriceRub,
                productUrl = item.productUrl,
                alertEnabled = alertEnabled
            )
            if (res.isFailure) {
                _feedbackMessage.value = userFriendlyLocalError(res.exceptionOrNull() ?: Exception())
            }
        }
    }

    fun removeFavorite(favoriteId: String) {
        viewModelScope.launch {
            val res = userRepo.removeFavorite(favoriteId)
            _feedbackMessage.value = if (res.isSuccess) "Удалено из избранного" else userFriendlyLocalError(res.exceptionOrNull() ?: Exception())
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            userRepo.markNotificationRead(id)
        }
    }

    fun deleteNotification(id: String) {
        viewModelScope.launch {
            userRepo.deleteNotification(id)
        }
    }

    fun updateProfileIdentity(displayName: String, email: String) {
        viewModelScope.launch {
            val res = userRepo.updateProfileIdentity(displayName, email)
            _feedbackMessage.value = if (res.isSuccess) "Профиль обновлён" else userFriendlyLocalError(res.exceptionOrNull() ?: Exception())
        }
    }

    fun updateSettings(
        priceDropAlerts: Boolean,
        newOfferAlerts: Boolean,
        recommendationAlerts: Boolean,
        notificationFrequency: String,
        saveSearchHistory: Boolean,
        shareUsageDiagnostics: Boolean
    ) {
        viewModelScope.launch {
            val res = userRepo.updateNotificationAndPrivacySettings(
                priceDropAlerts = priceDropAlerts,
                newOfferAlerts = newOfferAlerts,
                recommendationAlerts = recommendationAlerts,
                notificationFrequency = notificationFrequency,
                saveSearchHistory = saveSearchHistory,
                shareUsageDiagnostics = shareUsageDiagnostics
            )
            _feedbackMessage.value = if (res.isSuccess) "Настройки сохранены" else userFriendlyLocalError(res.exceptionOrNull() ?: Exception())
        }
    }
}
