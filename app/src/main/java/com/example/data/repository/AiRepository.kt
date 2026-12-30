package com.example.data.repository

import android.util.Log
import com.example.data.model.ChatMessage
import com.example.data.model.ProductItem
import com.example.data.model.StructuredReviewResult
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "SmartPriceAI"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

private const val CHAT_SYSTEM_INSTRUCTION = """
Ты — SmartPrice AI, интеллектуальный помощник покупателя в приложении SmartPrice by EF.
Отвечай всегда на русском языке, чётко, структурированно и по делу.

КРИТИЧЕСКИЕ ПРАВИЛА ЧЕСТНОСТИ:
1. НИКОГДА не выдумывай актуальные цены в конкретных магазинах (DNS, Эльдорадо, М.Видео, Ozon, Wildberries, Яндекс Маркет), если они не переданы тебе в контексте каталога.
2. НИКОГДА не выдумывай отзывы покупателей, число отзывов или результаты их анализа.
3. Если в контексте каталога есть проверенные товары и цены — опирайся на них. Если каталог пуст или магазин не подключён — честно предупреди пользователя («актуальные цены магазинов необходимо проверять после подключения партнёрских интеграций»).
4. При подборе под бюджет сравнивай реальные классы характеристик, сильные и слабые стороны, на что обратить внимание перед покупкой и критерии выбора.
5. Чётко отделяй факты от общих рекомендаций AI.
"""

class AiRepository {
    private val reviewSchema = Schema.obj(
        properties = mapOf(
            "overallRating" to Schema.double(description = "Средняя оценка от 0.0 до 5.0 строго по предоставленным отзывам"),
            "reviewsCount" to Schema.integer(description = "Количество фактически обработанных отзывов в тексте"),
            "sourceReliability" to Schema.string(description = "Краткая оценка надёжности источника на русском языке"),
            "summary" to Schema.string(description = "Общий вывод AI строго на основе переданных отзывов"),
            "pros" to Schema.array(
                items = Schema.string(),
                description = "Часто встречающиеся плюсы из отзывов (до 8 пунктов)"
            ),
            "cons" to Schema.array(
                items = Schema.string(),
                description = "Часто встречающиеся минусы из отзывов (до 8 пунктов)"
            ),
            "verdict" to Schema.string(description = "Итоговая рекомендация AI кому подходит товар")
        )
    )

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content { text(CHAT_SYSTEM_INSTRUCTION) },
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private fun createReviewModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content {
                text(
                    "Ты анализируешь ТОЛЬКО реально предоставленные пользователем отзывы покупателей на русском языке. " +
                        "Не выдумывай несуществующие отзывы, оценки или недостатки. Верни строго JSON по схеме."
                )
            },
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = reviewSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryChatModel by lazy {
        createChatModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }
    private val fallbackChatModel by lazy {
        createChatModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }
    private val primaryReviewModel by lazy {
        createReviewModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }
    private val fallbackReviewModel by lazy {
        createReviewModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamChatReply(
        historyMessages: List<ChatMessage>,
        userPrompt: String,
        catalogContext: List<ProductItem>,
        onChunk: (String) -> Unit
    ): String {
        val historyContent: List<Content> = historyMessages.takeLast(14).map { msg ->
            content(if (msg.sender == "ai") "model" else "user") {
                text(msg.text)
            }
        }
        val catalogSummary = if (catalogContext.isEmpty()) {
            "Контекст проверенного каталога SmartPrice by EF: пока пуст (API магазинов DNS, Эльдорадо, М.Видео, Ozon, Wildberries, Яндекс Маркет не подключены)."
        } else {
            buildString {
                appendLine("Проверенные товары из каталога SmartPrice by EF:")
                catalogContext.take(15).forEach { p ->
                    val offersStr = p.offers.joinToString("; ") { "${it.storeName}: ${it.priceRub} ₽" }
                    appendLine("- ${p.title} (${p.brand} ${p.model}), категория: ${p.category}, рейтинг: ${p.rating}, отзывы: ${p.reviewsCount}, характеристики: ${p.specs.take(200)}, предложения: ${offersStr.ifBlank { "нет проверенных цен" }}")
                }
            }
        }
        val enrichedPrompt = "$catalogSummary\n\nЗапрос пользователя:\n$userPrompt"

        return runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val chat = model.startChat(history = historyContent)
            val accumulated = StringBuilder()
            chat.sendMessageStream(enrichedPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun analyzeReviews(
        productTitle: String,
        sourceName: String,
        rawReviewsText: String
    ): StructuredReviewResult {
        val prompt = """
            Товар: $productTitle
            Источник отзывов: ${sourceName.ifBlank { "Не указан пользователем" }}

            Ниже приведены реальные отзывы покупателей (анализируй строго их содержание, не добавляй факты извне):
            $rawReviewsText
        """.trimIndent()

        val jsonString = runWithFallback(primaryReviewModel, fallbackReviewModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI вернул пустой результат анализа.")
        }

        val json = JSONObject(jsonString)
        val prosArray = json.optJSONArray("pros")
        val consArray = json.optJSONArray("cons")
        val pros = mutableListOf<String>()
        if (prosArray != null) {
            for (i in 0 until prosArray.length()) {
                val item = prosArray.optString(i).trim()
                if (item.isNotEmpty()) pros.add(item)
            }
        }
        val cons = mutableListOf<String>()
        if (consArray != null) {
            for (i in 0 until consArray.length()) {
                val item = consArray.optString(i).trim()
                if (item.isNotEmpty()) cons.add(item)
            }
        }

        return StructuredReviewResult(
            overallRating = json.optDouble("overallRating", 0.0).coerceIn(0.0, 5.0),
            reviewsCount = json.optInt("reviewsCount", 1).coerceAtLeast(0),
            sourceReliability = json.optString("sourceReliability", "Требуется проверка источника"),
            summary = json.optString("summary", ""),
            pros = pros,
            cons = cons,
            verdict = json.optString("verdict", "")
        )
    }
}
