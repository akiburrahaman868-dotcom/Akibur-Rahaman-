package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.MyraVoiceAndMusicEngine
import com.example.data.local.CreationEntity
import com.example.data.local.GameScoreEntity
import com.example.data.local.MyraDatabase
import com.example.data.local.SavedPlaceEntity
import com.example.data.remote.DiscoveredPlace
import com.example.data.remote.GeminiRestClient
import com.example.data.remote.GeminiResult
import com.example.data.remote.MusicComposition
import com.example.data.remote.StoryboardPlan
import com.example.data.repository.MyraRepository
import com.example.data.repository.MyraRepository.Companion.toAuraSettings
import com.example.model.AiConnector
import com.example.model.AuraSettings
import com.example.model.ChatMessage
import com.example.model.GroundingSource
import com.example.model.MessageSender
import com.example.model.defaultConnectors
import com.example.ui.components.NavDestination
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppScreen {
    SPLASH,
    ONBOARDING,
    AUTH,
    MAIN
}

enum class SubScreen {
    NONE,
    CONNECTORS,
    AURA_CONTROL,
    ORB_CUSTOMIZATION,
    VISUAL_LENS,
    JARVIS_MODE,
    DEEP_RESEARCH,
    APK_DOWNLOAD,
    FLOATING_HUB,
    IMAGE_STUDIO,
    VOICE_STUDIO,
    CREATIVE_STUDIO,
    MAPS_EXPLORER,
    HOLOGRAM_3D,
    CYBER_GAME,
    SQL_VAULT
}

enum class ConnectorFilter {
    ALL,
    CONNECTED,
    NOT_CONNECTED
}

data class MyraUiState(
    val currentAppScreen: AppScreen = AppScreen.MAIN,
    val currentMainTab: NavDestination = NavDestination.HOME,
    val currentSubScreen: SubScreen = SubScreen.NONE,
    val userName: String = "Commander",
    val isListening: Boolean = false,
    val isSpeaking: Boolean = false,
    val isGenerating: Boolean = false,
    val activeThought: String = "Neural nodes ready.",
    val selectedModel: String = "Gemini 2.5 Flash",
    val systemPersona: String = "MYRA Core",
    val apiKeyConfigured: Boolean = GeminiRestClient.hasConfiguredKey(),
    val connectors: List<AiConnector> = defaultConnectors,
    val connectorFilter: ConnectorFilter = ConnectorFilter.ALL,
    val connectorSearchQuery: String = "",
    val auraSettings: AuraSettings = AuraSettings(),
    val chatMessages: List<ChatMessage> = emptyList(),
    val userEmailInput: String = "commander@myra.local",
    val userPasswordInput: String = "••••••••",
    val rememberMe: Boolean = true,
    val isAuthenticated: Boolean = true,
    // Vision / Image Studio
    val visionAnalysisResult: String = "Select a photo using Android Photo Picker or scan a mode to run Gemini Multimodal Vision.",
    val visionLoading: Boolean = false,
    val generatedImageBitmap: Bitmap? = null,
    val generatedImageCaption: String = "",
    val imageStudioLoading: Boolean = false,
    val imageStudioError: String? = null,
    // Research
    val researchOutput: String = "",
    val researchCitations: List<GroundingSource> = emptyList(),
    val researchLoading: Boolean = false,
    // Voice & Audio Studio
    val isRecordingWav: Boolean = false,
    val voiceTranscript: String = "",
    val voiceAmplitude: Float = 0f,
    val voiceLoading: Boolean = false,
    // Creative Music & Video Storyboard
    val musicComposition: MusicComposition? = null,
    val isPlayingMusic: Boolean = false,
    val storyboardPlan: StoryboardPlan? = null,
    val creativeLoading: Boolean = false,
    val creativeError: String? = null,
    // Maps & Places
    val currentLat: Double = 23.8103,
    val currentLng: Double = 90.4125,
    val areaLabel: String = "Current Radar Sector",
    val discoveredPlaces: List<DiscoveredPlace> = emptyList(),
    val mapsLoading: Boolean = false,
    val mapsError: String? = null,
    // Room SQLite Data
    val creations: List<CreationEntity> = emptyList(),
    val topScores: List<GameScoreEntity> = emptyList(),
    val savedPlaces: List<SavedPlaceEntity> = emptyList()
)

