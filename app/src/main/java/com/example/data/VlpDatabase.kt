package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SeriesEntity::class,
        EpisodeEntity::class,
        SourceResourceEntity::class,
        BatchRunEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class VlpDatabase : RoomDatabase() {
    abstract fun vlpDao(): VlpDao

    companion object {
        @Volatile
        private var instance: VlpDatabase? = null

        fun getInstance(context: Context): VlpDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    VlpDatabase::class.java,
                    "vlp_studio.db",
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { instance = it }
            }
    }
}
