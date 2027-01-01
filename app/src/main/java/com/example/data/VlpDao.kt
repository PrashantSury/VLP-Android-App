package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VlpDao {
    @Query("SELECT * FROM series ORDER BY title ASC")
    fun observeSeries(): Flow<List<SeriesEntity>>

    @Query("SELECT COUNT(*) FROM series")
    suspend fun countSeries(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSeries(items: List<SeriesEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSingleSeries(item: SeriesEntity)

    @Query("UPDATE series SET selectedTheme = :theme WHERE seriesKey = :seriesKey")
    suspend fun updateSeriesTheme(seriesKey: String, theme: String)

    @Query("UPDATE series SET voicePreset = :voicePreset WHERE seriesKey = :seriesKey")
    suspend fun updateSeriesVoicePreset(seriesKey: String, voicePreset: String)

    @Query("SELECT * FROM episodes ORDER BY seriesKey ASC, episodeId ASC")
    fun observeEpisodes(): Flow<List<EpisodeEntity>>

    @Query("SELECT * FROM episodes WHERE compositeKey = :key LIMIT 1")
    suspend fun getEpisode(key: String): EpisodeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEpisodes(items: List<EpisodeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEpisode(item: EpisodeEntity)

    @Query("SELECT * FROM resources ORDER BY kind ASC, name ASC")
    fun observeResources(): Flow<List<SourceResourceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertResources(items: List<SourceResourceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertResource(item: SourceResourceEntity)

    @Query("SELECT * FROM batch_runs ORDER BY createdIst DESC")
    fun observeBatchRuns(): Flow<List<BatchRunEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBatchRuns(items: List<BatchRunEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBatchRun(item: BatchRunEntity)
}
