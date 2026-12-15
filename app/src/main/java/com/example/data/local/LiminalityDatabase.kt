package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [WatchlistItemEntity::class], version = 2, exportSchema = false)
abstract class LiminalityDatabase : RoomDatabase() {
    abstract fun watchlistDao(): WatchlistDao

    companion object {
        @Volatile
        private var INSTANCE: LiminalityDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE watchlist_items ADD COLUMN canGrantRoot INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    "ALTER TABLE watchlist_items ADD COLUMN rootAccessReason TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        fun getInstance(context: Context): LiminalityDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LiminalityDatabase::class.java,
                    "liminality_cyber.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