class MyraViewModel(application: Application) : AndroidViewModel(application) {

    private val database = MyraDatabase.getInstance(application)
    private val repository = MyraRepository(database)
    val voiceEngine = MyraVoiceAndMusicEngine(application, viewModelScope)

    private val _uiState = MutableStateFlow(MyraUiState())
    val uiState: StateFlow<MyraUiState> = _uiState.asStateFlow()

    init {
        observeRoomStreams()
        observeAudioEngine()
        seedWelcomeIfEmpty()
    }

    private fun observeRoomStreams() {
        viewModelScope.launch {
            repository.chatMessages.collect { messages ->
                _uiState.update { it.copy(chatMessages = messages) }
            }
        }
        viewModelScope.launch {
            repository.creations.collect { list ->
                _uiState.update { it.copy(creations = list) }
            }
        }
        viewModelScope.launch {
            repository.topScores.collect { scores ->
                _uiState.update { it.copy(topScores = scores) }
            }
        }
        viewModelScope.launch {
            repository.savedPlaces.collect { places ->
                _uiState.update { it.copy(savedPlaces = places) }
            }
        }
        viewModelScope.launch {
            repository.profile.collect { profile ->
                if (profile != null) {
                    _uiState.update {
                        it.copy(
                            userName = profile.userName,
                            userEmailInput = profile.userEmail,
                            auraSettings = profile.toAuraSettings()
                        )
                    }
                }
            }
        }
    }

    private fun observeAudioEngine() {
        viewModelScope.launch {
            voiceEngine.isSpeaking.collect { speaking ->
                _uiState.update { it.copy(isSpeaking = speaking) }
            }
        }
        viewModelScope.launch {
            voiceEngine.isRecordingAudio.collect { rec ->
                _uiState.update { it.copy(isRecordingWav = rec) }
            }
        }
        viewModelScope.launch {
            voiceEngine.isPlayingMusic.collect { playing ->
                _uiState.update { it.copy(isPlayingMusic = playing) }
            }
        }
        viewModelScope.launch {
            voiceEngine.audioLevel.collect { level ->
                _uiState.update { it.copy(voiceAmplitude = level) }
            }
        }
    }

    private fun seedWelcomeIfEmpty() {
        viewModelScope.launch {
            val existing = repository.chatMessages.first()
            if (existing.isEmpty()) {
                repository.saveChatMessage(
                    ChatMessage(
                        id = "init_myra_1",
                        sender = MessageSender.MYRA,
                        text = "Greetings, Commander. MYRA AI Neural Core & SQLite Vault are online. Ask anything, enable Google Search Grounding, or launch any Creative/Floating Studio.",
                        modelUsed = "Gemini 2.5 Flash"
                    )
                )
            }
        }
    }

    fun navigateToAppScreen(screen: AppScreen) {
        _uiState.update { it.copy(currentAppScreen = screen) }
    }

    fun navigateToMainTab(tab: NavDestination) {
        _uiState.update { it.copy(currentMainTab = tab, currentSubScreen = SubScreen.NONE) }
    }

    fun navigateToSubScreen(subScreen: SubScreen) {
        _uiState.update { it.copy(currentSubScreen = subScreen) }
    }

    fun popSubScreen() {
        _uiState.update { it.copy(currentSubScreen = SubScreen.NONE) }
    }

    fun setSelectedModel(model: String) {
        _uiState.update { it.copy(selectedModel = model) }
    }

    fun setSystemPersona(persona: String) {
        _uiState.update { it.copy(systemPersona = persona) }
    }

