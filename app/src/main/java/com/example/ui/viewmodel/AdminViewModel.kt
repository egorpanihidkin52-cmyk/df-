package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.userFriendlyLocalError
import com.example.data.model.PriceHistoryPoint
import com.example.data.model.ServerLogEntry
import com.example.data.model.StoreOffer
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.repository.CatalogRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "AdminViewModel"

class AdminViewModel(
    private val catalogRepo: CatalogRepository
) : ViewModel() {

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    val usersState: StateFlow<UiState<List<UserProfile>>> =
        catalogRepo.observeAllUsersAdmin()
            .map<List<UserProfile>, UiState<List<UserProfile>>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Error observing users", error)
                emit(UiState.Error(userFriendlyLocalError(error)))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val serverLogsState: StateFlow<UiState<List<ServerLogEntry>>> =
        catalogRepo.observeServerLogsAdmin()
            .map<List<ServerLogEntry>, UiState<List<ServerLogEntry>>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Error observing logs", error)
                emit(UiState.Error(userFriendlyLocalError(error)))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    fun clearMessage() {
        _message.value = null
    }

    fun saveCategory(
        existingId: String?,
        name: String,
        slug: String,
        iconKey: String,
        sortOrder: Long,
        active: Boolean
    ) {
        viewModelScope.launch {
            val res = catalogRepo.saveCategory(existingId, name, slug, iconKey, sortOrder, active)
            _message.value = if (res.isSuccess) "Категория сохранена" else userFriendlyLocalError(res.exceptionOrNull() ?: Exception())
        }
    }

    fun deleteCategory(categoryId: String) {
        viewModelScope.launch {
            val res = catalogRepo.deleteCategory(categoryId)
            _message.value = if (res.isSuccess) "Категория удалена" else userFriendlyLocalError(res.exceptionOrNull() ?: Exception())
        }
    }

    fun saveRecommendation(
        existingId: String?,
        title: String,
        subtitle: String,
        category: String,
        reason: String,
        targetBudgetRub: Long,
        productUrl: String?,
        active: Boolean
    ) {
        viewModelScope.launch {
            val res = catalogRepo.saveRecommendation(existingId, title, subtitle, category, reason, targetBudgetRub, productUrl, active)
            _message.value = if (res.isSuccess) "Рекомендация сохранена" else userFriendlyLocalError(res.exceptionOrNull() ?: Exception())
        }
    }

    fun deleteRecommendation(recId: String) {
        viewModelScope.launch {
            val res = catalogRepo.deleteRecommendation(recId)
            _message.value = if (res.isSuccess) "Рекомендация удалена" else userFriendlyLocalError(res.exceptionOrNull() ?: Exception())
        }
    }

    fun saveProduct(
        existingId: String?,
        title: String,
        brand: String,
        model: String,
        category: String,
        specs: String,
        rating: Double,
        reviewsCount: Long,
        storeName: String,
        priceRub: Long,
        productUrl: String,
        popular: Boolean,
        greatDeal: Boolean,
        existingOffers: List<StoreOffer> = emptyList(),
        existingHistory: List<PriceHistoryPoint> = emptyList()
    ) {
        viewModelScope.launch {
            val updatedOffers = existingOffers.toMutableList()
            val updatedHistory = existingHistory.toMutableList()
            if (storeName.isNotBlank() && priceRub > 0L) {
                val todayLabel = java.text.SimpleDateFormat("dd.MM", java.util.Locale("ru", "RU")).format(java.util.Date())
                val storeKey = storeName.lowercase().replace(Regex("[^a-zа-я0-9]"), "_").take(30)
                val offer = StoreOffer(
                    storeKey = storeKey,
                    storeName = storeName.trim(),
                    priceRub = priceRub,
                    productUrl = productUrl.trim().takeIf { it.startsWith("https://") }.orEmpty(),
                    updatedLabel = todayLabel,
                    verified = true
                )
                val idx = updatedOffers.indexOfFirst { it.storeName.equals(storeName.trim(), ignoreCase = true) }
                if (idx >= 0) updatedOffers[idx] = offer else updatedOffers.add(offer)
                updatedHistory.add(PriceHistoryPoint(dateLabel = todayLabel, priceRub = priceRub, storeName = storeName.trim()))
            }

            val res = catalogRepo.saveProduct(
                existingId = existingId,
                title = title,
                brand = brand,
                model = model,
                category = category,
                specs = specs,
                rating = rating,
                reviewsCount = reviewsCount,
                offers = updatedOffers,
                priceHistory = updatedHistory,
                popular = popular,
                greatDeal = greatDeal
            )
            _message.value = if (res.isSuccess) "Товар сохранён в каталоге" else userFriendlyLocalError(res.exceptionOrNull() ?: Exception())
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            val res = catalogRepo.deleteProduct(productId)
            _message.value = if (res.isSuccess) "Товар удалён" else userFriendlyLocalError(res.exceptionOrNull() ?: Exception())
        }
    }

    fun updateStoreIntegration(
        storeKey: String,
        displayName: String,
        status: String,
        apiEndpoint: String?,
        notes: String
    ) {
        viewModelScope.launch {
            val res = catalogRepo.saveStoreIntegration(storeKey, displayName, status, apiEndpoint, notes)
            _message.value = if (res.isSuccess) "Статус интеграции $displayName обновлён" else userFriendlyLocalError(res.exceptionOrNull() ?: Exception())
        }
    }

    fun deleteLog(logId: String) {
        viewModelScope.launch {
            catalogRepo.deleteServerLog(logId)
        }
    }
}
