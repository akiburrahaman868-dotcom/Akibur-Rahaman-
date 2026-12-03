package com.example.data.repository

import com.example.data.local.AuraProfileDao
import com.example.data.local.AuraProfileEntity
import com.example.data.local.ChatMessageDao
import com.example.data.local.ChatMessageEntity
import com.example.data.local.CreationDao
import com.example.data.local.CreationEntity
import com.example.data.local.GameScoreDao
import com.example.data.local.GameScoreEntity
import com.example.data.local.MyraDatabase
import com.example.data.local.SavedPlaceDao
import com.example.data.local.SavedPlaceEntity
import com.example.model.AuraSettings
import com.example.model.AuraSignature
import com.example.model.ChatMessage
import com.example.model.GroundingSource
import com.example.model.LauncherCoreTheme
import com.example.model.MessageSender
import com.example.model.OrbType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

class MyraRepository(private val database: MyraDatabase) {

    private val chatDao: ChatMessageDao = database.chatMessageDao()
    private val creationDao: CreationDao = database.creationDao()
    private val gameScoreDao: GameScoreDao = database.gameScoreDao()
    private val placeDao: SavedPlaceDao = database.savedPlaceDao()
    private val profileDao: AuraProfileDao = database.auraProfileDao()

    val chatMessages: Flow<List<ChatMessage>> = chatDao.observeAllMessages().map { list ->
        list.map { it.toDomain() }
    }

    val creations: Flow<List<CreationEntity>> = creationDao.observeAllCreations()
    val topScores: Flow<List<GameScoreEntity>> = gameScoreDao.observeTopScores()
    val savedPlaces: Flow<List<SavedPlaceEntity>> = placeDao.observeSavedPlaces()
    val profile: Flow<AuraProfileEntity?> = profileDao.observeProfile()

    suspend fun saveChatMessage(message: ChatMessage) {
        chatDao.insertMessage(message.toEntity())
    }

    suspend fun clearChatHistory() {
        chatDao.clearAll()
    }

    suspend fun saveCreation(
        type: String,
        title: String,
        prompt: String,
        details: String,
        imageBase64: String? = null
    ) {
        creationDao.insertCreation(
            CreationEntity(
                type = type,
                title = title,
                prompt = prompt,
                details = details,
                imageBase64 = imageBase64
            )
        )
    }

    suspend fun deleteCreation(id: Long) {
        creationDao.deleteCreation(id)
    }

    suspend fun recordGameScore(score: Int, wave: Int, shards: Int, durationSec: Int) {
        gameScoreDao.insertScore(
            GameScoreEntity(
                score = score,
                waveReached = wave,
                shardsCollected = shards,
                durationSec = durationSec
            )
        )
    }

    suspend fun clearGameScores() {
        gameScoreDao.clearAll()
    }

    suspend fun savePlace(
        name: String,
        category: String,
        address: String,
        latitude: Double,
        longitude: Double,
        notes: String = ""
    ) {
        placeDao.insertPlace(
            SavedPlaceEntity(
                name = name,
                category = category,
                address = address,
                latitude = latitude,
                longitude = longitude,
                notes = notes
            )
        )
    }

    suspend fun deletePlace(id: Long) {
        placeDao.deletePlace(id)
    }

    suspend fun saveProfileAndAura(
        userName: String,
        userEmail: String,
        auraSettings: AuraSettings
    ) {
        profileDao.upsertProfile(
            AuraProfileEntity(
                id = 1,
                userName = userName,
                userEmail = userEmail,
                orbType = auraSettings.orbType.name,
                orbSize = auraSettings.orbSize,
                auraBorderMode = auraSettings.auraBorderMode,
                voiceVisualizer = auraSettings.voiceVisualizer,
                hapticFeedback = auraSettings.hapticFeedback,
                launcherCore = auraSettings.launcherCore.name,
                auraSignature = auraSettings.auraSignature.name,
                inAppFloatingOrb = auraSettings.inAppFloatingOrb,
                floatingOrbSizeDp = auraSettings.floatingOrbSizeDp,
                searchGroundingEnabled = auraSettings.searchGroundingEnabled,
                voiceAutoSpeak = auraSettings.voiceAutoSpeak
            )
        )
    }

    private fun ChatMessageEntity.toDomain(): ChatMessage {
        val parsedCitations = mutableListOf<GroundingSource>()
        if (citationsJson.isNotBlank()) {
            runCatching {
                val arr = JSONArray(citationsJson)
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    parsedCitations += GroundingSource(
                        title = obj.optString("title", "Source"),
                        uri = obj.optString("uri", "")
                    )
                }
            }
        }
        return ChatMessage(
            id = id,
            sender = if (sender == MessageSender.USER.name) MessageSender.USER else MessageSender.MYRA,
            text = text,
            timestamp = timestamp,
            modelUsed = modelUsed,
            citations = parsedCitations
        )
    }

    private fun ChatMessage.toEntity(): ChatMessageEntity {
        val json = if (citations.isEmpty()) {
            ""
        } else {
            JSONArray().apply {
                citations.forEach { src ->
                    put(JSONObject().apply {
                        put("title", src.title)
                        put("uri", src.uri)
                    })
                }
            }.toString()
        }
        return ChatMessageEntity(
            id = id,
            sender = sender.name,
            text = text,
            modelUsed = modelUsed,
            citationsJson = json,
            timestamp = timestamp
        )
    }

    companion object {
        fun AuraProfileEntity.toAuraSettings(): AuraSettings {
            return AuraSettings(
                orbType = runCatching { OrbType.valueOf(orbType) }.getOrDefault(OrbType.NEON),
                orbSize = orbSize,
                auraBorderMode = auraBorderMode,
                voiceVisualizer = voiceVisualizer,
                hapticFeedback = hapticFeedback,
                launcherCore = runCatching { LauncherCoreTheme.valueOf(launcherCore) }.getOrDefault(LauncherCoreTheme.DEFAULT),
                auraSignature = runCatching { AuraSignature.valueOf(auraSignature) }.getOrDefault(AuraSignature.CRIMSON),
                inAppFloatingOrb = inAppFloatingOrb,
                floatingOrbSizeDp = floatingOrbSizeDp,
                searchGroundingEnabled = searchGroundingEnabled,
                voiceAutoSpeak = voiceAutoSpeak
            )
        }
    }
}