    fun toggleVoiceListening() {
        if (_uiState.value.isListening) {
            voiceEngine.stopSpeechToText()
            _uiState.update { it.copy(isListening = false, activeThought = "Standby") }
            return
        }

        if (!voiceEngine.hasRecordPermission()) {
            _uiState.update {
                it.copy(
                    activeThought = "Grant Microphone permission in Voice Lab or system prompt to talk live.",
                    currentSubScreen = SubScreen.VOICE_STUDIO
                )
            }
            return
        }

        _uiState.update { it.copy(isListening = true, activeThought = "Listening via SpeechRecognizer...") }
        voiceEngine.startSpeechToText(
            onPartial = { partial ->
                _uiState.update { it.copy(voiceTranscript = partial, activeThought = "Hearing: $partial") }
            },
            onFinal = { finalSpeech ->
                _uiState.update { it.copy(isListening = false, voiceTranscript = finalSpeech) }
                sendUserMessage(finalSpeech, speakReply = true)
            },
            onError = { err ->
                _uiState.update { it.copy(isListening = false, activeThought = err) }
            }
        )
    }

    fun speakMessage(text: String) {
        if (_uiState.value.isSpeaking) {
            voiceEngine.stopSpeaking()
        } else {
            voiceEngine.speak(text)
        }
    }

    fun sendUserMessage(queryText: String, speakReply: Boolean = _uiState.value.auraSettings.voiceAutoSpeak) {
        val trimmed = queryText.trim()
        if (trimmed.isEmpty()) return

        val stateSnapshot = _uiState.value
        val userMsg = ChatMessage(
            id = "user_${System.currentTimeMillis()}",
            sender = MessageSender.USER,
            text = trimmed,
            modelUsed = stateSnapshot.selectedModel
        )

        _uiState.update {
            it.copy(
                isGenerating = true,
                activeThought = "Thinking with ${stateSnapshot.selectedModel}..."
            )
        }

        viewModelScope.launch {
            repository.saveChatMessage(userMsg)

            val personaInstruction = when (stateSnapshot.systemPersona) {
                "Code Architect" -> "You are MYRA Code Architect, an expert Kotlin, Jetpack Compose, and systems engineer. Give crisp, production-grade technical solutions."
                "Research Analyst" -> "You are MYRA Deep Research Analyst. Deliver structured, evidence-backed briefs with clear bullet points."
                "Creative Muse" -> "You are MYRA Creative Director. Write vivid, imaginative concepts for art, music, and cinema."
                else -> "You are MYRA AI, an intelligent, helpful sci-fi personal companion. Be concise, accurate, and insightful."
            }

            val result = GeminiRestClient.generateChatReply(
                history = stateSnapshot.chatMessages + userMsg,
                userPrompt = trimmed,
                modelDisplayName = stateSnapshot.selectedModel,
                systemPersona = personaInstruction,
                useSearchGrounding = stateSnapshot.auraSettings.searchGroundingEnabled
            )

            val (replyText, citations) = when (result) {
                is GeminiResult.Success -> result.data to result.citations
                is GeminiResult.MissingApiKey -> {
                    "Gemini API key is not configured yet. Open the Secrets panel in AI Studio, add GEMINI_API_KEY, and rebuild so MYRA can query live Gemini models. Meanwhile, all local studios (Voice STT/TTS, Music Synth, 3D Hologram, Cyber Game, SQL Vault, Floating Orb) work offline." to emptyList()
                }
                is GeminiResult.Error -> {
                    "Gemini gateway error: ${result.message}" to emptyList()
                }
            }

            val myraMsg = ChatMessage(
                id = "myra_${System.currentTimeMillis()}",
                sender = MessageSender.MYRA,
                text = replyText,
                modelUsed = stateSnapshot.selectedModel,
                citations = citations
            )
            repository.saveChatMessage(myraMsg)

            _uiState.update {
                it.copy(
                    isGenerating = false,
                    activeThought = "Synchronized with SQLite Vault."
                )
            }

            if (speakReply) {
                voiceEngine.speak(replyText)
            }
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            repository.clearChatHistory()
            seedWelcomeIfEmpty()
        }
    }

