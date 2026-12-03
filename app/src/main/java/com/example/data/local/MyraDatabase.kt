package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ChatMessageEntity::class,
        CreationEntity::class,
        GameScoreEntity::class,
        SavedPlaceEntity::class,
        AuraProfileEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MyraDatabase : RoomDatabase() {
    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun creationDao(): CreationDao
    abstract fun gameScoreDao(): GameScoreDao
    abstract fun savedPlaceDao(): SavedPlaceDao
    abstract fun auraProfileDao(): AuraProfileDao

    companion object {
        @Volatile
        private var INSTANCE: MyraDatabase? = null

        fun getInstance(context: Context): MyraDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MyraDatabase::class.java,
                    "myra_neural_vault.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
