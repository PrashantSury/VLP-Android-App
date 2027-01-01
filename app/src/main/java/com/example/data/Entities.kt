package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "series")
data class SeriesEntity(
    @PrimaryKey val seriesKey: String,
    val title: String,
    val exam: String,
    val classLevel: String,
    val paper: String,
    val subject: String,
    val language: String,
    val languageLabel: String,
    val audience: String,
    val recommendedStyle: String,
    val selectedTheme: String = "",
    val voicePreset: String = VoicePresetCatalog.DEFAULT_CLASS4_MR_PRESET,
    val durationMinSec: Int = 180,
    val durationMaxSec: Int = 420,
)

@Entity(tableName = "episodes")
data class EpisodeEntity(
    @PrimaryKey val compositeKey: String, // "$seriesKey/$episodeId"
    val seriesKey: String,
    val episodeId: String,
    val objectiveId: String,
    val unit: String,
    val unitWeight: Double,
    val topic: String,
    val subtopic: String,
    val language: String,
    val state: String, // PipelineStage.key
    val hasLesson: Boolean,
    val hasVideo: Boolean,
    val openReview: Int,
    val drift: Boolean,
    val previewOnly: Boolean,
    val contentHash: String,
    val lessonTheme: String = "",
    val renderedTheme: String = "",
    val syllabusSource: String = "",
    val textbookRef: String = "",
    val errorNote: String = "",
    val slidesJson: String = "[]",
    val qaChecksJson: String = "[]",
    val reviewNotesJson: String = "[]",
    val historyJson: String = "[]",
    val fieldStatusesJson: String = "{}",
    val youtubeTitle: String = "",
    val youtubePrivacy: String = "unlisted",
    val youtubeVideoId: String = "",
    val lastUpdatedMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "resources")
data class SourceResourceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val kind: String, // syllabus | books | previous-papers | answer-keys | practice-papers | visual | missing | history
    val exam: String,
    val classLevel: String,
    val paper: String,
    val subject: String,
    val medium: String,
    val status: String, // ready | uploaded | needs_review | gap | failed | running
    val path: String,
    val ingestionMethod: String,
    val sourceAuthority: String,
    val pagesIndexed: Int,
    val visualsCount: Int,
    val reviewPages: Int,
    val examYear: String = "",
    val notes: String = "",
    val createdAt: String = "",
)

@Entity(tableName = "batch_runs")
data class BatchRunEntity(
    @PrimaryKey val runId: String,
    val title: String,
    val seriesKey: String,
    val exam: String,
    val paper: String,
    val subject: String,
    val status: String, // queued | running | paused | completed | partial | failed
    val voice: String,
    val totalCount: Int,
    val doneCount: Int,
    val workingCount: Int,
    val waitingCount: Int,
    val needsYouCount: Int,
    val failedCount: Int,
    val createdIst: String,
    val episodeIdsCsv: String,
)
