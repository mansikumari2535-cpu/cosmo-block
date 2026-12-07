package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.SavedWorldEntity

@Database(
    entities = [
        AccountEntity::class,
        SessionEntity::class,
        CommanderProgressEntity::class,
        PlanetDeltaEntity::class,
        SavedWorldEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class CosmoDatabase : RoomDatabase() {
    abstract fun cosmoDao(): CosmoDao

    companion object {
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS saved_worlds (
                        compositeWorldId TEXT NOT NULL PRIMARY KEY,
                        worldId TEXT NOT NULL,
                        accountId INTEGER NOT NULL,
                        name TEXT NOT NULL,
                        seed INTEGER NOT NULL,
                        gameMode TEXT NOT NULL,
                        activePlanetId TEXT NOT NULL,
                        createdAtMs INTEGER NOT NULL,
                        lastPlayedAtMs INTEGER NOT NULL,
                        FOREIGN KEY(accountId) REFERENCES accounts(id) ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_saved_worlds_accountId_lastPlayedAtMs ON saved_worlds(accountId, lastPlayedAtMs)"
                )
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE commander_progress ADD COLUMN customCharacterEncoded TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        @Volatile
        private var INSTANCE: CosmoDatabase? = null

        fun getInstance(context: Context): CosmoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CosmoDatabase::class.java,
                    "cosmo_block_vault.db"
                )
                    .addMigrations(MIGRATION_3_4, MIGRATION_4_5)
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
