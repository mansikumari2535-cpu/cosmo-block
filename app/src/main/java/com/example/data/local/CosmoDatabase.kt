package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AccountEntity::class,
        SessionEntity::class,
        CommanderProgressEntity::class,
        PlanetDeltaEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class CosmoDatabase : RoomDatabase() {
    abstract fun cosmoDao(): CosmoDao

    companion object {
        @Volatile
        private var INSTANCE: CosmoDatabase? = null

        fun getInstance(context: Context): CosmoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CosmoDatabase::class.java,
                    "cosmo_block_vault.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
