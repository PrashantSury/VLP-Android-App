package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        SeriesEntity::class,
        EpisodeEntity::class,
        SourceResourceEntity::class,
        BatchRunEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class VlpDatabase : RoomDatabase() {
    abstract fun vlpDao(): VlpDao

    companion object {
        @Volatile
        private var instance: VlpDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE series ADD COLUMN voicePreset TEXT NOT NULL DEFAULT 'mr-gemini-kore'",
                )
            }
        }

        fun getInstance(context: Context): VlpDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    VlpDatabase::class.java,
                    "vlp_studio.db",
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { instance = it }
            }
    }
}
