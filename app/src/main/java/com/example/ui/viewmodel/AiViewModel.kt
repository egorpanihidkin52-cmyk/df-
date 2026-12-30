package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.userFriendlyLocalError
import com.example.data.model.ChatMessage
import com.example.data.model.ProductItem
import com.example.data.model.ReviewAnalysisRecord
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.repository.AiRepository
import com.example.data.repository.CatalogRepository
import com.example.data.repository.UserRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "AiViewModel"

sealed interface AiStreamState {
    data object Idle : AiStreamState
    data object Loading : AiStreamState
    data class Streaming(val text: String) : AiStreamState
    data class Error(val message: String) : AiStreamState
}

sealed interface ReviewAnalysisState {
    data object Idle : ReviewAnalysisState
    data object Loading : ReviewAnalysisState
    data class Success(val record: ReviewAnalysisRecord) : ReviewAnalysisState
    data class Error(val message: String) : ReviewAnalysisState
}

class AiViewModel(
    private val aiRepo: AiRepository,
    private val userRepo: UserRepository,
    private val catalogRepo: CatalogRepository
) : ViewModel() {

    val chatHistoryState: StateFlow<UiState<List<ChatMessage>>> =
        userRepo.observeChatMessages()
            .map<List<ChatMessage>, UiState<List<ChatMessage>>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(UiState.Error(userFriendlyLocalError(error)))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val savedReviewsState: StateFlow<UiState<List<ReviewAnalysisRecord>>> =
        userRepo.observeReviewAnalyses()
            .map<List<ReviewAnalysisRecord>, UiState<List<ReviewAnalysisRecord>>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(UiState.Error(userFriendlyLocalError(error)))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _streamState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val streamState: StateFlow<AiStreamState> = _streamState.asStateFlow()

    private val _reviewState = MutableStateFlow<ReviewAnalysisState>(ReviewAnalysisState.Idle)
    val reviewState: StateFlow<ReviewAnalysisState> = _reviewState.asStateFlow()

    fun sendChatMessage(prompt: String, catalogContext: List<ProductItem>) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty()) return
        if (_streamState.value is AiStreamState.Loading || _streamState.value is AiStreamState.Streaming) return

        val history = (chatHistoryState.value as? UiState.Success)?.data.orEmpty()
        viewModelScope.launch {
            _streamState.value = AiStreamState.Loading
            userRepo.saveChatMessage("user", trimmed)
            try {
                val reply = aiRepo.streamChatReply(
                    historyMessages = history,
                    userPrompt = trimmed,
                    catalogContext = catalogContext,
                    onChunk = { accumulated ->
                        if (accumulated.isNotBlank()) {
                            _streamState.value = AiStreamState.Streaming(accumulated)
                        }
                    }
                )
                if (reply.isNotBlank()) {
                    userRepo.saveChatMessage("ai", reply)
                    _streamState.value = AiStreamState.Idle
                } else {
                    _streamState.value = AiStreamState.Error("SmartPrice AI вернул пустой ответ.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI chat timed out", e)
                val msg = "Превышено время ожидания ответа AI. Попробуйте повторить запрос."
                _streamState.value = AiStreamState.Error(msg)
                catalogRepo.logServerEvent("warning", "ai_chat", e.message ?: "timeout")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI chat failed", e)
                val msg = mapAiError(e)
                _streamState.value = AiStreamState.Error(msg)
                catalogRepo.logServerEvent("error", "ai_chat", e.localizedMessage ?: "AI error")
            }
        }
    }

    fun dismissChatError() {
        _streamState.value = AiStreamState.Idle
    }

    fun clearHistory() {
        viewModelScope.launch {
            userRepo.clearChatHistory()
        }
    }

    fun analyzeReviews(
        productTitle: String,
        sourceName: String,
        rawReviewsText: String
    ) {
        val cleanTitle = productTitle.trim()
        val cleanReviews = rawReviewsText.trim()
        if (cleanTitle.isEmpty()) {
            _reviewState.value = ReviewAnalysisState.Error("Укажите название товара.")
            return
        }
        if (cleanReviews.length < 15) {
            _reviewState.value = ReviewAnalysisState.Error("Вставьте реальные отзывы покупателей (минимум 15 символов) для честного анализа.")
            return
        }

        viewModelScope.launch {
            _reviewState.value = ReviewAnalysisState.Loading
            try {
                val result = aiRepo.analyzeReviews(
                    productTitle = cleanTitle,
                    sourceName = sourceName.trim(),
                    rawReviewsText = cleanReviews
                )
                val record = ReviewAnalysisRecord(
                    userId = UserProfile.LOCAL_USER_ID,
                    productTitle = cleanTitle,
                    sourceName = sourceName.trim().ifBlank { "Пользовательский ввод" },
                    sourceReliability = result.sourceReliability,
                    reviewsCount = result.reviewsCount.toLong(),
                    overallRating = result.overallRating,
                    rawReviewsText = cleanReviews,
                    aiSummary = result.summary,
                    pros = result.pros,
                    cons = result.cons,
                    verdict = result.verdict,
                    createdAt = System.currentTimeMillis()
                )
                userRepo.saveReviewAnalysis(record)
                _reviewState.value = ReviewAnalysisState.Success(record)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Review analysis timed out", e)
                _reviewState.value = ReviewAnalysisState.Error("Время ожидания анализа истекло. Попробуйте ещё раз.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Review analysis failed", e)
                _reviewState.value = ReviewAnalysisState.Error(mapAiError(e))
                catalogRepo.logServerEvent("error", "review_analysis", e.localizedMessage ?: "error")
            }
        }
    }

    fun deleteSavedReview(analysisId: String) {
        viewModelScope.launch {
            userRepo.deleteReviewAnalysis(analysisId)
        }
    }

    fun resetReviewState() {
        _reviewState.value = ReviewAnalysisState.Idle
    }

    private fun mapAiError(e: Exception): String {
        val raw = e.localizedMessage.orEmpty()
        val lower = raw.lowercase()
        return when {
            "app check" in lower || "403" in lower ->
                "Ошибка проверки безопасности Firebase App Check (403). Убедитесь, что проект корректно подключён."
            "429" in lower || "quota" in lower ->
                "Превышена квота AI-запросов. Попробуйте повторить через минуту."
            "unable to resolve host" in lower || "network" in lower ->
                "Нет подключения к интернету. SmartPrice AI требует доступ к сети."
            raw.isNotBlank() -> "Ошибка SmartPrice AI: $raw"
            else -> "Не удалось получить ответ от SmartPrice AI."
        }
    }
}
