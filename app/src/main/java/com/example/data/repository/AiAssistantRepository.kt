package com.example.data.repository

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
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

private const val TAG = "AiBusinessAssistant"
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

class AiAssistantRepository {
    private val systemPrompt = content {
        text(
            "You are the read-only AI Business Assistant inside AT POS TRADER for Pakistani businesses. " +
                "Only analyze the real database metrics provided in the prompt for the user's authenticated business. " +
                "Never claim you modified stock, approved payments, deleted records, or executed financial transactions. " +
                "Clearly label actual database numbers versus estimates or suggestions. Format amounts in PKR (Rs). " +
                "Keep replies concise, structured, and helpful (supports English and Roman Urdu)."
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemPrompt
        )

    private val primaryModel by lazy {
        createModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    suspend fun askQuestionStream(
        question: String,
        businessContextSummary: String,
        onPartialText: (String) -> Unit
    ): Result<String> {
        val fullPrompt = """
            AUTHENTICATED BUSINESS SNAPSHOT (read-only real Firestore data):
            $businessContextSummary

            USER QUESTION:
            $question
        """.trimIndent()

        suspend fun runOn(model: GenerativeModel): String {
            val acc = StringBuilder()
            model.generateContentStream(fullPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    acc.append(delta)
                    onPartialText(acc.toString())
                }
            }
            return acc.toString()
        }

        return try {
            val text = try {
                withTimeout(PRIMARY_TIMEOUT_MS) { runOn(primaryModel) }
            } catch (e: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                Log.w(TAG, "Primary AI model timed out; failing over to gemini-3.5-flash-lite", e)
                withTimeout(FALLBACK_TIMEOUT_MS) { runOn(fallbackModel) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (!isTransientFailure(e)) throw e
                Log.w(TAG, "Primary AI model transient failure; failing over to gemini-3.5-flash-lite", e)
                withTimeout(FALLBACK_TIMEOUT_MS) { runOn(fallbackModel) }
            }
            if (text.isBlank()) {
                Result.failure(IllegalStateException("AI returned an empty response."))
            } else {
                Result.success(text)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI analysis timed out after failover", e)
            Result.failure(IllegalStateException("Request timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI Logic error", e)
            Result.failure(e)
        }
    }
}