    fun analyzeLensImage(bitmap: Bitmap, mode: String, customPrompt: String) {
        _uiState.update { it.copy(visionLoading = true, visionAnalysisResult = "Analyzing image with Gemini Vision...") }
        viewModelScope.launch {
            val res = GeminiRestClient.analyzeImageWithVision(bitmap, customPrompt, mode)
            val text = when (res) {
                is GeminiResult.Success -> res.data
                is GeminiResult.MissingApiKey -> "Add GEMINI_API_KEY in AI Studio Secrets to enable multimodal image analysis."
                is GeminiResult.Error -> "Vision error: ${res.message}"
            }
            _uiState.update { it.copy(visionLoading = false, visionAnalysisResult = text) }
        }
    }

    fun generateOrEditStudioImage(prompt: String, sourceBitmap: Bitmap?, style: String, aspectRatio: String) {
        if (prompt.isBlank()) return
        _uiState.update { it.copy(imageStudioLoading = true, imageStudioError = null) }
        viewModelScope.launch {
            when (val res = GeminiRestClient.generateOrEditImage(prompt, sourceBitmap, style, aspectRatio)) {
                is GeminiResult.Success -> {
                    val payload = res.data
                    _uiState.update {
                        it.copy(
                            imageStudioLoading = false,
                            generatedImageBitmap = payload.bitmap,
                            generatedImageCaption = payload.caption
                        )
                    }
                    repository.saveCreation(
                        type = "IMAGE",
                        title = prompt.take(36),
                        prompt = prompt,
                        details = "$style • $aspectRatio",
                        imageBase64 = payload.base64
                    )
                }
                is GeminiResult.MissingApiKey -> {
                    _uiState.update {
                        it.copy(
                            imageStudioLoading = false,
                            imageStudioError = "GEMINI_API_KEY missing. Configure it in AI Studio Secrets to generate/edit images."
                        )
                    }
                }
                is GeminiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            imageStudioLoading = false,
                            imageStudioError = res.message
                        )
                    }
                }
            }
        }
    }

    fun loadSavedCreationBitmap(base64: String?): Bitmap? {
        if (base64.isNullOrBlank()) return null
        return runCatching {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        }.getOrNull()
    }

    fun runDeepResearch(topic: String) {
        if (topic.isBlank()) return
        _uiState.update { it.copy(researchLoading = true, researchOutput = "", researchCitations = emptyList()) }
        viewModelScope.launch {
            val prompt = "Conduct an executive deep research brief on: \"$topic\". Organize into: 1. Core Findings, 2. Technical Architecture / Trends, 3. Key Risks, 4. Actionable Summary."
            when (val res = GeminiRestClient.generateChatReply(
                history = emptyList(),
                userPrompt = prompt,
                modelDisplayName = "Gemini 2.5 Flash",
                systemPersona = "You are MYRA Deep Research Engine using live Google Search grounding.",
                useSearchGrounding = true
            )) {
                is GeminiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            researchLoading = false,
                            researchOutput = res.data,
                            researchCitations = res.citations
                        )
                    }
                }
                is GeminiResult.MissingApiKey -> {
                    _uiState.update {
                        it.copy(
                            researchLoading = false,
                            researchOutput = "Configure GEMINI_API_KEY in AI Studio Secrets to run Search-Grounded Deep Research."
                        )
                    }
                }
                is GeminiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            researchLoading = false,
                            researchOutput = "Research error: ${res.message}"
                        )
                    }
                }
            }
        }
    }

    fun startAudioRecording() {
        voiceEngine.startWavRecording()
    }

    fun stopAndTranscribeAudio() {
        val wavBytes = voiceEngine.stopWavRecordingAndGetBytes()
        if (wavBytes.size <= 44) {
            _uiState.update { it.copy(voiceTranscript = "No audio captured. Hold or tap Record while speaking.") }
            return
        }
        _uiState.update { it.copy(voiceLoading = true, voiceTranscript = "Transcribing audio with Gemini Multimodal...") }
        viewModelScope.launch {
            val reply = when (val res = GeminiRestClient.transcribeAndAnalyzeAudio(wavBytes)) {
                is GeminiResult.Success -> res.data
                is GeminiResult.MissingApiKey -> "Recorded ${wavBytes.size / 1024} KB WAV audio locally. Add GEMINI_API_KEY in AI Studio Secrets to transcribe audio via Gemini."
                is GeminiResult.Error -> "Transcription error: ${res.message}"
            }
            _uiState.update { it.copy(voiceLoading = false, voiceTranscript = reply) }
        }
    }

    fun composeAndPlayMusic(prompt: String, bpm: Int) {
        if (prompt.isBlank()) return
        _uiState.update { it.copy(creativeLoading = true, creativeError = null) }
        viewModelScope.launch {
            when (val res = GeminiRestClient.composeMusicBlueprint(prompt, bpm)) {
                is GeminiResult.Success -> {
                    val comp = res.data
                    _uiState.update { it.copy(creativeLoading = false, musicComposition = comp) }
                    voiceEngine.playSynthPattern(comp.notesHz, comp.bpm)
                    repository.saveCreation(
                        type = "MUSIC",
                        title = comp.title,
                        prompt = prompt,
                        details = "${comp.genre} • ${comp.bpm} BPM • ${comp.keySignature}"
                    )
                }
                is GeminiResult.MissingApiKey -> {
                    // Provide local hardware synth playback with clear notice about Gemini lyric/blueprint key
                    val localComp = MusicComposition(
                        title = "Local Cyber Synth ($bpm BPM)",
                        genre = "Hardware AudioTrack Synth",
                        bpm = bpm,
                        keySignature = "A Minor Pentatonic",
                        notesHz = listOf(220.0, 261.63, 293.66, 329.63, 392.0, 440.0, 392.0, 329.63),
                        lyrics = "Playing local Kotlin AudioTrack synth.\nSet GEMINI_API_KEY for AI-composed lyrics & melodies."
                    )
                    _uiState.update {
                        it.copy(
                            creativeLoading = false,
                            musicComposition = localComp,
                            creativeError = "GEMINI_API_KEY not set — playing built-in Kotlin AudioTrack synth."
                        )
                    }
                    voiceEngine.playSynthPattern(localComp.notesHz, localComp.bpm)
                }
                is GeminiResult.Error -> {
                    _uiState.update { it.copy(creativeLoading = false, creativeError = res.message) }
                }
            }
        }
    }

    fun playPresetSynth(title: String, notes: List<Double>, bpm: Int) {
        val comp = MusicComposition(
            title = title,
            genre = "MYRA AudioTrack Synth",
            bpm = bpm,
            keySignature = "Electronic",
            notesHz = notes,
            lyrics = "Synthesizing live PCM harmonics on-device."
        )
        _uiState.update { it.copy(musicComposition = comp, creativeError = null) }
        voiceEngine.playSynthPattern(notes, bpm)
    }

    fun stopMusic() {
        voiceEngine.stopSynthMusic()
    }

    fun generateStoryboard(prompt: String) {
        if (prompt.isBlank()) return
        _uiState.update { it.copy(creativeLoading = true, creativeError = null) }
        viewModelScope.launch {
            when (val res = GeminiRestClient.generateVideoStoryboard(prompt)) {
                is GeminiResult.Success -> {
                    _uiState.update { it.copy(creativeLoading = false, storyboardPlan = res.data) }
                    repository.saveCreation(
                        type = "STORYBOARD",
                        title = res.data.title,
                        prompt = prompt,
                        details = "${res.data.scenes.size} Scenes • ${res.data.mood}"
                    )
                }
                is GeminiResult.MissingApiKey -> {
                    _uiState.update {
                        it.copy(
                            creativeLoading = false,
                            creativeError = "Set GEMINI_API_KEY in AI Studio Secrets to generate AI video storyboards."
                        )
                    }
                }
                is GeminiResult.Error -> {
                    _uiState.update { it.copy(creativeLoading = false, creativeError = res.message) }
                }
            }
        }
    }

    fun updateCoordinates(lat: Double, lng: Double, label: String) {
        _uiState.update { it.copy(currentLat = lat, currentLng = lng, areaLabel = label) }
    }

    fun searchNearbyPlaces(category: String) {
        val state = _uiState.value
        _uiState.update { it.copy(mapsLoading = true, mapsError = null) }
        viewModelScope.launch {
            when (val res = GeminiRestClient.discoverNearbyPlaces(
                latitude = state.currentLat,
                longitude = state.currentLng,
                areaLabel = state.areaLabel,
                categoryQuery = category
            )) {
                is GeminiResult.Success -> {
                    _uiState.update { it.copy(mapsLoading = false, discoveredPlaces = res.data) }
                }
                is GeminiResult.MissingApiKey -> {
                    _uiState.update {
                        it.copy(
                            mapsLoading = false,
                            mapsError = "Add GEMINI_API_KEY in AI Studio Secrets to discover Search-grounded places near your GPS coordinates."
                        )
                    }
                }
                is GeminiResult.Error -> {
                    _uiState.update { it.copy(mapsLoading = false, mapsError = res.message) }
                }
            }
        }
    }

    fun savePlaceToVault(place: DiscoveredPlace) {
        val state = _uiState.value
        viewModelScope.launch {
            repository.savePlace(
                name = place.name,
                category = place.category,
                address = place.address,
                latitude = state.currentLat + place.latOffset,
                longitude = state.currentLng + place.lngOffset,
                notes = place.summary
            )
        }
    }

    fun deletePlaceFromVault(id: Long) {
        viewModelScope.launch { repository.deletePlace(id) }
    }

    fun deleteCreationFromVault(id: Long) {
        viewModelScope.launch { repository.deleteCreation(id) }
    }

    fun recordGameScore(score: Int, wave: Int, shards: Int, durationSec: Int) {
        viewModelScope.launch {
            repository.recordGameScore(score, wave, shards, durationSec)
        }
    }

    fun clearGameLeaderboard() {
        viewModelScope.launch { repository.clearGameScores() }
    }

    fun setConnectorFilter(filter: ConnectorFilter) {
        _uiState.update { it.copy(connectorFilter = filter) }
    }

    fun setConnectorSearchQuery(query: String) {
        _uiState.update { it.copy(connectorSearchQuery = query) }
    }

    fun toggleConnector(id: String) {
        _uiState.update { state ->
            val updated = state.connectors.map { conn ->
                if (conn.id == id) conn.copy(isConnected = !conn.isConnected) else conn
            }
            state.copy(connectors = updated)
        }
    }

    fun updateAuraSettings(transform: (AuraSettings) -> AuraSettings) {
        val next = transform(_uiState.value.auraSettings)
        _uiState.update { it.copy(auraSettings = next) }
        viewModelScope.launch {
            repository.saveProfileAndAura(
                userName = _uiState.value.userName,
                userEmail = _uiState.value.userEmailInput,
                auraSettings = next
            )
        }
    }

    fun updateEmail(email: String) {
        _uiState.update { it.copy(userEmailInput = email) }
    }

    fun updateUserName(name: String) {
        _uiState.update { it.copy(userName = name) }
    }

    fun updatePassword(password: String) {
        _uiState.update { it.copy(userPasswordInput = password) }
    }

    fun toggleRememberMe() {
        _uiState.update { it.copy(rememberMe = !it.rememberMe) }
    }

    fun authenticateUser() {
        val state = _uiState.value
        val derivedName = state.userEmailInput.substringBefore("@")
            .replace(".", " ")
            .uppercase()
            .ifBlank { state.userName }
        _uiState.update {
            it.copy(
                isAuthenticated = true,
                userName = derivedName,
                currentAppScreen = AppScreen.MAIN
            )
        }
        viewModelScope.launch {
            repository.saveProfileAndAura(
                userName = derivedName,
                userEmail = state.userEmailInput,
                auraSettings = state.auraSettings
            )
        }
    }

    override fun onCleared() {
        voiceEngine.release()
        super.onCleared()
    }
}
