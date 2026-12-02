package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiStreamChunk
import com.example.data.local.ChatMessageEntity
import com.example.data.local.CheckupRequestEntity
import com.example.data.local.CycleLogEntity
import com.example.data.local.FlowLevel
import com.example.data.local.PainLevel
import com.example.data.local.ResourceOrderEntity
import com.example.data.model.AiPatternInsight
import com.example.data.model.IndianLanguage
import com.example.data.model.IndianLanguages
import com.example.data.model.ShgCatalogItem
import com.example.data.model.TrafficLightAssessment
import com.example.data.repository.SakhiRepository
import com.example.data.voice.VoiceAssistantHelper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AiInsightState {
    data object Idle : AiInsightState
    data object Loading : AiInsightState
    data class Success(val insight: AiPatternInsight) : AiInsightState
    data class Error(val message: String) : AiInsightState
}

sealed interface ChatSendState {
    data object Idle : ChatSendState
    data class Streaming(val partialReply: String) : ChatSendState
    data class Error(val message: String) : ChatSendState
}

data class SakhiSettingsState(
    val selectedLanguage: IndianLanguage,
    val firstPeriodGuideDone: Boolean,
    val studyReminderEnabled: Boolean,
    val pinChangeFeedback: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class SakhiViewModel(
    private val repository: SakhiRepository,
    val voiceHelper: VoiceAssistantHelper
) : ViewModel() {

    private val _isGuestMode = MutableStateFlow(false)
    val isGuestMode: StateFlow<Boolean> = _isGuestMode.asStateFlow()

    private val _guestCycleLogs = MutableStateFlow<List<CycleLogEntity>>(emptyList())
    private val _guestMessages = MutableStateFlow<List<ChatMessageEntity>>(emptyList())
    private val _guestCheckupRequests = MutableStateFlow<List<CheckupRequestEntity>>(emptyList())
    private val _guestResourceOrders = MutableStateFlow<List<ResourceOrderEntity>>(emptyList())
    private var nextGuestEntityId = 1L

    val cycleLogs: StateFlow<List<CycleLogEntity>> = _isGuestMode
        .flatMapLatest { guest -> if (guest) _guestCycleLogs else repository.cycleLogs }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val trafficLightAssessment: StateFlow<TrafficLightAssessment> = cycleLogs
        .map { logs -> repository.evaluateTrafficLight(logs) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            repository.evaluateTrafficLight(emptyList())
        )

    val chatMessages: StateFlow<List<ChatMessageEntity>> = _isGuestMode
        .flatMapLatest { guest -> if (guest) _guestMessages else repository.messages }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val checkupRequests: StateFlow<List<CheckupRequestEntity>> = _isGuestMode
        .flatMapLatest { guest -> if (guest) _guestCheckupRequests else repository.checkupRequests }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val resourceOrders: StateFlow<List<ResourceOrderEntity>> = _isGuestMode
        .flatMapLatest { guest -> if (guest) _guestResourceOrders else repository.resourceOrders }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _settings = MutableStateFlow(
        SakhiSettingsState(
            selectedLanguage = IndianLanguages.findByCode(repository.getSelectedLanguageCode()),
            firstPeriodGuideDone = repository.isFirstPeriodGuideCompleted(),
            studyReminderEnabled = repository.isStudyReminderEnabled()
        )
    )
    val settings: StateFlow<SakhiSettingsState> = _settings.asStateFlow()

    private val _chatSendState = MutableStateFlow<ChatSendState>(ChatSendState.Idle)
    val chatSendState: StateFlow<ChatSendState> = _chatSendState.asStateFlow()

    private val _aiInsightState = MutableStateFlow<AiInsightState>(AiInsightState.Idle)
    val aiInsightState: StateFlow<AiInsightState> = _aiInsightState.asStateFlow()

    private val _autoSpeakReply = MutableStateFlow(repository.isAutoSpeakEnabled())
    val autoSpeakReply: StateFlow<Boolean> = _autoSpeakReply.asStateFlow()

    fun enterGuestMode() {
        _isGuestMode.value = true
        _guestCycleLogs.value = emptyList()
        _guestMessages.value = emptyList()
        _guestCheckupRequests.value = emptyList()
        _guestResourceOrders.value = emptyList()
        _aiInsightState.value = AiInsightState.Idle
        _chatSendState.value = ChatSendState.Idle
        _autoSpeakReply.value = true
        _settings.value = SakhiSettingsState(
            selectedLanguage = IndianLanguages.all.first(),
            firstPeriodGuideDone = false,
            studyReminderEnabled = false
        )
    }

    fun exitGuestMode() {
        _guestCycleLogs.value = emptyList()
        _guestMessages.value = emptyList()
        _guestCheckupRequests.value = emptyList()
        _guestResourceOrders.value = emptyList()
        _aiInsightState.value = AiInsightState.Idle
        _chatSendState.value = ChatSendState.Idle
        _isGuestMode.value = false
        _autoSpeakReply.value = repository.isAutoSpeakEnabled()
        _settings.value = SakhiSettingsState(
            selectedLanguage = IndianLanguages.findByCode(repository.getSelectedLanguageCode()),
            firstPeriodGuideDone = repository.isFirstPeriodGuideCompleted(),
            studyReminderEnabled = repository.isStudyReminderEnabled()
        )
    }

    fun toggleAutoSpeakReply() {
        val next = !_autoSpeakReply.value
        _autoSpeakReply.value = next
        if (!_isGuestMode.value) {
            repository.setAutoSpeakEnabled(next)
        }
        if (!next) {
            voiceHelper.stopSpeaking()
        }
    }

    fun selectLanguage(language: IndianLanguage) {
        if (!_isGuestMode.value) {
            repository.setSelectedLanguageCode(language.code)
        }
        _settings.update { it.copy(selectedLanguage = language) }
    }

    fun refreshLanguageFromPreferences() {
        if (_isGuestMode.value) return
        val persistedCode = repository.getSelectedLanguageCode()
        val persistedLanguage = IndianLanguages.findByCode(persistedCode)
        _settings.update {
            if (it.selectedLanguage.code == persistedLanguage.code) {
                it
            } else {
                it.copy(selectedLanguage = persistedLanguage)
            }
        }
    }

    fun markFirstPeriodGuideCompleted() {
        if (!_isGuestMode.value) {
            repository.setFirstPeriodGuideCompleted(true)
        }
        _settings.update { it.copy(firstPeriodGuideDone = true) }
    }

    fun setStudyReminderEnabled(enabled: Boolean) {
        if (!_isGuestMode.value) {
            repository.setStudyReminderEnabled(enabled)
        }
        _settings.update { it.copy(studyReminderEnabled = enabled) }
    }

    fun updateSecretPin(
        currentPin: String,
        newPin: String,
        confirmPin: String = newPin
    ): Boolean {
        if (!repository.verifyPin(currentPin)) {
            _settings.update { it.copy(pinChangeFeedback = "Current PIN does not match.") }
            return false
        }
        if (newPin.length !in 4..8 || newPin.any { !it.isDigit() }) {
            _settings.update { it.copy(pinChangeFeedback = "New PIN must be 4 to 8 digits.") }
            return false
        }
        if (newPin != confirmPin) {
            _settings.update { it.copy(pinChangeFeedback = "New PIN and confirmation do not match.") }
            return false
        }
        val ok = repository.updatePin(newPin)
        _settings.update {
            it.copy(
                pinChangeFeedback = if (ok) {
                    "PIN updated! Use $newPin + '=' on the calculator."
                } else {
                    "Could not save PIN."
                }
            )
        }
        return ok
    }

    fun clearPinFeedback() {
        _settings.update { it.copy(pinChangeFeedback = null) }
    }

    fun speakText(text: String, speakingKey: String? = null) {
        voiceHelper.speak(text, _settings.value.selectedLanguage.code, speakingKey)
    }

    fun stopSpeaking() {
        voiceHelper.stopSpeaking()
    }

    fun logCycleEntry(
        startDateEpochDay: Long,
        endDateEpochDay: Long?,
        flowLevel: FlowLevel,
        painLevel: PainLevel,
        hasAcne: Boolean,
        hasFatigue: Boolean,
        hasExcessHair: Boolean,
        notes: String
    ) {
        viewModelScope.launch {
            val entity = CycleLogEntity(
                id = if (_isGuestMode.value) nextGuestEntityId++ else 0L,
                startDateEpochDay = startDateEpochDay,
                endDateEpochDay = endDateEpochDay,
                flowLevel = flowLevel,
                painLevel = painLevel,
                hasAcne = hasAcne,
                hasFatigue = hasFatigue,
                hasExcessHair = hasExcessHair,
                notes = notes.trim()
            )
            if (_isGuestMode.value) {
                _guestCycleLogs.update { listOf(entity) + it }
            } else {
                repository.addCycleLog(entity)
            }
            _aiInsightState.value = AiInsightState.Idle
        }
    }

    fun deleteCycleLog(id: Long) {
        viewModelScope.launch {
            if (_isGuestMode.value) {
                _guestCycleLogs.update { list -> list.filterNot { it.id == id } }
            } else {
                repository.deleteCycleLog(id)
            }
        }
    }

    fun requestAiPatternInsight() {
        viewModelScope.launch {
            _aiInsightState.value = AiInsightState.Loading
            val logs = cycleLogs.value
            val assessment = trafficLightAssessment.value
            val language = _settings.value.selectedLanguage
            val result = repository.generateAiPatternInsight(logs, assessment, language)
            _aiInsightState.value = result.fold(
                onSuccess = { AiInsightState.Success(it) },
                onFailure = { AiInsightState.Error(it.localizedMessage ?: "Could not analyze pattern right now.") }
            )
        }
    }

    fun sendChatMessage(rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty() || _chatSendState.value is ChatSendState.Streaming) return

        val language = _settings.value.selectedLanguage
        val historySnapshot = chatMessages.value
        val inGuest = _isGuestMode.value

        viewModelScope.launch {
            if (inGuest) {
                val userMsg = ChatMessageEntity(
                    id = nextGuestEntityId++,
                    role = "user",
                    text = text,
                    languageCode = language.code
                )
                _guestMessages.update { it + userMsg }
            } else {
                repository.saveMessage("user", text, language.code)
            }
            _chatSendState.value = ChatSendState.Streaming("")

            repository.streamDidiReply(text, language, historySnapshot).collect { chunk ->
                when (chunk) {
                    is AiStreamChunk.Delta -> {
                        _chatSendState.value = ChatSendState.Streaming(chunk.accumulatedText)
                    }
                    is AiStreamChunk.Completed -> {
                        if (inGuest) {
                            val replyMsg = ChatMessageEntity(
                                id = nextGuestEntityId++,
                                role = "model",
                                text = chunk.finalText,
                                languageCode = language.code
                            )
                            _guestMessages.update { it + replyMsg }
                        } else {
                            repository.saveMessage("model", chunk.finalText, language.code)
                        }
                        _chatSendState.value = ChatSendState.Idle
                        if (_autoSpeakReply.value) {
                            voiceHelper.speak(chunk.finalText, language.code, "latest_reply")
                        }
                    }
                    is AiStreamChunk.Error -> {
                        _chatSendState.value = ChatSendState.Error(chunk.message)
                    }
                }
            }
        }
    }

    fun clearChatError() {
        if (_chatSendState.value is ChatSendState.Error) {
            _chatSendState.value = ChatSendState.Idle
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            if (_isGuestMode.value) {
                _guestMessages.value = emptyList()
            } else {
                repository.clearMessages()
            }
            _chatSendState.value = ChatSendState.Idle
        }
    }

    fun bookAshaCheckup(preferredSlot: String, areaOrVillage: String, concernSummary: String) {
        viewModelScope.launch {
            val request = CheckupRequestEntity(
                id = if (_isGuestMode.value) nextGuestEntityId++ else 0L,
                preferredSlot = preferredSlot.ifBlank { "Morning (10 AM - 12 PM)" },
                disguisedLabel = "Free Community Health / Vaccine Check-up",
                areaOrVillage = areaOrVillage.ifBlank { "Local Anganwadi / Sub-Centre" },
                concernSummary = concernSummary.ifBlank { "Private general & cycle wellness check" }
            )
            if (_isGuestMode.value) {
                _guestCheckupRequests.update { listOf(request) + it }
            } else {
                repository.addCheckupRequest(request)
            }
        }
    }

    fun cancelCheckupRequest(id: Long) {
        viewModelScope.launch {
            if (_isGuestMode.value) {
                _guestCheckupRequests.update { list -> list.filterNot { it.id == id } }
            } else {
                repository.deleteCheckupRequest(id)
            }
        }
    }

    fun placePlainBoxOrder(item: ShgCatalogItem, deliveryPoint: String) {
        viewModelScope.launch {
            val order = ResourceOrderEntity(
                id = if (_isGuestMode.value) nextGuestEntityId++ else 0L,
                itemName = item.name,
                quantity = 1,
                shgCenter = item.shgSource,
                disguisedPackageLabel = item.disguisedLabel,
                deliveryPoint = deliveryPoint.ifBlank { "Nearest Didi SHG Counter / Anganwadi" }
            )
            if (_isGuestMode.value) {
                _guestResourceOrders.update { listOf(order) + it }
            } else {
                repository.addResourceOrder(order)
            }
        }
    }

    fun cancelResourceOrder(id: Long) {
        viewModelScope.launch {
            if (_isGuestMode.value) {
                _guestResourceOrders.update { list -> list.filterNot { it.id == id } }
            } else {
                repository.deleteResourceOrder(id)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceHelper.release()
    }

    class Factory(
        private val repository: SakhiRepository,
        private val voiceHelper: VoiceAssistantHelper
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SakhiViewModel(repository, voiceHelper) as T
        }
    }
}
