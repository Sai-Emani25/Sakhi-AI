package com.example.data.repository

import com.example.data.ai.AiStreamChunk
import com.example.data.ai.SakhiAiService
import com.example.data.local.ChatMessageEntity
import com.example.data.local.CheckupRequestEntity
import com.example.data.local.CycleLogEntity
import com.example.data.local.FlowLevel
import com.example.data.local.PainLevel
import com.example.data.local.ResourceOrderEntity
import com.example.data.local.SakhiDao
import com.example.data.model.AiPatternInsight
import com.example.data.model.IndianLanguage
import com.example.data.model.TrafficLightAssessment
import com.example.data.model.TrafficLightZone
import com.example.security.VaultSecurityManager
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import kotlin.math.abs

class SakhiRepository(
    private val dao: SakhiDao,
    private val securityManager: VaultSecurityManager,
    private val aiService: SakhiAiService
) {
    val cycleLogs: Flow<List<CycleLogEntity>> = dao.observeCycleLogs()
    val messages: Flow<List<ChatMessageEntity>> = dao.observeMessages()
    val checkupRequests: Flow<List<CheckupRequestEntity>> = dao.observeCheckupRequests()
    val resourceOrders: Flow<List<ResourceOrderEntity>> = dao.observeResourceOrders()

    fun getSelectedLanguageCode(): String = securityManager.getSelectedLanguageCode()
    fun setSelectedLanguageCode(code: String) = securityManager.setSelectedLanguageCode(code)

    fun isFirstPeriodGuideCompleted(): Boolean = securityManager.isFirstPeriodGuideCompleted()
    fun setFirstPeriodGuideCompleted(done: Boolean) = securityManager.setFirstPeriodGuideCompleted(done)

    fun isStudyReminderEnabled(): Boolean = securityManager.isStudyReminderEnabled()
    fun setStudyReminderEnabled(enabled: Boolean) = securityManager.setStudyReminderEnabled(enabled)

    fun isAutoSpeakEnabled(): Boolean = securityManager.isAutoSpeakEnabled()
    fun setAutoSpeakEnabled(enabled: Boolean) = securityManager.setAutoSpeakEnabled(enabled)

    fun verifyPin(pin: String): Boolean = securityManager.verifyPin(pin)
    fun updatePin(newPin: String): Boolean = securityManager.setPin(newPin)

    suspend fun addCycleLog(log: CycleLogEntity) = dao.insertCycleLog(log)
    suspend fun deleteCycleLog(id: Long) = dao.deleteCycleLog(id)

    suspend fun saveMessage(role: String, text: String, languageCode: String) {
        dao.insertMessage(
            ChatMessageEntity(
                role = role,
                text = text,
                languageCode = languageCode
            )
        )
    }

    suspend fun clearMessages() = dao.clearMessages()

    suspend fun addCheckupRequest(request: CheckupRequestEntity) = dao.insertCheckupRequest(request)
    suspend fun deleteCheckupRequest(id: Long) = dao.deleteCheckupRequest(id)

    suspend fun addResourceOrder(order: ResourceOrderEntity) = dao.insertResourceOrder(order)
    suspend fun deleteResourceOrder(id: Long) = dao.deleteResourceOrder(id)

    fun streamDidiReply(
        userMessage: String,
        language: IndianLanguage,
        history: List<ChatMessageEntity>
    ): Flow<AiStreamChunk> {
        val pairs = history.map { it.role to it.text }
        return aiService.streamDidiReply(userMessage, language, pairs)
    }

    suspend fun generateAiPatternInsight(
        logs: List<CycleLogEntity>,
        assessment: TrafficLightAssessment,
        language: IndianLanguage
    ): Result<AiPatternInsight> = aiService.analyzeCyclePattern(logs, assessment, language)

    fun evaluateTrafficLight(logs: List<CycleLogEntity>): TrafficLightAssessment {
        if (logs.isEmpty()) {
            return TrafficLightAssessment(
                zone = TrafficLightZone.GREEN,
                title = "Ready to Track Gently",
                summary = "Log your period days and how your body feels using the simple icons below. Everything stays locked inside this phone.",
                dietAndCareTips = listOf(
                    "Drink clean water and warm jeera or tulsi water daily.",
                    "Include iron-rich jaggery (gur), ragi, and green leafy vegetables."
                ),
                shouldRecommendCheckup = false
            )
        }

        val sorted = logs.sortedByDescending { it.startDateEpochDay }
        val latest = sorted.first()
        val todayEpoch = LocalDate.now().toEpochDay()
        val daysSinceLatest = abs(todayEpoch - latest.startDateEpochDay)

        val cycleGaps = sorted.zipWithNext { newer, older ->
            newer.startDateEpochDay - older.startDateEpochDay
        }.filter { it > 0 }

        val hasVeryLongGap = cycleGaps.any { it > 45 } || (sorted.size >= 2 && daysSinceLatest > 48)
        val hasMildGapIrregularity = cycleGaps.any { it < 21 || it in 36..45 } || (daysSinceLatest in 38..48)

        val pcosFlagCount = listOf(
            latest.hasAcne,
            latest.hasFatigue,
            latest.hasExcessHair,
            latest.flowLevel == FlowLevel.HEAVY
        ).count { it }

        val severePainCount = sorted.take(3).count { it.painLevel == PainLevel.SEVERE }

        return when {
            hasVeryLongGap || severePainCount >= 2 || (pcosFlagCount >= 3 && (hasMildGapIrregularity || latest.painLevel == PainLevel.SEVERE)) -> {
                TrafficLightAssessment(
                    zone = TrafficLightZone.RED,
                    title = "Gentle Check-up Recommended",
                    summary = "Your recent logs show missed or delayed cycles, strong pain, or several fatigue and hormone signals. A quiet check-up with an ASHA Didi or clinic doctor can give you safe peace of mind.",
                    dietAndCareTips = listOf(
                        "Book a disguised 'Routine Community Health Check-up' in the Care tab.",
                        "Eat iron & calcium foods: ragi, moringa leaves, soaked black chana, and dates.",
                        "Use a warm compress for pain and rest when flow feels heavy."
                    ),
                    shouldRecommendCheckup = true
                )
            }
            hasMildGapIrregularity || pcosFlagCount >= 2 || latest.painLevel == PainLevel.SEVERE || latest.hasFatigue -> {
                TrafficLightAssessment(
                    zone = TrafficLightZone.YELLOW,
                    title = "Extra Self-Care & Diet Support",
                    summary = "Your body may be asking for extra nourishment or rest—mild irregularity, tiredness, or cramps are common, especially while growing.",
                    dietAndCareTips = listOf(
                        "Take a spoon of jaggery (gur) with roasted chana or sesame (til) daily for iron.",
                        "Add moringa (sahjan) leaves or palak to dal and eat whole ragi or bajra roti.",
                        "Place a warm seed pack on your belly and avoid skipping morning meals."
                    ),
                    shouldRecommendCheckup = false
                )
            }
            else -> {
                TrafficLightAssessment(
                    zone = TrafficLightZone.GREEN,
                    title = "Balanced & Regular Rhythm",
                    summary = "Your logged cycle and symptoms look steady and balanced. Keep caring for your energy, hygiene, and hydration.",
                    dietAndCareTips = listOf(
                        "Change pads or clean sun-dried cotton cloth every 4 to 6 hours.",
                        "Keep up daily walks, clean water, and seasonal fruits or greens."
                    ),
                    shouldRecommendCheckup = false
                )
            }
        }
    }
}
