package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey val id: String,
    val sender: String,
    val text: String,
    val modelUsed: String,
    val citationsJson: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "creations")
data class CreationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val type: String, // IMAGE, MUSIC, STORYBOARD
    val title: String,
    val prompt: String,
    val details: String,
    val imageBase64: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "game_scores")
data class GameScoreEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val score: Int,
    val waveReached: Int,
    val shardsCollected: Int,
    val durationSec: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_places")
data class SavedPlaceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val category: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "aura_profile")
data class AuraProfileEntity(
    @PrimaryKey val id: Int = 1,
    val userName: String = "Commander",
    val userEmail: String = "commander@myra.local",
    val orbType: String = "NEON",
    val orbSize: Float = 0.85f,
    val auraBorderMode: Boolean = true,
    val voiceVisualizer: Boolean = true,
    val hapticFeedback: Boolean = true,
    val launcherCore: String = "DEFAULT",
    val auraSignature: String = "CRIMSON",
    val inAppFloatingOrb: Boolean = true,
    val floatingOrbSizeDp: Float = 58f,
    val searchGroundingEnabled: Boolean = true,
    val voiceAutoSpeak: Boolean = false
)
