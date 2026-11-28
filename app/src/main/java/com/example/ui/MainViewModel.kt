package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ai.WhatsAppMessageAiRepository
import com.example.data.local.MessageRepository
import com.example.data.local.SavedMessageEntity
import com.example.model.GeneratedOption
import com.example.model.GenerationUiState
import com.example.model.MessageCategory
import com.example.model.MessageLanguage
import com.example.model.MessageLength
import com.example.model.MessageTone
import com.example.model.TemplateItem
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StudioFormState(
    val category: MessageCategory = MessageCategory.LIBRE,
    val tone: MessageTone = MessageTone.CERCANO,
    val length: MessageLength = MessageLength.MEDIO,
    val language: MessageLanguage = MessageLanguage.ESPANOL,
    val recipient: String = "",
    val situationPrompt: String = "",
    val receivedMessage: String = "",
    val includeEmojis: Boolean = true,
    val useWhatsAppFormatting: Boolean = true,
    val validationError: String? = null
)

class MainViewModel(
    private val aiRepository: WhatsAppMessageAiRepository,
    private val messageRepository: MessageRepository
) : ViewModel() {

    private val _formState = MutableStateFlow(StudioFormState())
    val formState: StateFlow<StudioFormState> = _formState.asStateFlow()

    private val _generationState = MutableStateFlow<GenerationUiState>(GenerationUiState.Idle)
    val generationState: StateFlow<GenerationUiState> = _generationState.asStateFlow()

    private val _refiningOptionId = MutableStateFlow<String?>(null)
    val refiningOptionId: StateFlow<String?> = _refiningOptionId.asStateFlow()

    private val _refineError = MutableStateFlow<String?>(null)
    val refineError: StateFlow<String?> = _refineError.asStateFlow()

    val savedMessages: StateFlow<List<SavedMessageEntity>> = messageRepository.allMessages
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val favoriteContents: StateFlow<Set<String>> = savedMessages
        .map { list -> list.filter { it.isFavorite }.map { it.content }.toSet() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptySet()
        )

    fun selectCategory(category: MessageCategory) {
        _formState.update { it.copy(category = category, validationError = null) }
    }

    fun selectTone(tone: MessageTone) {
        _formState.update { it.copy(tone = tone) }
    }

    fun selectLength(length: MessageLength) {
        _formState.update { it.copy(length = length) }
    }

    fun selectLanguage(language: MessageLanguage) {
        _formState.update { it.copy(language = language) }
    }

    fun updateRecipient(value: String) {
        _formState.update { it.copy(recipient = value) }
    }

    fun updateSituationPrompt(value: String) {
        _formState.update { it.copy(situationPrompt = value, validationError = null) }
    }

    fun updateReceivedMessage(value: String) {
        _formState.update { it.copy(receivedMessage = value, validationError = null) }
    }

    fun toggleEmojis() {
        _formState.update { it.copy(includeEmojis = !it.includeEmojis) }
    }

    fun toggleWhatsAppFormatting() {
        _formState.update { it.copy(useWhatsAppFormatting = !it.useWhatsAppFormatting) }
    }

    fun applyQuickStarter(starter: String) {
        _formState.update { it.copy(situationPrompt = starter, validationError = null) }
    }

    fun applyTemplate(template: TemplateItem) {
        _formState.update {
            it.copy(
                category = template.category,
                tone = template.tone,
                situationPrompt = template.promptHint,
                validationError = null
            )
        }
    }

    fun clearInputs() {
        _formState.update {
            it.copy(
                recipient = "",
                situationPrompt = "",
                receivedMessage = "",
                validationError = null
            )
        }
    }

    fun dismissRefineError() {
        _refineError.value = null
    }

    fun generateMessages() {
        val current = _formState.value
        val promptText = current.situationPrompt.trim()
        val receivedText = current.receivedMessage.trim()

        if (promptText.isEmpty() && !(current.category == MessageCategory.RESPONDER && receivedText.isNotEmpty())) {
            _formState.update {
                it.copy(validationError = "Escribe brevemente qué quieres comunicar para generar el mensaje.")
            }
            return
        }

        val effectivePrompt = promptText.ifEmpty {
            "Genera una respuesta natural y acertada para el mensaje recibido."
        }

        viewModelScope.launch {
            _generationState.value = GenerationUiState.Loading
            _refineError.value = null
            try {
                val options = aiRepository.generateMessages(
                    category = current.category,
                    tone = current.tone,
                    length = current.length,
                    language = current.language,
                    recipient = current.recipient.trim(),
                    situation = effectivePrompt,
                    receivedMessage = receivedText,
                    includeEmojis = current.includeEmojis,
                    useWhatsAppFormatting = current.useWhatsAppFormatting
                )
                _generationState.value = GenerationUiState.Success(options)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _generationState.value = GenerationUiState.Error(
                    e.localizedMessage ?: "No se pudieron generar los mensajes."
                )
            }
        }
    }

    fun refineOption(option: GeneratedOption, instruction: String) {
        if (_refiningOptionId.value != null) return
        val currentLanguage = _formState.value.language

        viewModelScope.launch {
            _refiningOptionId.value = option.id
            _refineError.value = null
            try {
                val updated = aiRepository.refineMessage(
                    original = option,
                    instruction = instruction,
                    language = currentLanguage
                )
                val currentState = _generationState.value
                if (currentState is GenerationUiState.Success) {
                    val newList = currentState.options.map { existing ->
                        if (existing.id == option.id) updated else existing
                    }
                    _generationState.value = GenerationUiState.Success(newList)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _refineError.value = e.localizedMessage ?: "No se pudo ajustar el mensaje."
            } finally {
                _refiningOptionId.value = null
            }
        }
    }

    fun toggleFavoriteForOption(option: GeneratedOption): Boolean {
        val currentlyFavorite = favoriteContents.value.contains(option.text)
        viewModelScope.launch {
            val existing = savedMessages.value.find { it.content == option.text }
            if (existing != null) {
                messageRepository.setFavorite(existing.id, !currentlyFavorite)
            } else {
                messageRepository.saveMessage(
                    title = option.label,
                    content = option.text,
                    categoryLabel = option.category.label,
                    toneLabel = option.tone.label,
                    isFavorite = true
                )
            }
        }
        return !currentlyFavorite
    }

    fun recordMessageUsed(
        title: String,
        content: String,
        categoryLabel: String,
        toneLabel: String
    ) {
        viewModelScope.launch {
            val existing = savedMessages.value.find { it.content == content }
            if (existing == null) {
                messageRepository.saveMessage(
                    title = title,
                    content = content,
                    categoryLabel = categoryLabel,
                    toneLabel = toneLabel,
                    isFavorite = false
                )
            }
        }
    }

    fun toggleFavorite(entity: SavedMessageEntity) {
        viewModelScope.launch {
            messageRepository.setFavorite(entity.id, !entity.isFavorite)
        }
    }

    fun deleteSavedMessage(entity: SavedMessageEntity) {
        viewModelScope.launch {
            messageRepository.deleteMessage(entity.id)
        }
    }
}

class MainViewModelFactory(
    private val aiRepository: WhatsAppMessageAiRepository,
    private val messageRepository: MessageRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            return MainViewModel(aiRepository, messageRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
