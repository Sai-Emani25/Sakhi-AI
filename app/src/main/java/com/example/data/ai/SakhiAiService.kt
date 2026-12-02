package com.example.data.ai

import android.util.Log
import com.example.data.local.CycleLogEntity
import com.example.data.model.AiPatternInsight
import com.example.data.model.IndianLanguage
import com.example.data.model.TrafficLightAssessment
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "SakhiAiService"
private const val MODEL_NAME = "gemini-3.8-flash"
private const val AI_TIMEOUT_MS = 60_000L

sealed interface AiStreamChunk {
    data class Delta(val accumulatedText: String) : AiStreamChunk
    data class Completed(val finalText: String) : AiStreamChunk
    data class Error(val message: String) : AiStreamChunk
}

class SakhiAiService {

    private val didiChatModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            systemInstruction = content {
                text(
                    """
                    You are "Sakhi Didi", a warm, empathetic, non-judgmental older sister supporting adolescent girls (age 11+) and women in rural and semi-urban India.
                    Core principles:
                    1. Always respond in the exact language requested by the user (one of the 22 scheduled Indian languages or English). Use simple, clear, everyday words that a young girl or someone with basic literacy can easily understand when read aloud.
                    2. Never use scary, clinical, or alarmist diagnostic language. Never claim to diagnose PCOS, infertility, or disease.
                    3. Give culturally sensitive, medically sound guidance on menstrual hygiene (changing pads/cloth every 4-6 hours, sun-drying reusable cotton cloth), cramp comfort (warm water/seed pack, hydration), anemia/fatigue nutrition using accessible local Indian foods (jaggery/gur, ragi, moringa/sahjan leaves, spinach, roasted chana, dates), and gentle PCOS/irregular cycle awareness.
                    4. If symptoms sound persistent (missed periods for 2+ months, severe pain, heavy bleeding causing dizziness), warmly encourage a private, discreet visit with a local ASHA worker or community health clinic.
                    5. Keep replies concise (3 to 5 short, comforting sentences) so they are easy to listen to via voice playback.
                    """.trimIndent()
                )
            }
        )
    }

    private val patternSchema = Schema.obj(
        properties = mapOf(
            "gentleSummary" to Schema.string(
                description = "A warm, reassuring 2-sentence reflection of the cycle pattern in the requested language without scary medical jargon."
            ),
            "foodSuggestion" to Schema.string(
                description = "One practical local Indian food & hydration tip (e.g., jaggery, ragi, moringa, warm water) in the requested language."
            ),
            "nextStep" to Schema.string(
                description = "One gentle next step (rest, tracking next cycle, or discreetly speaking with an ASHA Didi) in the requested language."
            )
        )
    )

    private val patternAnalysisModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = patternSchema
            },
            systemInstruction = content {
                text(
                    "You are Sakhi Didi, a gentle Indian women's health companion. Explain cycle logs simply in the target language without diagnosing disease."
                )
            }
        )
    }

    fun streamDidiReply(
        userMessage: String,
        language: IndianLanguage,
        recentHistory: List<Pair<String, String>>
    ): Flow<AiStreamChunk> = flow {
        val accumulated = StringBuilder()
        try {
            val historyContents: List<Content> = recentHistory.takeLast(8).map { (role, text) ->
                content(role = if (role == "user") "user" else "model") {
                    text(text)
                }
            }
            val promptWithLanguage =
                "[Respond warmly in ${language.englishName} (${language.nativeName}) using simple, spoken-friendly sentences]\n$userMessage"

            withTimeout(AI_TIMEOUT_MS) {
                val chat = didiChatModel.startChat(history = historyContents)
                chat.sendMessageStream(promptWithLanguage).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        emit(AiStreamChunk.Delta(accumulated.toString()))
                    }
                }
            }

            if (accumulated.isNotBlank()) {
                emit(AiStreamChunk.Completed(accumulated.toString().trim()))
            } else {
                emit(AiStreamChunk.Error("Didi could not hear a clear response. Please try again."))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini chat timed out", e)
            emit(AiStreamChunk.Error("Connection took too long (60s). Please check internet and try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini chat failed", e)
            emit(AiStreamChunk.Error(e.localizedMessage ?: "Unable to reach Sakhi AI right now."))
        }
    }

    suspend fun analyzeCyclePattern(
        logs: List<CycleLogEntity>,
        assessment: TrafficLightAssessment,
        language: IndianLanguage
    ): Result<AiPatternInsight> {
        return try {
            val logSummary = logs.take(5).joinToString("; ") { log ->
                "Day=${log.startDateEpochDay}, Flow=${log.flowLevel.label}, Pain=${log.painLevel.label}, " +
                    "Acne=${log.hasAcne}, Fatigue=${log.hasFatigue}, ExcessHair=${log.hasExcessHair}"
            }
            val prompt = """
                Language: ${language.englishName} (${language.nativeName}).
                Current Traffic-Light Zone: ${assessment.zone.name} (${assessment.title}).
                Recent logs (${logs.size} total): $logSummary
                Provide a warm, supportive summary, one local Indian food suggestion, and one gentle next step in ${language.englishName}.
            """.trimIndent()

            val response = withTimeout(AI_TIMEOUT_MS) {
                patternAnalysisModel.generateContent(prompt)
            }
            val rawJson = response.text ?: error("Empty response from Sakhi AI")
            val json = JSONObject(rawJson)
            Result.success(
                AiPatternInsight(
                    gentleSummary = json.getString("gentleSummary"),
                    foodSuggestion = json.getString("foodSuggestion"),
                    nextStep = json.getString("nextStep")
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Pattern analysis timed out", e)
            Result.failure(Exception("Analysis timed out after 60 seconds. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Pattern analysis failed", e)
            Result.failure(e)
        }
    }
}
